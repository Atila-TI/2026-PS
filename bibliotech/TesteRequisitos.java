public class TesteRequisitos {
    private static int total = 0;
    private static int falhas = 0;

    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca();
        biblioteca.cadastrarLivro(
            new Livro("Dom Casmurro", "Machado de Assis", 1899)
        );
        biblioteca.cadastrarLivro(
            new Livro("Capitaes da Areia", "Jorge Amado", 1937)
        );
        biblioteca.cadastrarLeitor(
            new Leitor("Pedro Alves", "2026010", 1)
        );
        biblioteca.cadastrarLeitor(
            new Leitor("Ana Lima", "2026011", 2)
        );

        Livro dom = biblioteca.buscarLivro("Dom Casmurro");
        Leitor pedro = biblioteca.buscarLeitor("2026010");

        verificar("RF01 livro cadastrado aparece na busca",
            dom != null);
        verificar("RF02 leitor cadastrado aparece na busca",
            pedro != null);
        verificar("RF03 livro novo esta disponivel",
            dom != null && dom.estaDisponivel());
        verificar("RF03 titulo fora do acervo nao e encontrado",
            biblioteca.buscarLivro("O Cortico") == null);

        verificar("RF05 emprestimo de livro disponivel e aceito",
            biblioteca.emprestar("Dom Casmurro", "2026010"));
        verificar("RF05 livro emprestado fica indisponivel",
            dom != null && !dom.estaDisponivel());
        verificar("RF05 leitor passa a ter 1 livro em maos",
            pedro != null && pedro.getLivrosEmMaos() == 1);
        verificar("RF05 livro emprestado e recusado para outro leitor",
            !biblioteca.emprestar("Dom Casmurro", "2026011"));
        verificar("RF05 leitor no limite e recusado",
            !biblioteca.emprestar("Capitaes da Areia", "2026010"));

        verificar("RF04 devolucao de emprestimo ativo e aceita",
            biblioteca.devolver("Dom Casmurro"));
        verificar("RF04 livro devolvido volta a ficar disponivel",
            dom != null && dom.estaDisponivel());
        verificar("RF04 segunda devolucao e recusada",
            !biblioteca.devolver("Dom Casmurro"));

        System.out.println();
        System.out.println(total + " passaram, " + falhas + " falharam.");
        if (falhas > 0) {
            throw new AssertionError("Ha verificacoes de requisitos que falharam.");
        }
    }

    private static void verificar(String descricao, boolean resultado) {
        total++;
        if (resultado) {
            System.out.println("OK      " + descricao);
        } else {
            falhas++;
            System.out.println("FALHOU  " + descricao);
        }
    }
}
