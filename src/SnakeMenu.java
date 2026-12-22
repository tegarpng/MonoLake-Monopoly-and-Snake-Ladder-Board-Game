import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import model.SnakeMap;
import model.SnakeMapData;

public class SnakeMenu extends JPanel {
	private final Main frame;
	private final SnakeMap[] daftarMap = SnakeMapData.buatDaftarMap();
	private int mapDipilih = 0;

	public SnakeMenu(Main frame) {
		this.frame = frame;
		setLayout(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();

		// ===== Baris 0: tombol kembali + cara bermain =====
		JButton tombolKembali = new JButton("Kembali");
		tombolKembali.addActionListener(e -> this.frame.bukaKMainMenu());
		JButton tombolInfo = new JButton("Cara Bermain");
		tombolInfo.addActionListener(e -> tampilkanCaraBermain(this));
		JPanel panelAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		panelAtas.add(tombolKembali);
		panelAtas.add(tombolInfo);
		c.gridx = 0;
		c.gridy = 0;
		c.weightx = 1;
		c.weighty = 0;
		c.fill = GridBagConstraints.HORIZONTAL;
		c.insets = new Insets(12, 12, 0, 12);
		add(panelAtas, c);

		// ===== Baris 1: judul pilih map =====
		JLabel judulMap = new JLabel("Ular Tangga - Pilih Map", SwingConstants.CENTER);
		judulMap.setFont(new Font("Helvetica", Font.BOLD, 24));
		c.gridy = 1;
		c.insets = new Insets(8, 12, 4, 12);
		add(judulMap, c);

		// ===== Baris 2: 3 kartu map =====
		JPanel panelMap = new JPanel(new GridLayout(1, 3, 16, 0));
		ButtonGroup grup = new ButtonGroup();
		for (int i = 0; i < daftarMap.length; i++) {
			panelMap.add(buatKartuMap(i, grup));
		}
		c.gridy = 2;
		c.weighty = 1;
		c.fill = GridBagConstraints.BOTH;
		c.insets = new Insets(4, 12, 8, 12);
		add(panelMap, c);

		// ===== Baris 3: judul jumlah pemain =====
		JLabel judulPlayer = new JLabel("Pilih Jumlah Pemain (minimal 2)", SwingConstants.CENTER);
		judulPlayer.setFont(new Font("Helvetica", Font.BOLD, 18));
		c.gridy = 3;
		c.weighty = 0;
		c.fill = GridBagConstraints.HORIZONTAL;
		c.insets = new Insets(4, 12, 4, 12);
		add(judulPlayer, c);

		// ===== Baris 4: 2 / 3 / 4 pemain =====
		JPanel panelPlayer = new JPanel(new GridLayout(1, 3, 16, 0));
		Color[] warna = Main.DEFAULT_WARNA_PLAYER;
		for (int n = 2; n <= 4; n++) {
			panelPlayer.add(buatKartuPlayer(n, warna[n - 2]));
		}
		c.gridy = 4;
		c.insets = new Insets(4, 12, 16, 12);
		add(panelPlayer, c);
	}

	private JPanel buatKartuMap(int index, ButtonGroup grup) {
		SnakeMap m = daftarMap[index];
		JPanel kartu = new JPanel(new GridBagLayout());
		kartu.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(Color.DARK_GRAY, 2, true),
				BorderFactory.createEmptyBorder(8, 8, 8, 8)));
		GridBagConstraints k = new GridBagConstraints();
		k.gridx = 0;
		k.weightx = 1;
		k.fill = GridBagConstraints.BOTH;

		SnakeBoardPanel preview = new SnakeBoardPanel(m, 0, null, true);
		preview.setPreferredSize(new Dimension(170, 170));
		k.gridy = 0;
		k.weighty = 1;
		kartu.add(preview, k);

		JLabel nama = new JLabel(m.getNama(), SwingConstants.CENTER);
		nama.setFont(new Font("Helvetica", Font.BOLD, 15));
		k.gridy = 1;
		k.weighty = 0;
		k.insets = new Insets(6, 0, 0, 0);
		kartu.add(nama, k);

		JLabel info = new JLabel("<html><div style='text-align:center'>" + m.getTingkat()
				+ " | " + m.getTangga().length + " tangga, " + m.getUlar().length + " ular<br>"
				+ m.getDeskripsi() + "</div></html>", SwingConstants.CENTER);
		k.gridy = 2;
		k.insets = new Insets(2, 0, 4, 0);
		kartu.add(info, k);

		JRadioButton pilih = new JRadioButton("Pilih map ini", index == mapDipilih);
		pilih.setHorizontalAlignment(SwingConstants.CENTER);
		pilih.addActionListener(e -> mapDipilih = index);
		grup.add(pilih);
		k.gridy = 3;
		k.insets = new Insets(0, 0, 0, 0);
		kartu.add(pilih, k);
		MouseAdapter klikKartu = new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				pilih.doClick();
			}
		};
		for (Component komponen : new Component[] {kartu, preview, nama, info}) {
			komponen.addMouseListener(klikKartu);
		}
		return kartu;
	}

	private JPanel buatKartuPlayer(int jumlah, Color warnaAksen) {
		JPanel kartu = new JPanel(new GridBagLayout());
		kartu.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(warnaAksen, 3, true),
				BorderFactory.createEmptyBorder(10, 16, 10, 16)));
		GridBagConstraints k = new GridBagConstraints();
		k.gridx = 0;
		k.weightx = 1;
		k.fill = GridBagConstraints.HORIZONTAL;

		JLabel judul = new JLabel(jumlah + " Player", SwingConstants.CENTER);
		judul.setFont(new Font("Helvetica", Font.BOLD, 18));
		judul.setForeground(warnaAksen);
		k.gridy = 0;
		k.insets = new Insets(0, 0, 8, 0);
		kartu.add(judul, k);

		JButton go = new JButton("GO");
		go.addActionListener(e -> this.frame.bukaInputNamaSnake(mapDipilih, jumlah));
		k.gridy = 1;
		k.insets = new Insets(0, 0, 0, 0);
		kartu.add(go, k);
		return kartu;
	}

	/** Dialog info cara bermain, menang dan kalah. Dipakai di menu dan di dalam game. */
	public static void tampilkanCaraBermain(Component parent) {
		String teks =
			"CARA BERMAIN\n"
			+ "1. Pemain minimal 2 orang (maksimal 4).\n"
			+ "2. Semua bidak mulai dari START (di bawah papan).\n"
			+ "3. Pemain bergiliran menekan tombol \"Kocok\" miliknya. Hanya pemain yang\n"
			+ "    sedang giliran yang tombolnya aktif.\n"
			+ "4. Bidak berjalan sebanyak mata dadu (1 - 6), petak demi petak.\n"
			+ "5. Berhenti di kaki tangga: bidak naik ke ujung atas tangga.\n"
			+ "6. Berhenti di kepala ular: bidak turun ke ekor ular.\n"
			+ "7. Saat dadu dikocok atau bidak sedang naik tangga / turun ular, semua\n"
			+ "    tombol dinonaktifkan sampai gerakan selesai.\n"
			+ "8. Harus mendarat TEPAT di petak 100. Jika mata dadu melebihi petak 100,\n"
			+ "    bidak kembali ke START.\n\n"
			+ "MENANG & KALAH\n"
			+ "- MENANG: pemain pertama yang mendarat tepat di petak 100 (FINISH).\n"
			+ "- KALAH: semua pemain lain. Permainan langsung berakhir saat ada pemenang.";
		JTextArea area = new JTextArea(teks);
		area.setEditable(false);
		area.setOpaque(false);
		area.setFont(new Font("SansSerif", Font.PLAIN, 13));
		JOptionPane.showMessageDialog(parent, area, "Cara Bermain Ular Tangga", JOptionPane.INFORMATION_MESSAGE);
	}
}
