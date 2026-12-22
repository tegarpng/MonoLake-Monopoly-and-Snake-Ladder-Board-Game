import java.awt.*;
import javax.swing.*;
import model.*;


public class DialogInfoPetak extends JDialog {

    public DialogInfoPetak(Frame owner, Petak petak) {
        super(owner, "Rincian Petak — " + petak.getNama(), true);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(new Color(224, 228, 232));
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        // Header: Nama Petak + Kotak Warna (jika PetakAset)
        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        JLabel lblJudul = new JLabel("#" + petak.getNomorPetak() + "  " + petak.getNama());
        lblJudul.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        lblJudul.setForeground(new Color(33, 45, 58));
        header.add(lblJudul, BorderLayout.WEST);

        if (petak instanceof PetakAset) {
            JPanel badgeWarna = new JPanel();
            badgeWarna.setBackground(((PetakAset) petak).getWarnaHeader());
            badgeWarna.setPreferredSize(new Dimension(34, 22));
            badgeWarna.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            header.add(badgeWarna, BorderLayout.EAST);
        }
        root.add(header, BorderLayout.NORTH);

        // Panel isi rincian
        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBackground(Color.WHITE);
        isi.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(190, 200, 210)),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        if (petak instanceof PetakAset) {
            PetakAset aset = (PetakAset) petak;
            tambahBaris(isi, "Jenis", aset.getJenisProperti());
            tambahBaris(isi, "Pemilik", aset.getOwner() == null ? "Bank (Belum Dimiliki)" : aset.getOwner().getNama());
            tambahBaris(isi, "Status", aset.isTerhipotek() ? "Terhipotek" : "Aktif");
            tambahBaris(isi, "Harga Beli", formatDolar(aset.getHarga()));
            tambahBaris(isi, "Nilai Hipotek (50%)", formatDolar(aset.getNilaiHipotek()));
            tambahBaris(isi, "Tebus Hipotek (+10%)", formatDolar(aset.getNilaiTebus()));
            isi.add(Box.createVerticalStrut(8));

            JLabel lblSewa = new JLabel("Daftar Harga Sewa:");
            lblSewa.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            lblSewa.setForeground(new Color(23, 56, 89));
            lblSewa.setAlignmentX(Component.LEFT_ALIGNMENT);
            isi.add(lblSewa);
            isi.add(Box.createVerticalStrut(4));

            if (aset instanceof PetakNegara) {
                PetakNegara pn = (PetakNegara) aset;
                tambahBaris(isi, "Biaya Bangun / Unit", formatDolar(pn.getBiayaBangun()));
                tambahBaris(isi, "Sewa Tanah Kosong", formatDolar(pn.getSewaTanah()));
                tambahBaris(isi, "Sewa 1 Komplek (2x)", formatDolar(pn.getSewaMonopoli()));
                tambahBaris(isi, "Sewa 1 Rumah", formatDolar(pn.getSewaRumah(1)));
                tambahBaris(isi, "Sewa 2 Rumah", formatDolar(pn.getSewaRumah(2)));
                tambahBaris(isi, "Sewa 3 Rumah", formatDolar(pn.getSewaRumah(3)));
                tambahBaris(isi, "Sewa 4 Rumah", formatDolar(pn.getSewaRumah(4)));
                tambahBaris(isi, "Sewa 1 Hotel", formatDolar(pn.getSewaHotel()));
            } else if (aset instanceof PetakTransportasi) {
                tambahBaris(isi, "1 Kartu Transportasi", "$250");
                tambahBaris(isi, "2 Kartu Transportasi", "$500");
                tambahBaris(isi, "3 Kartu Transportasi", "$1.000");
                tambahBaris(isi, "4 Kartu Transportasi", "$2.000");
            } else if (aset instanceof PetakUtilitas) {
                tambahBaris(isi, "1 Kartu Utilitas", "40 x angka dadu");
                tambahBaris(isi, "2 Kartu Utilitas", "100 x angka dadu");
            }
        } else if (petak instanceof PetakPajak) {
            PetakPajak pj = (PetakPajak) petak;
            tambahBaris(isi, "Jenis", "Petak Pajak");
            tambahBaris(isi, "Biaya Pajak", formatDolar(pj.getPajak()));
            tambahBaris(isi, "Keterangan", "Dibayarkan ke kas permainan saat berhenti.");
        } else if (petak instanceof PetakKartu) {
            tambahBaris(isi, "Jenis", "Petak Kartu");
            tambahBaris(isi, "Nama", petak.getNama());
            tambahBaris(isi, "Keterangan", "Ambil 1 kartu " + petak.getNama() + " & jalankan efeknya.");
        } else if (petak instanceof PetakUjung) {
            tambahBaris(isi, "Jenis", "Petak Sudut Khusus");
            tambahBaris(isi, "Nama", petak.getNama());
            tambahBaris(isi, "Nomor Petak", "#" + petak.getNomorPetak());
        } else {
            tambahBaris(isi, "Nama Petak", petak.getNama());
            tambahBaris(isi, "Nomor Petak", "#" + petak.getNomorPetak());
        }

        root.add(isi, BorderLayout.CENTER);

        // Tombol Tutup
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        JButton btnTutup = new JButton("Tutup");
        btnTutup.setBackground(new Color(198, 40, 40));
        btnTutup.setForeground(Color.WHITE);
        btnTutup.setFocusPainted(false);
        btnTutup.addActionListener(e -> dispose());
        footer.add(btnTutup);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setSize(Math.max(420, getWidth() + 20), getHeight() + 24);
        setLocationRelativeTo(owner);
    }

    private void tambahBaris(JPanel parent, String kiri, String kanan) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));

        JLabel l1 = new JLabel(kiri);
        l1.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        l1.setForeground(new Color(33, 45, 58));

        JLabel l2 = new JLabel(kanan);
        l2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        l2.setForeground(new Color(23, 56, 89));

        row.add(l1, BorderLayout.WEST);
        row.add(l2, BorderLayout.EAST);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(row);
    }

    private String formatDolar(int nilai) {
        return String.format("$%,d", nilai).replace(',', '.');
    }
}
