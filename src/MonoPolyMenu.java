import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.*;

public class MonoPolyMenu extends JPanel{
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

	public MonoPolyMenu(Main frame){
		this.frame = frame;
		
		layoutUtama = new GridLayout(3,1,0,8);
		layoutAtas = new GridLayout(2,1,0,4);

		setLayout(layoutUtama);

		panelAtas = new JPanel();

		add(panelAtas);
	}
}
