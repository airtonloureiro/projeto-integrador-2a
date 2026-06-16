import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza a conexao com o banco PostgreSQL via JDBC, evitando repetir os
 * dados de acesso (url, usuario e senha) nas demais classes.
 *
 * Os dados de acesso podem vir de variaveis de ambiente (DB_URL, DB_USER,
 * DB_PASSWORD). Isso permite rodar com Docker sem alterar o codigo: quando as
 * variaveis nao existem, valem os valores padrao abaixo (PostgreSQL local).
 */
public class ConexaoBD {

    private static final String URL =
        valorOuPadrao("DB_URL", "jdbc:postgresql://localhost:5432/agenda");
    private static final String USUARIO = valorOuPadrao("DB_USER", "postgres");
    private static final String SENHA = valorOuPadrao("DB_PASSWORD", "postgres");

    /**
     * Abre e retorna uma nova conexao com o banco.
     *
     * @return objeto Connection pronto para uso.
     * @throws SQLException se nao for possivel conectar (servidor desligado,
     *                      senha incorreta, banco inexistente, etc.).
     */
    public static Connection conectar() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "Driver do PostgreSQL nao encontrado. "
                + "Verifique se o arquivo lib/postgresql-42.7.4.jar esta no classpath.", e);
        }
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    /** Le uma variavel de ambiente; se estiver vazia ou ausente, usa o padrao. */
    private static String valorOuPadrao(String variavel, String padrao) {
        String valor = System.getenv(variavel);
        return (valor != null && !valor.isBlank()) ? valor : padrao;
    }
}
