package com.insurance.policy.task4;

public class Task4_CollectionArrays {

    public static void main(String[] args) {
        String[] regions = {"North", "South", "East", "West"};
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun"};

        double[][] collection = {
                {420000, 435000, 410000, 450000, 470000, 465000},
                {480000, 495000, 505000, 510000, 515000, 520000},
                {310000, 325000, 330000, 340000, 345000, 350000},
                {600000, 590000, 610000, 625000, 640000, 655000}
        };

        System.out.printf("%-8s", "Region");
        for (String m : months) {
            System.out.printf("%11s", m);
        }
        System.out.printf("%13s%n", "Total");

        double[] monthTotals = new double[months.length];
        double grandTotal = 0;

        for (int r = 0; r < collection.length; r++) {
            double regionTotal = 0;
            System.out.printf("%-8s", regions[r]);
            for (int m = 0; m < collection[r].length; m++) {
                System.out.printf("%,11.0f", collection[r][m]);
                regionTotal += collection[r][m];
                monthTotals[m] += collection[r][m];
            }
            System.out.printf("%,13.0f%n", regionTotal);
            grandTotal += regionTotal;
        }

        System.out.printf("%-8s", "Total");
        for (double t : monthTotals) {
            System.out.printf("%,11.0f", t);
        }
        System.out.printf("%,13.0f%n", grandTotal);

        double[][] branches = new double[4][];
        branches[0] = new double[]{180000, 150000, 135000};
        branches[1] = new double[]{160000, 140000, 120000, 100000};
        branches[2] = new double[]{200000, 150000};
        branches[3] = new double[]{170000, 150000, 130000, 110000, 95000};

        System.out.println();
        System.out.println("June collection by branch");
        double branchGrand = 0;
        for (int r = 0; r < branches.length; r++) {
            double regionTotal = 0;
            System.out.printf("%-8s (%d branches): ", regions[r], branches[r].length);
            for (double b : branches[r]) {
                System.out.printf("%,.0f  ", b);
                regionTotal += b;
            }
            System.out.printf("= %,.0f%n", regionTotal);
            branchGrand += regionTotal;

            if (regionTotal != collection[r][months.length - 1]) {
                System.out.println("  mismatch with June column for " + regions[r]);
            }
        }
        System.out.printf("All branches: %,.0f%n", branchGrand);
    }
}
