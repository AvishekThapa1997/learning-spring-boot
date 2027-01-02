package com.learning.authentication.runner;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Scanner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.learning.authentication.dto.UserRegisterRequestDto;
import com.learning.authentication.service.auth.IAuthService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AuthCliRunner implements CommandLineRunner {

	private final IAuthService authService;

	@Override
	public void run(String... args) {
		runCli(System.in, System.out);
	}

	void runCli(InputStream in, PrintStream out) {
		Scanner scanner = new Scanner(in);
		boolean running = true;

		while (running) {
			printMenu(out);
			if (!scanner.hasNextLine()) {
				break;
			}
			String choice = scanner.nextLine().trim();

			switch (choice) {
				case "1" -> handleCreateUser(scanner, out);
				case "2" -> handleVerifyUser(scanner, out);
				case "0" -> {
					out.println("Exiting...");
					running = false;
				}
				default -> out.println("Invalid option. Please choose 1, 2, or 0.");
			}
		}
	}

	private void printMenu(PrintStream out) {
		out.println();
		out.println("=== Spring Authentication CLI ===");
		out.println("1. Create user");
		out.println("2. Verify user (email & password)");
		out.println("0. Exit");
		out.print("Select an option: ");
	}

	private void handleCreateUser(Scanner scanner, PrintStream out) {
		String name = promptNonBlank(scanner, out, "Name: ");
		if (name == null) {
			return;
		}
		String email = promptNonBlank(scanner, out, "Email: ");
		if (email == null) {
			return;
		}
		String password = promptNonBlank(scanner, out, "Password: ");
		if (password == null) {
			return;
		}
		try {
			authService.registerUser(new UserRegisterRequestDto(email, password, name));
			out.println("User created successfully.");
		}
		catch (RuntimeException e) {
			out.println("Error creating user: " + e.getMessage());
		}
	}

	private void handleVerifyUser(Scanner scanner, PrintStream out) {
		String email = promptNonBlank(scanner, out, "Email: ");
		if (email == null) {
			return;
		}
		String password = promptNonBlank(scanner, out, "Password: ");
		if (password == null) {
			return;
		}

		try {
			boolean verified = authService.verifyUser(email, password);
			if (verified) {
				out.println("User verified successfully.");
			}
			else {
				out.println("Invalid email or password.");
			}
		}
		catch (RuntimeException e) {
			out.println("Error verifying user: " + e.getMessage());
		}
	}

	private String promptNonBlank(Scanner scanner, PrintStream out, String prompt) {
		while (true) {
			out.print(prompt);
			if (!scanner.hasNextLine()) {
				return null;
			}
			String value = scanner.nextLine().trim();
			if (!value.isEmpty()) {
				return value;
			}
			out.println("Value cannot be empty. Please try again.");
		}
	}

}
