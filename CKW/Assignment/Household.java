// package CKW.Assignment;

// import java.time.LocalDate;
// import java.time.temporal.ChronoUnit;
// import java.util.ArrayList;
// import java.util.Collections;
// import java.util.Comparator;
// import java.util.List;

// public class Household {
//     // Air Selangor domestic tariff (effective 1 Sept 2025), billed per cubic metre
//     // (1 m3 = 1000 L)
//     private static final double D1 = 20; // 0 - 20 m3
//     private static final double D2 = 35; // 21 - 35 m3
//     private static final double D1_rate = 0.65; // RM per m3 for 0 - 20 m3
//     private static final double D2_rate = 1.62; // RM per m3 for 21 - 35 m3
//     private static final double D3_rate = 3.51; // RM per m3 for above 35 m3
//     private static final double minimum = 6.50; // RM minimum monthly bill

//     // Create array lists for WaterFixture objects
//     private ArrayList<WaterFixture> fixtures = new ArrayList<WaterFixture>();

//     // Create array lists for WaterUsageRecord objects
//     // format records[ WaterUsageRecord obj1(WaterFixture obj, LocalDate obj, double litres),Record2(WaterFixture obj, LocalDate obj, double litres) ]
//     // format WaterFixture obj( String givenName, double givenWFR from subclass)
//     private ArrayList<WaterUsageRecord> records = new ArrayList<WaterUsageRecord>();

//     // Default Constructor
//     public Household() {
//     }

//     // Getter to return unmodifialble list of household water fixtures
//     public List<WaterFixture> getFixtureArrayList() {
//         return Collections.unmodifiableList(fixtures);
//     }

//     // Getter to return unmodifialble list of household water usage records
//     public List<WaterUsageRecord> getRecordArrayList() {
//         return Collections.unmodifiableList(records);
//     }

//         // Getters
//     // // Getter to return unmodifialble list of household water fixtures
//     // public List<WaterFixture> getFixtureArrayList() {
//     //     return Collections.unmodifiableList(fixtures);
//     // }

//     // // Getter to return unmodifialble list of household water usage records
//     // public List<WaterUsageRecord> getRecordArrayList() {
//     //     return Collections.unmodifiableList(records);
//     // }

//     // Method to identify a fixture in the array list with name
//     public WaterFixture findFixture(String name) {
//     for (WaterFixture fixture : fixtures)
//         // If fixture of name currently exists, return the existing fixture object
//         if (fixture.getName().equalsIgnoreCase(name)) {
//             return fixture;
//         }
//     // If fixture of name currently does not exist, return the null value
//     return null;
//     }

//     // Getter for fixture object from fixture ArrayList with index
//     public WaterFixture getFixtureFromArrayList(int index){
//         // Throw an exception if the input index is out of range from the fixture ArrayList
//         if (index < 0 || index > fixtures.size()){
//             throw new IllegalArgumentException("No fixture at that position.");
//         }
//         // Returns the selected fixture object
//         return fixtures.get(index);
//     }

//     // Getter for count of objects from fixture ArrayList
//     public int getFixtureCount() {
//         return fixtures.size();
//     }

//     // Add fixture object to fixture arraylist
//     public void addFixture(WaterFixture fixture) {
//         // Checks if there is already a fixture with the same name, if yes, throw exception
//         if (findFixture(fixture.getName()) != null){
//             throw new IllegalArgumentException("A fixture named " + fixture.getName() + " already exists.");
//         }
//         // if the fixture does not exist yet,  add the fixture to the ArrayList 
//         fixtures.add(fixture);
//     }

//     // Remove records of fixture object in record ArrayList then removes fixture object from fixture arraylist
//     public void removeFixtureAndRecords(WaterFixture fixture) {
//         for (WaterUsageRecord record : records){
//             if(fixture.getName() == record.getFixture().getName()){
//                 records.remove(record);
//             }   
//         }
//         fixtures.remove(fixture);
//     }

//     public void renameFixture(WaterFixture fixture, String newName) {
//         fixture.validateName(newName);
//         // Checks if the selected fixture actually exists, and if the new name is the same as the old name ignoring Case 
//         if (findFixture(newName)!= null && findFixture(newName) == fixture){
//             throw new IllegalArgumentException("A fixture named \"" + newName + "\" already exists.");
//         }
//         fixture.setName(newName.trim());
//     }

//     public void updateRecordAmount(WaterUsageRecord record, double amount) {
//         record.setLitres(record.getFixture().calculateWaterUsage(amount));
//     }

//     public void removeRecord(WaterUsageRecord record) { 
//         records.remove(record); 
//     }

//     public List<WaterFixture> getFixturesRankedByUsage() {
//         ArrayList<WaterFixture> ranked = new ArrayList<WaterFixture>(fixtures);
//         for (int i = 0; i < ranked.size() - 1; i++) {
//             int maxIndex = i;
//             for (int j = i + 1; j < ranked.size(); j++) {
//                 if (household.getWaterUsagePerFixture(ranked.get(j)) > household
//                         .getWaterUsagePerFixture(ranked.get(maxIndex))) {
//                     maxIndex = j;
//                 }
//             }
//             WaterFixture temp = ranked.get(i);
//             ranked.set(i, ranked.get(maxIndex));
//             ranked.set(maxIndex, temp);
//         }
//     return ranked;
// }



//     // Add WaterUsageRecord object to arraylist
//     // amount is based on each water fixture, if int prb need to truncate or handle
//     // coversion
//     public void recordUsage(WaterFixture fixture, LocalDate date, double amount) {
//         // Checks if the fixture uses whole integers, if yes, reject any non-whole number input
//         if (fixture.requiresWholeNumber() && amount != Math.floor(amount)) {
//             throw new IllegalArgumentException(fixture.getName() + " usage must be a whole number.");
//         }
//         // Checks if the input date is in the same month, if not throw an exception
//         if (date.getMonth() != LocalDate.now().getMonth() || date.getYear() != LocalDate.now().getYear()) {
//             throw new IllegalArgumentException("Date must be in the current month and year.");
//         }

//         WaterUsageRecord record = new WaterUsageRecord(fixture, date, fixture.calculateWaterUsage(amount));
//         records.add(record);
//         // sort records based on date, dont know if we need this
//         //records.sort(Comparator.comparing(WaterUsageRecord::getDate));

//         // insertion sort by date
//         for (int i = 0; i < records.size() - 1; i++) {
//             for (int j = i + 1; j < records.size(); j++) {
//                 WaterUsageRecord first = records.get(i);
//                 WaterUsageRecord second = records.get(j);

//                 if (first.getDate().compareTo(second.getDate()) > 0) {
//                     records.set(i, second);
//                     records.set(j, first);
//                 }
//             }
//         }
//     }

//     public void displayRecords() {
//         System.out.println("=================================================");
//         System.out.println("============== Water Usage Records ==============");
//         System.out.println("=================================================");

//         System.out.println("   Date    ||       Fixture      ||   Usage (L)   ");
//         // Use for loop to iterate over each index in the recordList arraylist, where each index contains a WaterUsageRecord Object
//         for (WaterUsageRecord record : records) {
//             // Use ArrayList utilty method to obtain the WaterUsageRecord ObjecT
//             // WaterUsageRecord record = records.get(i);
//             // Use date getter of WaterUsageRecord Object
//             // Use fixture object getter of WaterUsageRecord Object. then use name getter of fixture object
//             // Use litres getter of WaterUsageRecord Object.
//             System.out.printf("%-10s || %-18s || %-10.2f \n", record.getDate(), record.getFixture().getName(),record.getLitres());
//         }
//         System.out.println("=================================================");
//         System.out.println("");
//     }

//     // possible need to extract flow rate here as well
//     public void displayFixtures() {
//         System.out.println("");
//         System.out.println("===== All Fixtures =====");
//         // Use for loop to iterate over each index in the fixtureArrayList, where each
//         // index contains a WaterFixture Object
//         for (int i = 0; i < fixtures.size(); i++) {
//             // Use ArrayList utilty method to obtain the WaterFixture Object
//             WaterFixture fixture = fixtures.get(i);
//             // Use name getter of WaterFixture Object
//             System.out.printf("Fixture %d: %s  \n", i + 1, fixture.getName());
//         }
//         System.out.println("");
//     }

//     // Create monthly summary
//     public void waterUsageReport() {

//         System.out.println("===== Monthly Water Report =====");
//         // Sums total volume for each fixture respectively 
//         // Doesn't store the data calculated as Arraylist stores the fixtures and records and can be retrieved anytime
//         for (WaterFixture fixture : fixtures) {
//             double fixtureUsage = 0;
//             for (WaterUsageRecord record : records) {
//                 if (record.getFixture() == fixture) {
//                     fixtureUsage += record.getLitres();
//                 }
//             }
//             System.out.printf("%-17s: %,7.1f L \n", fixture.getName(), fixtureUsage);
//         }

//         System.out.println("-------------------------------");
//         if (records.isEmpty()) {
//             System.out.println("No usage recorded yet.");
//         } else {
//             double total = getTotalWaterUsage();
//             System.out.printf("%-17s: %,7.1f L \n", "Total", total);
//             System.out.printf("%-17s: %,7.1f L \n", "Daily Average", getDailyAverage());
//             System.out.printf("%-17s: RM %.2f \n", "Estimated Cost", getEstimatedCost());
//             WaterFixture highest = getHighestUseFixture();
//             if (highest != null) {
//                 System.out.printf("%-17s: %s (%.1f%%) \n", "Highest User", highest.getName(), getWaterUsagePerFixture(highest) / total * 100);
//                 System.out.println("Tip: " + highest.savingTips());
//             }
//         }
//         System.out.println("");
//     }

//     // Total litres used by the whole household across all records
//     public double getTotalWaterUsage() {
//         double total = 0;
//         for (WaterUsageRecord record : records) {
//             total += record.getLitres();
//         }
//         return total;
//     }

//     // Number of days covered by the records
//     // weird long here
//     public long getNumberOfDaysRecorded() {
//         if (records.isEmpty()) {
//             return 0;
//         }
//         // records are sorted by date in recordUsage(), so first = FirstRecord, last = LastRecord
//         LocalDate FirstRecord = records.get(0).getDate();
//         LocalDate LastRecord = records.get(records.size() - 1).getDate();

//         // haoyan didnt explain whats this
//         return ChronoUnit.DAYS.between(FirstRecord, LastRecord) + 1;
//     }

//     // Total usage divided by the number of days covered by the records (L/day)
//     public double getDailyAverage() {
//         long days = getNumberOfDaysRecorded();
//         if (days == 0) {
//             return 0;
//         }
//         return getTotalWaterUsage() / days;
//     }

//     // Bill for ONE month of usage using the tiered tariff. Input is in litres.
//     public double calculateMonthlyBill(double litres) {
//         if (litres <= 0) {
//             return 0;
//         }
//         double m3 = litres / 1000.0;
//         double d1 = Math.min(m3, D1);
//         double d2 = Math.max(0, Math.min(m3, D2) - D1);
//         double d3 = Math.max(0, m3 - D2);

//         double bill = d1 * D1_rate + d2 * D2_rate + d3 * D3_rate;
//         return Math.max(bill, minimum);
//     }

//     // Estimated cost over all records
//     // what even is tree map, this is commented out because i think it's either too complex to be genuin or out of scope entirely
//     public double getEstimatedCost() {
//     //     Map<YearMonth, Double> litresPerMonth = new TreeMap<YearMonth, Double>();
//     //         YearMonth month = YearMonth.from(record.getDate());
//     //         litresPerMonth.merge(month, record.getLitres(), Double::sum);
//     //     }

//         double totalLitres = 0;
//         for (WaterUsageRecord record : records) {
//                 totalLitres += record.getLitres();
//             }
//             return calculateMonthlyBill(totalLitres);
//     }

//     // Fixture with the highest total usage, null if there are no fixtures or no usage recorded
//     // Classic linear search
//     public WaterFixture getHighestUseFixture() {
//         WaterFixture highest = null;
//         double highestUsage = 0;
//         for (WaterFixture fixture : fixtures) {
//             double usage = getWaterUsagePerFixture(fixture);
//             if (usage > highestUsage) {
//                 highestUsage = usage;
//                 highest = fixture;
//             }
//         }
//         return highest;
//     }

//     // Used in Highest Usage to compare between fixtures
//     public double getWaterUsagePerFixture(WaterFixture fixture) {
//         double fixtureUsage = 0;
//         for (WaterUsageRecord record : records) {
//             if (record.getFixture() == fixture) {
//                 fixtureUsage += record.getLitres();
//             }
//         }
//         return fixtureUsage;
//     }

//     public void checkUniqueName(String name, WaterFixture givenName){
        
//     }
// }