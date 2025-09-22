package com.skillstream.config;

import com.skillstream.models.Course;
import com.skillstream.models.User;
import com.skillstream.repository.CourseRepository;
import com.skillstream.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataLoader {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public DataLoader(CourseRepository courseRepository, UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    @PostConstruct
    public void load() {
        if (userRepository.count() == 0) {
            User u = new User();
            u.setUsername("admin");
            u.setPassword("admin");
            userRepository.save(u);
        }

        if (courseRepository.count() == 0) {
            Course c1 = new Course(); c1.setTitle("Spring Boot Basics"); c1.setUrl("https://spring.io"); c1.setTags(List.of("java","spring"));
            Course c2 = new Course(); c2.setTitle("React Fundamentals"); c2.setUrl("https://reactjs.org"); c2.setTags(List.of("react","frontend"));
            Course c3 = new Course(); c3.setTitle("MongoDB for Beginners"); c3.setUrl("https://www.mongodb.com"); c3.setTags(List.of("mongodb","database"));
            courseRepository.saveAll(List.of(c1,c2,c3));
        }
    }
}
