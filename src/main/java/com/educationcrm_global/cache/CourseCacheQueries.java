package com.educationcrm_global.cache;

import com.educationcrm_global.entity.Course;
import com.educationcrm_global.exception.ResourceNotFoundException;
import com.educationcrm_global.repository.CourseRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class CourseCacheQueries {
    private final CourseRepository repository;
    private final RedisSWRCache cache;
    public CourseCacheQueries(CourseRepository repository, RedisSWRCache cache) {
        this.repository = repository;
        this.cache = cache;
    }
    public List<Course> all() {
        return cache.get(CacheRegion.CATALOG, "all", new TypeReference<List<Course>>() {},
                repository::findAll);
    }
    public List<String> names() {
        return cache.get(CacheRegion.CATALOG, "names", new TypeReference<List<String>>() {},
                () -> repository.findAll().stream().map(Course::getName).toList());
    }
    public Course detail(String name) {
        return cache.get(CacheRegion.CATALOG, "detail:" + name, new TypeReference<Course>() {},
                () -> repository.findByName(name)
                        .orElseThrow(() -> new ResourceNotFoundException("Course not found")));
    }
    public Page<Course> page(Pageable pageable) {
        // Restrict the cache to bounded common page/sort combinations.
        if (pageable.isUnpaged() || pageable.getPageNumber() >= 10 ||
                !List.of(10, 20, 50).contains(pageable.getPageSize()) ||
                !(pageable.getSort().isUnsorted() ||
                    pageable.getSort().equals(Sort.by("name")) ||
                    pageable.getSort().equals(Sort.by(Sort.Direction.DESC, "name"))))
            return repository.findAll(pageable);
        String key = "page:" + pageable.getPageNumber() + ":" + pageable.getPageSize()
                + ":" + pageable.getSort();
        CoursePage payload = cache.get(CacheRegion.CATALOG, key, new TypeReference<CoursePage>() {},
                () -> {
                    Page<Course> result = repository.findAll(pageable);
                    return new CoursePage(result.getContent(), result.getTotalElements());
                });
        return new PageImpl<>(payload.content(), pageable, payload.total());
    }
    public void warmDefaults() {
        page(PageRequest.of(0, 20, Sort.by("name")));
        names();
    }
    public record CoursePage(List<Course> content, long total) {}
}
