import javax.swing.*;
import java.awt.*;

public class Main_Menu extends JPanel {
	private static final Color BG_COLOR = new Color(241, 245, 249);
	private static final Color CARD_BG = Color.WHITE;
	private static final Color TEXT_DARK = new Color(15, 23, 42);
	private static final Color TEXT_MUTED = new Color(100, 116, 139);
	private static final Color BORDER_COLOR = new Color(203, 213, 225);
	private static final Color MONO_COLOR = new Color(215, 69, 69);
	private static final Color SNAKE_COLOR = new Color(22, 163, 74);
	private ImageIcon judul;

	private final Main frame;

	public Main_Menu(Main frame) {
		this.frame = frame;

		setLayout(new GridBagLayout());
		setBackground(BG_COLOR);
		setBorder(BorderFactory.createEmptyBorder(32, 48, 32, 48));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.weightx = 1;
		gbc.fill = GridBagConstraints.HORIZONTAL;

		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 28, 0);
		add(buatHeader(), gbc);

		gbc.gridy = 1;
		gbc.weighty = 1;
		gbc.fill = GridBagConstraints.BOTH;
		gbc.insets = new Insets(0, 0, 24, 0);
		add(buatAreaGame(), gbc);

		gbc.gridy = 2;
		gbc.weighty = 0;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(0, 0, 0, 0);
		add(buatFooter(), gbc);
	}

	private JPanel buatHeader() {
		JPanel panelAtas = new JPanel();
		panelAtas.setLayout(new BoxLayout(panelAtas, BoxLayout.Y_AXIS));
		panelAtas.setOpaque(false);

		judul = new ImageIcon("asset/judul.png");
		JLabel labellogo = new JLabel(judul);
		labellogo.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel labelJudul = new JLabel("MonoLake Board Game", SwingConstants.CENTER);
		labelJudul.setFont(new Font("SansSerif", Font.BOLD, 38));
		labelJudul.setForeground(TEXT_DARK);
		labelJudul.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel labelSubjudul = new JLabel("Pilih permainan papan untuk mulai bermain bersama teman", SwingConstants.CENTER);
		labelSubjudul.setFont(new Font("SansSerif", Font.PLAIN, 16));
		labelSubjudul.setForeground(TEXT_MUTED);
		labelSubjudul.setAlignmentX(Component.CENTER_ALIGNMENT);
		labelSubjudul.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

		panelAtas.add(labellogo);
		panelAtas.add(labelJudul);
		panelAtas.add(labelSubjudul);
		return panelAtas;
	}

	private JPanel buatAreaGame() {
		JPanel panelPlay = new JPanel(new GridLayout(1, 2, 32, 0));
		panelPlay.setOpaque(false);
		panelPlay.setPreferredSize(new Dimension(840, 340));

		JButton tombolMainMonopoly = buatTombolGame("Main Monopoly", MONO_COLOR);
		tombolMainMonopoly.addActionListener(e -> this.frame.bukaMonopoly());

		JButton tombolMainSnake = buatTombolGame("Main Snake", SNAKE_COLOR);
		tombolMainSnake.addActionListener(e -> this.frame.bukaSnake());

		panelPlay.add(buatKartuGame(
				"Monopoly",
				"Bangun properti, atur strategi sewa, dan kuasai papan.",
				MONO_COLOR,
				tombolMainMonopoly
		));

		panelPlay.add(buatKartuGame(
				"Snake Ladder",
				"Uji keberuntungan dadu, panjat tangga, dan hindari ular.",
				SNAKE_COLOR,
				tombolMainSnake
		));

		JPanel wrapper = new JPanel(new GridBagLayout());
		wrapper.setOpaque(false);
		wrapper.add(panelPlay);
		return wrapper;
	}

	private JPanel buatKartuGame(String nama, String deskripsi, Color warnaAksen, JButton tombol) {
		JPanel kartu = new JPanel(new BorderLayout(0, 18));
		kartu.setBackground(CARD_BG);
		kartu.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
						BorderFactory.createMatteBorder(8, 0, 0, 0, warnaAksen)),
				BorderFactory.createEmptyBorder(24, 28, 24, 28)
		));

		JPanel panelInfo = new JPanel();
		panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
		panelInfo.setOpaque(false);

		JLabel labelNama = new JLabel(nama, SwingConstants.CENTER);
		labelNama.setFont(new Font("SansSerif", Font.BOLD, 30));
		labelNama.setForeground(TEXT_DARK);
		labelNama.setAlignmentX(Component.CENTER_ALIGNMENT);

		JLabel labelDeskripsi = new JLabel(deskripsi, SwingConstants.CENTER);
		labelDeskripsi.setFont(new Font("SansSerif", Font.PLAIN, 16));
		labelDeskripsi.setForeground(TEXT_MUTED);
		labelDeskripsi.setAlignmentX(Component.CENTER_ALIGNMENT);
		labelDeskripsi.setBorder(BorderFactory.createEmptyBorder(24, 0, 0, 0));

		panelInfo.add(Box.createVerticalGlue());
		panelInfo.add(labelNama);
		panelInfo.add(labelDeskripsi);
		panelInfo.add(Box.createVerticalGlue());

		kartu.add(panelInfo, BorderLayout.CENTER);
		kartu.add(tombol, BorderLayout.SOUTH);

		return kartu;
	}

	private JButton buatTombolGame(String teks, Color warna) {
		JButton btn = new JButton(teks);
		btn.setFont(new Font("SansSerif", Font.BOLD, 16));
		btn.setForeground(Color.WHITE);
		btn.setBackground(warna);
		btn.setFocusPainted(false);
		btn.setBorderPainted(false);
		btn.setOpaque(true);
		btn.setPreferredSize(new Dimension(0, 52));
		btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return btn;
	}

	private JPanel buatFooter() {
		JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
		panelBawah.setOpaque(false);

		JLabel catatan = new JLabel("MonoLake Studio • Lokal Multiplayer");
		catatan.setFont(new Font("SansSerif", Font.PLAIN, 13));
		catatan.setForeground(TEXT_MUTED);
		panelBawah.add(catatan);

		JButton tombolRiwayat = new JButton("Riwayat & Data DB");
		tombolRiwayat.setFocusPainted(false);
		tombolRiwayat.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		tombolRiwayat.addActionListener(e -> this.frame.bukaRiwayat());
		panelBawah.add(tombolRiwayat);

		return panelBawah;
	}
}