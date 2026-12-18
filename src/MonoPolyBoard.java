import java.awt.*;
import javax.swing.*;

public class MonoPolyBoard extends JPanel {
    private JPanel panelBoard;
    private JPanel panelSamping;
    private JPanel panelSampingAtas;
    private JPanel panelSampingTengah;
    private JPanel panelSampingBawah;
    private JPanel panelPlayer1;
    private JLabel panelPlayer1Info;
    private JLabel panelPlayer1Uang;
    private JLabel panelPlayer1Bebas;
    private JLabel panelPlayer1Properti;
    private JButton panelPlayer1Kocok;
    private JButton panelPlayer1Cek;
    private JPanel panelPlayer2;
    private JLabel panelPlayer2Info;
    private JPanel panelPlayer3;
    private JLabel panelPlayer3Info;
    private JPanel panelPlayer4;
    private JLabel panelPlayer4Info;
    private ImageIcon[] dadu = new ImageIcon[6];
    private JLabel Dadu1;
    private JLabel Dadu2;
    private JButton kembali;
    private Main frame;

    public MonoPolyBoard(Main frame) {
        GridBagConstraints gbc = new GridBagConstraints();
        this.frame = frame;
        setLayout(new BorderLayout());

        // 1. Area utama di sebelah kiri
        panelBoard = new JPanel();
        panelBoard.setBackground(new Color(214, 214, 214));
        panelBoard.setLayout(new BorderLayout());

        panelPlayer1 = new JPanel(new BorderLayout());
        panelPlayer1.setPreferredSize(new Dimension(280, 100));

        // ===== KIRI: wadah dadu (2 dadu atas-bawah) =====
        JPanel panelDadu = new JPanel(new GridLayout(2, 1, 0, 8));
        for(int i = 0; i < 6; i++){
            dadu[i] = new ImageIcon("asset/"+(i+1)+".png");
            Dadu1 = new JLabel(dadu[i]);
            Dadu2 = new JLabel(dadu[3]);
        }

        panelDadu.setPreferredSize(new Dimension(50, 0));
        panelDadu.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panelDadu.setBackground(new Color(162, 59, 59));
        panelDadu.add(Dadu1);
        panelDadu.add(Dadu2);

        // ===== TENGAH: info pemain =====
        panelPlayer1Info = new JLabel("Player 1");
        panelPlayer1Info.setFont(new Font("Arial", Font.BOLD, 18));
        panelPlayer1Uang = new JLabel("$2.500");
        panelPlayer1Bebas = new JLabel("Bebas Penjara : 1");
        panelPlayer1Properti = new JLabel("Properti : 20");

        for (JLabel l : new JLabel[]{panelPlayer1Info, panelPlayer1Uang, panelPlayer1Bebas, panelPlayer1Properti}) {
            l.setForeground(Color.WHITE);
        }

        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
        panelInfo.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 5));
        panelInfo.setBackground(new Color(215, 69, 69));
        panelInfo.add(panelPlayer1Info);
        panelInfo.add(panelPlayer1Uang);
        panelInfo.add(Box.createVerticalStrut(8));
        panelInfo.add(panelPlayer1Bebas);
        panelInfo.add(panelPlayer1Properti);

        // ===== KANAN: 2 tombol atas-bawah =====
        panelPlayer1Kocok = new JButton("Kocok");
        panelPlayer1Cek = new JButton("Properti");
        
        JPanel panelTombol = new JPanel(new GridLayout(2, 1, 0, 6));
        panelTombol.setBackground(new Color(215, 69, 69));
        panelTombol.setPreferredSize(new Dimension(85, 0));
        panelTombol.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 8));
        panelTombol.add(panelPlayer1Kocok);
        panelTombol.add(panelPlayer1Cek);

        // ===== Gabungkan =====
        panelPlayer1.add(panelDadu, BorderLayout.WEST);
        panelPlayer1.add(panelInfo, BorderLayout.CENTER);
        panelPlayer1.add(panelTombol, BorderLayout.EAST);

		panelPlayer2 = new JPanel();
		panelPlayer2.setPreferredSize(new Dimension(260, 100));
		panelPlayer2Info = new JLabel("Player 1");
		panelPlayer2.add(panelPlayer2Info);

		panelPlayer3 = new JPanel();
		panelPlayer3.setPreferredSize(new Dimension(260, 100));
		panelPlayer3Info = new JLabel("Player 1");
		panelPlayer3.add(panelPlayer3Info);

		panelPlayer4 = new JPanel();
		panelPlayer4.setPreferredSize(new Dimension(260, 100));
		panelPlayer4Info = new JLabel("Player 1");
		panelPlayer4.add(panelPlayer4Info);

        // 2. Panel samping di sebelah kanan
        panelSamping = new JPanel();
        panelSamping.setPreferredSize(new Dimension(300, 0));
        panelSamping.setLayout(new GridBagLayout());

        panelSampingAtas = new JPanel();
        panelSampingTengah = new JPanel();
        panelSampingBawah = new JPanel();


        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.BOTH;

        gbc.gridy = 0;
        gbc.weighty = 0.05;
        panelSamping.add(panelSampingAtas, gbc);

        gbc.gridy = 1;
        gbc.weighty = 0.75;
        panelSamping.add(panelSampingTengah, gbc);

        gbc.gridy = 2;
        gbc.weighty = 0.3;
        panelSamping.add(panelSampingBawah, gbc);

        kembali = new JButton("Kembali");
        kembali.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(
                frame,
                "Apakah Anda yakin ingin keluar?",
                "Warning",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );

            if (result == JOptionPane.OK_OPTION) {
                this.frame.bukaKMainMenu();
            }
        });

        panelSampingAtas.add(kembali);
        panelSampingTengah.add(panelPlayer1);
        panelSampingTengah.add(panelPlayer2);
        panelSampingTengah.add(panelPlayer3);
        panelSampingTengah.add(panelPlayer4);

        add(panelBoard, BorderLayout.CENTER);
        add(panelSamping, BorderLayout.EAST);
    }
}