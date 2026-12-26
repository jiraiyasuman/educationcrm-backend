-- New PostgreSQL database only. Do not run against an unmanaged existing schema.

CREATE TABLE admin (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name varchar(100) NOT NULL,
    email varchar(254) NOT NULL UNIQUE,
    password varchar(255) NOT NULL,
    phone_number varchar(10),
    city varchar(100),
    ban_status boolean NOT NULL DEFAULT false,
    token_version bigint NOT NULL DEFAULT 0 CHECK (token_version >= 0),
    reset_token_hash varchar(64) UNIQUE,
    reset_expires_at timestamptz,
    CHECK ((reset_token_hash IS NULL) = (reset_expires_at IS NULL))
);

CREATE TABLE employee (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name varchar(100) NOT NULL,
    email varchar(254) NOT NULL UNIQUE,
    password varchar(255) NOT NULL,
    phone_number varchar(10),
    city varchar(100),
    ban_status boolean NOT NULL DEFAULT false,
    token_version bigint NOT NULL DEFAULT 0 CHECK (token_version >= 0),
    reset_token_hash varchar(64) UNIQUE,
    reset_expires_at timestamptz,
    CHECK ((reset_token_hash IS NULL) = (reset_expires_at IS NULL))
);

CREATE TABLE student (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name varchar(100) NOT NULL,
    email varchar(254) NOT NULL UNIQUE,
    password varchar(255) NOT NULL,
    phone_number varchar(10),
    city varchar(100),
    ban_status boolean NOT NULL DEFAULT false,
    token_version bigint NOT NULL DEFAULT 0 CHECK (token_version >= 0),
    reset_token_hash varchar(64) UNIQUE,
    reset_expires_at timestamptz,
    CHECK ((reset_token_hash IS NULL) = (reset_expires_at IS NULL))
);

CREATE TABLE course (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    created_by varchar(255) NOT NULL,
    updated_by varchar(255) NOT NULL,
    name varchar(255) NOT NULL UNIQUE,
    description varchar(255) NOT NULL,
    original_price varchar(255) NOT NULL,
    discounted_price varchar(255) NOT NULL,
    updated_on varchar(255) NOT NULL,
    image_url varchar(255) NOT NULL
);

CREATE TABLE orders (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    created_by varchar(255) NOT NULL,
    updated_by varchar(255) NOT NULL,
    course_name varchar(255) NOT NULL,
    course_amount varchar(255) NOT NULL,
    user_email varchar(255) NOT NULL,
    date_of_purchase timestamp,
    payment_id varchar(255) NOT NULL UNIQUE,
    order_id varchar(255) NOT NULL UNIQUE,
    CHECK (course_amount ~ '^[0-9]{1,17}([.][0-9]{1,2})?$')
);

CREATE TABLE employee_orders (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    created_by varchar(255) NOT NULL,
    updated_by varchar(255) NOT NULL,
    order_id varchar(255) NOT NULL UNIQUE REFERENCES orders(order_id),
    employee_email varchar(255) NOT NULL
);

CREATE TABLE feedback (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    created_by varchar(255) NOT NULL,
    updated_by varchar(255) NOT NULL,
    username varchar(255) NOT NULL,
    user_email varchar(255) NOT NULL,
    user_feedback varchar(255) NOT NULL,
    date_of_time timestamp NOT NULL,
    read_status varchar(255) NOT NULL CHECK (read_status IN ('read','unread'))
);

CREATE TABLE follow_ups (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    created_by varchar(255) NOT NULL,
    updated_by varchar(255) NOT NULL,
    phone_number varchar(255) NOT NULL,
    follow_up_date varchar(255) NOT NULL,
    employee_email varchar(255) NOT NULL,
    UNIQUE(employee_email, phone_number)
);

CREATE TABLE inquiry (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    created_by varchar(255) NOT NULL,
    updated_by varchar(255) NOT NULL,
    phone_number varchar(255) NOT NULL,
    name varchar(255) NOT NULL,
    interested_course varchar(255) NOT NULL,
    discussion varchar(255) NOT NULL,
    inquiry_type varchar(255) NOT NULL CHECK (inquiry_type IN ('Call','Mail','Website','Social Network','Friend Reference','Advertisement','Other')),
    call_type varchar(255) NOT NULL CHECK (call_type IN ('Inbound Call','Outbound Call')),
    inquiry_status varchar(255) NOT NULL CHECK (inquiry_status IN ('Interested - (follow up)','Interested - (closed)','Not Interested - (closed)','Purchased - (closed)','Others - (closed)')),
    employee_email varchar(255) NOT NULL,
    date_of_inquiry timestamp
);

CREATE TABLE banned_users (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    created_by varchar(255) NOT NULL,
    updated_by varchar(255) NOT NULL,
    name varchar(255) NOT NULL,
    email varchar(255) NOT NULL,
    password varchar(255) NOT NULL,
    city varchar(255) NOT NULL
);

CREATE TABLE admin_audit_logs (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    created_by varchar(255) NOT NULL,
    updated_by varchar(255) NOT NULL,
    admin_id uuid REFERENCES admin(id) ON DELETE SET NULL,
    action varchar(100) NOT NULL,
    entity_type varchar(50) NOT NULL,
    entity_id uuid NOT NULL
);

CREATE TABLE student_audit_logs (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    created_by varchar(255) NOT NULL,
    updated_by varchar(255) NOT NULL,
    student_id uuid REFERENCES student(id) ON DELETE SET NULL,
    action varchar(100) NOT NULL,
    entity_type varchar(50) NOT NULL,
    entity_id uuid NOT NULL
);
