package com.educationcrm_global.payment;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
@ConditionalOnProperty(name="crm.payment.enabled",havingValue="true")
public class PaymentReconciler {
    private static final Logger LOG=LoggerFactory.getLogger(PaymentReconciler.class);
    private final PaymentStore store;
    private final CoursePaymentService service;
    public PaymentReconciler(PaymentStore store,CoursePaymentService service) {this.store=store;this.service=service;}
    @Scheduled(initialDelay=30000,fixedDelay=30000)
    public void reconcile() {
        for(var id:store.due()) {
            try {service.scheduledCheck(id);}
            catch(RuntimeException ex) {
                LOG.warn("Payment reconciliation deferred checkoutId={} errorType={}",id,ex.getClass().getSimpleName());
                try {service.defer(id);} catch(RuntimeException ignored) {LOG.warn("Payment retry schedule unavailable checkoutId={}",id);}
            }
        }
    }
}
