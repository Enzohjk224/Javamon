import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class Batalha {

    // Quantidade de cenários (fundo1.png + chao1.png, fundo2.png + chao2.png, ...)
    private static final int TOTAL_CENARIOS = 3;

    private final Random random = new Random();

    private Stage stage;
    private Pokemon aliado;
    private Pokemon inimigo;
    private int turnos;

    private ProgressBar barraAliado;
    private ProgressBar barraInimigo;
    private Label vidaAliadoTxt;
    private Label vidaInimigoTxt;
    private Label log;
    private Button[] botoesAtaque;
    private HBox caixaFim;

    public Scene criarCena(Stage stage, Pokemon escolhido) {
        this.stage = stage;
        this.aliado = escolhido.copia();              // cópia: o original não perde vida
        this.inimigo = Pokedex.sortearInimigo(aliado);
        this.turnos = 0;

        barraInimigo = criarBarraVida();
        vidaInimigoTxt = new Label();
        barraAliado = criarBarraVida();
        vidaAliadoTxt = new Label();

        // ---------- CAMPO ----------
        Pane campo = new Pane();
        campo.setPrefSize(800, 380);
        campo.setMinSize(800, 380);
        campo.setMaxSize(800, 380);

        // Sorteia o cenário: fundoN.png combina com chaoN.png
        int cenario = random.nextInt(TOTAL_CENARIOS) + 1;

        // 1) Fundo ocupando o campo inteiro
        ImageView fundo = imagem("/imagens/fundo" + cenario + ".png", 800);
        fundo.setFitHeight(380);
        fundo.setPreserveRatio(false);   // estica para preencher exatamente 800x380

        // 2) Chão: a imagem já tem as duas plataformas, então cobre o campo inteiro
        ImageView chao = imagem("/imagens/chao" + cenario + ".png", 800);
        chao.setFitHeight(380);
        chao.setPreserveRatio(false);

        // 3) Sprites: inimigo de frente (nome.png), aliado de costas (nomeBatalha.png)
        ImageView spriteInimigo = sprite(inimigo, 170, false);
        spriteInimigo.setLayoutX(525);
        spriteInimigo.setLayoutY(45);

        ImageView spriteAliado = sprite(aliado, 210, true);
        spriteAliado.setLayoutX(80);
        spriteAliado.setLayoutY(160);

        // 4) Caixas de info
        VBox infoInimigo = criarPainel(inimigo, barraInimigo, vidaInimigoTxt);
        infoInimigo.setLayoutX(40);
        infoInimigo.setLayoutY(40);

        VBox infoAliado = criarPainel(aliado, barraAliado, vidaAliadoTxt);
        infoAliado.setLayoutX(500);
        infoAliado.setLayoutY(260);

        // A ORDEM importa: o último fica na frente
        campo.getChildren().addAll(fundo, chao,
                spriteInimigo, spriteAliado, infoInimigo, infoAliado);

        // ---------- PAINEL INFERIOR ----------
        log = new Label("O que " + aliado.nome() + " vai fazer?");
        log.setWrapText(true);
        log.setAlignment(Pos.TOP_LEFT);
        log.setPrefSize(400, 180);
        log.setMinSize(400, 180);
        log.setStyle("-fx-background-color: white; -fx-border-color: #404040; -fx-border-width: 4;"
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 15; -fx-font-size: 18px;");

        // Botões de ataque: o nome e o dano vêm do próprio Pokémon
        GridPane grade = new GridPane();
        grade.setHgap(8);
        grade.setVgap(8);
        grade.setAlignment(Pos.CENTER);
        botoesAtaque = new Button[aliado.ataques().length];
        for (int i = 0; i < botoesAtaque.length; i++) {
            final int indice = i;
            Ataque a = aliado.ataques()[i];
            botoesAtaque[i] = Estilo.botao(a.nome() + " (" + a.dano() + ")");
            botoesAtaque[i].setPrefSize(160, 70);
            botoesAtaque[i].setOnAction(e -> executarTurno(indice));
            grade.add(botoesAtaque[i], i % 2, i / 2);
        }

        // Botões de fim de batalha (aparecem no lugar dos ataques)
        Button jogarDeNovo = Estilo.botao("Jogar de novo");
        Button menu = Estilo.botao("Menu");
        Button historico = Estilo.botao("Histórico");
        jogarDeNovo.setOnAction(e -> stage.setScene(new SelectPokemon().criarCena(stage)));
        menu.setOnAction(e -> stage.setScene(new Menu().criarCena(stage)));
        historico.setOnAction(e -> stage.setScene(new Historico().criarCena(stage)));
        caixaFim = new HBox(10, jogarDeNovo, menu, historico);
        caixaFim.setAlignment(Pos.CENTER);
        caixaFim.setVisible(false);
        caixaFim.setManaged(false);

        VBox direita = new VBox(10, grade, caixaFim);
        direita.setAlignment(Pos.CENTER);
        HBox.setHgrow(direita, Priority.ALWAYS);

        HBox painel = new HBox(15, log, direita);
        painel.setPadding(new Insets(15));
        painel.setPrefHeight(220);
        painel.setStyle("-fx-background-color: #305078;");

        atualizarBarras();

        VBox raiz = new VBox(campo, painel);
        return new Scene(raiz, 800, 600);
    }

    // Carrega qualquer imagem da pasta de recursos (se não achar, fica vazia)
    private ImageView imagem(String caminho, double largura) {
        var stream = getClass().getResourceAsStream(caminho);
        ImageView v = new ImageView();
        if (stream != null) {
            v.setImage(new Image(stream));
        }
        v.setFitWidth(largura);
        v.setPreserveRatio(true);
        v.setSmooth(false);
        return v;
    }

    // deCostas = true usa nomeBatalha.png (aliado); false usa nome.png (inimigo)
    private ImageView sprite(Pokemon p, double largura, boolean deCostas) {
        String arquivo = p.nome().toLowerCase() + (deCostas ? "Batalha" : "") + ".png";
        return imagem("/imagens/" + arquivo, largura);
    }

    private VBox criarPainel(Pokemon p, ProgressBar barra, Label vidaTxt) {
        Label nome = new Label(p.nome().toUpperCase());
        nome.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        VBox painel = new VBox(4, nome, barra, vidaTxt);
        painel.setAlignment(Pos.CENTER_LEFT);
        painel.setPadding(new Insets(10));
        painel.setStyle("-fx-background-color: #f8f8d8; -fx-border-color: #404040; -fx-border-width: 3;"
                + "-fx-border-radius: 10; -fx-background-radius: 10;");
        return painel;
    }

    private ProgressBar criarBarraVida() {
        ProgressBar barra = new ProgressBar(1.0);
        barra.setPrefWidth(250);
        barra.setPrefHeight(18);
        return barra;
    }

    private void executarTurno(int indiceAtaque) {
        turnos++;

        // Ataque do jogador
        Ataque meu = aliado.ataques()[indiceAtaque];
        inimigo.receberDano(meu.dano());
        String mensagem = aliado.nome() + " usou " + meu.nome() + "! (-" + meu.dano() + ")";
        atualizarBarras();

        if (!inimigo.estaVivo()) {
            log.setText(mensagem);
            terminar(true);
            return;
        }

        // Contra-ataque do inimigo (ataque sorteado)
        Ataque deles = inimigo.ataques()[random.nextInt(inimigo.ataques().length)];
        aliado.receberDano(deles.dano());
        mensagem += "\n" + inimigo.nome() + " usou " + deles.nome() + "! (-" + deles.dano() + ")";
        log.setText(mensagem);
        atualizarBarras();

        if (!aliado.estaVivo()) {
            terminar(false);
        }
    }

    private void atualizarBarras() {
        atualizarBarra(barraAliado, vidaAliadoTxt, aliado);
        atualizarBarra(barraInimigo, vidaInimigoTxt, inimigo);
    }

    private void atualizarBarra(ProgressBar barra, Label texto, Pokemon p) {
        barra.setProgress(p.percentualVida());
        barra.setStyle("-fx-accent: " + Estilo.corVida(p.percentualVida()) + ";");
        texto.setText(p.vida() + " / " + p.vidaMax());
    }

    private void terminar(boolean vitoria) {
        for (Button b : botoesAtaque) {
            b.setDisable(true);
        }

        // Salva a partida no histórico
        String data = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        Historico.salvar(new Partida(data, aliado.nome(), inimigo.nome(), vitoria, aliado.vida(), turnos));

        caixaFim.setVisible(true);
        caixaFim.setManaged(true);

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Javamon");
        alerta.setHeaderText("Batalha finalizada!");
        alerta.setContentText(vitoria
                ? "Você venceu a batalha em " + turnos + " turnos!"
                : "Você perdeu a batalha...");
        alerta.showAndWait();
    }
}
