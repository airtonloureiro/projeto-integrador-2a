/**
 * Classe Contato (modelo / entidade).
 *
 * Representa um contato da agenda telefonica, conforme exigido na Etapa I do
 * Projeto Integrador II-A. Cada contato possui nome, telefone e e-mail.
 *
 */
public class Contato {

    private int id;          
    private String nome;
    private String telefone;
    private String email;

    // Construtor usado ao criar um contato novo (ainda sem id do banco).
    public Contato(String nome, String telefone, String email) {
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
    }

    // Construtor usado ao ler um contato vindo do banco (ja com id).
    public Contato(int id, String nome, String telefone, String email) {
        this.id = id;
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
    }

    // ----- Getters e Setters -----

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Formata o contato para exibicao amigavel no menu (Etapa III / criterio de
     * interface amigavel).
     */
    @Override
    public String toString() {
        return "Nome.....: " + nome + "\n"
             + "Telefone.: " + telefone + "\n"
             + "E-mail...: " + email;
    }
}
