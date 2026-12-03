import javax.swing.*;
import java.awt.*;

public class TelaPrincipal extends JFrame {

    public TelaPrincipal() {
        setTitle("BiblioTech");
        setSize(420, 220);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel("BiblioTech", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(titulo, BorderLayout.NORTH);

        JPanel botoes = new JPanel(new GridLayout(2, 2, 10, 10));
        botoes.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        JButton btnLivros = new JButton("Livros");
        JButton btnLeitores = new JButton("Leitores");
        JButton btnEmprestimos = new JButton("Empréstimos");
        JButton btnRelatorios = new JButton("Relatórios");

        btnLivros.addActionListener(e -> new TelaLivros().setVisible(true));
        btnLeitores.addActionListener(e -> new TelaLeitores().setVisible(true));
        btnEmprestimos.addActionListener(e -> new TelaEmprestimos().setVisible(true));
        btnRelatorios.addActionListener(e -> new TelaRelatorios().setVisible(true));

        botoes.add(btnLivros);
        botoes.add(btnLeitores);
        botoes.add(btnEmprestimos);
        botoes.add(btnRelatorios);

        add(botoes, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}
