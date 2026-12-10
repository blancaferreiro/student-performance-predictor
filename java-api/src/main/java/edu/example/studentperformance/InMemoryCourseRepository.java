package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementación en memoria del repositorio de cursos académicos, pensada para
 * pruebas unitarias independientes de MySQL.
 */
public class InMemoryCourseRepository implements Repository<Course, Integer> {

    private final Map<Integer, Course> courses = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Course create(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course is required");
        }

        if (course.getId() <= 0) {
            course.setId(nextId++);
        } else {
            nextId = Math.max(nextId, course.getId() + 1);
        }

        courses.put(course.getId(), course);
        return course;
    }

    @Override
    public Course findById(Integer id) {
        if (id == null) {
            return null;
        }
        return courses.get(id);
    }

    @Override
    public List<Course> findAll() {
        return new ArrayList<>(courses.values());
    }

    @Override
    public Course update(Integer id, Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course is required");
        }

        if (id == null || !courses.containsKey(id)) {
            return null;
        }

        course.setId(id);
        courses.put(id, course);
        return course;
    }

    @Override
    public boolean delete(Integer id) {
        if (id == null) {
            return false;
        }
        return courses.remove(id) != null;
    }

    public boolean existsByName(String name) {
        if (name == null) {
            return false;
        }

        for (Course course : courses.values()) {
            if (name.equalsIgnoreCase(course.getName())) {
                return true;
            }
        }

        return false;
    }

    public boolean existsByNameAndIdNot(String name, int id) {
        if (name == null) {
            return false;
        }

        for (Course course : courses.values()) {
            if (course.getId() != id
                    && name.equalsIgnoreCase(course.getName())) {
                return true;
            }
        }

        return false;
    }

    public boolean hasEnrollments(int courseId) {
        return false;
    }
}
