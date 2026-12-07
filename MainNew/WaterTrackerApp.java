package MainNew;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

public class WaterTrackerApp {
    // ANSI colour codes so error messages are printed in red
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String RESET = "\u001B[0m";

    public static void main(String[] args) {
        Household household = new Household();
        Scanner input = new Scanner(System.in);
        int option = 0;

        outerloop: while (true) {
            System.out.println("================ MAIN MENU ================");
            System.out.println("Water Usage Tracker App");
            System.out.println("1. Add fixtures");
            System.out.println("2. Remove fixture");
            System.out.println("3. Rename / Change usage rate of fixture");
            System.out.println("4. Record water usage");
            System.out.println("5. Delete / Change amounts of water records");
            System.out.println("6. View fixtures");
            System.out.println("7. View water usage records");
            System.out.println("8. View total consumption and estimated cost");
            System.out.println("9. Show high-consumption fixtures and saving tips");
            System.out.println("10. Exit App");
            System.out.println("===========================================");
            System.out.print("(Option 1-10): ");

            try {
                option = Integer.parseInt(input.nextLine());
                System.out.println("");
            } catch (IllegalArgumentException e) {
                printError("Invalid Input. Please enter a number. \n");
                continue;
            }

            switch (option) {
                case 1:
                    // Add New Fixtures
                    addFixtureProcess(household, input);
                    break;
                case 2:
                    // Remove fixtures
                    removeFixtureProcess(household, input);
                    break;
                case 3:
                    // Edit fixture name or usage rate
                    editFixtureProcess(household, input);
                    break;
                case 4:
                    // Record water usage
                    recordUsageProcess(household, input);
                    break;
                case 5:
                    // Edit water usage amount or delele water usage record
                    manageRecordsProcess(household, input);
                    break;
                case 6:
                    // View saved fixtures
                    household.displayFixtures();
                    break;
                case 7:
                    // View water usage records
                    household.displayRecords();
                    break;
                case 8:
                    // View total consumption and estimated cost
                    household.waterUsageReport();
                    break;
                case 9:
                    // Show high-consumption fixtures and saving tips
                    showHighComsumptionFixtures(household, input);
                    break;
                case 999:
                    // only for testing
                    household.loadSampleData();
                    break;
                case 10:
                    // Exit while loop
                    break outerloop;
                default:
                    System.out.println("Invalid Option! Please try again. \n");
                    break;
            }
            ;
        }
        input.close();
    }

    // Red color printing
    public static void printError(String message) {
        System.out.println(RED + message + RESET);
    }

    // Green color printing
    public static void printSuccess(String message) {
        System.out.println(GREEN + message + RESET);
    }

    // Add new fixture
    public static void addFixtureProcess(Household household, Scanner input) {
        System.out.println("1. Shower (L/minute)");
        System.out.println("2. Toilet (L/flush)");
        System.out.println("3. General Water Appliance (L/cycle)");

        while (true) {
            try {
                System.out.print("Choose Type of Water Fixture to add (1-3) (0 to exit): ");
                int inputFixture = Integer.parseInt(input.nextLine());

                // If user enter 0, return to main menu
                if (inputFixture == 0) {
                    printSuccess("Returning to main menu......\n");
                    return;
                }

                // Validation to ensure user selects a valid fixture type
                if (inputFixture < 1 || inputFixture > 3) {
                    throw new IllegalArgumentException("Fixture type must be 1, 2, or 3.");
                }

                System.out.print("Enter Name: ");
                String name = input.nextLine().trim();

                System.out.print("Enter water usage rate (L/unit): ");
                double usageRate = Double.parseDouble(input.nextLine());

                // need to declare as null else no fixture object is created if defaulted and
                // house.addFixture does not have a reference
                WaterFixture fixture = null;
                switch (inputFixture) {
                    case 1:
                        fixture = new ShowerFixture(name, usageRate);
                        break;

                    case 2:
                        fixture = new ToiletFixture(name, usageRate);
                        break;

                    case 3:
                        fixture = new ApplianceFixture(name, usageRate);
                        break;
                    default:
                        printError("Invalid Option! Please try again.");
                        break;
                }

                household.addFixture(fixture);
                printSuccess(fixture.getTypeName() + " fixture named (" + fixture.getName() + ") with a water usage rate of ("
                                + fixture.getWaterUsageRate() + ") " + fixture.getUnit() + " was created.");
                household.displayFixtures();
                return;

            } catch (NumberFormatException e) {
                printError("Please enter a valid number.\n");
            } catch (IllegalArgumentException e) {
                printError("Invalid input: " + e.getMessage() + "\n");
            }
        }   
    }

    public static void removeFixtureProcess(Household household, Scanner input) {
        // Check if there is any existing fixture
        if (household.getFixtureCount() == 0) {
            printError("No fixture registered. Add one first.\n");
            return;
        }

        // Show the exisiting fixtures
        household.displayFixtures();
        while (true) {
            try {
                System.out.print("Select fixture (1-" + household.getFixtureCount() + ") (0 to exit): ");
                int index = Integer.parseInt(input.nextLine());

                if (index == 0) {
                    printSuccess("Returning to main menu......\n");
                    return;
                }

                WaterFixture fixture = household.getFixtureFromArrayList(index - 1);
                household.removeFixtureAndRecords(fixture);
                printSuccess("Fixture removed.\n");
                return;

            } catch (NumberFormatException e) {
                printError("Please enter a valid number.");
                System.out.println();
            } catch (IllegalArgumentException e) {
                printError("Invalid input: " + e.getMessage());
                System.out.println();
            }
        }
           
    }

    public static void editFixtureProcess(Household household, Scanner input) {
        // Check if there is any existing fixture
        if (household.getFixtureCount() == 0) {
            printError("No fixture registered. Add one first. \n");
            return;
        }

        // Display the existing fixtures
        household.displayFixtures();

        while(true){
            try {
                System.out.print("Select fixture (1-" + household.getFixtureCount() + ") (0 to exit): ");
                int index = Integer.parseInt(input.nextLine());

                // If user enters 0, return to main menu
                if (index == 0) {
                    printSuccess("Returning to main menu......\n");
                    return;
                }

                WaterFixture fixture = household.getFixtureFromArrayList(index - 1);

                System.out.println("1. Rename fixture");
                System.out.println(
                        "2. Change water usage rate (now " + fixture.getWaterUsageRate() + " " + fixture.getUnit() + ")");
                System.out.print("Choose (1 - 2): ");

                // Prevent the user to enter out of the range
                int choice = Integer.parseInt(input.nextLine());
                if (choice < 1 || choice > 2) {
                    throw new IllegalArgumentException("Please enter a number from " + 1 + " to " + 2);
                }

                if (choice == 1) {
                    System.out.print("Enter new name: ");
                    String newName = input.nextLine().trim();
                    household.renameFixture(fixture, newName); // Rename the selected fixture
                    printSuccess("Fixture renamed to " + newName + ". \n");
                } else {
                    System.out.print("Enter new water usage rate (" + fixture.getUnit() + "): ");
                    double newRate = Double.parseDouble(input.nextLine());
                    fixture.setWaterUsageRate(newRate); // Update the new water usage rate
                    printSuccess("Rate updated. New records will use " + newRate + " " + fixture.getUnit() + ".");
                    printSuccess("(Records that were already saved keep their old litres.)");
                    System.out.println();
                }
                return;

            } catch (NumberFormatException e) {
                printError("Please enter a valid number.\n");
            } catch (IllegalArgumentException e) {
                printError("Invalid input: " + e.getMessage() + "\n");
                System.out.println();
            } catch (IndexOutOfBoundsException e) {
                printError("That selected fixture does not exist as a recorded fixture.\n");
            }
       }
    }

    public static void recordUsageProcess(Household household, Scanner input) {

        if (household.getFixtureCount() == 0) {
            printError("No fixture registered. Add one first. \n");
            return;
        }

        System.out.println("Select a fixture:");

        // Display fixture list
        household.displayFixtures();

        while (true) {
            try {
                System.out.print("Select Fixture (0 to exit): ");
                int fixtureIndex = Integer.parseInt(input.nextLine()); // use nextLine so that \n newlince charecter is
                                                                       // consumed, then parse for int

                if (fixtureIndex == 0) {
                    printSuccess("Returning to main menu......\n");
                    return;
                }

                WaterFixture selectedFixture = household.getFixtureFromArrayList(fixtureIndex - 1);

                // Parse the user's input string into a LocalDate object
                System.out.print("Enter usage date (YYYY-MM-DD): ");
                LocalDate date = LocalDate.parse(input.nextLine());

                // Get usage amount from user
                System.out.printf("Enter usage (%s): ", selectedFixture.getAmountLabel());
                double usage = Double.parseDouble(input.nextLine());

                // Create record object for the selected water fixture object, with date, and
                // using the selected water fixture object to calculate litres used
                household.recordUsage(selectedFixture, date, usage);

                printSuccess("Record added.\n");
                return; // only reached if nothing above threw an exception

            }
            // Exception for invalid non-integer inputs when selecting fixture objects from
            // the fixture ArrayList
            catch (NumberFormatException e) {
                printError("Invalid input, please enter a number.\n");
            }
            // Exception for invalid input of usage date of type LocalDate (YYYY-MM-DD)
            catch (DateTimeParseException e) {
                printError(
                        "Invalid date format. Please follow the YYYY-MM-DD format closely with the dashes.\n");
            }
            // Exception for selection of fixture that is out of bounds or not in the
            // fixture ArrayList.
            catch (IndexOutOfBoundsException e) {
                printError(
                        "That selected fixture does not exist as a recorded fixture. Try adding it as a fixture first.\n");
            }
            // Exception for invalid input of negative litres, exception is thrown fro the
            // WaterUsageRecord setLitres method
            // Future exceptions for other errors
            catch (IllegalArgumentException e) {
                printError("Invalid input: " + e.getMessage() + '\n');
            }
        }
    }

    public static void manageRecordsProcess(Household household, Scanner input) {
        if (household.getRecordCount() == 0) {
            printError("No usage records yet. Use option 4 to record usage first.\n");
            return;
        }

        household.displayRecords();
        System.out.println("1. Edit the amount of a record");
        System.out.println("2. Delete a record");
        System.out.println("0. Back to main menu");

        while (true) {
            try {
                System.out.print("Please select (0-2): ");
                int choice = Integer.parseInt(input.nextLine());
                if (choice == 0) {
                    printSuccess("Returning to main menu......\n");
                    return;
                }

                if (choice < 1 || choice > 2) {
                    throw new IllegalArgumentException("Please enter a number from 0 to 2.");
                }

                System.out.printf("Enter record number (1-%d): ", household.getRecordCount());
                int position = Integer.parseInt(input.nextLine());
                WaterUsageRecord selectedRecord = household.getRecordFromArrayList(position - 1);

                if (choice == 1) {
                    WaterFixture selectedFixture = selectedRecord.getFixture();
                    System.out.printf("Enter new number of %s: ", selectedFixture.getAmountLabel());
                    double amount = Double.parseDouble(input.nextLine());
                    household.updateRecordAmount(selectedRecord, amount);
                    printSuccess("Record updated to " + selectedRecord.getLitres() + " L.\n");
                } else if (choice == 2) {
                    household.removeRecord(selectedRecord);
                    printSuccess("Record succesfully deleted.\n");
                } else {
                    printError("Invalid option. Please try again.\n");
                }
                return;

            } catch (NumberFormatException e) {
                printError("Please enter a valid number.\n");
            } catch (IndexOutOfBoundsException e) {
                printError("That selected record does not exist. Please try again\n");
            } catch (IllegalArgumentException e) {
                printError("Invalid input: " + e.getMessage() + "\n");
            }
        }
    }

    public static void showHighComsumptionFixtures(Household household, Scanner input) {
        if (household.getFixtureCount() == 0) {
            printError("No fixtures registered. Add one first.\n");
            return;
        }

        double threshold = 0;

        while (true) {
            try {
                System.out.print("Enter monthly limit per fixture in litres: ");
                threshold = Double.parseDouble(input.nextLine());
                if (threshold == 0) {
                    printSuccess("Returning to main menu......\n");
                    return;
                }
                if (threshold < 0) {
                    throw new IllegalArgumentException("Threshold cannot be negative value.");
                }
                break;
            } catch (NumberFormatException e) {
                printError("Please enter a valid number.\n");
            } catch (IllegalArgumentException e) {
                printError("Invalid input: " + e.getMessage() + "\n");
            }
        }

        ArrayList<WaterFixture> rankedFixtureArrayList = household.getFixturesRankedByUsage();

        System.out.println("===== Fixtures ranked by usage (limit " + threshold + " L) =====");
        for (int i = 0; i < rankedFixtureArrayList.size(); i++) {
            WaterFixture rankedFixture = rankedFixtureArrayList.get(i);
            double usage = household.getWaterUsagePerFixture(rankedFixture);
            if (usage > threshold) {
                System.out.printf("%d. %-18s %10.1f L  %s [%s] %s\n", (i + 1), rankedFixture.getName(), usage, RED,
                        "High", RESET);
                System.out.printf("Tip: " + rankedFixture.savingTips() + "\n");
            } else {
                System.out.printf("%d. %-18s %10.1f L  %s [%s] %s\n", (i + 1), rankedFixture.getName(), usage, GREEN,
                        "Normal", RESET);
            }
        }
        System.out.println();
    }
}
