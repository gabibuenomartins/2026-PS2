import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LivroDAO {

    public boolean adicionarLivro(
            String titulo, String autor, int ano)
            throws LivroInvalidoException, PersistenciaException {

        ValidadorLivro.validar(titulo, autor, ano);

        String sql = "INSERT INTO livros (titulo, autor, ano) VALUES (?, ?, ?)";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, titulo);
            comando.setString(2, autor);
            comando.setInt(3, ano);

            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível cadastrar o livro no banco de dados.",
                e
            );
        }
    }

        public boolean atualizarCapa(int id, String caminho)
            throws PersistenciaException {

        String sql = "UPDATE livros SET capa = ? WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, caminho);
            comando.setInt(2, id);

            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível atualizar a capa do livro.",
                e
            );
        }
    }
       public boolean atualizarLivro(
            int id, String titulo, String autor, int ano)
            throws LivroInvalidoException, PersistenciaException {

        ValidadorLivro.validar(titulo, autor, ano);

        String sql = "UPDATE livros SET titulo = ?, autor = ?, ano = ? WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, titulo);
            comando.setString(2, autor);
            comando.setInt(3, ano);
            comando.setInt(4, id);

            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível atualizar o livro no banco de dados.",
                e
            );
        }
    }

        public List<Livro> listarLivros() throws PersistenciaException {
        List<Livro> livros = new ArrayList<>();

        String sql = "SELECT id, titulo, autor, ano, capa FROM livros ORDER BY titulo";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                Livro livro = new Livro(
                    resultado.getInt("id"),
                    resultado.getString("titulo"),
                    resultado.getString("autor"),
                    resultado.getInt("ano")
                );

                livro.setCapa(resultado.getString("capa"));
                livros.add(livro);
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível carregar os livros. Verifique a conexão com o banco de dados.",
                e
            );
        }

        return livros;
    }
        public boolean excluirLivro(int id)
            throws PersistenciaException {

        String sql = "DELETE FROM livros WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);
            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível excluir o livro.",
                e
            );
        }
    }

    public Livro buscarLivroPorId(int id)
            throws PersistenciaException {

        String sql = "SELECT id, titulo, autor, ano, capa FROM livros WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    Livro livro = new Livro(
                        resultado.getInt("id"),
                        resultado.getString("titulo"),
                        resultado.getString("autor"),
                        resultado.getInt("ano")
                    );

                    livro.setCapa(resultado.getString("capa"));
                    return livro;
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível buscar o livro.",
                e
            );
        }

        return null;
    }

    public List<Livro> buscarLivrosPorTitulo(String titulo)
            throws PersistenciaException {

        List<Livro> livros = new ArrayList<>();

        String sql = "SELECT id, titulo, autor, ano, capa " +
                     "FROM livros WHERE titulo LIKE ? ORDER BY titulo";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, "%" + titulo + "%");

            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    Livro livro = new Livro(
                        resultado.getInt("id"),
                        resultado.getString("titulo"),
                        resultado.getString("autor"),
                        resultado.getInt("ano")
                    );

                    livro.setCapa(resultado.getString("capa"));
                    livros.add(livro);
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível buscar os livros.",
                e
            );
        }

        return livros;
    }}
