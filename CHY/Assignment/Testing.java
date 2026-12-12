package CHY.Assignment;

import java.time.LocalDate;

// Tests my Household class (totals, water bill, wrong inputs) and prints PASS or FAIL for each check
public class Testing {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        LocalDate d1 = LocalDate.of(2026, 12, 1);
        LocalDate d5 = LocalDate.of(2026, 12, 5);

        System.out.println("========== Household Class Test Cases ==========\n");

        // Setup: polymorphism through WaterFixture references
        Household home = new Household();
        WaterFixture shower = new ShowerFixture("Master Bath Shower", 9.5);
        WaterFixture toilet = new ToiletFixture("Main Toilet", 6);
        WaterFixture washer = new ApplianceFixture("Washing Machine", 60);
        home.addFixture(shower);
        home.addFixture(toilet);
        home.addFixture(washer);

        check("TC01 addFixture stores 3 fixtures", 3, home.getFixtureArrayList().size());

        // Valid usage records
        home.recordUsage(shower, d1, 8);   // 9.5 x 8  = 76
        home.recordUsage(toilet, d1, 9);   // 6 x 9    = 54
        home.recordUsage(washer, d5, 2);   // 60 x 2   = 120
        home.recordUsage(shower, d5, 10);  // 9.5 x 10 = 95
        check("TC02 recordUsage stores 4 records", 4, home.getRecordArrayList().size());
        check("TC03 shower 8 min @ 9.5 L/min (polymorphic calc)", 76.0, home.getRecordArrayList().get(0).getLitres());
        check("TC04 usage per fixture - shower (76 + 95)", 171.0, home.getWaterUsagePerFixture(shower));
        check("TC05 usage per fixture - toilet", 54.0, home.getWaterUsagePerFixture(toilet));
        check("TC06 usage per fixture - washing machine", 120.0, home.getWaterUsagePerFixture(washer));
        check("TC07 total water usage", 345.0, home.getTotalWaterUsage());
        check("TC08 days covered (1 Dec - 5 Dec)", 5.0, home.getNumberOfDaysRecorded());
        check("TC09 daily average (345 / 5)", 69.0, home.getDailyAverage());
        check("TC10 highest user is the shower", "Master Bath Shower", home.getHighestUseFixture().getName());

        // Tiered bill (Air Selangor)
        check("TC11 bill 345 L -> minimum RM 6.50", 6.50, home.calculateMonthlyBill(345));
        check("TC12 bill 20,000 L -> 20 x 0.65 = RM 13.00", 13.00, home.calculateMonthlyBill(20000));
        check("TC13 bill 30,000 L -> 13.00 + 10 x 1.62 = RM 29.20", 29.20, home.calculateMonthlyBill(30000));
        check("TC14 bill 40,000 L -> 13.00 + 24.30 + 5 x 3.51 = RM 54.85", 54.85, home.calculateMonthlyBill(40000));
        check("TC15 bill 0 L -> RM 0", 0.0, home.calculateMonthlyBill(0));
        check("TC16 estimated cost of current records", 6.50, home.getEstimatedCost());

        // Invalid input (validation)
        expectError("TC17 negative usage is rejected", () -> home.recordUsage(shower, d1, -3));
        expectError("TC18 zero usage is rejected", () -> home.recordUsage(shower, d1, 0));
        expectError("TC19 2.5 toilet flushes is rejected (whole number)", () -> home.recordUsage(toilet, d1, 2.5));
        expectError("TC20 1.5 washing cycles is rejected (whole number)", () -> home.recordUsage(washer, d1, 1.5));
        expectError("TC21 date outside current month is rejected",
                () -> home.recordUsage(shower, LocalDate.of(2026, 11, 15), 5));
        expectError("TC22 negative flow rate is rejected", () -> new ShowerFixture("Bad Shower", -1));
        expectError("TC23 null fixture name is rejected", () -> new ToiletFixture(null, 6));
        check("TC24 invalid inputs did not add records", 4, home.getRecordArrayList().size());

        // Accepted edge case: shower minutes may be decimal
        home.recordUsage(shower, d5, 2.5);
        check("TC25 2.5 shower minutes accepted (9.5 x 2.5)", 23.75,
                home.getRecordArrayList().get(home.getRecordArrayList().size() - 1).getLitres());

        // Empty household
        Household empty = new Household();
        check("TC26 empty household total", 0.0, empty.getTotalWaterUsage());
        check("TC27 empty household daily average", 0.0, empty.getDailyAverage());
        check("TC28 empty household highest user is null", "null", String.valueOf(empty.getHighestUseFixture()));

        System.out.println("\nRESULT: " + passed + " passed, " + failed + " failed\n");

        // Show the console reports
        home.displayFixtures();
        home.displayRecords();
        home.waterUsageReport();
        System.out.println("Empty household report:");
        empty.waterUsageReport();
    }

    private static void check(String name, double expected, double actual) {
        boolean ok = Math.abs(expected - actual) < 0.005;
        report(name, String.format("%.2f", expected), String.format("%.2f", actual), ok);
    }

    private static void check(String name, String expected, String actual) {
        report(name, expected, actual, expected.equals(actual));
    }

    private static void expectError(String name, Runnable action) {
        try {
            action.run();
            report(name, "exception", "no exception", false);
        } catch (IllegalArgumentException e) {
            report(name, "exception", "\"" + e.getMessage() + "\"", true);
        }
    }

    private static void report(String name, String expected, String actual, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.printf("[%s] %-55s expected: %-10s got: %s%n", ok ? "PASS" : "FAIL", name, expected, actual);
    }
}
