import java.util.List;

public interface CpuScheduler {

    CpuResult schedule(List<CpuProcess> processes, int idleTime);

    //Name shown in the window title 
    String getName();

    //only true if the algo uses it 
    boolean usesPriority();
}
