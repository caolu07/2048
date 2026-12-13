package org.example;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.controller.GameController;
import org.example.model.GameModel;
import org.example.service.ScoreStorage;
import org.example.view.BoardView;
import org.example.view.HeaderView;
import org.example.view.OverlayView;

import java.net.URL;
import java.util.Objects;

/**
 * 2048 游戏入口：创建窗口，装配 model / view / controller。
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        GameModel model = new GameModel(new ScoreStorage());

        BoardView boardView = new BoardView();
        boardView.setMaxWidth(Region.USE_PREF_SIZE);

        HeaderView headerView = new HeaderView();

        Label hint = new Label("方向键 / WASD 移动方块");
        hint.getStyleClass().add("hint");
        hint.setMaxWidth(Double.MAX_VALUE);
        hint.setAlignment(Pos.CENTER);

        VBox content = new VBox(12, headerView, boardView, hint);
        content.getStyleClass().add("game-root");
        content.setAlignment(Pos.TOP_CENTER);

        OverlayView overlayView = new OverlayView();
        StackPane root = new StackPane(content, overlayView);

        Scene scene = new Scene(root, 500, 640);
        URL stylesheet = Objects.requireNonNull(
                Main.class.getResource("/styles/main.css"), "缺少样式文件 styles/main.css");
        scene.getStylesheets().add(stylesheet.toExternalForm());

        GameController controller = new GameController(model, boardView, headerView, overlayView);
        controller.bindTo(scene);

        stage.setTitle("2048");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
