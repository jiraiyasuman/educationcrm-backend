package com.educationcrm_global.repository;

import java.util.Optional;
import java.util.UUID;

import com.educationcrm_global.entity.Account;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.query.Param;

@NoRepositoryBean
public interface AccountRepository<T extends Account>
        extends JpaRepository<T, UUID> {

    Optional<T> findByEmail(String email);

    boolean existsByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT a FROM #{#entityName} a
        WHERE a.email = :email
        """)
    Optional<T> lockByEmail(
        @Param("email") String email
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT a FROM #{#entityName} a
        WHERE a.resetTokenHash = :hash
        """)
    Optional<T> lockByResetTokenHash(
        @Param("hash") String hash
    );
}