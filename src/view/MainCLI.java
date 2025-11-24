package view;

import exception.AnimalIndisponivelException;
import exception.LimiteAdocoesException;
import model.*;
import service.AdocaoService;
import service.AdotanteService;
import service.AnimalService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class MainCLI {

    private final AnimalService animalService;
    private final AdotanteService adotanteService;
    private final AdocaoService adocaoService;
    private final Scanner scanner;

    public MainCLI() {
        this.animalService = new AnimalService();
        this.adotanteService = new AdotanteService();
        this.adocaoService = new AdocaoService();
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        MainCLI app = new MainCLI();
        app.executar();
    }

    public void executar() {
        int opcao;
        do {
            exibirMenu();
            opcao = lerInt("Escolha uma opção: ");

            try {
                switch (opcao) {
                    case 1:
                        cadastrarAnimal();
                        break;
                    case 2:
                        listarAnimais();
                        break;
                    case 3:
                        atualizarAnimal();
                        break;
                    case 4:
                        removerAnimal();
                        break;
                    case 5:
                        cadastrarAdotante();
                        break;
                    case 6:
                        listarAdotantes();
                        break;
                    case 7:
                        atualizarAdotante();
                        break;
                    case 8:
                        removerAdotante();
                        break;
                    case 9:
                        realizarAdocao();
                        break;
                    case 10:
                        listarAdocoes();
                        break;
                    case 0:
                        System.out.println("Encerrando o sistema...");
                        break;
                    default:
                        System.out.println("Opção inválida.");
                }
            } catch (SQLException e) {
                System.out.println("Erro de banco de dados: " + e.getMessage());
            } catch (LimiteAdocoesException | AnimalIndisponivelException e) {
                System.out.println("Regra de negócio violada: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
            }
            System.out.println();

        } while (opcao != 0);
    }

    private void exibirMenu() {
        System.out.println("=== Sistema de Adoção de Animais ===");
        System.out.println("1 - Cadastrar animal");
        System.out.println("2 - Listar animais");
        System.out.println("3 - Atualizar animal");
        System.out.println("4 - Remover animal");
        System.out.println("5 - Cadastrar adotante");
        System.out.println("6 - Listar adotantes");
        System.out.println("7 - Atualizar adotante");
        System.out.println("8 - Remover adotante");
        System.out.println("9 - Realizar adoção");
        System.out.println("10 - Listar adoções (com filtros)");
        System.out.println("0 - Sair");
    }

    // ================== ANIMAIS ==================

    private void cadastrarAnimal() throws SQLException {
        System.out.println("=== Cadastro de Animal ===");
        String nome = lerString("Nome: ");
        Integer idade = lerIntOpcional("Idade (ou deixe vazio): ");
        String raca = lerString("Raça: ");

        System.out.println("Tipo do animal:");
        System.out.println("1 - Cachorro");
        System.out.println("2 - Gato");
        int tipoOpcao = lerInt("Escolha: ");

        Animal animal;
        if (tipoOpcao == 1) {
            animal = new Cachorro(nome, idade, raca);
        } else if (tipoOpcao == 2) {
            animal = new Gato(nome, idade, raca);
        } else {
            System.out.println("Tipo inválido. Cadastro cancelado.");
            return;
        }

        animalService.cadastrarAnimal(animal);
        System.out.println("Animal cadastrado com sucesso! ID: " + animal.getId());
    }

    private void listarAnimais() throws SQLException {
        System.out.println("=== Lista de Animais ===");
        List<Animal> animais = animalService.listarAnimais();
        if (animais.isEmpty()) {
            System.out.println("Nenhum animal cadastrado.");
        } else {
            for (Animal a : animais) {
                System.out.println(a);
            }
        }
    }

    private void atualizarAnimal() throws SQLException {
        System.out.println("=== Atualizar Animal ===");
        int id = lerInt("ID do animal: ");
        Animal animal = animalService.buscarPorId(id);
        if (animal == null) {
            System.out.println("Animal não encontrado.");
            return;
        }

        String nome = lerString("Nome (" + animal.getNome() + "): ");
        Integer idade = lerIntOpcional("Idade (" + animal.getIdade() + "): ");
        String raca = lerString("Raça (" + animal.getRaca() + "): ");

        System.out.println("Status atual: " + animal.getStatus());
        System.out.println("1 - DISPONIVEL");
        System.out.println("2 - ADOTADO");
        int opcStatus = lerInt("Novo status (ou 0 para manter): ");
        if (opcStatus == 1) {
            animal.setStatus(StatusAnimal.DISPONIVEL);
        } else if (opcStatus == 2) {
            animal.setStatus(StatusAnimal.ADOTADO);
        }

        System.out.println("Vacinado? (S/N) [" + (animal.isVacinado() ? "S" : "N") + "]: ");
        String respV = scanner.nextLine().trim();
        if (!respV.isEmpty()) {
            animal.setVacinado(respV.equalsIgnoreCase("S"));
        }

        System.out.println("Vermifugado? (S/N) [" + (animal.isVermifugado() ? "S" : "N") + "]: ");
        String respVe = scanner.nextLine().trim();
        if (!respVe.isEmpty()) {
            animal.setVermifugado(respVe.equalsIgnoreCase("S"));
        }

        if (!nome.isEmpty()) {
            animal.setNome(nome);
        }
        if (idade != null) {
            animal.setIdade(idade);
        }
        if (!raca.isEmpty()) {
            animal.setRaca(raca);
        }

        animalService.atualizarAnimal(animal);
        System.out.println("Animal atualizado com sucesso.");
    }

    private void removerAnimal() throws SQLException {
        System.out.println("=== Remover Animal ===");
        int id = lerInt("ID do animal: ");
        animalService.removerAnimal(id);
        System.out.println("Animal removido com sucesso.");
    }

    // ================== ADOTANTES ==================

    private void cadastrarAdotante() throws SQLException {
        System.out.println("=== Cadastro de Adotante ===");
        String nome = lerString("Nome: ");
        String telefone = lerString("Telefone: ");
        String email = lerString("Email: ");

        Adotante adotante = new Adotante(nome, telefone, email);
        adotanteService.cadastrarAdotante(adotante);
        System.out.println("Adotante cadastrado com sucesso! ID: " + adotante.getId());
    }

    private void listarAdotantes() throws SQLException {
        System.out.println("=== Lista de Adotantes ===");
        List<Adotante> adotantes = adotanteService.listarAdotantes();
        if (adotantes.isEmpty()) {
            System.out.println("Nenhum adotante cadastrado.");
        } else {
            for (Adotante a : adotantes) {
                System.out.println(a);
            }
        }
    }

    private void atualizarAdotante() throws SQLException {
        System.out.println("=== Atualizar Adotante ===");
        int id = lerInt("ID do adotante: ");
        Adotante adotante = adotanteService.buscarPorId(id);
        if (adotante == null) {
            System.out.println("Adotante não encontrado.");
            return;
        }

        String nome = lerString("Nome (" + adotante.getNome() + "): ");
        String telefone = lerString("Telefone (" + adotante.getTelefone() + "): ");
        String email = lerString("Email (" + adotante.getEmail() + "): ");

        if (!nome.isEmpty()) {
            adotante.setNome(nome);
        }
        if (!telefone.isEmpty() && !email.isEmpty()) {
            adotante.atualizarContato(telefone, email);
        } else if (!telefone.isEmpty()) {
            adotante.atualizarContato(telefone);
        } else if (!email.isEmpty()) {
            adotante.setEmail(email);
        }

        adotanteService.atualizarAdotante(adotante);
        System.out.println("Adotante atualizado com sucesso.");
    }

    private void removerAdotante() throws SQLException {
        System.out.println("=== Remover Adotante ===");
        int id = lerInt("ID do adotante: ");
        adotanteService.removerAdotante(id);
        System.out.println("Adotante removido com sucesso.");
    }

    // ================== ADOÇÕES ==================

    private void realizarAdocao() throws SQLException,
            LimiteAdocoesException, AnimalIndisponivelException {

        System.out.println("=== Realizar Adoção ===");
        int idAdotante = lerInt("ID do adotante: ");
        int idAnimal = lerInt("ID do animal: ");

        LocalDate data = lerData("Data da adoção (DD-MM-AAAA): ");
        
        adocaoService.realizarAdocao(idAdotante, idAnimal, data);
        System.out.println("Adoção realizada com sucesso.");
    }

    private void listarAdocoes() throws SQLException {
        System.out.println("=== Listar Adoções ===");
        System.out.println("1 - Listar todas");
        System.out.println("2 - Filtrar por adotante");
        System.out.println("3 - Filtrar por período de datas");
        int opc = lerInt("Escolha: ");

        List<Adocao> adocoes;

        switch (opc) {
            case 1:
                adocoes = adocaoService.listarTodas();
                break;
            case 2:
                int idAdotante = lerInt("ID do adotante: ");
                adocoes = adocaoService.listarPorAdotante(idAdotante);
                break;
            case 3:
                LocalDate inicio = lerData("Data inicial (DD-MM-AAAA): ");
                LocalDate fim = lerData("Data final (DD-MM-AAAA): ");
                adocoes = adocaoService.listarPorPeriodo(inicio, fim);
                break;
            default:
                System.out.println("Opção inválida.");
                return;
        }

        if (adocoes.isEmpty()) {
            System.out.println("Nenhuma adoção encontrada.");
        } else {
            for (Adocao a : adocoes) {
                System.out.println(a);
            }
        }
    }

    // ================== MÉTODOS AUXILIARES ==================

    private int lerInt(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String linha = scanner.nextLine();
            try {
                return Integer.parseInt(linha.trim());
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido, digite um número inteiro.");
            }
        }
    }

    private Integer lerIntOpcional(String mensagem) {
        System.out.print(mensagem);
        String linha = scanner.nextLine();
        if (linha.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(linha.trim());
        } catch (NumberFormatException e) {
            System.out.println("Valor inválido. Será mantido nulo.");
            return null;
        }
    }

    private String lerString(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine();
    }

    private LocalDate lerData(String mensagem) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        
        while (true) {
            System.out.print(mensagem);
            String linha = scanner.nextLine();
            try {
                return LocalDate.parse(linha.trim(), formatter);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato DD-MM-AAAA.");
            }
        }
    }
}
