import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

/**
 * Classe Principal AgendaTeste (Etapa III).
 *
 * Contem o metodo main que permite ao usuario interagir com a agenda
 * telefonica atraves de um menu simples no console, cobrindo o CRUD completo
 * (Create, Read, Update, Delete) exigido na proposta.
 */
public class AgendaTeste {

    // Scanner unico para toda a aplicacao (leitura do teclado).
    private static final Scanner entrada = new Scanner(System.in);
    private static final AgendaTelefonica agenda = new AgendaTelefonica();

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("       AGENDA TELEFONICA - PUC GOIAS");
        System.out.println("       Projeto Integrador II-A");
        System.out.println("==============================================");

        int opcao = -1;
        do {
            exibirMenu();
            try {
                opcao = Integer.parseInt(entrada.nextLine().trim());

                switch (opcao) {
                    case 1: adicionar();   break;
                    case 2: listar();      break;
                    case 3: buscar();      break;
                    case 4: atualizar();   break;
                    case 5: remover();     break;
                    case 0: System.out.println("\nEncerrando a agenda. Ate logo!"); break;
                    default:
                        System.out.println("\n[!] Opcao invalida. Escolha um numero do menu.");
                }
            } catch (NumberFormatException e) {
                // Usuario digitou algo que nao e numero -> interface amigavel.
                System.out.println("\n[!] Entrada invalida. Digite apenas o numero da opcao.");
            } catch (IllegalArgumentException e) {
                // Erros de validacao lancados pela AgendaTelefonica.
                System.out.println("\n[!] " + e.getMessage());
            } catch (RuntimeException e) {
                // Erros de banco de dados (conexao, SQL, etc.).
                System.out.println("\n[ERRO] " + e.getMessage());
            }
        } while (opcao != 0);

        entrada.close();
    }

    private static void exibirMenu() {
        System.out.println("\n----------------- MENU -----------------");
        System.out.println("1 - Adicionar um novo contato");
        System.out.println("2 - Listar todos os contatos");
        System.out.println("3 - Buscar um contato pelo nome");
        System.out.println("4 - Atualizar um contato");
        System.out.println("5 - Remover um contato existente");
        System.out.println("0 - Sair do programa");
        System.out.print("Escolha uma opcao: ");
    }

    // ---------- Opcao 1: CREATE ----------
    private static void adicionar() {
        System.out.println("\n--- ADICIONAR CONTATO ---");
        System.out.print("Nome.....: ");
        String nome = entrada.nextLine();
        System.out.print("Telefone.: ");
        String telefone = entrada.nextLine();
        System.out.print("E-mail...: ");
        String email = entrada.nextLine();

        Contato contato = new Contato(nome, telefone, email);
        agenda.adicionarContato(contato);
        System.out.println("\n[OK] Contato adicionado com sucesso! (id " + contato.getId() + ")");
    }

    // ---------- Opcao 2: READ (todos) ----------
    private static void listar() {
        System.out.println("\n--- LISTA DE CONTATOS ---");
        List<Contato> contatos = agenda.listarContatos();

        if (contatos.isEmpty()) {
            System.out.println("Nenhum contato cadastrado na agenda.");
            return;
        }

        int i = 1;
        for (Contato c : contatos) {
            System.out.println("\nContato " + (i++) + ":");
            System.out.println(c);
        }
        System.out.println("\nTotal: " + contatos.size() + " contato(s).");
    }

    // ---------- Opcao 3: READ (por nome) ----------
    private static void buscar() {
        System.out.println("\n--- BUSCAR CONTATO ---");
        System.out.print("Digite o nome a buscar: ");
        String nome = entrada.nextLine();

        Contato contato = agenda.buscarContato(nome);
        if (contato == null) {
            System.out.println("\n[!] Nenhum contato encontrado com o nome \"" + nome + "\".");
        } else {
            System.out.println("\n[OK] Contato encontrado:");
            System.out.println(contato);
        }
    }

    // ---------- Opcao 4: UPDATE ----------
    private static void atualizar() {
        System.out.println("\n--- ATUALIZAR CONTATO ---");
        System.out.print("Nome do contato a atualizar: ");
        String nome = entrada.nextLine();

        // Confere se existe antes de pedir os novos dados.
        Contato existente = agenda.buscarContato(nome);
        if (existente == null) {
            System.out.println("\n[!] Contato \"" + nome + "\" nao existe na agenda.");
            return;
        }

        System.out.println("Dados atuais:");
        System.out.println(existente);
        System.out.print("\nNovo telefone: ");
        String novoTelefone = entrada.nextLine();
        System.out.print("Novo e-mail..: ");
        String novoEmail = entrada.nextLine();

        boolean atualizado = agenda.atualizarContato(existente.getNome(), novoTelefone, novoEmail);
        if (atualizado) {
            System.out.println("\n[OK] Contato atualizado com sucesso!");
        } else {
            System.out.println("\n[!] Nao foi possivel atualizar o contato.");
        }
    }

    // ---------- Opcao 5: DELETE ----------
    private static void remover() {
        System.out.println("\n--- REMOVER CONTATO ---");
        System.out.print("Id do contato a remover: ");
        Integer id = Integer.parseInt(entrada.nextLine().trim());

        boolean removido = agenda.removerContato(id);
        if (removido) {
            System.out.println("\n[OK] Contato removido com sucesso!");
        } else {
            System.out.println("\n[!] Nenhum contato encontrado com o id \"" + id + "\".");
        }
    }
}
