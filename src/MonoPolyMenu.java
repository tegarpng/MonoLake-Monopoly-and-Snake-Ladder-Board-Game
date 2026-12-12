import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.*;

public class MonoPolyMenu extends JPanel{
	private GridLayout layoutUtama;
	private GridLayout layoutAtas;
	private GridBagConstraints c;
	private GridLayout layoutPlay;
	private GridLayout layoutSnake;
	private GridLayout layoutMono;
	private GridLayout layoutKartu;
	private GridLayout layoutBawah;
	private JPanel panelAtas;
	private JPanel panelPLay;
	private JPanel panelBawah;
	private JPanel panelPlayer1;
	private JPanel panelPlayer2;
	private JPanel panelPlayer3;
	private JPanel panelPlayer4;
	private JPanel panelMono;
	private JPanel panelSnake;
	private JLabel player1Info;
	private JLabel player2Info;
	private JLabel player3Info;
	private JLabel player4Info;
	private JLabel labelJudul;
	private JLabel gambarMono;
	private JLabel gambarSnake;
	private JLabel namaMono;
	private JLabel namaSnake;
	private JButton tombolKembali;
	private JButton tombolWith2Player;
	private JButton tombolWith3Player;
	private JButton tombolWith4Player;
	private Main frame;

	public MonoPolyMenu(Main frame){
		this.frame = frame;
		
		layoutUtama = new GridLayout(2,1,0,0);
		layoutAtas = new GridLayout(1,1,0,0);
		layoutKartu = new GridLayout(2,1,0,0);
		layoutBawah = new GridLayout(1,1,0,0);

		setLayout(layoutUtama);

		panelAtas = new JPanel();
		panelAtas.setLayout(layoutAtas);

		// panelPlayer1 = new JPanel();
		// player1Info = new JLabel("Main 1 P");
		// panelPlayer1.add(player1Info);

		panelPlayer2 = new JPanel(new BorderLayout(0,0));
		player2Info = new JLabel("Main dengan Player 2", SwingConstants.CENTER);
		tombolWith2Player = new JButton("GO");
		tombolWith2Player.addActionListener(e -> {
			this.frame.bukaBoardMonopoly();
		});
		panelPlayer2.add(player2Info, BorderLayout.NORTH);
		panelPlayer2.add(tombolWith2Player, BorderLayout.SOUTH);

		panelPlayer3 = new JPanel(new BorderLayout(0,0));
		player3Info = new JLabel("Main dengan Player 3", SwingConstants.CENTER);
		tombolWith3Player = new JButton("GO");
		panelPlayer3.add(player3Info, BorderLayout.NORTH);
		panelPlayer3.add(tombolWith3Player, BorderLayout.SOUTH);

		panelPlayer4 = new JPanel(new BorderLayout(0,0));
		player4Info = new JLabel("Main dengan Player 4", SwingConstants.CENTER);
		tombolWith4Player = new JButton("GO");
		panelPlayer4.add(player4Info, BorderLayout.NORTH);
		panelPlayer4.add(tombolWith4Player, BorderLayout.SOUTH);

		tombolKembali = new JButton("Kembali");
		tombolKembali.addActionListener(e -> {
			this.frame.bukaKMainMenu();
		});
		panelAtas.add(tombolKembali);
		
		panelBawah = new JPanel();
		panelBawah.setLayout(layoutBawah);
		// panelBawah.add(panelPlayer1);
		panelBawah.add(panelPlayer2);
		panelBawah.add(panelPlayer3);
		panelBawah.add(panelPlayer4);

		add(panelAtas);
		add(panelBawah);
	}
}
