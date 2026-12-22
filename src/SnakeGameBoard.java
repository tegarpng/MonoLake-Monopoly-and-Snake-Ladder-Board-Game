import database.GameSessionDAO;
import java.awt.*;
import java.util.Random;
import javax.swing.*;
import model.SnakeMap;
import model.SnakeMapData;
import model.SnakePlayer;

public class SnakeGameBoard extends JPanel {
    private static final String[] NAMA_WARNA = {"Merah", "Biru", "Hijau", "Kuning"};

    private final Main frame;
    private final int mapIndex;
    private final SnakeMap map;
    private final int jumlahPlayer;
    private final String[] namaPlayer;
    private final SnakePlayer[] player;
    private final Color[] warnaPlayer = Main.DEFAULT_WARNA_PLAYER;

    private SnakeBoardPanel panelPapan;
    private JPanel[] kartu;
    private JLabel[] labelNama;
    private JLabel[] labelPetak;
    private JLabel[] labelStatus;
    private JLabel[] labelDadu;
    private JButton[] tombolKocok;
    private JTextArea areaLog;
    private final ImageIcon[] gambarDadu = new ImageIcon[6];

    private final Random acak = new Random();
    private final GameSessionDAO sessionDAO = new GameSessionDAO();
    private final int idSessionAktif;
    private int giliran = 0;
    private volatile boolean sibuk = false;     // true saat dadu/bidak sedang bergerak
    private volatile boolean selesai = false;   // true jika sudah ada pemenang
    private volatile boolean aktif = true;      // false jika layar ditinggalkan
    private volatile Thread threadBerjalan;

    public SnakeGameBoard(Main frame, int mapIndex, int jumlahPlayer, String[] namaPlayer) {
        this.frame = frame;
        this.mapIndex = mapIndex;
        this.map = SnakeMapData.buatDaftarMap()[mapIndex];
        this.jumlahPlayer = Math.max(2, Math.min(4, jumlahPlayer)); // minimal 2 pemain
        this.namaPlayer = new String[this.jumlahPlayer];
        this.player = new SnakePlayer[this.jumlahPlayer];
        for (int i = 0; i < this.jumlahPlayer; i++) {
            this.namaPlayer[i] = (namaPlayer != null && i < namaPlayer.length)
                ? namaPlayer[i] : "Player " + (i + 1);
            player[i] = new SnakePlayer(this.namaPlayer[i], NAMA_WARNA[i], warnaPlayer[i]);
        }
        muatGambarDadu();

        setLayout(new BorderLayout());

        panelPapan = new SnakeBoardPanel(map, this.jumlahPlayer, warnaPlayer, false);
        JPanel panelBoard = new JPanel(new BorderLayout());
        panelBoard.setBackground(new Color(214, 214, 214));
        panelBoard.add(panelPapan);

        add(panelBoard, BorderLayout.CENTER);
        add(buatPanelSamping(), BorderLayout.EAST);

        this.idSessionAktif = sessionDAO.buatSesi("ULAR_TANGGA", mapIndex + 1, this.jumlahPlayer);

        panelPapan.setGiliranAktif(giliran);
        refreshInfo();
        tulisLog("Sesi #" + idSessionAktif + " | Map: " + map.getNama() + " (" + map.getTingkat() + ")");
        tulisLog("Giliran pertama: " + namaPlayer(0));
    }

    private String namaPlayer(int i) {
        return player[i].getNama();
    }

    private void muatGambarDadu() {
        String[] kandidatFolder = {
            "asset/",
            "../asset/",
            "MonoLake-Monopoly-and-Snake-Ladder-Board-Game/asset/"
        };
        for (int x = 0; x < 6; x++) {
            String namaFile = (x + 1) + ".png";
            ImageIcon ikon = null;
            for (String folder : kandidatFolder) {
                java.io.File file = new java.io.File(folder + namaFile);
                if (file.exists()) {
                    ikon = new ImageIcon(file.getAbsolutePath());
                    break;
                }
            }
            gambarDadu[x] = (ikon != null) ? ikon : new ImageIcon("asset/" + namaFile);
        }
    }

    /** Fallback: menggambar ikon dadu 46x46 secara langsung jika asset PNG tidak terbaca. */
    private ImageIcon buatGambarDadu(int angka) {
        int s = 46;
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(
            s, s, java.awt.image.BufferedImage.TYPE_INT_ARGB
        );
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(Color.WHITE);
        g.fillRoundRect(1, 1, s - 3, s - 3, 10, 10);
        g.setColor(new Color(50, 50, 50));
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(1, 1, s - 3, s - 3, 10, 10);

        int d = 8;
        int l = 8, m = 19, r = 30;
        g.setColor(new Color(30, 30, 30));
        if (angka == 1 || angka == 3 || angka == 5) {
            g.fillOval(m, m, d, d);
        }
        if (angka >= 2) {
            g.fillOval(l, l, d, d);
            g.fillOval(r, r, d, d);
        }
        if (angka >= 4) {
            g.fillOval(r, l, d, d);
            g.fillOval(l, r, d, d);
        }
        if (angka == 6) {
            g.fillOval(l, m, d, d);
            g.fillOval(r, m, d, d);
        }

        g.dispose();
        return new ImageIcon(img);
    }


    private JPanel buatPanelSamping() {
        JPanel samping = new JPanel(new BorderLayout(0, 6));
        samping.setPreferredSize(new Dimension(300, 0));
        samping.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 6));

        // atas: kembali + cara bermain
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        JButton kembali = new JButton("Kembali");
        kembali.addActionListener(e -> keluar());
        JButton info = new JButton("Cara Bermain");
        info.addActionListener(e -> SnakeMenu.tampilkanCaraBermain(this));
        atas.add(kembali);
        atas.add(info);
        samping.add(atas, BorderLayout.NORTH);

        // tengah: kartu pemain
        JPanel tengah = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 3));
        kartu = new JPanel[jumlahPlayer];
        labelNama = new JLabel[jumlahPlayer];
        labelPetak = new JLabel[jumlahPlayer];
        labelStatus = new JLabel[jumlahPlayer];
        labelDadu = new JLabel[jumlahPlayer];
        tombolKocok = new JButton[jumlahPlayer];
        for (int i = 0; i < jumlahPlayer; i++) {
            kartu[i] = buatKartuPlayer(i);
            tengah.add(kartu[i]);
        }
        samping.add(tengah, BorderLayout.CENTER);

        // bawah: log
        areaLog = new JTextArea(7, 20);
        areaLog.setEditable(false);
        areaLog.setLineWrap(true);
        areaLog.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(areaLog);
        scroll.setBorder(BorderFactory.createTitledBorder(map.getNama()));
        samping.add(scroll, BorderLayout.SOUTH);
        return samping;
    }

    private JPanel buatKartuPlayer(int i) {
        Color warna = warnaPlayer[i];

        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(280, 100));

        labelDadu[i] = new JLabel(gambarDadu[0], SwingConstants.CENTER);
        JPanel panelDadu = new JPanel(new BorderLayout());
        panelDadu.setPreferredSize(new Dimension(62, 0));
        panelDadu.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panelDadu.setBackground(warna.darker());
        panelDadu.add(labelDadu[i]);

        labelNama[i] = new JLabel(namaPlayer[i]);
        labelNama[i].setFont(new Font("Arial", Font.BOLD, 18));
        labelPetak[i] = new JLabel("Petak : START");
        labelStatus[i] = new JLabel(" ");
        for (JLabel l : new JLabel[] {labelNama[i], labelPetak[i], labelStatus[i]}) {
            l.setForeground(Color.WHITE);
        }
        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
        panelInfo.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 5));
        panelInfo.setBackground(warna);
        panelInfo.add(labelNama[i]);
        panelInfo.add(Box.createVerticalStrut(8));
        panelInfo.add(labelPetak[i]);
        panelInfo.add(labelStatus[i]);

        tombolKocok[i] = new JButton("Kocok");
        tombolKocok[i].setMargin(new Insets(2, 6, 2, 6));
        final int idx = i;
        tombolKocok[i].addActionListener(e -> kocok(idx));

        JPanel panelTombol = new JPanel(new GridBagLayout());
        panelTombol.setBackground(warna);
        panelTombol.setPreferredSize(new Dimension(80, 0));
        panelTombol.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 8));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        panelTombol.add(tombolKocok[i], c);

        card.add(panelDadu, BorderLayout.WEST);
        card.add(panelInfo, BorderLayout.CENTER);
        card.add(panelTombol, BorderLayout.EAST);
        return card;
    }



    private void kocok(int i) {
        if (sibuk || selesai || i != giliran) {
            return;
        }
        sibuk = true;
        updateTombol();           // semua tombol langsung dinonaktifkan
        Thread t = new ThreadDadu(i);
        threadBerjalan = t;
        t.start();
    }

    private void updateTombol() {
        for (int i = 0; i < jumlahPlayer; i++) {
            tombolKocok[i].setEnabled(!sibuk && !selesai && i == giliran);
        }
    }

    private void refreshInfo() {
        for (int i = 0; i < jumlahPlayer; i++) {
            int pos = player[i].getPosisi();
            labelPetak[i].setText("Petak : " + (pos == SnakePlayer.POSISI_START ? "START" : String.valueOf(pos)));
            boolean giliranIni = (i == giliran && !selesai);
            labelStatus[i].setText(player[i].isMenang() ? "MENANG!" : (giliranIni ? ">> Giliran" : " "));
            kartu[i].setBorder(BorderFactory.createLineBorder(Color.BLACK, giliranIni ? 5 : 2));
        }
        updateTombol();
    }

    private void tulisLog(String teks) {
        Runnable r = () -> {
            areaLog.append(teks + "\n");
            areaLog.setCaretPosition(areaLog.getDocument().getLength());
        };
        if (SwingUtilities.isEventDispatchThread()) {
            r.run();
        } else {
            SwingUtilities.invokeLater(r);
        }
    }

    private void akhiriGiliran(int pemain) {
        if (!aktif) {
            return;
        }
        if (player[pemain].isMenang()) {
            selesai = true;
            sibuk = false;
            refreshInfo();
            tampilkanPemenang(pemain);
            return;
        }
        giliran = (giliran + 1) % jumlahPlayer;
        sibuk = false;
        panelPapan.setGiliranAktif(giliran);
        refreshInfo();
        tulisLog("Giliran: " + namaPlayer(giliran));
    }

    private void tampilkanPemenang(int pemenang) {
        sessionDAO.updatePemenang(idSessionAktif, namaPlayer(pemenang));
        StringBuilder sb = new StringBuilder();
        sb.append(namaPlayer(pemenang)).append(" MENANG!\n");
        sb.append("Sampai di petak 100 dengan ").append(player[pemenang].getJumlahLempar())
          .append(" kali lempar.\n\nPemain lain kalah:\n");
        for (int i = 0; i < jumlahPlayer; i++) {
            if (i != pemenang) {
                sb.append(" - ").append(namaPlayer(i)).append(" (petak ").append(player[i].getPosisi()).append(")\n");
            }
        }
        Object[] pilihan = {"Main Lagi", "Menu Utama"};
        int hasil = JOptionPane.showOptionDialog(this, sb.toString(), "Permainan Selesai",
            JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, pilihan, pilihan[0]);
        aktif = false;
        if (hasil == 0) {
            frame.bukaBoardSnake(mapIndex, jumlahPlayer, namaPlayer);
        } else {
            frame.bukaKMainMenu();
        }
    }

    private void keluar() {
        int hasil = JOptionPane.showConfirmDialog(frame, "Apakah Anda yakin ingin keluar?",
            "Warning", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (hasil == JOptionPane.OK_OPTION) {
            aktif = false;
            Thread t = threadBerjalan;
            if (t != null) {
                t.interrupt();
            }
            frame.bukaKMainMenu();
        }
    }

    private class ThreadDadu extends Thread {
        private final int pemain;

        ThreadDadu(int pemain) {
            this.pemain = pemain;
            setName("thread-dadu");
            setDaemon(true);
        }

        @Override
        public void run() {
            try {
                for (int k = 0; k < 14 && aktif; k++) {
                    int muka = acak.nextInt(6);
                    SwingUtilities.invokeLater(() -> labelDadu[pemain].setIcon(gambarDadu[muka]));
                    Thread.sleep(70);
                }
                if (!aktif) {
                    return;
                }
                int hasil = acak.nextInt(6) + 1;
                SwingUtilities.invokeLater(() -> labelDadu[pemain].setIcon(gambarDadu[hasil - 1]));
                Thread.sleep(350);
                Thread gerak = new ThreadGerak(pemain, hasil);
                threadBerjalan = gerak;
                gerak.start();
            } catch (InterruptedException e) {
                // layar ditinggalkan, thread berhenti
            }
        }
    }

    /** Thread 2: bidak berjalan per petak, lalu naik tangga / turun ular / kembali ke awal. */
    private class ThreadGerak extends Thread {
        private final int pemain;
        private final int dadu;

        ThreadGerak(int pemain, int dadu) {
            this.pemain = pemain;
            this.dadu = dadu;
            setName("thread-gerak");
            setDaemon(true);
        }

        @Override
        public void run() {
            try {
                SnakePlayer p = player[pemain];
                p.tambahLempar();
                int dari = p.getPosisi();
                tulisLog(p.getNama() + " dapat dadu " + dadu);

                if (p.melebihiFinish(dadu)) {
                    // dadu melebihi petak finish -> balik ke awal
                    tulisLog(p.getNama() + " melebihi petak 100, kembali ke START!");
                    Thread.sleep(400);
                    panelPapan.animasiLompat(pemain, dari, SnakePlayer.POSISI_START);
                    p.kembaliKeAwal();
                } else {
                    int tujuan = dari + dadu;
                    panelPapan.animasiJalan(pemain, dari, tujuan);   // jalan petak demi petak
                    p.setPosisi(tujuan);
                    SwingUtilities.invokeLater(SnakeGameBoard.this::refreshInfo);

                    int lompat = map.cariTujuan(tujuan);
                    if (lompat != -1) {
                        if (map.isTangga(tujuan)) {
                            tulisLog(p.getNama() + " naik tangga: " + tujuan + " -> " + lompat);
                        } else {
                            tulisLog(p.getNama() + " dimakan ular: " + tujuan + " -> " + lompat);
                        }
                        Thread.sleep(450);
                        panelPapan.animasiLompat(pemain, tujuan, lompat); // langsung ke petak tujuan
                        p.setPosisi(lompat);
                    }
                    if (p.getPosisi() == SnakePlayer.POSISI_FINISH) {
                        p.setMenang(true);
                    }
                }
                Thread.sleep(250);
                if (aktif) {
                    SwingUtilities.invokeLater(() -> akhiriGiliran(pemain));
                }
            } catch (InterruptedException e) {
                // layar ditinggalkan, thread berhenti
            }
        }
    }
}
