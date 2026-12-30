package com.learning.runner;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import com.learning.entity.Address;
import com.learning.entity.Department;
import com.learning.entity.Student;
import com.learning.entity.StudentProfile;
import com.learning.exception.StudentNotFoundException;
import com.learning.service.department.IDepartmentService;
import com.learning.service.student.IStudentService;

import jakarta.persistence.EntityNotFoundException;

@Component
public class StudentCliRunner implements CommandLineRunner {

	private final IStudentService studentService;

	private final IDepartmentService departmentService;

	public StudentCliRunner(IStudentService studentService, IDepartmentService departmentService) {
		this.studentService = studentService;
		this.departmentService = departmentService;
	}

	@Override
	public void run(String... args) {
		runCli(System.in, System.out);
	}

	void runCli(InputStream in, PrintStream out) {
		Scanner scanner = new Scanner(in);
		boolean running = true;

		while (running) {
			printMenu(out);
			String choice = readLine(scanner);
			if (choice == null) {
				break;
			}

			switch (choice) {
				case "1" -> handleCreate(scanner, out);
				case "2" -> handleFindById(scanner, out);
				case "3" -> handleRemove(scanner, out);
				case "4" -> handleUpdate(scanner, out);
				case "5" -> handleCreateDepartment(scanner, out);
				case "6" -> handleAssignDepartment(scanner, out);
				case "7" -> handleUpdateProfile(scanner, out);
				case "8" -> handleFindStudentsByDepartment(scanner, out);
				case "9" -> handleFindAllStudents(scanner, out);
				case "10" -> handleFindAllStudentsByDepartment(scanner, out);
				case "11" -> {
					out.println("Exiting...");
					running = false;
				}
				default -> out.println("Invalid option. Please choose 1-11.");
			}
		}
	}

	private void printMenu(PrintStream out) {
		out.println();
		out.println("=== Student Management CLI ===");
		out.println("1. Create student");
		out.println("2. Find student by ID");
		out.println("3. Remove student");
		out.println("4. Update student");
		out.println("5. Create department");
		out.println("6. Assign department to student");
		out.println("7. Add/update student profile");
		out.println("8. List students by department ID");
		out.println("9. Show all students");
		out.println("10. List students by department (select from list)");
		out.println("11. Exit");
		out.print("Select an option: ");
	}

	private void handleFindAllStudentsByDepartment(Scanner scanner, PrintStream out) {
		List<Department> departments;
		try {
			departments = departmentService.findAll();
		}
		catch (RuntimeException e) {
			out.println("Error fetching departments: " + e.getMessage());
			return;
		}

		if (departments.isEmpty()) {
			out.println("No departments found. Please create a department first.");
			return;
		}

		out.println("Available Departments:");
		printDepartments(out, departments);
		out.print("Select department number: ");
		String deptChoice = readLine(scanner);
		if (deptChoice == null) {
			return;
		}
		if (deptChoice.isBlank()) {
			out.println("No department selected.");
			return;
		}

		Department selectedDepartment = parseDepartmentSelection(out, departments, deptChoice);
		if (selectedDepartment == null) {
			return;
		}

		try {
			List<Student> students = studentService.findAllByDepartmentId(selectedDepartment.getId());
			if (students.isEmpty()) {
				out.println("No students found for department " + selectedDepartment.getName() + " (ID: "
						+ selectedDepartment.getId() + ").");
				return;
			}
			printStudentsTable(out, students);
		}
		catch (RuntimeException e) {
			out.println("Error fetching students for department: " + e.getMessage());
		}
	}

	private void handleFindAllStudents(Scanner scanner, PrintStream out) {
		final int pageSize = 5;
		int page = 0;

		while (true) {
			List<Student> students;
			try {
				students = studentService.findAll(page);
			}
			catch (RuntimeException e) {
				out.println("Error fetching students: " + e.getMessage());
				return;
			}

			if (students.isEmpty()) {
				if (page == 0) {
					out.println("No students found.");
					return;
				}
				out.println("No more students.");
				page--;
				continue;
			}

			printStudentsTable(out, students);
			out.println("Page " + (page + 1));

			boolean hasPrevious = page > 0;
			boolean hasNext = students.size() == pageSize;
			if (!hasPrevious && !hasNext) {
				return;
			}

			List<String> options = new ArrayList<>();
			if (hasPrevious) {
				options.add("[p] Previous");
			}
			if (hasNext) {
				options.add("[n] Next");
			}
			options.add("[q/Enter] Back");
			String prompt = String.join(" | ", options) + ": ";

			while (true) {
				out.print(prompt);
				String nav = readLine(scanner);
				if (nav == null || nav.isBlank() || nav.equalsIgnoreCase("q")) {
					return;
				}
				if (nav.equalsIgnoreCase("n") && hasNext) {
					page++;
					break;
				}
				if (nav.equalsIgnoreCase("p") && hasPrevious) {
					page--;
					break;
				}
				out.println("Invalid option.");
			}
		}
	}

	private void handleFindStudentsByDepartment(Scanner scanner, PrintStream out) {
		Long departmentId = promptPositiveLong(scanner, out, "Enter department ID: ");
		if (departmentId == null) {
			return;
		}

		try {
			List<Student> students = studentService.findAllByDepartmentId(departmentId);
			if (students.isEmpty()) {
				out.println("No students found for department ID: " + departmentId);
				return;
			}
			printStudentsTable(out, students);
		}
		catch (RuntimeException e) {
			out.println("Error fetching students for department: " + e.getMessage());
		}
	}

	private void handleUpdateProfile(Scanner scanner, PrintStream out) {
		Long studentId = promptPositiveLong(scanner, out, "Enter student ID to update profile: ");
		if (studentId == null) {
			return;
		}

		Student existingStudent;
		try {
			existingStudent = studentService.findById(studentId);
		}
		catch (StudentNotFoundException e) {
			out.println(e.getMessage());
			return;
		}
		catch (RuntimeException e) {
			out.println("Error finding student: " + e.getMessage());
			return;
		}

		StudentProfile existingProfile = existingStudent.getProfile();
		boolean isUpdate = existingProfile != null;
		if (Objects.nonNull(existingProfile)) {
		}

		String bio = promptNonBlank(scanner, out, "Enter bio: ");
		if (bio == null) {
			return;
		}

		StudentProfile profile = Objects.nonNull(existingProfile) ? existingProfile : new StudentProfile();
		profile.setBio(bio);
		profile.setStudent(existingStudent);

		Student toUpdate = new Student();
		toUpdate.setId(existingStudent.getId());
		toUpdate.setIsMonitor(null);
		toUpdate.setProfile(profile);

		try {
			studentService.update(toUpdate);
			String action = isUpdate ? "updated" : "added";
			out.println("Profile " + action + " for student " + existingStudent.getName() + " (ID: "
					+ existingStudent.getId() + ").");
		}
		catch (StudentNotFoundException e) {
			out.println(e.getMessage());
		}
		catch (DataIntegrityViolationException e) {
			out.println("Error updating student profile: " + e.getMessage());
		}
		catch (RuntimeException e) {
			out.println("Error updating student profile: " + e.getMessage());
		}
	}

	private void handleAssignDepartment(Scanner scanner, PrintStream out) {
		Long studentId = promptPositiveLong(scanner, out, "Enter student ID to update: ");
		if (studentId == null) {
			return;
		}

		Student existingStudent;
		try {
			existingStudent = studentService.findById(studentId);
		}
		catch (StudentNotFoundException e) {
			out.println(e.getMessage());
			return;
		}
		catch (RuntimeException e) {
			out.println("Error finding student: " + e.getMessage());
			return;
		}

		List<Department> departments;
		try {
			departments = departmentService.findAll();
		}
		catch (RuntimeException e) {
			out.println("Error fetching departments: " + e.getMessage());
			return;
		}

		if (departments.isEmpty()) {
			out.println("No departments found. Please create a department first.");
			return;
		}

		out.println("Available Departments:");
		printDepartments(out, departments);
		out.print("Select department number: ");
		String deptChoice = readLine(scanner);
		if (deptChoice == null) {
			return;
		}
		if (deptChoice.isBlank()) {
			out.println("No department selected.");
			return;
		}

		Department selectedDepartment = parseDepartmentSelection(out, departments, deptChoice);
		if (selectedDepartment == null) {
			return;
		}

		Student toUpdate = new Student();
		toUpdate.setId(existingStudent.getId());
		toUpdate.setIsMonitor(null);
		toUpdate.setDepartment(selectedDepartment);

		try {
			studentService.update(toUpdate);
			out.println("Department updated for student " + existingStudent.getName() + " (ID: "
					+ existingStudent.getId() + ") -> " + selectedDepartment.getName());
		}
		catch (StudentNotFoundException e) {
			out.println(e.getMessage());
		}
		catch (DataIntegrityViolationException e) {
			out.println("Error updating student department: " + e.getMessage());
		}
		catch (RuntimeException e) {
			out.println("Error updating student department: " + e.getMessage());
		}
	}

	private void handleCreateDepartment(Scanner scanner, PrintStream out) {
		String name = promptNonBlank(scanner, out, "Enter department name: ");
		if (name == null) {
			return;
		}
		String departmentCode = promptNonBlank(scanner, out, "Enter department code: ");
		if (departmentCode == null) {
			return;
		}

		List<Student> students = new ArrayList<>();
		while (true) {
			out.print("Add a student to this department? (y/n, leave blank to skip): ");
			String addStudentChoice = readLine(scanner);
			if (addStudentChoice == null) {
				return;
			}
			if (addStudentChoice.isBlank() || addStudentChoice.equalsIgnoreCase("n")) {
				break;
			}
			if (!addStudentChoice.equalsIgnoreCase("y")) {
				out.println("Invalid option. Please enter y or n.");
				continue;
			}

			String studentName = promptNonBlank(scanner, out, "  Enter student name: ");
			if (studentName == null) {
				return;
			}
			String studentEmail = promptNonBlank(scanner, out, "  Enter student email: ");
			if (studentEmail == null) {
				return;
			}
			Integer studentAge = promptPositiveInt(scanner, out, "  Enter student age: ");
			if (studentAge == null) {
				return;
			}
			students.add(new Student(studentName, studentEmail, studentAge));
		}

		Department department = new Department(name, departmentCode);
		try {
			if (!students.isEmpty()) {
				departmentService.save(department, students);
			}
			else {
				departmentService.save(department);
			}
			out.println("Department created: " + department);
		}
		catch (DataIntegrityViolationException e) {
			out.println("Department already exists or violates constraints: " + name);
		}
		catch (RuntimeException e) {
			out.println("Error creating department: " + e.getMessage());
		}
	}

	private void handleCreate(Scanner scanner, PrintStream out) {
		String name = promptNonBlank(scanner, out, "Enter name: ");
		if (name == null) {
			return;
		}

		String email = promptNonBlank(scanner, out, "Enter email: ");
		if (email == null) {
			return;
		}

		Integer age = promptPositiveInt(scanner, out, "Enter age: ");
		if (age == null) {
			return;
		}

		out.println("Current Address (leave blank to skip):");
		out.print("  Enter country: ");
		String currentCountry = readLine(scanner);
		if (currentCountry == null) {
			return;
		}
		out.print("  Enter state: ");
		String currentState = readLine(scanner);
		if (currentState == null) {
			return;
		}

		out.println("Permanent Address (leave blank to skip):");
		out.print("  Enter country: ");
		String permanentCountry = readLine(scanner);
		if (permanentCountry == null) {
			return;
		}
		out.print("  Enter state: ");
		String permanentState = readLine(scanner);
		if (permanentState == null) {
			return;
		}

		out.println("Student Profile (leave blank to skip):");
		out.print("  Enter bio: ");
		String bio = readLine(scanner);
		if (bio == null) {
			return;
		}

		List<Department> departments;
		try {
			departments = departmentService.findAll();
		}
		catch (RuntimeException e) {
			out.println("Error fetching departments: " + e.getMessage());
			return;
		}

		Department selectedDepartment = null;
		if (departments.isEmpty()) {
			out.println("No departments found. Continuing without a department.");
		}
		else {
			out.println("Available Departments (leave blank to skip):");
			printDepartments(out, departments);
			out.print("Select department number: ");
			String deptChoice = readLine(scanner);
			if (deptChoice == null) {
				return;
			}
			if (!deptChoice.isBlank()) {
				selectedDepartment = parseDepartmentSelection(out, departments, deptChoice);
				if (selectedDepartment == null) {
					return;
				}
			}
		}

		Student student = new Student(name, email, age);
		student.setCurrentAddress(buildAddress(currentCountry, currentState));
		student.setPermanentAddress(buildAddress(permanentCountry, permanentState));
		student.setDepartment(selectedDepartment);

		try {
			if (!bio.isBlank()) {
				StudentProfile profile = new StudentProfile(bio);
				studentService.save(student, profile);
			}
			else {
				studentService.save(student);
			}
			out.println("Student created:");
			printStudentTable(out, student);
		}
		catch (DataIntegrityViolationException e) {
			e.printStackTrace();
		}
		catch (RuntimeException e) {
			out.println("Error creating student: " + e.getMessage());
		}
	}

	private void handleFindById(Scanner scanner, PrintStream out) {
		Long id = promptPositiveLong(scanner, out, "Enter student ID: ");
		if (id == null) {
			return;
		}

		Student student;
		try {
			student = studentService.findById(id);
		}
		catch (StudentNotFoundException e) {
			out.println(e.getMessage());
			return;
		}
		catch (RuntimeException e) {
			out.println("Error finding student: " + e.getMessage());
			return;
		}

		printStudentOnlyTable(out, student);

		while (true) {
			out.println("View related details?");
			out.println("  1. View department");
			out.println("  2. View skills");
			out.println("  3. View both (department & skills)");
			out.println("  4. Done");
			out.print("Select an option (leave blank to skip): ");
			String option = readLine(scanner);
			if (option == null || option.isBlank() || option.equals("4")) {
				break;
			}

			switch (option) {
				case "1" -> printStudentDepartment(out, student.getId());
				case "2" -> printStudentSkills(out, student.getId());
				case "3" -> {
					printStudentDepartment(out, student.getId());
					printStudentSkills(out, student.getId());
				}
				default -> out.println("Invalid option. Please choose 1-4.");
			}
		}
	}

	private void printStudentSkills(PrintStream out, Long studentId) {
		try {
			Set<String> skills = studentService.findSkillsByStudentId(studentId);
			if (skills == null || skills.isEmpty()) {
				out.println("Skills: None");
				return;
			}
			out.println("Skills: " + formatSkills(skills));
		}
		catch (RuntimeException e) {
			out.println("Error loading skills: " + e.getMessage());
		}
	}

	private void printStudentDepartment(PrintStream out, Long studentId) {
		try {
			Department department = departmentService.findByStudentId(studentId);
			out.println("Department:");
			out.println("  ID: " + department.getId());
			out.println("  Name: " + department.getName());
			out.println("  Code: "
					+ (department.getCode() != null && !department.getCode().isBlank() ? department.getCode() : "-"));
		}
		catch (EntityNotFoundException e) {
			out.println("Department: None");
		}
		catch (RuntimeException e) {
			out.println("Error loading department: " + e.getMessage());
		}
	}

	private void handleRemove(Scanner scanner, PrintStream out) {
		Long id = promptPositiveLong(scanner, out, "Enter student ID to remove: ");
		if (id == null) {
			return;
		}

		try {
			studentService.remove(id);
			out.println("Student removed with id: " + id);
		}
		catch (StudentNotFoundException e) {
			out.println(e.getMessage());
		}
		catch (RuntimeException e) {
			out.println("Error removing student: " + e.getMessage());
		}
	}

	private void handleUpdate(Scanner scanner, PrintStream out) {
		Long id = promptPositiveLong(scanner, out, "Enter student ID to update: ");
		if (id == null) {
			return;
		}

		out.println("Leave blank to keep the current value.");

		out.print("Enter name: ");
		String nameInput = readLine(scanner);
		if (nameInput == null) {
			return;
		}
		String name = nameInput.isBlank() ? null : nameInput;

		out.print("Enter email: ");
		String emailInput = readLine(scanner);
		if (emailInput == null) {
			return;
		}
		String email = emailInput.isBlank() ? null : emailInput;

		out.print("Enter age: ");
		String ageInput = readLine(scanner);
		if (ageInput == null) {
			return;
		}
		Integer age = null;
		if (!ageInput.isBlank()) {
			try {
				age = Integer.parseInt(ageInput);
				if (age <= 0) {
					out.println("Please enter a positive number.");
					return;
				}
			}
			catch (NumberFormatException e) {
				out.println("Invalid number: " + ageInput);
				return;
			}
		}

		out.print("Enter isMonitor (1 for yes, 0 for no): ");
		String isMonitorInput = readLine(scanner);
		if (isMonitorInput == null) {
			return;
		}
		Boolean isMonitor = null;
		if (!isMonitorInput.isBlank()) {
			switch (isMonitorInput) {
				case "1" -> isMonitor = true;
				case "0" -> isMonitor = false;
				default -> {
					out.println("Invalid value for isMonitor. Please enter 1 or 0.");
					return;
				}
			}
		}

		out.println("Current Address (leave blank to keep current value):");
		out.print("  Enter country: ");
		String currentCountry = readLine(scanner);
		if (currentCountry == null) {
			return;
		}
		out.print("  Enter state: ");
		String currentState = readLine(scanner);
		if (currentState == null) {
			return;
		}
		Address currentAddress = buildAddress(currentCountry, currentState);

		out.println("Permanent Address (leave blank to keep current value):");
		out.print("  Enter country: ");
		String permanentCountry = readLine(scanner);
		if (permanentCountry == null) {
			return;
		}
		out.print("  Enter state: ");
		String permanentState = readLine(scanner);
		if (permanentState == null) {
			return;
		}
		Address permanentAddress = buildAddress(permanentCountry, permanentState);

		out.print("Enter skills (comma-separated): ");
		String skillsInput = readLine(scanner);
		if (skillsInput == null) {
			return;
		}
		Set<String> skills = parseSkills(skillsInput);

		out.println("Student Profile (leave blank to keep current value):");
		out.print("  Enter bio: ");
		String bioInput = readLine(scanner);
		if (bioInput == null) {
			return;
		}
		String bio = bioInput.isBlank() ? null : bioInput;

		if (name == null && email == null && age == null && isMonitor == null && currentAddress == null
				&& permanentAddress == null && skills == null && bio == null) {
			out.println("No changes made.");
			return;
		}

		StudentProfile profile = null;
		if (bio != null) {
			Student existingStudent;
			try {
				existingStudent = studentService.findById(id);
			}
			catch (StudentNotFoundException e) {
				out.println(e.getMessage());
				return;
			}
			catch (RuntimeException e) {
				out.println("Error finding student: " + e.getMessage());
				return;
			}
			StudentProfile existingProfile = existingStudent.getProfile();
			profile = Objects.nonNull(existingProfile) ? existingProfile : new StudentProfile();
			profile.setBio(bio);
			profile.setStudent(existingStudent);
		}

		Student toUpdate = new Student();
		toUpdate.setId(id);
		if (name != null) {
			toUpdate.setName(name);
		}
		if (email != null) {
			toUpdate.setEmail(email);
		}
		if (age != null) {
			toUpdate.setAge(age);
		}
		toUpdate.setIsMonitor(isMonitor);
		toUpdate.setCurrentAddress(currentAddress);
		toUpdate.setPermanentAddress(permanentAddress);
		toUpdate.setSkills(skills);
		toUpdate.setProfile(profile);

		try {
			studentService.update(toUpdate);
			out.println("Student updated.");
		}
		catch (StudentNotFoundException e) {
			out.println(e.getMessage());
		}
		catch (DataIntegrityViolationException e) {
			e.printStackTrace();
		}
		catch (RuntimeException e) {
			out.println("Error updating student: " + e.getMessage());
		}
	}

	private String promptNonBlank(Scanner scanner, PrintStream out, String prompt) {
		out.print(prompt);
		String value = readLine(scanner);
		if (value == null) {
			return null;
		}
		if (value.isBlank()) {
			out.println("Value cannot be empty.");
			return null;
		}
		return value;
	}

	private Integer promptPositiveInt(Scanner scanner, PrintStream out, String prompt) {
		out.print(prompt);
		String raw = readLine(scanner);
		if (raw == null) {
			return null;
		}
		try {
			int value = Integer.parseInt(raw);
			if (value <= 0) {
				out.println("Please enter a positive number.");
				return null;
			}
			return value;
		}
		catch (NumberFormatException e) {
			out.println("Invalid number: " + raw);
			return null;
		}
	}

	private Long promptPositiveLong(Scanner scanner, PrintStream out, String prompt) {
		out.print(prompt);
		String raw = readLine(scanner);
		if (raw == null) {
			return null;
		}
		try {
			long value = Long.parseLong(raw);
			if (value <= 0) {
				out.println("Please enter a positive ID.");
				return null;
			}
			return value;
		}
		catch (NumberFormatException e) {
			out.println("Invalid ID: " + raw);
			return null;
		}
	}

	private void printStudentTable(PrintStream out, Student student) {
		printStudentsTable(out, List.of(student));
	}

	private void printStudentOnlyTable(PrintStream out, Student student) {
		String currentAddress = formatAddress(student.getCurrentAddress());
		String permanentAddress = formatAddress(student.getPermanentAddress());
		String bio = formatProfileBio(student.getProfile());

		int idWidth = Math.max("ID".length(), String.valueOf(student.getId()).length());
		int nameWidth = Math.max("Name".length(), student.getName().length());
		int emailWidth = Math.max("Email".length(), student.getEmail().length());
		int ageWidth = Math.max("Age".length(), String.valueOf(student.getAge()).length());
		int isMonitorWidth = Math.max("Is Monitor".length(), String.valueOf(student.getIsMonitor()).length());
		int currentAddressWidth = Math.max("Current Address".length(), currentAddress.length());
		int permanentAddressWidth = Math.max("Permanent Address".length(), permanentAddress.length());
		int bioWidth = Math.max("Bio".length(), bio.length());

		String border = "+" + "-".repeat(idWidth + 2) + "+" + "-".repeat(nameWidth + 2) + "+"
				+ "-".repeat(emailWidth + 2) + "+" + "-".repeat(ageWidth + 2) + "+" + "-".repeat(isMonitorWidth + 2)
				+ "+" + "-".repeat(currentAddressWidth + 2) + "+" + "-".repeat(permanentAddressWidth + 2) + "+"
				+ "-".repeat(bioWidth + 2) + "+";
		String rowFormat = "| %-" + idWidth + "s | %-" + nameWidth + "s | %-" + emailWidth + "s | %-" + ageWidth
				+ "s | %-" + isMonitorWidth + "s | %-" + currentAddressWidth + "s | %-" + permanentAddressWidth
				+ "s | %-" + bioWidth + "s |%n";

		out.println(border);
		out.printf(rowFormat, "ID", "Name", "Email", "Age", "Is Monitor", "Current Address", "Permanent Address",
				"Bio");
		out.println(border);
		out.printf(rowFormat, String.valueOf(student.getId()), student.getName(), student.getEmail(),
				String.valueOf(student.getAge()), String.valueOf(student.getIsMonitor()), currentAddress,
				permanentAddress, bio);
		out.println(border);
	}

	private void printStudentsTable(PrintStream out, List<Student> students) {
		int idWidth = "ID".length();
		int nameWidth = "Name".length();
		int emailWidth = "Email".length();
		int ageWidth = "Age".length();
		int isMonitorWidth = "Is Monitor".length();
		int currentAddressWidth = "Current Address".length();
		int permanentAddressWidth = "Permanent Address".length();
		int skillsWidth = "Skills".length();
		int departmentWidth = "Department".length();
		int bioWidth = "Bio".length();

		for (Student student : students) {
			idWidth = Math.max(idWidth, String.valueOf(student.getId()).length());
			nameWidth = Math.max(nameWidth, student.getName().length());
			emailWidth = Math.max(emailWidth, student.getEmail().length());
			ageWidth = Math.max(ageWidth, String.valueOf(student.getAge()).length());
			isMonitorWidth = Math.max(isMonitorWidth, String.valueOf(student.getIsMonitor()).length());
			currentAddressWidth = Math.max(currentAddressWidth, formatAddress(student.getCurrentAddress()).length());
			permanentAddressWidth = Math.max(permanentAddressWidth,
					formatAddress(student.getPermanentAddress()).length());
			skillsWidth = Math.max(skillsWidth, formatSkills(student.getSkills()).length());
			departmentWidth = Math.max(departmentWidth, formatDepartment(student.getDepartment()).length());
			bioWidth = Math.max(bioWidth, formatProfileBio(student.getProfile()).length());
		}

		String border = "+" + "-".repeat(idWidth + 2) + "+" + "-".repeat(nameWidth + 2) + "+"
				+ "-".repeat(emailWidth + 2) + "+" + "-".repeat(ageWidth + 2) + "+" + "-".repeat(isMonitorWidth + 2)
				+ "+" + "-".repeat(currentAddressWidth + 2) + "+" + "-".repeat(permanentAddressWidth + 2) + "+"
				+ "-".repeat(skillsWidth + 2) + "+" + "-".repeat(departmentWidth + 2) + "+" + "-".repeat(bioWidth + 2)
				+ "+";
		String rowFormat = "| %-" + idWidth + "s | %-" + nameWidth + "s | %-" + emailWidth + "s | %-" + ageWidth
				+ "s | %-" + isMonitorWidth + "s | %-" + currentAddressWidth + "s | %-" + permanentAddressWidth
				+ "s | %-" + skillsWidth + "s | %-" + departmentWidth + "s | %-" + bioWidth + "s |%n";

		out.println(border);
		out.printf(rowFormat, "ID", "Name", "Email", "Age", "Is Monitor", "Current Address", "Permanent Address",
				"Skills", "Department", "Bio");
		out.println(border);
		for (Student student : students) {
			out.printf(rowFormat, String.valueOf(student.getId()), student.getName(), student.getEmail(),
					String.valueOf(student.getAge()), String.valueOf(student.getIsMonitor()),
					formatAddress(student.getCurrentAddress()), formatAddress(student.getPermanentAddress()),
					formatSkills(student.getSkills()), formatDepartment(student.getDepartment()),
					formatProfileBio(student.getProfile()));
		}
		out.println(border);
	}

	private Set<String> parseSkills(String input) {
		if (input.isBlank()) {
			return null;
		}
		Set<String> skills = new LinkedHashSet<>();
		for (String part : input.split(",")) {
			String trimmed = part.trim();
			if (!trimmed.isEmpty()) {
				skills.add(trimmed);
			}
		}
		return skills.isEmpty() ? null : skills;
	}

	private String formatSkills(Set<String> skills) {
		if (skills == null || skills.isEmpty()) {
			return "-";
		}
		return String.join(", ", skills);
	}

	private Address buildAddress(String country, String state) {
		if (country.isBlank() && state.isBlank()) {
			return null;
		}
		Address address = new Address();
		if (!country.isBlank()) {
			address.setCountry(country);
		}
		if (!state.isBlank()) {
			address.setState(state);
		}
		return address;
	}

	private String formatAddress(Address address) {
		if (address == null) {
			return "-";
		}
		String country = address.getCountry();
		String state = address.getState();
		boolean hasState = state != null && !state.isBlank();
		boolean hasCountry = country != null && !country.isBlank();
		if (hasState && hasCountry) {
			return state + ", " + country;
		}
		if (hasState) {
			return state;
		}
		if (hasCountry) {
			return country;
		}
		return "-";
	}

	private String formatProfileBio(StudentProfile profile) {
		if (profile == null || profile.getBio() == null || profile.getBio().isBlank()) {
			return "-";
		}
		return profile.getBio();
	}

	private String formatDepartment(Department department) {
		if (Objects.nonNull(department)) {
			String code = department.getCode();
			if (code != null && !code.isBlank()) {
				return department.getName() + " (" + code + ")";
			}
			return department.getName();
		}
		return "-";
	}

	private void printDepartments(PrintStream out, List<Department> departments) {
		for (int i = 0; i < departments.size(); i++) {
			Department dept = departments.get(i);
			out.printf("  %d. %s (ID: %d)%n", i + 1, dept.getName(), dept.getId());
		}
	}

	private Department parseDepartmentSelection(PrintStream out, List<Department> departments, String choice) {
		try {
			int index = Integer.parseInt(choice);
			if (index < 1 || index > departments.size()) {
				out.println("Invalid department option. Please choose 1-" + departments.size() + ".");
				return null;
			}
			return departments.get(index - 1);
		}
		catch (NumberFormatException e) {
			out.println("Invalid number: " + choice);
			return null;
		}
	}

	private String readLine(Scanner scanner) {
		if (!scanner.hasNextLine()) {
			return null;
		}
		return scanner.nextLine().trim();
	}

}
