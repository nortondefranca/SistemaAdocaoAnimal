package model;

public class Cachorro extends Animal {

    public Cachorro() {
        super();
        setTipo(TipoAnimal.CACHORRO);
    }

    public Cachorro(Integer id, String nome, Integer idade, String raca,
                    StatusAnimal status, boolean vacinado, boolean vermifugado) {
        super(id, nome, idade, raca, status, TipoAnimal.CACHORRO, vacinado, vermifugado);
    }

    public Cachorro(String nome, Integer idade, String raca) {
        super(nome, idade, raca, TipoAnimal.CACHORRO);
    }

    @Override
    public void emitirSom() {
        System.out.println(getNome() + " diz: Au au!");
    }
}
