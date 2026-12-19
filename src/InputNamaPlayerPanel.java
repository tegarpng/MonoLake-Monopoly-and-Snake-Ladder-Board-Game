import java.awt.*;
import javax.swing.*;

public class InputNamaPlayerPanel extends JPanel {
    private static final Color[] WARNA_PLAYER = {
        new Color(215, 69, 69),   // Player 1
        new Color(69, 130, 215),  // Player 2
        new Color(69, 180, 100),  // Player 3
        new Color(215, 170, 50)   // Player 4
    };

    private final int jumlahPlayer;
    private final String[] namaHasil;
    private int indexAktif = 0;

    private final JPanel indikatorWarna = new JPanel();
    private final JLabel labelJudul = new JLabel();
    private final JTextField fieldNama = new JTextField(18);
    private final JButton btnBatal = new JButton("Batal");
    private final JButton btnLanjut = new JButton("Lanjut");
    private MonoPolyMenu board;
    private final Main frame;
    private final java.util.function.Consumer<String[]> onSelesai;
    private final Runnable onBatal;

    /** Untuk Monopoly (perilaku lama tidak berubah). */
    public InputNamaPlayerPanel(Main frame, int jumlahPlayer) {
        this(frame, jumlahPlayer,
            nama -> frame.bukaBoardMonopoly(Math.max(2, Math.min(4, jumlahPlayer)), nama),
            frame::bukaMonopoly);
    }

    /** Versi umum: aksi saat selesai / batal ditentukan pemanggil (dipakai Ular Tangga). */
    public InputNamaPlayerPanel(Main frame, int jumlahPlayer,
                                java.util.function.Consumer<String[]> onSelesai, Runnable onBatal) {
        this.frame = frame;
        this.onSelesai = onSelesai;
        this.onBatal = onBatal;
        this.jumlahPlayer = Math.max(2, Math.min(4, jumlahPlayer));
        this.namaHasil = new String[this.jumlahPlayer];

        setLayout(new GridBagLayout());
        setBackground(new Color(235, 235, 235));

        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setPreferredSize(new Dimension(340, 175));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 60), 2),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        header.setOpaque(false);
        indikatorWarna.setPreferredSize(new Dimension(16, 22));
        indikatorWarna.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        labelJudul.setFont(new Font("SansSerif", Font.BOLD, 15));
        header.add(indikatorWarna);
        header.add(labelJudul);
        card.add(header, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(0, 6));
        tengah.setOpaque(false);
        tengah.add(new JLabel("Masukkan nama:"), BorderLayout.NORTH);
        fieldNama.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tengah.add(fieldNama, BorderLayout.CENTER);
        card.add(tengah, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        footer.add(btnBatal);
        footer.add(btnLanjut);
        card.add(footer, BorderLayout.SOUTH);

        add(card);

        btnBatal.addActionListener(e -> this.onBatal.run());
        btnLanjut.addActionListener(e -> simpanDanLanjut());
        fieldNama.addActionListener(e -> simpanDanLanjut());

        tampilkanStep(0);
    }

    private void tampilkanStep(int idx) {
        this.indexAktif = idx;
        indikatorWarna.setBackground(WARNA_PLAYER[idx % WARNA_PLAYER.length]);
        labelJudul.setText("Player " + (idx + 1) + " dari " + jumlahPlayer);
        fieldNama.setText("Player " + (idx + 1));
        btnLanjut.setText(idx == jumlahPlayer - 1 ? "Mulai" : "Lanjut");
    }

    private void simpanDanLanjut() {
        String teks = fieldNama.getText().trim();
        namaHasil[indexAktif] = teks.isEmpty() ? "Player " + (indexAktif + 1) : teks;

        if (indexAktif < jumlahPlayer - 1) {
            tampilkanStep(indexAktif + 1);
        } else {
            this.onSelesai.accept(namaHasil);
        }
    }
}