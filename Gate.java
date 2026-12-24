import java.util.ArrayList;

public class Gate {
    private ArrayList<Vehicle> waiting = new ArrayList<>();
    private ArrayList<Vehicle> rejected = new ArrayList<>();

    public void add(Vehicle v) {
        v.setStatus("WAITING");
        waiting.add(v);
    }



    public void remove(Vehicle v) {
        waiting.remove(v);
    }



    
    public void reject(Vehicle v, String reason) {
        waiting.remove(v);
        v.setStatus("REJECTED");
        v.setRejectReason(reason);
        rejected.add(v);
    }

    public ArrayList<Vehicle> getWaiting() { return waiting; }
    public ArrayList<Vehicle> getRejected() { return rejected; }
}
