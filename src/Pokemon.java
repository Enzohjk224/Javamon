import java.util.Random;

public class Pokemon {

    private final String nome;
    private final int vidaMax;
    private final Ataque[] ataques;
    private int vida;

    public Pokemon(String nome, int vidaMax, Ataque... ataques) {
        this.nome = nome;
        this.vidaMax = vidaMax;
        this.vida = vidaMax;
        this.ataques = ataques;
    }

    public String getCaminhoImagem() {
        return "/imagens/" + nome.toLowerCase() + ".png";
    }


    public String nome() { return nome; }
    public int vida() { return vida; }
    public int vidaMax() { return vidaMax; }
    public Ataque[] ataques() { return ataques; }

    public void receberDano(int dano) {
        vida = Math.max(0, vida - dano);
    }

    public boolean estaVivo() {
        return vida > 0;
    }

    public double percentualVida() {
        return (double) vida / vidaMax;
    }

    // Cada batalha usa uma cópia, assim o Pokémon original da Pokedex nunca perde vida
    public Pokemon copia() {
        return new Pokemon(nome, vidaMax, ataques);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(nome).append("\nVida: ").append(vida).append("/").append(vidaMax).append("\nAtaques:");
        for (Ataque a : ataques) {
            sb.append("\n  - ").append(a.nome()).append(" (dano ").append(a.dano()).append(")");
        }
        return sb.toString();
    }
}
