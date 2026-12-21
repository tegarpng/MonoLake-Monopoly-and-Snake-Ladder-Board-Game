import javax.swing.*;
import java.awt.*;

public class MonoPolyMenu extends JPanel {
	private static final int MIN_PLAYER = 2;
	private static final int MAX_PLAYER = 4;
	private MonoPolyBoard monoPolyBoard;

	private GridBagConstraints c;
	private JLabel labelJudul;
	private JButton tombolKembali;
	private JButton tombolWith2Player;
	private JButton tombolWith3Player;
	private JButton tombolWith4Player;
	private JPanel panelPilihan;
	private JPanel panelKartu2;
	private JPanel panelKartu3;
	private JPanel panelKartu4;
	private Main frame;

	// nilai terakhir yang dikembalikan oleh tombol
	private int jumlahPlayerDipilih;

	public MonoPolyMenu(Main frame) {
		this.frame = frame;

		setLayout(new GridBagLayout());
		c = new GridBagConstraints();

		// ===== Baris 0: tombol kembali (kiri atas) =====
		tombolKembali = new JButton("Kembali");
		tombolKembali.addActionListener(e -> {
			this.frame.bukaKMainMenu();
		});
		c.gridx = 0;
		c.gridy = 0;
		c.gridwidth = 3;
		c.weightx = 1;
		c.weighty = 0;
		c.fill = GridBagConstraints.NONE;
		c.insets = new Insets(12, 12, 0, 12);
		add(tombolKembali, c);

		// ===== Baris 1: judul =====
		labelJudul = new JLabel("Monopoly - Pilih Jumlah Pemain", SwingConstants.CENTER);
		labelJudul.setFont(new Font("Helvetica", Font.BOLD, 24));
		c.gridx = 0;
		c.gridy = 1;
		c.gridwidth = 3;
		c.weightx = 1;
		c.weighty = 0.15;
		c.fill = GridBagConstraints.HORIZONTAL;
		c.insets = new Insets(8, 12, 8, 12);
		add(labelJudul, c);

		tombolWith2Player = new JButton("GO");
		tombolWith3Player = new JButton("GO");
		tombolWith4Player = new JButton("GO");

		// ===== Baris 2: tiga kartu pilihan =====
		tombolWith2Player.addActionListener(e -> {
			setJumlahPlayerDipilih(2);
			this.frame.bukaInputNama(jumlahPlayerDipilih);
		});
		tombolWith3Player.addActionListener(e -> {
			setJumlahPlayerDipilih(3);
			this.frame.bukaInputNama(jumlahPlayerDipilih);
		});
		tombolWith4Player.addActionListener(e -> {
			setJumlahPlayerDipilih(4);
			this.frame.bukaInputNama(jumlahPlayerDipilih);
		});

		panelKartu2 = buatKartu("2 Player", "Duel cepat 1 lawan 1. Cocok untuk sesi singkat dan adu strategi langsung.",
				new Color(215, 69, 69), tombolWith2Player);
		panelKartu3 = buatKartu("3 Player", "Dinamika negosiasi lebih ramai dengan keseimbangan modal dan properti.",
				new Color(69, 130, 215), tombolWith3Player);
		panelKartu4 = buatKartu("4 Player", "Pengalaman klasik penuh. Lelang, pajak, dan perebutan blok lebih kompetitif.",
				new Color(69, 180, 100), tombolWith4Player);

		// pilihan jumlah pemain disusun dengan GridLayout (1 baris, 3 kolom sama lebar)
		panelPilihan = new JPanel(new GridLayout(1, 3, 24, 0));
		panelPilihan.add(panelKartu2);
		panelPilihan.add(panelKartu3);
		panelPilihan.add(panelKartu4);

		c.gridx = 0;
		c.gridy = 2;
		c.gridwidth = 3;
		c.weightx = 1;
		c.weighty = 1;
		c.fill = GridBagConstraints.BOTH;
		c.insets = new Insets(12, 12, 24, 12);
		add(panelPilihan, c);
	}

	private JPanel buatKartu(String judul, String deskripsi, Color warnaAksen, JButton tombol) {
		JPanel kartu = new JPanel(new GridBagLayout());
		kartu.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(warnaAksen, 3, true),
				BorderFactory.createEmptyBorder(16, 16, 16, 16)));

		GridBagConstraints k = new GridBagConstraints();
		k.gridx = 0;
		k.weightx = 1;
		k.fill = GridBagConstraints.HORIZONTAL;

		JLabel labelJudulKartu = new JLabel(judul, SwingConstants.CENTER);
		labelJudulKartu.setFont(new Font("Helvetica", Font.BOLD, 20));
		labelJudulKartu.setForeground(Color.WHITE);
		labelJudulKartu.setBackground(warnaAksen);
		labelJudulKartu.setOpaque(true);
		k.gridy = 0;
		k.weighty = 0;
		k.insets = new Insets(0, 0, 8, 0);
		kartu.add(labelJudulKartu, k);

		JLabel labelDeskripsi = new JLabel(deskripsi,SwingConstants.CENTER);
		k.gridy = 1;
		k.weighty = 1; // sisa ruang vertikal untuk deskripsi, tombol tetap di bawah
		k.fill = GridBagConstraints.BOTH;
		k.insets = new Insets(0, 0, 12, 0);
		kartu.add(labelDeskripsi, k);

		k.gridy = 2;
		k.weighty = 0;
		k.fill = GridBagConstraints.HORIZONTAL;
		k.insets = new Insets(0, 0, 0, 0);
		kartu.add(tombol, k);

		return kartu;
	}

	public int getJumlahPlayerDipilih() {
		return jumlahPlayerDipilih;
	}

	public void setJumlahPlayerDipilih(int jumlahPemain) {
		this.jumlahPlayerDipilih = jumlahPemain;
	}
}