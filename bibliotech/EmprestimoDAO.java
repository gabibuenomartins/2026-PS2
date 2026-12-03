import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoDAO {

    public static final int PRAZO_DIAS = 7;

    private final LivroDAO livroDAO = new LivroDAO();
    private final LeitorDAO leitorDAO = new LeitorDAO();

    public boolean livroDisponivel(int livroId) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM emprestimos WHERE livro_id = ? AND data_devolucao IS NULL";
        return contar(sql, livroId) == 0;
    }

    public int livrosEmMaos(int leitorId) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM emprestimos WHERE leitor_id = ? AND data_devolucao IS NULL";
        return contar(sql, leitorId);
    }

    public void registrarEmprestimo(int livroId, String matricula)
            throws EmprestimoInvalidoException, PersistenciaException {
        Livro livro = livroDAO.buscarLivroPorId(livroId);
        if (livro == null) {
            throw new EmprestimoInvalidoException("Livro não encontrado.");
        }

        Leitor leitor = leitorDAO.buscarLeitorPorMatricula(matricula);
        if (leitor == null) {
            throw new EmprestimoInvalidoException("Leitor não encontrado.");
        }

        if (!livroDisponivel(livroId)) {
            throw new EmprestimoInvalidoException("Este livro já está emprestado.");
        }

        if (livrosEmMaos(leitor.getId()) >= leitor.getLimiteEmprestimos()) {
            throw new EmprestimoInvalidoException("O leitor já está no limite de empréstimos.");
        }

        String sql = "INSERT INTO emprestimos (livro_id, leitor_id, data_retirada, data_prevista) " +
                     "VALUES (?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL ? DAY))";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, livroId);
            comando.setInt(2, leitor.getId());
            comando.setInt(3, PRAZO_DIAS);
            comando.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível registrar o empréstimo.", e);
        }
    }

    public boolean registrarDevolucao(int livroId) throws PersistenciaException {
        String sql = "UPDATE emprestimos SET data_devolucao = CURDATE() " +
                     "WHERE livro_id = ? AND data_devolucao IS NULL";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, livroId);
            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível registrar a devolução.", e);
        }
    }

    public boolean renovarEmprestimo(int livroId) throws PersistenciaException {
        String sql = "UPDATE emprestimos SET data_prevista = DATE_ADD(data_prevista, INTERVAL ? DAY) " +
                     "WHERE livro_id = ? AND data_devolucao IS NULL";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, PRAZO_DIAS);
            comando.setInt(2, livroId);
            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível renovar o empréstimo.", e);
        }
    }

    public List<Object[]> listarEmAberto() throws PersistenciaException {
        List<Object[]> linhas = new ArrayList<>();

        String sql =
            "SELECT l.id, l.titulo, r.nome, r.matricula, " +
            "e.data_retirada, e.data_prevista " +
            "FROM emprestimos e " +
            "JOIN livros l ON l.id = e.livro_id " +
            "JOIN leitores r ON r.id = e.leitor_id " +
            "WHERE e.data_devolucao IS NULL " +
            "ORDER BY e.data_prevista, l.titulo";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                linhas.add(new Object[]{
                    resultado.getInt(1),
                    resultado.getString(2),
                    resultado.getString(3),
                    resultado.getString(4),
                    resultado.getDate(5).toLocalDate(),
                    resultado.getDate(6).toLocalDate()
                });
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível consultar os empréstimos.", e);
        }

        return linhas;
    }

    private int contar(String sql, int id) throws PersistenciaException {
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);

            try (ResultSet resultado = comando.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível consultar os empréstimos.", e);
        }
    }
}
