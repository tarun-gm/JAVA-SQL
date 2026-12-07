import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

class PaymentException extends Exception {

    PaymentException(String message) {
        super(message);
    }

    PaymentException(String message, Throwable cause) {
        super(message, cause);
    }
}

class ValidationException extends PaymentException {

    ValidationException(String message) {
        super(message);
    }

    ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}

class InvalidAmountException extends ValidationException {

    InvalidAmountException(String message) {
        super(message);
    }

    InvalidAmountException(String message, Throwable cause) {
        super(message, cause);
    }
}

class ReconciliationException extends PaymentException {

    ReconciliationException(String message) {
        super(message);
    }
}

record Payment(String id, String customer, String mode, BigDecimal amount, BigDecimal settled) {
}

record Rejection(int lineNo, String errorType, String message, String cause, String row) {
}

class TrackedReader extends BufferedReader {

    TrackedReader(java.io.Reader in) {
        super(in);
    }

    @Override
    public void close() throws IOException {
        System.out.println("  [close] input reader");
        super.close();
    }
}

class AuditWriter implements AutoCloseable {

    private final BufferedWriter out;

    AuditWriter(Path file) throws IOException {
        this.out = Files.newBufferedWriter(file);
    }

    void log(String entry) throws IOException {
        out.write(entry);
        out.newLine();
    }

    @Override
    public void close() throws IOException {
        System.out.println("  [close] audit writer");
        out.write("END OF AUDIT");
        out.newLine();
        out.close();
    }
}

class PaymentParser {

    static final Set<String> MODES = Set.of("UPI", "CARD", "NETBANKING", "WALLET");
    static final BigDecimal MAX_AMOUNT = new BigDecimal("500000.00");

    static BigDecimal parseAmount(String text) throws InvalidAmountException {
        BigDecimal value;

        try {
            value = new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidAmountException("Amount is not a number: '" + text.trim() + "'", e);
        }

        if (value.signum() <= 0) {
            throw new InvalidAmountException("Amount must be positive: " + value);
        }

        if (value.compareTo(MAX_AMOUNT) > 0) {
            throw new InvalidAmountException("Amount exceeds limit of " + MAX_AMOUNT + ": " + value);
        }

        return value;
    }

    static Payment parse(String line) throws PaymentException {
        String[] f = line.split(",", -1);

        if (f.length != 5) {
            throw new ValidationException("Expected 5 columns but found " + f.length);
        }

        String id = f[0].trim();
        String customer = f[1].trim();
        String mode = f[2].trim();

        if (id.isEmpty() || customer.isEmpty()) {
            throw new ValidationException("Payment id or customer is blank");
        }

        if (!MODES.contains(mode)) {
            throw new ValidationException("Unknown payment mode: '" + f[2] + "'");
        }

        BigDecimal amount = parseAmount(f[3]);
        BigDecimal settled = parseAmount(f[4]);

        if (amount.compareTo(settled) != 0) {
            throw new ReconciliationException("Amount " + amount + " does not match settled " + settled);
        }

        return new Payment(id, customer, mode, amount, settled);
    }
}

class BadAmountReader {

    static double read(String text) {
        try {
            return Double.parseDouble(text);
        } catch (Exception e) {
        }
        return 0;
    }
}

class GoodAmountReader {

    static BigDecimal read(String text) throws InvalidAmountException {
        try {
            return new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidAmountException("Amount is not a number: '" + text + "'", e);
        }
    }
}

public class Main {

    static final Path INPUT = Path.of("payments.csv");
    static final Path OUT_DIR = Path.of("output");

    static List<Payment> valid = new ArrayList<>();
    static List<Rejection> rejected = new ArrayList<>();
    static Map<String, Integer> handledBy = new LinkedHashMap<>();
    static int rowsRead = 0;

    static String causeOf(Exception e) {
        Throwable c = e.getCause();
        return c == null ? "-" : c.getClass().getSimpleName() + ": " + c.getMessage();
    }

    static void reject(int lineNo, String branch, PaymentException e, String row, AuditWriter audit)
            throws IOException {
        rejected.add(new Rejection(lineNo, e.getClass().getSimpleName(), e.getMessage(), causeOf(e), row));
        handledBy.merge(branch, 1, Integer::sum);
        audit.log("line " + lineNo + " [" + branch + "] " + e.getMessage());
    }

    static void loadFile() throws IOException {
        try (TrackedReader in = new TrackedReader(Files.newBufferedReader(INPUT));
             AuditWriter audit = new AuditWriter(OUT_DIR.resolve("audit_log.txt"))) {

            System.out.println("  [open] input reader");
            System.out.println("  [open] audit writer");

            in.readLine();
            int lineNo = 1;
            String line;

            while ((line = in.readLine()) != null) {
                lineNo++;
                rowsRead++;

                try {
                    Payment p = PaymentParser.parse(line);
                    valid.add(p);
                    audit.log("line " + lineNo + " [OK] " + p.id());
                } catch (InvalidAmountException e) {
                    reject(lineNo, "InvalidAmountException", e, line, audit);
                } catch (ValidationException e) {
                    reject(lineNo, "ValidationException", e, line, audit);
                } catch (ReconciliationException e) {
                    reject(lineNo, "ReconciliationException", e, line, audit);
                } catch (PaymentException e) {
                    reject(lineNo, "PaymentException", e, line, audit);
                }
            }

            System.out.println("  rows read: " + rowsRead);
            System.out.println("  leaving try block, resources close in reverse order:");
        }
    }

    static void writeOutputs(String report) throws IOException {
        List<String> validLines = new ArrayList<>();
        validLines.add("paymentId,customerId,mode,amount,settledAmount");
        for (Payment p : valid) {
            validLines.add(p.id() + "," + p.customer() + "," + p.mode() + "," + p.amount() + "," + p.settled());
        }
        Files.write(OUT_DIR.resolve("valid_payments.csv"), validLines);

        List<String> rejectLines = new ArrayList<>();
        rejectLines.add("line,errorType,message,cause,row");
        for (Rejection r : rejected) {
            rejectLines.add(r.lineNo() + "," + r.errorType() + ",\"" + r.message() + "\",\"" + r.cause()
                    + "\",\"" + r.row() + "\"");
        }
        Files.write(OUT_DIR.resolve("rejected_payments.csv"), rejectLines);

        Files.writeString(OUT_DIR.resolve("error_summary_report.txt"), report);
    }

    public static void main(String[] args) {

        try {
            Files.createDirectories(OUT_DIR);

            // TASK 1: NumberFormatException and custom checked exception
            System.out.println("TASK 1: EXCEPTIONS AND CAUSE CHAINING");

            for (String sample : new String[]{"12O.50", "-250.00", "1500.75"}) {
                try {
                    System.out.println("Amount " + sample + " -> " + PaymentParser.parseAmount(sample));
                } catch (InvalidAmountException e) {
                    System.out.println("Amount " + sample + " -> " + e.getMessage());
                    if (e.getCause() != null) {
                        System.out.println("  cause: " + e.getCause().getClass().getName()
                                + ": " + e.getCause().getMessage());
                    }
                }
            }


            // TASK 2: try-with-resources
            System.out.println("\nTASK 2: TRY-WITH-RESOURCES");

            loadFile();


            // TASK 3: Exception hierarchy and catch order
            System.out.println("\nTASK 3: EXCEPTION HIERARCHY");

            Class<?> c = InvalidAmountException.class;
            StringBuilder chain = new StringBuilder(c.getSimpleName());
            while (c.getSuperclass() != Object.class) {
                c = c.getSuperclass();
                chain.append(" -> ").append(c.getSimpleName());
            }
            System.out.println(chain);
            System.out.println("Catch order used: InvalidAmountException, ValidationException, "
                    + "ReconciliationException, PaymentException");
            System.out.println("Rows handled by each catch block:");
            handledBy.forEach((k, v) -> System.out.printf("  %-24s %d%n", k, v));


            // TASK 4: Anti-patterns
            System.out.println("\nTASK 4: ANTI-PATTERNS");

            String[] amounts = {"100.00", "abc", "250.50", null};

            double badTotal = 0;
            for (String a : amounts) {
                badTotal += BadAmountReader.read(a);
            }
            System.out.println("Before: total = " + badTotal + ", no error reported, 2 bad values hidden");

            BigDecimal goodTotal = BigDecimal.ZERO;
            int bad = 0;
            for (String a : amounts) {
                try {
                    goodTotal = goodTotal.add(GoodAmountReader.read(a));
                } catch (InvalidAmountException e) {
                    bad++;
                    System.out.println("After : rejected '" + a + "' -> " + e.getMessage());
                } catch (NullPointerException e) {
                    bad++;
                    System.out.println("After : null value surfaced as NullPointerException");
                }
            }
            System.out.println("After : total = " + goodTotal + ", " + bad + " bad values reported");


            // TASK 5: Streams
            System.out.println("\nTASK 5: STREAM SUMMARY");

            Map<String, Long> failuresPerType = rejected.stream()
                    .collect(Collectors.groupingBy(Rejection::errorType, TreeMap::new, Collectors.counting()));

            Map<String, BigDecimal> amountPerMode = valid.stream()
                    .collect(Collectors.groupingBy(Payment::mode, TreeMap::new,
                            Collectors.reducing(BigDecimal.ZERO, Payment::amount, BigDecimal::add)));

            Map<String, Long> countPerMode = valid.stream()
                    .collect(Collectors.groupingBy(Payment::mode, TreeMap::new, Collectors.counting()));

            BigDecimal grandTotal = valid.stream().map(Payment::amount).reduce(BigDecimal.ZERO, BigDecimal::add);

            StringBuilder report = new StringBuilder();
            report.append("PAYMENT FILE ERROR SUMMARY\n");
            report.append("==========================\n");
            report.append(String.format("Rows read      : %d%n", rowsRead));
            report.append(String.format("Valid rows     : %d%n", valid.size()));
            report.append(String.format("Rejected rows  : %d%n", rejected.size()));

            report.append("\nFailures per error type\n");
            failuresPerType.forEach((k, v) -> report.append(String.format("  %-24s %3d%n", k, v)));

            report.append("\nAmount per payment mode (valid rows)\n");
            amountPerMode.forEach((k, v) -> report.append(
                    String.format("  %-12s %3d payments %14s%n", k, countPerMode.get(k), String.format("%,.2f", v))));
            report.append(String.format("  %-12s %3d payments %14s%n", "TOTAL", valid.size(),
                    String.format("%,.2f", grandTotal)));

            report.append("\nRejected rows\n");
            for (Rejection r : rejected) {
                report.append(String.format("  line %-4d %-24s %s%n", r.lineNo(), r.errorType(), r.message()));
                if (!r.cause().equals("-")) {
                    report.append(String.format("            cause: %s%n", r.cause()));
                }
            }

            System.out.print(report);
            writeOutputs(report.toString());

            System.out.println("\nFiles written to " + OUT_DIR + "/");
        } catch (IOException e) {
            System.out.println("Could not process the payment file: " + e.getMessage());
        }
    }
}
