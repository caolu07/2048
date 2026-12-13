package org.example.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.example.model.Board;

import java.util.function.IntConsumer;

/**
 * 顶部区域：标题、副标题、当前分数、最高分，
 * 以及棋盘尺寸选择器与「新游戏」按钮。
 */
public class HeaderView extends VBox {

    /** 可选的棋盘边长。 */
    private static final Integer[] BOARD_SIZE_OPTIONS = {4, 5, 6, 7, 8};

    private final Label scoreValue = new Label("0");
    private final Label bestScoreValue = new Label("0");
    private final ComboBox<Integer> boardSizeBox = new ComboBox<>();
    private Runnable onNewGame;
    private IntConsumer onBoardSizeChanged;

    public HeaderView() {
        getStyleClass().add("header");
        setSpacing(8);

        Label title = new Label("2048");
        title.getStyleClass().add("title");
        Label subtitle = new Label("合并相同数字，冲击 2048！");
        subtitle.getStyleClass().add("subtitle");
        VBox titleBox = new VBox(2, title, subtitle);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        HBox scoreBoxes = new HBox(10,
                createScoreBox("分数", scoreValue),
                createScoreBox("最高分", bestScoreValue));
        scoreBoxes.setAlignment(Pos.TOP_RIGHT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topRow = new HBox(12, titleBox, spacer, scoreBoxes);
        topRow.setAlignment(Pos.TOP_LEFT);

        Button newGameButton = new Button("新游戏");
        newGameButton.getStyleClass().add("game-button");
        newGameButton.setFocusTraversable(false);
        newGameButton.setOnAction(event -> {
            if (onNewGame != null) {
                onNewGame.run();
            }
        });

        Label sizeCaption = new Label("棋盘");
        sizeCaption.getStyleClass().add("size-label");
        boardSizeBox.getItems().setAll(BOARD_SIZE_OPTIONS);
        boardSizeBox.setValue(Board.DEFAULT_SIZE);
        boardSizeBox.setFocusTraversable(false);
        boardSizeBox.getStyleClass().add("size-combo");
        boardSizeBox.setButtonCell(createSizeCell());
        boardSizeBox.setCellFactory(list -> createSizeCell());
        boardSizeBox.setOnAction(event -> {
            Integer selected = boardSizeBox.getValue();
            if (selected != null && onBoardSizeChanged != null) {
                onBoardSizeChanged.accept(selected);
            }
        });

        HBox controls = new HBox(8, sizeCaption, boardSizeBox, newGameButton);
        controls.setAlignment(Pos.CENTER_RIGHT);

        getChildren().addAll(topRow, controls);
    }

    private VBox createScoreBox(String caption, Label valueLabel) {
        Label captionLabel = new Label(caption);
        captionLabel.getStyleClass().add("score-label");
        valueLabel.getStyleClass().add("score-value");
        VBox box = new VBox(2, captionLabel, valueLabel);
        box.getStyleClass().add("score-box");
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private static ListCell<Integer> createSizeCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item + "×" + item);
            }
        };
    }

    /** 注册「新游戏」按钮回调。 */
    public void setOnNewGame(Runnable onNewGame) {
        this.onNewGame = onNewGame;
    }

    /** 注册棋盘尺寸切换回调。 */
    public void setOnBoardSizeChanged(IntConsumer onBoardSizeChanged) {
        this.onBoardSizeChanged = onBoardSizeChanged;
    }

    /** 刷新分数显示。 */
    public void render(int score, int bestScore) {
        scoreValue.setText(Integer.toString(score));
        bestScoreValue.setText(Integer.toString(bestScore));
    }
}
