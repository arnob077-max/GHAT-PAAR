public class CNG extends Vehicle {
    public CNG(String plate, String driver, boolean licenseValid) {
        super(plate, driver, licenseValid);
    }
    public String getType() { return "CNG Auto-rickshaw"; }
    public double getWeight() { return 600; }
    public int getToll() { return 60; }
}
