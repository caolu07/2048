package org.example.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * 胜利 / 失败遮罩层：半透明背景 + 居中面板，覆盖在游戏界面之上。
 * 使用自绘遮罩而非系统 Alert，保证风格统一。
 */
public class OverlayView extends StackPane {

    private final Label title = new Label();
    private final Label message = new Label();
    private final HBox buttons = new HBox(12);

    public OverlayView() {
        getStyleClass().add("overlay");

        title.getStyleClass().add("overlay-title");
        message.getStyleClass().add("overlay-message");
        buttons.setAlignment(Pos.CENTER);

        VBox panel = new VBox(16, title, message, buttons);
        panel.getStyleClass().add("overlay-panel");
        panel.setAlignment(Pos.CENTER);
        panel.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        getChildren().add(panel);

        setVisible(false);
    }

    /** 显示胜利遮罩，提供「继续游戏」与「新游戏」。 */
    public void showWin(Runnable onContinue, Runnable onNewGame) {
        title.setText("你赢了！");
        message.setText("达成 2048，是否继续挑战？");
        buttons.getChildren().setAll(
                createButton("继续游戏", onContinue),
                createButton("新游戏", onNewGame));
        show();
    }

    /** 显示失败遮罩，展示本局最终得分。 */
    public void showGameOver(int score, Runnable onNewGame) {
        title.setText("游戏结束");
        message.setText("本局得分：" + score);
        buttons.getChildren().setAll(createButton("新游戏", onNewGame));
        show();
    }

    /** 隐藏遮罩。 */
    public void hide() {
        setVisible(false);
    }

    /** 遮罩当前是否显示。 */
    public boolean isShowing() {
        return isVisible();
    }

    private void show() {
        toFront();
        setVisible(true);
    }

    private Button createButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("game-button");
        button.setFocusTraversable(false);
        button.setOnAction(event -> action.run());
        return button;
    }
}
