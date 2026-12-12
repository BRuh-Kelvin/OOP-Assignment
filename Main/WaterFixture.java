package MainNew;

public abstract class WaterFixture {
    // Attributes in WaterFixture
    private String name;
    private double waterUsageRate;

    // Constructor, WaterFixture object creation with name and usage rate
    public WaterFixture(String givenName, double givenWaterUsageRate) {
        setName(givenName);
        setWaterUsageRate(givenWaterUsageRate);
    }

    // Object's method of getting water usage rate
    public double getWaterUsageRate() {
        return waterUsageRate;
    }

    // Object's method of setting water usage rate
    public void setWaterUsageRate(double givenWaterUsageRate) {
        if (givenWaterUsageRate <= 0) {
            throw new IllegalArgumentException("Water usage rate cannot be negative or zero");
        } else {
            waterUsageRate = givenWaterUsageRate;
        }
    }

    // Object's method of getting a name
    public String getName() {
        return name;
    }

    // Object's method of setting a name
    public void setName(String enteredName) {
        validateName(enteredName);
        name = enteredName.trim();
    }

    // Validation method to check for valid names
    public void validateName(String enteredName) {
        if (enteredName == null || enteredName.isBlank()) {
            throw new IllegalArgumentException("Fixture name cannot be empty.");
        }
    }

    // Override methods (Polymorphism)
    public double calculateWaterUsage(double amount){
        if (amount <= 0) {
            throw new IllegalArgumentException("Usage must be a positive and non-zero number.");
        }
        return waterUsageRate * amount;
    }

    // Saving tips
    public abstract String savingTips();

    // Get the unit of water usage
    public abstract String getUnit();

    // Get the unit of amount
    public abstract String getAmountLabel();

    // Get the water fixture subclass type (i.e. Shower, Toilet, Appliance)
    public abstract String getTypeName();
}