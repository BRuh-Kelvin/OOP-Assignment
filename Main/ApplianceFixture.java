package MainNew;

public class ApplianceFixture extends WaterFixture {
    // Constructor, WaterFixture object creation with name, water flow rate
    public ApplianceFixture(String givenName, double givenWFR) {
        super(givenName, givenWFR); // Pass value to the constructor in WaterFixture
    }

    // Default constructor, WaterFixture object creation with ("Unknown", 1.0)
    public ApplianceFixture() {
        super("Unknown", 1.0); // Pass value to the constructor in WaterFixture
    }

    // Polymorphic Method Overriding
    // Whole number requirement for calculateWaterUsage method
    @Override
    public double calculateWaterUsage(double cycles) {
        if (cycles != Math.floor(cycles)) {
            throw new IllegalArgumentException(getName() + " usage must be a whole number.");
        }   
        return super.calculateWaterUsage(cycles);
    };

    // Saving tips
    @Override
    public String savingTips() {
        return "Avoid running appliances with small loads and select an eco-friendly setting.";
    }

    // Get the unit of water usage
    @Override
    public String getUnit() {
        return "L/cycle";
    }

    // Get the unit of amount
    @Override
    public String getAmountLabel() {
        return "cycle";
    }

    // Get the water fixture subclass type of Appliance
    @Override
    public String getTypeName() {
        return "Appliance";
    }
}