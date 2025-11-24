package view;

import exception.AnimalIndisponivelException;
import exception.LimiteAdocoesException;
import model.Adocao;
import model.Adotante;
import model.Animal;
import model.Cachorro;
import model.Gato;
import model.StatusAnimal;
import model.TipoAnimal;
import service.AdocaoService;
import service.AdotanteService;
import service.AnimalService;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class MainSwing extends JFrame {

    private final AnimalService animalService;
    private final AdotanteService adotanteService;
    private final AdocaoService adocaoService;

    // Componentes da aba Animais
    private JTable tabelaAnimais;
    private DefaultTableModel modeloAnimais;
    private JTextField txtAnimalId;
    private JTextField txtAnimalNome;
    private JTextField txtAnimalIdade;
    private JTextField txtAnimalRaca;
    private JComboBox<TipoAnimal> cbAnimalTipo;
    private JComboBox<StatusAnimal> cbAnimalStatus;
    private JCheckBox chkVacinado;
    private JCheckBox chkVermifugado;

    // Componentes da aba Adotantes
    private JTable tabelaAdotantes;
    private DefaultTableModel modeloAdotantes;
    private JTextField txtAdotanteId;
    private JTextField txtAdotanteNome;
    private JTextField txtAdotanteTelefone;
    private JTextField txtAdotanteEmail;

    // Componentes da aba Adoções
    private JTable tabelaAdocoes;
    private DefaultTableModel modeloAdocoes;
    private JTextField txtAdocaoIdAdotante;
    private JTextField txtAdocaoIdAnimal;
    private JTextField txtAdocaoData;
    private JTextField txtFiltroAdotanteId;
    private JTextField txtFiltroDataInicio;
    private JTextField txtFiltroDataFim;

    private final DateTimeFormatter formatterData = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public MainSwing() {
        super("Sistema de Adoção de Animais - Interface Gráfica");
        this.animalService = new AnimalService();
        this.adotanteService = new AdotanteService();
        this.adocaoService = new AdocaoService();

        inicializarComponentes();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
    }

    private void inicializarComponentes() {
        JTabbedPane abas = new JTabbedPane();

        abas.addTab("Animais", criarPainelAnimais());
        abas.addTab("Adotantes", criarPainelAdotantes());
        abas.addTab("Adoções", criarPainelAdocoes());

        setLayout(new BorderLayout());
        add(abas, BorderLayout.CENTER);

        // Carregar dados iniciais
        carregarAnimais();
        carregarAdotantes();
        carregarAdocoes();
    }

    // ===================== ABA ANIMAIS =====================

    private JPanel criarPainelAnimais() {
        JPanel painel = new JPanel(new BorderLayout());

        // Topo: formulário
        JPanel form = new JPanel(new GridLayout(4, 4, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Dados do Animal"));

        txtAnimalId = new JTextField();
        txtAnimalId.setEditable(false);
        txtAnimalNome = new JTextField();
        txtAnimalIdade = new JTextField();
        txtAnimalRaca = new JTextField();
        cbAnimalTipo = new JComboBox<>(TipoAnimal.values());
        cbAnimalStatus = new JComboBox<>(StatusAnimal.values());
        chkVacinado = new JCheckBox("Vacinado");
        chkVermifugado = new JCheckBox("Vermifugado");

        form.add(new JLabel("ID:"));
        form.add(txtAnimalId);
        form.add(new JLabel("Nome:"));
        form.add(txtAnimalNome);

        form.add(new JLabel("Idade:"));
        form.add(txtAnimalIdade);
        form.add(new JLabel("Raça:"));
        form.add(txtAnimalRaca);

        form.add(new JLabel("Tipo:"));
        form.add(cbAnimalTipo);
        form.add(new JLabel("Status:"));
        form.add(cbAnimalStatus);

        form.add(chkVacinado);
        form.add(chkVermifugado);
        form.add(new JLabel());
        form.add(new JLabel());

        // Meio: botões
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNovo = new JButton("Novo");
        JButton btnSalvar = new JButton("Salvar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnRecarregar = new JButton("Recarregar");

        botoes.add(btnNovo);
        botoes.add(btnSalvar);
        botoes.add(btnExcluir);
        botoes.add(btnRecarregar);

        // Tabela
        modeloAnimais = new DefaultTableModel(
                new Object[]{"ID", "Nome", "Idade", "Raça", "Tipo", "Status", "Vacinado", "Vermifugado"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaAnimais = new JTable(modeloAnimais);
        JScrollPane scroll = new JScrollPane(tabelaAnimais);

        // Listeners
        btnNovo.addActionListener(e -> limparFormularioAnimal());
        btnRecarregar.addActionListener(e -> carregarAnimais());
        btnSalvar.addActionListener(e -> salvarAnimal());
        btnExcluir.addActionListener(e -> excluirAnimal());

        tabelaAnimais.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                carregarAnimalSelecionado();
            }
        });

        painel.add(form, BorderLayout.NORTH);
        painel.add(botoes, BorderLayout.CENTER);
        painel.add(scroll, BorderLayout.SOUTH);

        return painel;
    }

    private void limparFormularioAnimal() {
        txtAnimalId.setText("");
        txtAnimalNome.setText("");
        txtAnimalIdade.setText("");
        txtAnimalRaca.setText("");
        cbAnimalTipo.setSelectedIndex(0);
        cbAnimalStatus.setSelectedItem(StatusAnimal.DISPONIVEL);
        chkVacinado.setSelected(false);
        chkVermifugado.setSelected(false);
    }

    private void carregarAnimais() {
        try {
            modeloAnimais.setRowCount(0);
            List<Animal> animais = animalService.listarAnimais();
            for (Animal a : animais) {
                modeloAnimais.addRow(new Object[]{
                        a.getId(),
                        a.getNome(),
                        a.getIdade(),
                        a.getRaca(),
                        a.getTipo(),
                        a.getStatus(),
                        a.isVacinado(),
                        a.isVermifugado()
                });
            }
        } catch (SQLException e) {
            mostrarErro("Erro ao carregar animais: " + e.getMessage());
        }
    }

    private void carregarAnimalSelecionado() {
        int row = tabelaAnimais.getSelectedRow();
        if (row >= 0) {
            txtAnimalId.setText(modeloAnimais.getValueAt(row, 0).toString());
            txtAnimalNome.setText(String.valueOf(modeloAnimais.getValueAt(row, 1)));
            Object idadeObj = modeloAnimais.getValueAt(row, 2);
            txtAnimalIdade.setText(idadeObj == null ? "" : idadeObj.toString());
            txtAnimalRaca.setText(String.valueOf(modeloAnimais.getValueAt(row, 3)));
            cbAnimalTipo.setSelectedItem(modeloAnimais.getValueAt(row, 4));
            cbAnimalStatus.setSelectedItem(modeloAnimais.getValueAt(row, 5));
            chkVacinado.setSelected(Boolean.parseBoolean(modeloAnimais.getValueAt(row, 6).toString()));
            chkVermifugado.setSelected(Boolean.parseBoolean(modeloAnimais.getValueAt(row, 7).toString()));
        }
    }

    private void salvarAnimal() {
        String nome = txtAnimalNome.getText().trim();
        String idadeStr = txtAnimalIdade.getText().trim();
        String raca = txtAnimalRaca.getText().trim();
        TipoAnimal tipo = (TipoAnimal) cbAnimalTipo.getSelectedItem();
        StatusAnimal status = (StatusAnimal) cbAnimalStatus.getSelectedItem();
        boolean vacinado = chkVacinado.isSelected();
        boolean vermifugado = chkVermifugado.isSelected();

        if (nome.isEmpty() || raca.isEmpty() || tipo == null || status == null) {
            mostrarAviso("Nome, raça, tipo e status são obrigatórios.");
            return;
        }

        Integer idade = null;
        if (!idadeStr.isEmpty()) {
            try {
                idade = Integer.parseInt(idadeStr);
            } catch (NumberFormatException e) {
                mostrarAviso("Idade inválida. Use um número inteiro ou deixe em branco.");
                return;
            }
        }

        String idStr = txtAnimalId.getText().trim();

        try {
            if (idStr.isEmpty()) {
                // Novo
                Animal animal;
                if (tipo == TipoAnimal.CACHORRO) {
                    animal = new Cachorro(nome, idade, raca);
                } else {
                    animal = new Gato(nome, idade, raca);
                }
                animal.setStatus(status);
                animal.setVacinado(vacinado);
                animal.setVermifugado(vermifugado);

                animalService.cadastrarAnimal(animal);
                mostrarInfo("Animal cadastrado com sucesso! ID: " + animal.getId());
            } else {
                // Atualizar
                int id = Integer.parseInt(idStr);
                Animal animal = animalService.buscarPorId(id);
                if (animal == null) {
                    mostrarAviso("Animal não encontrado para atualização.");
                    return;
                }
                animal.setNome(nome);
                animal.setIdade(idade);
                animal.setRaca(raca);
                animal.setStatus(status);
                animal.setVacinado(vacinado);
                animal.setVermifugado(vermifugado);

                animalService.atualizarAnimal(animal);
                mostrarInfo("Animal atualizado com sucesso.");
            }
            carregarAnimais();
            limparFormularioAnimal();
        } catch (SQLException e) {
            mostrarErro("Erro ao salvar animal: " + e.getMessage());
        }
    }

    private void excluirAnimal() {
        String idStr = txtAnimalId.getText().trim();
        if (idStr.isEmpty()) {
            mostrarAviso("Selecione um animal na tabela para excluir.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir o animal ID " + idStr + "?",
                "Confirmação", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int id = Integer.parseInt(idStr);
                animalService.removerAnimal(id);
                mostrarInfo("Animal removido com sucesso.");
                carregarAnimais();
                limparFormularioAnimal();
            } catch (SQLException e) {
                mostrarErro("Erro ao remover animal: " + e.getMessage());
            }
        }
    }

    // ===================== ABA ADOTANTES =====================

    private JPanel criarPainelAdotantes() {
        JPanel painel = new JPanel(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(3, 4, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Dados do Adotante"));

        txtAdotanteId = new JTextField();
        txtAdotanteId.setEditable(false);
        txtAdotanteNome = new JTextField();
        txtAdotanteTelefone = new JTextField();
        txtAdotanteEmail = new JTextField();

        form.add(new JLabel("ID:"));
        form.add(txtAdotanteId);
        form.add(new JLabel("Nome:"));
        form.add(txtAdotanteNome);

        form.add(new JLabel("Telefone:"));
        form.add(txtAdotanteTelefone);
        form.add(new JLabel("Email:"));
        form.add(txtAdotanteEmail);

        form.add(new JLabel());
        form.add(new JLabel());
        form.add(new JLabel());
        form.add(new JLabel());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNovo = new JButton("Novo");
        JButton btnSalvar = new JButton("Salvar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnRecarregar = new JButton("Recarregar");

        botoes.add(btnNovo);
        botoes.add(btnSalvar);
        botoes.add(btnExcluir);
        botoes.add(btnRecarregar);

        modeloAdotantes = new DefaultTableModel(
                new Object[]{"ID", "Nome", "Telefone", "Email"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaAdotantes = new JTable(modeloAdotantes);
        JScrollPane scroll = new JScrollPane(tabelaAdotantes);

        btnNovo.addActionListener(e -> limparFormularioAdotante());
        btnSalvar.addActionListener(e -> salvarAdotante());
        btnExcluir.addActionListener(e -> excluirAdotante());
        btnRecarregar.addActionListener(e -> carregarAdotantes());

        tabelaAdotantes.getSelectionModel().addListSelectionListener(e -> carregarAdotanteSelecionado());

        painel.add(form, BorderLayout.NORTH);
        painel.add(botoes, BorderLayout.CENTER);
        painel.add(scroll, BorderLayout.SOUTH);

        return painel;
    }

    private void limparFormularioAdotante() {
        txtAdotanteId.setText("");
        txtAdotanteNome.setText("");
        txtAdotanteTelefone.setText("");
        txtAdotanteEmail.setText("");
    }

    private void carregarAdotantes() {
        try {
            modeloAdotantes.setRowCount(0);
            List<Adotante> adotantes = adotanteService.listarAdotantes();
            for (Adotante a : adotantes) {
                modeloAdotantes.addRow(new Object[]{
                        a.getId(),
                        a.getNome(),
                        a.getTelefone(),
                        a.getEmail()
                });
            }
        } catch (SQLException e) {
            mostrarErro("Erro ao carregar adotantes: " + e.getMessage());
        }
    }

    private void carregarAdotanteSelecionado() {
        int row = tabelaAdotantes.getSelectedRow();
        if (row >= 0) {
            txtAdotanteId.setText(modeloAdotantes.getValueAt(row, 0).toString());
            txtAdotanteNome.setText(String.valueOf(modeloAdotantes.getValueAt(row, 1)));
            txtAdotanteTelefone.setText(String.valueOf(modeloAdotantes.getValueAt(row, 2)));
            txtAdotanteEmail.setText(String.valueOf(modeloAdotantes.getValueAt(row, 3)));
        }
    }

    private void salvarAdotante() {
        String nome = txtAdotanteNome.getText().trim();
        String telefone = txtAdotanteTelefone.getText().trim();
        String email = txtAdotanteEmail.getText().trim();

        if (nome.isEmpty() || telefone.isEmpty() || email.isEmpty()) {
            mostrarAviso("Nome, telefone e email são obrigatórios.");
            return;
        }

        String idStr = txtAdotanteId.getText().trim();

        try {
            if (idStr.isEmpty()) {
                Adotante adotante = new Adotante(nome, telefone, email);
                adotanteService.cadastrarAdotante(adotante);
                mostrarInfo("Adotante cadastrado com sucesso! ID: " + adotante.getId());
            } else {
                int id = Integer.parseInt(idStr);
                Adotante adotante = adotanteService.buscarPorId(id);
                if (adotante == null) {
                    mostrarAviso("Adotante não encontrado para atualização.");
                    return;
                }
                adotante.setNome(nome);
                if (!telefone.isEmpty() && !email.isEmpty()) {
                    adotante.atualizarContato(telefone, email);
                } else if (!telefone.isEmpty()) {
                    adotante.atualizarContato(telefone);
                } else if (!email.isEmpty()) {
                    adotante.setEmail(email);
                }
                adotanteService.atualizarAdotante(adotante);
                mostrarInfo("Adotante atualizado com sucesso.");
            }

            carregarAdotantes();
            limparFormularioAdotante();
        } catch (SQLException e) {
            mostrarErro("Erro ao salvar adotante: " + e.getMessage());
        }
    }

    private void excluirAdotante() {
        String idStr = txtAdotanteId.getText().trim();
        if (idStr.isEmpty()) {
            mostrarAviso("Selecione um adotante na tabela para excluir.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir o adotante ID " + idStr + "?",
                "Confirmação", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int id = Integer.parseInt(idStr);
                adotanteService.removerAdotante(id);
                mostrarInfo("Adotante removido com sucesso.");
                carregarAdotantes();
                limparFormularioAdotante();
            } catch (SQLException e) {
                mostrarErro("Erro ao remover adotante: " + e.getMessage());
            }
        }
    }

    // ===================== ABA ADOÇÕES =====================

    private JPanel criarPainelAdocoes() {
        JPanel painel = new JPanel(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(3, 4, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Realizar Adoção"));

        txtAdocaoIdAdotante = new JTextField();
        txtAdocaoIdAnimal = new JTextField();
        txtAdocaoData = new JTextField();

        form.add(new JLabel("ID Adotante:"));
        form.add(txtAdocaoIdAdotante);
        form.add(new JLabel("ID Animal:"));
        form.add(txtAdocaoIdAnimal);

        form.add(new JLabel("Data (DD-MM-AAAA):"));
        form.add(txtAdocaoData);
        form.add(new JLabel());
        form.add(new JLabel());

        form.add(new JLabel());
        form.add(new JLabel());
        form.add(new JLabel());
        form.add(new JLabel());

        JPanel botoesTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRealizarAdocao = new JButton("Realizar Adoção");
        botoesTop.add(btnRealizarAdocao);

        JPanel filtros = new JPanel(new GridLayout(2, 4, 5, 5));
        filtros.setBorder(BorderFactory.createTitledBorder("Filtros"));

        txtFiltroAdotanteId = new JTextField();
        txtFiltroDataInicio = new JTextField();
        txtFiltroDataFim = new JTextField();

        filtros.add(new JLabel("ID Adotante (filtro):"));
        filtros.add(txtFiltroAdotanteId);
        filtros.add(new JLabel("Data inicial (DD-MM-AAAA):"));
        filtros.add(txtFiltroDataInicio);

        filtros.add(new JLabel("Data final (DD-MM-AAAA):"));
        filtros.add(txtFiltroDataFim);
        filtros.add(new JLabel());
        filtros.add(new JLabel());

        JPanel botoesFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnListarTodas = new JButton("Listar todas");
        JButton btnFiltrarAdotante = new JButton("Filtrar por adotante");
        JButton btnFiltrarPeriodo = new JButton("Filtrar por período");

        botoesFiltros.add(btnListarTodas);
        botoesFiltros.add(btnFiltrarAdotante);
        botoesFiltros.add(btnFiltrarPeriodo);

        modeloAdocoes = new DefaultTableModel(
                new Object[]{"ID", "Descrição"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaAdocoes = new JTable(modeloAdocoes);
        JScrollPane scroll = new JScrollPane(tabelaAdocoes);

        btnRealizarAdocao.addActionListener(e -> realizarAdocaoGUI());
        btnListarTodas.addActionListener(e -> carregarAdocoes());
        btnFiltrarAdotante.addActionListener(e -> filtrarAdocoesPorAdotante());
        btnFiltrarPeriodo.addActionListener(e -> filtrarAdocoesPorPeriodo());

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(form, BorderLayout.NORTH);
        topo.add(botoesTop, BorderLayout.CENTER);
        topo.add(filtros, BorderLayout.SOUTH);

        JPanel meio = new JPanel(new BorderLayout());
        meio.add(botoesFiltros, BorderLayout.NORTH);

        painel.add(topo, BorderLayout.NORTH);
        painel.add(meio, BorderLayout.CENTER);
        painel.add(scroll, BorderLayout.SOUTH);

        return painel;
    }

    private void realizarAdocaoGUI() {
        String idAdotanteStr = txtAdocaoIdAdotante.getText().trim();
        String idAnimalStr = txtAdocaoIdAnimal.getText().trim();
        String dataStr = txtAdocaoData.getText().trim();

        if (idAdotanteStr.isEmpty() || idAnimalStr.isEmpty() || dataStr.isEmpty()) {
            mostrarAviso("Preencha ID do adotante, ID do animal e data.");
            return;
        }

        try {
            int idAdotante = Integer.parseInt(idAdotanteStr);
            int idAnimal = Integer.parseInt(idAnimalStr);
            LocalDate data = parseData(dataStr);

            adocaoService.realizarAdocao(idAdotante, idAnimal, data);
            mostrarInfo("Adoção realizada com sucesso.");
            carregarAdocoes();
        } catch (NumberFormatException e) {
            mostrarAviso("IDs devem ser números inteiros.");
        } catch (DateTimeParseException e) {
            mostrarAviso("Data inválida. Use o formato DD-MM-AAAA.");
        } catch (LimiteAdocoesException | AnimalIndisponivelException e) {
            mostrarAviso("Regra de negócio: " + e.getMessage());
        } catch (SQLException e) {
            mostrarErro("Erro de banco de dados: " + e.getMessage());
        }
    }

    private void carregarAdocoes() {
        try {
            modeloAdocoes.setRowCount(0);
            List<Adocao> adocoes = adocaoService.listarTodas();
            for (Adocao a : adocoes) {
                modeloAdocoes.addRow(new Object[]{
                        a.getId(),
                        a.toString()
                });
            }
        } catch (SQLException e) {
            mostrarErro("Erro ao carregar adoções: " + e.getMessage());
        }
    }

    private void filtrarAdocoesPorAdotante() {
        String idStr = txtFiltroAdotanteId.getText().trim();
        if (idStr.isEmpty()) {
            mostrarAviso("Informe o ID do adotante para filtrar.");
            return;
        }
        try {
            int idAdotante = Integer.parseInt(idStr);
            modeloAdocoes.setRowCount(0);
            List<Adocao> adocoes = adocaoService.listarPorAdotante(idAdotante);
            for (Adocao a : adocoes) {
                modeloAdocoes.addRow(new Object[]{
                        a.getId(),
                        a.toString()
                });
            }
        } catch (NumberFormatException e) {
            mostrarAviso("ID do adotante deve ser um número inteiro.");
        } catch (SQLException e) {
            mostrarErro("Erro ao filtrar adoções: " + e.getMessage());
        }
    }

    private void filtrarAdocoesPorPeriodo() {
        String inicioStr = txtFiltroDataInicio.getText().trim();
        String fimStr = txtFiltroDataFim.getText().trim();

        if (inicioStr.isEmpty() || fimStr.isEmpty()) {
            mostrarAviso("Informe data inicial e data final.");
            return;
        }

        try {
            LocalDate inicio = parseData(inicioStr);
            LocalDate fim = parseData(fimStr);

            modeloAdocoes.setRowCount(0);
            List<Adocao> adocoes = adocaoService.listarPorPeriodo(inicio, fim);
            for (Adocao a : adocoes) {
                modeloAdocoes.addRow(new Object[]{
                        a.getId(),
                        a.toString()
                });
            }
        } catch (DateTimeParseException e) {
            mostrarAviso("Datas inválidas. Use o formato DD-MM-AAAA.");
        } catch (SQLException e) {
            mostrarErro("Erro ao filtrar adoções: " + e.getMessage());
        }
    }

    // ===================== UTILITÁRIOS =====================

    private void mostrarErro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarAviso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    private LocalDate parseData(String dataStr) {
        return LocalDate.parse(dataStr, formatterData);
    }

    // ===================== MAIN =====================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainSwing tela = new MainSwing();
            tela.setVisible(true);
        });
    }
}
