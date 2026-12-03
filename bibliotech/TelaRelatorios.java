import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class TelaRelatorios extends JFrame {

    private final RelatorioDAO dao = new RelatorioDAO();
    private final DefaultTableModel modelo = new DefaultTableModel();
    private final JTable tabela = new JTable(modelo);
    private String relatorioAtual = "acervo";

    public TelaRelatorios() {
        setTitle("BiblioTech — Relatórios");
        setSize(700, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JButton btnAcervo = new JButton("Acervo e situação");
        JButton btnEmprestados = new JButton("Emprestados agora");
        JButton btnAtrasados = new JButton("Atrasados");
        JButton btnPorLeitor = new JButton("Por leitor");
        JButton btnCsv = new JButton("Salvar CSV");

        btnAcervo.addActionListener(e -> carregarAcervo());
        btnEmprestados.addActionListener(e -> carregarEmprestados());
        btnAtrasados.addActionListener(e -> carregarAtrasados());
        btnPorLeitor.addActionListener(e -> carregarPorLeitor());
        btnCsv.addActionListener(e -> exportarCsv());

        topo.add(btnAcervo);
        topo.add(btnEmprestados);
        topo.add(btnAtrasados);
        topo.add(btnPorLeitor);
        topo.add(btnCsv);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        carregarAcervo();
    }

    private void preencher(String nomeRelatorio, String[] colunas, List<Object[]> linhas) {
        this.relatorioAtual = nomeRelatorio;
        modelo.setDataVector(linhas.toArray(new Object[0][]), colunas);
    }

    private void carregarAcervo() {
        try {
            preencher("acervo", new String[]{"Título", "Situação"}, dao.acervoESituacao());
        } catch (PersistenciaException e) {
            mostrarErro(e);
        }
    }

    private void carregarEmprestados() {
        try {
            preencher("emprestados", new String[]{"Título", "Leitor"}, dao.emprestadosAgora());
        } catch (PersistenciaException e) {
            mostrarErro(e);
        }
    }

    private void carregarAtrasados() {
        try {
            preencher("atrasados", new String[]{"Título", "Leitor", "Dias de atraso"}, dao.emprestimosAtrasados());
        } catch (PersistenciaException e) {
            mostrarErro(e);
        }
    }

    private void carregarPorLeitor() {
        try {
            preencher("por_leitor", new String[]{"Leitor", "Empréstimos", "Em mãos"}, dao.emprestimosPorLeitor());
        } catch (PersistenciaException e) {
            mostrarErro(e);
        }
    }

    private void exportarCsv() {
        if (modelo.getColumnCount() == 0) {
            JOptionPane.showMessageDialog(this, "Nenhum relatório carregado.");
            return;
        }
        String nomeArquivo = "relatorio_" + relatorioAtual + ".csv";
        try (PrintWriter out = new PrintWriter(new FileWriter(nomeArquivo))) {
            for (int c = 0; c < modelo.getColumnCount(); c++) {
                if (c > 0) out.print(";");
                out.print(modelo.getColumnName(c));
            }
            out.println();

            for (int r = 0; r < modelo.getRowCount(); r++) {
                for (int c = 0; c < modelo.getColumnCount(); c++) {
                    if (c > 0) out.print(";");
                    Object val = modelo.getValueAt(r, c);
                    out.print(val == null ? "" : val.toString());
                }
                out.println();
            }
            JOptionPane.showMessageDialog(this, "Arquivo salvo em: " + nomeArquivo);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar CSV: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarErro(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
