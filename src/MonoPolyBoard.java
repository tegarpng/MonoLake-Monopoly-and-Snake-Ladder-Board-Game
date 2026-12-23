import database.GameSessionDAO;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;
import model.*;
import thread.DaduThread;
import thread.GerakBidakThread;
import thread.SimpanTransaksiTask;

public class MonoPolyBoard extends JPanel {
    private JPanel panelBoard;
    private JPanel panelSamping;
    private JPanel panelSampingAtas;
    private JPanel panelSampingTengah;
    private JPanel panelSampingBawah;
    private JButton kembali;
    private MonoLakeBoardPanel panelMonoPoly;
    private Main frame;

    private int jumlahPlayer;
    private int pemainAktif;
    private boolean sedangAnimasi = false;
    private DaduThread daduThreadAktif;
    private GerakBidakThread gerakThreadAktif;
    private JPanel[] panelPlayer;
    private JLabel[] labelNama;
    private JLabel[] labelUang;
    private JLabel[] labelBebas;
    private JLabel[] labelProperti;
    private JLabel[] labelDadu1;
    private JLabel[] labelDadu2;
    private JButton[] tombolKocok;
    private JButton[] tombolCek;
    private JButton[] tombolKartu;
    private MonopolyPlayer[] pemain;

    private final ImageIcon[] dadu = new ImageIcon[6];
    private JTextArea areaLog;
    private final Random acak = new Random();
    private final BankMonopoli bank = new BankMonopoli();
    private final GameSessionDAO sessionDAO = new GameSessionDAO();
    private int idSessionAktif = 0;
    private int totalDaduTerakhir = 2;
    private boolean gameSelesai = false;

    private final Color[] warnaPlayer = {
        new Color(215, 69, 69),   // merah
        new Color(69, 130, 215),  // biru
        new Color(69, 180, 100),  // hijau
        new Color(215, 170, 50)   // kuning
    };

    public MonoPolyBoard(Main frame, int jumlahPlayer, String[] namaPlayer) {
        this.frame = frame;
        this.jumlahPlayer = Math.max(2, Math.min(4, jumlahPlayer)); 
        setLayout(new BorderLayout());

        panelPlayer = new JPanel[this.jumlahPlayer];
        labelNama = new JLabel[this.jumlahPlayer];
        labelUang = new JLabel[this.jumlahPlayer];
        labelBebas = new JLabel[this.jumlahPlayer];
        labelProperti = new JLabel[this.jumlahPlayer];
        labelDadu1 = new JLabel[this.jumlahPlayer];
        labelDadu2 = new JLabel[this.jumlahPlayer];
        tombolKocok = new JButton[this.jumlahPlayer];
        tombolCek = new JButton[this.jumlahPlayer];
        tombolKartu = new JButton[this.jumlahPlayer];
        pemain = new MonopolyPlayer[this.jumlahPlayer];

        // 1. Area utama di sebelah kiri
        panelBoard = new JPanel(new BorderLayout());
        panelBoard.setBackground(new Color(214, 214, 214));
        panelMonoPoly = new MonoLakeBoardPanel(this.jumlahPlayer, warnaPlayer);
        panelMonoPoly.setOnPetakDiklik(index -> {
            model.Petak p = panelMonoPoly.getPetak(index);
            if (p != null) {
                new DialogInfoPetak(frame, p).setVisible(true);
            }
        });
        panelBoard.add(panelMonoPoly);

        for (int x = 0; x < 6; x++) {
            dadu[x] = new ImageIcon("asset/" + (x + 1) + ".png");
        }

        // 2. Panel samping di sebelah kanan
        panelSamping = new JPanel(new GridBagLayout());
        panelSamping.setPreferredSize(new Dimension(300, 0));

        panelSampingAtas = new JPanel();
        panelSampingTengah = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 3));
        panelSampingBawah = new JPanel(new BorderLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.BOTH;

        gbc.gridy = 0;
        gbc.weighty = 0.05;
        panelSamping.add(panelSampingAtas, gbc);

        gbc.gridy = 1;
        gbc.weighty = 0.65;
        panelSamping.add(panelSampingTengah, gbc);

        gbc.gridy = 2;
        gbc.weighty = 0.30;
        panelSamping.add(panelSampingBawah, gbc);

        // Tombol kembali
        kembali = new JButton("Kembali");
        kembali.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(
                frame,
                "Apakah Anda yakin ingin keluar?",
                "Warning",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            if (result == JOptionPane.OK_OPTION) {
                hentikanThreadAktif();
                this.frame.bukaKMainMenu();
            }
        });
        panelSampingAtas.add(kembali);
        JButton tombolRiwayat = new JButton("Riwayat DB");
        tombolRiwayat.addActionListener(e -> this.frame.bukaRiwayat());
        panelSampingAtas.add(tombolRiwayat);

        // Buat card pemain sesuai jumlahnya
        for (int i = 0; i < this.jumlahPlayer; i++) {
            String nama = namaPlayer != null && i < namaPlayer.length
                ? namaPlayer[i]
                : "Player " + (i + 1);
            panelPlayer[i] = buatCardPlayer(i, nama, "$2.500");
            panelSampingTengah.add(panelPlayer[i]);
        }

            areaLog = new JTextArea(7, 20);
            areaLog.setEditable(false);
            areaLog.setLineWrap(true);
            areaLog.setWrapStyleWord(true);
            JScrollPane scroll = new JScrollPane(areaLog);
            scroll.setBorder(BorderFactory.createTitledBorder("Log Aktivitas"));
            panelSampingBawah.add(scroll);

        this.idSessionAktif = sessionDAO.buatSesi("MONOPOLI", null, this.jumlahPlayer);

        perbaruiTampilanGiliran();
        tulisLog("=== MONOPOLI SESI #" + idSessionAktif + " ===");
        tulisLog("Giliran pertama: " + labelNama[pemainAktif].getText());

            add(panelBoard, BorderLayout.CENTER);
            add(panelSamping, BorderLayout.EAST);
        }

    private JPanel buatCardPlayer(int i, String nama, String uang) {
        Color warna = warnaPlayer[i % warnaPlayer.length];

        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(280, 100));
        card.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));


        for (int x = 0; x < 6; x++) {
            dadu[x] = new ImageIcon("asset/" + (x + 1) + ".png");
        }

        labelDadu1[i] = new JLabel(dadu[0], SwingConstants.CENTER);
        labelDadu2[i] = new JLabel(dadu[0], SwingConstants.CENTER);


        JPanel panelDadu = new JPanel(new GridLayout(2, 1, 0, 8));
        panelDadu.setPreferredSize(new Dimension(54, 0));
        panelDadu.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panelDadu.setBackground(warna.darker());
        panelDadu.add(labelDadu1[i]);
        panelDadu.add(labelDadu2[i]);

        // TENGAH: info pemain
        labelNama[i] = new JLabel(nama);
        labelNama[i].setFont(new Font("Arial", Font.BOLD, 18));
        labelUang[i] = new JLabel(uang);
        labelBebas[i] = new JLabel("Bebas Penjara : 0");
        labelProperti[i] = new JLabel("Properti : 0");

        for (JLabel l : new JLabel[]{labelNama[i], labelUang[i], labelBebas[i], labelProperti[i]}) {
            l.setForeground(Color.WHITE);
        }

        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
        panelInfo.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 5));
        panelInfo.setBackground(warna);
        panelInfo.add(labelNama[i]);
        panelInfo.add(labelUang[i]);
        panelInfo.add(Box.createVerticalStrut(8));
        panelInfo.add(labelBebas[i]);
        panelInfo.add(labelProperti[i]);

        // KANAN: 2 tombol atas-bawah
        tombolKocok[i] = new JButton("Kocok");
        tombolCek[i] = new JButton("Properti");

        final int idx = i;
        pemain[i] = new MonopolyPlayer(nama, "Bidak " + (i + 1), warna, MonopolyPlayer.MODAL_AWAL);
        tombolKartu[i] = new JButton("Pakai Kartu");
        tombolKartu[i].setMargin(new Insets(1, 2, 1, 2));
        tombolKartu[i].setVisible(false);
        tombolKartu[i].addActionListener(e -> pakaiKartu(idx));
        tombolKocok[i].addActionListener(e -> kocokDadu(idx));
        tombolCek[i].addActionListener(e -> bukaDaftarProperti(idx));

        tombolKocok[i].setMargin(new Insets(2, 6, 2, 6));
        tombolCek[i].setMargin(new Insets(2, 6, 2, 6));

        JPanel panelTombol = new JPanel(new GridLayout(3, 1, 0, 4));
        panelTombol.setBackground(warna);
        panelTombol.setPreferredSize(new Dimension(92, 0));
        panelTombol.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 8));
        panelTombol.add(tombolKocok[i]);
        panelTombol.add(tombolKartu[i]);
        panelTombol.add(tombolCek[i]);

        card.add(panelDadu, BorderLayout.WEST);
        card.add(panelInfo, BorderLayout.CENTER);
        card.add(panelTombol, BorderLayout.EAST);
        return card;
    }

    private void kocokDadu(int idx) {
        if (sedangAnimasi || idx != pemainAktif) {
            return;
        }
        sedangAnimasi = true;
        tombolKocok[idx].setEnabled(false);
        tombolKartu[idx].setEnabled(false);

        daduThreadAktif = new DaduThread(
            (d1, d2) -> {
                labelDadu1[idx].setIcon(dadu[d1 - 1]);
                labelDadu2[idx].setIcon(dadu[d2 - 1]);
            },
            (d1, d2) -> {
                labelDadu1[idx].setIcon(dadu[d1 - 1]);
                labelDadu2[idx].setIcon(dadu[d2 - 1]);
                boolean kembar = (d1 == d2);
                totalDaduTerakhir = d1 + d2;
                tulisLog(labelNama[idx].getText() + " dapat dadu " + d1 + " + " + d2 + " = " + (d1 + d2));
                if (pemain[idx].isDiPenjara()) {
                    lemparDiPenjara(idx, d1 + d2, kembar);
                    return;
                }
                if (kembar) {
                    pemain[idx].tambahDoubles();
                } else {
                    pemain[idx].resetDoubles();
                }
                if (pemain[idx].getJumlahDoublesBerturut() >= 3) {
                    pemain[idx].masukPenjara();
                    panelMonoPoly.setPosisiPlayer(idx, MonopolyPlayer.POSISI_PENJARA);
                    tulisLog(labelNama[idx].getText() + " dapat dadu kembar 3 kali, masuk penjara!");
                    sedangAnimasi = false;
                    gantiGiliran();
                    perbaruiTampilanGiliran();
                } else {
                    gerakkanBidak(idx, d1 + d2, kembar);
                }
            }
        );
        daduThreadAktif.start();
    }

    private void updateGiliran() {
        for (int i = 0; i < jumlahPlayer; i++) {
            boolean giliranAktif = i == pemainAktif;
            panelPlayer[i].setBorder(BorderFactory.createLineBorder(
                giliranAktif ? Color.YELLOW : Color.BLACK,
                giliranAktif ? 3 : 2
            ));
            tombolKocok[i].setVisible(giliranAktif);
            tombolCek[i].setVisible(giliranAktif);
        }
    }

    private void tulisLog(String teks) {
        areaLog.append(teks + "\n");
        areaLog.setCaretPosition(areaLog.getDocument().getLength());
    }

    private void perbaruiTampilanGiliran() {
        for (int i = 0; i < this.jumlahPlayer; i++) {
            MonopolyPlayer p = pemain[i];
            boolean giliranAktif = (i == pemainAktif && !gameSelesai && !p.isBangkrut());
            panelPlayer[i].setBorder(BorderFactory.createLineBorder(
                giliranAktif ? Color.YELLOW : Color.BLACK,
                giliranAktif ? 3 : 2
            ));
            tombolKocok[i].setVisible(giliranAktif);
            tombolKocok[i].setEnabled(giliranAktif && !sedangAnimasi);
            tombolCek[i].setVisible(!p.isBangkrut());
            tombolCek[i].setEnabled(!sedangAnimasi);

            tombolKartu[i].setVisible(giliranAktif && p.isDiPenjara() && p.isPunyaKartuBebasPenjara());
            tombolKartu[i].setEnabled(!sedangAnimasi);
            labelBebas[i].setText("Bebas Penjara : " + (p.isPunyaKartuBebasPenjara() ? 1 : 0));
            labelProperti[i].setText("Properti : " + p.getDaftarAset().size());
            String tag = p.isBangkrut() ? " (BANGKRUT)" : (p.isDiPenjara() ? " (PENJARA)" : "");
            labelUang[i].setText(DialogProperti.formatDolar(p.getUang()) + tag);
        }
    }

    public int getIdSessionAktif() {
        return idSessionAktif;
    }

    private void bukaDaftarProperti(int idx) {
        if (sedangAnimasi || pemain[idx].isBangkrut()) return;
        DialogProperti.tampilkanDaftarProperti(
            frame,
            pemain[idx],
            bank,
            panelMonoPoly.getSemuaPetak(),
            aset -> {
                simpanKeDatabaseAsync(aset);
                tulisLog("Update " + aset.getNama() + " milik " + pemain[idx].getNama() + " disimpan ke DB.");
                perbaruiTampilanGiliran();
            }
        );
        perbaruiTampilanGiliran();
    }

    private void simpanKeDatabaseAsync(PetakAset aset) {
        new Thread(new SimpanTransaksiTask(idSessionAktif, aset, null), "SimpanTransaksiThread").start();
    }

    private void pakaiKartu(int idx) {
        if (sedangAnimasi || idx != pemainAktif || !pemain[idx].gunakanKartuBebasPenjara()) {
            return;
        }
        tulisLog(labelNama[idx].getText() + " memakai kartu dan bebas. Silakan kocok dadu.");
        perbaruiTampilanGiliran();
    }

    private void lemparDiPenjara(int idx, int langkah, boolean kembar) {
        MonopolyPlayer p = pemain[idx];
        String nama = labelNama[idx].getText();
        p.tambahGiliranDiPenjara();
        if (kembar) {
            tulisLog(nama + " dapat dadu kembar, bebas dari penjara!");
        } else if (p.getGiliranDiPenjara() >= 3) {
            tulisLog(nama + " gagal 3 kali, wajib bayar denda $" + MonopolyPlayer.DENDA_PENJARA + ".");
            if (!tagih(idx, MonopolyPlayer.DENDA_PENJARA, null)) {
                p.keluarPenjara();
                sedangAnimasi = false;
                if (!cekPemenang()) {
                    gantiGiliran();
                }
                perbaruiTampilanGiliran();
                return;
            }
        } else {
            tulisLog(nama + " tetap di penjara (percobaan " + p.getGiliranDiPenjara() + "/3).");
            sedangAnimasi = false;
            gantiGiliran();
            perbaruiTampilanGiliran();
            return;
        }
        p.keluarPenjara();
        gerakkanBidak(idx, langkah, false);
    }

    private void gantiGiliran() {
        pemain[pemainAktif].resetDoubles();
        int cek = 0;
        do {
            pemainAktif = (pemainAktif + 1) % jumlahPlayer;
            cek++;
        } while (pemain[pemainAktif].isBangkrut() && cek <= jumlahPlayer);
        tulisLog("Giliran: " + labelNama[pemainAktif].getText());
    }

    private void prosesMendaratDiPetak(int idx, int posisi) {
        MonopolyPlayer p = pemain[idx];
        p.setPosisi(posisi);
        Petak petak = panelMonoPoly.getPetak(posisi);
        if (petak == null) return;

        if (petak instanceof PetakAset) {
            PetakAset aset = (PetakAset) petak;
            if (aset.bisaDibeli()) {
                boolean beli = DialogProperti.tampilkanBeli(frame, aset, p);
                if (beli && aset.beliProperti(p)) {
                    panelMonoPoly.setPemilik(aset.getNomorPetak(), idx);
                    simpanKeDatabaseAsync(aset);
                    tulisLog(p.getNama() + " membeli " + aset.getNama() + " (" + DialogProperti.formatDolar(aset.getHarga()) + ").");
                } else {
                    tulisLog(p.getNama() + " menolak membeli. LELANG dibuka!");
                    DialogProperti.HasilLelang hl = DialogProperti.tampilkanLelang(frame, aset, pemain);
                    if (hl != null && aset.beliDenganHarga(hl.pemenang, hl.harga)) {
                        int idxMenang = cariIndexPemain(hl.pemenang);
                        panelMonoPoly.setPemilik(aset.getNomorPetak(), idxMenang);
                        simpanKeDatabaseAsync(aset);
                        tulisLog("LELANG dimenangkan " + hl.pemenang.getNama() + " (" + DialogProperti.formatDolar(hl.harga) + ").");
                    } else {
                        tulisLog("Tidak ada penawar, " + aset.getNama() + " tetap milik Bank.");
                    }
                }
            } else if (aset.getOwner() != p && !aset.isTerhipotek()) {
                int sewa = aset.hitungSewa(totalDaduTerakhir, panelMonoPoly.getSemuaPetak());
                MonopolyPlayer pemilik = aset.getOwner();
                tulisLog(p.getNama() + " kena sewa " + DialogProperti.formatDolar(sewa) + " ke " + pemilik.getNama() + ".");
                tagih(idx, sewa, pemilik);
            }
        } else if (petak instanceof PetakPajak) {
            int biaya = ((PetakPajak) petak).getPajak();
            tulisLog(p.getNama() + " kena " + petak.getNama() + " " + DialogProperti.formatDolar(biaya) + ".");
            tagih(idx, biaya, null);
        } else if (petak instanceof PetakKartu) {
            Kartu[] dek = (posisi == 7 || posisi == 22 || posisi == 36)
                ? KartuKesempatan.buatKartuDanaUmum()
                : KartuDanaUmum.buatKartuDanaUmum();
            if (dek != null && dek.length > 0) {
                Kartu kartu = dek[acak.nextInt(dek.length)];
                String efek = kartu.efekKartu(p);
                int posisiBaru = p.getPosisi();
                panelMonoPoly.setPosisiPlayer(idx, posisiBaru);
                tulisLog(efek.replace("\n", " "));
                JOptionPane.showMessageDialog(this, efek, "Kartu " + kartu.getKategori(), JOptionPane.INFORMATION_MESSAGE);

                int tagihan = kartu.hitungTagihan(p);
                if (tagihan > 0) {
                    tagih(idx, tagihan, null);
                } else if (posisiBaru != posisi && !p.isDiPenjara()) {
                    tulisLog(p.getNama() + " pindah ke " + panelMonoPoly.getNamaPetak(posisiBaru));
                    prosesMendaratDiPetak(idx, posisiBaru);
                }
            }
        } else if (posisi == 30) {
            p.masukPenjara();
            panelMonoPoly.setPosisiPlayer(idx, MonopolyPlayer.POSISI_PENJARA);
            tulisLog(p.getNama() + " masuk penjara!");
        }
    }
    
    private boolean tagih(int idx, int jumlah, MonopolyPlayer kreditur) {
        MonopolyPlayer p = pemain[idx];
        boolean lunas = pastikanDana(idx, jumlah);
        int bayar = lunas ? jumlah : p.getUang();
        p.kurangiUang(bayar);
        if (kreditur != null) {
            kreditur.tambahUang(bayar);
        }
        if (lunas) {
            tulisLog(p.getNama() + " membayar " + DialogProperti.formatDolar(bayar) + ".");
        } else {
            tanganiKebangkrutan(idx, kreditur);
        }
        perbaruiTampilanGiliran();
        return lunas;
    }

    private boolean pastikanDana(int idx, int jumlah) {
        MonopolyPlayer p = pemain[idx];
        while (p.getUang() < jumlah) {
            // Seluruh aset pun tidak cukup: langsung bangkrut
            if (p.hitungTotalKekayaan() < jumlah) {
                return false;
            }
            Object[] pilihan = {"Kelola Properti", "Nyatakan Bangkrut"};
            int jawab = JOptionPane.showOptionDialog(
                this,
                p.getNama() + " harus membayar " + DialogProperti.formatDolar(jumlah)
                    + ", saldo " + DialogProperti.formatDolar(p.getUang())
                    + ".\nJual bangunan atau hipotekkan properti untuk melunasi.",
                "Uang Tidak Cukup",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null, pilihan, pilihan[0]
            );
            if (jawab == 1) {
                return false;
            }
            DialogProperti.tampilkanDaftarProperti(
                frame, p, bank, panelMonoPoly.getSemuaPetak(),
                aset -> simpanKeDatabaseAsync(aset)
            );
        }
        return true;
    }

    private int cariIndexPemain(MonopolyPlayer target) {
        for (int i = 0; i < jumlahPlayer; i++) {
            if (pemain[i] == target) return i;
        }
        return -1;
    }

    private void tanganiKebangkrutan(int idx, MonopolyPlayer kreditur) {
        MonopolyPlayer bangkrut = pemain[idx];
        bangkrut.setBangkrut(true);
        int idxKreditur = (kreditur == null) ? -1 : cariIndexPemain(kreditur);
        for (PetakAset aset : new ArrayList<>(bangkrut.getDaftarAset())) {
            if (aset instanceof PetakNegara) {
                ((PetakNegara) aset).resetBangunan(bank);
            }
            aset.lepasKepemilikan();
            if (kreditur != null) {
                aset.setOwner(kreditur);
                kreditur.tambahAset(aset);
            }
            panelMonoPoly.setPemilik(aset.getNomorPetak(), idxKreditur);
            simpanKeDatabaseAsync(aset);
        }
        tulisLog("!!! " + bangkrut.getNama() + " BANGKRUT!");
        JOptionPane.showMessageDialog(this, bangkrut.getNama() + " dinyatakan BANGKRUT!", "Bangkrut", JOptionPane.WARNING_MESSAGE);
    }

    private boolean cekPemenang() {
        List<MonopolyPlayer> aktif = new ArrayList<>();
        for (MonopolyPlayer mp : pemain) {
            if (!mp.isBangkrut()) aktif.add(mp);
        }
        if (aktif.size() == 1) {
            MonopolyPlayer pemenang = aktif.get(0);
            gameSelesai = true;
            sedangAnimasi = false;
            sessionDAO.updatePemenang(idSessionAktif, pemenang.getNama());
            tulisLog("=== PEMENANG: " + pemenang.getNama() + " ===");
            perbaruiTampilanGiliran();
            JOptionPane.showMessageDialog(
                this,
                "Selamat! " + pemenang.getNama() + " memenangkan Monopoli!\nSaldo akhir: " + DialogProperti.formatDolar(pemenang.getUang()),
                "Permainan Selesai",
                JOptionPane.INFORMATION_MESSAGE
            );
            return true;
        }
        return false;
    }

    private void hentikanThreadAktif() {
        if (daduThreadAktif != null && daduThreadAktif.isAlive()) {
            daduThreadAktif.batalkan();
        }
        if (gerakThreadAktif != null && gerakThreadAktif.isAlive()) {
            gerakThreadAktif.batalkan();
        }
        sedangAnimasi = false;
    }

 private void gerakkanBidak(int idx, int langkah, boolean kembar) {
        List<Integer> rute = new ArrayList<>();
        int pos = panelMonoPoly.getPosisiPlayer(idx);
        for (int i = 1; i <= langkah; i++) {
            pos = (pos + 1) % MonoLakeBoardPanel.JUMLAH_PETAK;
            rute.add(pos);
        }

        gerakThreadAktif = new GerakBidakThread(
            rute,
            150,
            posisiBaru -> panelMonoPoly.setPosisiPlayer(idx, posisiBaru),
            () -> {
                sedangAnimasi = false;
                try {
                    String nama = labelNama[idx].getText();
                    int posisiAkhir = panelMonoPoly.getPosisiPlayer(idx);
                    if (posisiAkhir < langkah) {
                        pemain[idx].tambahUang(MonopolyPlayer.GAJI_START);
                        tulisLog(nama + " melewati START (+$" + MonopolyPlayer.GAJI_START + ")");
                    }
                    tulisLog(nama + " berhenti di " + panelMonoPoly.getNamaPetak(posisiAkhir));
                    prosesMendaratDiPetak(idx, posisiAkhir);
                    if (cekPemenang()) {
                        return;
                    }
                    if (kembar && !pemain[idx].isDiPenjara() && !pemain[idx].isBangkrut()) {
                        tulisLog(nama + " dapat dadu kembar, lempar lagi!");
                    } else {
                        gantiGiliran();
                    }
                } finally {
                    perbaruiTampilanGiliran();
                }
            }
        );
        gerakThreadAktif.start();
    }
}