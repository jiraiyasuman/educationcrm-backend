package com.educationcrm_global.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class CacheAutoSync {
    private static final Logger log = LoggerFactory.getLogger(CacheAutoSync.class);
    private final RedisSWRCache cache;
    private final CourseCacheQueries catalog;
    private final SalesCacheQueries reports;

    public CacheAutoSync(RedisSWRCache cache, CourseCacheQueries catalog, SalesCacheQueries reports) {
        this.cache = cache;
        this.catalog = catalog;
        this.reports = reports;
    }

    /** Call inside a transactional mutation; rollbacks do not invalidate caches. */
    public void afterCommit(CacheRegion region) {
        if (!cache.enabled()) return;
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            if (!TransactionSynchronizationManager.isSynchronizationActive())
                throw new IllegalStateException("Cache invalidation requires transaction synchronization");
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { committed(region); }
            });
        } else {
            committed(region);
        }
    }

    private void committed(CacheRegion region) {
        // Database has committed. Rotate first, then reload on a separate worker.
        cache.invalidate(region);
        cache.enqueue(() -> warm(region));
    }

    @Scheduled(initialDelayString = "${crm.cache.sync.initial-delay-ms:30000}",
               fixedDelayString = "${crm.cache.sync.interval-ms:60000}")
    public void scheduledSync() {
        if (!cache.enabled()) return;
        cache.retryInvalidations();
        warm(CacheRegion.CATALOG);
        warm(CacheRegion.SALES_REPORTS);
    }

    private void warm(CacheRegion region) {
        try {
            if (region == CacheRegion.CATALOG) catalog.warmDefaults();
            else reports.warmDefaults();
        } catch (RuntimeException ex) {
            // A later schedule or user read can retry a failed warm-up.
            log.warn("CRM cache warm-up deferred for {}", region);
        }
    }
}
