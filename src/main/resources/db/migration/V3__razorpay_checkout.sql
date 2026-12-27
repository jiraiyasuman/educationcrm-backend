-- Durable payment intent; one payable Razorpay order per student / course.
CREATE TABLE course_payment (
    id uuid PRIMARY KEY,
    student_id uuid NOT NULL REFERENCES student(id) ON DELETE RESTRICT,
    course_id uuid NOT NULL REFERENCES course(id) ON DELETE RESTRICT,
    student_email varchar(254) NOT NULL,
    course_name varchar(255) NOT NULL,
    amount_paise bigint NOT NULL CHECK (amount_paise >= 100 AND amount_paise <= 100000000),
    currency varchar(3) NOT NULL CHECK (currency = 'INR'),
    gateway_order_id varchar(80) UNIQUE,
    gateway_payment_id varchar(80) UNIQUE,
    state varchar(20) NOT NULL CHECK (state IN ('PENDING','CONFIRMED','REVIEW')),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    next_check_at timestamptz NOT NULL DEFAULT now(),
    UNIQUE(student_id, course_id),
    CHECK (state <> 'CONFIRMED' OR (gateway_order_id IS NOT NULL AND gateway_payment_id IS NOT NULL))
);
CREATE INDEX course_payment_reconcile_idx ON course_payment(next_check_at)
    WHERE state = 'PENDING' AND gateway_order_id IS NOT NULL;
