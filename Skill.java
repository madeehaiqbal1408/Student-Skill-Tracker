/**
 * Represents a single skill possessed by a student, including its name,
 * category (e.g., Programming, Soft Skills, Tools), and proficiency level (1-5).
 */
public class Skill {

    public static final int MIN_PROFICIENCY = 1;
    public static final int MAX_PROFICIENCY = 5;

    private final String name;
    private String category;
    private int proficiency;

    /**
     * Constructs a validated Skill object.
     *
     * @param name        the name of the skill (must not be empty)
     * @param category    the category of the skill (must not be empty)
     * @param proficiency the proficiency level from 1 (Beginner) to 5 (Expert)
     * @throws IllegalArgumentException if any argument fails validation
     */
    public Skill(String name, String category, int proficiency) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Skill name cannot be empty.");
        }
        this.name = name.trim();
        setCategory(category);
        setProficiency(proficiency);
    }

    /**
     * Returns the skill name.
     *
     * @return the skill name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the skill category.
     *
     * @return the skill category
     */
    public String getCategory() {
        return category;
    }

    /**
     * Updates the skill category after validating that it is not empty.
     *
     * @param category the new category name
     * @throws IllegalArgumentException if category is null or blank
     */
    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Skill category cannot be empty.");
        }
        this.category = category.trim();
    }

    /**
     * Returns the numeric proficiency level (1-5).
     *
     * @return the proficiency level
     */
    public int getProficiency() {
        return proficiency;
    }

    /**
     * Updates the proficiency level after checking that it is within 1 to 5.
     *
     * @param proficiency the new proficiency level (1-5)
     * @throws IllegalArgumentException if proficiency is outside 1-5
     */
    public void setProficiency(int proficiency) {
        if (proficiency < MIN_PROFICIENCY || proficiency > MAX_PROFICIENCY) {
            throw new IllegalArgumentException(
                "Proficiency must be between " + MIN_PROFICIENCY + " and " + MAX_PROFICIENCY + "."
            );
        }
        this.proficiency = proficiency;
    }

    /**
     * Returns a human-readable label corresponding to the numeric proficiency level.
     *
     * @return the descriptive label (Beginner through Expert)
     */
    public String getProficiencyLabel() {
        switch (proficiency) {
            case 1: return "Beginner";
            case 2: return "Elementary";
            case 3: return "Intermediate";
            case 4: return "Advanced";
            case 5: return "Expert";
            default: return "Unknown";
        }
    }

    /**
     * Returns a formatted string representation of this skill.
     *
     * @return formatted skill details
     */
    @Override
    public String toString() {
        return String.format("%s [%s] - %d/5 (%s)",
            name, category, proficiency, getProficiencyLabel());
    }
}
