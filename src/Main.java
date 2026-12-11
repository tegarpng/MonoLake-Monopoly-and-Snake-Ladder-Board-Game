import java.awt.*;
import javax.swing.*;

public class Main extends JFrame{
	private CardLayout cardLayout;
	private JPanel panelUtama;
	private Main_Menu halaman;

	public Main() {
		cardLayout = new CardLayout();
		panelUtama = new JPanel();
		panelUtama.setLayout (cardLayout);

		halaman = new Main_Menu(this);

		panelUtama.add(halaman, "main menu");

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

	public static void main(String[] args) {
		Main aplikasi;
		aplikasi = new Main();
		aplikasi.setVisible(true);
	}
}
