// package CKW.Assignment;

// import java.time.LocalDate;
// import java.time.format.DateTimeParseException;
// import java.util.ArrayList;
// import java.util.Scanner;
// public class Mainv3 {
//     // ANSI colour codes so error messages are printed in red
//     public static final String RED = "\u001B[31m";
//     public static final String GREEN = "\u001B[32m";
//     public static final String RESET = "\u001B[0m";

//     public static void main(String[] args) {
//         Household household = new Household();
//         Scanner input = new Scanner(System.in);
//         ArrayList<WaterFixture> fixtureArrayList = household.getFixtureArrayList();
//         int option = 0;

//         outerloop: while (true) {
//             System.out.println("================ MAIN MENU ================");
//             System.out.println("Water Usage Tracker App");
//             System.out.println("1. Add fixtures");
//             System.out.println("2. Remove fixture");
//             System.out.println("3. Edit fixture");
//             System.out.println("4. Record water usage");
//             System.out.println("5. View total consumption and estimated cost");
//             System.out.println("6. Show high-consumption fixtures and saving tips");
//             System.out.println("7. Exit App");
//             System.out.println("===========================================");
//             System.out.print("(Option 1-7): ");

//             try {
//                 option = Integer.parseInt(input.nextLine());
//                 System.out.println("");
//             } catch (IllegalArgumentException e) {
//                 System.out.println(RED + "Invalid Input. Please enter a number." + RESET);
//                 System.out.println();
//                 continue;
//             }

//             switch (option) {
//                 case 1:
//                     addFixtureProcess(household, fixtureArrayList, input);
//                     break;
//                 case 2:
//                     removeFixtureProcess(household, fixtureArrayList, input);
//                     break;
//                 case 3:
//                     editFixtureProcess(household, fixtureArrayList, input);
//                     break;
//                 case 4:
//                     // Record water usage
//                     recordUsageProcess(household, fixtureArrayList, input);
//                     break;
//                 case 5:
//                     // View total consumption and estimated cost
//                     household.waterUsageReport();
//                     household.displayFixtures();
//                     household.displayRecords();
//                     break;
//                 case 6:
//                     // Show high-consumption fixtures and saving tips
//                     showHighComsumptionFixtures(household, fixtureArrayList, input);
//                     break;
//                 case 7:
//                     // Exit while loop
//                     break outerloop;
//                 default:
//                     System.out.println("Invalid Option! Please try again.");
//                     break;
//             }
//             ;
//         }
//         input.close();
//     }

//     public static void addFixtureProcess(Household household, ArrayList<WaterFixture> fixtureArrayList, Scanner input) {
//         int inputFixture = 0;
//         WaterFixture fixture;
//         System.out.println("1. Shower (L/minute)");
//         System.out.println("2. Toilet (L/flush)");
//         System.out.println("3. General Water Appliance (L/cycle)");
//         System.out.print("Choose Type of Water Fixture to add (1-3): ");

//         try {
//             inputFixture = Integer.parseInt(input.nextLine());

//             // Validation to ensure user selects a valid fixture type
//             if (inputFixture < 1 || inputFixture > 3) {
//                 throw new IllegalArgumentException("Fixture type must be 1, 2, or 3.");
//             }

//             System.out.print("Enter Name: ");
//             String name = input.nextLine().trim();

//             // Validation to ensure each water fixture object has a unique name.
//             for (WaterFixture fixtureObject : fixtureArrayList) {
//                 if (name.equalsIgnoreCase(fixtureObject.getName())) {
//                     throw new IllegalArgumentException("Fixture with same name already exists!");
//                 }
//             }

//             System.out.print("Enter water usage rate (L/unit): ");
//             double usageRate = 0;
//             usageRate = Double.parseDouble(input.nextLine());

//             switch (inputFixture) {
//                 case 1:
//                     fixture = new ShowerFixture(name, usageRate);
//                     System.out.printf(
//                             GREEN + "Shower Fixture named (%s) with a water usage rate of (%.2f) L/minute was created."
//                                     + RESET,
//                             fixture.getName(), fixture.getWaterUsageRate());
//                     household.addFixture(fixture);
//                     break;

//                 case 2:
//                     fixture = new ToiletFixture(name, usageRate);
//                     System.out.printf(
//                             GREEN + "Toilet Fixture named (%s) with a water usage rate of (%.2f) L/flush was created."
//                                     + RESET,
//                             fixture.getName(), fixture.getWaterUsageRate());
//                     household.addFixture(fixture);
//                     break;

//                 case 3:
//                     fixture = new ApplianceFixture(name, usageRate);
//                     System.out.printf(
//                             GREEN + "Appliance Type Fixture named (%s) with a water usage rate of (%.2f) L/cycle was created."
//                                     + RESET,
//                             fixture.getName(), fixture.getWaterUsageRate());
//                     household.addFixture(fixture);
//                     break;
//                 default:
//                     System.out.println(RED + "Invalid Option! Please try again." + RESET);
//                     break;
//             }
//             System.out.println("");
//             household.displayFixtures();

//         } catch (NumberFormatException e) {
//             System.out.println(RED + "Please enter a valid number.\n" + RESET);
//         } catch (IllegalArgumentException e) {
//             System.out.println(RED + "Invalid input: " + e.getMessage() + RESET);
//             System.out.println();
//         }
//     }

//     public static void removeFixtureProcess(Household household, ArrayList<WaterFixture> fixtureArrayList, Scanner input) {
//         if (fixtureArrayList.isEmpty()) {
//             System.out.println(RED + "No fixture registered. Add one first." + RESET);
//             System.out.println();
//             return;
//         }

//         household.displayFixtures();
//         try {
//             System.out.print("Select fixture (1-" + fixtureArrayList.size() + ") (0 to exit): ");
//             int index = Integer.parseInt(input.nextLine());

//             if (index == 0) {
//                 System.out.println();
//                 return;
//             }

//             WaterFixture fixture = fixtureArrayList.get(index - 1);

//             for (int i = household.getRecordArrayList().size() - 1; i >= 0; i--) {
//                 if (household.getRecordArrayList().get(i).getFixture() == fixture) {
//                     household.getRecordArrayList().remove(i);
//                 }
//             }
//             household.getFixtureArrayList().remove(fixture);
//             System.out.println(GREEN + "Fixture Removed." + RESET);
//             System.out.println();

//         } catch (NumberFormatException e) {
//             System.out.println(RED + "Please enter a valid number." + RESET);
//             System.out.println();
//         } catch (IllegalArgumentException e) {
//             System.out.println(RED + "Invalid input: " + e.getMessage() + RESET);
//             System.out.println();
//         } catch (IndexOutOfBoundsException e) {
//             System.out.println(RED + "That selected fixture does not exist as a recorded fixture." + RESET);
//             System.out.println();
//         }
//     }

//     public static void editFixtureProcess(Household household, ArrayList<WaterFixture> fixtureArrayList,
//             Scanner input) {
//         if (fixtureArrayList.isEmpty()) {
//             System.out.println(RED + "No fixture registered. Add one first." + RESET);
//             System.out.println();
//             return;
//         }

//         household.displayFixtures();
//         try {
//             System.out.print("Select fixture (1-" + fixtureArrayList.size() + ") (0 to exit): ");
//             int index = Integer.parseInt(input.nextLine());

//             if (index == 0) {
//                 return;
//             }

//             WaterFixture fixture = fixtureArrayList.get(index - 1);

//             System.out.println("1. Rename fixture");
//             System.out.println(
//                     "2. Change water usage rate (now " + fixture.getWaterUsageRate() + " " + fixture.getUnit() + ")");
//             System.out.print("Choose (1 - 2): ");

//             int choice = Integer.parseInt(input.nextLine());
//             if (choice < 1 || choice > 2) {
//                 throw new IllegalArgumentException(
//                         "Please enter a number from " + 1 + " to " + 2);
//             }

//             if (choice == 1) {
//                 System.out.print("Enter new name: ");
//                 String newName = input.nextLine().trim();

//                 // Validation to ensure each water fixture object has a unique name.
//                 // function call this prb
//                 for (WaterFixture fixtureObject : fixtureArrayList) {
//                     if (newName.equals(fixtureObject.getName())) {
//                         throw new IllegalArgumentException("Fixture with same name already exists!");
//                     }
//                 }
//                 fixture.setName(newName);
//                 System.out.println(GREEN + "Fixture renamed to \"" + newName + "\"." + RESET);
//                 System.out.println();
//             } else {
//                 System.out.print("Enter new water usage rate (" + fixture.getUnit() + "): ");
//                 double newRate = Double.parseDouble(input.nextLine());
//                 fixture.setWaterUsageRate(newRate);
//                 System.out.println(GREEN + "Rate updated. New records will use " + newRate + " " + fixture.getUnit()
//                         + "." + RESET);
//                 System.out.println(GREEN + "(Records that were already saved keep their old litres.)" + RESET);
//                 System.out.println();
//             }

//         } catch (NumberFormatException e) {
//             System.out.println(RED + "Please enter a valid number.\n" + RESET);
//         } catch (IllegalArgumentException e) {
//             System.out.println(RED + "Invalid input: " + e.getMessage() + RESET);
//             System.out.println();
//         } catch (IndexOutOfBoundsException e) {
//             System.out.println(RED +
//                     "That selected fixture does not exist as a recorded fixture.\n" + RESET);
//         }
//     }

//     public static void recordUsageProcess(Household household, ArrayList<WaterFixture> fixtureArrayList,
//             Scanner input) {
//         // Display fixture list

//         if (fixtureArrayList.isEmpty()) {
//             System.out.println(RED + "No fixture registered. Add one first." + RESET);
//             System.out.println();
//             return;
//         }

//         System.out.println("Select a fixture:");
//         household.displayFixtures();

//         while (true) {
//             // Use try... catch to handle errors so the program does not crash
//             try {
//                 System.out.print("Select Fixture (0 to exit): ");
//                 int fixtureIndex = Integer.parseInt(input.nextLine()); // use nextLine so that \n newlince charecter is
//                                                                        // consumed, then parse for int

//                 if (fixtureIndex == 0) {
//                     System.out.println();
//                     return;
//                 }

//                 // Parse the user's input string into a LocalDate object
//                 System.out.print("Enter usage date (YYYY-MM-DD): ");
//                 LocalDate date = LocalDate.parse(input.nextLine());

//                 // Get usage amount from user
//                 System.out.print("Enter usage: ");
//                 double usage = Double.parseDouble(input.nextLine());

//                 // Create record object for the selected water fixture object, with date, and
//                 // using the selected water fixture object to calculate litres used
//                 household.recordUsage(fixtureArrayList.get(fixtureIndex - 1), date, usage);

//                 System.out.println(GREEN + "Record added.\n" + RESET);
//                 break; // only reached if nothing above threw an exception
//             }
//             // Exception for invalid non-integer inputs when selecting fixture objects from
//             // the fixture ArrayList
//             catch (NumberFormatException e) {
//                 System.out.println(RED + "Please enter an Integer to select the fixture.\n" + RESET);
//             }
//             // Exception for invalid input of usage date of type LocalDate (YYYY-MM-DD)
//             catch (DateTimeParseException e) {
//                 System.out.println(RED
//                         + "Invalid date format. Please follow the YYYY-MM-DD format closely with the dashes.\n"
//                         + RESET);
//             }
//             // Exception for selection of fixture that is out of bounds or not in the
//             // fixture ArrayList.
//             catch (IndexOutOfBoundsException e) {
//                 System.out.println(
//                         RED + "That selected fixture does not exist as a recorded fixture. Try adding it as a fixture first.\n"
//                                 + RESET);
//             }
//             // Exception for invalid input of negative litres, exception is thrown fro the
//             // WaterUsageRecord setLitres method
//             // Future exceptions for other errors
//             catch (IllegalArgumentException e) {
//                 System.out.println(RED + "Invalid input: " + e.getMessage() + RESET);
//                 System.out.println();
//             }
//         }
//     }

//     public static void showHighComsumptionFixtures(Household household, ArrayList<WaterFixture> fixtureArrayList,
//             Scanner input) {
//         double threshold = 0;
//         if (fixtureArrayList.isEmpty()) {
//             System.out.println(RED + "No fixtures registered. Add one first.\n" + RESET);
//             return;
//         }

//         try {
//             System.out.print("Enter monthly limit per fixture in litres: ");
//             threshold = Double.parseDouble(input.nextLine());

//             if (threshold <= 0) {
//                 throw new IllegalArgumentException("Threshold must be positive value.");
//             }

//         } catch (NumberFormatException e) {
//             System.out.println(RED + "Please enter a valid number.\n" + RESET);
//         } catch (IllegalArgumentException e) {
//             System.out.println(RED + "Invalid input: " + e.getMessage() + RESET);
//             System.out.println();
//         }

//         // Selection sort based on usage

//         // should be in method of household
//         ArrayList<WaterFixture> sortByUsage = new ArrayList<WaterFixture>(fixtureArrayList);
//         for (int i = 0; i < sortByUsage.size() - 1; i++) {
//             int maxIndex = i;
//             for (int j = i + 1; j < sortByUsage.size(); j++) {
//                 if (household.getWaterUsagePerFixture(sortByUsage.get(j)) > household
//                         .getWaterUsagePerFixture(sortByUsage.get(maxIndex))) {
//                     maxIndex = j;
//                 }
//             }
//             WaterFixture temp = sortByUsage.get(i);
//             sortByUsage.set(i, sortByUsage.get(maxIndex));
//             sortByUsage.set(maxIndex, temp);
//         }

//         System.out.println("===== Fixtures ranked by usage (limit " + threshold + " L) =====");
//         for (int i = 0; i < sortByUsage.size(); i++) {
//             WaterFixture fixture = sortByUsage.get(i);
//             double usage = household.getWaterUsagePerFixture(fixture);
//             String check = (usage > threshold) ? RED + "High" + RESET : GREEN + "Normal" + RESET;
//             System.out.printf("%d. %-18s %10.1f L  [%s]\n", (i + 1), fixture.getName(), usage, check);

//             if (usage > threshold) {
//                 System.out.println("   Tips: " + fixture.savingTips());
//             }
//         }

//         System.out.println();
//     }

//     // We can prb keep these, its relatively simple and saves code
//     public static void printError(String message) {
//         System.out.println(RED + message + RESET);
//     }

//     public static void printSuccess(String message) {
//         System.out.println(GREEN + message + RESET);
//     }

// }

