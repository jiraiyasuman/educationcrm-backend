package com.educationcrm_global.service;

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

public interface CourseService {
    List<Course> getAllCourseDetails();
    Page<Course> getAllCourseDetailsByPagination(Pageable pageable);
    Course getCourseDetails(String courseName);
    List<String> getAllCourseNames();
    Course addCourse(CourseInput input, MultipartFile courseImg) throws IOException;
    Course updateCourseDetails(String courseName, CourseInput input, MultipartFile replacementImage) throws IOException;
    void deleteCourseDetails(String courseName);
}
