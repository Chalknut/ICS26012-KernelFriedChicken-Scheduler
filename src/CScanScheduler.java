import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class CScanScheduler implements DiskScheduler {

    @Override
    public String getName() {
        return "C-SCAN";
    }

    @Override
    public DiskResult schedule(int[] requests, int head, int diskSize, boolean movingUp) {

        int[] sorted = requests.clone();
        Arrays.sort(sorted);

      
        List<Integer> sweep = new ArrayList<>();
        List<Integer> wrapped = new ArrayList<>();

        if (movingUp) {
           
            for (int r : sorted) {
                if (r >= head) sweep.add(r); else wrapped.add(r);
            }
        } else {
           
            for (int i = sorted.length - 1; i >= 0; i--) {
                int r = sorted[i];
                if (r <= head) sweep.add(r); else wrapped.add(r);
            }
        }

        int end = movingUp ? diskSize - 1 : 0;
        int opposite = movingUp ? 0 : diskSize - 1;

        DiskResult result = new DiskResult(head);
        int current = head;

        for (int r : sweep) {
            result.moveTo(r);
            current = r;
        }

        if (current != end) {
            result.moveTo(end);       
        }
        if (!wrapped.isEmpty()) {
            result.jumpTo(opposite);             
            for (int r : wrapped) {
                result.moveTo(r);
            }
        }
        return result;
    }
}
