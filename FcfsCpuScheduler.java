import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FcfsCpuScheduler implements CpuScheduler {
  @Override
    public String getName() 
    {
        return "FCFS";
    }

    @Override
    public boolean usesPriority() 
    {
        return false;
    }

    @Override
    public CpuResult schedule(List<CpuProcess> input, int idleTime) 
    {
        int n = input.size();
        int pid[] = new int[n];   // process ids
        int ar[] = new int[n];    // arrival times
        int bt[] = new int[n];    // burst times
        int ct[] = new int[n];    // completion times
        int temp;

        for (int i = 0; i < n; i++) {
            pid[i] = input.get(i).pid;
            ar[i] = input.get(i).arrival;
            bt[i] = input.get(i).burst;
        }

        // bubble sort
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n - (i + 1); j++) {
                if (ar[j] > ar[j + 1]) {
                    temp = ar[j];
                    ar[j] = ar[j + 1];
                    ar[j + 1] = temp;
                    temp = bt[j];
                    bt[j] = bt[j + 1];
                    bt[j + 1] = temp;
                    temp = pid[j];
                    pid[j] = pid[j + 1];
                    pid[j + 1] = temp;
                }
            }
        }

        // finding completion times
   
        for (int i = 0; i < n; i++) 
        {
            if (i == 0) 
            {
                ct[i] = ar[i] + bt[i];
            } else {
                int readyAt = ct[i - 1] + idleTime;
                if (ar[i] > readyAt) 
                {
                    ct[i] = ar[i] + bt[i];       
                } else 
                {
            
                    ct[i] = readyAt + bt[i];
                }
            }
        }

        // Pack the answer for the screen
        List<CpuProcess> list = new ArrayList<>();
        CpuResult result = new CpuResult(list);
        int previousEnd = 0;
        for (int i = 0; i < n; i++) 
        {
            int start = ct[i] - bt[i];
            if (start > previousEnd) 
            {
                result.addSegment(CpuResult.IDLE, previousEnd, start);
            }
            result.addSegment(pid[i], start, ct[i]);
            previousEnd = ct[i];

            CpuProcess p = new CpuProcess(pid[i], ar[i], bt[i], 0);
            p.completion = ct[i];
            list.add(p);
        }
        list.sort(Comparator.comparingInt((CpuProcess p) -> p.pid));   
        return result;
    }
    
}
