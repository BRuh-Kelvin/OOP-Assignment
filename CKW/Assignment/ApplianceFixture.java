// package CKW.Assignment;

// public class ApplianceFixture extends WaterFixture {
//     // Constructor, WaterFixture object creation with name, water flow rate
//     public ApplianceFixture(String givenName, double givenWFR) {
//         super(givenName, givenWFR); // Pass value to the constructor in WaterFixture
//     }

//     // Constructor, WaterFixture object creation with ("Unknown", 0.0)
//     public ApplianceFixture() {
//         super("Unknown", 0.0); // Pass value to the constructor in WaterFixture
//     }

//     // Whole number requirement for calculateWaterUsage method
//     @Override
//     public boolean requiresWholeNumber() {
//         return true;
//     }

//     // Saving tips
//     @Override
//     public String savingTips() {
//         return "Avoid running appliances with small loads and select an eco-friendly setting.";
//     }

//     // Get the unit of water usage
//     @Override 
//     public String getUnit() {
//         return "L/cycle";
//     }

//     @Override 
//     // Get the unit of amount
//     public String getAmountLabel() {
//         return "cycle";
//     }

//     // Get the water fixture subclass type of Appliance
//     @Override 
//     public String getTypeName() { 
//         return "Appliance"; 
//     }

// }