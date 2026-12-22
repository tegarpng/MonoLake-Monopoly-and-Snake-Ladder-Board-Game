import database.DatabaseHelper;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import thread.MuatRiwayatThread;

/**
 * Halaman Riwayat Sesi & Kepemilikan Properti dari Database MySQL.
 * Memuat data di background thread lewat MuatRiwayatThread agar UI tidak freeze.
 */
public class HalamanRiwayat extends JPanel {
    private final Main frame;
    private final DefaultTableModel modelSesi;
    private final DefaultTableModel modelProperti;
    private final JLabel labelStatus;
    private int idSessionTerakhir = 0;

    public HalamanRiwayat(Main frame) {
        this.frame = frame;
        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(236, 240, 244));
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel judul = new JLabel("Riwayat Permainan & Data Properti (Database)");
        judul.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 19));
        judul.setForeground(new Color(23, 56, 89));
        header.add(judul, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        JButton btnMuat = new JButton("Muat Ulang");
        btnMuat.addActionListener(e -> muatData(idSessionTerakhir));
        JButton btnKembali = new JButton("Kembali");
        btnKembali.addActionListener(e -> this.frame.bukaKMainMenu());
        kanan.add(btnMuat);
        kanan.add(btnKembali);
        header.add(kanan, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        modelSesi = new DefaultTableModel(
            new String[]{"ID Sesi", "Waktu Mulai", "Jenis Game", "Map", "Pemain", "Pemenang"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabelSesi = new JTable(modelSesi);
        tabelSesi.setRowHeight(24);
        JScrollPane spSesi = new JScrollPane(tabelSesi);
        spSesi.setBorder(BorderFactory.createTitledBorder("Riwayat Sesi Permainan (game_session)"));

        modelProperti = new DefaultTableModel(
            new String[]{"Petak", "Jenis", "Nama Properti", "Pemilik", "Harga", "Bangunan", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabelProperti = new JTable(modelProperti);
        tabelProperti.setRowHeight(24);
        JScrollPane spProp = new JScrollPane(tabelProperti);
        spProp.setBorder(BorderFactory.createTitledBorder("Kepemilikan Properti Sesi Monopoli Aktif (kepemilikan_properti)"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, spSesi, spProp);
        split.setDividerLocation(250);
        split.setResizeWeight(0.5);
        add(split, BorderLayout.CENTER);

        labelStatus = new JLabel("Status: " + DatabaseHelper.getStatusMode());
        labelStatus.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        add(labelStatus, BorderLayout.SOUTH);
    }

    public void muatData(int idSessionAktif) {
        this.idSessionTerakhir = idSessionAktif;
        labelStatus.setText("Memuat data dari database...");
        new MuatRiwayatThread(idSessionAktif, this::tampilkanHasil).start();
    }

    private void tampilkanHasil(List<Object[]> daftarSesi, List<Object[]> daftarProperti) {
        modelSesi.setRowCount(0);
        for (Object[] row : daftarSesi) {
            modelSesi.addRow(row);
        }
        modelProperti.setRowCount(0);
        for (Object[] row : daftarProperti) {
            modelProperti.addRow(row);
        }
        labelStatus.setText("Status: " + DatabaseHelper.getStatusMode()
            + "  |  Total Sesi: " + daftarSesi.size()
            + "  |  Properti Sesi Aktif: " + daftarProperti.size());
    }
}
