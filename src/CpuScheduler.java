import java.util.List;


public interface CpuScheduler {

    CpuResult schedule(List<CpuProcess> processes, int idleTime);

    
    String getName();

  
    boolean usesPriority();
}
