package com.training.attendance.task2;

import java.util.ArrayList;

public class Task2_AttendanceReport {

    static final int NAME_WIDTH = 16;

    public static void main(String[] args) {
        String[][] data = {
                {"L101", "  Asha Raman  ", "PPAPPPPPPP"},
                {"L102", "Bala Subramaniam Iyer", "PPPPPPPPPP"},
                {"L103", "Chitra", "PAPAPPAPAP"},
                {"L104", " Dev Anand", "PPPPAPPPPP"},
                {"L105", "Esha Verma ", "AAPPAPPAAP"}
        };

        String header = String.format("%-6s %-" + NAME_WIDTH + "s %8s %7s %9s  %s",
                "ID", "Name", "Present", "Total", "Percent", "Absent sessions");
        String line = "=".repeat(header.length() + 10);

        System.out.println(line);
        System.out.println(header);
        System.out.println("-".repeat(header.length() + 10));

        int totalPresent = 0;
        int totalSessions = 0;

        for (String[] row : data) {
            String id = row[0];
            String name = row[1].strip();
            String marks = row[2];

            if (name.length() > NAME_WIDTH) {
                name = name.substring(0, NAME_WIDTH - 1) + ".";
            }

            int present = 0;
            var absent = new ArrayList<String>();
            for (int i = 0; i < marks.length(); i++) {
                if (marks.charAt(i) == 'P') {
                    present++;
                } else {
                    absent.add("S" + (i + 1));
                }
            }

            double percent = present * 100.0 / marks.length();
            String flag = percent < 75 ? "  <-- low" : "";
            String absentList = absent.isEmpty() ? "-" : String.join(", ", absent);

            System.out.printf("%-6s %-" + NAME_WIDTH + "s %8d %7d %8.1f%%  %s%s%n",
                    id, name, present, marks.length(), percent, absentList, flag);

            totalPresent += present;
            totalSessions += marks.length();
        }

        System.out.println(line);
        System.out.printf("%-6s %-" + NAME_WIDTH + "s %8d %7d %8.1f%%%n",
                "", "Batch", totalPresent, totalSessions, totalPresent * 100.0 / totalSessions);
    }
}
