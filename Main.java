import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// ==========================================
// 1. CLASSE CLIENTE
// ==========================================
class Cliente {
    private int id;
    private String nome;

    public Cliente(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String toCSV() {
        return id + "," + nome;
    }
}

// ==========================================
// 2. CLASSE ORDEM DE SERVIÇO
// ==========================================
class OrdemServico {
    private int id;
    private String descricao;
    private double valor;
    private String status;
    private Cliente cliente;

    // Construtor para novas OS (Status padrão: Aberto)
    public OrdemServico(int id, String descricao, double valor, Cliente cliente) {
        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
        this.status = "Aberto";
        this.cliente = cliente;
    }

    // Construtor para restaurar OS do arquivo
    public OrdemServico(int id, String descricao, double valor, String status, Cliente cliente) {
        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
        this.status = status;
        this.cliente = cliente;
    }

    public int getId() { return id; }
    public String getDescricao() { return descricao; }
    public double getValor() { return valor; }
    public String getStatus() { return status; }
    public Cliente getCliente() { return cliente; }

    public void setStatus(String status) {
        this.status = status;
    }

    public String toCSV() {
        return id + ";" + descricao + ";" + valor + ";" + status + ";" + cliente.getId() + ";" + cliente.getNome();
    }
}

// ==========================================
// 3. CLASSE GERENCIADOR DE OS
// ==========================================
class GerenciadorOS {
    private List<OrdemServico> ordens;
    private final String ARQUIVO = "ordens_servico.txt";

    public GerenciadorOS() {
        this.ordens = new ArrayList<>();
        carregarDados(); // Carrega os dados automaticamente ao iniciar
    }

    public void adicionarOS(OrdemServico os) {
        ordens.add(os);
        salvarDados(); // Salva no arquivo sempre que adiciona
    }

    public void listarOS() {
        if (ordens.isEmpty()) {
            System.out.println("\n[!] Nenhuma ordem de serviço cadastrada.");
            return;
        }
        System.out.println("\n=======================================================");
        System.out.println("             LISTA DE ORDENS DE SERVIÇO                ");
        System.out.println("=======================================================");
        for (OrdemServico os : ordens) {
            System.out.printf("ID: %d | Cliente: %s (ID: %d) | Serviço: %s | Valor: R$ %.2f | Status: [%s]\n",
                    os.getId(), os.getCliente().getNome(), os.getCliente().getId(),
                    os.getDescricao(), os.getValor(), os.getStatus());
        }
        System.out.println("=======================================================");
    }

    public boolean atualizarStatus(int id, String novoStatus) {
        for (OrdemServico os : ordens) {
            if (os.getId() == id) {
                os.setStatus(novoStatus);
                salvarDados(); // Grava a alteração no arquivo
                return true;
            }
        }
        return false;
    }

    public void salvarDados() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARQUIVO))) {
            for (OrdemServico os : ordens) {
                bw.write(os.toCSV());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Erro ao salvar dados no arquivo: " + e.getMessage());
        }
    }

    public void carregarDados() {
        File file = new File(ARQUIVO);
        if (!file.exists()) return;

        ordens.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(ARQUIVO))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] dados = linha.split(";");
                if (dados.length == 6) {
                    int id = Integer.parseInt(dados[0]);
                    String descricao = dados[1];
                    double valor = Double.parseDouble(dados[2]);
                    String status = dados[3];

                    int idCliente = Integer.parseInt(dados[4]);
                    String nomeCliente = dados[5];

                    Cliente cliente = new Cliente(idCliente, nomeCliente);
                    OrdemServico os = new OrdemServico(id, descricao, valor, status, cliente);
                    ordens.add(os);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Erro ao carregar dados do arquivo: " + e.getMessage());
        }
    }
}

// ==========================================
// 4. CLASSE PRINCIPAL (O ARQUIVO DEVE TER ESSE NOME)
// ==========================================
public class Main {
    public static void main(String[] args) {
        GerenciadorOS gerenciador = new GerenciadorOS();
        Scanner scanner = new Scanner(System.in);
        int opcao = 0;

        do {
            System.out.println("\n=== SISTEMA DE GESTÃO DE OS ===");
            System.out.println("1. Criar Nova Ordem de Serviço");
            System.out.println("2. Listar Todas as OS");
            System.out.println("3. Atualizar Status de uma OS");
            System.out.println("4. Sair");
            System.out.print("Escolha uma opção: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcao = -1; // Evita que o programa quebre se digitarem letras
            }

            switch (opcao) {
                case 1:
                    try {
                        System.out.println("\n--- Nova Ordem de Serviço ---");
                        System.out.print("Digite o ID da OS: ");
                        int idOS = Integer.parseInt(scanner.nextLine());
                        System.out.print("Descrição do Serviço: ");
                        String descricao = scanner.nextLine();
                        System.out.print("Valor do Serviço (R$): ");
                        double valor = Double.parseDouble(scanner.nextLine());

                        System.out.print("ID do Cliente: ");
                        int idCliente = Integer.parseInt(scanner.nextLine());
                        System.out.print("Nome do Cliente: ");
                        String nomeCliente = scanner.nextLine();

                        Cliente cliente = new Cliente(idCliente, nomeCliente);
                        OrdemServico novaOS = new OrdemServico(idOS, descricao, valor, cliente);

                        gerenciador.adicionarOS(novaOS);
                        System.out.println("[V] Ordem de Serviço criada com sucesso!");
                    } catch (NumberFormatException e) {
                        System.out.println("[X] Erro: Digite valores válidos para ID e Valor.");
                    }
                    break;

                case 2:
                    gerenciador.listarOS();
                    break;

                case 3:
                    try {
                        System.out.println("\n--- Atualizar Status ---");
                        System.out.print("Digite o ID da OS: ");
                        int idProcurado = Integer.parseInt(scanner.nextLine());
                        System.out.print("Novo Status (ex: Em Andamento, Concluído, Cancelado): ");
                        String novoStatus = scanner.nextLine();

                        if (gerenciador.atualizarStatus(idProcurado, novoStatus)) {
                            System.out.println("[V] Status atualizado com sucesso!");
                        } else {
                            System.out.println("[X] Erro: Ordem de Serviço não encontrada.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("[X] Erro: ID inválido.");
                    }
                    break;

                case 4:
                    System.out.println("\nEncerrando o sistema. Até logo!");
                    break;

                default:
                    System.out.println("\n[!] Opção inválida! Tente novamente.");
                    break;
            }
        } while (opcao != 4);

        scanner.close();
    }
}