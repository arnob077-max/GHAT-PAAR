public class Car extends Vehicle {
    public Car(String plate, String driver, boolean licenseValid) {
        super(plate, driver, licenseValid);
    }
    public String getType() { return "Private Car"; }
    public double getWeight() { return 1500; }
    public int getToll() { return 150; }
}
