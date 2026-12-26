package com.educationcrm_global.cache;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

@Component
public class RedisSWRCache {
    private static final Logger log = LoggerFactory.getLogger(RedisSWRCache.class);
    private static final Duration LOCK_TTL = Duration.ofSeconds(30);
    private static final long WAIT_NANOS = Duration.ofSeconds(2).toNanos();
    private static final int MAX_JSON_BYTES = 1_048_576;

    // The hash tag in each key keeps multi-key scripts in one Redis cluster slot.
    private static final DefaultRedisScript<Long> RELEASE = new DefaultRedisScript<>("""
        if redis.call('GET', KEYS[1]) == ARGV[1] then
            return redis.call('DEL', KEYS[1])
        end
        return 0
        """, Long.class);
    private static final DefaultRedisScript<Long> FENCED_WRITE = new DefaultRedisScript<>("""
        if redis.call('GET', KEYS[1]) == ARGV[1]
            and redis.call('GET', KEYS[2]) == ARGV[2] then
            redis.call('PSETEX', KEYS[3], ARGV[3], ARGV[4])
            return 1
        end
        return 0
        """, Long.class);

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;
    private final Executor executor;
    private final boolean enabled;
    private final String namespace;
    private final Set<String> queued = ConcurrentHashMap.newKeySet();
    private final Map<CacheRegion, String> pending = new ConcurrentHashMap<>();

    public RedisSWRCache(StringRedisTemplate redis, ObjectMapper mapper,
                         @Qualifier("crmCacheExecutor") Executor executor,
                         @Value("${crm.cache.enabled:true}") boolean enabled,
                         @Value("${crm.cache.namespace:educationcrm-v1}") String namespace) {
        if (!namespace.matches("[A-Za-z0-9_-]{1,64}"))
            throw new IllegalArgumentException("Invalid CRM cache namespace");
        this.redis = redis;
        this.mapper = mapper.copy()
                .deactivateDefaultTyping()
                .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
        this.executor = executor;
        this.enabled = enabled;
        this.namespace = namespace;
    }

    public boolean enabled() { return enabled; }

    public <T> T get(CacheRegion region, String logicalKey, TypeReference<T> type,
                     Supplier<T> loader) {
        // Never publish uncommitted transactional data or cache a write transaction's reads.
        if (!enabled || pending.containsKey(region) ||
                TransactionSynchronizationManager.isActualTransactionActive()) return loader.get();
        try {
            return lookup(region, logicalKey, type, loader);
        } catch (RedisUnavailable ex) {
            io.micrometer.core.instrument.Metrics.counter("crm.cache.lookup", "region", region.name(), "result", "fallback").increment();
            log.warn("CRM cache temporarily unavailable for {}", region);
            return loader.get(); // availability fallback; no security decisions here
        }
    }

    private <T> T lookup(CacheRegion region, String logicalKey, TypeReference<T> type,
                         Supplier<T> loader) {
        long deadline = System.nanoTime() + WAIT_NANOS;
        do {
            if (pending.containsKey(region)) return loader.get();
            String generation = generation(region);
            String key = key(region, generation, logicalKey);
            Hit<T> hit = read(key, type);
            if (hit != null) {
                io.micrometer.core.instrument.Metrics.counter("crm.cache.lookup", "region", region.name(), "result", hit.fresh() ? "fresh" : "stale").increment();
                if (!hit.fresh()) refreshAsync(region, generation, key, type, loader);
                return hit.value();
            }

            String owner = UUID.randomUUID().toString();
            if (acquire(key, owner)) {
                try {
                    // Recheck after winning the lock; another worker may just have filled it.
                    Hit<T> again = read(key, type);
                    if (again != null && again.fresh()) {
                        io.micrometer.core.instrument.Metrics.counter("crm.cache.lookup", "region", region.name(), "result", "fresh").increment();
                        return again.value();
                    }
                    io.micrometer.core.instrument.Metrics.counter("crm.cache.lookup", "region", region.name(), "result", "miss").increment();
                    return loadAndWrite(region, generation, key, owner, loader);
                } finally {
                    release(key, owner);
                }
            }

            if (System.nanoTime() >= deadline) break;
            try {
                Thread.sleep(ThreadLocalRandom.current().nextLong(30, 81));
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new CacheBusyException();
            }
        } while (true);
        // Avoid releasing a herd of simultaneous database queries on a slow cold miss.
        throw new CacheBusyException();
    }

    private <T> void refreshAsync(CacheRegion region, String generation, String key,
                                  TypeReference<T> type, Supplier<T> loader) {
        if (!queued.add(key)) return;
        try {
            executor.execute(() -> {
                String owner = UUID.randomUUID().toString();
                boolean locked = false;
                try {
                    if (pending.containsKey(region) ||
                            !generation.equals(generation(region))) return;
                    locked = acquire(key, owner);
                    if (!locked) return;
                    Hit<T> current = read(key, type);
                    if (current == null || !current.fresh())
                        loadAndWrite(region, generation, key, owner, loader);
                } catch (RuntimeException ex) {
                    // Leave the stale value untouched until its original hard expiry.
                    log.warn("CRM background refresh failed for {}", region);
                } finally {
                    if (locked) release(key, owner);
                    queued.remove(key);
                }
            });
        } catch (RejectedExecutionException ex) {
            queued.remove(key); // stale remains available; next read can retry
        }
    }

    private <T> T loadAndWrite(CacheRegion region, String generation, String key,
                               String owner, Supplier<T> loader) {
        T value = loader.get(); // database exceptions propagate, never cached
        if (value == null) return null;
        try {
            long freshMillis = Duration.ofSeconds(region.randomizedFreshSeconds()).toMillis();
            long ttlMillis = freshMillis + Duration.ofSeconds(region.staleSeconds()).toMillis();
            long now = System.currentTimeMillis();
            var envelope = mapper.createObjectNode();
            envelope.put("freshUntil", now + freshMillis);
            envelope.put("hardUntil", now + ttlMillis);
            envelope.set("payload", mapper.valueToTree(value));
            String json = mapper.writeValueAsString(envelope);
            if (json.getBytes(StandardCharsets.UTF_8).length <= MAX_JSON_BYTES &&
                    !pending.containsKey(region)) {
                call(() -> redis.execute(FENCED_WRITE,
                        List.of(epochKey(region), lockKey(key), key),
                        generation, owner, Long.toString(ttlMillis), json));
            }
        } catch (Exception ex) {
            // The DB result is already valid; cache failures must not re-run this query.
            log.warn("CRM cache fill skipped for {}", region);
        }
        return value;
    }

    private <T> Hit<T> read(String key, TypeReference<T> type) {
        String raw = call(() -> redis.opsForValue().get(key));
        if (raw == null) return null;
        try {
            JsonNode json = mapper.readTree(raw);
            long now = System.currentTimeMillis();
            if (now >= json.path("hardUntil").asLong() || !json.hasNonNull("payload")) return null;
            T value = mapper.convertValue(json.get("payload"), type);
            return new Hit<>(value, now < json.path("freshUntil").asLong());
        } catch (Exception ex) {
            return null; // malformed/incompatible data is a miss, never returned
        }
    }

    private String generation(CacheRegion region) {
        String key = epochKey(region);
        String epoch = call(() -> redis.opsForValue().get(key));
        if (epoch != null) return epoch;
        String candidate = UUID.randomUUID().toString();
        if (Boolean.TRUE.equals(call(() -> redis.opsForValue().setIfAbsent(key, candidate))))
            return candidate;
        String current = call(() -> redis.opsForValue().get(key));
        if (current == null) throw new RedisUnavailable();
        return current;
    }

    public void invalidate(CacheRegion region) {
        if (!enabled) return;
        String token = UUID.randomUUID().toString();
        pending.put(region, token);
        rotate(region, token);
    }

    /** Failed invalidations are retried locally; old entries also have hard expiry. */
    public void retryInvalidations() {
        pending.forEach(this::rotate);
    }

    private void rotate(CacheRegion region, String token) {
        try {
            call(() -> { redis.opsForValue().set(epochKey(region), UUID.randomUUID().toString()); return true; });
            pending.remove(region, token);
        } catch (RuntimeException ex) {
            log.warn("CRM cache invalidation pending for {}", region);
        }
    }

    public void enqueue(Runnable task) {
        if (!enabled) return;
        try { executor.execute(task); }
        catch (RejectedExecutionException ex) { log.debug("CRM cache worker queue full"); }
    }

    private boolean acquire(String key, String owner) {
        return Boolean.TRUE.equals(call(() -> redis.opsForValue().setIfAbsent(lockKey(key), owner, LOCK_TTL)));
    }
    private void release(String key, String owner) {
        try { call(() -> redis.execute(RELEASE, List.of(lockKey(key)), owner)); }
        catch (RedisUnavailable ex) { /* lease expires automatically */ }
    }

    private String prefix(CacheRegion r) { return "crm:{" + namespace + ":" + r.name() + "}:"; }
    private String epochKey(CacheRegion r) { return prefix(r) + "epoch"; }
    private String key(CacheRegion r, String generation, String logical) {
        try {
            String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(logical.getBytes(StandardCharsets.UTF_8)));
            return prefix(r) + generation + ":data:" + digest;
        } catch (NoSuchAlgorithmException ex) { throw new IllegalStateException(ex); }
    }
    private String lockKey(String key) { return key + ":lock"; }
    private static <T> T call(Supplier<T> op) {
        try { return op.get(); }
        catch (DataAccessException ex) { throw new RedisUnavailable(); }
    }
    private record Hit<T>(T value, boolean fresh) {}
    private static final class RedisUnavailable extends RuntimeException {}
}
