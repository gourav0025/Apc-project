package com.skillstream.controller;

import com.skillstream.models.Course;
import com.skillstream.repository.CourseRepository;
import com.skillstream.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/courses")
public class CourseController {

    private final CourseRepository courseRepository;
    private final AuthService authService;

    public CourseController(CourseRepository courseRepository, AuthService authService) {
        this.courseRepository = courseRepository;
        this.authService = authService;
    }

    public record CourseRequest(@NotBlank String title, @NotBlank String url, java.util.List<String> tags) {}

    @GetMapping
    public List<Course> all() {
        return courseRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                    @Valid @RequestBody CourseRequest req) {
        String token = AuthController.extractToken(authHeader);
        if (!authService.isValid(token)) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        Course c = new Course();
        c.setTitle(req.title());
        c.setUrl(req.url());
        c.setTags(req.tags());
        return ResponseEntity.ok(courseRepository.save(c));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                    @PathVariable String id) {
        String token = AuthController.extractToken(authHeader);
        if (!authService.isValid(token)) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        if (!courseRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        courseRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("deleted", id));
    }
}
