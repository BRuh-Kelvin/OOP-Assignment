package MainNew;

public class ToiletFixture extends WaterFixture {
    // Constructor, WaterFixture object creation with name, water usage each flush
    public ToiletFixture(String givenName, double givenWUEF) {
        super(givenName, givenWUEF); // Pass value to the constructor in WaterFixture
    }

    // Default Constructor, WaterFixture object creation with ("Unknown", 1.0)
    public ToiletFixture() {
        super("Unknown", 1.0); // Pass value to the constructor in WaterFixture
    }

    // Polymorphic Method Overriding
    // Whole number requirement for calculateWaterUsage method
    @Override 
    public double calculateWaterUsage(double flushes) {
        if (flushes != Math.floor(flushes )) {
            throw new IllegalArgumentException(getName() + " usage must be a whole number.");
        }
        return super.calculateWaterUsage(flushes);
    };

    // Saving tips
    @Override
    public String savingTips() {
        return "Flush only when necessary and dispose of tissues in the bin to prevent clogging, which then requires more flushes.";
    }


    // Get the unit of water usage
    @Override
    public String getUnit() {
        return "L/flush";
    }

    // Get the unit of amount
    @Override
    public String getAmountLabel() {
        return "flush";
    }

    // Get the water fixture subclass type of Toilet
    @Override 
    public String getTypeName() { 
        return "Toilet"; 
    }

}