import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public class Historico {

    // Salvo na pasta de onde o programa é executado
    private static final Path ARQUIVO = Path.of("historico.txt");

    // ---------- armazenamento ----------

    public static List<Partida> carregar() {
        List<Partida> lista = new ArrayList<>();
        if (!Files.exists(ARQUIVO)) {
            return lista;
        }
        try {
            for (String linha : Files.readAllLines(ARQUIVO)) {
                if (linha.isBlank()) continue;
                try {
                    lista.add(Partida.deLinha(linha));
                } catch (RuntimeException e) {
                    // linha corrompida: ignora
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler o histórico: " + e.getMessage());
        }
        return lista;
    }

    public static void salvar(Partida partida) {
        try {
            Files.writeString(ARQUIVO, partida.toLinha() + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.out.println("Erro ao salvar o histórico: " + e.getMessage());
        }
    }

    public static void limpar() {
        try {
            Files.deleteIfExists(ARQUIVO);
        } catch (IOException e) {
            System.out.println("Erro ao limpar o histórico: " + e.getMessage());
        }
    }

    // ---------- tela ----------

    public Scene criarCena(Stage stage) {
        List<Partida> partidas = carregar();
        Collections.reverse(partidas); // mais recentes primeiro

        TableView<Partida> tabela = new TableView<>(FXCollections.observableArrayList(partidas));
        tabela.setPlaceholder(new javafx.scene.control.Label("Nenhuma partida jogada ainda"));
        tabela.getColumns().add(coluna("Data", 150, Partida::data));
        tabela.getColumns().add(coluna("Seu Pokémon", 130, Partida::jogador));
        tabela.getColumns().add(coluna("Inimigo", 130, Partida::inimigo));
        tabela.getColumns().add(coluna("Resultado", 100, Partida::resultado));
        tabela.getColumns().add(coluna("Vida restante", 110, p -> String.valueOf(p.vidaRestante())));
        tabela.getColumns().add(coluna("Turnos", 80, p -> String.valueOf(p.turnos())));

        long vitorias = partidas.stream().filter(Partida::vitoria).count();
        javafx.scene.control.Label resumo = new javafx.scene.control.Label(
                partidas.size() + " partidas — " + vitorias + " vitórias, "
                        + (partidas.size() - vitorias) + " derrotas");

        Button limpar = Estilo.botao("Limpar histórico");
        Button voltar = Estilo.botao("Voltar");

        limpar.setOnAction(e -> {
            Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION,
                    "Apagar todo o histórico de partidas?", ButtonType.YES, ButtonType.NO);
            confirmacao.showAndWait().ifPresent(resposta -> {
                if (resposta == ButtonType.YES) {
                    limpar();
                    stage.setScene(new Historico().criarCena(stage));
                }
            });
        });
        voltar.setOnAction(e -> stage.setScene(new Menu().criarCena(stage)));

        HBox botoes = new HBox(10, limpar, voltar);
        botoes.setAlignment(Pos.CENTER);

        VBox layout = new VBox(15, Estilo.titulo("Histórico de partidas"), tabela, resumo, botoes);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        layout.setStyle(Estilo.FUNDO);
        return new Scene(layout, 800, 600);
    }

    private TableColumn<Partida, String> coluna(String titulo, double largura, Function<Partida, String> valor) {
        TableColumn<Partida, String> c = new TableColumn<>(titulo);
        c.setPrefWidth(largura);
        c.setCellValueFactory(dados -> new SimpleStringProperty(valor.apply(dados.getValue())));
        return c;
    }
}
