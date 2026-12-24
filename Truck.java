public class Truck extends Vehicle {
    public Truck(String plate, String driver, boolean licenseValid) {
        super(plate, driver, licenseValid);
    }
    public String getType() { return "Truck"; }
    public double getWeight() { return 15000; }
    public int getToll() { return 900; }
}
