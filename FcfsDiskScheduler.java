public class FcfsDiskScheduler implements DiskScheduler {

    @Override
    public String getName() {
        return "FCFS";
    }

    @Override
    public DiskResult schedule(int[] requests, int head, int diskSize, boolean movingUp) {
        DiskResult result = new DiskResult(head);

        
        for (int i = 0; i < requests.length; i++) {
            result.moveTo(requests[i]);
        }
        return result;
    }
}
