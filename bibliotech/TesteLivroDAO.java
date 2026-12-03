import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TesteLivroDAO {

    public static void main(String[] args) throws SQLException {
        LivroDAO dao = new LivroDAO();
        String tituloPrincipal = "O Pequeno Príncipe";
        String tituloSecundario = "O Hobbit";

        boolean principalAdicionado = dao.adicionarLivro(
            tituloPrincipal,
            "Antoine de Saint-Exupéry",
            1943
        );
        verificar(principalAdicionado, "Livro principal adicionado.");

        boolean secundarioAdicionado = dao.adicionarLivro(
            tituloSecundario,
            "J. R. R. Tolkien",
            1937
        );
        verificar(secundarioAdicionado, "Segundo livro adicionado.");

        int idPrincipal = buscarIdMaisRecente(tituloPrincipal);
        int idSecundario = buscarIdMaisRecente(tituloSecundario);

        String tituloAtualizado = tituloPrincipal + " - Edição Revisada";
        boolean atualizado = dao.atualizarLivro(
            idPrincipal,
            tituloAtualizado,
            "Antoine de Saint-Exupéry",
            1943
        );
        verificar(atualizado, "Livro principal atualizado.");

        boolean excluido = dao.excluirLivro(idSecundario);
        verificar(excluido, "Segundo livro excluído.");

        verificar(existeLivro(idPrincipal, tituloAtualizado),
            "Título revisado confirmado no banco.");
        verificar(!existeId(idSecundario),
            "Livro excluído não aparece mais no banco.");
    }

    private static void verificar(boolean resultado, String mensagem) {
        if (!resultado) {
            throw new AssertionError(mensagem);
        }
        System.out.println("OK  " + mensagem);
    }

    private static int buscarIdMaisRecente(String titulo)
            throws SQLException {
        String sql =
            "SELECT id FROM livros WHERE titulo = ? ORDER BY id DESC LIMIT 1";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, titulo);

            try (ResultSet resultado = comando.executeQuery()) {
                if (!resultado.next()) {
                    throw new SQLException(
                        "Livro não encontrado após a inserção: " + titulo
                    );
                }
                return resultado.getInt("id");
            }
        }
    }

    private static boolean existeLivro(int id, String titulo)
            throws SQLException {
        String sql =
            "SELECT COUNT(*) FROM livros WHERE id = ? AND titulo = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            comando.setString(2, titulo);

            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() && resultado.getInt(1) > 0;
            }
        }
    }

    private static boolean existeId(int id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM livros WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);

            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() && resultado.getInt(1) > 0;
            }
        }
    }
}
