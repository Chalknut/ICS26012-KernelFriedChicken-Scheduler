import java.util.ArrayList;
import java.util.List;


public class DiskResult {

    List<Integer> path = new ArrayList<>();     
    int totalMovement = 0;
    int jumpMovement = 0;                       

    public DiskResult(int head) {
        path.add(head);
    }

 
    public void moveTo(int cylinder) {
        int last = path.get(path.size() - 1);
        totalMovement += Math.abs(cylinder - last);
        path.add(cylinder);
    }

   
    public void jumpTo(int cylinder) {
        int last = path.get(path.size() - 1);
        jumpMovement += Math.abs(cylinder - last);
        moveTo(cylinder);
    }
}
