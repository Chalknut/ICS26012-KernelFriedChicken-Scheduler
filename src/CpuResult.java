import java.util.ArrayList;
import java.util.List;

public class CpuResult {

    public static final int IDLE = -1;  

    List<CpuProcess> processes;                   
    List<int[]> gantt = new ArrayList<>();        

    public CpuResult(List<CpuProcess> processes) {
        this.processes = processes;
    }

   //adds gantt
    public void addSegment(int pid, int start, int end) {
        if (!gantt.isEmpty()) {
            int[] last = gantt.get(gantt.size() - 1);
            if (last[0] == pid && last[2] == start) {
                last[2] = end;
                return;
            }
        }
        gantt.add(new int[] { pid, start, end });
    }

    public double avgCompletion() {
        double sum = 0;
        for (CpuProcess p : processes) sum += p.completion;
        return sum / processes.size();
    }

    public double avgTurnaround() {
        double sum = 0;
        for (CpuProcess p : processes) sum += p.turnaround();
        return sum / processes.size();
    }

    public double avgWaiting() {
        double sum = 0;
        for (CpuProcess p : processes) sum += p.waiting();
        return sum / processes.size();
    }
}
