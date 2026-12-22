import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;

/**
 * Kumpulan dialog transaksi Monopoli: Beli Properti, Lelang, dan Daftar/Kelola Properti Pemain.
 */
public class DialogProperti {

    public static class HasilLelang {
        public final MonopolyPlayer pemenang;
        public final int harga;

        public HasilLelang(MonopolyPlayer pemenang, int harga) {
            this.pemenang = pemenang;
            this.harga = harga;
        }
    }

    public static String formatDolar(int nilai) {
        return String.format("$%,d", nilai).replace(',', '.');
    }

    /** Dialog Beli Properti saat mendarat di tanah kosong. Mengembalikan true jika pemain membeli. */
    public static boolean tampilkanBeli(Frame owner, PetakAset aset, MonopolyPlayer player) {
        final boolean[] dibeli = {false};
        JDialog dlg = new JDialog(owner, "Beli Properti — " + aset.getNama(), true);
        dlg.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(new Color(224, 228, 232));
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        JLabel lblJudul = new JLabel("#" + aset.getNomorPetak() + "  " + aset.getNama());
        lblJudul.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        header.add(lblJudul, BorderLayout.WEST);

        JPanel badge = new JPanel();
        badge.setBackground(aset.getWarnaHeader());
        badge.setPreferredSize(new Dimension(34, 22));
        badge.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        header.add(badge, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBackground(Color.WHITE);
        isi.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(190, 200, 210)),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        tambahBaris(isi, "Jenis", aset.getJenisProperti());
        tambahBaris(isi, "Harga Beli", formatDolar(aset.getHarga()));
        tambahBaris(isi, "Nilai Hipotek (50%)", formatDolar(aset.getNilaiHipotek()));
        tambahBaris(isi, "Tebus Hipotek (+10%)", formatDolar(aset.getNilaiTebus()));
        isi.add(Box.createVerticalStrut(6));

        if (aset instanceof PetakNegara) {
            PetakNegara pn = (PetakNegara) aset;
            tambahBaris(isi, "Biaya Bangun / Unit", formatDolar(pn.getBiayaBangun()));
            tambahBaris(isi, "Sewa Tanah / Monopoli", formatDolar(pn.getSewaTanah()) + " / " + formatDolar(pn.getSewaMonopoli()));
            tambahBaris(isi, "Sewa 1–4 Rumah", formatDolar(pn.getSewaRumah(1)) + " – " + formatDolar(pn.getSewaRumah(4)));
            tambahBaris(isi, "Sewa 1 Hotel", formatDolar(pn.getSewaHotel()));
        } else if (aset instanceof PetakTransportasi) {
            tambahBaris(isi, "Tarif Sewa (1–4 Kartu)", "$250 / $500 / $1.000 / $2.000");
        } else if (aset instanceof PetakUtilitas) {
            tambahBaris(isi, "Tarif Sewa (1 / 2 Kartu)", "40x / 100x angka dadu");
        }
        isi.add(Box.createVerticalStrut(6));
        tambahBaris(isi, "Saldo " + player.getNama(), formatDolar(player.getUang()));
        root.add(isi, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);

        JButton btnBeli = new JButton("Beli (" + formatDolar(aset.getHarga()) + ")");
        btnBeli.setBackground(new Color(46, 160, 67));
        btnBeli.setForeground(Color.WHITE);
        btnBeli.setFocusPainted(false);
        btnBeli.setEnabled(player.getUang() >= aset.getHarga());
        btnBeli.addActionListener(e -> {
            dibeli[0] = true;
            dlg.dispose();
        });

        JButton btnTolak = new JButton("Tolak (Lelang)");
        btnTolak.setBackground(new Color(198, 40, 40));
        btnTolak.setForeground(Color.WHITE);
        btnTolak.setFocusPainted(false);
        btnTolak.addActionListener(e -> dlg.dispose());

        footer.add(btnBeli);
        footer.add(btnTolak);
        root.add(footer, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.pack();
        dlg.setSize(Math.max(420, dlg.getWidth() + 20), dlg.getHeight() + 18);
        dlg.setLocationRelativeTo(owner);
        dlg.setVisible(true);
        return dibeli[0];
    }

    /** Dialog Lelang jika pemain menolak membeli tanah kosong. */
    public static HasilLelang tampilkanLelang(Frame owner, PetakAset aset, MonopolyPlayer[] semuaPemain) {
        final HasilLelang[] hasil = {null};
        JDialog dlg = new JDialog(owner, "Lelang Properti — " + aset.getNama(), true);
        dlg.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(new Color(224, 228, 232));
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel judul = new JLabel("LELANG: " + aset.getNama() + " (Harga Papan " + formatDolar(aset.getHarga()) + ")");
        judul.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        root.add(judul, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 10));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JComboBox<MonopolyPlayer> comboPenawar = new JComboBox<>();
        for (MonopolyPlayer mp : semuaPemain) {
            if (mp != null && !mp.isBangkrut()) {
                comboPenawar.addItem(mp);
            }
        }
        comboPenawar.setRenderer((list, val, idx, sel, foc) ->
            new JLabel(val == null ? "" : val.getNama() + " (" + formatDolar(val.getUang()) + ")")
        );

        JSpinner spinTawaran = new JSpinner(new SpinnerNumberModel(Math.max(10, aset.getHarga() / 2), 10, 100000, 50));

        form.add(new JLabel("Penawar Tertinggi:"));
        form.add(comboPenawar);
        form.add(new JLabel("Nominal Tawaran ($):"));
        form.add(spinTawaran);
        root.add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);

        JButton btnSah = new JButton("Sahkan Pemenang");
        btnSah.setBackground(new Color(46, 160, 67));
        btnSah.setForeground(Color.WHITE);
        btnSah.setFocusPainted(false);
        btnSah.addActionListener(e -> {
            MonopolyPlayer mp = (MonopolyPlayer) comboPenawar.getSelectedItem();
            int nominal = (Integer) spinTawaran.getValue();
            if (mp == null || mp.getUang() < nominal) {
                JOptionPane.showMessageDialog(dlg, "Saldo penawar tidak mencukupi!");
                return;
            }
            hasil[0] = new HasilLelang(mp, nominal);
            dlg.dispose();
        });

        JButton btnBatal = new JButton("Tidak Ada Penawar");
        btnBatal.setBackground(new Color(198, 40, 40));
        btnBatal.setForeground(Color.WHITE);
        btnBatal.setFocusPainted(false);
        btnBatal.addActionListener(e -> dlg.dispose());

        footer.add(btnSah);
        footer.add(btnBatal);
        root.add(footer, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.pack();
        dlg.setSize(Math.max(420, dlg.getWidth() + 20), dlg.getHeight() + 14);
        dlg.setLocationRelativeTo(owner);
        dlg.setVisible(true);
        return hasil[0];
    }

    /** Dialog Daftar & Kelola Properti Pemain (Bangun Rumah/Hotel, Jual 1 Unit, Hipotek/Tebus). */
    public static void tampilkanDaftarProperti(Frame owner, MonopolyPlayer player, BankMonopoli bank,
                                               Petak[] semuaPetak, Consumer<PetakAset> onBerubah) {
        JDialog dlg = new JDialog(owner, "Daftar Properti — " + player.getNama(), true);
        dlg.setSize(620, 390);
        dlg.setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(new Color(224, 228, 232));
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel lblSaldo = new JLabel("Saldo: " + formatDolar(player.getUang())
            + "  |  Stok Bank: " + bank.getStokRumah() + " Rumah, " + bank.getStokHotel() + " Hotel");
        lblSaldo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblNama = new JLabel(player.getNama());
        lblNama.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        header.add(lblNama, BorderLayout.WEST);
        header.add(lblSaldo, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"No", "Jenis", "Nama Properti", "Bangunan", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        List<PetakAset> daftar = new ArrayList<>();

        Runnable muatUlang = () -> {
            model.setRowCount(0);
            daftar.clear();
            int no = 1;
            for (PetakAset a : player.getDaftarAset()) {
                daftar.add(a);
                String bgn = "-";
                if (a instanceof PetakNegara) {
                    PetakNegara pn = (PetakNegara) a;
                    bgn = pn.isAdaHotel() ? "1 Hotel" : (pn.getJumlahRumah() + " Rumah");
                }
                model.addRow(new Object[]{no++, a.getJenisProperti(), a.getNama(), bgn, a.isTerhipotek() ? "Hipotek" : "Aktif"});
            }
            lblSaldo.setText("Saldo: " + formatDolar(player.getUang())
                + "  |  Stok Bank: " + bank.getStokRumah() + " Rumah, " + bank.getStokHotel() + " Hotel");
        };
        muatUlang.run();

        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        footer.setOpaque(false);

        JButton btnBangun = new JButton("Bangun Rumah/Hotel");
        btnBangun.setBackground(new Color(46, 160, 67));
        btnBangun.setForeground(Color.WHITE);
        btnBangun.setFocusPainted(false);
        btnBangun.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(dlg, "Pilih properti dulu!"); return; }
            PetakAset a = daftar.get(row);
            if (!(a instanceof PetakNegara)) {
                JOptionPane.showMessageDialog(dlg, "Hanya Properti Negara yang bisa dibangun rumah/hotel.");
                return;
            }
            PetakNegara pn = (PetakNegara) a;
            if (pn.bangunUnit(bank, semuaPetak)) {
                muatUlang.run();
                if (onBerubah != null) onBerubah.accept(pn);
                JOptionPane.showMessageDialog(dlg, "Berhasil membangun di " + pn.getNama() + "!");
            } else {
                JOptionPane.showMessageDialog(dlg, "Gagal membangun (harus kuasai 1 komplek warna, bangun merata, saldo & stok bank cukup).");
            }
        });

        JButton btnJual = new JButton("Jual 1 Bangunan");
        btnJual.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(dlg, "Pilih properti dulu!"); return; }
            PetakAset a = daftar.get(row);
            if (a instanceof PetakNegara && ((PetakNegara) a).jualSatuUnit(bank)) {
                muatUlang.run();
                if (onBerubah != null) onBerubah.accept(a);
                JOptionPane.showMessageDialog(dlg, "1 unit bangunan terjual (50% biaya bangun).");
            } else {
                JOptionPane.showMessageDialog(dlg, "Properti ini belum memiliki bangunan untuk dijual.");
            }
        });

        JButton btnHipotek = new JButton("Hipotek / Tebus");
        btnHipotek.setBackground(new Color(106, 27, 154));
        btnHipotek.setForeground(Color.WHITE);
        btnHipotek.setFocusPainted(false);
        btnHipotek.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(dlg, "Pilih properti dulu!"); return; }
            PetakAset a = daftar.get(row);
            boolean ok = a.isTerhipotek() ? a.tebusHipotek() : a.hipotekkan();
            if (ok) {
                muatUlang.run();
                if (onBerubah != null) onBerubah.accept(a);
            } else {
                JOptionPane.showMessageDialog(dlg, a.isTerhipotek()
                    ? "Saldo tidak cukup untuk menebus (" + formatDolar(a.getNilaiTebus()) + ")."
                    : "Jual dulu semua bangunan sebelum menghipotekkan!");
            }
        });

        JButton btnTutup = new JButton("Tutup");
        btnTutup.setBackground(new Color(198, 40, 40));
        btnTutup.setForeground(Color.WHITE);
        btnTutup.setFocusPainted(false);
        btnTutup.addActionListener(e -> dlg.dispose());

        footer.add(btnBangun);
        footer.add(btnJual);
        footer.add(btnHipotek);
        footer.add(btnTutup);
        root.add(footer, BorderLayout.SOUTH);

        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private static void tambahBaris(JPanel parent, String kiri, String kanan) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));

        JLabel l1 = new JLabel(kiri);
        l1.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        JLabel l2 = new JLabel(kanan);
        l2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        l2.setForeground(new Color(23, 56, 89));

        row.add(l1, BorderLayout.WEST);
        row.add(l2, BorderLayout.EAST);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(row);
    }
}
