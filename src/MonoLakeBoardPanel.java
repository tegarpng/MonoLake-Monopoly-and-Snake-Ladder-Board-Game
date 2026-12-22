import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.*;

import model.PetakKartu;
import model.PetakNegara;
import model.PetakPajak;
import model.PetakTransportasi;
import model.PetakUjung;
import model.PetakUtilitas;

public class MonoLakeBoardPanel extends JPanel {
    public static final int JUMLAH_PETAK = 40;

    private final Rectangle[] boundsPetak = new Rectangle[JUMLAH_PETAK];
    private final Color[] warnaStripOverride = new Color[JUMLAH_PETAK];
    private final boolean[] warnaStripDiatur = new boolean[JUMLAH_PETAK];
    private final int[] pemilikDummy = new int[JUMLAH_PETAK];
    private final int[] posisiPlayer;
    private final Color[] warnaPlayer;
    private final PetakNegara[] petakNegara = new PetakNegara[JUMLAH_PETAK];
    private final PetakPajak[] petakPajak = new PetakPajak[JUMLAH_PETAK];
    private final PetakUtilitas[] petakUtilitas = new PetakUtilitas[JUMLAH_PETAK];
    private final PetakUjung[] petakUjung = new PetakUjung[JUMLAH_PETAK];
    private final PetakKartu[] petakKartu = new PetakKartu[JUMLAH_PETAK];
    private final PetakTransportasi[] petakTransportasi = new PetakTransportasi[JUMLAH_PETAK];

    private int petakHover = -1;
    private Consumer<Integer> onPetakDiklik;

    private final Rectangle rectDanaUmum = new Rectangle();
    private final Rectangle rectKesempatan = new Rectangle();
    private Consumer<String> onKartuDiklik;

    public MonoLakeBoardPanel(int jumlahPlayer, Color[] warnaPlayer) {
        this.posisiPlayer = new int[Math.max(2, Math.min(4, jumlahPlayer))];
        this.warnaPlayer = warnaPlayer;
        setBackground(new Color(214, 214, 214));
        setToolTipText("");

        for (int i = 0; i < JUMLAH_PETAK; i++) {
            pemilikDummy[i] = -1;
        }
        for (PetakNegara petak : PetakNegara.buatDaftarPetakNegara()) {
            petakNegara[petak.getNomorPetak()] = petak;
        }
        for (PetakUjung petak : PetakUjung.buatPetakUjung()) {
            petakUjung[petak.getNomorPetak()] = petak;
        }
        for (PetakUtilitas petak : PetakUtilitas.buatPetakUtilitas()) {
            petakUtilitas[petak.getNomorPetak()] = petak;
        }
        for (PetakPajak petak : PetakPajak.buatPetakPajak()) {
            petakPajak[petak.getNomorPetak()] = petak;
        }
        for (PetakKartu petak : PetakKartu.buatPetakKartu()) {
            petakKartu[petak.getNomorPetak()] = petak;
        }
        for (PetakTransportasi petak : PetakTransportasi.buatDaftarPetakTransportasi()) {
            petakTransportasi[petak.getNomorPetak()] = petak;
        }

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int hit = cariPetakDi(e.getPoint());
                if (hit != petakHover) {
                    petakHover = hit;
                    boolean bisaKlik = hit != -1
                        || rectDanaUmum.contains(e.getPoint())
                        || rectKesempatan.contains(e.getPoint());
                    setCursor(Cursor.getPredefinedCursor(
                        bisaKlik ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR
                    ));
                    repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                Point p = e.getPoint();
                int hit = cariPetakDi(p);
                if (hit != -1 && onPetakDiklik != null) {
                    onPetakDiklik.accept(hit);
                } else if (rectDanaUmum.contains(p) && onKartuDiklik != null) {
                    onKartuDiklik.accept("DANA_UMUM");
                } else if (rectKesempatan.contains(p) && onKartuDiklik != null) {
                    onKartuDiklik.accept("KESEMPATAN");
                }
            }
        };
        addMouseMotionListener(mouseHandler);
        addMouseListener(mouseHandler);
    }

    public void setOnPetakDiklik(Consumer<Integer> listener) {
        this.onPetakDiklik = listener;
    }

    public void setOnKartuDiklik(Consumer<String> listener) {
        this.onKartuDiklik = listener;
    }

    public model.Petak getPetak(int index) {
        if (index < 0 || index >= JUMLAH_PETAK) {
            return null;
        }
        if (petakNegara[index] != null) return petakNegara[index];
        if (petakTransportasi[index] != null) return petakTransportasi[index];
        if (petakUtilitas[index] != null) return petakUtilitas[index];
        if (petakPajak[index] != null) return petakPajak[index];
        if (petakKartu[index] != null) return petakKartu[index];
        return petakUjung[index];
    }

    public model.Petak[] getSemuaPetak() {
        model.Petak[] semua = new model.Petak[JUMLAH_PETAK];
        for (int i = 0; i < JUMLAH_PETAK; i++) {
            semua[i] = getPetak(i);
        }
        return semua;
    }

    public String getNamaPetak(int index) {
        model.Petak p = getPetak(index);
        if (p != null) {
            return p.getNama();
        }
        return "petak #" + index;
    }

    public int getPosisiPlayer(int playerIndex) {
        return posisiPlayer[playerIndex];
    }

    public void setPosisiPlayer(int playerIndex, int indexPetak) {
        posisiPlayer[playerIndex] = ((indexPetak % JUMLAH_PETAK) + JUMLAH_PETAK) % JUMLAH_PETAK;
        repaint();
    }

    /** Mengembalikan true jika melewati/mendarat di petak 0 (GO) */
    public boolean langkahPlayer(int playerIndex, int langkah) {
        int total = posisiPlayer[playerIndex] + langkah;
        posisiPlayer[playerIndex] = total % JUMLAH_PETAK;
        repaint();
        return total >= JUMLAH_PETAK;
    }

    public void setWarnaStrip(int indexPetak, Color warna) {
        if (indexPetak >= 0 && indexPetak < JUMLAH_PETAK) {
            warnaStripOverride[indexPetak] = warna;
            warnaStripDiatur[indexPetak] = true;
            repaint();
        }
    }

    public void setPemilik(int indexPetak, int playerIndex) {
        if (indexPetak >= 0 && indexPetak < JUMLAH_PETAK) {
            pemilikDummy[indexPetak] = playerIndex;
            repaint();
        }
    }

    private int cariPetakDi(Point p) {
        for (int i = 0; i < JUMLAH_PETAK; i++) {
            if (boundsPetak[i] != null && boundsPetak[i].contains(p)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public String getToolTipText(MouseEvent event) {
        int index = cariPetakDi(event.getPoint());
        if (index < 0 || petakNegara[index] == null) {
            return null;
        }

        PetakNegara petak = petakNegara[index];
        return petak.getNama() + " (" + petak.getKomplekWarna() + ")"
            + " | Harga: $" + petak.getHarga()
            + " | Hipotek: $" + petak.getNilaiHipotek()
            + " | Tebus: $" + petak.getNilaiTebus()
            + " | Biaya bangun: $" + petak.getBiayaBangun()
            + " | Sewa tanah: $" + petak.getSewaTanah()
            + " | Sewa monopoli: $" + petak.getSewaMonopoli()
            + " | Sewa rumah (1-4): $" + petak.getSewaRumah(1) + ", $"
            + petak.getSewaRumah(2) + ", $" + petak.getSewaRumah(3) + ", $"
            + petak.getSewaRumah(4)
            + " | Sewa hotel: $" + petak.getSewaHotel();
    }

    private void hitungBounds(int ukuranBoard, int offsetX, int offsetY) {
        int sudut = Math.round(ukuranBoard * 0.125f);
        int sisiTersedia = ukuranBoard - 2 * sudut;
        int n = 9;
        int step = sisiTersedia / n;
        int sisa = sisiTersedia - step * n;

        // Sudut
        boundsPetak[0]  = new Rectangle(offsetX + sudut + sisiTersedia, offsetY + sudut + sisiTersedia, sudut, sudut);
        boundsPetak[10] = new Rectangle(offsetX, offsetY + sudut + sisiTersedia, sudut, sudut);
        boundsPetak[20] = new Rectangle(offsetX, offsetY, sudut, sudut);
        boundsPetak[30] = new Rectangle(offsetX + sudut + sisiTersedia, offsetY, sudut, sudut);

        // Bawah (1..9, kanan -> kiri)
        int x = offsetX + sudut + sisiTersedia;
        for (int i = 1; i <= 9; i++) {
            int w = step + (i == 9 ? sisa : 0);
            x -= w;
            boundsPetak[i] = new Rectangle(x, offsetY + sudut + sisiTersedia, w, sudut);
        }

        // Kiri (11..19, bawah -> atas)
        int y = offsetY + sudut + sisiTersedia;
        for (int i = 11; i <= 19; i++) {
            int h = step + (i == 19 ? sisa : 0);
            y -= h;
            boundsPetak[i] = new Rectangle(offsetX, y, sudut, h);
        }

        // Atas (21..29, kiri -> kanan)
        x = offsetX + sudut;
        for (int i = 21; i <= 29; i++) {
            int w = step + (i == 29 ? sisa : 0);
            boundsPetak[i] = new Rectangle(x, offsetY, w, sudut);
            x += w;
        }

        // Kanan (31..39, atas -> bawah)
        y = offsetY + sudut;
        for (int i = 31; i <= 39; i++) {
            int h = step + (i == 39 ? sisa : 0);
            boundsPetak[i] = new Rectangle(offsetX + sudut + sisiTersedia, y, sudut, h);
            y += h;
        }

        // Area tengah
        int tengahX = offsetX + sudut;
        int tengahY = offsetY + sudut;
        int cardW = Math.round(sisiTersedia * 0.36f);
        int cardH = Math.round(sisiTersedia * 0.16f);
        int centerX = tengahX + (sisiTersedia - cardW) / 2;

        rectDanaUmum.setBounds(centerX, tengahY + Math.round(sisiTersedia * 0.14f), cardW, cardH);
        rectKesempatan.setBounds(centerX, tengahY + Math.round(sisiTersedia * 0.70f), cardW, cardH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int pad = 12;
        int ukuran = Math.max(300, Math.min(getWidth() - pad * 2, getHeight() - pad * 2));
        int offsetX = (getWidth() - ukuran) / 2;
        int offsetY = (getHeight() - ukuran) / 2;

        hitungBounds(ukuran, offsetX, offsetY);

        g2.setColor(new Color(214, 214, 214));
        g2.fillRect(offsetX, offsetY, ukuran, ukuran);

        for (int i = 0; i < JUMLAH_PETAK; i++) {
            gambarPetakKosong(g2, i, boundsPetak[i], i == petakHover);
        }

        gambarAreaTengah(g2, offsetX, offsetY, ukuran);
        gambarBidakPemain(g2);

        g2.dispose();
    }

    private void gambarPetakKosong(Graphics2D g2, int index, Rectangle r, boolean hover) {
        g2.setColor(hover ? new Color(236, 236, 236) : new Color(218, 218, 218));
        g2.fillRect(r.x, r.y, r.width, r.height);

        PetakNegara data = petakNegara[index];
        PetakPajak dataP = petakPajak[index];
        PetakUtilitas dataU = petakUtilitas[index];
        PetakTransportasi dataT = petakTransportasi[index];
        PetakKartu dataK = petakKartu[index];
        PetakUjung ujung = petakUjung[index];
        Color strip = warnaStripDiatur[index]
            ? warnaStripOverride[index]
            : data == null ? null : data.getWarnaHeader();
        if (strip != null) {
            int tebal = Math.max(10, Math.round(Math.min(r.width, r.height) * 0.22f));
            g2.setColor(strip);
            if (index >= 1 && index <= 9) {
                g2.fillRect(r.x, r.y, r.width, tebal);
            } else if (index >= 11 && index <= 19) {
                g2.fillRect(r.x + r.width - tebal, r.y, tebal, r.height);
            } else if (index >= 21 && index <= 29) {
                g2.fillRect(r.x, r.y + r.height - tebal, r.width, tebal);
            } else if (index >= 31 && index <= 39) {
                g2.fillRect(r.x, r.y, tebal, r.height);
            }
        }

        if (data != null) {
            gambarLabelPetak(g2, data.getNama(), data.getHarga(), r, index);
        }else if(ujung != null){
            gambarLabelPetak(g2, ujung.getNama(), ujung.getNomorPetak(), r, index);
        }else if(dataP != null){
            gambarLabelPetak(g2, dataP.getNama(), dataP.getPajak(), r, index);
        }else if(dataU != null){
            gambarLabelPetak(g2, dataU.getNama(), dataU.getHarga(), r, index);
        }else if(dataT != null){
            gambarLabelPetak(g2, dataT.getNama(), dataT.getHarga(), r, index);
        }else if(dataK != null){
            gambarLabelPetak(g2, dataK.getNama(), dataK.getNomorPetak(), r, index);
        }

        int pemilik = pemilikDummy[index];
        if (pemilik >= 0 && pemilik < warnaPlayer.length) {
            g2.setColor(warnaPlayer[pemilik]);
            g2.fillOval(r.x + r.width - 14, r.y + 4, 10, 10);
        }

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(hover ? 2.5f : 1.5f));
        g2.drawRect(r.x, r.y, r.width, r.height);

        if (data == null && ujung == null && dataP == null && dataU == null && dataT == null && dataK == null) {
            g2.setColor(new Color(65, 65, 65));
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            String label = "#" + index;
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, r.x + (r.width - fm.stringWidth(label)) / 2,
                r.y + r.height / 2 + fm.getAscent() / 2);
        }
    }

    private void gambarLabelPetak(Graphics2D g2, String nama, int harga, Rectangle r, int index) {
        int stripSize = Math.max(10, Math.round(Math.min(r.width, r.height) * 0.22f));
        Rectangle areaTeks = new Rectangle(r);
        if (index >= 1 && index <= 9) {
            areaTeks.y += stripSize;
            areaTeks.height -= stripSize;
        } else if (index >= 11 && index <= 19) {
            areaTeks.width -= stripSize;
        } else if (index >= 21 && index <= 29) {
            areaTeks.height -= stripSize;
        } else if (index >= 31 && index <= 39) {
            areaTeks.x += stripSize;
            areaTeks.width -= stripSize;
        }
        areaTeks.grow(-2, -2);
        if (areaTeks.width <= 0 || areaTeks.height <= 0) {
            return;
        }

        int fontSize = Math.max(7, Math.min(9, Math.min(areaTeks.width / 5, areaTeks.height / 5)));
        g2.setFont(new Font("SansSerif", Font.BOLD, fontSize));
            FontMetrics metrics = g2.getFontMetrics();
            boolean tampilHarga = petakUjung[index] == null && !nama.toLowerCase().contains("kesempatan") && !nama.toLowerCase().contains("dana umum");
            int jumlahBaris = tampilHarga ? 2 : 1;
            int y = areaTeks.y + Math.max(metrics.getAscent(),
                (areaTeks.height - metrics.getHeight() * jumlahBaris) / 2 + metrics.getAscent());

            g2.setColor(new Color(35, 35, 35));
            int xNama = areaTeks.x + (areaTeks.width - metrics.stringWidth(nama)) / 2;
            g2.drawString(nama, xNama, y);

            if (tampilHarga) {
                String labelHarga = "$" + harga;
                y += metrics.getHeight();
                int xHarga = areaTeks.x + (areaTeks.width - metrics.stringWidth(labelHarga)) / 2;
                g2.drawString(labelHarga, xHarga, y);
            }
    }

    private void gambarAreaTengah(Graphics2D g2, int ox, int oy, int ukuran) {
        int sudut = Math.round(ukuran * 0.125f);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRect(ox + sudut, oy + sudut, ukuran - 2 * sudut, ukuran - 2 * sudut);

        g2.setColor(new Color(38, 38, 38));
        g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(24, ukuran / 14)));
        Rectangle areaJudul = new Rectangle(ox + sudut, oy + sudut, ukuran - 2 * sudut, ukuran - 2 * sudut);
        drawCenteredString(g2, "MonoLake", areaJudul);

        gambarKotakKartu(g2, rectDanaUmum, "Kartu Dana Umum");
        gambarKotakKartu(g2, rectKesempatan, "Kartu Kesempatan");
    }

    private void gambarKotakKartu(Graphics2D g2, Rectangle r, String teks) {
        g2.setColor(new Color(214, 214, 214));
        g2.fillRect(r.x, r.y, r.width, r.height);
        g2.setColor(new Color(70, 70, 70));
        g2.drawRect(r.x, r.y, r.width, r.height);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        drawCenteredString(g2, teks, r);
    }

    private void gambarBidakPemain(Graphics2D g2) {
        for (int i = 0; i < posisiPlayer.length; i++) {
            Rectangle r = boundsPetak[posisiPlayer[i]];
            if (r == null) continue;
            int d = 13;
            int col = i % 2;
            int row = i / 2;
            int bx = r.x + 5 + col * (d + 2);
            int by = r.y + r.height - d - 5 - row * (d + 2);

            g2.setColor(warnaPlayer[i % warnaPlayer.length]);
            g2.fillOval(bx, by, d, d);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(bx, by, d, d);
        }
    }

    private void drawCenteredString(Graphics2D g2, String text, Rectangle r) {
        FontMetrics fm = g2.getFontMetrics();
        int x = r.x + (r.width - fm.stringWidth(text)) / 2;
        int y = r.y + ((r.height - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(text, x, y);
    }
}