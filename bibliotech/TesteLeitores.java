
import java.util.List;

public class TesteLeitores {

    private static int passaram = 0;
    private static int falharam = 0;

    private static void verificar(String requisito, boolean condicao) {
        if (condicao) {
            passaram++;
            System.out.println("OK      " + requisito);
        } else {
            falharam++;
            System.out.println("FALHOU  " + requisito);
        }
    }

    public static void main(String[] args) throws PersistenciaException {
        LeitorDAO dao = new LeitorDAO();
        String matricula = "TESTE-999";

        Leitor sobra = dao.buscarLeitorPorMatricula(matricula);
        if (sobra != null) {
            dao.excluirLeitor(sobra.getId());
        }

        verificar("RF02 cadastro de leitor e salvo",
            dao.adicionarLeitor("Leitor de Teste", matricula, 2));

        Leitor doBanco = dao.buscarLeitorPorMatricula(matricula);
        verificar("RF02 leitor cadastrado aparece na busca por matricula",
            doBanco != null);
        verificar("RF02 leitor vem do banco com o id que o banco deu",
            doBanco != null && doBanco.getId() > 0);
        verificar("RF02 leitor que vem do banco pode pegar livro",
            doBanco != null && doBanco.podePegarEmprestado());

        verificar("RF02 matricula repetida e recusada",
            !dao.adicionarLeitor("Outra Pessoa", matricula, 3));

        boolean naLista = false;
        List<Leitor> leitores = dao.listarLeitores();
        for (Leitor leitor : leitores) {
            if (leitor.getMatricula().equals(matricula)) {
                naLista = true;
            }
        }
        verificar("RF02 leitor cadastrado aparece na listagem", naLista);

        if (doBanco != null) {
            dao.excluirLeitor(doBanco.getId());
        }
        verificar("o teste limpou o que criou",
            dao.buscarLeitorPorMatricula(matricula) == null);

        System.out.println();
        System.out.println(passaram + " passaram, " + falharam + " falharam.");
    }
}
