package com.educationcrm_global.service.impl;

import com.educationcrm_global.dto.CrmDtos.*;
import com.educationcrm_global.dto.AuthDtos;
import com.educationcrm_global.entity.*;
import com.educationcrm_global.enums.*;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

import com.educationcrm_global.service.*;
import com.educationcrm_global.cache.*;
import com.educationcrm_global.repository.*;
import com.educationcrm_global.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Example;
import org.springframework.security.access.AccessDeniedException;
import static com.educationcrm_global.enums.UserRole.*;
import static com.educationcrm_global.service.impl.ServiceChecks.*;

@Service
public class CourseServiceImpl implements CourseService {
    private final CourseRepository courses;
    private final OrdersRepository orders;
    private final CrmAccess access;
    private final CourseImageStorage images;
    private final CourseCacheQueries cached;
    private final CacheAutoSync autoSync;

    public CourseServiceImpl(CourseRepository courses, OrdersRepository orders, CrmAccess access, CourseImageStorage images, CourseCacheQueries cached, CacheAutoSync autoSync) {
        this.courses = courses;
        this.orders = orders;
        this.access = access;
        this.images = images;
        this.cached = cached;
        this.autoSync = autoSync;
    }

    @Override
    public List<Course> getAllCourseDetails() {
        return cached.all();
    }

    @Override
    public Page<Course> getAllCourseDetailsByPagination(Pageable pageable) {
        return cached.page(page(pageable));
    }

    @Override
    public Course getCourseDetails(String courseName) {
        return cached.detail(text(courseName, "course name", 255));
    }

    @Override
    public List<String> getAllCourseNames() {
        return cached.names();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Course addCourse(CourseInput input, MultipartFile courseImg) throws IOException {
        access.current(ADMIN);
        required(input, "course");
        String title = text(input.name(), "course name", 255);
        if (courses.existsByName(title)) throw new ExistDataException("Course already exists");
        Course course = new Course();
        course.setName(title);
        created(course, access.actor(ADMIN));
        apply(course, input);
        course.setImageUrl(images.store(courseImg));
        Course saved = courses.saveAndFlush(course);
        autoSync.afterCommit(CacheRegion.CATALOG);
        return saved;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Course updateCourseDetails(String courseName, CourseInput input, MultipartFile replacementImage) throws IOException {
        access.current(ADMIN);
        Course course = find(courseName);
        required(input, "course");
        if (!course.getName().equals(text(input.name(), "course name", 255)))
            throw new ValidationException("Course name cannot be changed because orders reference it");
        apply(course, input);
        updated(course, access.actor(ADMIN));
        if (replacementImage != null && !replacementImage.isEmpty())
            course.setImageUrl(images.store(replacementImage));
        Course saved = courses.saveAndFlush(course);
        autoSync.afterCommit(CacheRegion.CATALOG);
        return saved;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCourseDetails(String courseName) {
        access.current(ADMIN);
        Course course = find(courseName);
        Orders probe = new Orders();
        probe.setCourseName(course.getName());
        if (orders.exists(Example.of(probe))) throw new ExistDataException("Cannot delete a course with orders");
        if (courses.hasPaymentIntents(course.getId())) throw new ExistDataException("Cannot delete a course with payment records");
        courses.delete(course);
        autoSync.afterCommit(CacheRegion.CATALOG);
    }

    private Course find(String name) {
        return courses.findByName(text(name, "course name", 255))
            .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
    }
    private void apply(Course course, CourseInput input) {
        BigDecimal original = money(input.originalPrice());
        BigDecimal discounted = money(input.discountedPrice());
        if (discounted.compareTo(original) > 0)
            throw new ValidationException("Discounted price cannot exceed original price");
        course.setDescription(text(input.description(), "description", 255));
        course.setOriginalPrice(original.toPlainString());
        course.setDiscountedPrice(discounted.toPlainString());
        course.setUpdatedOn(LocalDate.now(ZoneOffset.UTC).toString());
    }
}
