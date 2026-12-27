package com.educationcrm_global.repository;

import com.educationcrm_global.entity.Course;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
@Repository
public interface CourseRepository extends JpaRepository<Course, UUID> {
    Optional<Course> findByName(String name);
    boolean existsByName(String name);
    @org.springframework.data.jpa.repository.Query(value="SELECT EXISTS(SELECT 1 FROM course_payment WHERE course_id=:courseId)",nativeQuery=true)
    boolean hasPaymentIntents(@org.springframework.data.repository.query.Param("courseId") UUID courseId);
}
