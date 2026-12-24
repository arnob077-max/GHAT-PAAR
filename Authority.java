





public class Authority {

    public String board(Vehicle v, Gate gate, Ferry ferry, int zone) {
        if (!ferry.canCarry(v)) {
            return "NOT BOARDED: " + v.getPlate() + " - ferry weight limit exceeded.";
        }
        if (!ferry.canPlace(v, zone)) {
            return "NOT BOARDED: " + v.getPlate() + " - zone " + zone + " is too heavy (max "
                    + (int) Ferry.ZONE_LIMIT + " kg per zone).";
        }
        v.setZone(zone);
        ferry.add(v);
        gate.remove(v);
        v.setStatus("BOARDED");
        return "BOARDED: " + v.getType() + " " + v.getPlate()
                + " in zone " + zone + " (toll " + v.getToll() + " Tk)";
    }

    public void reject(Vehicle v, Gate gate, String reason) {
        gate.reject(v, reason);
    }
}