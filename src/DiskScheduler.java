/**
 * The rules every disk algorithm follows.
 * A disk algorithm class says "implements DiskScheduler" so that DiskWindow
 * (the one shared screen) can run it.
 */
public interface DiskScheduler {

    /**
     * @param requests  the request queue (cylinder numbers, duplicates allowed)
     * @param head      starting head position
     * @param diskSize  number of cylinders (they run from 0 to diskSize - 1)
     * @param movingUp  true = head starts moving toward higher cylinders
     */
    DiskResult schedule(int[] requests, int head, int diskSize, boolean movingUp);

    /** Name shown in the window title, for example "C-SCAN". */
    String getName();
}
