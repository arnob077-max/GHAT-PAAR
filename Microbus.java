public class Microbus extends Vehicle {
    public Microbus(String plate, String driver, boolean licenseValid) {
        super(plate, driver, licenseValid);
    }
    public String getType() { return "Microbus"; }
    public double getWeight() { return 2500; }
    public int getToll() { return 250; }
}
