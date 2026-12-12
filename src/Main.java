import java.awt.*;
import javax.swing.*;

public class Main extends JFrame{
	private CardLayout cardLayout;
	private JPanel panelUtama;
	private Main_Menu halaman;
	private MonoPolyMenu halamanMonopoly;
	private MonoPolyBoard boardMonopoly;
	private SnakeMenu halamanSnake;

	public Main() {
		cardLayout = new CardLayout();
		panelUtama = new JPanel();
		panelUtama.setLayout (cardLayout);

		halaman = new Main_Menu(this);
		halamanMonopoly = new MonoPolyMenu(this);
		boardMonopoly = new MonoPolyBoard(this);
		halamanSnake = new SnakeMenu(this);

		panelUtama.add(halaman, "main menu");
		panelUtama.add(halamanMonopoly, "monopoly");
		panelUtama.add(boardMonopoly, "monopoly-board");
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

	public void bukaBoardMonopoly() {
        cardLayout.show(panelUtama, "monopoly-board");
    }

	public void bukaSnake() {
        cardLayout.show(panelUtama, "snake");
    }

	public static void main(String[] args) {
		Main aplikasi;
		aplikasi = new Main();
		aplikasi.setVisible(true);
	}
}
