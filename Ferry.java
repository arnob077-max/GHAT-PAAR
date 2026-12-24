import java.util.ArrayList;

public class Ferry {
    
    public static final double ZONE_LIMIT = 15000;  
    private static final double SAFE_LIMIT = 10;     
    private static final double WARNING_LIMIT = 20;  

    private double maxWeight;
    private double currentWeight = 0;
    private int totalToll = 0;
    private double[] zoneWeight = new double[9];
    private ArrayList<Vehicle> vehicles = new ArrayList<>();




    public Ferry(double maxWeight) { this.maxWeight = maxWeight; }

    public boolean canCarry(Vehicle v) {
        return currentWeight + v.getWeight() <= maxWeight;
    }





    public boolean hasPlate(String plate) {
        for (Vehicle v : vehicles) {
            if (Vehicle.normalize(v.getPlate()).equals(Vehicle.normalize(plate))) return true;
        }
        return false;
    }





    public boolean canPlace(Vehicle v, int zone) {
        return zoneWeight[zone - 1] + v.getWeight() <= ZONE_LIMIT;
    }

    public double getZoneWeight(int zone) { return zoneWeight[zone - 1]; }

    private int column(int index) { return index % 3 - 1; }
    private int row(int index) { return index / 3 - 1; }




    private double sideMoment() {
        double s = 0;
        for (int i = 0; i < 9; i++) s += column(i) * zoneWeight[i];
        return s;
    }

    private double lengthMoment() {
        double s = 0;
        for (int i = 0; i < 9; i++) s += row(i) * zoneWeight[i];
        return s;
    }



    public double getSideImbalance() { return sideMoment() * 100 / maxWeight; }

    public double getLengthImbalance() { return lengthMoment() * 100 / maxWeight; }



    
    public String getRiskLevel() {
        double worst = Math.max(Math.abs(getSideImbalance()), Math.abs(getLengthImbalance()));
        if (worst <= SAFE_LIMIT) return "SAFE";
        if (worst <= WARNING_LIMIT) return "WARNING";
        return "RISK";
    }


    
    public String getBalanceMessage() {
        if (vehicles.isEmpty()) return "SAFE: the ferry is empty";
        double side = getSideImbalance();
        double len = getLengthImbalance();
        String lean = "";
        if (Math.abs(side) > 5) lean += (side < 0 ? "LEFT " : "RIGHT ") + (int) Math.abs(side) + "%  ";
        if (Math.abs(len) > 5)  lean += (len < 0 ? "FRONT " : "BACK ") + (int) Math.abs(len) + "%";
        if (lean.isEmpty()) return getRiskLevel() + ": the ferry is balanced";
        return getRiskLevel() + ": leaning " + lean.trim();
    }


    public void add(Vehicle v) {
        vehicles.add(v);
        currentWeight += v.getWeight();
        totalToll += v.getToll();
        zoneWeight[v.getZone() - 1] += v.getWeight();
    }

    public void remove(Vehicle v) {
        if (vehicles.remove(v)) {
            currentWeight -= v.getWeight();
            totalToll -= v.getToll();
            zoneWeight[v.getZone() - 1] -= v.getWeight();
        }
    }

    public void reset() {
        vehicles.clear();
        currentWeight = 0;
        totalToll = 0;
        zoneWeight = new double[9];
    }

    public ArrayList<Vehicle> getVehicles() { return vehicles; }
    public double getMaxWeight() { return maxWeight; }
    public double getCurrentWeight() { return currentWeight; }
    public int getTotalToll() { return totalToll; }
    public int getVehicleCount() { return vehicles.size(); }
}