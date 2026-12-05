package com.training.attendance.task1;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Task1_LearnerCourseKeys {

    public static void main(String[] args) {
        var asha = new Learner("L101", "Asha Raman");
        var bala = new Learner("L102", "Bala Kumar");

        Map<Learner, Integer> daysPresent = new HashMap<>();
        daysPresent.put(asha, 18);
        daysPresent.put(bala, 15);

        var lookup = new Learner("L101", "Asha R");
        System.out.println("equals           : " + asha.equals(lookup));
        System.out.println("same hashCode    : " + (asha.hashCode() == lookup.hashCode()));
        System.out.println("get(new L101)    : " + daysPresent.get(lookup));

        daysPresent.put(new Learner("L101", "Asha Raman"), 19);
        System.out.println("size after re-put: " + daysPresent.size());
        System.out.println("L101 updated to  : " + daysPresent.get(asha));

        var plainMap = new HashMap<PlainLearner, Integer>();
        plainMap.put(new PlainLearner("L101", "Asha Raman"), 18);
        System.out.println("without equals   : " + plainMap.get(new PlainLearner("L101", "Asha Raman")));

        var java = new Course("JV01", "Core Java");
        var sql = new Course("SQ01", "MySQL");
        Map<Course, List<Learner>> roster = new HashMap<>();
        roster.computeIfAbsent(java, c -> new ArrayList<>()).add(asha);
        roster.computeIfAbsent(java, c -> new ArrayList<>()).add(bala);
        roster.computeIfAbsent(sql, c -> new ArrayList<>()).add(asha);

        System.out.println();
        System.out.println(roster.get(new Course("JV01", "Java")));
        System.out.println(roster.get(new Course("SQ01", "SQL")));
        System.out.println(roster.get(new Course("XX99", "Unknown")));
    }
}

final class Learner {

    private final String learnerId;
    private final String name;

    Learner(String learnerId, String name) {
        this.learnerId = learnerId;
        this.name = name;
    }

    String getLearnerId() {
        return learnerId;
    }

    String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Learner other)) {
            return false;
        }
        return learnerId.equals(other.learnerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(learnerId);
    }

    @Override
    public String toString() {
        return learnerId + "-" + name;
    }
}

final class Course {

    private final String code;
    private final String title;

    Course(String code, String title) {
        this.code = code;
        this.title = title;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Course other)) {
            return false;
        }
        return code.equals(other.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return code + "-" + title;
    }
}

class PlainLearner {

    private final String learnerId;
    private final String name;

    PlainLearner(String learnerId, String name) {
        this.learnerId = learnerId;
        this.name = name;
    }
}
