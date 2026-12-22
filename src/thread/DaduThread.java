package thread;

import java.util.Random;
import java.util.function.*;
import javax.swing.SwingUtilities;



public class DaduThread extends Thread {
    private final BiConsumer<Integer, Integer> onTick;
    private final BiConsumer<Integer, Integer> onFinish;
    private final Random random = new Random();
    private volatile boolean dibatalkan = false;

    /** Konstruktor 1 dadu (untuk Ular Tangga) */
    public DaduThread(IntConsumer onTick, IntConsumer onFinish) {
        this((d1, d2) -> onTick.accept(d1), (d1, d2) -> onFinish.accept(d1));
    }

    /** Konstruktor 2 dadu (untuk Monopoli) */
    public DaduThread(BiConsumer<Integer, Integer> onTick, BiConsumer<Integer, Integer> onFinish) {
        super("DaduThread");
        this.onTick = onTick;
        this.onFinish = onFinish;
    }

    public void batalkan() {
        this.dibatalkan = true;
        interrupt();
    }

    @Override
    public void run() {
        int d1 = 1;
        int d2 = 1;
        try {
            for (int i = 0; i < 12; i++) {
                if (dibatalkan) {
                    return;
                }
                d1 = random.nextInt(6) + 1;
                d2 = random.nextInt(6) + 1;
                final int v1 = d1;
                final int v2 = d2;
                SwingUtilities.invokeLater(() -> onTick.accept(v1, v2));
                Thread.sleep(50 + (i * 12L));
            }
        } catch (InterruptedException e) {
            return;
        }

        if (!dibatalkan) {
            final int f1 = d1;
            final int f2 = d2;
            SwingUtilities.invokeLater(() -> onFinish.accept(f1, f2));
        }
    }
}
