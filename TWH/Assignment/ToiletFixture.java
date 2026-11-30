package TWH.Assignment;

public class ToiletFixture extends WaterFixture {
    // Constructor, WaterFixture object creation with name, water usage each flush
    public ToiletFixture(String givenName, double givenWUEF) {
        super(givenName, givenWUEF); // Pass value to the constructor in WaterFixture
    }

    // Default Constructor, WaterFixture object creation with ("Unknown", 0.0)
    public ToiletFixture() {
        super("Unknown", 0.0); // Pass value to the constructor in WaterFixture
    }

    // Whole number requirement for calculateWaterUsage method
    @Override
    public boolean requiresWholeNumber() {
        return true;
    }

    // Saving tips
    @Override
    public void savingTips() {
        System.out.println(
                "Toilet fixture has exceeded the threshold. Flush only when necessary and dispose of tissues in the bin prevent clogging, which may require more flushes.");
    }

    // Get the unit of water usage
    public String getUnit() {
        return "L/flush";
    }

    // Get the unit of amount
    public String getAmountLabel() {
        return "flush";
    }
}