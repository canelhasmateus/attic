import one.profiler.AsyncProfiler;

import java.io.IOException;
import java.util.Random;

public class Main {

    public static void main(String[] args) throws IOException {
        final var profiler = AsyncProfiler.getInstance();
        final var status = profiler.execute("status");
        final var agent = status.contains("Profiling is running");
        if (!agent) {
            profiler.execute("start,jfr,event=wall,interval=10ms,alloc=512k,cstack=no,file=main-java.jfr");
        }

        final var cpu = cpuBound();
        final var io = ioBound();
        System.out.println(cpu + io);

        if (!agent) {
            profiler.execute("stop");
        }
    }

    private static int ioBound() {
        try {
            Thread.sleep(2000);
            return new Random().nextInt();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private static int cpuBound() {
        var res = 0;
        for (int i = 0; i < 2000000; i++) {
            res += i + (i * res) + new Object().hashCode();
        }
        return res;
    }
}