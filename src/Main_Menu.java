import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.*;

public class Main_Menu extends JPanel{
	private GridLayout layoutUtama;
	private GridLayout layoutAtas;
	private GridLayout layoutPlay;
	private GridLayout layoutSnake;
	private GridLayout layoutMono;
	private FlowLayout layoutBawah;
	private JPanel panelAtas;
	private JPanel panelPLay;
	private JPanel panelBawah;
	private JPanel panelMono;
	private JPanel panelSnake;
	private JLabel labelLogo;
	private JLabel labelJudul;
	private JLabel gambarMono;
	private JLabel gambarSnake;
	private JLabel namaMono;
	private JLabel namaSnake;
	private JButton tombolMainMonopoly;
	private JButton tombolMainSnake;
	private Main frame;

		public Main_Menu(Main frame){
			this.frame = frame;
			
			layoutUtama = new GridLayout(3,1,6,8);
			layoutAtas = new GridLayout(2,1,0,4);
			layoutPlay = new GridLayout(1,2,12,8);
			layoutMono = new GridLayout(3,1,0,4);
			layoutSnake = new GridLayout(3,1,0,4);
			layoutBawah = new FlowLayout(FlowLayout.CENTER, 12, 8);

			setLayout(layoutUtama);

			panelAtas = new JPanel();
			panelPLay = new JPanel();
			panelMono = new JPanel();
			panelSnake = new JPanel();
			panelBawah = new JPanel();

			panelAtas.setLayout(layoutAtas);
			panelPLay.setLayout(layoutPlay);
			panelMono.setLayout(layoutMono);
			panelSnake.setLayout(layoutSnake);
			panelBawah.setLayout(layoutBawah);

			labelJudul = new JLabel("MonoLake Board Game", SwingConstants.CENTER);
			labelJudul.setFont(new Font("Helvetica", Font.BOLD, 24));
			namaMono = new JLabel("Monopoly", SwingConstants.CENTER);
			namaSnake = new JLabel("Snake Ladder", SwingConstants.CENTER);

			tombolMainMonopoly = new JButton("Main Monopoly");
			tombolMainMonopoly.setSize(new Dimension(500, 500));
			tombolMainMonopoly.addActionListener(e -> {
				this.frame.bukaMonopoly(); 
			});
			tombolMainSnake = new JButton("Main Snake");
			tombolMainSnake.setSize(new Dimension(500, 500));
			tombolMainSnake.addActionListener(e -> {
				this.frame.bukaSnake(); 
			});

			panelAtas.add(labelJudul);

			panelMono.add(namaMono);
			panelMono.add(tombolMainMonopoly);

			panelSnake.add(namaSnake);
			panelSnake.add(tombolMainSnake);

			panelPLay.add(panelMono);
			panelPLay.add(panelSnake);

			add(panelAtas);
			add(panelPLay);
			add(panelBawah);
		}
}
