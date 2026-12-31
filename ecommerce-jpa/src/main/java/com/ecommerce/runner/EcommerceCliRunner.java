package com.ecommerce.runner;

import com.ecommerce.dto.OrderFulfillmentAuditDto;
import com.ecommerce.service.OrderAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Component
@RequiredArgsConstructor
public class EcommerceCliRunner implements CommandLineRunner {

    private final OrderAuditService orderAuditService;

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
                case "1" -> handleOrderFulfillmentAudit(scanner, out);
                case "0" -> {
                    out.println("Exiting...");
                    running = false;
                }
                default -> out.println("Invalid option. Please choose 1 or 0.");
            }
        }
    }

    private void printMenu(PrintStream out) {
        out.println();
        out.println("=== Ecommerce JPA Learning CLI ===");
        out.println("1. Exercise 1 — Order Line-Item Fulfillment & Return Audit");
        out.println("0. Exit");
        out.print("Select an option: ");
    }

    private void handleOrderFulfillmentAudit(Scanner scanner, PrintStream out) {
        int pageNumber = 0;

        while (true) {
            Slice<OrderFulfillmentAuditDto> slice;
            try {
                slice = orderAuditService.getOrderFulfillmentAudit(pageNumber);
            } catch (RuntimeException e) {
                out.println("Error running order fulfillment audit: " + e.getMessage());
                return;
            }

            if (slice == null || slice.isEmpty()) {
                if (pageNumber == 0) {
                    out.println("No rows returned.");
                    return;
                }
                out.println("No more rows.");
                pageNumber--;
                continue;
            }

            printOrderAuditTable(out, slice.getContent());
            out.printf("Page %d (showing %d rows)%n", slice.getNumber() + 1, slice.getNumberOfElements());

            boolean hasPrevious = slice.hasPrevious();
            boolean hasNext = slice.hasNext();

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

    private void printOrderAuditTable(PrintStream out, List<OrderFulfillmentAuditDto> rows) {
        out.println();
        String headerFormat = "%-8s | %-28s | %-14s | %11s | %-10s | %14s | %-18s | %-13s | %-16s | %11s | %-9s | %12s%n";
        out.printf(
                headerFormat,
                "order_id",
                "customer_email",
                "order_status",
                "order_total",
                "payment_id",
                "payment_amount",
                "shipment_tracking",
                "order_item_id",
                "product_sku",
                "ordered_qty",
                "return_id",
                "returned_qty"
        );
        out.println("-".repeat(190));

        for (OrderFulfillmentAuditDto row : rows) {
            out.printf(
                    headerFormat,
                    valueOrNull(row.orderId()),
                    valueOrNull(row.customerEmail()),
                    valueOrNull(row.orderStatus()),
                    valueOrNull(row.orderTotal()),
                    valueOrNull(row.paymentId()),
                    valueOrNull(row.paymentAmount()),
                    valueOrNull(row.shipmentTrackingNumber()),
                    valueOrNull(row.orderItemId()),
                    valueOrNull(row.productSku()),
                    valueOrNull(row.orderedQty()),
                    valueOrNull(row.returnId()),
                    valueOrNull(row.returnedQty())
            );
        }
    }

    private String valueOrNull(Object value) {
        return value == null ? "NULL" : value.toString();
    }
}
