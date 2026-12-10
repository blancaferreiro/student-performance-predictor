package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementación en memoria del repositorio de estudiantes, pensada para
 * pruebas unitarias independientes de MySQL.
 */
public class InMemoryStudentRepository implements Repository<Student, Integer> {

    private final Map<Integer, Student> students = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Student create(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student is required");
        }

        if (student.getId() <= 0) {
            student.setId(nextId++);
        } else {
            nextId = Math.max(nextId, student.getId() + 1);
        }

        students.put(student.getId(), student);
        return student;
    }

    @Override
    public Student findById(Integer id) {
        if (id == null) {
            return null;
        }
        return students.get(id);
    }

    @Override
    public List<Student> findAll() {
        return new ArrayList<>(students.values());
    }

    @Override
    public Student update(Integer id, Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student is required");
        }

        if (id == null || !students.containsKey(id)) {
            return null;
        }

        student.setId(id);
        students.put(id, student);
        return student;
    }

    @Override
    public boolean delete(Integer id) {
        if (id == null) {
            return false;
        }
        return students.remove(id) != null;
    }
}
