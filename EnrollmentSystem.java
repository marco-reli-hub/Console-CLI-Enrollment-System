/* ===============================================================================================================================
 * STUDENT ENROLLMENT SYSTEM BY SCOMPLEX
 * ===============================================================================================================================
 *
 * PURPOSE:
 * This program is a console-based student enrollment system. It allows an administrator to:
 *   - Register students
 *   - Add courses
 *   - Record completed courses
 *   - Enroll students in courses
 *   - Place students on a waitlist when a course is full
 *   - Drop students from courses
 *   - Promote waitlisted students when a seat becomes available
 *   - Undo recent enrollment-related actions
 *   - Search and sort student/course records
 *
 * DATA STRUCTURES USED:
 *   ArrayList / List       - Stores students, courses, enrollments, and temporary sorted lists.
 *   HashMap                - Provides fast lookup of students by ID and courses by course code.
 *   LinkedList (Queue)     - Stores enrollment requests in first-in, first-out (FIFO) order.
 *   PriorityQueue          - Used as a waitlist; higher-year students receive priority.
 *   Stack                  - Stores recent actions so the user can undo the last action.
 *   Merge Sort             - Sorts students and courses by name, ID, timestamp, etc.
 *   Linear Search          - Searches for students by name and checks course rosters/waitlists.
 *   Recursion              - Checks course prerequisites, including prerequisites of prerequisites.
 *
 * HOW TO RUN:
 *   1. Open Command Prompt
 *   2. Navigate to the project folder:
 *        cd C:\Users\file_location\SComplexEnrollmentSystem
 *   3. Compile the program:
 *        javac EnrollmentSystem.java
 *   4. Run the program with the SQLite JDBC driver:
 *        java -cp ".;sqlite-jdbc-3.54.1.0.jar" EnrollmentSystem
 * =============================================================================================================================== */


// Imports SQL-related classes used to connect and manage the SQLite database.
import java.sql.*;

//Imports Java collection classes like List, ArrayList, HashMap, Queue, Stack, Scanner, etc.
import java.util.*;

//Imports date/time classes used to create and format timestamps.
import java.time.ZoneId;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;



public class EnrollmentSystem 
{
	// ========================================================================================================================================================
    //  MAIN MENU
    // ========================================================================================================================================================
    public static void main(String[] args) {
    	
    	// Opens the SQLite database and loads saved students, courses, enrollments, and waitlists.
        try {
            openDatabase();
            loadFromDatabase();
        } catch (SQLException e) {
        	// If the database cannot be opened, show an error and stop the program.
            System.out.println(" Could not open database: " + e.getMessage());
            return;
        }

        // Displays the main menu repeatedly until the user chooses exit.
        while (true) {
        	System.out.println();
        	System.out.println(" ===================================================================================================================");
            System.out.println("                                             STUDENT ENROLLMENT SYSTEM");
            System.out.println(" ===================================================================================================================");
            System.out.println("  [1] Student & Course Management");
            System.out.println("  [2] Enroll in a Course");
            System.out.println("  [3] Drop a Course");
            System.out.println("  [4] Undo Last Action");
            System.out.println("  [5] Search & Filter");
            System.out.println("  [6] Sort Roster / Waitlist");
            System.out.println("  [0] Exit");
            System.out.println(" ===================================================================================================================");
            
            // Ask the user to choose a menu option and send the user to the selected feature.
            String choice = ask(" Choose option: ");
            System.out.println();
            
            switch (choice) {
            case "1": 
            	manageStudentsAndCourses();
            	break;
            case "2": 
            	processEnrollmentRequests();
            	break;
            case "3": 
            	dropCourse();
            	break;
            case "4": 
            	undoLastAction();
            	break;
            case "5": 
            	searchAndFilter();
            	break;
            case "6": 
            	sortRosterOrWaitlist();
            	break;
            case "0": {
            	// Close the database before exiting so data is not left in an open connection.
                closeDatabase();
                System.out.println(" Goodbye!");
                return;
            }
            default: 
            	System.out.println(" Invalid option. Try again.");
            	break;
            }
        }
    }
	
    
    
    // ===============================================================================================================================
    //  MENU 1 – STUDENT & COURSE MANAGEMENT
    // ===============================================================================================================================
    static void manageStudentsAndCourses() {
    	
    	System.out.println(" ========================================== Student & Course Management ============================================");
        System.out.println("  [A] Register Student");
        System.out.println("  [B] Add Course");
        System.out.println("  [C] Record Completed Course");
        System.out.println("  [D] View All Students");
        System.out.println("  [E] View All Courses");
        System.out.println("  [F] Load Courses");
        System.out.println("  [X] Back");

        // Convert the user input to uppercase so A and a both work.
        switch (ask(" Choice: ").toUpperCase()) {
        case "A":
        	registerStudent();
        	break;
        case "B":
        	addCourse();
        	break;
        case "C":
        	recordCompletedCourse();
        	break;
        case "D":
        	viewAllStudents();
        	break;
        case "E":
        	viewAllCourses();
        	break;
        case "F":
        	loadSampleData();
        	break;
        default:
        	// Any other input returns to the main menu.
        	{ }
        }
    }

    /* ===================================================================================================================
     * MENU 1A - REGISTER STUDENT
     *
     * Creates a new Student object and stores it in:
     *   - students HashMap, for fast lookup by student ID
     *   - studentList ArrayList, for displaying and sorting all students
     *   - The student ID must be unique
     * =================================================================================================================== */
    static void registerStudent() {

    	System.out.println();
    	System.out.println(" -------------------------------------------------------------------------------------------------------------------");
    	System.out.println("                                                Registering Student");
    	System.out.println(" -------------------------------------------------------------------------------------------------------------------");
    	
    	// Ask for the student ID and convert it to uppercase.
    	String id = ask(" Student ID: ").toUpperCase();
    	
    	// If no ID was entered, cancel registration.
        if (id.isEmpty()) { 
        	return;
        }

        // Prevent duplicate student IDs.
        if (students.containsKey(id)) {
            System.out.println(" Student ID already exists!");
            return;
        }

        
        // Ask for the student's full name.
        String name = ask(" Full Name: ");
        
        // The name cannot be blank.
        if (name.isEmpty()) {
            System.out.println(" Name cannot be empty.");
            return;
        }

        // Ask for a year level between 1 and 4.
        int year = askNumber(" Year Level (1-4): ", 1, 4);

        Student s = new Student(id, name, year);			// Create the new student object.
        students.put(id, s);								// Store the student in the HashMap for quick ID lookup.
        studentList.add(s);									// Also store the student in the list for display and sorting.
        
        // Save all current data to the SQLite database.
        saveToDatabase();									
        
        System.out.println();
        System.out.println(" Student registered: " + id + " - " + name);
        System.out.println(" -------------------------------------------------------------------------------------------------------------------");
        System.out.println();
        
        // Goes back to submenu
        manageStudentsAndCourses();
    }

    /* ===================================================================================================================
     * MENU 1B - ADD COURSE
     *
     * Creates a new Course object and stores it in:
     *   - courses HashMap, for fast lookup by course code
     *   - courseList ArrayList, for displaying and sorting all courses
     *   - A course can have prerequisites, but each prerequisite must already exist as a course before it can be assigned.
     * =================================================================================================================== */
    static void addCourse() {
    	
    	System.out.println();
    	System.out.println(" -------------------------------------------------------------------------------------------------------------------");
    	System.out.println("                                                   Adding Course");
    	System.out.println(" -------------------------------------------------------------------------------------------------------------------");
    	
    	// Ask for the course code and convert it to uppercase.
        String code = ask(" Course Code: ").toUpperCase();
        
        // Cancel if the course code is empty.
        if (code.isEmpty()) { 
        	return;
        }

        // Prevent duplicate course codes.
        if (courses.containsKey(code)) {
            System.out.println(" Course code already exists!");
            return;
        }

        // Ask for the course title and capacity.
        String title = ask(" Course Title: ");
        int capacity = askNumber(" Capacity (1-75): ", 1, 75);

        // Create the course with no prerequisites yet.
        Course c = new Course(code, title, capacity);
        
        // Ask for prerequisites, separated by commas.
        String prereqInput = ask(" Prerequisites (comma separated, or leave blank): ");
        
        // If the user entered at least one prerequisite, process each one.
        if (!prereqInput.isEmpty()) {
            for (String p : prereqInput.split(",")) {
            	
            	// Remove spaces and convert the prerequisite code to uppercase.
                p = p.trim().toUpperCase();
                
                // Ignore empty entries caused by extra commas.
                if (p.isEmpty()) { 
                	continue;
                }

                // A prerequisite must already exist in the course records.
                if (!courses.containsKey(p)) {
                    System.out.println(" Unknown prerequisite: " + p);
                    return;
                }
                
                // Add the valid prerequisite to the new course.
                c.prerequisites.add(p);
            }
        }

        // Save the course in the HashMap and ArrayList.
        courses.put(code, c);
        courseList.add(c);
        
        // Save the updated course data to the database.
        saveToDatabase();
        
        System.out.println();
        System.out.println(" Course added: " + code);
        System.out.println(" -------------------------------------------------------------------------------------------------------------------");
        System.out.println();
        
        // Goes back to submenu
        manageStudentsAndCourses();
    }

    /* ===================================================================================================================
     * MENU 1C - RECORD COMPLETED COURSE
     *
     * Adds a course code to a student's completed-course set.
     * Completed courses are used later to determine whether the student meets the prerequisites for another course.
     * =================================================================================================================== */
    static void recordCompletedCourse() {
    	
    	System.out.println();
    	System.out.println(" -------------------------------------------------------------------------------------------------------------------");
    	System.out.println("                                      Recording Completed Student Course");
    	System.out.println(" -------------------------------------------------------------------------------------------------------------------");
    	
    	// Find the student using their ID.
        Student s = students.get(ask(" Student ID: ").toUpperCase());
        
        // Stop if the student does not exist.
        if (s == null) {
            System.out.println(" Student not found.");
            return;
        }

        // Ask for the course that the student has completed.
        String code = ask(" Completed Course Code: ").toUpperCase();
        
        // The course must already exist in the system.
        if (!courses.containsKey(code)) {
            System.out.println(" Course not found.");
            return;
        }

        // Add the course to the student's completed-course records.
        s.completed.add(code);
        
        // Save the updated course data to the database.
        saveToDatabase();
        
        System.out.println(" " + code + " marked as completed for " + s.name);
        System.out.println(" -------------------------------------------------------------------------------------------------------------------");
        System.out.println();
        
        // Goes back to submenu
        manageStudentsAndCourses();
    }

    /* ===================================================================================================================
     * MENU 1D - VIEW ALL STUDENTS
     *
     * Displays every registered student's Student ID, Name, Year level, and Completed courses
     * =================================================================================================================== */
    static void viewAllStudents() {
    	
    	// If no students exist, display a message and return.
        if (studentList.isEmpty()) {
            System.out.println(" No students yet.");
            return;
        }

        // Print table headers with fixed column widths.
        System.out.println();
        System.out.println(" -------------------------------------------------------------------------------------------------------------------");
        System.out.printf(" %-12s %-25s %-5s %s%n", " ID", " Name", " Year", " Completed");
        System.out.println(" -------------------------------------------------------------------------------------------------------------------");
        
        // Loop through every student and display their information.
        for (Student s : studentList) {
        	
        	// If the student has no completed courses, display "-" instead.
            String done = s.completed.isEmpty() ? "-" : String.join(", ", s.completed);
            
            System.out.printf("  %-12s %-25s %-5d %s%n", s.id, s.name, s.year, done);
        }
        System.out.println(" -------------------------------------------------------------------------------------------------------------------");
        System.out.println();
        
        // Goes back to submenu
        manageStudentsAndCourses();
    }

    /* ===================================================================================================================
     * MENU 1E - VIEW ALL COURSES
     *
     * Displays every course information:
     *   - Course code and title
     *   - Available and total seats
     *   - Number of students on the waitlist
     *   - Number of enrolled students
     *   - Course prerequisites
     * =================================================================================================================== */
    static void viewAllCourses() {
    	
    	// If no courses exist, display a message and return.
        if (courseList.isEmpty()) {
            System.out.println(" No courses yet.");
            return;
        }

        // Print table headers.
        System.out.println();
        System.out.println(" -------------------------------------------------------------------------------------------------------------------");
        System.out.printf("%-8s %-60s %-10s %-8s %-8s %s%n", "  Code", "  Title", "  Seats", "  Wait", "  Enrolled", " Prerequisites");
        System.out.println(" -------------------------------------------------------------------------------------------------------------------");
        
        // Loop through every course and display its current status.
        for (Course c : courseList) {
        	
        	// Display "-" if the course has no prerequisites.
            String pre = c.prerequisites.isEmpty() ? " -" : String.join(", ", c.prerequisites);
            
            System.out.printf("  %-8s %-60s %-10s %-8d %-8d %s%n", 
                    c.code, c.title, c.availableSeats + "/" + c.capacity, c.waitlist.size(), c.roster.size(), pre);
        }
        System.out.println(" -------------------------------------------------------------------------------------------------------------------");
        System.out.println();
        
        // Goes back to submenu
        manageStudentsAndCourses();
    }

    /* ===================================================================================================================
     * MENU 1F - LOAD SAMPLE DATA
     *
     * Adds several predefined courses to the system.
     * =================================================================================================================== */
    static void loadSampleData() {
    	
    	// Sample degree programs and courses.
        addSampleCourse("BSEME", "Bachelor of Secondary Education Major in English", 25);
        addSampleCourse("BSEMM", "Bachelor of Secondary Education Major in Mathematics", 20);
        addSampleCourse("BSIT", "Bachelor of Science in Information Technology", 30, "DIT");
        addSampleCourse("BSME", "Bachelor of Science in Mechanical Engineering", 25);
        addSampleCourse("BSEE", "Bachelor of Science in Electronics Engineering", 20);
        addSampleCourse("BSOA", "Bachelor of Science in Office Administration", 30, "DOMT");
        addSampleCourse("BSP", "Bachelor of Science in Psychology", 18);
        addSampleCourse("DIT", "Diploma in Information Technology", 40);
        addSampleCourse("DOMT", "Diploma in Office Management Technology", 45);

        // Save the sample courses to the database.
        saveToDatabase();
        System.out.println(" Sample data loaded.");
        
        // Goes back to submenu
        manageStudentsAndCourses();
    }

    /* ===================================================================================================================
     * HELPER: ADD SAMPLE COURSE
     *
     * Creates a course without asking the user for input.
     * It is used only by loadSampleData().
     *
     * The parameter "String... prereqs" allows zero or more prerequisite course codes to be passed into the method.
     * =================================================================================================================== */
    static void addSampleCourse(String code, String title, int capacity, String... prereqs) {
        
    	// Do not add the course again if it already exists.
    	if (courses.containsKey(code)) { 
    		return;
    	}
    	
    	// Create the course object.
    	Course c = new Course(code, title, capacity);
    	
    	// Add all supplied prerequisite codes to the course.
        c.prerequisites.addAll(Arrays.asList(prereqs));
        
        // Store the course in the HashMap and ArrayList.
        courses.put(code, c);
        courseList.add(c);
    }
    
    
    
    /* ===============================================================================================================================
     * MENU 2 - ENROLLMENT REQUESTS (QUEUE)
     * ===============================================================================================================================
     *
     *  - This feature uses a Queue, specifically a LinkedList.
     *  - Enrollment requests are processed in FIFO order: First request entered -> First request processed
     *  - The user may enter multiple requests before processing begins.
     * =============================================================================================================================== */
    static void processEnrollmentRequests() {
    	
    	System.out.println(" ======================================= Processing of Enrollment Requests =========================================");
    	
    	System.out.println();
        System.out.println(" Enter enrollment requests.");
        System.out.println(" (Leave Student ID blank when finished)");

        // Keep collecting enrollment requests until the user enters a blank Student ID.
        while (true) {
        	System.out.println();
        	
        	// Ask for the student ID.
        	String sid = ask(" Student ID: ").toUpperCase();
        	
        	// A blank ID means the user has finished entering requests.
            if (sid.isEmpty()) {
            	break;
            }

            // Checks if the student exists.
            if (!students.containsKey(sid)) {
                System.out.println(" Student not found.");
                continue;
            }

            // Ask for the course code.
            String code = ask(" Course Code: ").toUpperCase();
            
            // Checks if the course exists.
            if (!courses.containsKey(code)) {
                System.out.println(" Course not found.");
                continue;
            }

            // Add the request to the enrollment queue.
            requestQueue.add(new EnrollmentRequest(sid, code, nextTimestamp()));
            
            // Show how many requests are currently waiting in the queue.
            System.out.println(" Request added. Queue size: " + requestQueue.size());
        }

        if (requestQueue.isEmpty()) {
            System.out.println(" No requests to process.");
            return;
        }

        System.out.println();
        System.out.println(" Processing " + requestQueue.size() + " request(s)...");
        
        // Remove and process one request at a time until the queue is empty.
        while (!requestQueue.isEmpty()) {
            processOneRequest(requestQueue.poll());
        }
        
        // Save the enrollment results to the database.
        saveToDatabase();
    }

    /* ===============================================================================================================================
     * PROCESS ONE ENROLLMENT REQUEST
     *
     * Checks whether a student can enroll in a course. A request is rejected if the student:
     *   - Already completed the course
     *   - Is already enrolled in the course
     *   - Is already on the course waitlist
     *   - Has not completed the required prerequisites
     *
     * If the course has an available seat, the student is enrolled.
     * If the course is full, the student is placed on the waitlist.
     * =============================================================================================================================== */
    static void processOneRequest(EnrollmentRequest req) {
        
    	// Retrieve the student and course associated with this request.
    	Student s = students.get(req.studentId);
        Course c = courses.get(req.courseCode);
        String label = " [" + s.id + " - " + c.code + "] ";

        // First Check: A student cannot enroll in a course they already completed.
        if (s.completed.contains(c.code)) {
            System.out.println(label + "Rejected: already completed this course.");
            return;
        }
	        
        // Second Check: A student cannot enroll twice in the same course.
        if (isEnrolled(c, s.id)) {
            System.out.println(label + "Rejected: already enrolled.");
            return;
        }
        
        // Third Check: A student cannot be added to the waitlist twice.
        if (isOnWaitlist(c, s.id)) {
            System.out.println(label + "Rejected: already on waitlist.");
            return;
        }

        // Fourth Check: The student must have completed all required prerequisites.
        List<String> missing = findMissingPrerequisites(s, c.code);
        if (!missing.isEmpty()) {
            System.out.println(label + "Missing prerequisites: " + String.join(", ", missing));
            return;
        }

        // If a seat is available, enroll the student.
        if (c.availableSeats > 0) {
            Enrollment e = new Enrollment(s.id, nextTimestamp());
            
            c.roster.add(e);
            c.availableSeats--;
            
            history.push(new Action("ENROLL", s.id, c.code, e, null));
            System.out.println(label + "Successfully enrolled!");
        } 
        // If the course is full, place the student on the priority waitlist.
        else {
            WaitEntry w = new WaitEntry(s.id, s.year, nextTimestamp());
            c.waitlist.add(w);
            
            // Save this action in the undo history stack.
            history.push(new Action("WAITLIST", s.id, c.code, null, w));
            
            System.out.println(label + "Course full - added to waitlist.");
        }
    }

    /* ===============================================================================================================================
     * FIND MISSING PREREQUISITES
     *
     * Returns a list of prerequisite courses that the student has not completed.
     * This method starts the recursive prerequisite check.
     * =============================================================================================================================== */
    static List<String> findMissingPrerequisites(Student s, String courseCode) {
    	
    	// This list will contain all missing prerequisite courses.
        List<String> missing = new ArrayList<>();
        
        // Start checking from the requested course.
        collectMissing(s, courseCode, new HashSet<>(), missing);
        
        return missing;
    }

    /* ===============================================================================================================================
     * RECURSIVE PREREQUISITE CHECK (Recursion)
     *
     * This method checks the prerequisites of a course.
     * If a prerequisite itself has prerequisites, the method calls itself again to check those deeper requirements.
     *
     * Example:
     *   To enroll in Course C, the student may need Course B.
     *   To enroll in Course B, the student may need Course A.
     *   This method detects both A and B if they are missing.
     *
     * The "visited" set prevents the same course from being checked twice, which helps avoid infinite recursion.
     * =============================================================================================================================== */
    static void collectMissing(Student s, String code, Set<String> visited, List<String> missing) {
    	
    	// Get the course being checked.
        Course c = courses.get(code);
        
        // If the course does not exist, stop checking.
        if (c == null) { 
        	return;
        }

        // Check every prerequisite required by this course.
        for (String pre : c.prerequisites) {
        	
        	// If the student already completed this prerequisite, skip it.
            if (s.completed.contains(pre)) { 
            	continue;
            }
            
            // If this prerequisite was already checked, skip it.
            // This prevents repeated checks and infinite recursion.
            if (!visited.add(pre)) { 
            	continue;
            }

            // Add the missing prerequisite to the result list.
            missing.add(pre);
            
            // Recursively check whether this prerequisite has its own prerequisites.
            collectMissing(s, pre, visited, missing);  // check deeper
        }
    }
    
    
    
    /* ===============================================================================================================================
     * MENU 3 - DROP COURSE + WAITLIST PROMOTION
     * ===============================================================================================================================
     *
     * Removes an enrolled student from a course and increases the number of available seats.
     *
     * After a seat becomes available, the program checks the waitlist and promotes the first eligible waitlisted student.
     *
     * Waitlist priority:
     *   1. Higher year level first
     *   2. If year levels are equal, earlier request time first
     * =============================================================================================================================== */
    static void dropCourse() {
    	
    	System.out.println(" ======================================= Processing of Enrollment Requests =========================================");
    	System.out.println();
    	
    	// Ask for the ID of the student who wants to drop the course and find the student.
        String sid = ask(" Student ID: ").toUpperCase();
        Student s = students.get(sid);
        
        // Stop if the student does not exist.
        if (s == null) {
            System.out.println(" Student not found.");
            return;
        }

        // Ask for the course to drop and find the course.
        String code = ask(" Course Code to drop: ").toUpperCase();
        Course c = courses.get(code);
        
        // Stop if the course does not exist.
        if (c == null) {
            System.out.println(" Course not found.");
            return;
        }

        // Find the student's enrollment record in the course roster.
        Enrollment e = findEnrollment(c, sid);
        
        // The student must already be enrolled before they can drop.
        if (e == null) {
            System.out.println(" Student is not enrolled in " + code);
            return;
        }

        // Remove the enrollment record from the course roster.
        c.roster.remove(e);
        
        // One seat is now available.
        c.availableSeats++;
        
        // Save the drop action in the undo history.
        history.push(new Action("DROP", sid, code, e, null));

        // Track whether a waitlisted student was successfully promoted.
        boolean promoted = false;
        
        // Check the waitlist until an eligible student is found or the waitlist is empty.
        while (!c.waitlist.isEmpty()) {
        	
        	// Remove the highest-priority student from the waitlist.
            WaitEntry w = c.waitlist.poll();
            
            // Get the full student record for the waitlisted student.
            Student candidate = students.get(w.studentId);

            // Skip the student if their record no longer exists or if they are already enrolled in the course.
            if (candidate == null || isEnrolled(c, w.studentId)) {
                System.out.println(" Skipped " + w.studentId + " (no longer eligible)");
                continue;
            }

            // Check whether the waitlisted student meets all prerequisites.
            List<String> missing = findMissingPrerequisites(candidate, code);
            if (!missing.isEmpty()) {
                System.out.println(" Skipped " + w.studentId + " (missing prereqs)");
                continue;
            }

            // Promote the eligible student from the waitlist to the roster.
            Enrollment newEnroll = new Enrollment(w.studentId, nextTimestamp());
            c.roster.add(newEnroll);
            c.availableSeats--;
            
            // Save the promotion action in the undo history.
            history.push(new Action("PROMOTED", w.studentId, code, newEnroll, w));

            System.out.println(" Dropped successfully. Student " + w.studentId + " promoted from waitlist!");
            promoted = true;
            
            // Only one student is promoted per dropped seat.
            break;
        }

        // If nobody could be promoted, the seat simply remains open.
        if (!promoted) {
            System.out.println(" Subject dropped. Seat is now available.");
        }

        // Save the updated enrollment and waitlist data.
        saveToDatabase();
    }
    
    
    
    /* ===============================================================================================================================
     * MENU 4 - UNDO LAST ACTION (STACK)
     * ===============================================================================================================================
     *
     * Uses a Stack to undo the most recently performed action.
     *
     * Supported actions:
     *   ENROLL    - Removes the student from the course roster
     *   WAITLIST  - Removes the student from the course waitlist
     *   DROP      - Returns the student to the course roster
     *   PROMOTED  - Removes the promoted student from the roster and returns them to the waitlist
     * =============================================================================================================================== */
    static void undoLastAction() {
    	
    	// If there are no saved actions, nothing can be undone.
        if (history.isEmpty()) {
            System.out.println(" Nothing to undo.");
            return;
        }

        // Remove the most recent action from the undo history stack.
        Action a = history.pop();
        
        // Find the course affected by that action.
        Course c = courses.get(a.courseCode);

        // Perform the reverse action based on the action type.
        switch (a.type) {
            case "ENROLL": {
            	// Find the enrollment created by the original ENROLL action.
                Enrollment e = findEnrollment(c, a.studentId);
                
                // If the enrollment still exists, remove it and return the seat.
                if (e != null) {
                    c.roster.remove(e);
                    c.availableSeats++;
                }
            }
            break;
            
            case "WAITLIST": {
            	// Find the waitlist entry created by the original WAITLIST action.
                WaitEntry w = findWaitEntry(c, a.studentId);
                
                // Remove the student from the waitlist if they are still there.
                if (w != null) { 
                	c.waitlist.remove(w);
                }
            }
            break;
            
            case "DROP": {
            	// A dropped enrollment can only be restored if a seat is available.
                if (c.availableSeats <= 0) {
                    System.out.println(" Cannot undo DROP – seat is no longer free.");
                    
                    // Put the action back on the stack because it was not undone.
                    history.push(a);
                    return;
                }
                
                // Return the student to the course roster.
                c.roster.add(a.enrollment);
                
                // Reduce the available seat count.
                c.availableSeats--;
            }
            break;
            
            case "PROMOTED": {
            	// Find the enrollment created when the student was promoted.
                Enrollment e = findEnrollment(c, a.studentId);
                
                // Remove the promoted student from the roster.
                if (e != null) {
                    c.roster.remove(e);
                    c.availableSeats++;
                }
                
                // Return the student to the waitlist.
                c.waitlist.add(a.waitEntry);
                System.out.println("(Promotion reversed)");
            }
            break;
        }

        // Save the reversed changes to the database.
        saveToDatabase();
        System.out.println(" Undone: " + a.type + " for " + a.studentId + " / " + a.courseCode);
    }
    
    
    
    /* ===============================================================================================================================
     * MENU 5 - SEARCH & FILTER (HashMap and Linear Search)
     * ===============================================================================================================================
     *
     * Allows the user to:
     *   - Find a student by ID
     *   - Find a course by code
     *   - Show courses with available seats
     *   - Search students by part of their name
     * =============================================================================================================================== */
    static void searchAndFilter() {
        
    	System.out.println(" -------------------------------------------------------------------------------------------------------------------");
    	System.out.println("                                              Searching and Filter");
    	System.out.println(" -------------------------------------------------------------------------------------------------------------------");
    	System.out.println("  [A] Find Student by ID");
        System.out.println("  [B] Find Course by Code");
        System.out.println("  [C] Show Courses with Available Seats");
        System.out.println("  [D] Search Student by Name");

        // Convert user input to uppercase.
        switch (ask(" Choice: ").toUpperCase()) {
        
            case "A": {
            	// Use the HashMap to quickly find a student by ID.
                Student s = students.get(ask(" Student ID: ").toUpperCase());
                
                if (s == null) { 
                	System.out.println(" Not found.");
                } else { 
                	showStudentDetails(s);
                }
            }
            break;
            
            case "B": {
            	// Use the HashMap to quickly find a course by course code.
                Course c = courses.get(ask(" Course Code: ").toUpperCase());
                
                if (c == null) { 
                	System.out.println(" Not found.");
                } else { 
                	showCourseDetails(c);
                }
            }
            break;
            
            case "C": 
            	showAvailableCourses();
            	break;
            
            case "D": {
            	// Ask for part or all of a student's name.
                String query = ask(" Name contains: ").toLowerCase();
                
                // Tracks whether at least one matching student was found.
                boolean found = false;
                
                // Perform a linear search through all students.
                for (Student s : studentList) {
                	
                	// Check whether the student's name contains the search text.
                    if (s.name.toLowerCase().contains(query)) {
                        showStudentDetails(s);
                        found = true;
                    }
                }
                
                if (!found) { 
                	System.out.println(" No matching students.");
                }
                break;
            }
        }
    }

    /* ===============================================================================================================================
     * DISPLAY STUDENT DETAILS
     *
     * Shows student's:
     *   - ID, name, and year level
     *   - Completed courses
     *   - Courses they are currently enrolled in
     *   - Courses where they are currently waitlisted
     * =============================================================================================================================== */
    static void showStudentDetails(Student s) {

    	System.out.println();
    	System.out.println(" ---------------------------------------------------- Result -------------------------------------------------------");
    	System.out.println(" Student : " + s.id + " - " + s.name + " (Year " + s.year + ")");
        System.out.println(" Completed: " + (s.completed.isEmpty() ? "-" : String.join(", ", s.completed)));

        // These lists will store the course codes where the student is enrolled or waiting.
        List<String> enrolled = new ArrayList<>();
        List<String> waiting = new ArrayList<>();

        // Check every course to determine where this student appears.
        for (Course c : courseList) {
        	
        	// If the student is enrolled, add the course code to the enrolled list.
            if (isEnrolled(c, s.id)) { 
            	enrolled.add(c.code);
            }
            
            // If the student is waitlisted, add the course code to the waiting list.
            if (isOnWaitlist(c, s.id)) { 
            	waiting.add(c.code);
            }
        }

        // Display enrolled and waitlisted courses, or "-" if there are none.
        System.out.println(" Enrolled : " + (enrolled.isEmpty() ? "-" : String.join(", ", enrolled)));
        System.out.println(" Waitlist : " + (waiting.isEmpty() ? "-" : String.join(", ", waiting)));
        System.out.println(" -------------------------------------------------------------------------------------------------------------------");
    }

    /* ===============================================================================================================================
     * DISPLAY COURSE DETAILS
     *
     * Shows:
     *   - Course code, title, capacity, and available seats
     *   - Prerequisites
     *   - Enrolled students
     *   - Waitlisted students in priority order
     * =============================================================================================================================== */
    static void showCourseDetails(Course c) {
    	
    	System.out.println();
    	System.out.println(" ---------------------------------------------------- Result -------------------------------------------------------");
        System.out.println(" Course        : " + c.code + " - " + c.title);
        System.out.println(" Seats         : " + c.availableSeats + " available of " + c.capacity);
        System.out.println(" Prerequisites : " + (c.prerequisites.isEmpty() ? "-" : String.join(", ", c.prerequisites)));
        System.out.println(" Enrolled (" + c.roster.size() + "):");
        
        // Display "-" if no students are enrolled.
        if (c.roster.isEmpty()) {
        	System.out.println("  -");
        }
        
        // Display every enrolled student.
        for (Enrollment e : c.roster) {
        	
        	// Get the student's full record using their ID.
            Student s = students.get(e.studentId);
            
            // Display "?" if the student record cannot be found.
            System.out.println("  " + e.studentId + "  " + (s == null ? "?" : s.name));
        }

        // Copy the waitlist into a temporary list so it can be sorted without changing the actual PriorityQueue.
        List<WaitEntry> ordered = new ArrayList<>(c.waitlist);
        
        // Sort the temporary waitlist using the priority comparator.
        mergeSort(ordered, waitlistOrder);

        System.out.println(" Waitlist (" + ordered.size() + "):");
        
        // Display "-" if the waitlist is empty.
        if (ordered.isEmpty()) { 
        	System.out.println("  -");
        }
        
        // Display every waitlisted student in priority order.
        for (WaitEntry w : ordered) {
        	
        	// Get the student's full record.
            Student s = students.get(w.studentId);
            System.out.println("  " + w.studentId + "  " + (s == null ? "?" : s.name) + " (Year " + w.yearLevel + ")");
        }
        System.out.println(" -------------------------------------------------------------------------------------------------------------------");
    }

    /* ===============================================================================================================================
     * SHOW AVAILABLE COURSES
     *
     * Displays only courses that still have open seats.
     * The courses are sorted from the most available seats to the least.
     * =============================================================================================================================== */
    static void showAvailableCourses() {
    	
		// If no courses exist, display a message and return.
        if (courseList.isEmpty()) {
            System.out.println(" No courses yet.");
            return;
        }

        // Copy the course list so the original list is not changed.
        List<Course> sorted = new ArrayList<>(courseList);
        
        // Sort courses by available seats in ascending order: 0 seats first, then courses with more seats.
        mergeSort(sorted, Comparator.comparingInt(c -> c.availableSeats));

        // Find the first course that has at least one available seat.
        int start = 0;
        while (start < sorted.size() && sorted.get(start).availableSeats == 0) {
            start++;
        }

        // If every course is full, display message.
        if (start == sorted.size()) {
            System.out.println(" No courses have open seats.");
            return;
        }

        System.out.println();
        System.out.println(" -------------------------------------------------------------------------------------------------------------------");
        System.out.printf("%-8s %-60s %s%n", "  Code", "  Title", "  Open Seats");
        System.out.println(" -------------------------------------------------------------------------------------------------------------------");
        
        // Print courses from most available seats to least available seats.
        for (int i = sorted.size() - 1; i >= start; i--) {
            Course c = sorted.get(i);
            System.out.printf("  %-8s %-60s %d/%d%n", c.code, c.title, c.availableSeats, c.capacity);
        }
        System.out.println(" -------------------------------------------------------------------------------------------------------------------");
        System.out.println();
    }
    
    
    
    /* ===============================================================================================================================
     * MENU 6 - SORT ROSTER OR WAITLIST (MERGE SORT)
     * ===============================================================================================================================
     *
     * Allows the user to sort either:
     *   - The enrolled roster of a course
     *   - The waitlist of a course
     *
     * Sorting options:
     *   - Student name
     *   - Student ID
     *   - Enrollment or waitlist timestamp
     *
     * The user may choose ascending or descending order.
     * =============================================================================================================================== */
    static void sortRosterOrWaitlist() {
    	
    	System.out.println(" ========================================== Sorting Roster / Waitlists =============================================");
        
    	// Ask for the course to sort.
    	Course c = courses.get(ask(" Course Code: ").toUpperCase());
        
    	// Stop if the course does not exist.
    	if (c == null) {
            System.out.println(" Course not found.");
            return;
        }

    	// Ask whether the user wants to sort the roster or waitlist.
    	System.out.println();
        System.out.println(" Sort:");
        System.out.println("  [1] Enrolled Roster");
        System.out.println("  [2] Waitlist");
        int target = askNumber(" Choice: ", 1, 2);

        // Ask which field should be used for sorting.
        System.out.println();
        System.out.println(" Sort by:");
        System.out.println("  [1] Name");
        System.out.println("  [2] ID");
        System.out.println("  [3] Timestamp");
        int key = askNumber(" Choice: ", 1, 3);

        // Ask whether the result should be ascending or descending.
        System.out.println();
        System.out.println(" What Order:");
        System.out.println("  [A] Ascending");
        System.out.println("  [D] Descending");
        boolean descending = ask(" Choice: ").equalsIgnoreCase("D");

        /* ------------------------------------------------------------------
         * Local class: Row
         *
         * A Row temporarily combines:
         *   - The student
         *   - The enrollment or waitlist timestamp
         *   - The student's status: ENROLLED or WAITLISTED
         *
         * This makes it possible to sort both rosters and waitlists using the same merge-sort method.
         * ------------------------------------------------------------------ */
        class Row {
            Student student;
            long timestamp;
            String status;

            Row(Student student, long timestamp, String status) {
                this.student = student;
                this.timestamp = timestamp;
                this.status = status;
            }
        }

        // Create a list that will hold the records to sort.
        List<Row> rows = new ArrayList<>();

        // If the user selected option 1, collect enrolled students.
        if (target == 1) {
        	
            for (Enrollment e : c.roster) {
            	
            	// Get the full student record.
                Student s = students.get(e.studentId);
                
                // Add the student only if their record exists.
                if (s != null) { 
                	rows.add(new Row(s, e.timestamp, "ENROLLED"));
                }
            }
        } else {
        	// If the user selected option 2, collect waitlisted students.
            for (WaitEntry w : c.waitlist) {
            	
            	// Get the full student record.
                Student s = students.get(w.studentId);
                
                // Add the student only if their record exists.
                if (s != null) {
                	rows.add(new Row(s, w.timestamp, "WAITLISTED"));
                }
            }
        }

        // If there are no records to sort, display a message.
        if (rows.isEmpty()) {
            System.out.println(" Nothing to sort.");
            return;
        }

        // Choose the sorting rule.
        // A Comparator decides whether one Row should come before another.
        Comparator<Row> cmp;
        
        if (key == 1) {
        	// Sort alphabetically by student name.
            cmp = (a, b) -> a.student.name.compareToIgnoreCase(b.student.name);
        } else if (key == 2) {
        	// Sort alphabetically by student ID.
            cmp = (a, b) -> a.student.id.compareToIgnoreCase(b.student.id);
        } else {
        	// Sort numerically by timestamp: earlier timestamps come first.
            cmp = (a, b) -> Long.compare(a.timestamp, b.timestamp);
        }

        // Reverse the comparator if the user selected descending order.
        if (descending) {
        	cmp = cmp.reversed();
        }

        // Sort the temporary list using merge sort.
        mergeSort(rows, cmp);

        System.out.println();
        System.out.println(" -------------------------------------------------------------------------------------------------------------------");
        System.out.printf("  %s - %s%n", c.code, target == 1 ? "Enrolled" : "Waitlist");
        System.out.printf("%-4s %-12s %-25s %-5s %-12s %s%n", "  #", "  ID", "  Name", "  Year", "  Status", "  Timestamp");
        System.out.println(" -------------------------------------------------------------------------------------------------------------------");

        // Display each sorted row with a row number.
        int num = 1;
        for (Row r : rows) {
            System.out.printf("  %-4d %-12s %-25s %-5d %-12s %s%n", num++, r.student.id, r.student.name, r.student.year,
        			r.status, formatTime(r.timestamp));
        }
    }

    /* ===============================================================================================================================
     * MERGE SORT
     *
     * A recursive sorting algorithm.
     * How it works:
     *   1. If the list has fewer than two items, it is already sorted.
     *   2. Split the list into two halves.
     *   3. Sort each half recursively.
     *   4. Merge the two sorted halves back together in the correct order.
     *
     * This method can sort any type of object because it uses generics:
     *   <T>
     *
     * It is used to sort:
     *   - Student rosters
     *   - Course waitlists
     *   - Available courses
     * =============================================================================================================================== */
    static <T> void mergeSort(List<T> list, Comparator<T> cmp) {
    	
    	// A list with 0 or 1 item is already sorted.
        if (list.size() < 2) {
        	return;
        }

        // Find the middle point of the list.
        int mid = list.size() / 2;
        
        // Create the left and right half of the list.
        List<T> left = new ArrayList<>(list.subList(0, mid));
        List<T> right = new ArrayList<>(list.subList(mid, list.size()));

        // Recursively sort the left and right half.
        mergeSort(left, cmp);
        mergeSort(right, cmp);

        /*
         * Merge the two sorted halves back into the original list.
         *   - i tracks the current position in the left half.
         *   - j tracks the current position in the right half.
         *   - k tracks the current position in the combined list. */
        int i = 0, j = 0, k = 0;
        
        // Compare items from both halves and place the smaller one first.
        while (i < left.size() && j < right.size()) {
            if (cmp.compare(left.get(i), right.get(j)) <= 0) {
                list.set(k++, left.get(i++));
            } else {
                list.set(k++, right.get(j++));
            }
        }
        
        // Copy any remaining items from the left half.
        while (i < left.size()) {
        	list.set(k++, left.get(i++));
        }
        
        // Copy any remaining items from the right half.
        while (j < right.size()) {
        	list.set(k++, right.get(j++));
        }
    }
    
    
    
    
    
    /* ===============================================================================================================================
     * SIMPLE DATA MODELS
     * ===============================================================================================================================
     *
     * These inner classes represent the main records used by the system:
     *   - Student
     *   - Enrollment
     *   - WaitEntry
     *   - Course
     *   - EnrollmentRequest
     *   - Action
     * =============================================================================================================================== */
    
    
    /* -------------------------------------------------------------------------------------------------------------------------------
     * STUDENT: Represents one registered student.
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static class Student {
    	
    	// Stores the course codes the student has completed.
        // LinkedHashSet keeps insertion order and prevents duplicates.
    	Set<String> completed = new LinkedHashSet<>(); 
    	
    	String id;				// Unique student ID
    	String name;			// Student's name
        int year;				// Year level: 1 to 4

        // Constructor used when creating a new Student object.
        Student(String id, String name, int year) {
            this.id = id;
            this.name = name;
            this.year = year;
        }
    }

    /* -------------------------------------------------------------------------------------------------------------------------------
     * ENROLLMENT: Represents one student currently enrolled in one course.
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static class Enrollment {
        
    	String studentId;			// ID of the enrolled student
        long timestamp;				// Time when the student enrolled

        // Constructor used when creating an enrollment record.
        Enrollment(String studentId, long timestamp) {
            this.studentId = studentId;
            this.timestamp = timestamp;
        }
    }

    /* -------------------------------------------------------------------------------------------------------------------------------
     * WAIT ENTRY: Represents one student waiting for a seat in a course.
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static class WaitEntry {
        
    	String studentId;	// ID of the waitlisted student
        int yearLevel;      // Higher year level receives higher waitlist priority
        long timestamp;		// Time when the student joined the waitlist

        // Constructor used when creating a waitlist entry.
        WaitEntry(String studentId, int yearLevel, long timestamp) {
            this.studentId = studentId;
            this.yearLevel = yearLevel;
            this.timestamp = timestamp;
        }
    }

    /* -------------------------------------------------------------------------------------------------------------------------------
     * WAITLIST PRIORITY RULE: Determines which waitlisted student should be promoted first.
     *
     * Rule:
     *   1. Students in a higher year level have priority.
     *   2. If two students have the same year level, the student who joined the waitlist earlier has priority.
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static Comparator<WaitEntry> waitlistOrder = (a, b) -> {
        
    	// If the year levels are different, prioritize the higher year level.
    	if (a.yearLevel != b.yearLevel) {
            return Integer.compare(b.yearLevel, a.yearLevel);
        }
    	
    	// If the year levels are the same, prioritize the earlier timestamp.
        return Long.compare(a.timestamp, b.timestamp);
    };

    /* -------------------------------------------------------------------------------------------------------------------------------
     * COURSE: Represents one course offered by the school.
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static class Course {
    	
        String code;             // Unique course code
        String title;            // Course name
        int capacity;            // Maximum number of students allowed
        int availableSeats;      // Current number of open seats
        
        List<String> prerequisites = new ArrayList<>();			// Required completed courses
        List<Enrollment> roster = new ArrayList<>();           	// students currently enrolled
        
        // PriorityQueue automatically keeps the waitlist ordered by priority.
        PriorityQueue<WaitEntry> waitlist = new PriorityQueue<>(waitlistOrder);

        // Constructor used when creating a new course.
        Course(String code, String title, int capacity) {
            this.code = code;
            this.title = title;
            this.capacity = capacity;
            this.availableSeats = capacity;
        }
    }

    /* -------------------------------------------------------------------------------------------------------------------------------
     * ENROLLMENT REQUEST: Represents one request waiting in the enrollment queue.
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static class EnrollmentRequest {
    	
        String studentId;  // Student requesting enrollment
        String courseCode; // Course the student wants to enroll in
        long timestamp;    // Time when the request was created

        // Constructor used when creating an enrollment request.
        EnrollmentRequest(String studentId, String courseCode, long timestamp) {
            this.studentId = studentId;
            this.courseCode = courseCode;
            this.timestamp = timestamp;
        }
    }

    /* -------------------------------------------------------------------------------------------------------------------------------
     * ACTION: Represents one action saved for the Undo feature.
     *
     * Action types:
     *   ENROLL    - Student was enrolled
     *   WAITLIST  - Student was added to the waitlist
     *   DROP      - Student dropped a course
     *   PROMOTED  - Waitlisted student was promoted to enrolled
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static class Action {
        
        String type;				// Type of action performed
        String studentId;     		// Student involved in the action
        String courseCode;    		// Course involved in the action
        Enrollment enrollment; 		// Used for ENROLL and DROP actions
        WaitEntry waitEntry;   		// Used for WAITLIST and PROMOTED actions

        // Constructor used when saving an action to the undo history.
        Action(String type, String studentId, String courseCode,Enrollment enrollment, WaitEntry waitEntry) {
            this.type = type;
            this.studentId = studentId;
            this.courseCode = courseCode;
            this.enrollment = enrollment;
            this.waitEntry = waitEntry;
        }
    }

    /* ===============================================================================================================================
     * MAIN DATA STORAGE: These variables hold all active program data while it is running.
     * =============================================================================================================================== */

    // Fast lookup of students by their student ID.
    static Map<String, Student> students = new HashMap<>();

    // Fast lookup of courses by their course code.
    static Map<String, Course> courses = new HashMap<>();

    // List of all students; useful for displaying and sorting records.
    static List<Student> studentList = new ArrayList<>();

    // List of all courses; useful for displaying and sorting records.
    static List<Course> courseList = new ArrayList<>();

    // Queue of enrollment requests, processed in FIFO order.
    static Queue<EnrollmentRequest> requestQueue = new LinkedList<>();

    // Stack of recent actions, used for the Undo feature.
    static Stack<Action> history = new Stack<>();

    // Reads user input from the console.
    static Scanner input = new Scanner(System.in);

    // Defines the date-and-time display format.
    static DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Database connection object.
    static Connection db;

    // Tracks the most recent timestamp used by the system.
    static long lastTimestamp = 0;
    
    
    
    
    
    /* ===============================================================================================================================
     * HELPER METHODS
     * ===============================================================================================================================
     *
     * These methods perform common checks and formatting tasks used throughout the program.
     * 
     * =============================================================================================================================== */
    
    
    /* -------------------------------------------------------------------------------------------------------------------------------
     * Checks whether a student is currently enrolled in a course.
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static boolean isEnrolled(Course c, String studentId) {
        return findEnrollment(c, studentId) != null;
    }

    
    /* -------------------------------------------------------------------------------------------------------------------------------
     * Checks whether a student is currently on a course waitlist.
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static boolean isOnWaitlist(Course c, String studentId) {
        return findWaitEntry(c, studentId) != null;
    }

    
    /* -------------------------------------------------------------------------------------------------------------------------------
     * Finds a student's enrollment record in a course roster.
     *
     * Uses linear search because the roster is stored in an ArrayList.
     * Returns the Enrollment object if found, or null if not found.
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static Enrollment findEnrollment(Course c, String studentId) {
    	
    	// Check every enrollment record in the course roster.
        for (Enrollment e : c.roster) {
        	
        	// If the student ID matches, return that enrollment record.
            if (e.studentId.equals(studentId)) {
            	return e;
            }
        }
        
        // No matching enrollment was found.
        return null;
    }

    
    /* -------------------------------------------------------------------------------------------------------------------------------
     * Finds a student's waitlist entry in a course.
     *
     * Uses linear search through the PriorityQueue.
     * Returns the WaitEntry object if found, or null if not found.
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static WaitEntry findWaitEntry(Course c, String studentId) {
    	
    	// Check every waitlist entry in the course.
        for (WaitEntry w : c.waitlist) {
        	
        	// If the student ID matches, return that waitlist entry.
            if (w.studentId.equals(studentId)) {
            	return w;
            }
        }
        
        // No matching waitlist entry was found.
        return null;
    }

    
    /* -------------------------------------------------------------------------------------------------------------------------------
     * Creates a new timestamp.
     *
     * It ensures that each new timestamp is later than the previous one.
     * This prevents two actions from receiving the exact same timestamp.
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static long nextTimestamp() {
    	
        lastTimestamp = Math.max(lastTimestamp + 1, System.currentTimeMillis());
        return lastTimestamp;
    }

    
    /* -------------------------------------------------------------------------------------------------------------------------------
     * Converts a numeric timestamp into a readable date and time.
     *
     * Example:
     *   1730000000000 -> 2024-10-27 05:33:20
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static String formatTime(long timestamp) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault()).format(dateFormat);
    }

    
    /* -------------------------------------------------------------------------------------------------------------------------------
     * ASK FOR TEXT INPUT
     *
     * Displays a prompt and returns the user's text input.
     * Leading and trailing spaces are removed.
     * If input ends unexpectedly, the program closes the database and exits.
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static String ask(String prompt) {
    	
        System.out.print(prompt);
        
        // If there is no more input available, safely close and exit.
        if (!input.hasNextLine()) {
            closeDatabase();
            System.exit(0);
        }
        
        return input.nextLine().trim();
    }

    /* -------------------------------------------------------------------------------------------------------------------------------
     * ASK FOR A NUMBER
     *
     * Repeatedly asks the user for a number until they enter a valid
     * integer within the allowed minimum and maximum range.
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static int askNumber(String prompt, int min, int max) {
    	
        while (true) {
            try {
            	// Convert the entered text into an integer.
                int value = Integer.parseInt(ask(prompt));
                
                // Accept the value only if it is within the valid range.
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { 
            	// The user entered text that cannot be converted to a number.
            }
            
            // Display an error and ask again.
            System.out.println("Please enter a number between " + min + " and " + max + ".");
        }
    }
    
    
    
    
    
    /* ===============================================================================================================================
     * SQLITE DATABASE
     * ===============================================================================================================================
     *
     * These methods connect the program to a SQLite database, load saved data into memory, save current data back to the database, 
     * and close the connection when the program ends.
     * =============================================================================================================================== */
    
    
    /* -------------------------------------------------------------------------------------------------------------------------------
     * OPEN DATABASE
     *
     * Connects to the SQLite file named "enrollment.db", if the file does not exist, SQLite creates it.
     * This method also creates the required database tables if they do not already exist.
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static void openDatabase() throws SQLException {
    	
    	// Connect to the SQLite database file.
        db = DriverManager.getConnection("jdbc:sqlite:enrollment.db");
        
        // Create all required tables if they do not already exist.
        try (Statement st = db.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS students(id TEXT PRIMARY KEY, name TEXT, year INTEGER)");
            st.execute("CREATE TABLE IF NOT EXISTS courses(code TEXT PRIMARY KEY, title TEXT, capacity INTEGER)");
            st.execute("CREATE TABLE IF NOT EXISTS prerequisites(course_code TEXT, prereq_code TEXT)");
            st.execute("CREATE TABLE IF NOT EXISTS completed(student_id TEXT, course_code TEXT)");
            st.execute("CREATE TABLE IF NOT EXISTS enrollments(student_id TEXT, course_code TEXT, stamp INTEGER)");
            st.execute("CREATE TABLE IF NOT EXISTS waitlist(student_id TEXT, course_code TEXT, priority INTEGER, stamp INTEGER)");
        }
    }

    
    /* -------------------------------------------------------------------------------------------------------------------------------
     * LOAD DATA FROM DATABASE
     *
     * Reads saved data from the database and rebuilds the in-memory student, course, enrollment, and waitlist records.
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static void loadFromDatabase() throws SQLException {
    	
        try (Statement st = db.createStatement()) {

            // Load students
        	// ------------------------------------------------------------
            ResultSet rs = st.executeQuery("SELECT id, name, year FROM students");
            
            while (rs.next()) {
            	// Create a Student object from the database row.
                Student s = new Student(rs.getString(1), rs.getString(2), rs.getInt(3));
                
                // Add the student to both storage structures.
                students.put(s.id, s);
                studentList.add(s);
            }

            // Load courses
        	// ------------------------------------------------------------
            rs = st.executeQuery("SELECT code, title, capacity FROM courses");
            while (rs.next()) {
            	// Create a Course object from the database row.
                Course c = new Course(rs.getString(1), rs.getString(2), rs.getInt(3));
                
                // Add the course to both HashMap and ArrayList.
                courses.put(c.code, c);
                courseList.add(c);
            }

            // Load courses prerequisites
        	// ------------------------------------------------------------
            rs = st.executeQuery("SELECT course_code, prereq_code FROM prerequisites");
            
            while (rs.next()) {
            	// Find the course that owns this prerequisite.
                Course c = courses.get(rs.getString(1));
                
                // Add the prerequisite if the course exists.
                if (c != null) {
                	c.prerequisites.add(rs.getString(2));
                }
            }

            // Load completed courses
        	// ------------------------------------------------------------
            rs = st.executeQuery("SELECT student_id, course_code FROM completed");
            while (rs.next()) {
            	// Find the student who completed the course.
                Student s = students.get(rs.getString(1));
                
             // Add the completed course if the student exists.
                if (s != null) {
                	s.completed.add(rs.getString(2));
                }
            }

            // Load current enrollments
        	// ------------------------------------------------------------
            rs = st.executeQuery("SELECT student_id, course_code, stamp FROM enrollments");
            
            while (rs.next()) {
            	// Find the course where the student is enrolled.
                Course c = courses.get(rs.getString(2));
                
                if (c != null) {
                	// Add the enrollment record to the course roster.
                    c.roster.add(new Enrollment(rs.getString(1), rs.getLong(3)));
                    
                    // Keep track of the latest timestamp.
                    lastTimestamp = Math.max(lastTimestamp, rs.getLong(3));
                }
            }

            // Load waitlisted students
        	// ------------------------------------------------------------
            rs = st.executeQuery("SELECT student_id, course_code, priority, stamp FROM waitlist");
            
            while (rs.next()) {
            	// Find the course where the student is waitlisted.
                Course c = courses.get(rs.getString(2));
                
                if (c != null) {
                	// Add the waitlist entry to the course waitlist.
                    c.waitlist.add(new WaitEntry(rs.getString(1), rs.getInt(3), rs.getLong(4)));
                    
                    // Keep track of the latest timestamp.
                    lastTimestamp = Math.max(lastTimestamp, rs.getLong(4));
                }
            }
        }

        /* ------------------------------------------------------------------
         * Recalculate available seats.
         *
         * Available seats are not stored directly in the database.
         * Instead, they are calculated as: capacity - number of enrolled students
         * ------------------------------------------------------------------ */
        for (Course c : courseList) {
            c.availableSeats = c.capacity - c.roster.size();
        }
    }

    /* -------------------------------------------------------------------------------------------------------------------------------
     * SAVE DATA TO DATABASE: Saves all current in-memory data back into the SQLite database.
     *
     * This method:
     *   1. Turns off automatic database commits
     *   2. Deletes the old records
     *   3. Inserts the current records
     *   4. Commits the transaction if everything succeeds
     *   5. Rolls back the transaction if an error occurs
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static void saveToDatabase() {
    	
        try {
        	// Disable auto-commit so multiple database operations can be
            // treated as one transaction.
            db.setAutoCommit(false);

            // Delete all existing records before saving the current data.
            try (Statement st = db.createStatement()) {
                st.executeUpdate("DELETE FROM students");
                st.executeUpdate("DELETE FROM courses");
                st.executeUpdate("DELETE FROM prerequisites");
                st.executeUpdate("DELETE FROM completed");
                st.executeUpdate("DELETE FROM enrollments");
                st.executeUpdate("DELETE FROM waitlist");
            }

            /* -------------------------------------------------------------------------------------------------------------------------------
             * Save students
             * ------------------------------------------------------------------------------------------------------------------------------- */
            try (PreparedStatement ps = db.prepareStatement("INSERT INTO students VALUES(?,?,?)")) {
            	
            	// Add every student to a batch insert.
                for (Student s : studentList) {
                    ps.setString(1, s.id);
                    ps.setString(2, s.name);
                    ps.setInt(3, s.year);
                    ps.addBatch();
                }
                
                // Execute all student inserts at once.
                ps.executeBatch();
            }

            /* -------------------------------------------------------------------------------------------------------------------------------
             * Save courses, prerequisites, enrollments, and waitlists
             * ------------------------------------------------------------------------------------------------------------------------------- */
            try (PreparedStatement psCourse = db.prepareStatement("INSERT INTO courses VALUES(?,?,?)");
                 PreparedStatement psPre = db.prepareStatement("INSERT INTO prerequisites VALUES(?,?)");
                 PreparedStatement psEnroll = db.prepareStatement("INSERT INTO enrollments VALUES(?,?,?)");
                 PreparedStatement psWait = db.prepareStatement("INSERT INTO waitlist VALUES(?,?,?,?)")
    		) {

            	// Save every course and its related records.
                for (Course c : courseList) {
                	
                	// Save the basic course information.
                    psCourse.setString(1, c.code);
                    psCourse.setString(2, c.title);
                    psCourse.setInt(3, c.capacity);
                    psCourse.addBatch();

                    // Save each prerequisite for this course.
                    for (String p : c.prerequisites) {
                        psPre.setString(1, c.code);
                        psPre.setString(2, p);
                        psPre.addBatch();
                    }

                    // Save every enrolled student for this course.
                    for (Enrollment e : c.roster) {
                        psEnroll.setString(1, e.studentId);
                        psEnroll.setString(2, c.code);
                        psEnroll.setLong(3, e.timestamp);
                        psEnroll.addBatch();
                    }

                    // Save every waitlisted student for this course.
                    for (WaitEntry w : c.waitlist) {
                        psWait.setString(1, w.studentId);
                        psWait.setString(2, c.code);
                        psWait.setInt(3, w.yearLevel);
                        psWait.setLong(4, w.timestamp);
                        psWait.addBatch();
                    }
                }

                // Execute all course-related inserts.
                psCourse.executeBatch();
                psPre.executeBatch();
                psEnroll.executeBatch();
                psWait.executeBatch();
            }

            /* -------------------------------------------------------------------------------------------------------------------------------
             * Save completed courses
             * ------------------------------------------------------------------------------------------------------------------------------- */
            try (PreparedStatement ps = db.prepareStatement("INSERT INTO completed VALUES(?,?)")) {
            	
            	// Save every completed course for every student.
                for (Student s : studentList) {
                    for (String code : s.completed) {
                        ps.setString(1, s.id);
                        ps.setString(2, code);
                        ps.addBatch();
                    }
                }
                
                // Execute all completed-course inserts.
                ps.executeBatch();
            }

            // Commit the transaction, permanently saving all changes.
            db.commit();
            
        } catch (SQLException e) {
        	// If saving fails, display an error.
            System.out.println(" Save failed: " + e.getMessage());
            
            try { 
            	// Undo any partial database changes.
            	db.rollback(); 
            	
        	} catch (SQLException ignored) {}
            
        } finally {
            try { 
            	// Restore normal auto-commit behavior.
            	db.setAutoCommit(true); 
            	
        	} catch (SQLException ignored) {}
        }
    }

    /* -------------------------------------------------------------------------------------------------------------------------------
     * CLOSE DATABASE: Closes the SQLite database connection when the program exits.
     * ------------------------------------------------------------------------------------------------------------------------------- */
    static void closeDatabase() {
    	
        try {
            if (db != null) db.close();
        } catch (SQLException ignored) {}
    }
}




