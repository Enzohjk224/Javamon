import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class Estilo {

    public static final String FUNDO = "-fx-background-color: #f4f1de;";

    public static Label titulo(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #3d405b;");
        return l;
    }

    public static Button botao(String texto) {
        Button b = new Button(texto);
        b.setPrefWidth(200);
        b.setStyle("-fx-font-size: 14px; -fx-background-color: #3d405b; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-cursor: hand;");
        return b;
    }

    // Verde, amarelo ou vermelho conforme a vida que sobrou
    public static String corVida(double percentual) {
        if (percentual > 0.5) return "#43b96a";
        if (percentual > 0.2) return "#f2c14e";
        return "#e05252";
    }
}
