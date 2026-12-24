public class Motorcycle extends Vehicle {
    public Motorcycle(String plate, String driver, boolean licenseValid) {
        super(plate, driver, licenseValid);
    }
    public String getType() { return "Motorcycle"; }
    public double getWeight() { return 150; }
    public int getToll() { return 30; }
}
