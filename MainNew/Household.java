package MainNew;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;

public class Household {
    // Air Selangor domestic tariff (effective 1 Sept 2025), billed per cubic metre
    // (1 m3 = 1000 L)
    private static final double D1 = 20; // 0 - 20 m3
    private static final double D2 = 35; // 21 - 35 m3
    private static final double D1_rate = 0.65; // RM per m3 for 0 - 20 m3
    private static final double D2_rate = 1.62; // RM per m3 for 21 - 35 m3
    private static final double D3_rate = 3.51; // RM per m3 for above 35 m3
    private static final double minimum = 6.50; // RM minimum monthly bill

    // Create array lists for WaterFixture objects
    private ArrayList<WaterFixture> fixtures = new ArrayList<WaterFixture>();

    // Create array lists for WaterUsageRecord objects
    // format records[ WaterUsageRecord obj1(WaterFixture obj, LocalDate obj, double
    // litres), Record2(WaterFixture obj, LocalDate obj, double litres) ]
    // format WaterFixture obj( String givenName, double givenWFR from subclass)
    private ArrayList<WaterUsageRecord> records = new ArrayList<WaterUsageRecord>();

    // Default Constructor
    public Household() {
    }

    // Getter for fixture object from fixture ArrayList with index
    public WaterFixture getFixtureFromArrayList(int index) {
        // Throw an exception if the input index is out of range from the fixture
        // ArrayList
        if (index < 0 || index > fixtures.size()) {
            throw new IllegalArgumentException("Fixture number must be between 1 and " + fixtures.size() + ".");
        }
        // Returns the selected fixture object
        return fixtures.get(index);
    }

    // Getter for WaterUsageRecord object from records ArrayList with index
    public WaterUsageRecord getRecordFromArrayList(int index) {
        // Throw an exception if the input index is out of range from the fixture
        // ArrayList
        if (index < 0 || index > records.size()) {
            throw new IllegalArgumentException("Record number must be between 1 and " + records.size() + ".");
        }
        // Returns the selected record object
        return records.get(index);
    }

    // Getter for count of objects from fixture ArrayList
    public int getFixtureCount() {
        return fixtures.size();
    }

    // Getter for count of objects from fixture ArrayList
    public int getRecordCount() {
        return records.size();
    }

    // Method to identify a fixture in the array list with name
    public WaterFixture findFixture(String name) {
        for (WaterFixture fixture : fixtures)
            // If fixture of name currently exists, return the existing fixture object
            if (fixture.getName().equalsIgnoreCase(name)) {
                return fixture;
            }
        // If fixture of name currently does not exist, return the null value
        return null;
    }

    // Add fixture object to fixture arraylist
    public void addFixture(WaterFixture fixture) {
        // Checks if there is already a fixture with the same name, if yes, throw
        // exception
        if (findFixture(fixture.getName()) != null) {
            throw new IllegalArgumentException("A fixture named " + fixture.getName() + " already exists.");
        }
        // if the fixture does not exist yet, add the fixture to the ArrayList
        fixtures.add(fixture);
    }

    // Remove records of fixture object in record ArrayList then removes fixture
    // object from fixture arraylist
    public void removeFixtureAndRecords(WaterFixture fixture) {
        for (WaterUsageRecord record : records) {
            if (fixture.getName() == record.getFixture().getName()) {
                records.remove(record);
            }
        }
        fixtures.remove(fixture);
    }

    // Rename the existing fixture
    public void renameFixture(WaterFixture fixture, String newName) {
        fixture.validateName(newName);
        // Checks if the selected fixture actually exists, and if the new name is the
        // same as the old name ignoring Case
        if (findFixture(newName) != null && findFixture(newName) != fixture) {
            throw new IllegalArgumentException("A fixture named \"" + newName + "\" already exists.");
        }
        fixture.setName(newName.trim());
    }

    // Update the exisiting record amount
    public void updateRecordAmount(WaterUsageRecord record, double amount) {
        record.setLitres(record.getFixture().calculateWaterUsage(amount));
    }

    // Remove the existing record
    public void removeRecord(WaterUsageRecord record) {
        records.remove(record);
    }

    // Selection sort in descending order based on usage
    public ArrayList<WaterFixture> getFixturesRankedByUsage() {
        ArrayList<WaterFixture> ranked = new ArrayList<WaterFixture>(fixtures); // Create a same array list as fixtures
        for (int i = 0; i < ranked.size() - 1; i++) {
            // Assume the i th element has higher usage
            int maxIndex = i;
            for (int j = i + 1; j < ranked.size(); j++) {
                // If any element after the i th element has higher usage than i th element,
                // update the index of the highest usage
                if (getWaterUsagePerFixture(ranked.get(j)) > getWaterUsagePerFixture(ranked.get(maxIndex))) {
                    maxIndex = j;
                }
            }
            // Swap the highest number with the i th element
            WaterFixture temp = ranked.get(i);
            ranked.set(i, ranked.get(maxIndex));
            ranked.set(maxIndex, temp);
        }
        return ranked;
    }

    // Add WaterUsageRecord object to arraylist
    // amount is based on each water fixture, if int prb need to truncate or handle
    // coversion
    public void recordUsage(WaterFixture fixture, LocalDate date, double amount) {
        // Checks if the input date is in the same month, if not throw an exception
        if (date.getMonth() != LocalDate.now().getMonth() || date.getYear() != LocalDate.now().getYear()) {
            throw new IllegalArgumentException("Date must be in the current month and year.");
        }

        WaterUsageRecord record = new WaterUsageRecord(fixture, date, fixture.calculateWaterUsage(amount));
        records.add(record);

        // Selection sort by date
        for (int i = 0; i < records.size() - 1; i++) {
            // Select i th element
            for (int j = i + 1; j < records.size(); j++) {
                // Compare the i th element with all subsequent elements
                WaterUsageRecord first = records.get(i);
                WaterUsageRecord second = records.get(j);

                // If j th element is smaller than i th element, swap it
                if (first.getDate().compareTo(second.getDate()) > 0) {
                    records.set(i, second);
                    records.set(j, first);
                }
            }
        }
    }

    // Display each record with their usage
    public void displayRecords() {
        System.out.println("No. | Date       | Fixture            | Usage (L)");
        System.out.println("----+------------+--------------------+----------");

        // Use for loop to iterate over each index in the recordList arraylist, where
        // each index contains a WaterUsageRecord Object
        for (int i = 0; i < records.size(); i++) {
            WaterUsageRecord record = records.get(i);
            // Use ArrayList utilty method to obtain the WaterUsageRecord Object
            // Use date getter of WaterUsageRecord Object
            // Use fixture object getter of WaterUsageRecord Object. then use name getter of
            // fixture object
            // Use litres getter of WaterUsageRecord Object.
            System.out.printf("%-3d | %-10s | %-18s | %-9.2f \n", i + 1, record.getDate(),
                    record.getFixture().getName(), record.getLitres());
        }
        System.out.println("");
    }

    // possible need to extract flow rate here as well
    public void displayFixtures() {
        System.out.println("");
        System.out.println("===== All Fixtures =====");
        // Use for loop to iterate over each index in the fixtureArrayList, where each
        // index contains a WaterFixture Object
        for (int i = 0; i < fixtures.size(); i++) {
            // Use ArrayList utilty method to obtain the WaterFixture Object
            WaterFixture fixture = fixtures.get(i);
            // Use name getter of WaterFixture Object
            System.out.printf("Fixture %d: %s  \n", i + 1, fixture.getName());
        }
        System.out.println("");
    }

    // Create monthly summary
    public void waterUsageReport() {
        System.out.printf("===== Monthly Water Report (%s)=====\n", LocalDate.now().getMonth());
        // Sums total volume for each fixture respectively
        // Doesn't store the data calculated as Arraylist stores the fixtures and
        // records and can be retrieved anytime
        for (WaterFixture fixture : fixtures) {
            double fixtureUsage = 0;
            for (WaterUsageRecord record : records) {
                if (record.getFixture() == fixture) {
                    fixtureUsage += record.getLitres();
                }
            }
            System.out.printf("%-17s: %,7.2f L \n", fixture.getName(), fixtureUsage);
        }

        System.out.println("-------------------------------");
        if (records.isEmpty()) {
            System.out.println("No usage recorded yet.");
        } else {
            double total = getTotalWaterUsage();
            System.out.printf("%-17s: %,7.2f L \n", "Total", total);
            System.out.printf("%-17s: %,7.2f L \n", "Daily Average", getDailyAverage());
            System.out.printf("%-17s: RM %.2f \n", "Estimated Cost", getEstimatedCost());
            WaterFixture highest = getHighestUseFixture();
            if (highest != null) {
                System.out.printf("%-17s: %s (%.1f%%) \n", "Highest User", highest.getName(),
                        getWaterUsagePerFixture(highest) / total * 100);
                System.out.println("Tip: " + highest.savingTips());
            }
        }
        System.out.println("");
    }

    // Total litres used by the whole household across all records
    public double getTotalWaterUsage() {
        double total = 0;
        for (WaterUsageRecord record : records) {
            total += record.getLitres();
        }
        return total;
    }

    // Total usage divided by the number of days of the current month
    public double getDailyAverage() {
        return getTotalWaterUsage() / YearMonth.now().lengthOfMonth();
    }

    // Bill for ONE month of usage using the tiered tariff. Input is in litres.
    public double calculateMonthlyBill(double litres) {
        if (litres <= 0) {
            return 0;
        }
        double m3 = litres / 1000.0;
        double d1 = Math.min(m3, D1);
        double d2 = Math.max(0, Math.min(m3, D2) - D1);
        double d3 = Math.max(0, m3 - D2);

        double bill = d1 * D1_rate + d2 * D2_rate + d3 * D3_rate;
        return Math.max(bill, minimum);
    }

    // Estimated cost over all records
    // what even is tree map, this is commented out because i think it's either too
    // complex to be genuin or out of scope entirely
    public double getEstimatedCost() {
        double totalLitres = 0;
        for (WaterUsageRecord record : records) {
            totalLitres += record.getLitres();
        }
        return calculateMonthlyBill(totalLitres);
    }

    // Fixture with the highest total usage, null if there are no fixtures or no
    // usage recorded
    // Classic linear search
    public WaterFixture getHighestUseFixture() {
        WaterFixture highest = null;
        double highestUsage = 0;
        for (WaterFixture fixture : fixtures) {
            double usage = getWaterUsagePerFixture(fixture);
            if (usage > highestUsage) {
                highestUsage = usage;
                highest = fixture;
            }
        }
        return highest;
    }

    // Used in Highest Usage to compare between fixtures
    public double getWaterUsagePerFixture(WaterFixture fixture) {
        double fixtureUsage = 0;
        for (WaterUsageRecord record : records) {
            if (record.getFixture() == fixture) {
                fixtureUsage += record.getLitres();
            }
        }
        return fixtureUsage;
    }

    // Sample data for demonstration
    public void loadSampleData() {
        WaterFixture shower = new ShowerFixture("Master Shower", 9.5);
        WaterFixture toilet = new ToiletFixture("Main Toilet", 6);
        WaterFixture washer = new ApplianceFixture("Washing Machine", 60);
        fixtures.add(shower);
        fixtures.add(toilet);
        fixtures.add(washer);

        LocalDate firstDay = LocalDate.now().withDayOfMonth(1);
        int today = LocalDate.now().getDayOfMonth();
        for (int day = 0; day < today; day++) {
            LocalDate date = firstDay.plusDays(day);
            recordUsage(shower, date, 8); // 8 minutes
            recordUsage(toilet, date, 9); // 9 flushes
            if (day % 3 == 0) {
                recordUsage(washer, date, 1); // 1 cycle every 3 days
            }
        }
    }
}