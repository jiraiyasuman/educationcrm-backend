package com.educationcrm_global.repository;

import com.educationcrm_global.entity.BannedUsers;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface BannedUsersRepository extends JpaRepository<BannedUsers, UUID> {
    boolean existsByEmail(String email);
    List<BannedUsers> findByEmail(String email);
}
