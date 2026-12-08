package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * 2048 游戏入口。
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        // 空白窗口，后续在这里添加游戏界面
        Scene scene = new Scene(new StackPane(), 480, 640);

        stage.setTitle("2048");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
