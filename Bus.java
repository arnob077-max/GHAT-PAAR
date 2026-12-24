





public class Bus extends Vehicle {
    public Bus(String plate, String driver, boolean licenseValid) {
        super(plate, driver, licenseValid);
    }
    public String getType() { return "Bus"; }
    public double getWeight() { return 10000; }
    public int getToll() { return 600; }
}
