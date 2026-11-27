import java.util.List;
import java.util.Random;

public class Pokedex {

    private static final Random RANDOM = new Random();

    private static final List<Pokemon> TODOS = List.of(
            new Pokemon("Charmander", 50,
                    new Ataque("Arranhão", 8), new Ataque("Brasa", 12),
                    new Ataque("Garra de Metal", 10), new Ataque("Lança-chamas", 15)),
            new Pokemon("Squirtle", 55,
                    new Ataque("Investida", 8), new Ataque("Jato de Bolhas", 11),
                    new Ataque("Mordida", 10), new Ataque("Hidro Bomba", 14)),
            new Pokemon("Bulbasaur", 55,
                    new Ataque("Investida", 8), new Ataque("Chicote de Vinha", 11),
                    new Ataque("Folha Navalha", 12), new Ataque("Raio Solar", 14)),
            new Pokemon("Pikachu", 45,
                    new Ataque("Choque do Trovão", 10), new Ataque("Ataque Rápido", 9),
                    new Ataque("Cauda de Ferro", 12), new Ataque("Trovão", 16)),
            new Pokemon("Ratata", 40,
                    new Ataque("Investida", 7), new Ataque("Mordida", 9),
                    new Ataque("Ataque Rápido", 8), new Ataque("Hiper Presa", 13)),
            new Pokemon("Pidgey", 42,
                    new Ataque("Tackle", 7), new Ataque("Ataque de Asa", 10),
                    new Ataque("Rajada", 11), new Ataque("Ataque Aéreo", 13)),
            new Pokemon("Geodude", 60,
                    new Ataque("Investida", 8), new Ataque("Lançar Pedra", 11),
                    new Ataque("Terremoto", 13), new Ataque("Explosão de Rocha", 15)),
            new Pokemon("Eevee", 48,
                    new Ataque("Investida", 8), new Ataque("Mordida", 10),
                    new Ataque("Ataque Rápido", 9), new Ataque("Pancada Dupla", 13))
    );

    public static List<Pokemon> todos() {
        return TODOS;
    }

    // Sorteia um inimigo diferente do pokémon do jogador (já devolve uma cópia)
    public static Pokemon sortearInimigo(Pokemon jogador) {
        Pokemon sorteado;
        do {
            sorteado = TODOS.get(RANDOM.nextInt(TODOS.size()));
        } while (sorteado.nome().equals(jogador.nome()));
        return sorteado.copia();
    }
}
