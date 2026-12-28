package com.learning.runner;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import com.learning.entity.Address;
import com.learning.entity.Department;
import com.learning.entity.Student;
import com.learning.exception.StudentNotFoundException;
import com.learning.service.department.IDepartmentService;
import com.learning.service.student.IStudentService;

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
				case "7" -> {
					out.println("Exiting...");
					running = false;
				}
				default -> out.println("Invalid option. Please choose 1-7.");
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
		out.println("7. Exit");
		out.print("Select an option: ");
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
		String departmentCode = promptNonBlank(scanner, out, "Enter department code: ");
		if (name == null) {
			return;
		}

		Department department = new Department(name, departmentCode);
		try {
			departmentService.save(department);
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
			studentService.save(student);
			out.println("Student created: " + student);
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

		try {
			Student student = studentService.findById(id);
			printStudentTable(out, student);
		}
		catch (StudentNotFoundException e) {
			e.printStackTrace();
		}
		catch (RuntimeException e) {
			out.println("Error finding student: " + e.getMessage());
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

		if (name == null && email == null && age == null && isMonitor == null && currentAddress == null
				&& permanentAddress == null && skills == null) {
			out.println("No changes made.");
			return;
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
		String id = String.valueOf(student.getId());
		String name = student.getName();
		String email = student.getEmail();
		String age = String.valueOf(student.getAge());
		String isMonitor = String.valueOf(student.getIsMonitor());
		String currentAddress = formatAddress(student.getCurrentAddress());
		String permanentAddress = formatAddress(student.getPermanentAddress());
		String skills = formatSkills(student.getSkills());
		String department = formatDepartment(student.getDepartment());

		int idWidth = Math.max("ID".length(), id.length());
		int nameWidth = Math.max("Name".length(), name.length());
		int emailWidth = Math.max("Email".length(), email.length());
		int ageWidth = Math.max("Age".length(), age.length());
		int isMonitorWidth = Math.max("Is Monitor".length(), isMonitor.length());
		int currentAddressWidth = Math.max("Current Address".length(), currentAddress.length());
		int permanentAddressWidth = Math.max("Permanent Address".length(), permanentAddress.length());
		int skillsWidth = Math.max("Skills".length(), skills.length());
		int departmentWidth = Math.max("Department".length(), department.length());

		String border = "+" + "-".repeat(idWidth + 2) + "+" + "-".repeat(nameWidth + 2) + "+"
				+ "-".repeat(emailWidth + 2) + "+" + "-".repeat(ageWidth + 2) + "+" + "-".repeat(isMonitorWidth + 2)
				+ "+" + "-".repeat(currentAddressWidth + 2) + "+" + "-".repeat(permanentAddressWidth + 2) + "+"
				+ "-".repeat(skillsWidth + 2) + "+" + "-".repeat(departmentWidth + 2) + "+";
		String rowFormat = "| %-" + idWidth + "s | %-" + nameWidth + "s | %-" + emailWidth + "s | %-" + ageWidth
				+ "s | %-" + isMonitorWidth + "s | %-" + currentAddressWidth + "s | %-" + permanentAddressWidth
				+ "s | %-" + skillsWidth + "s | %-" + departmentWidth + "s |%n";

		out.println(border);
		out.printf(rowFormat, "ID", "Name", "Email", "Age", "Is Monitor", "Current Address", "Permanent Address",
				"Skills", "Department");
		out.println(border);
		out.printf(rowFormat, id, name, email, age, isMonitor, currentAddress, permanentAddress, skills, department);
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
		String state = address.getState();
		String country = address.getCountry();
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

	private String formatDepartment(Department department) {
		if (department == null) {
			return "-";
		}
		String code = department.getCode();
		if (code != null && !code.isBlank()) {
			return department.getName() + " (" + code + ")";
		}
		return department.getName();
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
