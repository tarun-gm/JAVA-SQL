package com.training.attendance.task3;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class Task3_ParseAttendanceLines {

    public static void main(String[] args) {
        List<String> lines = List.of(
                "L101│Asha│2024-03-01│P",
                "L102│Bala│2024-03-01│A",
                "L103│Chitra│2024-03-01",
                "L104│Dev│2024-13-45│P",
                "X105│Esha│2024-03-01│P",
                "L106││2024-03-01│P",
                "L107│Farid│2024-03-01│X",
                "L108│Gita│2024-03-01│P│extra",
                "",
                "L109│Hari│2024-03-02│P"
        );

        var valid = new ArrayList<String[]>();
        var errors = new ArrayList<String>();

        int lineNo = 0;
        for (String raw : lines) {
            lineNo++;
            String error = validate(raw);
            if (error == null) {
                valid.add(raw.split("[|│]", -1));
            } else {
                errors.add(String.format("line %d: %-30s -> %s", lineNo, "\"" + raw + "\"", error));
            }
        }

        System.out.println("Valid records");
        for (String[] f : valid) {
            System.out.printf("  %-5s %-8s %s  %s%n", f[0], f[1], f[2], f[3]);
        }

        System.out.println();
        System.out.println("Malformed lines");
        errors.forEach(e -> System.out.println("  " + e));

        System.out.println();
        System.out.println("Read " + lines.size() + ", valid " + valid.size() + ", malformed " + errors.size());
    }

    static String validate(String raw) {
        if (raw.isBlank()) {
            return "empty line";
        }

        String[] f = raw.split("[|│]", -1);
        if (f.length != 4) {
            return "expected 4 fields, found " + f.length;
        }
        if (!f[0].matches("L\\d+")) {
            return "bad learner id";
        }
        if (f[1].isBlank()) {
            return "name is blank";
        }
        try {
            LocalDate.parse(f[2]);
        } catch (DateTimeParseException e) {
            return "invalid date";
        }
        if (!f[3].equals("P") && !f[3].equals("A")) {
            return "status must be P or A";
        }
        return null;
    }
}
