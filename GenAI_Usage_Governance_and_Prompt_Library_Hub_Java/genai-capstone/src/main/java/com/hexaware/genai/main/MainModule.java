package com.hexaware.genai.main;
import com.hexaware.genai.dao.GovernanceService;
import com.hexaware.genai.dao.IGovernanceService;
import com.hexaware.genai.exception.GovernanceException;
import com.hexaware.genai.util.DbConnection;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class MainModule {
    private static final Scanner SC = new Scanner(System.in);
    private static IGovernanceService service;
    public static void main(String[] args) {
        try { service=new GovernanceService(); System.out.println("=== GenAI Usage Governance and Prompt Library Hub ==="); menu(); }
        catch(SQLException e){System.out.println("Database connection failed: "+e.getMessage());System.out.println("Check MySQL, db.properties and run database scripts first.");}
        finally {try{DbConnection.closeConnection();}catch(SQLException ignored){} }
    }
    private static void menu(){boolean running=true;while(running){
        System.out.println("\n1 Add department  2 Add user  3 Register AI model  4 Create prompt  5 Change prompt status  6 Add tag  7 Attach tag  8 Set monthly budget");
        System.out.println("9 Log AI usage  10 Create violation  11 Resolve violation  12 List prompts  13 List violations  14 Cost report  15 Most-used prompts  16 Violations by type  0 Exit");
        int choice=readInt("Choose: ");try{switch(choice){
            case 1 -> {int id=service.addDepartment(read("Department name: "),read("Description: "));System.out.println("Department created. ID="+id);}
            case 2 -> {int id=service.addUser(readInt("Department ID: "),read("Full name: "),read("Email: "),read("Role (Employee/Prompt Author/Reviewer/Admin): "));System.out.println("User created. ID="+id);}
            case 3 -> {int id=service.addModel(read("Model name: "),read("Provider: "),new BigDecimal(read("Price per 1000 tokens: ")),read("Approved? (y/n): ").equalsIgnoreCase("y"));System.out.println("Model created. ID="+id);}
            case 4 -> {int id=service.createPrompt(readInt("Author user ID: "),read("Prompt title: "),read("Prompt text: "));System.out.println("Prompt created in Draft. ID="+id);}
            case 5 -> {service.updatePromptStatus(readInt("Prompt ID: "),read("New status (Draft/InReview/Approved/Retired): "));System.out.println("Prompt status updated.");}
            case 6 -> System.out.println("Tag created. ID="+service.addTag(read("Tag name: ")));
            case 7 -> {service.attachTag(readInt("Prompt ID: "),readInt("Tag ID: "));System.out.println("Tag attached.");}
            case 8 -> {service.setBudget(readInt("Department ID: "),read("Month (YYYY-MM): "),new BigDecimal(read("Budget amount: ")));System.out.println("Budget saved.");}
            case 9 -> {BigDecimal cost=service.logUsage(readInt("Department ID: "),readInt("User ID: "),readInt("Approved model ID: "),readInt("Approved prompt ID: "),readInt("Input tokens: "),readInt("Output tokens: "));System.out.println("Usage recorded. Calculated cost = "+cost);}
            case 10 -> System.out.println("Violation created. ID="+service.createViolation(readInt("Usage ID: "),read("Violation type: "),read("Description: ")));
            case 11 -> {service.resolveViolation(readInt("Violation ID: "),read("Resolution note: "));System.out.println("Violation resolved.");}
            case 12 -> print(service.listPrompts()); case 13 -> print(service.listViolations());
            case 14 -> print(service.reportCostByDepartment(read("Month (YYYY-MM): "))); case 15 -> print(service.reportMostUsedPrompts()); case 16 -> print(service.reportViolationsByType());
            case 0 -> {running=false;System.out.println("Goodbye.");} default -> System.out.println("Choose a valid menu option.");
        }}catch(GovernanceException|NumberFormatException e){System.out.println("Operation not completed: "+e.getMessage());}}
    }
    private static String read(String prompt){System.out.print(prompt);return SC.nextLine().trim();}
    private static int readInt(String prompt){while(true){try{return Integer.parseInt(read(prompt));}catch(NumberFormatException e){System.out.println("Enter a valid whole number.");}}}
    private static void print(List<String> rows){if(rows.isEmpty())System.out.println("No records found.");else rows.forEach(System.out::println);}
}
