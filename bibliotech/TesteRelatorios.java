import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

public class TesteRelatorios {

    private static int passaram = 0;
    private static int falharam = 0;

    private static void verificar(boolean condicao, String descricao) {
        if (condicao) {
            System.out.println("OK      " + descricao);
            passaram++;
        } else {
            System.out.println("FALHOU  " + descricao);
            falharam++;
        }
    }

    private static Object[] acharPorPrimeiraColuna(List<Object[]> lista, String chave) {
        for (Object[] linha : lista) {
            if (linha[0] != null && linha[0].toString().equals(chave)) {
                return linha;
            }
        }
        return null;
    }

    private static int idDoLivro(LivroDAO dao, String titulo) throws PersistenciaException {
        for (Livro livro : dao.buscarLivrosPorTitulo(titulo)) {
            if (titulo.equals(livro.getTitulo())) {
                return livro.getId();
            }
        }
        return 0;
    }

    public static void main(String[] args) throws Exception {
        LivroDAO livroDAO = new LivroDAO();
        LeitorDAO leitorDAO = new LeitorDAO();
        EmprestimoDAO empDAO = new EmprestimoDAO();
        RelatorioDAO relDAO = new RelatorioDAO();

        String sufixo = String.valueOf(System.currentTimeMillis() % 100000);
        String tituloDisp = "Livro Disp " + sufixo;
        String tituloEmp = "Livro Emp " + sufixo;
        String tituloAtr = "Livro Atr " + sufixo;
        String matriculaCom = "M1-" + sufixo;
        String matriculaSem = "M2-" + sufixo;

        int idDisp = 0;
        int idEmp = 0;
        int idAtr = 0;
        int idLeitorCom = 0;
        int idLeitorSem = 0;

        try {
            if (!livroDAO.adicionarLivro(tituloDisp, "Autor A", 2020)
                    || !livroDAO.adicionarLivro(tituloEmp, "Autor B", 2021)
                    || !livroDAO.adicionarLivro(tituloAtr, "Autor C", 2022)) {
                throw new IllegalStateException("Não foi possível cadastrar os livros de teste.");
            }
            if (!leitorDAO.adicionarLeitor("Leitor Com " + sufixo, matriculaCom, 3)
                    || !leitorDAO.adicionarLeitor("Leitor Sem " + sufixo, matriculaSem, 3)) {
                throw new IllegalStateException("Não foi possível cadastrar os leitores de teste.");
            }

            idDisp = idDoLivro(livroDAO, tituloDisp);
            idEmp = idDoLivro(livroDAO, tituloEmp);
            idAtr = idDoLivro(livroDAO, tituloAtr);
            Leitor leitorCom = leitorDAO.buscarLeitorPorMatricula(matriculaCom);
            Leitor leitorSem = leitorDAO.buscarLeitorPorMatricula(matriculaSem);

            if (idDisp == 0 || idEmp == 0 || idAtr == 0 || leitorCom == null || leitorSem == null) {
                throw new IllegalStateException("Não foi possível recuperar os registros de teste.");
            }
            idLeitorCom = leitorCom.getId();
            idLeitorSem = leitorSem.getId();

            Object[] rowDisp = acharPorPrimeiraColuna(relDAO.acervoESituacao(), tituloDisp);
            verificar(rowDisp != null && "disponível".equals(rowDisp[1]),
                    "acervo e situacao mostra livro livre como disponivel");

            empDAO.registrarEmprestimo(idEmp, matriculaCom);

            Object[] rowEmp = acharPorPrimeiraColuna(relDAO.acervoESituacao(), tituloEmp);
            verificar(rowEmp != null && "emprestado".equals(rowEmp[1]),
                    "acervo e situacao mostra livro emprestado como emprestado");

            Object[] emAberto = acharPorPrimeiraColuna(relDAO.emprestadosAgora(), tituloEmp);
            verificar(emAberto != null && leitorCom.getNome().equals(emAberto[1]),
                    "emprestados agora mostra titulo e nome do leitor");

            verificar(acharPorPrimeiraColuna(relDAO.emprestadosAgora(), tituloDisp) == null,
                    "emprestados agora nao lista livro disponivel");

            verificar(acharPorPrimeiraColuna(relDAO.emprestimosAtrasados(), tituloEmp) == null,
                    "emprestimo dentro do prazo nao aparece nos atrasados");

            empDAO.registrarEmprestimo(idAtr, matriculaCom);
            try (Connection c = Conexao.conectar();
                 PreparedStatement ps = c.prepareStatement(
                         "UPDATE emprestimos SET data_retirada = DATE_SUB(CURDATE(), INTERVAL 11 DAY), " +
                         "data_prevista = DATE_SUB(CURDATE(), INTERVAL 4 DAY) " +
                         "WHERE livro_id = ? AND data_devolucao IS NULL")) {
                ps.setInt(1, idAtr);
                ps.executeUpdate();
            }

            Object[] atrasado = acharPorPrimeiraColuna(relDAO.emprestimosAtrasados(), tituloAtr);
            verificar(atrasado != null && ((Number) atrasado[2]).intValue() == 4,
                    "emprestimo vencido aparece nos atrasados com dias calculados");

            empDAO.registrarDevolucao(idEmp);
            verificar(acharPorPrimeiraColuna(relDAO.emprestadosAgora(), tituloEmp) == null,
                    "livro devolvido sai de emprestados agora");

            Object[] rowDevolvido = acharPorPrimeiraColuna(relDAO.acervoESituacao(), tituloEmp);
            verificar(rowDevolvido != null && "disponível".equals(rowDevolvido[1]),
                    "livro devolvido volta a ser disponivel no acervo");

            List<Object[]> porLeitor = relDAO.emprestimosPorLeitor();
            Object[] statCom = acharPorPrimeiraColuna(porLeitor, leitorCom.getNome());
            Object[] statSem = acharPorPrimeiraColuna(porLeitor, leitorSem.getNome());

            verificar(statCom != null && ((Number) statCom[1]).intValue() == 2,
                    "Nivel B por leitor conta total de emprestimos do leitor");
            verificar(statCom != null && ((Number) statCom[2]).intValue() == 1,
                    "Nivel B por leitor conta livros atualmente em maos");
            verificar(statSem != null && ((Number) statSem[1]).intValue() == 0
                            && ((Number) statSem[2]).intValue() == 0,
                    "Nivel B leitor sem emprestimo aparece com zero");

        } finally {
            try (Connection c = Conexao.conectar()) {
                try (PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM emprestimos WHERE livro_id IN (?, ?, ?)")) {
                    ps.setInt(1, idDisp);
                    ps.setInt(2, idEmp);
                    ps.setInt(3, idAtr);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM livros WHERE id IN (?, ?, ?)")) {
                    ps.setInt(1, idDisp);
                    ps.setInt(2, idEmp);
                    ps.setInt(3, idAtr);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM leitores WHERE id IN (?, ?)")) {
                    ps.setInt(1, idLeitorCom);
                    ps.setInt(2, idLeitorSem);
                    ps.executeUpdate();
                }
            }
        }

        System.out.println("\n" + passaram + " passaram, " + falharam + " falharam.");
        if (falharam > 0) System.exit(1);
    }
}
