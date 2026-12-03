import java.sql.*;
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

    public static void main(String[] args) throws Exception {
        LivroDAO livroDAO = new LivroDAO();
        LeitorDAO leitorDAO = new LeitorDAO();
        EmprestimoDAO empDAO = new EmprestimoDAO();
        RelatorioDAO relDAO = new RelatorioDAO();

        String sufixo = String.valueOf(System.currentTimeMillis() % 100000);
        Livro livroDisp = new Livro("Livro Disp " + sufixo, "Autor A", 2020);
        Livro livroEmp = new Livro("Livro Emp " + sufixo, "Autor B", 2021);
        Livro livroAtr = new Livro("Livro Atr " + sufixo, "Autor C", 2022);

        livroDAO.salvar(livroDisp);
        livroDAO.salvar(livroEmp);
        livroDAO.salvar(livroAtr);

        Leitor leitorCom = new Leitor("Leitor Com " + sufixo, "M1-" + sufixo);
        Leitor leitorSem = new Leitor("Leitor Sem " + sufixo, "M2-" + sufixo);
        leitorDAO.salvar(leitorCom);
        leitorDAO.salvar(leitorSem);

        try {
            // 1. Acervo antes de emprestar: todos disponiveis
            Object[] rowDisp = acharPorPrimeiraColuna(relDAO.acervoESituacao(), livroDisp.getTitulo());
            verificar(rowDisp != null && "disponível".equals(rowDisp[1]),
                    "acervo e situacao mostra livro livre como disponivel");

            // 2. Empresta livroEmp para leitorCom
            empDAO.registrarEmprestimo(livroEmp.getId(), leitorCom.getMatricula());

            Object[] rowEmp = acharPorPrimeiraColuna(relDAO.acervoESituacao(), livroEmp.getTitulo());
            verificar(rowEmp != null && "emprestado".equals(rowEmp[1]),
                    "acervo e situacao mostra livro emprestado como emprestado");

            Object[] emAberto = acharPorPrimeiraColuna(relDAO.emprestadosAgora(), livroEmp.getTitulo());
            verificar(emAberto != null && leitorCom.getNome().equals(emAberto[1]),
                    "emprestados agora mostra titulo e nome do leitor");

            verificar(acharPorPrimeiraColuna(relDAO.emprestadosAgora(), livroDisp.getTitulo()) == null,
                    "emprestados agora nao lista livro disponivel");

            // 3. Atrasados: livroEmp no prazo nao aparece
            verificar(acharPorPrimeiraColuna(relDAO.emprestimosAtrasados(), livroEmp.getTitulo()) == null,
                    "emprestimo dentro do prazo nao aparece nos atrasados");

            // 4. Empresta livroAtr e envelhece 4 dias no banco
            empDAO.registrarEmprestimo(livroAtr.getId(), leitorCom.getMatricula());
            try (Connection c = Conexao.abrir();
                 PreparedStatement ps = c.prepareStatement(
                         "UPDATE emprestimos SET data_retirada = DATE_SUB(CURDATE(), INTERVAL 11 DAY), " +
                         "data_prevista = DATE_SUB(CURDATE(), INTERVAL 4 DAY) " +
                         "WHERE livro_id = ? AND data_devolucao IS NULL")) {
                ps.setInt(1, livroAtr.getId());
                ps.executeUpdate();
            }

            Object[] atrasado = acharPorPrimeiraColuna(relDAO.emprestimosAtrasados(), livroAtr.getTitulo());
            verificar(atrasado != null && ((Number) atrasado[2]).intValue() == 4,
                    "emprestimo vencido aparece nos atrasados com dias calculados");

            // 5. Devolve livroEmp e verifica saida de emprestadosAgora
            empDAO.registrarDevolucao(livroEmp.getId());
            verificar(acharPorPrimeiraColuna(relDAO.emprestadosAgora(), livroEmp.getTitulo()) == null,
                    "livro devolvido sai de emprestados agora");

            Object[] rowDevolvido = acharPorPrimeiraColuna(relDAO.acervoESituacao(), livroEmp.getTitulo());
            verificar(rowDevolvido != null && "disponível".equals(rowDevolvido[1]),
                    "livro devolvido volta a ser disponivel no acervo");

            // 6. Nivel B: Relatorio por leitor (2 historicos, 1 em maos para leitorCom; 0 e 0 para leitorSem)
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
            try (Connection c = Conexao.abrir()) {
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM emprestimos WHERE livro_id IN (?, ?, ?)")) {
                    ps.setInt(1, livroDisp.getId());
                    ps.setInt(2, livroEmp.getId());
                    ps.setInt(3, livroAtr.getId());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM livros WHERE id IN (?, ?, ?)")) {
                    ps.setInt(1, livroDisp.getId());
                    ps.setInt(2, livroEmp.getId());
                    ps.setInt(3, livroAtr.getId());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM leitores WHERE id IN (?, ?)")) {
                    ps.setInt(1, leitorCom.getId());
                    ps.setInt(2, leitorSem.getId());
                    ps.executeUpdate();
                }
            }
        }

        System.out.println("\n" + passaram + " passaram, " + falharam + " falharam.");
        if (falharam > 0) System.exit(1);
    }
}
