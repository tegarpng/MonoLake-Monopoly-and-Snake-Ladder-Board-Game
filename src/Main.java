import java.awt.*;
import javax.swing.*;

public class Main extends JFrame{
	private CardLayout cardLayout;
	private JPanel panelUtama;
	private Main_Menu halaman;
	private MonoPolyMenu halamanMonopoly;
	private MonoPolyBoard boardMonopoly;
	private MonoLakeBoardPanel boardMonopolyPanel;
	private SnakeMenu halamanSnake;
	private SnakeGameBoard boardSnake;
	private InputNamaPlayerPanel halamanInputNama;
	static final Color[] DEFAULT_WARNA_PLAYER = {
        new Color(215, 69, 69),   // Player 1: merah
        new Color(69, 130, 215),  // Player 2: biru
        new Color(69, 180, 100),  // Player 3: hijau
        new Color(215, 170, 50)   // Player 4: kuning
    };

	public Main() {
		cardLayout = new CardLayout();
		panelUtama = new JPanel();
		panelUtama.setLayout (cardLayout);

		halaman = new Main_Menu(this);
		halamanMonopoly = new MonoPolyMenu(this);
		halamanSnake = new SnakeMenu(this);

		panelUtama.add(halaman, "main menu");
		panelUtama.add(halamanMonopoly, "monopoly");
		panelUtama.add(halamanSnake, "snake");

		setTitle("Mono-Lake");
		setSize(960, 720);
		setResizable(true);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		add(panelUtama);
	}

	public void bukaKMainMenu() {
        cardLayout.show(panelUtama, "main menu");
    }

	public void bukaMonopoly() {
        cardLayout.show(panelUtama, "monopoly");
    }

	public void bukaBoardMonopoly(int jumlahPlayer, String[] namaPlayer) {
		if(boardMonopoly != null){
			panelUtama.remove(boardMonopoly);
		}
		boardMonopoly = new MonoPolyBoard(this, jumlahPlayer, namaPlayer);
		boardMonopolyPanel = new MonoLakeBoardPanel(jumlahPlayer, DEFAULT_WARNA_PLAYER);
		panelUtama.add(boardMonopoly, "monopoly-board");
        cardLayout.show(panelUtama, "monopoly-board");
    }


	public void bukaInputNama(int jumlahPlayer) {
		if (halamanInputNama != null) {
			panelUtama.remove(halamanInputNama);
		}

		halamanInputNama = new InputNamaPlayerPanel(
			this,jumlahPlayer
		);

		panelUtama.add(halamanInputNama, "input-nama");
		cardLayout.show(panelUtama, "input-nama");
		panelUtama.repaint();
	}

	public void bukaSnake() {
        cardLayout.show(panelUtama, "snake");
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
		if (boardSnake != null) {
			panelUtama.remove(boardSnake);
		}
		boardSnake = new SnakeGameBoard(this, mapIndex, jumlahPlayer, namaPlayer);
		panelUtama.add(boardSnake, "snake-board");
		cardLayout.show(panelUtama, "snake-board");
		panelUtama.revalidate();
		panelUtama.repaint();
	}

	public static void main(String[] args) {
		Main aplikasi;
		aplikasi = new Main();
		aplikasi.setVisible(true);
	}
}
