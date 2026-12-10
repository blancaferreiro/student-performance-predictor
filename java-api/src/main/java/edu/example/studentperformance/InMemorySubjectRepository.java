package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementación en memoria del repositorio de asignaturas, pensada para
 * pruebas unitarias independientes de MySQL.
 */
public class InMemorySubjectRepository implements Repository<Subject, Integer> {

    private final Map<Integer, Subject> subjects = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Subject create(Subject subject) {
        if (subject == null) {
            throw new IllegalArgumentException("Subject is required");
        }

        if (subject.getId() <= 0) {
            subject.setId(nextId++);
        } else {
            nextId = Math.max(nextId, subject.getId() + 1);
        }

        subjects.put(subject.getId(), subject);
        return subject;
    }

    @Override
    public Subject findById(Integer id) {
        if (id == null) {
            return null;
        }
        return subjects.get(id);
    }

    @Override
    public List<Subject> findAll() {
        return new ArrayList<>(subjects.values());
    }

    @Override
    public Subject update(Integer id, Subject subject) {
        if (subject == null) {
            throw new IllegalArgumentException("Subject is required");
        }

        if (id == null || !subjects.containsKey(id)) {
            return null;
        }

        subject.setId(id);
        subjects.put(id, subject);
        return subject;
    }

    @Override
    public boolean delete(Integer id) {
        if (id == null) {
            return false;
        }
        return subjects.remove(id) != null;
    }

    public boolean existsById(long id) {
        return subjects.containsKey((int) id);
    }

    public boolean existsByName(String name) {
        if (name == null) {
            return false;
        }

        for (Subject subject : subjects.values()) {
            if (name.equalsIgnoreCase(subject.getName())) {
                return true;
            }
        }

        return false;
    }
}
