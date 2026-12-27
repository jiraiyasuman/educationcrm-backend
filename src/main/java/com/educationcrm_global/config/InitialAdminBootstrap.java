package com.educationcrm_global.config;

import com.educationcrm_global.dto.AuthDtos;
import com.educationcrm_global.enums.UserRole;
import com.educationcrm_global.repository.AdminRepository;
import com.educationcrm_global.service.AuthService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(
	    name = "crm.bootstrap-admin.enabled",
	    havingValue = "true",
	    matchIfMissing = false
	)
public class InitialAdminBootstrap implements ApplicationRunner {
	private Logger logger = LoggerFactory.getLogger(InitialAdminBootstrap.class);
    private final AdminRepository admins;
    private final AuthService auth;
    private final JdbcTemplate jdbc;
    private final AuthDtos.RegisterRequest request;
    public InitialAdminBootstrap(AdminRepository admins, AuthService auth, JdbcTemplate jdbc,
            @Value("${ADMIN_BOOTSTRAP_NAME}") String name,
            @Value("${ADMIN_BOOTSTRAP_EMAIL}") String email,
            @Value("${ADMIN_BOOTSTRAP_PASSWORD}") String password,
            @Value("${ADMIN_BOOTSTRAP_PHONENO}") String phone,
            @Value("${ADMIN_BOOTSTRAP_CITY}") String city) {
        this.admins = admins;
        this.auth = auth;
        this.jdbc = jdbc;
        this.request = new AuthDtos.RegisterRequest(name, email, password, phone, city);
        logger.info("InitialAdminBootstrap bean initialized");
    }
    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        jdbc.execute("LOCK TABLE admin IN SHARE ROW EXCLUSIVE MODE");
        if (admins.count() != 0)
            throw new IllegalStateException("Initial administrator already exists; disable bootstrap");
        auth.register(UserRole.ADMIN, request);
    }
}
