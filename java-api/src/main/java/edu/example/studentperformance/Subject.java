package edu.example.studentperformance;

/**
 * Asignatura registrada en la aplicación.
 * Gson convierte esta clase a JSON y viceversa usando los nombres de los campos.
 */
public class Subject {
    private int id;
    private String name;
    private Difficulty difficulty;

    public Subject() {
    }

    public Subject(int id, String name, Difficulty difficulty) {
        this.id = id;
        this.name = validateName(name);
        this.difficulty = validateDifficulty(difficulty);
    }

    public Subject(int id, String name, String difficulty) {
        this(id, name, Difficulty.from(difficulty));
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = validateName(name);
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = validateDifficulty(difficulty);
    }

    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject name is required");
        }
        return name;
    }

    private static Difficulty validateDifficulty(Difficulty difficulty) {
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty must be EASY, MEDIUM or HARD");
        }
        return difficulty;
    }
}
