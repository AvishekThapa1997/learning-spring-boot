package com.ecommerce.runner;

import com.ecommerce.dto.CustomerOrderSummaryDto;
import com.ecommerce.dto.OrderFulfillmentAuditDto;
import com.ecommerce.service.CustomerSummaryService;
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
import java.util.function.Consumer;
import java.util.function.IntFunction;

@Component
@RequiredArgsConstructor
public class EcommerceCliRunner implements CommandLineRunner {

    private final OrderAuditService orderAuditService;
    private final CustomerSummaryService customerSummaryService;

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
                case "1" -> runPaginated(
                        scanner,
                        out,
                        orderAuditService::getOrderFulfillmentAudit,
                        rows -> printOrderAuditTable(out, rows)
                );
                case "2" -> runPaginated(
                        scanner,
                        out,
                        customerSummaryService::getCustomerOrderSummary,
                        rows -> printCustomerSummaryTable(out, rows)
                );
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
        out.println("=== Ecommerce JPA Learning CLI ===");
        out.println("1. Exercise 1 — Order Line-Item Fulfillment & Return Audit");
        out.println("2. Exercise 2 — Customer Order, Units & Payment Summary");
        out.println("0. Exit");
        out.print("Select an option: ");
    }

    private <T> void runPaginated(
            Scanner scanner,
            PrintStream out,
            IntFunction<Slice<T>> pageLoader,
            Consumer<List<T>> tablePrinter
    ) {
        int pageNumber = 0;

        while (true) {
            Slice<T> slice;
            try {
                slice = pageLoader.apply(pageNumber);
            } catch (UnsupportedOperationException e) {
                out.println("Not implemented yet: " + e.getMessage());
                return;
            } catch (RuntimeException e) {
                out.println("Error executing query: " + e.getMessage());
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

            tablePrinter.accept(slice.getContent());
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

    private void printCustomerSummaryTable(PrintStream out, List<CustomerOrderSummaryDto> rows) {
        out.println();
        String headerFormat = "%-8s | %-30s | %12s | %17s | %19s | %20s | %25s | %22s%n";
        out.printf(
                headerFormat,
                "user_id",
                "customer_email",
                "total_orders",
                "gross_order_value",
                "total_units_ordered",
                "total_units_returned",
                "distinct_products_ordered",
                "total_matched_payments"
        );
        out.println("-".repeat(175));

        for (CustomerOrderSummaryDto row : rows) {
            out.printf(
                    headerFormat,
                    valueOrNull(row.userId()),
                    valueOrNull(row.customerEmail()),
                    valueOrNull(row.totalOrders()),
                    valueOrNull(row.grossOrderValue()),
                    valueOrNull(row.totalUnitsOrdered()),
                    valueOrNull(row.totalUnitsReturned()),
                    valueOrNull(row.distinctProductsOrdered()),
                    valueOrNull(row.totalMatchedPayments())
            );
        }
    }

    private String valueOrNull(Object value) {
        return value == null ? "NULL" : value.toString();
    }
}
