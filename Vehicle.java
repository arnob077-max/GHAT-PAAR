public abstract class Vehicle {
    private String plate;
    private String driver;
    private boolean licenseValid;
    private int zone = 0;

    private String status = "NEW";       
    private String rejectReason = "";

    public Vehicle(String plate, String driver, boolean licenseValid) {
        this.plate = plate;
        this.driver = driver;
        this.licenseValid = licenseValid;
    }

    

    public String getPlate() { return plate; }
    public String getDriver() { return driver; }
    public boolean isLicenseValid() { return licenseValid; }
    public int getZone() { return zone; }
    public void setZone(int zone) { this.zone = zone; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String reason) { rejectReason = reason; }



    public static String normalize(String plate) {
        return plate.replaceAll("[ -]", "").toUpperCase();
    }

    public abstract String getType();
    public abstract double getWeight();
    public abstract int getToll();
}
