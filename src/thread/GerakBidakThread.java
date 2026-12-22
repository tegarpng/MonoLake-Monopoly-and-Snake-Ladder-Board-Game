package thread;

import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.SwingUtilities;


public class GerakBidakThread extends Thread {
    private final List<Integer> rutePosisi;
    private final int jedaMs;
    private final IntConsumer onStep;
    private final Runnable onFinish;
    private volatile boolean dibatalkan = false;

    public GerakBidakThread(List<Integer> rutePosisi, int jedaMs, IntConsumer onStep, Runnable onFinish) {
        super("GerakBidakThread");
        this.rutePosisi = rutePosisi;
        this.jedaMs = jedaMs;
        this.onStep = onStep;
        this.onFinish = onFinish;
    }

    public void batalkan() {
        this.dibatalkan = true;
        interrupt();
    }

    @Override
    public void run() {
        try {
            for (int posisi : rutePosisi) {
                if (dibatalkan) {
                    return;
                }
                SwingUtilities.invokeLater(() -> onStep.accept(posisi));
                Thread.sleep(jedaMs);
            }
        } catch (InterruptedException e) {
            return;
        }

        if (!dibatalkan) {
            SwingUtilities.invokeLater(onFinish);
        }
    }
}
