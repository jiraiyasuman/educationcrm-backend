package com.educationcrm_global.controller;

import com.educationcrm_global.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.nio.file.*;
import java.time.Duration;

@RestController
@RequestMapping("/uploads")
public class CourseImageController {
    private final Path directory;
    public CourseImageController(@Value("${crm.upload.directory:./uploads}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }
    @GetMapping("/{filename}")
    public ResponseEntity<Resource> image(@PathVariable("filename") String filename) {
        // The upload service generates UUID-named, re-encoded PNG files.
        if (!filename.matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.png"))
            throw new ResourceNotFoundException("Image not found");
        Path target = directory.resolve(filename).normalize();
        if (!target.startsWith(directory) || !Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS))
            throw new ResourceNotFoundException("Image not found");
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG)
                .header("X-Content-Type-Options","nosniff")
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)).cachePublic())
                .body(new FileSystemResource(target));
    }
}
