import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a student record containing academic details and a list of skills.
 * Uses an ArrayList to maintain the student's individual skills.
 */
public class Student {

    public static final int MIN_SEMESTER = 1;
    public static final int MAX_SEMESTER = 8;

    private final String id;
    private String name;
    private String department;
    private int semester;
    private final ArrayList<Skill> skills;

    /**
     * Constructs a validated Student object with an empty skill list.
     *
     * @param id         unique student ID (stored in uppercase)
     * @param name       full name of the student
     * @param department academic department (e.g., CSE, ECE)
     * @param semester   current semester (1-8)
     * @throws IllegalArgumentException if any field fails validation
     */
    public Student(String id, String name, String department, int semester) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        // Normalize ID to uppercase so "cs101" and "CS101" are treated identically
        this.id = id.trim().toUpperCase();
        setName(name);
        setDepartment(department);
        setSemester(semester);
        this.skills = new ArrayList<>();
    }

    /**
     * Returns the student's unique ID.
     *
     * @return the student ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the student's name.
     *
     * @return the student name
     */
    public String getName() {
        return name;
    }

    /**
     * Updates the student's name after validating it is not blank.
     *
     * @param name the new name
     * @throws IllegalArgumentException if name is null or blank
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        this.name = name.trim();
    }

    /**
     * Returns the student's department.
     *
     * @return the department name
     */
    public String getDepartment() {
        return department;
    }

    /**
     * Updates the student's department after validating it is not blank.
     *
     * @param department the new department name
     * @throws IllegalArgumentException if department is null or blank
     */
    public void setDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("Department cannot be empty.");
        }
        this.department = department.trim();
    }

    /**
     * Returns the student's current semester.
     *
     * @return the semester number (1-8)
     */
    public int getSemester() {
        return semester;
    }

    /**
     * Updates the student's semester after checking it is within 1-8.
     *
     * @param semester the semester number
     * @throws IllegalArgumentException if semester is outside 1-8
     */
    public void setSemester(int semester) {
        if (semester < MIN_SEMESTER || semester > MAX_SEMESTER) {
            throw new IllegalArgumentException(
                "Semester must be between " + MIN_SEMESTER + " and " + MAX_SEMESTER + "."
            );
        }
        this.semester = semester;
    }

    /**
     * Returns an unmodifiable view of the student's skills to preserve encapsulation.
     *
     * @return read-only list of the student's skills
     */
    public List<Skill> getSkills() {
        // Returning an unmodifiable view prevents external code from bypassing addSkill/removeSkill
        return Collections.unmodifiableList(skills);
    }

    /**
     * Searches for a skill by name (case-insensitive).
     *
     * @param skillName the name of the skill to look up
     * @return the matching Skill object, or null if not found
     */
    public Skill findSkill(String skillName) {
        if (skillName == null || skillName.trim().isEmpty()) {
            return null;
        }
        String target = skillName.trim();
        for (Skill skill : skills) {
            if (skill.getName().equalsIgnoreCase(target)) {
                return skill;
            }
        }
        return null;
    }

    /**
     * Adds a new skill to the student if they do not already have it.
     *
     * @param skill the Skill object to add
     * @return true if added; false if null or a skill with the same name already exists
     */
    public boolean addSkill(Skill skill) {
        if (skill == null || findSkill(skill.getName()) != null) {
            return false;
        }
        skills.add(skill);
        return true;
    }

    /**
     * Updates the proficiency level of an existing skill.
     *
     * @param skillName      the name of the skill to update
     * @param newProficiency the new proficiency level (1-5)
     * @return true if the skill was found and updated; false otherwise
     */
    public boolean updateSkillProficiency(String skillName, int newProficiency) {
        Skill existing = findSkill(skillName);
        if (existing == null) {
            return false;
        }
        existing.setProficiency(newProficiency);
        return true;
    }

    /**
     * Removes a skill from the student's profile by name (case-insensitive).
     *
     * @param skillName the name of the skill to remove
     * @return true if found and removed; false otherwise
     */
    public boolean removeSkill(String skillName) {
        Skill existing = findSkill(skillName);
        if (existing == null) {
            return false;
        }
        return skills.remove(existing);
    }

    /**
     * Calculates the student's average skill proficiency across all recorded skills.
     *
     * @return average proficiency, or 0.0 if the student has no skills
     */
    public double getAverageProficiency() {
        if (skills.isEmpty()) {
            return 0.0;
        }
        int total = 0;
        for (Skill skill : skills) {
            total += skill.getProficiency();
        }
        return (double) total / skills.size();
    }
}
