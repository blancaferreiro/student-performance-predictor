
package edu.example.studentperformance;

import java.util.List;

public class SubjectService {

    private final SubjectRepository repository;

    public SubjectService(SubjectRepository repository) {
        this.repository = repository;
    }

    public List<Subject> getAllSubjects() {
        return repository.findAll();
    }

    public Subject getSubjectById(int id) {
        Subject subject = repository.findById(id);

        if (subject == null) {
            throw new IllegalArgumentException("Subject not found");
        }

        return subject;
    }

    public Subject createSubject(Subject input) {
        validateSubject(input);

        String name = input.getName().trim();

        if (repository.existsByName(name)) {
            throw new IllegalArgumentException(
                    "A subject with that name already exists"
            );
        }

        return repository.create(
                new Subject(0, name, input.getDifficulty())
        );
    }

    public Subject updateSubject(int id, Subject input) {
        validateSubject(input);

        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Subject not found");
        }

        String name = input.getName().trim();

        if (repository.existsByName(name)) {
            Subject existing = repository.findById(id);

            if (!existing.getName().equalsIgnoreCase(name)) {
                throw new IllegalArgumentException(
                        "A subject with that name already exists"
                );
            }
        }

        Subject updated = repository.update(
                id,
                new Subject(id, name, input.getDifficulty())
        );

        if (updated == null) {
            throw new IllegalArgumentException("Subject not found");
        }

        return updated;
    }

    public void deleteSubject(int id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Subject not found");
        }

        if (repository.hasEnrollments(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete a subject that has associated enrollments"
            );
        }

        if (!repository.delete(id)) {
            throw new IllegalArgumentException("Subject not found");
        }
    }

    private void validateSubject(Subject input) {
        if (input == null || input.getName() == null
                || input.getName().isBlank()) {
            throw new IllegalArgumentException("Subject name is required");
        }

        if (input.getDifficulty() == null) {
            throw new IllegalArgumentException(
                    "Difficulty must be EASY, MEDIUM or HARD"
            );
        }
    }
}
