import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;
import model.SnakeMap;

public class SnakeBoardPanel extends JPanel {
    private static final int N = SnakeMap.UKURAN;

    private static final boolean TAMPILKAN_ANGKA = false;
    private static final double TINGGI_START = 1.1;   
    private static final Color[] WARNA_ULAR = {
        new Color(200, 60, 60), new Color(60, 150, 90), new Color(140, 80, 170),
        new Color(220, 140, 40), new Color(50, 130, 180), new Color(170, 170, 50),
        new Color(190, 80, 130), new Color(90, 90, 90), new Color(40, 160, 160),
        new Color(160, 100, 60)
    };
    private static final double[][] OFFSET_TOKEN = {
        {-0.17, -0.12}, {0.17, -0.12}, {-0.17, 0.2}, {0.17, 0.2}
    };

    private final SnakeMap map;
    private final Color[] warnaPlayer;
    private final int jumlahPlayer;
    private final boolean preview;

    // posisi bidak dalam satuan petak (x ke kanan, y ke bawah)
    private final double[] tokenX;
    private final double[] tokenY;
    private final Object kunci = new Object();
    private int giliranAktif = -1;

    public SnakeBoardPanel(SnakeMap map, int jumlahPlayer, Color[] warnaPlayer, boolean preview) {
        this.map = map;
        this.jumlahPlayer = jumlahPlayer;
        this.warnaPlayer = warnaPlayer;
        this.preview = preview;
        this.tokenX = new double[jumlahPlayer];
        this.tokenY = new double[jumlahPlayer];
        setBackground(new Color(214, 214, 214));
        for (int i = 0; i < jumlahPlayer; i++) {
            setPosisiLangsung(i, 0);
        }
    }

    private static double[] titikPetak(int petak) {
        if (petak <= 0) {
            return new double[] {1.0, N + 0.65};
        }
        int idx = petak - 1;
        int baris = idx / N;
        int kolom = (baris % 2 == 0) ? idx % N : N - 1 - (idx % N);
        return new double[] {kolom + 0.5, (N - 1 - baris) + 0.5};
    }


    public void setPosisiLangsung(int player, int petak) {
        double[] t = titikPetak(petak);
        synchronized (kunci) {
            tokenX[player] = t[0];
            tokenY[player] = t[1];
        }
        repaint();
    }

    public void setGiliranAktif(int player) {
        this.giliranAktif = player;
        repaint();
    }

 
    public void animasiJalan(int player, int dari, int ke) throws InterruptedException {
        for (int p = dari + 1; p <= ke; p++) {
            double[] a = titikPetak(p - 1);
            double[] b = titikPetak(p);
            geser(player, a, b, 8, 18);
            Thread.sleep(60);
        }
    }


    public void animasiLompat(int player, int dari, int ke) throws InterruptedException {
        geser(player, titikPetak(dari), titikPetak(ke), 30, 18);
    }

    private void geser(int player, double[] a, double[] b, int frame, int jeda)
            throws InterruptedException {
        for (int f = 1; f <= frame; f++) {
            double t = (double) f / frame;
            double s = t * t * (3 - 2 * t); // ease in-out
            synchronized (kunci) {
                tokenX[player] = a[0] + (b[0] - a[0]) * s;
                tokenY[player] = a[1] + (b[1] - a[1]) * s;
            }
            repaint();
            Thread.sleep(jeda);
        } 
    }


    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        double tinggiTotal = N + (preview ? 0 : TINGGI_START);
        double cell = Math.min(getWidth() / (double) N, getHeight() / tinggiTotal);
        if (cell < 4) {
            g.dispose();
            return;
        }
        double ox = (getWidth() - cell * N) / 2.0;
        double oy = (getHeight() - cell * tinggiTotal) / 2.0;
        g.translate(ox, oy);
        g.scale(cell, cell);

        gambarPetak(g, cell);
        if (!preview) {
            gambarStart(g);
        }
        gambarTangga(g);
        gambarUlar(g);
        if (!preview) {
            gambarBidak(g);
        }
        g.dispose();
    }

    private void gambarPetak(Graphics2D g, double cell) {
        Font fontAngka = new Font("SansSerif", Font.BOLD, 1).deriveFont(0.2f);
        for (int p = 1; p <= SnakeMap.JUMLAH_PETAK; p++) {
            double[] c = titikPetak(p);
            double x = c[0] - 0.5, y = c[1] - 0.5;
            g.setColor(Color.WHITE);
            g.fill(new Rectangle2D.Double(x, y, 1, 1));
            g.setColor(new Color(120, 120, 120));
            g.setStroke(new BasicStroke(0.01f));
            g.draw(new Rectangle2D.Double(x, y, 1, 1));

            if (!preview && TAMPILKAN_ANGKA) {
                g.setFont(fontAngka);
                g.setColor(new Color(60, 60, 60));
                g.drawString(String.valueOf(p), (float) (x + 0.06), (float) (y + 0.24));
                if (p == SnakeMap.JUMLAH_PETAK) {
                    g.setFont(fontAngka.deriveFont(Font.BOLD, fontAngka.getSize2D() * 0.9f));
                    g.drawString("FINISH", (float) (x + 0.1), (float) (y + 0.95));
                }
            }
        }
        g.setColor(new Color(60, 60, 60));
        g.setStroke(new BasicStroke(0.03f));
        g.draw(new Rectangle2D.Double(0, 0, N, N));
    }

    private void gambarStart(Graphics2D g) {
        Rectangle2D.Double r = new Rectangle2D.Double(0.1, N + 0.05, 1.9, TINGGI_START - 0.1);
        g.setColor(new Color(235, 235, 235));
        g.fill(r);
        g.setColor(new Color(60, 60, 60));
        g.setStroke(new BasicStroke(0.03f));
        g.draw(r);
        g.setFont(new Font("SansSerif", Font.BOLD, 1).deriveFont(0.2f));
        g.drawString("START", 0.2f, (float) (N + 0.28));
    }

    private void gambarTangga(Graphics2D g) {
        for (int[] t : map.getTangga()) {
            double[] a = titikPetak(t[0]);
            double[] b = titikPetak(t[1]);
            double dx = b[0] - a[0], dy = b[1] - a[1];
            double len = Math.hypot(dx, dy);
            double ux = dx / len, uy = dy / len;
            double nx = -uy * 0.11, ny = ux * 0.11; // jarak antar rel

            g.setColor(new Color(150, 100, 50));
            g.setStroke(new BasicStroke(0.06f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(a[0] + nx, a[1] + ny, b[0] + nx, b[1] + ny));
            g.draw(new Line2D.Double(a[0] - nx, a[1] - ny, b[0] - nx, b[1] - ny));

            g.setColor(new Color(190, 140, 80));
            g.setStroke(new BasicStroke(0.04f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int jumlahAnak = Math.max(2, (int) (len / 0.38));
            for (int i = 1; i < jumlahAnak; i++) {
                double f = (double) i / jumlahAnak;
                double cx = a[0] + dx * f, cy = a[1] + dy * f;
                g.draw(new Line2D.Double(cx + nx, cy + ny, cx - nx, cy - ny));
            }
        }
    }

    private void gambarUlar(Graphics2D g) {
        int i = 0;
        for (int[] u : map.getUlar()) {
            Color warna = WARNA_ULAR[i % WARNA_ULAR.length];
            i++;
            double[] kepala = titikPetak(u[0]);
            double[] ekor = titikPetak(u[1]);
            double dx = ekor[0] - kepala[0], dy = ekor[1] - kepala[1];
            double len = Math.hypot(dx, dy);
            double nx = -dy / len, ny = dx / len;
            double amp = Math.min(1.1, len * 0.22);

            Path2D.Double badan = new Path2D.Double();
            badan.moveTo(kepala[0], kepala[1]);
            badan.curveTo(
                kepala[0] + dx * 0.33 + nx * amp, kepala[1] + dy * 0.33 + ny * amp,
                kepala[0] + dx * 0.66 - nx * amp, kepala[1] + dy * 0.66 - ny * amp,
                ekor[0], ekor[1]);

            g.setColor(new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 215));
            g.setStroke(new BasicStroke(0.17f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(badan);
            // garis tengah lebih terang supaya terlihat seperti badan ular
            g.setColor(new Color(255, 255, 255, 90));
            g.setStroke(new BasicStroke(0.05f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(badan);

            // kepala
            g.setColor(warna.darker());
            g.fill(new Ellipse2D.Double(kepala[0] - 0.17, kepala[1] - 0.17, 0.34, 0.34));
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(kepala[0] - 0.1, kepala[1] - 0.09, 0.08, 0.08));
            g.fill(new Ellipse2D.Double(kepala[0] + 0.03, kepala[1] - 0.09, 0.08, 0.08));
            g.setColor(Color.BLACK);
            g.fill(new Ellipse2D.Double(kepala[0] - 0.08, kepala[1] - 0.07, 0.04, 0.04));
            g.fill(new Ellipse2D.Double(kepala[0] + 0.05, kepala[1] - 0.07, 0.04, 0.04));
            // ekor
            g.setColor(warna.darker());
            g.fill(new Ellipse2D.Double(ekor[0] - 0.05, ekor[1] - 0.05, 0.1, 0.1));
        }
    }

    private void gambarBidak(Graphics2D g) {
        double[] xs, ys;
        synchronized (kunci) {
            xs = tokenX.clone();
            ys = tokenY.clone();
        }
        Font fontNo = new Font("SansSerif", Font.BOLD, 1).deriveFont(0.2f);
        for (int i = 0; i < jumlahPlayer; i++) {
            double cx = xs[i] + OFFSET_TOKEN[i % 4][0];
            double cy = ys[i] + OFFSET_TOKEN[i % 4][1];
            double r = 0.15;
            if (i == giliranAktif) {
                g.setColor(new Color(0, 0, 0, 120));
                g.setStroke(new BasicStroke(0.04f));
                g.draw(new Ellipse2D.Double(cx - r - 0.05, cy - r - 0.05, 2 * r + 0.1, 2 * r + 0.1));
            }
            g.setColor(warnaPlayer[i % warnaPlayer.length]);
            g.fill(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
            g.setColor(Color.BLACK);
            g.setStroke(new BasicStroke(0.03f));
            g.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
            g.setFont(fontNo);
            g.setColor(Color.WHITE);
            String no = String.valueOf(i + 1);
            java.awt.font.FontRenderContext frc = g.getFontRenderContext();
            double lebar = fontNo.getStringBounds(no, frc).getWidth();
            double naik = fontNo.getLineMetrics(no, frc).getAscent();
            g.drawString(no, (float) (cx - lebar / 2.0), (float) (cy + naik / 2.0 - 0.02));
        }
    }
}
