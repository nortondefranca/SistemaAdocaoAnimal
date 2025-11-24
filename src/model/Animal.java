package model;

public abstract class Animal implements CuidadosEspeciais {

    private Integer id;
    private String nome;
    private Integer idade;
    private String raca;
    private StatusAnimal status;
    private TipoAnimal tipo;
    private boolean vacinado;
    private boolean vermifugado;

    // Construtor vazio (sobrecarga)
    public Animal() {
        this.status = StatusAnimal.DISPONIVEL;
    }

    // Construtor completo (sobrecarga)
    public Animal(Integer id, String nome, Integer idade, String raca,
                  StatusAnimal status, TipoAnimal tipo,
                  boolean vacinado, boolean vermifugado) {
        this.id = id;
        this.nome = nome;
        this.idade = idade;
        this.raca = raca;
        this.status = status;
        this.tipo = tipo;
        this.vacinado = vacinado;
        this.vermifugado = vermifugado;
    }

    // Construtor sem ID (para novos registros)
    public Animal(String nome, Integer idade, String raca, TipoAnimal tipo) {
        this(null, nome, idade, raca, StatusAnimal.DISPONIVEL, tipo, false, false);
    }

    public abstract void emitirSom(); // sobrescrita nas subclasses

    // Implementação padrão de CuidadosEspeciais
    @Override
    public void vacinar() {
        this.vacinado = true;
    }

    @Override
    public void vermifugar() {
        this.vermifugado = true;
    }

    // Getters e setters (encapsulamento)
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

    public Integer getIdade() {
        return idade;
    }

    public void setIdade(Integer idade) {
        this.idade = idade;
    }

    public String getRaca() {
        return raca;
    }

    public void setRaca(String raca) {
        this.raca = raca;
    }

    public StatusAnimal getStatus() {
        return status;
    }

    public void setStatus(StatusAnimal status) {
        this.status = status;
    }

    public TipoAnimal getTipo() {
        return tipo;
    }

    public void setTipo(TipoAnimal tipo) {
        this.tipo = tipo;
    }

    public boolean isVacinado() {
        return vacinado;
    }

    public void setVacinado(boolean vacinado) {
        this.vacinado = vacinado;
    }

    public boolean isVermifugado() {
        return vermifugado;
    }

    public void setVermifugado(boolean vermifugado) {
        this.vermifugado = vermifugado;
    }

    @Override
    public String toString() {
        return "Animal{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", idade=" + idade +
                ", raca='" + raca + '\'' +
                ", tipo=" + tipo +
                ", status=" + status +
                ", vacinado=" + vacinado +
                ", vermifugado=" + vermifugado +
                '}';
    }
}
