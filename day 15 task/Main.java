import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@FunctionalInterface
interface DiscountRule {

    double apply(double fee);

    default void displayRule(String name, double fee) {
        System.out.printf("%-12s configured: %.2f -> %.2f%n", name, fee, apply(fee));
    }
}

class Student {

    private String name;
    private String email;

    Student(String name) {
        this.name = name;
    }

    Student(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public String getEmailOrNull() {
        return email;
    }

    public Optional<String> getEmail() {
        return Optional.ofNullable(email);
    }

    public String toString() {
        return name;
    }
}

class FeeUtils {

    public static double applyEarlyBird(double fee) {
        return fee * 0.90;
    }
}

class DiscountService {

    public double applySibling(double fee) {
        return fee * 0.95;
    }
}

class ProceduralFeeCalculator {

    public double calculateFee(double fee, boolean earlyBird,
                               boolean sibling, boolean scholarship) {
        if (earlyBird) {
            fee = fee * 0.90;
        }

        if (sibling) {
            fee = fee * 0.95;
        }

        if (scholarship) {
            fee = fee * 0.85;
        }

        return fee;
    }

    public String emailDomain(Student student) {
        String email = student.getEmailOrNull();

        if (email == null) {
            return "no email";
        }

        return email.substring(email.indexOf('@') + 1);
    }

    public String names(List<Student> students) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < students.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(students.get(i).getName());
        }

        return sb.toString();
    }
}

class FunctionalFeeCalculator {

    private DiscountRule earlyBird;
    private DiscountRule sibling;
    private DiscountRule scholarship;

    FunctionalFeeCalculator(DiscountRule earlyBird,
                            DiscountRule sibling,
                            DiscountRule scholarship) {
        this.earlyBird = earlyBird;
        this.sibling = sibling;
        this.scholarship = scholarship;
    }

    public double calculateFee(double fee, boolean early,
                               boolean siblingEligible,
                               boolean scholarshipEligible) {
        return Stream.of(
                        Map.entry(early, earlyBird),
                        Map.entry(siblingEligible, sibling),
                        Map.entry(scholarshipEligible, scholarship))
                .filter(Map.Entry::getKey)
                .map(Map.Entry::getValue)
                .reduce(fee, (current, rule) -> rule.apply(current), (a, b) -> b);
    }

    public String emailDomain(Student student) {
        return student.getEmail()
                .map(email -> email.substring(email.indexOf('@') + 1))
                .orElse("no email");
    }

    public String names(List<Student> students) {
        return students.stream()
                .map(Student::getName)
                .collect(Collectors.joining(", "));
    }
}

class BadStudent {

    Optional<String> email;
}

public class Main {

    public static void main(String[] args) {

        double originalFee = 50000;

        // TASK 1: Custom Functional Interface
        System.out.println("TASK 1: DISCOUNT RULES");

        DiscountRule earlyBirdRule = fee -> fee * 0.90;
        DiscountRule siblingRule = fee -> fee * 0.95;
        DiscountRule scholarshipRule = fee -> fee * 0.85;

        earlyBirdRule.displayRule("Early Bird", originalFee);
        siblingRule.displayRule("Sibling", originalFee);
        scholarshipRule.displayRule("Scholarship", originalFee);


        // TASK 2: Function andThen and compose
        System.out.println("\nTASK 2: DISCOUNT CHAINING");

        List<String> trace = new ArrayList<>();

        Function<Double, Double> earlyBird = fee -> {
            trace.add("Early Bird");
            return earlyBirdRule.apply(fee);
        };

        Function<Double, Double> sibling = fee -> {
            trace.add("Sibling");
            return siblingRule.apply(fee);
        };

        Function<Double, Double> scholarship = fee -> {
            trace.add("Scholarship");
            return scholarshipRule.apply(fee);
        };

        double andThenResult = earlyBird.andThen(sibling).andThen(scholarship).apply(originalFee);
        System.out.println("andThen order : " + trace);
        System.out.printf("andThen fee   : %.2f%n", andThenResult);

        trace.clear();

        double composeResult = scholarship.compose(sibling).compose(earlyBird).apply(originalFee);
        System.out.println("compose order : " + trace);
        System.out.printf("compose fee   : %.2f%n", composeResult);

        trace.clear();

        double reversed = earlyBird.compose(sibling).compose(scholarship).apply(originalFee);
        System.out.println("reversed order: " + trace);
        System.out.printf("reversed fee  : %.2f%n", reversed);

        Function<Double, Double> flatWaiver = fee -> fee - 2000;
        Function<Double, Double> tenPercent = fee -> fee * 0.90;

        System.out.printf("%nPercentage then flat waiver: %.2f%n",
                tenPercent.andThen(flatWaiver).apply(originalFee));
        System.out.printf("Flat waiver then percentage: %.2f%n",
                flatWaiver.andThen(tenPercent).apply(originalFee));


        // TASK 3: Refactoring Procedural Class
        System.out.println("\nTASK 3: PROCEDURAL VS FUNCTIONAL");

        ProceduralFeeCalculator procedural = new ProceduralFeeCalculator();
        FunctionalFeeCalculator functional =
                new FunctionalFeeCalculator(earlyBirdRule, siblingRule, scholarshipRule);

        boolean[][] cases = {
                {true, true, true},
                {true, false, false},
                {false, true, false},
                {false, false, true},
                {true, false, true},
                {false, false, false}
        };

        System.out.printf("%-8s %-8s %-12s %12s %12s  %s%n",
                "Early", "Sibling", "Scholarship", "Procedural", "Functional", "Same");

        for (boolean[] c : cases) {
            double before = procedural.calculateFee(originalFee, c[0], c[1], c[2]);
            double after = functional.calculateFee(originalFee, c[0], c[1], c[2]);

            System.out.printf("%-8s %-8s %-12s %12.2f %12.2f  %s%n",
                    c[0], c[1], c[2], before, after, Math.abs(before - after) < 1e-9);
        }

        List<Student> students = List.of(
                new Student("Rahul", "rahul@gmail.com"),
                new Student("Meena"),
                new Student("Arun", "arun@school.edu"));

        System.out.println();
        for (Student s : students) {
            System.out.printf("%-6s domain: procedural=%-12s functional=%s%n",
                    s.getName(), procedural.emailDomain(s), functional.emailDomain(s));
        }

        System.out.println("Names (procedural): " + procedural.names(students));
        System.out.println("Names (functional): " + functional.names(students));


        // TASK 4: Four Types of Method References
        System.out.println("\nTASK 4: METHOD REFERENCES");

        DiscountService service = new DiscountService();

        Function<Double, Double> staticReference = FeeUtils::applyEarlyBird;
        Function<Double, Double> boundReference = service::applySibling;
        Function<String, String> unboundReference = String::toUpperCase;
        Function<String, Student> constructorReference = Student::new;
        BiFunction<String, String, Student> twoArgConstructor = Student::new;

        System.out.println("Static          : " + staticReference.apply(originalFee));
        System.out.println("Bound instance  : " + boundReference.apply(originalFee));
        System.out.println("Unbound instance: " + unboundReference.apply("student"));
        System.out.println("Constructor     : " + constructorReference.apply("Rahul"));
        System.out.println("Constructor (2) : " + twoArgConstructor.apply("Meena", "meena@school.edu").getEmail().get());

        System.out.println("\nAll four in one example:");
        Function<Double, Double> feeRule = staticReference.andThen(boundReference);

        Stream.of("rahul", "meena", "arun")
                .map(String::toUpperCase)
                .map(Student::new)
                .map(s -> s.getName() + " pays " + feeRule.apply(originalFee))
                .forEach(System.out::println);


        // TASK 5: Optional Misuse and Correction
        System.out.println("\nTASK 5: OPTIONAL");

        // Misuse 1: Optional as a field
        BadStudent badStudent = new BadStudent();
        badStudent.email = Optional.of("rahul@gmail.com");
        System.out.println("Misuse 1 (field)     : " + badStudent.email);

        Student correctStudent = new Student("Rahul", "rahul@gmail.com");
        correctStudent.getEmail().ifPresent(
                email -> System.out.println("Correct 1 (return)   : " + email));

        // Misuse 2: Optional as a parameter
        displayBad(Optional.of("Scholarship"));

        try {
            displayBad(null);
        } catch (NullPointerException e) {
            System.out.println("Misuse 2 (null)      : NullPointerException, the Optional itself was null");
        }

        displayCorrect("Scholarship");
        displayCorrect(null);

        // Misuse 3: isPresent() followed by get()
        Optional<String> badValue = Optional.of("Early Bird");

        if (badValue.isPresent()) {
            System.out.println("Misuse 3 (isPresent) : " + badValue.get());
        }

        Optional<String> correctValue = Optional.of("Early Bird");
        correctValue.ifPresent(value -> System.out.println("Correct 3 (ifPresent): " + value));

        Optional<String> emptyValue = Optional.empty();
        System.out.println("Correct 3 (orElse)   : " + emptyValue.orElse("No Discount"));
        System.out.println("Correct 3 (map)      : "
                + correctValue.map(String::toUpperCase).orElse("No Discount"));
    }

    public static void displayBad(Optional<String> discount) {
        discount.ifPresent(d -> System.out.println("Misuse 2 (parameter) : " + d));
    }

    public static void displayCorrect(String discount) {
        System.out.println("Correct 2 (parameter): " + (discount == null ? "no discount given" : discount));
    }
}
