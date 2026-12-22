import database.DatabaseHelper;
import java.awt.*;
import javax.swing.*;

public class Main extends JFrame {
	private CardLayout cardLayout;
	private JPanel panelUtama;
	private Main_Menu halaman;
	private MonoPolyMenu halamanMonopoly;
	private MonoPolyBoard boardMonopoly;
	private MonoLakeBoardPanel boardMonopolyPanel;
	private SnakeMenu halamanSnake;
	private SnakeGameBoard boardSnake;
	private InputNamaPlayerPanel halamanInputNama;
	private HalamanRiwayat halamanRiwayat;
	private volatile Thread threadMasukGame;

	static final Color[] DEFAULT_WARNA_PLAYER = {
		new Color(215, 69, 69),   // Player 1: merah
		new Color(69, 130, 215),  // Player 2: biru
		new Color(69, 180, 100),  // Player 3: hijau
		new Color(215, 170, 50)   // Player 4: kuning
	};

	public Main() {
		DatabaseHelper.siapkanDatabase();

		cardLayout = new CardLayout();
		panelUtama = new JPanel();
		panelUtama.setLayout(cardLayout);

		halaman = new Main_Menu(this);
		halamanMonopoly = new MonoPolyMenu(this);
		halamanSnake = new SnakeMenu(this);
		halamanRiwayat = new HalamanRiwayat(this);

		panelUtama.add(halaman, "main menu");
		panelUtama.add(halamanMonopoly, "monopoly");
		panelUtama.add(halamanSnake, "snake");
		panelUtama.add(halamanRiwayat, "riwayat");

		setTitle("Mono-Lake");
		setSize(960, 720);
		setResizable(true);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		add(panelUtama);
	}

	/** Menghentikan thread transisi game sebelumnya jika masih berjalan. */
	private void hentikanThreadMasukGame() {
		Thread t = threadMasukGame;
		if (t != null && t.isAlive()) {
			t.interrupt();
		}
	}

	public void bukaKMainMenu() {
		hentikanThreadMasukGame();
		cardLayout.show(panelUtama, "main menu");
	}

	public void bukaMonopoly() {
		cardLayout.show(panelUtama, "monopoly");
	}

	public void bukaBoardMonopoly(int jumlahPlayer, String[] namaPlayer) {
		hentikanThreadMasukGame();
		String[] salinanNama = (namaPlayer != null) ? namaPlayer.clone() : null;

		Thread t = new Thread(() -> {
			if (Thread.currentThread().isInterrupted()) {
				return;
			}
			SwingUtilities.invokeLater(() -> {
				if (boardMonopoly != null) {
					panelUtama.remove(boardMonopoly);
				}
				boardMonopoly = new MonoPolyBoard(this, jumlahPlayer, salinanNama);
				boardMonopolyPanel = new MonoLakeBoardPanel(jumlahPlayer, DEFAULT_WARNA_PLAYER);
				panelUtama.add(boardMonopoly, "monopoly-board");
				cardLayout.show(panelUtama, "monopoly-board");
				panelUtama.revalidate();
				panelUtama.repaint();
			});
		}, "Thread-Masuk-Monopoly");

		threadMasukGame = t;
		t.start();
	}

	public void bukaInputNama(int jumlahPlayer) {
		if (halamanInputNama != null) {
			panelUtama.remove(halamanInputNama);
		}

		halamanInputNama = new InputNamaPlayerPanel(
			this, jumlahPlayer
		);

		panelUtama.add(halamanInputNama, "input-nama");
		cardLayout.show(panelUtama, "input-nama");
		panelUtama.repaint();
	}

	public void bukaSnake() {
		cardLayout.show(panelUtama, "snake");
	}

	public void bukaRiwayat() {
		int idAktif = (boardMonopoly != null) ? boardMonopoly.getIdSessionAktif() : 0;
		halamanRiwayat.muatData(idAktif);
		cardLayout.show(panelUtama, "riwayat");
	}

	public void bukaInputNamaSnake(int mapIndex, int jumlahPlayer) {
		if (halamanInputNama != null) {
			panelUtama.remove(halamanInputNama);
		}

		halamanInputNama = new InputNamaPlayerPanel(
			this, jumlahPlayer,
			nama -> bukaBoardSnake(mapIndex, jumlahPlayer, nama),
			this::bukaSnake
		);

		panelUtama.add(halamanInputNama, "input-nama");
		cardLayout.show(panelUtama, "input-nama");
		panelUtama.repaint();
	}

	public void bukaBoardSnake(int mapIndex, int jumlahPlayer, String[] namaPlayer) {
		hentikanThreadMasukGame();
		String[] salinanNama = (namaPlayer != null) ? namaPlayer.clone() : null;

		Thread t = new Thread(() -> {
			if (Thread.currentThread().isInterrupted()) {
				return;
			}
			SwingUtilities.invokeLater(() -> {
				if (boardSnake != null) {
					panelUtama.remove(boardSnake);
				}
				boardSnake = new SnakeGameBoard(this, mapIndex, jumlahPlayer, salinanNama);
				panelUtama.add(boardSnake, "snake-board");
				cardLayout.show(panelUtama, "snake-board");
				panelUtama.revalidate();
				panelUtama.repaint();
			});
		}, "Thread-Masuk-Snake");

		threadMasukGame = t;
		t.start();
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			Main aplikasi = new Main();
			aplikasi.setVisible(true);
		});
	}
}