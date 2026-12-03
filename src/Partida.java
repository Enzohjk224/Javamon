public record Partida(String data, String jogador, String inimigo,
                      boolean vitoria, int vidaRestante, int turnos) {

    public String resultado() {
        return vitoria ? "Vitória" : "Derrota";
    }

    public String toLinha() {
        return String.join(";", data, jogador, inimigo,
                String.valueOf(vitoria), String.valueOf(vidaRestante), String.valueOf(turnos));
    }

    public static Partida deLinha(String linha) {
        String[] p = linha.split(";");
        return new Partida(p[0], p[1], p[2],
                Boolean.parseBoolean(p[3]), Integer.parseInt(p[4]), Integer.parseInt(p[5]));
    }
}
