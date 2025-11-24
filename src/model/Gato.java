package model;

public class Gato extends Animal {

    public Gato() {
        super();
        setTipo(TipoAnimal.GATO);
    }

    public Gato(Integer id, String nome, Integer idade, String raca,
                StatusAnimal status, boolean vacinado, boolean vermifugado) {
        super(id, nome, idade, raca, status, TipoAnimal.GATO, vacinado, vermifugado);
    }

    public Gato(String nome, Integer idade, String raca) {
        super(nome, idade, raca, TipoAnimal.GATO);
    }

    @Override
    public void emitirSom() {
        System.out.println(getNome() + " diz: Miau!");
    }
}
