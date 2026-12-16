import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/**
 * Core manager class that stores all students and implements business logic
 * such as adding/updating skills, searching, ranking, and file persistence.
 * Uses a HashMap for fast O(1) lookup by student ID.
 */
public class SkillTracker {

    private static final String DELIMITER = "|";
    private final HashMap<String, Student> students;

    /**
     * Initializes an empty SkillTracker.
     */
    public SkillTracker() {
        this.students = new HashMap<>();
    }

    /**
     * Normalizes a student ID for consistent HashMap lookups.
     *
     * @param id raw student ID string
     * @return trimmed uppercase ID, or empty string if null
     */
    private String normalizeId(String id) {
        return id == null ? "" : id.trim().toUpperCase();
    }

    /**
     * Adds a new student if the student ID is not already registered.
     *
     * @param student the Student object to register
     * @return true if added successfully; false if null or duplicate ID exists
     */
    public boolean addStudent(Student student) {
        if (student == null) {
            return false;
        }
        String key = normalizeId(student.getId());
        if (students.containsKey(key)) {
            return false;
        }
        students.put(key, student);
        return true;
    }

    /**
     * Retrieves a student by their ID.
     *
     * @param studentId the student ID to look up
     * @return the matching Student object, or null if not found
     */
    public Student getStudent(String studentId) {
        return students.get(normalizeId(studentId));
    }

    /**
     * Adds a skill to an existing student.
     *
     * @param studentId the target student's ID
     * @param skill     the Skill to add
     * @return true if added; false if student does not exist or skill is a duplicate
     */
    public boolean addSkillToStudent(String studentId, Skill skill) {
        Student student = getStudent(studentId);
        if (student == null) {
            return false;
        }
        return student.addSkill(skill);
    }

    /**
     * Updates an existing skill's proficiency level for a specific student.
     *
     * @param studentId      the target student's ID
     * @param skillName      the skill name to update
     * @param newProficiency the new proficiency level (1-5)
     * @return true if updated; false if student or skill was not found
     */
    public boolean updateSkillProficiency(String studentId, String skillName, int newProficiency) {
        Student student = getStudent(studentId);
        if (student == null) {
            return false;
        }
        return student.updateSkillProficiency(skillName, newProficiency);
    }

    /**
     * Removes a skill from a specific student.
     *
     * @param studentId the target student's ID
     * @param skillName the skill name to remove
     * @return true if removed; false if student or skill was not found
     */
    public boolean removeSkillFromStudent(String studentId, String skillName) {
        Student student = getStudent(studentId);
        if (student == null) {
            return false;
        }
        return student.removeSkill(skillName);
    }

    /**
     * Returns all registered students sorted alphabetically by their ID.
     *
     * @return sorted list of all students
     */
    public List<Student> getAllStudents() {
        ArrayList<Student> list = new ArrayList<>(students.values());
        list.sort(Comparator.comparing(Student::getId));
        return list;
    }

    /**
     * Finds all students who possess the specified skill (case-insensitive).
     *
     * @param skillName the skill name to search for
     * @return list of matching students sorted by student ID
     */
    public List<Student> searchStudentsBySkill(String skillName) {
        ArrayList<Student> matches = new ArrayList<>();
        if (skillName == null || skillName.trim().isEmpty()) {
            return matches;
        }
        for (Student student : students.values()) {
            if (student.findSkill(skillName) != null) {
                matches.add(student);
            }
        }
        matches.sort(Comparator.comparing(Student::getId));
        return matches;
    }

    /**
     * Returns students who have the given skill, ranked from highest to lowest
     * proficiency. Ties are broken alphabetically by student name.
     *
     * @param skillName the skill name to rank students by
     * @return ranked list of matching students
     */
    public List<Student> getTopStudentsBySkill(String skillName) {
        List<Student> matches = searchStudentsBySkill(skillName);
        matches.sort((s1, s2) -> {
            int p1 = s1.findSkill(skillName).getProficiency();
            int p2 = s2.findSkill(skillName).getProficiency();
            // Compare p2 to p1 for descending order (5 down to 1)
            int proficiencyComparison = Integer.compare(p2, p1);
            if (proficiencyComparison != 0) {
                return proficiencyComparison;
            }
            return s1.getName().compareToIgnoreCase(s2.getName());
        });
        return matches;
    }

    /**
     * Saves all students and their skills to a plain-text pipe-delimited file.
     * Format:
     *   STUDENT|id|name|department|semester
     *   SKILL|studentId|skillName|category|proficiency
     *
     * @param filePath path to the output file
     * @throws IOException if an I/O error occurs while writing the file
     */
    public void saveToFile(String filePath) throws IOException {
        // try-with-resources guarantees the writer is closed even if an exception occurs
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Student student : getAllStudents()) {
                writer.write(String.join(DELIMITER,
                    "STUDENT",
                    student.getId(),
                    student.getName(),
                    student.getDepartment(),
                    String.valueOf(student.getSemester())
                ));
                writer.newLine();

                for (Skill skill : student.getSkills()) {
                    writer.write(String.join(DELIMITER,
                        "SKILL",
                        student.getId(),
                        skill.getName(),
                        skill.getCategory(),
                        String.valueOf(skill.getProficiency())
                    ));
                    writer.newLine();
                }
            }
        }
    }

    /**
     * Loads students and their skills from a pipe-delimited file.
     * If the file does not exist yet, leaves the tracker empty and returns 0.
     *
     * @param filePath path to the input file
     * @return the number of student records loaded
     * @throws IOException if an I/O error occurs while reading the file
     */
    public int loadFromFile(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            return 0;
        }

        students.clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                parseRecordLine(line);
            }
        }
        return students.size();
    }

    /**
     * Parses a single line from the data file and inserts it into the tracker.
     * Corrupted or malformed lines are skipped safely instead of crashing startup.
     *
     * @param line a raw line read from the data file
     */
    private void parseRecordLine(String line) {
        // Escape '|' because split() takes a regex where '|' means logical OR
        String[] parts = line.split("\\|", -1);
        try {
            if ("STUDENT".equals(parts[0]) && parts.length == 5) {
                int semester = Integer.parseInt(parts[4]);
                Student student = new Student(parts[1], parts[2], parts[3], semester);
                addStudent(student);
            } else if ("SKILL".equals(parts[0]) && parts.length == 5) {
                int proficiency = Integer.parseInt(parts[4]);
                Skill skill = new Skill(parts[2], parts[3], proficiency);
                addSkillToStudent(parts[1], skill);
            }
        } catch (IllegalArgumentException e) {
            // Catches both NumberFormatException and validation errors on bad lines
            System.out.println("Warning: Skipped malformed data line -> " + line);
        }
    }
}
