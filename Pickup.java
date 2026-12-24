public class Pickup extends Vehicle {
    public Pickup(String plate, String driver, boolean licenseValid) {
        super(plate, driver, licenseValid);
    }
    public String getType() { return "Pickup"; }
    public double getWeight() { return 3500; }
    public int getToll() { return 350; }
}
