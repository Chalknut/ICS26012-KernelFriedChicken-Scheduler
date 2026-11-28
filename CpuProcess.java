public class CpuProcess {

    int pid;
    String name;
    int arrival;
    int burst;
    int priority;         
    int completion;        // filled in by the scheduler

    public CpuProcess(int pid, String name, int arrival, int burst, int priority) {
        this.pid = pid;
        this.name = name;
        this.arrival = arrival;
        this.burst = burst;
        this.priority = priority;
    }

    public int turnaround() { return completion - arrival; }  
    public int waiting()    { return turnaround() - burst; } 
}
