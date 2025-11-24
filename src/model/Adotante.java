package model;

public class Adotante {

    private Integer id;
    private String nome;
    private String telefone;
    private String email;
    private int qtdAnimaisAdotados;

    // Construtor vazio
    public Adotante() {
    }

    // Construtor sem ID (sobrecarga)
    public Adotante(String nome, String telefone, String email) {
        this(null, nome, telefone, email, 0);
    }

    // Construtor completo (sobrecarga)
    public Adotante(Integer id, String nome, String telefone,
                    String email, int qtdAnimaisAdotados) {
        this.id = id;
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
        this.qtdAnimaisAdotados = qtdAnimaisAdotados;
    }

    // Sobrecarga de método de atualização de contato
    public void atualizarContato(String telefone) {
        this.telefone = telefone;
    }

    public void atualizarContato(String telefone, String email) {
        this.telefone = telefone;
        this.email = email;
    }

    // Getters e setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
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

    public int getQtdAnimaisAdotados() {
        return qtdAnimaisAdotados;
    }

    public void setQtdAnimaisAdotados(int qtdAnimaisAdotados) {
        this.qtdAnimaisAdotados = qtdAnimaisAdotados;
    }

    public void incrementarQtdAnimais() {
        this.qtdAnimaisAdotados++;
    }

    public void decrementarQtdAnimais() {
        if (this.qtdAnimaisAdotados > 0) {
            this.qtdAnimaisAdotados--;
        }
    }

    @Override
    public String toString() {
        return "Adotante{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", telefone='" + telefone + '\'' +
                ", email='" + email + '\'' +
                ", qtdAnimaisAdotados=" + qtdAnimaisAdotados +
                '}';
    }
}
