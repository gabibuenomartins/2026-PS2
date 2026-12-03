import java.util.List;

public class TesteCorrecoes {

    public static void main(String[] args) {
        LivroDAO dao = new LivroDAO();

        try {
            boolean todosDisponiveis = true;

            for (Livro livro : dao.listarLivros()) {
                if (!livro.estaDisponivel()) {
                    todosDisponiveis = false;
                }
            }

            if (todosDisponiveis) {
                System.out.println("OK P1 livro da listagem nasce disponivel");
            } else {
                System.out.println("FALHOU P1 livro da listagem nasce disponivel");
            }

            Livro livro = dao.buscarLivroPorId(1);

            if (livro != null && livro.estaDisponivel()) {
                System.out.println("OK P1 livro da busca por id nasce disponivel");
            } else {
                System.out.println("FALHOU P1 livro da busca por id nasce disponivel");
            }

            boolean cadastrado = dao.adicionarLivro(
                "Livro Teste Aula 47",
                "Autor Teste",
                2026
            );

            if (cadastrado) {
                System.out.println("OK P2 cadastro de livro salvo");
            } else {
                System.out.println("FALHOU P2 cadastro de livro salvo");
            }

            List<Livro> encontrados =
                dao.buscarLivrosPorTitulo("Livro Teste Aula 47");

            if (!encontrados.isEmpty()) {
                System.out.println("OK P2 livro cadastrado encontrado por titulo");
            } else {
                System.out.println("FALHOU P2 livro cadastrado encontrado por titulo");
            }

            if (!encontrados.isEmpty() &&
                dao.excluirLivro(encontrados.get(0).getId())) {
                System.out.println("OK P2 limpeza do livro de teste");
            } else {
                System.out.println("FALHOU P2 limpeza do livro de teste");
            }

        } catch (Exception e) {
            System.out.println("ERRO: " + e.getMessage());
        }
    }
}
