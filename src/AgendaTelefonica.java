import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe AgendaTelefonica (Etapa II).
 *
 * Faz o gerenciamento dos contatos, executando o CRUD completo diretamente no
 * banco PostgreSQL via JDBC.
 *
 * Todos os metodos usam PreparedStatement para evitar SQL Injection e tratam
 * as situacoes de erro lancando IllegalArgumentException (dados invalidos) ou
 * RuntimeException (falha de banco), atendendo ao criterio de tratamento de
 * excecoes da proposta.
 */
public class AgendaTelefonica {

    /**
     * Adiciona um novo contato a agenda (CREATE).
     *
     * @param contato contato a ser salvo.
     * @throws IllegalArgumentException se o contato for nulo ou tiver nome vazio.
     */
    public void adicionarContato(Contato contato) {
        if (contato == null) {
            throw new IllegalArgumentException("Contato nao pode ser nulo.");
        }
        if (contato.getNome() == null || contato.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do contato e obrigatorio.");
        }

        String sql = "INSERT INTO contatos (nome, telefone, email) VALUES (?, ?, ?)";

        try (Connection conexao = ConexaoBD.conectar();
             PreparedStatement ps = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, contato.getNome());
            ps.setString(2, contato.getTelefone());
            ps.setString(3, contato.getEmail());
            ps.executeUpdate();

            // Recupera o id gerado automaticamente pelo banco.
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    contato.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao adicionar contato: " + e.getMessage(), e);
        }
    }

    /**
     * Busca um contato pelo nome (READ). A busca ignora maiusculas/minusculas.
     *
     * @param nome nome (ou parte) do contato procurado.
     * @return o primeiro contato encontrado, ou null se nao existir.
     * @throws IllegalArgumentException se o nome for nulo ou vazio.
     */
    public Contato buscarContato(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe um nome para a busca.");
        }

        String sql = "SELECT id, nome, telefone, email FROM contatos "
                   + "WHERE LOWER(nome) LIKE LOWER(?) ORDER BY nome";

        try (Connection conexao = ConexaoBD.conectar();
             PreparedStatement ps = conexao.prepareStatement(sql)) {

            ps.setString(1, "%" + nome.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Contato(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("telefone"),
                        rs.getString("email"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar contato: " + e.getMessage(), e);
        }
        return null; // nenhum contato encontrado
    }

    /**
     * Lista todos os contatos armazenados na agenda (READ).
     *
     * @return lista (possivelmente vazia) com todos os contatos.
     */
    public List<Contato> listarContatos() {
        List<Contato> contatos = new ArrayList<>();
        String sql = "SELECT id, nome, telefone, email FROM contatos ORDER BY nome";

        try (Connection conexao = ConexaoBD.conectar();
             PreparedStatement ps = conexao.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                contatos.add(new Contato(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("telefone"),
                    rs.getString("email")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar contatos: " + e.getMessage(), e);
        }
        return contatos;
    }

    /**
     * Atualiza o telefone e o e-mail de um contato existente (UPDATE).
     * A busca do contato a alterar e feita pelo nome.
     *
     * @param nome         nome do contato que sera atualizado.
     * @param novoTelefone novo telefone.
     * @param novoEmail    novo e-mail.
     * @return true se algum contato foi atualizado; false se nao existia.
     * @throws IllegalArgumentException se o nome for nulo ou vazio.
     */
    public boolean atualizarContato(String nome, String novoTelefone, String novoEmail) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o nome do contato a atualizar.");
        }

        String sql = "UPDATE contatos SET telefone = ?, email = ? WHERE LOWER(nome) = LOWER(?)";

        try (Connection conexao = ConexaoBD.conectar();
             PreparedStatement ps = conexao.prepareStatement(sql)) {

            ps.setString(1, novoTelefone);
            ps.setString(2, novoEmail);
            ps.setString(3, nome.trim());

            int linhasAfetadas = ps.executeUpdate();
            return linhasAfetadas > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar contato: " + e.getMessage(), e);
        }
    }

    /**
     * Remove um contato da agenda pelo id (DELETE).
     *
     * @param id id do contato a ser removido.
     * @return true se algum contato foi removido; false se nao existia.
     * @throws IllegalArgumentException se o id for nulo.
     */
    public boolean removerContato(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("Informe o id do contato a remover.");
        }

        String sql = "DELETE FROM contatos WHERE id = ?";

        try (Connection conexao = ConexaoBD.conectar();
             PreparedStatement ps = conexao.prepareStatement(sql)) {

            ps.setInt(1, id);
            int linhasAfetadas = ps.executeUpdate();
            return linhasAfetadas > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover contato: " + e.getMessage(), e);
        }
    }
}
