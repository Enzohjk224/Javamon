import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.ContentDisplay;

public class SelectPokemon {

    private Pokemon escolhido;

    public Scene criarCena(Stage stage) {
        Label titulo = Estilo.titulo("Escolha seu Pokémon");
        Label detalhes = new Label("Clique em um Pokémon para ver os detalhes");
        detalhes.setStyle("-fx-font-size: 14px;");
        detalhes.setMinHeight(130);

        Button iniciar = Estilo.botao("Iniciar batalha");
        iniciar.setDisable(true);
        Button voltar = Estilo.botao("Voltar");

        ToggleGroup grupo = new ToggleGroup();
        FlowPane lista = new FlowPane(10, 10);
        lista.setAlignment(Pos.CENTER);
        lista.setMaxWidth(600);

        for (Pokemon p : Pokedex.todos()) {
            ToggleButton tb = new ToggleButton(p.nome());
            tb.setToggleGroup(grupo);
            tb.setUserData(p);
            tb.setPrefSize(130, 100);

            ImageView view = new ImageView(
                    new Image(getClass().getResourceAsStream("/imagens/" + p.nome().toLowerCase() + ".png"))
            );
            view.setFitWidth(64);
            view.setPreserveRatio(true);

            tb.setGraphic(view);
            tb.setContentDisplay(ContentDisplay.TOP);


            lista.getChildren().add(tb);
        }

        grupo.selectedToggleProperty().addListener((obs, antigo, novo) -> {
            if (novo == null) {
                escolhido = null;
                iniciar.setDisable(true);
                detalhes.setText("Clique em um Pokémon para ver os detalhes");
            } else {
                escolhido = (Pokemon) novo.getUserData();
                iniciar.setDisable(false);
                detalhes.setText(escolhido.toString());
            }
        });

        iniciar.setOnAction(e -> stage.setScene(new Batalha().criarCena(stage, escolhido)));
        voltar.setOnAction(e -> stage.setScene(new Menu().criarCena(stage)));

        VBox layout = new VBox(20, titulo, lista, detalhes, iniciar, voltar);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle(Estilo.FUNDO);
        return new Scene(layout, 800, 600);
    }
}
