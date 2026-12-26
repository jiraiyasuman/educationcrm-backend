package com.educationcrm_global.auth;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import java.time.*;
import java.util.*;

@Service
public class RedisSecurityStore {
    private static final DefaultRedisScript<Long> WINDOW = new DefaultRedisScript<>("""
        local t = redis.call('TIME')
        local now = tonumber(t[1]) * 1000 + math.floor(tonumber(t[2]) / 1000)
        redis.call('ZREMRANGEBYSCORE', KEYS[1], '-inf', now - 60000)
        if redis.call('ZCARD', KEYS[1]) >= 10 then
          local oldest = redis.call('ZRANGE', KEYS[1], 0, 0, 'WITHSCORES')
          return math.max(1, math.ceil((tonumber(oldest[2]) + 60000 - now) / 1000))
        end
        redis.call('ZADD', KEYS[1], now, ARGV[1])
        redis.call('PEXPIRE', KEYS[1], 60000)
        return 0
        """, Long.class);
    private final StringRedisTemplate redis;

    public RedisSecurityStore(StringRedisTemplate redis) { this.redis = redis; }

    // 0 = allowed; positive = Retry-After seconds.
    public long retryAfter(String key) {
        Long result = redis.execute(WINDOW, List.of("crm:rl:" + key), UUID.randomUUID().toString());
        if (result == null) throw new IllegalStateException("Redis did not return a rate-limit result");
        io.micrometer.core.instrument.Metrics.counter("crm.auth.rate.limit", "result", result == 0 ? "allowed" : "rejected").increment();
        return result;
    }

    public boolean isBlacklisted(String jti) {
        Boolean result = redis.hasKey("crm:jwt:revoked:" + jti);
        if (result == null) throw new IllegalStateException("Redis did not return revocation status");
        return result;
    }

    public void blacklist(AccountPrincipal principal) {
        Duration ttl = Duration.between(Instant.now(), principal.expiresAt());
        if (!ttl.isNegative() && !ttl.isZero()) {
            redis.opsForValue().set("crm:jwt:revoked:" + principal.jti(), "1",
                Duration.ofMillis(Math.max(1, ttl.toMillis() + 1)));
        }
    }
}
