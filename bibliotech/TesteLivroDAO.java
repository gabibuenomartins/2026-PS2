import java.util.List;
import java.util.stream.Collectors;

public class TesteLivroDAO {

    public static void main(String[] args) throws Exception {
        LivroDAO dao = new LivroDAO();

        // O sufixo evita duplicar os títulos em execuções diferentes.
        String sufixo = String.valueOf(System.currentTimeMillis());
        String titulo1 = "Aula42 - O Pequeno Principe " + sufixo;
        String titulo2 = "Aula42 - Livro de Teste B " + sufixo;
        String titulo3 = "Aula42 - Livro de Teste C " + sufixo;

        System.out.println("=== ETAPA 1: INSERCAO ===");
        boolean inseriu1 = dao.adicionarLivro(
            titulo1, "Antoine de Saint-Exupery", 1943
        );
        boolean inseriu2 = dao.adicionarLivro(
            titulo2, "Autor de demonstracao", 2001
        );
        boolean inseriu3 = dao.adicionarLivro(
            titulo3, "Autora de demonstracao", 2010
        );

        exigir(inseriu1 && inseriu2 && inseriu3,
            "As tres insercoes deveriam funcionar.");

        Livro livro1 = localizar(dao.buscarLivrosPorTitulo(titulo1), titulo1);
        Livro livro2 = localizar(dao.buscarLivrosPorTitulo(titulo2), titulo2);
        Livro livro3 = localizar(dao.buscarLivrosPorTitulo(titulo3), titulo3);

        System.out.println("Inseridos: IDs "
            + livro1.getId() + ", " + livro2.getId()
            + " e " + livro3.getId());

        System.out.println("\n=== ETAPA 2: ATUALIZACAO ===");
        String tituloAtualizado = titulo1 + " - Edicao Revisada";
        boolean atualizou = dao.atualizarLivro(
            livro1.getId(), tituloAtualizado,
            "Antoine de Saint-Exupery", 1943
        );
        exigir(atualizou, "A atualizacao deveria funcionar.");
        System.out.println("Livro " + livro1.getId()
            + " atualizado: " + tituloAtualizado);

        System.out.println("\n=== ETAPA 3: EXCLUSAO ===");
        boolean excluiu = dao.excluirLivro(livro2.getId());
        exigir(excluiu, "A exclusao deveria funcionar.");
        System.out.println("Livro " + livro2.getId() + " excluido.");

        System.out.println("\n=== ETAPA 4: IDS INEXISTENTES ===");
        boolean atualizouInexistente = dao.atualizarLivro(
            Integer.MAX_VALUE, "Livro Inexistente",
            "Autor Desconhecido", 2026
        );
        boolean excluiuInexistente = dao.excluirLivro(Integer.MAX_VALUE);

        System.out.println("Atualizacao: " + atualizouInexistente);
        System.out.println("Exclusao: " + excluiuInexistente);
        exigir(!atualizouInexistente && !excluiuInexistente,
            "Operacoes com ID inexistente deveriam retornar false.");

        System.out.println("\n=== ETAPA 5: CONFERENCIA FINAL ===");
        List<Livro> restantes = dao.listarLivros().stream()
            .filter(l -> l.getTitulo().contains(sufixo))
            .collect(Collectors.toList());

        exigir(restantes.size() == 2,
            "Deveriam permanecer exatamente dois livros deste teste.");

        for (Livro livro : restantes) {
            System.out.println(livro.getId() + " | "
                + livro.getTitulo() + " | "
                + livro.getAutor() + " | " + livro.getAno());
        }

        System.out.println("\nTeste concluido. Dois livros de demonstracao permanecem no banco.");
        System.out.println("Encerre o Java e consulte novamente com SELECT para comprovar a persistencia.");
    }

    private static Livro localizar(List<Livro> livros, String titulo) {
        return livros.stream()
            .filter(l -> titulo.equals(l.getTitulo()))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException(
                "Livro nao encontrado apos a insercao: " + titulo
            ));
    }

    private static void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new IllegalStateException(mensagem);
        }
    }
}
