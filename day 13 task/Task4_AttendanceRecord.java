package com.training.attendance.task4;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.HashSet;

public class Task4_AttendanceRecord {

    public static void main(String[] args) throws Exception {
        var r1 = new AttendanceRecord("L101", LocalDate.of(2024, 3, 1), true);
        var r2 = new AttendanceRecord("L101", LocalDate.of(2024, 3, 1), true);

        System.out.println(r1);
        System.out.println("equals   : " + r1.equals(r2));
        System.out.println("hashCode : " + (r1.hashCode() == r2.hashCode()));

        var set = new HashSet<AttendanceRecord>();
        set.add(r1);
        set.add(r2);
        System.out.println("set size : " + set.size());

        // r1.present = false;      // does not compile, record fields are final
        // r1.setPresent(false);    // no setter exists

        try {
            Field f = AttendanceRecord.class.getDeclaredField("present");
            f.setAccessible(true);
            f.set(r1, false);
        } catch (IllegalAccessException e) {
            System.out.println("reflection change blocked: " + e.getMessage());
        }

        var corrected = r1.withPresent(false);
        System.out.println("original : " + r1);
        System.out.println("corrected: " + corrected);

        try {
            new AttendanceRecord(null, LocalDate.now(), true);
        } catch (IllegalArgumentException e) {
            System.out.println("rejected : " + e.getMessage());
        }
    }
}

record AttendanceRecord(String learnerId, LocalDate date, boolean present) {

    AttendanceRecord {
        if (learnerId == null || learnerId.isBlank()) {
            throw new IllegalArgumentException("learnerId is required");
        }
        if (date == null) {
            throw new IllegalArgumentException("date is required");
        }
    }

    AttendanceRecord withPresent(boolean newValue) {
        return new AttendanceRecord(learnerId, date, newValue);
    }
}
