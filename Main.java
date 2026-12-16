 import java.io.IOException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

/**
 * Console user interface and entry point for the Student Skill Tracker application.
 * Displays the menu, validates user input, handles exceptions, and delegates
 * all data operations to SkillTracker.
 */
public class Main {

    private static final String DATA_FILE = "students_data.txt";

    private final SkillTracker tracker;
    private final Scanner scanner;

    /**
     * Initializes the UI with a fresh SkillTracker and console Scanner.
     */
    public Main() {
        this.tracker = new SkillTracker();
        this.scanner = new Scanner(System.in);
    }

    /**
     * Application entry point.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        Main app = new Main();
        app.run();
    }

    /**
     * Loads saved data on startup and runs the interactive menu loop until exit.
     */
    public void run() {
        System.out.println("=========================================");
        System.out.println("        STUDENT SKILL TRACKER");
        System.out.println("=========================================");
        loadStartupData();

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readIntInRange("Enter your choice (0-9): ", 0, 9);

            switch (choice) {
                case 1: handleAddStudent(); break;
                case 2: handleAddSkill(); break;
                case 3: handleUpdateSkill(); break;
                case 4: handleRemoveSkill(); break;
                case 5: handleViewStudentProfile(); break;
                case 6: handleViewAllStudents(); break;
                case 7: handleSearchBySkill(); break;
                case 8: handleTopStudentsBySkill(); break;
                case 9: handleSaveData(); break;
                case 0:
                    handleSaveData();
                    System.out.println("Exiting Student Skill Tracker. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
        scanner.close();
    }

    /**
     * Loads existing records from the data file when the program starts.
     */
    private void loadStartupData() {
        try {
            int count = tracker.loadFromFile(DATA_FILE);
            if (count > 0) {
                System.out.println("Loaded " + count + " student(s) from " + DATA_FILE + ".");
            } else {
                System.out.println("No existing data file found. Starting fresh.");
            }
        } catch (IOException e) {
            System.out.println("Error loading data file: " + e.getMessage());
        }
    }

    /**
     * Prints the main menu options to the console.
     */
    private void printMenu() {
        System.out.println("\n--------------- MAIN MENU ---------------");
        System.out.println("1. Add a student");
        System.out.println("2. Add a skill to a student");
        System.out.println("3. Update a skill's proficiency level");
        System.out.println("4. Remove a skill from a student");
        System.out.println("5. View a student's full skill profile");
        System.out.println("6. View all students (summary table)");
        System.out.println("7. Search students by skill name");
        System.out.println("8. Show top students for a skill");
        System.out.println("9. Save data to file");
        System.out.println("0. Save and Exit");
        System.out.println("-----------------------------------------");
    }

    /**
     * Prompts the user for student details and registers a new student.
     */
    private void handleAddStudent() {
        System.out.println("\n--- Add New Student ---");
        String id = readSafeNonEmptyString("Student ID (e.g., CS101): ");
        if (tracker.getStudent(id) != null) {
            System.out.println("Error: A student with ID '" + id.toUpperCase() + "' already exists.");
            return;
        }

        String name = readSafeNonEmptyString("Full Name: ");
        String department = readSafeNonEmptyString("Department (e.g., CSE): ");
        int semester = readIntInRange("Semester (1-8): ", Student.MIN_SEMESTER, Student.MAX_SEMESTER);

        Student student = new Student(id, name, department, semester);
        if (tracker.addStudent(student)) {
            System.out.println("Student '" + student.getName() + "' (" + student.getId() + ") added successfully.");
        } else {
            System.out.println("Error: Could not add student.");
        }
    }

    /**
     * Prompts for a student ID and skill details, then adds the skill to that student.
     */
    private void handleAddSkill() {
        System.out.println("\n--- Add Skill to Student ---");
        String studentId = readSafeNonEmptyString("Student ID: ");
        Student student = tracker.getStudent(studentId);
        if (student == null) {
            System.out.println("Error: Student ID '" + studentId.toUpperCase() + "' not found.");
            return;
        }

        String skillName = readSafeNonEmptyString("Skill Name (e.g., Java, Git, Public Speaking): ");
        if (student.findSkill(skillName) != null) {
            System.out.println("Error: Student already has the skill '" + skillName + "'. Use option 3 to update it.");
            return;
        }

        String category = readSkillCategory();
        int proficiency = readIntInRange("Proficiency Level (1=Beginner to 5=Expert): ",
            Skill.MIN_PROFICIENCY, Skill.MAX_PROFICIENCY);

        Skill skill = new Skill(skillName, category, proficiency);
        if (tracker.addSkillToStudent(studentId, skill)) {
            System.out.println("Added skill '" + skill.getName() + "' to " + student.getName() + ".");
        } else {
            System.out.println("Error: Could not add skill.");
        }
    }

    /**
     * Prompts for a student ID and skill name, then updates its proficiency level.
     */
    private void handleUpdateSkill() {
        System.out.println("\n--- Update Skill Proficiency ---");
        String studentId = readSafeNonEmptyString("Student ID: ");
        Student student = tracker.getStudent(studentId);
        if (student == null) {
            System.out.println("Error: Student ID '" + studentId.toUpperCase() + "' not found.");
            return;
        }

        String skillName = readSafeNonEmptyString("Skill Name to update: ");
        Skill existing = student.findSkill(skillName);
        if (existing == null) {
            System.out.println("Error: " + student.getName() + " does not have the skill '" + skillName + "'.");
            return;
        }

        System.out.println("Current level: " + existing.getProficiency() + "/5 (" + existing.getProficiencyLabel() + ")");
        int newProficiency = readIntInRange("New Proficiency Level (1-5): ",
            Skill.MIN_PROFICIENCY, Skill.MAX_PROFICIENCY);

        if (tracker.updateSkillProficiency(studentId, skillName, newProficiency)) {
            System.out.println("Updated '" + existing.getName() + "' to level " + newProficiency + "/5.");
        }
    }

    /**
     * Prompts for a student ID and skill name, then removes that skill from the student.
     */
    private void handleRemoveSkill() {
        System.out.println("\n--- Remove Skill from Student ---");
        String studentId = readSafeNonEmptyString("Student ID: ");
        Student student = tracker.getStudent(studentId);
        if (student == null) {
            System.out.println("Error: Student ID '" + studentId.toUpperCase() + "' not found.");
            return;
        }

        String skillName = readSafeNonEmptyString("Skill Name to remove: ");
        if (tracker.removeSkillFromStudent(studentId, skillName)) {
            System.out.println("Removed skill '" + skillName + "' from " + student.getName() + ".");
        } else {
            System.out.println("Error: Skill '" + skillName + "' not found for this student.");
        }
    }

    /**
     * Displays the full details and skill list of a single student.
     */
    private void handleViewStudentProfile() {
        System.out.println("\n--- Student Skill Profile ---");
        String studentId = readSafeNonEmptyString("Student ID: ");
        Student student = tracker.getStudent(studentId);
        if (student == null) {
            System.out.println("Error: Student ID '" + studentId.toUpperCase() + "' not found.");
            return;
        }

        System.out.println("\nID         : " + student.getId());
        System.out.println("Name       : " + student.getName());
        System.out.println("Department : " + student.getDepartment());
        System.out.println("Semester   : " + student.getSemester());

        List<Skill> skills = student.getSkills();
        if (skills.isEmpty()) {
            System.out.println("Skills     : (None recorded yet)");
            return;
        }

        System.out.printf("Avg Score  : %.2f / 5.00%n", student.getAverageProficiency());
        System.out.println("\nSkills:");
        System.out.printf("%-20s %-16s %-18s%n", "Skill", "Category", "Proficiency");
        System.out.println("------------------------------------------------------");
        for (Skill skill : skills) {
            String levelText = skill.getProficiency() + "/5 (" + skill.getProficiencyLabel() + ")";
            System.out.printf("%-20s %-16s %-18s%n",
                skill.getName(), skill.getCategory(), levelText);
        }
    }

    /**
     * Displays all registered students in a formatted summary table.
     */
    private void handleViewAllStudents() {
        System.out.println("\n--- All Students Summary ---");
        List<Student> allStudents = tracker.getAllStudents();
        if (allStudents.isEmpty()) {
            System.out.println("No students registered yet.");
            return;
        }

        System.out.printf("%-10s %-22s %-10s %-5s %-8s %-10s%n",
            "ID", "Name", "Dept", "Sem", "Skills", "Avg Level");
        System.out.println("---------------------------------------------------------------------");
        for (Student s : allStudents) {
            System.out.printf("%-10s %-22s %-10s %-5d %-8d %-10.2f%n",
                s.getId(), s.getName(), s.getDepartment(),
                s.getSemester(), s.getSkills().size(), s.getAverageProficiency());
        }
    }

    /**
     * Searches and displays all students who have a given skill.
     */
    private void handleSearchBySkill() {
        System.out.println("\n--- Search Students by Skill ---");
        String skillName = readSafeNonEmptyString("Enter skill name to search: ");
        List<Student> matches = tracker.searchStudentsBySkill(skillName);

        if (matches.isEmpty()) {
            System.out.println("No students found with skill '" + skillName + "'.");
            return;
        }

        System.out.println("\nStudents with skill '" + skillName + "':");
        System.out.printf("%-10s %-22s %-10s %-5s %-12s%n",
            "ID", "Name", "Dept", "Sem", "Proficiency");
        System.out.println("---------------------------------------------------------------");
        for (Student s : matches) {
            Skill skill = s.findSkill(skillName);
            System.out.printf("%-10s %-22s %-10s %-5d %d/5 (%s)%n",
                s.getId(), s.getName(), s.getDepartment(), s.getSemester(),
                skill.getProficiency(), skill.getProficiencyLabel());
        }
    }

    /**
     * Displays a leaderboard of students ranked by proficiency for a given skill.
     */
    private void handleTopStudentsBySkill() {
        System.out.println("\n--- Top Students by Skill ---");
        String skillName = readSafeNonEmptyString("Enter skill name to rank: ");
        List<Student> ranked = tracker.getTopStudentsBySkill(skillName);

        if (ranked.isEmpty()) {
            System.out.println("No students found with skill '" + skillName + "'.");
            return;
        }

        System.out.println("\nLeaderboard for '" + skillName + "':");
        System.out.printf("%-6s %-10s %-22s %-10s %-16s%n",
            "Rank", "ID", "Name", "Dept", "Proficiency");
        System.out.println("--------------------------------------------------------------------");
        for (int i = 0; i < ranked.size(); i++) {
            Student s = ranked.get(i);
            Skill skill = s.findSkill(skillName);
            System.out.printf("#%-5d %-10s %-22s %-10s %d/5 (%s)%n",
                (i + 1), s.getId(), s.getName(), s.getDepartment(),
                skill.getProficiency(), skill.getProficiencyLabel());
        }
    }

    /**
     * Saves all current student data to the configured text file.
     */
    private void handleSaveData() {
        try {
            tracker.saveToFile(DATA_FILE);
            System.out.println("Data saved successfully to " + DATA_FILE + ".");
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    /**
     * Lets the user choose a standard skill category or enter a custom one.
     *
     * @return the chosen category name
     */
    private String readSkillCategory() {
        System.out.println("Select Category:");
        System.out.println("  1. Programming");
        System.out.println("  2. Soft Skills");
        System.out.println("  3. Tools");
        System.out.println("  4. Other (enter custom)");
        int option = readIntInRange("Category choice (1-4): ", 1, 4);

        switch (option) {
            case 1: return "Programming";
            case 2: return "Soft Skills";
            case 3: return "Tools";
            default: return readSafeNonEmptyString("Enter custom category: ");
        }
    }

    /**
     * Reads a non-empty line of text that does not contain the file delimiter '|'.
     *
     * @param prompt message displayed to the user
     * @return validated non-empty string
     */
    private String readSafeNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Input cannot be empty. Please try again.");
            } else if (input.contains("|")) {
                // Disallowing '|' keeps our pipe-delimited file format from breaking
                System.out.println("Input cannot contain the '|' character. Please try again.");
            } else {
                return input;
            }
        }
    }

    /**
     * Reads an integer within [min, max], safely handling non-numeric input.
     *
     * @param prompt message displayed to the user
     * @param min    minimum accepted value (inclusive)
     * @param max    maximum accepted value (inclusive)
     * @return validated integer within the specified range
     */
    private int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = scanner.nextInt();
                // Consume the leftover newline so the next scanner.nextLine() does not skip input
                scanner.nextLine();
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number between " + min + " and " + max + ".");
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid whole number.");
                // Discard the bad token from the buffer to avoid an infinite loop
                scanner.nextLine();
            }
        }
    }
    
}
