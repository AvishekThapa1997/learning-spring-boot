package com.bank.runner;

import com.bank.dto.TransactionRecordDto;
import com.bank.entity.Account;
import com.bank.entity.User;
import com.bank.service.account.IAccountService;
import com.bank.service.bank.IBankService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Component
@RequiredArgsConstructor
public class BankCliRunner implements CommandLineRunner {

	private final IAccountService accountService;

	private final IBankService bankService;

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
				case "1" -> handleCreateAccount(scanner, out);
				case "2" -> handleGetAccountsByUser(scanner, out);
				case "3" -> handleTransferMoney(scanner, out);
				case "4" -> handleGetTransactionRecordsByUser(scanner, out);
				case "0" -> {
					out.println("Exiting...");
					running = false;
				}
				default -> out.println("Invalid option. Please choose 1, 2, 3, 4, or 0.");
			}
		}
	}

	private void printMenu(PrintStream out) {
		out.println();
		out.println("=== Bank Transactions CLI ===");
		out.println("1. Create account");
		out.println("2. Fetch all accounts for a user");
		out.println("3. Transfer money between accounts");
		out.println("4. Fetch transaction records for a user");
		out.println("0. Exit");
		out.print("Select an option: ");
	}

	private void handleCreateAccount(Scanner scanner, PrintStream out) {
		String name = promptNonBlank(scanner, out, "User name: ");
		if (name == null) {
			return;
		}
		String email = promptNonBlank(scanner, out, "User email: ");
		if (email == null) {
			return;
		}
		String phoneNumber = promptNonBlank(scanner, out, "User phone number: ");
		if (phoneNumber == null) {
			return;
		}
		BigDecimal initialBalance = promptNonNegativeAmount(scanner, out, "Initial balance: ");
		if (initialBalance == null) {
			return;
		}

		User user = new User(name, email, phoneNumber);
		try {
			accountService.createAccount(user, initialBalance);
			out.println("Account created successfully.");
		}
		catch (RuntimeException e) {
			out.println("Error creating account: " + e.getMessage());
		}
	}

	private void handleGetAccountsByUser(Scanner scanner, PrintStream out) {
		Long userId = promptPositiveLong(scanner, out, "User ID: ");
		if (userId == null) {
			return;
		}

		try {
			Slice<Account> accountSlice = accountService.findAllByUserId(userId, 0);
			List<Account> accounts = accountSlice.getContent();
			if (accounts == null || accounts.isEmpty()) {
				out.println("No accounts found for user ID " + userId + ".");
				return;
			}
			printAccountsTable(out, accountSlice.getContent());
		}
		catch (RuntimeException e) {
			out.println("Error fetching accounts: " + e.getMessage());
			return;
		}

	}

	private void handleTransferMoney(Scanner scanner, PrintStream out) {
		Long fromAccountNumber = promptPositiveLong(scanner, out, "Sender account number: ");
		if (fromAccountNumber == null) {
			return;
		}
		Long toAccountNumber = promptPositiveLong(scanner, out, "Receiver account number: ");
		if (toAccountNumber == null) {
			return;
		}
		BigDecimal amount = promptNonNegativeAmount(scanner, out, "Amount to transfer: ");
		if (amount == null) {
			return;
		}

		try {
			bankService.transferMoney(fromAccountNumber, toAccountNumber, amount);
			out.printf("Transferred %s from account %d to account %d successfully.%n", amount, fromAccountNumber,
					toAccountNumber);
		}
		catch (RuntimeException e) {
			out.println("Error transferring money: " + e.getMessage());
		}
	}

	private void handleGetTransactionRecordsByUser(Scanner scanner, PrintStream out) {
		Long userId = promptPositiveLong(scanner, out, "User ID: ");
		if (userId == null) {
			return;
		}

		int pageNumber = 0;

		while (true) {
			Slice<TransactionRecordDto> transactionDtoSlice;
			try {
				transactionDtoSlice = bankService.findTransactionRecordsByUserId(userId, pageNumber);
			}
			catch (RuntimeException e) {
				out.println("Error fetching transaction records: " + e.getMessage());
				return;
			}

			List<TransactionRecordDto> records = transactionDtoSlice == null ? List.of() : transactionDtoSlice.getContent();
			if (records.isEmpty()) {
				if (pageNumber == 0) {
					out.println("No transaction records found for user ID " + userId + ".");
					return;
				}
				out.println("No more records.");
				pageNumber--;
				continue;
			}

			printTransactionRecordsTable(out, records);
			out.printf("Page %d (showing %d rows)%n", transactionDtoSlice.getNumber() + 1,
					transactionDtoSlice.getNumberOfElements());

			boolean hasPrevious = transactionDtoSlice.hasPrevious();
			boolean hasNext = transactionDtoSlice.hasNext();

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
				if (!scanner.hasNextLine()) {
					return;
				}
				String nav = scanner.nextLine().trim();
				if (nav.isBlank() || nav.equalsIgnoreCase("q")) {
					return;
				}
				if (nav.equalsIgnoreCase("n") && hasNext) {
					pageNumber++;
					break;
				}
				if (nav.equalsIgnoreCase("p") && hasPrevious) {
					pageNumber--;
					break;
				}
				out.println("Invalid option.");
			}
		}
	}

	private void printTransactionRecordsTable(PrintStream out, List<TransactionRecordDto> records) {
		out.println();
		String headerFormat = "%-14s | %18s | %-16s | %-14s | %s%n";
		out.printf(headerFormat, "transaction_id", "transaction_amount", "transaction_type", "account_number",
				"user_name");
		out.println("-".repeat(90));

		for (TransactionRecordDto record : records) {
			out.printf(headerFormat, valueOrNull(record.transactionId()), valueOrNull(record.transactionAmount()),
					valueOrNull(record.transactionType()), valueOrNull(record.accountNumber()),
					valueOrNull(record.userName()));
		}
	}

	private void printAccountsTable(PrintStream out, List<Account> accounts) {
		out.println();
		String headerFormat = "%-8s | %15s | %-28s | %-28s%n";
		out.printf(headerFormat, "id", "balance", "created_at", "updated_at");
		out.println("-".repeat(88));

		for (Account account : accounts) {
			out.printf(headerFormat, valueOrNull(account.getNumber()), valueOrNull(account.getBalance()),
					valueOrNull(account.getCreatedAt()), valueOrNull(account.getUpdatedAt()));
		}
	}

	private String promptNonBlank(Scanner scanner, PrintStream out, String prompt) {
		out.print(prompt);
		if (!scanner.hasNextLine()) {
			return null;
		}
		String value = scanner.nextLine().trim();
		if (value.isBlank()) {
			out.println("Value cannot be empty.");
			return null;
		}
		return value;
	}

	private BigDecimal promptNonNegativeAmount(Scanner scanner, PrintStream out, String prompt) {
		String raw = promptNonBlank(scanner, out, prompt);
		if (raw == null) {
			return null;
		}
		try {
			BigDecimal amount = new BigDecimal(raw);
			if (amount.compareTo(BigDecimal.ZERO) <= 0) {
				out.println("Amount cannot be negative or zero.");
				return null;
			}
			return amount;
		}
		catch (NumberFormatException e) {
			out.println("Invalid amount. Please enter a valid number.");
			return null;
		}
	}

	private Long promptPositiveLong(Scanner scanner, PrintStream out, String prompt) {
		String raw = promptNonBlank(scanner, out, prompt);
		if (raw == null) {
			return null;
		}
		try {
			long value = Long.parseLong(raw);
			if (value <= 0) {
				out.println("Value must be greater than zero.");
				return null;
			}
			return value;
		}
		catch (NumberFormatException e) {
			out.println("Invalid number. Please enter a valid ID.");
			return null;
		}
	}

	private String valueOrNull(Object value) {
		return value == null ? "NULL" : value.toString();
	}

}
