package TWH.Assignment;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Household household = new Household();
        Scanner input = new Scanner(System.in);
        ArrayList<WaterFixture> fixtureArrayList = household.getFixtureArrayList();
        int option = 0;

        outerloop: while (true) {
            System.out.println("Water Usage Tracker App");
            System.out.println("1. Add fixtures");
            System.out.println("2. Remove fixture");
            System.out.println("3. Record water usage");
            System.out.println("4. View total consumption and estimated cost");
            System.out.println("5. Show high-consumption fixtures and saving tips");
            System.out.println("6. Exit App");
            System.out.print("(Option 1-6): ");

            option = Integer.parseInt(input.nextLine());
            System.out.println("");

            switch (option) {
                case 1:
                    addFixtureProcess(household, fixtureArrayList, input);
                    break;
                case 2:
                    removeFixtureProcess(household, fixtureArrayList, input);
                    break;
                case 3:
                    // Record water usage
                    recordUsageProcess(household, fixtureArrayList, input);
                    break;
                case 4:
                    // View total consumption and estimated cost
                    household.waterUsageReport();
                    household.displayFixtures();
                    household.displayRecords();
                case 5:
                    // Show high-consumption fixtures and saving tips
                    break;
                case 6:
                    // Exit while loop
                    break outerloop;
                default:
                    System.out.println("Invalid Option! Please try again.");
                    break;
            }
            ;
        }
        input.close();
    }

    public static void addFixtureProcess(Household household, ArrayList<WaterFixture> fixtureArrayList, Scanner input) {
        int inputFixture = 0;
        WaterFixture fixture;
        System.out.println("1. Shower (L/minute)");
        System.out.println("2. Toilet (L/flush)");
        System.out.println("3. General Water Appliance (L/whole number unit)");
        System.out.print("Choose Type of Water Fixture to add. (1-3): ");

        try {
            inputFixture = Integer.parseInt(input.nextLine());

            // Validation to ensure user selects a valid fixture type
            if (inputFixture < 1 || inputFixture > 3) {
                throw new IllegalArgumentException("Fixture type must be 1, 2, or 3.");
            }

            System.out.print("Enter Name: ");
            String name = input.nextLine().trim();

            // Validation to ensure each water fixture object has a unique name.
            for (WaterFixture fixtureObject : fixtureArrayList) {
                if (name.equals(fixtureObject.getName())) {
                    throw new IllegalArgumentException("Fixture with same name already exists!");
                }
            }

            System.out.print("Enter water usage rate (L/unit): ");
            double usageRate = 0;
            usageRate = Double.parseDouble(input.nextLine());

            switch (inputFixture) {
                case 1:
                    fixture = new ShowerFixture(name, usageRate);
                    System.out.printf(
                            "Shower Fixture named (%s) with a water usage rate of (%.2f) L/minute was created.\n",
                            fixture.getName(), fixture.getWaterUsage());
                    household.addFixture(fixture);
                    break;

                case 2:
                    fixture = new ToiletFixture(name, usageRate);
                    System.out.printf(
                            "Toilet Fixture named (%s) with a water usage rate of (%.2f) L/flush was created.\n ",
                            fixture.getName(), fixture.getWaterUsage());
                    household.addFixture(fixture);
                    break;

                case 3:
                    fixture = new ApplianceFixture(name, usageRate);
                    System.out.printf(
                            "Appliance Type Fixture named (%s) with a water usage rate of (%.2f) L/unit was created.\n ",
                            fixture.getName(), fixture.getWaterUsage());
                    household.addFixture(fixture);
                    break;
                default:
                    System.out.println("Invalid Option! Please try again.");
                    break;
            }
            System.out.println("");
            household.displayFixtures();

        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid input: " + e.getMessage());
        }
    }

    public static void removeFixtureProcess(Household household, ArrayList<WaterFixture> fixtureArrayList,
            Scanner input) {
        if (fixtureArrayList.isEmpty()) {
            System.out.println("No fixture registered.");
            return;
        }

        household.displayFixtures();
        try {
            System.out.print("Select fixture (1-" + fixtureArrayList.size() + ") (0 to exit): ");
            int index = Integer.parseInt(input.nextLine());

            if (index == 0) {
                return;
            }

            if (index < 1 || index > fixtureArrayList.size()) {
                throw new IllegalArgumentException(
                        "Invalid input! Please enter a number from " + 1 + " to " + fixtureArrayList.size());
            }

            WaterFixture fixture = fixtureArrayList.get(index - 1);

            for (int i = household.getRecordArrayList().size() - 1; i >= 0; i--) {
                if (household.getRecordArrayList().get(i).getFixture() == fixture) {
                    household.getRecordArrayList().remove(i);
                }
            }
            household.getFixtureArrayList().remove(fixture);

        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid input: " + e.getMessage());
        }

    }

    public static void recordUsageProcess(Household household, ArrayList<WaterFixture> fixtureArrayList,
            Scanner input) {
        // Display fixture list

        if (fixtureArrayList.isEmpty()) {
            System.out.println("No fixtures registered. Add one first.");
        } else {
            System.out.println("Select a fixture:");
            household.displayFixtures();
        }
        while (true) {
            // Use try... catch to handle errors so the program does not crash
            try {
                System.out.print("Select Fixture: ");
                int fixtureIndex = Integer.parseInt(input.nextLine()); // use nextLine so that \n newlince charecter is
                                                                       // consumed, then parse for int

                // Parse the user's input string into a LocalDate object
                System.out.print("Enter usage date (YYYY-MM-DD): ");
                LocalDate date = LocalDate.parse(input.nextLine());

                // Get usage amount from user
                System.out.print("Enter usage: ");
                double usage = Double.parseDouble(input.nextLine());

                // Create record object for the selected water fixture object, with date, and
                // using the selected water fixture object to calculate litres used
                household.recordUsage(fixtureArrayList.get(fixtureIndex - 1), date, usage);

                System.out.println("");
                break; // only reached if nothing above threw an exception
            }
            // Exception for invalid non-integer inputs when selecting fixture objects from
            // the fixture ArrayList
            catch (NumberFormatException e) {
                System.out.println("Please enter an Integer to select the fixture.");
            }
            // Exception for invalid input of usage date of type LocalDate (YYYY-MM-DD)
            catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please follow the YYYY-MM-DD format closely with the dashes.");
            }
            // Exception for selection of fixture that is out of bounds or not in the
            // fixture ArrayList.
            catch (IndexOutOfBoundsException e) {
                System.out.println(
                        "That selected fixture does not exist as a recorded fixture. Try adding it as a fixture first.");
            }
            // Exception for invalid input of negative litres, exception is thrown fro the
            // WaterUsageRecord setLitres method
            // Future exceptions for other errors
            catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

}