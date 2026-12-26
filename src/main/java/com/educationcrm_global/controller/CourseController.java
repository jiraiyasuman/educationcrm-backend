package com.educationcrm_global.controller;

import com.educationcrm_global.dto.CrmDtos.*;
import com.educationcrm_global.dto.ControllerDtos.*;
import com.educationcrm_global.dto.AuthDtos;
import com.educationcrm_global.enums.*;
import com.educationcrm_global.service.*;
import com.educationcrm_global.util.CrmFormValidator;
import com.educationcrm_global.util.CustomFormValidator;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;
import com.educationcrm_global.exception.FormValidationException;

@RestController
@RequestMapping("/api/v1/courses")
public class CourseController {
private final CourseService courses;
private final CrmFormValidator validator;
public CourseController(CourseService courses, CrmFormValidator validator) {
    this.courses = courses; this.validator = validator;
}

@GetMapping
@PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE','STUDENT')")
public PageResponse<CourseView> list(
        @RequestParam(name="page", defaultValue="0") int page,
        @RequestParam(name="size", defaultValue="20") int size,
        @RequestParam(name="sort", defaultValue="name") String sort,
        @RequestParam(name="direction", defaultValue="ASC") String direction) {
    return PageResponse.from(courses.getAllCourseDetailsByPagination(
            validator.page(page, size, sort, direction, Set.of("name", "id", "updatedOn")))
            .map(CourseView::from));
}
@GetMapping("/names")
@PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE','STUDENT')")
public List<String> names() { return courses.getAllCourseNames(); }

@GetMapping("/detail")
@PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE','STUDENT')")
public CourseView detail(@RequestParam("name") String name) {
    validator.text(name, "name"); return CourseView.from(courses.getCourseDetails(name));
}
@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<CourseView> create(@RequestPart("course") CourseInput input,
        @RequestPart("image") MultipartFile image) throws IOException {
    validator.course(input, image, true);
    return ResponseEntity.status(HttpStatus.CREATED).body(CourseView.from(courses.addCourse(input, image)));
}
@PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
@PreAuthorize("hasRole('ADMIN')")
public CourseView update(@RequestParam("name") String name,
        @RequestPart("course") CourseInput input,
        @RequestPart(value="image", required=false) MultipartFile image) throws IOException {
    validator.text(name, "name"); validator.course(input, image, false);
    if (!name.strip().equals(input.name().strip())) throw new FormValidationException(
            Map.of("name", "Course name cannot be changed"));
    return CourseView.from(courses.updateCourseDetails(name, input, image));
}
@DeleteMapping
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<Void> delete(@RequestParam("name") String name) {
    validator.text(name, "name"); courses.deleteCourseDetails(name);
    return ResponseEntity.noContent().build();
}
}
