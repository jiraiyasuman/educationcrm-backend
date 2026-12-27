package com.educationcrm_global.payment;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.RowMapper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PaymentStore {
    public record Intent(UUID id, UUID studentId, UUID courseId, String email, String course,
                         long amount, String orderId, String paymentId, String state) {}
    private final JdbcTemplate jdbc;
    private static final RowMapper<Intent> ROW = (rs,n) -> new Intent(
        rs.getObject("id",UUID.class),rs.getObject("student_id",UUID.class),rs.getObject("course_id",UUID.class),
        rs.getString("student_email"),rs.getString("course_name"),rs.getLong("amount_paise"),
        rs.getString("gateway_order_id"),rs.getString("gateway_payment_id"),rs.getString("state"));
    public PaymentStore(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    public void insert(UUID student,UUID course,String email,String name,long paise) {
        jdbc.update("""
            INSERT INTO course_payment(id,student_id,course_id,student_email,course_name,amount_paise,currency,state)
            VALUES (?,?,?,?,?,?,'INR','PENDING') ON CONFLICT(student_id,course_id) DO NOTHING
            """,UUID.randomUUID(),student,course,email,name,paise);
    }
    public Optional<Intent> lockPair(UUID student, UUID course) {
        return jdbc.query("SELECT * FROM course_payment WHERE student_id=? AND course_id=? FOR UPDATE",ROW,student,course).stream().findFirst();
    }
    public Optional<Intent> lockId(UUID id) {
        return jdbc.query("SELECT * FROM course_payment WHERE id=? FOR UPDATE",ROW,id).stream().findFirst();
    }
    public Optional<Intent> lockDue(UUID id) {
        return jdbc.query("SELECT * FROM course_payment WHERE id=? AND state='PENDING' AND gateway_order_id IS NOT NULL AND next_check_at<=now() FOR UPDATE SKIP LOCKED",ROW,id).stream().findFirst();
    }
    public Optional<Intent> lockGateway(String orderId) {
        return jdbc.query("SELECT * FROM course_payment WHERE gateway_order_id=? FOR UPDATE",ROW,orderId).stream().findFirst();
    }
    public void bind(UUID id,String gatewayOrder) {
        jdbc.update("UPDATE course_payment SET gateway_order_id=?,updated_at=now(),next_check_at=now()+interval '1 minute' WHERE id=?",gatewayOrder,id);
    }
    public void confirm(UUID id,String payment) {
        jdbc.update("UPDATE course_payment SET gateway_payment_id=?,state='CONFIRMED',updated_at=now() WHERE id=?",payment,id);
    }
    public void review(UUID id) {
        jdbc.update("UPDATE course_payment SET state='REVIEW',updated_at=now() WHERE id=?",id);
    }
    public void defer(UUID id) {
        jdbc.update("UPDATE course_payment SET next_check_at=now()+CASE WHEN created_at>now()-interval '1 hour' THEN interval '1 minute' WHEN created_at>now()-interval '1 day' THEN interval '15 minutes' ELSE interval '6 hours' END WHERE id=? AND state='PENDING'",id);
    }
    public List<UUID> due() {
        return jdbc.query("SELECT id FROM course_payment WHERE state='PENDING' AND gateway_order_id IS NOT NULL AND next_check_at<=now() ORDER BY next_check_at LIMIT 20",(rs,n)->rs.getObject(1,UUID.class));
    }
    public boolean courseHasIntent(UUID courseId) {
        return Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM course_payment WHERE course_id=?)",Boolean.class,courseId));
    }
}
