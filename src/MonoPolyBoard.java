import java.awt.*;
import javax.swing.*;

public class MonoPolyBoard extends JPanel{
	private GridLayout layoutUtama;
	private JPanel panelAtas;
	private JButton kembali; 
	private Main frame;
	public MonoPolyBoard(Main frame){
		this.frame = frame;
		layoutUtama = new GridLayout(2, 1, 0, 0);

		setLayout(layoutUtama);

		panelAtas = new JPanel();

		panelAtas.setLayout(layoutUtama);
		kembali = new JButton("Kembali");
		kembali.addActionListener(e -> {
			int result = JOptionPane.showConfirmDialog(frame, 
                "Apakah Anda yakin ingin keluar?", 
                "Warning", 
                JOptionPane.OK_CANCEL_OPTION, 
                JOptionPane.QUESTION_MESSAGE); 

			if(result == JOptionPane.OK_OPTION){
				this.frame.bukaKMainMenu();
			}
		});

		panelAtas.add(kembali);
		add(panelAtas);
	}
}
