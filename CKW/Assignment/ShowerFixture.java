// package CKW.Assignment;

// public class ShowerFixture extends WaterFixture {
//     // Constructor, WaterFixture object creation with name, water flow rate
//     public ShowerFixture(String givenName, double givenWFR) {
//         super(givenName, givenWFR); // Pass value to the constructor in WaterFixture
//     }

//     // Default Constructor, WaterFixture object creation with ("Unknwon", 0.0)
//     public ShowerFixture() {
//         super("Unknown", 0.0); // Pass value to the constructor in WaterFixture
//     }

//     // Whole number requirement for calculateWaterUsage method
//     @Override
//     public boolean requiresWholeNumber() {
//         return false;
//     }

//     // Saving tips
//     @Override
//     public String savingTips() {
//         return "Cut shower time by 2 minutes to save about " + (getWaterUsageRate() * 2 * 30) + " L per month. ";    
//     }

//     @Override
//     // Get the unit of water usage
//     public String getUnit() {
//         return "L/min";
//     }

//     // Get the unit of amount
//     @Override 
//     public String getAmountLabel() {
//         return "min";
//     }

//     // Get the water fixture subclass type of Shower
//     @Override 
//     public String getTypeName() { 
//         return "Shower"; 
//     }


// }