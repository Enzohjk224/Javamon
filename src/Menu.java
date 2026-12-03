import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Menu {

    public Scene criarCena(Stage stage) {

        Image logo = new Image(
                getClass().getResource(
                        "/imagens/logotipo.png"
                ).toExternalForm()
        );

        ImageView imagemLogo = new ImageView(logo);

        imagemLogo.setFitWidth(500);
        imagemLogo.setPreserveRatio(true);
        imagemLogo.setSmooth(true);

        Label titulo = Estilo.titulo("Bem vindo ao Javamon");
        Button iniciar = Estilo.botao("Iniciar");
        Button historico = Estilo.botao("Histórico");
        Button sair = Estilo.botao("Sair");

        iniciar.setOnAction(e -> stage.setScene(new SelectPokemon().criarCena(stage)));
        historico.setOnAction(e -> stage.setScene(new Historico().criarCena(stage)));
        sair.setOnAction(e -> stage.close());

        VBox layout = new VBox(25, imagemLogo, titulo, iniciar, historico, sair);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle(Estilo.FUNDO);
        return new Scene(layout, 800, 600);
    }
}
