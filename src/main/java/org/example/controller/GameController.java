package org.example.controller;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.example.model.Direction;
import org.example.model.GameModel;
import org.example.model.GameState;
import org.example.model.MoveResult;
import org.example.view.BoardView;
import org.example.view.HeaderView;
import org.example.view.OverlayView;

/**
 * 游戏控制器：绑定键盘输入，串联「按键 → model.move() → view.render()」，
 * 并根据模型状态控制胜利 / 失败遮罩。
 */
public class GameController {

    private final GameModel model;
    private final BoardView boardView;
    private final HeaderView headerView;
    private final OverlayView overlayView;

    public GameController(GameModel model, BoardView boardView,
                          HeaderView headerView, OverlayView overlayView) {
        this.model = model;
        this.boardView = boardView;
        this.headerView = headerView;
        this.overlayView = overlayView;

        this.headerView.setOnNewGame(this::startNewGame);
        this.headerView.setOnBoardSizeChanged(this::changeBoardSize);
        renderAll();
    }

    /**
     * 将键盘事件绑定到场景上：窗口获得焦点即可响应，无需先点击棋盘。
     * 使用事件过滤器，保证焦点在按钮上时方向键仍控制游戏。
     */
    public void bindTo(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
    }

    private void handleKeyPressed(KeyEvent event) {
        Direction direction = directionOf(event.getCode());
        if (direction == null) {
            return;
        }
        // 拦截方向键，避免按钮获得焦点时触发焦点切换
        event.consume();
        if (overlayView.isShowing()) {
            return;
        }
        move(direction);
    }

    private void move(Direction direction) {
        MoveResult result = model.move(direction);
        if (!result.changed()) {
            return;
        }
        renderAll();

        if (model.getState() == GameState.WON) {
            overlayView.showWin(this::continueGame, this::startNewGame);
        } else if (model.getState() == GameState.GAME_OVER) {
            overlayView.showGameOver(model.getScore(), this::startNewGame);
        }
    }

    private void continueGame() {
        overlayView.hide();
        model.continueAfterWin();
        renderAll();
        // 胜利后继续时若棋盘已无法移动，直接展示结束遮罩
        if (model.getState() == GameState.GAME_OVER) {
            overlayView.showGameOver(model.getScore(), this::startNewGame);
        }
    }

    /** 切换棋盘尺寸：以新尺寸开始一局（最高分保留）。 */
    private void changeBoardSize(int boardSize) {
        if (boardSize == model.getBoardSize()) {
            return;
        }
        startNewGame(boardSize);
    }

    private void startNewGame() {
        startNewGame(model.getBoardSize());
    }

    private void startNewGame(int boardSize) {
        overlayView.hide();
        model.newGame(boardSize);
        boardView.setBoardSize(boardSize);
        renderAll();
    }

    private void renderAll() {
        boardView.render(model.getBoard().snapshot());
        headerView.render(model.getScore(), model.getBestScore());
    }

    private static Direction directionOf(KeyCode code) {
        return switch (code) {
            case LEFT, A -> Direction.LEFT;
            case RIGHT, D -> Direction.RIGHT;
            case UP, W -> Direction.UP;
            case DOWN, S -> Direction.DOWN;
            default -> null;
        };
    }
}
