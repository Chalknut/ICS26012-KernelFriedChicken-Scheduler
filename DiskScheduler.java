public interface DiskScheduler {

    DiskResult schedule(int[] requests, int head, int diskSize, boolean movingUp);

    /** Name shown in the window title */
    String getName();
}
