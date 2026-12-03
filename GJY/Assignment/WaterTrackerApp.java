package GJY.Assignment;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

/*
 * WaterTrackerApp - main class of the Water Usage Tracker (SDG 6: Clean Water and Sanitation)
 * Author: Gu Jingyi
 *
 * This class shows the console menu, reads the user's input with Scanner,
 * checks the input, and calls the methods of Household, WaterFixture (and its
 * subclasses) and WaterUsageRecord. It does not store data itself.
 * Data is not saved between runs (lecturer said this is out of scope).
 */
public class WaterTrackerApp {

    // Assumed water tariff, taken from the sample output in the assignment brief
    // (4,860 L -> RM 9.72, so RM 2.00 for every 1,000 L / 1 cubic metre)
    public static final double TARIFF_RM_PER_M3 = 2.00;

    // Default monthly limit (litres) used to flag a fixture as "high consumption"
    public static final double DEFAULT_THRESHOLD_LITRES = 1000.0;

    // ANSI colour codes so error messages are printed in red
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String RESET = "\u001B[0m";

    public static void main(String[] args) {
        Household household = new Household();
        Scanner input = new Scanner(System.in);
        boolean running = true;

        System.out.println("=================================================");
        System.out.println("        Welcome to the Water Usage Tracker       ");
        System.out.println("   SDG 6 - Clean Water and Sanitation            ");
        System.out.println("=================================================");

        while (running) {
            printMainMenu();
            int option = readInt(input, "Choose an option (0-8): ", 0, 8);
            System.out.println();

            switch (option) {
                case 1:
                    addFixtureProcess(household, input);
                    break;
                case 2:
                    removeFixtureProcess(household, input);
                    break;
                case 3:
                    editFixtureProcess(household, input);
                    break;
                case 4:
                    recordUsageProcess(household, input);
                    break;
                case 5:
                    manageRecordsProcess(household, input);
                    break;
                case 6:
                    showMonthlyReport(household);
                    break;
                case 7:
                    showHighConsumption(household, input);
                    break;
                case 8:
                    loadSampleData(household);
                    break;
                case 0:
                    running = false;
                    System.out.println("Thank you for using the Water Usage Tracker. Every litre saved counts!");
                    break;
                default:
                    printError("Invalid option! Please try again.");
                    break;
            }
        }
        input.close();
    }

    // ------------------------------------------------------------------
    // Menu
    // ------------------------------------------------------------------

    public static void printMainMenu() {
        System.out.println();
        System.out.println("================ MAIN MENU ================");
        System.out.println("1. Add fixture");
        System.out.println("2. Remove fixture");
        System.out.println("3. Edit fixture (rename / change usage rate)");
        System.out.println("4. Record water usage");
        System.out.println("5. View / edit / delete usage records");
        System.out.println("6. View total consumption and estimated cost");
        System.out.println("7. Show high-consumption fixtures and saving tips");
        System.out.println("8. Load sample data (for testing)");
        System.out.println("0. Exit");
        System.out.println("===========================================");
    }

    // ------------------------------------------------------------------
    // 1. Add fixture
    // ------------------------------------------------------------------

    public static void addFixtureProcess(Household household, Scanner input) {
        System.out.println("Types of water fixture:");
        System.out.println("1. Shower (litres per minute)");
        System.out.println("2. Toilet (litres per flush)");
        System.out.println("3. Appliance, e.g. washing machine (litres per cycle)");
        int type = readInt(input, "Choose type (1-3): ", 1, 3);

        String name = readUniqueName(input, household, "Enter fixture name: ");
        double rate = readPositiveDouble(input, "Enter water usage rate (" + unitOfType(type) + "): ");

        // Parent-class reference that points to a subclass object (polymorphism)
        WaterFixture fixture;
        if (type == 1) {
            fixture = new ShowerFixture(name, rate);
        } else if (type == 2) {
            fixture = new ToiletFixture(name, rate);
        } else {
            fixture = new ApplianceFixture(name, rate);
        }

        household.addFixture(fixture);
        printSuccess(typeName(fixture) + " \"" + fixture.getName() + "\" added ("
                + fixture.getWaterUsage() + " " + unitOf(fixture) + ").");
        household.displayFixtures();
    }

    // ------------------------------------------------------------------
    // 2. Remove fixture
    // ------------------------------------------------------------------

    public static void removeFixtureProcess(Household household, Scanner input) {
        WaterFixture fixture = selectFixture(household, input);
        if (fixture == null) {
            return;
        }

        String answer = readText(input, "Remove \"" + fixture.getName()
                + "\" and all its usage records? (y/n): ");
        if (answer.equalsIgnoreCase("y")) {
            removeFixtureAndRecords(household, fixture);
            printSuccess("Fixture removed.");
        } else {
            System.out.println("Nothing was removed.");
        }
    }

    // ------------------------------------------------------------------
    // 3. Edit fixture
    // ------------------------------------------------------------------

    public static void editFixtureProcess(Household household, Scanner input) {
        WaterFixture fixture = selectFixture(household, input);
        if (fixture == null) {
            return;
        }

        System.out.println("1. Rename fixture");
        System.out.println("2. Change water usage rate (now " + fixture.getWaterUsage() + " " + unitOf(fixture) + ")");
        int choice = readInt(input, "Choose (1-2): ", 1, 2);

        if (choice == 1) {
            String newName = readUniqueName(input, household, "Enter new name: ");
            fixture.setName(newName);
            printSuccess("Fixture renamed to \"" + newName + "\".");
        } else {
            double newRate = readPositiveDouble(input, "Enter new rate (" + unitOf(fixture) + "): ");
            fixture.setWaterUsage(newRate);
            printSuccess("Rate updated. New records will use " + newRate + " " + unitOf(fixture) + ".");
            System.out.println("(Records that were already saved keep their old litres.)");
        }
    }

    // ------------------------------------------------------------------
    // 4. Record water usage
    // ------------------------------------------------------------------

    public static void recordUsageProcess(Household household, Scanner input) {
        WaterFixture fixture = selectFixture(household, input);
        if (fixture == null) {
            return;
        }

        LocalDate date = readDate(input);

        while (true) {
            double amount = readPositiveDouble(input, "Enter " + amountWord(fixture) + ": ");
            try {
                // Household checks: amount > 0, whole number for toilets/appliances, date in
                // this month
                household.recordUsage(fixture, date, amount);
                double litres = fixture.calculateWaterUsage(amount); // overridden method is called
                printSuccess("Recorded " + String.format("%.2f", litres) + " L for "
                        + fixture.getName() + " on " + date + ".");
                break;
            } catch (IllegalArgumentException e) {
                printError(e.getMessage());
                if (e.getMessage().startsWith("Date")) {
                    date = readDate(input); // ask for a new date and try again
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // 5. View / edit / delete records
    // ------------------------------------------------------------------

    public static void manageRecordsProcess(Household household, Scanner input) {
        ArrayList<WaterUsageRecord> records = household.getRecordArrayList();
        if (records.isEmpty()) {
            printError("No usage records yet. Use option 4 to record usage first.");
            return;
        }

        printNumberedRecords(records);
        System.out.println("1. Edit the amount of a record");
        System.out.println("2. Delete a record");
        System.out.println("0. Back to main menu");
        int choice = readInt(input, "Choose (0-2): ", 0, 2);
        if (choice == 0) {
            return;
        }

        int index = readInt(input, "Enter record number (1-" + records.size() + "): ", 1, records.size());
        WaterUsageRecord record = records.get(index - 1);

        if (choice == 1) {
            while (true) {
                double amount = readPositiveDouble(input, "Enter new " + amountWord(record.getFixture()) + ": ");
                WaterFixture fixture = record.getFixture();
                // Same rule as Household.recordUsage: toilets and appliances need whole numbers
                if (fixture.requiresWholeNumber() && amount != Math.floor(amount)) {
                    printError(fixture.getName() + " usage must be a whole number.");
                } else {
                    record.setLitres(fixture.calculateWaterUsage(amount)); // overridden method
                    printSuccess("Record updated to " + String.format("%.2f", record.getLitres()) + " L.");
                    break;
                }
            }
        } else {
            records.remove(record);
            printSuccess("Record deleted.");
        }
    }

    public static void printNumberedRecords(ArrayList<WaterUsageRecord> records) {
        System.out.println("No. | Date       | Fixture            | Usage (L)");
        System.out.println("----+------------+--------------------+----------");
        for (int i = 0; i < records.size(); i++) {
            WaterUsageRecord r = records.get(i);
            System.out.printf("%-3d | %-10s | %-18s | %9.2f%n",
                    i + 1, r.getDate(), r.getFixture().getName(), r.getLitres());
        }
        System.out.println();
    }
    // ------------------------------------------------------------------
    // 6. Monthly report: total, daily average, estimated cost, highest user
    // ------------------------------------------------------------------

    public static void showMonthlyReport(Household household) {
        ArrayList<WaterFixture> fixtures = household.getFixtureArrayList();
        double total = getTotalUsage(household);
        if (total == 0) {
            printError("No usage recorded yet, so there is nothing to report.");
            return;
        }

        int daysInMonth = LocalDate.now().lengthOfMonth();
        double dailyAverage = total / daysInMonth;
        double cost = total / 1000 * TARIFF_RM_PER_M3;

        WaterFixture highest = null;
        double highestUsage = 0;

        System.out.println("===== Monthly Water Report (" + LocalDate.now().getMonth() + " "
                + LocalDate.now().getYear() + ") =====");
        for (WaterFixture fixture : fixtures) {
            double usage = household.getWaterUsagePerFixture(fixture);
            System.out.printf("%-18s : %10.1f L%n", fixture.getName(), usage);
            if (usage > highestUsage) {
                highestUsage = usage;
                highest = fixture;
            }
        }
        System.out.println("--------------------------------------");
        System.out.printf("%-18s : %10.1f L%n", "Total", total);
        System.out.printf("%-18s : %10.1f L%n", "Daily Average", dailyAverage);
        System.out.printf("%-18s : RM %7.2f%n", "Estimated Cost", cost);
        if (highest != null) {
            System.out.printf("%-18s : %s (%.1f%%)%n", "Highest User", highest.getName(),
                    highestUsage / total * 100);
            System.out.println("Tip: " + savingTip(highest));
        }
        System.out.println("(Cost uses an assumed tariff of RM " + TARIFF_RM_PER_M3 + " per 1,000 L.)");
    }

    // ------------------------------------------------------------------
    // 7. High-consumption fixtures and saving tips
    // ------------------------------------------------------------------

    public static void showHighConsumption(Household household, Scanner input) {
        ArrayList<WaterFixture> fixtures = household.getFixtureArrayList();
        if (fixtures.isEmpty()) {
            printError("No fixtures registered. Add one first.");
            return;
        }

        String text = readText(input, "Enter monthly limit per fixture in litres (press Enter for "
                + DEFAULT_THRESHOLD_LITRES + "): ");
        double threshold = DEFAULT_THRESHOLD_LITRES;
        if (!text.isEmpty()) {
            try {
                threshold = Double.parseDouble(text);
                if (threshold <= 0) {
                    printError("Limit must be greater than zero. Using the default limit.");
                    threshold = DEFAULT_THRESHOLD_LITRES;
                }
            } catch (NumberFormatException e) {
                printError("That is not a number. Using the default limit.");
            }
        }

        // Copy the list and sort it from highest to lowest usage (simple selection
        // sort)
        ArrayList<WaterFixture> ranked = new ArrayList<WaterFixture>(fixtures);
        for (int i = 0; i < ranked.size() - 1; i++) {
            int maxIndex = i;
            for (int j = i + 1; j < ranked.size(); j++) {
                if (household.getWaterUsagePerFixture(ranked.get(j)) > household
                        .getWaterUsagePerFixture(ranked.get(maxIndex))) {
                    maxIndex = j;
                }
            }
            WaterFixture temp = ranked.get(i);
            ranked.set(i, ranked.get(maxIndex));
            ranked.set(maxIndex, temp);
        }

        System.out.println("===== Fixtures ranked by usage (limit " + threshold + " L) =====");
        int highCount = 0;
        for (int i = 0; i < ranked.size(); i++) {
            WaterFixture fixture = ranked.get(i);
            double usage = household.getWaterUsagePerFixture(fixture);
            boolean isHigh = usage > threshold;
            String label = isHigh ? RED + "HIGH" + RESET : "OK";
            System.out.printf("%d. %-18s %10.1f L  [%s]%n", i + 1, fixture.getName(), usage, label);
            if (isHigh) {
                highCount++;
                System.out.println("   Tip: " + savingTip(fixture));
            }
        }
        if (highCount == 0) {
            printSuccess("Great! No fixture is above the limit.");
        }
    }

    // ------------------------------------------------------------------
    // 8. Sample data for testing / presentation
    // ------------------------------------------------------------------

    public static void loadSampleData(Household household) {
        String[] names = { "Master Shower", "Main Toilet", "Washing Machine" };
        for (String n : names) {
            if (findFixtureByName(household, n) != null) {
                printError("Sample data is already loaded.");
                return;
            }
        }
        WaterFixture shower = new ShowerFixture("Master Shower", 9.5);
        WaterFixture toilet = new ToiletFixture("Main Toilet", 6);
        WaterFixture washer = new ApplianceFixture("Washing Machine", 60);
        household.addFixture(shower);
        household.addFixture(toilet);
        household.addFixture(washer);

        LocalDate firstDay = LocalDate.now().withDayOfMonth(1);
        int today = LocalDate.now().getDayOfMonth();
        for (int day = 0; day < today; day++) {
            LocalDate date = firstDay.plusDays(day);
            household.recordUsage(shower, date, 8); // 8 minutes
            household.recordUsage(toilet, date, 9); // 9 flushes
            if (day % 3 == 0) {
                household.recordUsage(washer, date, 1); // 1 cycle every 3 days
            }
        }
        printSuccess("Sample fixtures and records for this month were loaded.");
    }

    // ------------------------------------------------------------------
    // Helpers that work with the lists returned by Household's getters
    // ------------------------------------------------------------------

    // Remove a fixture and all of its usage records
    // should not be here, should be a method in household
    public static void removeFixtureAndRecords(Household household, WaterFixture fixture) {
        ArrayList<WaterUsageRecord> records = household.getRecordArrayList();
        // Loop backwards so removing an item does not skip the next one
        for (int i = records.size() - 1; i >= 0; i--) {
            if (records.get(i).getFixture() == fixture) {
                records.remove(i);
            }
        }
        household.getFixtureArrayList().remove(fixture);
    }

    // Add up the litres of every record
    public static double getTotalUsage(Household household) {
        double total = 0;
        for (WaterUsageRecord record : household.getRecordArrayList()) {
            total += record.getLitres();
        }
        return total;
    }

    // Saving tip for each type of fixture
    // (can be replaced by Wei Heng's savingTips() once it is merged into Main)
    public static String savingTip(WaterFixture fixture) {
        if (fixture instanceof ShowerFixture) {
            return "Cut your shower time by 2 minutes or fit a low-flow shower head.";
        } else if (fixture instanceof ToiletFixture) {
            return "Use the half-flush button and check the cistern for leaks.";
        } else {
            return "Run the machine only with a full load and use the eco mode.";
        }
    }

    // ------------------------------------------------------------------
    // Helper methods for input and output
    // ------------------------------------------------------------------

    // Let the user pick a fixture from the list; returns null if there are none
    public static WaterFixture selectFixture(Household household, Scanner input) {
        ArrayList<WaterFixture> fixtures = household.getFixtureArrayList();
        if (fixtures.isEmpty()) {
            printError("No fixtures registered. Add one first (option 1).");
            return null;
        }
        household.displayFixtures();
        int index = readInt(input, "Select fixture (1-" + fixtures.size() + "): ", 1, fixtures.size());
        return fixtures.get(index - 1);
    }

    // Read a whole number between min and max; keep asking until it is valid
    public static int readInt(Scanner input, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = input.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                printError("Invalid input! Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                printError("Invalid input! Please enter a whole number.");
            }
        }
    }

    // Read a number greater than zero; keep asking until it is valid
    public static double readPositiveDouble(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = input.nextLine().trim();
            try {
                double value = Double.parseDouble(line);
                if (value > 0) {
                    return value;
                }
                printError("Invalid input! The value must be greater than zero.");
            } catch (NumberFormatException e) {
                printError("Invalid input! Please enter a number, e.g. 9.5");
            }
        }
    }

    // Read a date (YYYY-MM-DD); pressing Enter means today
    public static LocalDate readDate(Scanner input) {
        while (true) {
            System.out.print("Enter usage date (YYYY-MM-DD, press Enter for today): ");
            String line = input.nextLine().trim();
            if (line.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                printError("Invalid date! Please use the format YYYY-MM-DD, e.g. "
                        + LocalDate.now().withDayOfMonth(1));
            }
        }
    }

    // Read any line of text
    public static String readText(Scanner input, String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    // Read a fixture name that is not empty and not already used
    public static String readUniqueName(Scanner input, Household household, String prompt) {
        while (true) {
            String name = readText(input, prompt);
            if (name.isEmpty()) {
                printError("Fixture name cannot be empty.");
            } else if (findFixtureByName(household, name) != null) {
                printError("A fixture named \"" + name + "\" already exists.");
            } else {
                return name;
            }
        }
    }

    // Find a fixture by name (not case sensitive); returns null if not found
    public static WaterFixture findFixtureByName(Household household, String name) {
        for (WaterFixture fixture : household.getFixtureArrayList()) {
            if (fixture.getName().equalsIgnoreCase(name)) {
                return fixture;
            }
        }
        return null;
    }

    // Unit text for each fixture type (instanceof checks the real object type)
    public static String unitOf(WaterFixture fixture) {
        if (fixture instanceof ShowerFixture) {
            return "L/minute";
        } else if (fixture instanceof ToiletFixture) {
            return "L/flush";
        } else {
            return "L/cycle";
        }
    }

    public static String unitOfType(int type) {
        if (type == 1) {
            return "L/minute";
        } else if (type == 2) {
            return "L/flush";
        }
        return "L/cycle";
    }

    // What the user types when recording usage for this fixture
    public static String amountWord(WaterFixture fixture) {
        if (fixture instanceof ShowerFixture) {
            return "minutes used";
        } else if (fixture instanceof ToiletFixture) {
            return "number of flushes";
        } else {
            return "number of cycles";
        }
    }

    public static String typeName(WaterFixture fixture) {
        if (fixture instanceof ShowerFixture) {
            return "Shower";
        } else if (fixture instanceof ToiletFixture) {
            return "Toilet";
        }
        return "Appliance";
    }

    // We can prb keep these, its relatively simple and saves code
    public static void printError(String message) {
        System.out.println(RED + message + RESET);
    }

    public static void printSuccess(String message) {
        System.out.println(GREEN + message + RESET);
    }
}
