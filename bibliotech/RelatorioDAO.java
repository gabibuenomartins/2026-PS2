import java.sql.*;
import java.util.*;

public class RelatorioDAO {

    private List<Object[]> consultar(String sql) throws PersistenciaException {
        List<Object[]> linhas = new ArrayList<>();
        try (Connection c = Conexao.conectar();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int colunas = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                Object[] linha = new Object[colunas];
                for (int i = 0; i < colunas; i++) {
                    linha[i] = rs.getObject(i + 1);
                }
                linhas.add(linha);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível gerar o relatório.", e);
        }
        return linhas;
    }

    public List<Object[]> emprestadosAgora() throws PersistenciaException {
        String sql = "SELECT l.titulo, r.nome " +
                     "FROM emprestimos e " +
                     "JOIN livros l ON l.id = e.livro_id " +
                     "JOIN leitores r ON r.id = e.leitor_id " +
                     "WHERE e.data_devolucao IS NULL " +
                     "ORDER BY l.titulo";
        return consultar(sql);
    }

    public List<Object[]> acervoESituacao() throws PersistenciaException {
        String sql = "SELECT l.titulo, IF(e.id IS NULL, 'disponível', 'emprestado') AS situacao " +
                     "FROM livros l " +
                     "LEFT JOIN emprestimos e ON e.livro_id = l.id AND e.data_devolucao IS NULL " +
                     "ORDER BY l.titulo";
        return consultar(sql);
    }

    public List<Object[]> emprestimosAtrasados() throws PersistenciaException {
        String sql = "SELECT l.titulo, r.nome, DATEDIFF(CURDATE(), e.data_prevista) AS dias_de_atraso " +
                     "FROM emprestimos e " +
                     "JOIN livros l ON l.id = e.livro_id " +
                     "JOIN leitores r ON r.id = e.leitor_id " +
                     "WHERE e.data_devolucao IS NULL " +
                     "AND e.data_prevista < CURDATE() " +
                     "ORDER BY dias_de_atraso DESC, l.titulo";
        return consultar(sql);
    }

    public List<Object[]> emprestimosPorLeitor() throws PersistenciaException {
        String sql = "SELECT r.nome, COUNT(e.id) AS emprestimos, " +
                     "COUNT(e.id) - COUNT(e.data_devolucao) AS em_maos " +
                     "FROM leitores r " +
                     "LEFT JOIN emprestimos e ON e.leitor_id = r.id " +
                     "GROUP BY r.id, r.nome " +
                     "ORDER BY r.nome";
        return consultar(sql);
    }
}
