import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

public class SortRunner {

    @FunctionalInterface
    public interface SortTask {
        void run(int[] arr) throws InterruptedException;
    }

    public static void start(String threadName, int[] data, Window win, SortTask task) {
        win.setValues(data);

        Thread worker = new Thread(() -> {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
            long startNano = System.nanoTime();
            String startStr = LocalTime.now().format(fmt);
            AtomicLong delayNanos = new AtomicLong(0);

            win.setDelayTracker(delayNanos);

            try {
                task.run(data);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }

            long endNano = System.nanoTime();
            String endStr = LocalTime.now().format(fmt);

            double totalMs = (endNano - startNano) / 1_000_000.0;
            double pureMs = Math.max(0.0, totalMs - (delayNanos.get() / 1_000_000.0));

            win.setValues(data);
            win.setStats(startStr, endStr, pureMs);
        }, threadName);

        worker.start();
    }
}