package CKW.Assignment;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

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
    // format records[ WaterUsageRecord obj1(WaterFixture obj, LocalDate obj, double litres),Record2(WaterFixture obj, LocalDate obj, double litres) ]
    // format WaterFixture obj( String givenName, double givenWFR from subclass)
    private ArrayList<WaterUsageRecord> records = new ArrayList<WaterUsageRecord>();

    // Default Constructor
    public Household() {
    }

    // Getter for list of household water fixtures
    public ArrayList<WaterFixture> getFixtureArrayList() {
        return fixtures;
    }

    // Getter for list of household water usage records
    public ArrayList<WaterUsageRecord> getRecordArrayList() {
        return records;
    }

    // Add fixture object to arraylist
    public void addFixture(WaterFixture fixture) {
        fixtures.add(fixture);
    }

    // Add WaterUsageRecord object to arraylist
    // amount is based on each water fixture, if int prb need to truncate or handle
    // coversion
    public void recordUsage(WaterFixture fixture, LocalDate date, double amount) {
        // Rejects negative usage amounts
        if (amount <= 0) {
            throw new IllegalArgumentException("Usage must be greater than zero.");
        }
        // Checks if the fixture uses whole integers, if yes, reject any non-whole
        // number input
        if (fixture.requiresWholeNumber() && amount != Math.floor(amount)) {
            throw new IllegalArgumentException(fixture.getName() + " usage must be a whole number.");
        }
        // Checks if the input date is in the same month, if not throw an exception
        if (date.getMonth() != LocalDate.now().getMonth() || date.getYear() != LocalDate.now().getYear()) {
            throw new IllegalArgumentException("Date must be in the current month and year.");
        }

        WaterUsageRecord record = new WaterUsageRecord(fixture, date, fixture.calculateWaterUsage(amount));
        records.add(record);
        // sort records based on date
        records.sort(Comparator.comparing(WaterUsageRecord::getDate));
    }

    public void displayRecords() {
        System.out.println("=================================================");
        System.out.println("============== Water Usage Records ==============");
        System.out.println("=================================================");

        System.out.println("   Date    ||       Fixture      ||   Usage (L)   ");
        // Use for loop to iterate over each index in the recordList arraylist, where each index contains a WaterUsageRecord Object
        for (WaterUsageRecord record : records) {
            // Use ArrayList utilty method to obtain the WaterUsageRecord ObjecT
            // WaterUsageRecord record = records.get(i);
            // Use date getter of WaterUsageRecord Object
            // Use fixture object getter of WaterUsageRecord Object. then use name getter of fixture object
            // Use litres getter of WaterUsageRecord Object.
            System.out.printf("%-10s || %-18s || %-10.2f \n", record.getDate(), record.getFixture().getName(),record.getLitres());
        }
        System.out.println("=================================================");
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

        System.out.println("===== Monthly Water Report =====");
        // Sums total volume for each fixture respectively 
        // Doesn't store the data calculated as Arraylist stores the fixtures and records and can be retrieved anytime
        for (WaterFixture fixture : fixtures) {
            double fixtureUsage = 0;
            for (WaterUsageRecord record : records) {
                if (record.getFixture() == fixture) {
                    fixtureUsage += record.getLitres();
                }
            }
            System.out.printf("%-17s: %,7.1f L \n", fixture.getName(), fixtureUsage);
        }

        System.out.println("-------------------------------");
        if (records.isEmpty()) {
            System.out.println("No usage recorded yet.");
        } else {
            double total = getTotalWaterUsage();
            System.out.printf("%-17s: %,7.1f L \n", "Total", total);
            System.out.printf("%-17s: %,7.1f L \n", "Daily Average", getDailyAverage());
            System.out.printf("%-17s: RM %.2f \n", "Estimated Cost", getEstimatedCost());
            WaterFixture highest = getHighestUseFixture();
            if (highest != null) {
                System.out.printf("%-17s: %s (%.1f%%) \n", "Highest User", highest.getName(), getWaterUsagePerFixture(highest) / total * 100);

                // Why instanceof here
                if (highest instanceof ShowerFixture) {
                    double saved = highest.getWaterUsage() * 2 * 30;
                    System.out.printf("Reducing shower time by 2 minutes could save about %,.0f L per month.\n", saved);
                    System.out.println("Tip: " + highest.savingTips());
                } else {
                    System.out.println("Tip: " + highest.savingTips());
                }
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

    // Number of days covered by the records
    // weird long here
    public long getNumberOfDaysRecorded() {
        if (records.isEmpty()) {
            return 0;
        }
        // records are sorted by date in recordUsage(), so first = FirstRecord, last = LastRecord
        LocalDate FirstRecord = records.get(0).getDate();
        LocalDate LastRecord = records.get(records.size() - 1).getDate();

        // haoyan didnt explain whats this
        return ChronoUnit.DAYS.between(FirstRecord, LastRecord) + 1;
    }

    // Total usage divided by the number of days covered by the records (L/day)
    public double getDailyAverage() {
        long days = getNumberOfDaysRecorded();
        if (days == 0) {
            return 0;
        }
        return getTotalWaterUsage() / days;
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
    // what even is tree map, this is commented out because i think it's either too complex to be genuin or out of scope entirely
    // public double getEstimatedCost() {
    //     Map<YearMonth, Double> litresPerMonth = new TreeMap<YearMonth, Double>();
    //     for (WaterUsageRecord record : records) {
    //         YearMonth month = YearMonth.from(record.getDate());
    //         litresPerMonth.merge(month, record.getLitres(), Double::sum);
    //     }

    //     double totalCost = 0;
    //     for (double litres : litresPerMonth.values()) {
    //         totalCost += calculateMonthlyBill(litres);
    //     }
    //     return totalCost;
    // }

    // Fixture with the highest total usage, null if there are no fixtures or no usage recorded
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
}