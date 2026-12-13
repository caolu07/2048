package org.example.model;

import org.example.service.ScoreStorage;

import java.util.Objects;
import java.util.Random;

/**
 * 游戏模型：组装棋盘、得分、最高分与游戏状态。
 * 不依赖 JavaFX，可独立单元测试。
 */
public class GameModel {

    private final Random random;
    private final ScoreStorage scoreStorage;

    private Board board;
    private int boardSize;
    private int score;
    private int bestScore;
    private GameState state = GameState.PLAYING;

    public GameModel(ScoreStorage scoreStorage) {
        this(Board.DEFAULT_SIZE, new Random(), scoreStorage);
    }

    /**
     * @param boardSize    初始棋盘边长
     * @param random       生成新方块使用的随机源，测试时可注入固定序列
     * @param scoreStorage 最高分存储
     */
    public GameModel(int boardSize, Random random, ScoreStorage scoreStorage) {
        this.random = Objects.requireNonNull(random);
        this.scoreStorage = Objects.requireNonNull(scoreStorage);
        newGame(boardSize);
    }

    /** 以当前棋盘尺寸开始新的一局。 */
    public void newGame() {
        newGame(boardSize);
    }

    /**
     * 以指定棋盘尺寸开始新的一局：清空棋盘、得分归零，生成两个初始方块。
     * 每种尺寸各自保留最高分；切换尺寸时载入该尺寸的历史最高分。
     *
     * @param boardSize 棋盘边长（不小于 {@link Board#MIN_SIZE}）
     */
    public void newGame(int boardSize) {
        Board newBoard = new Board(boardSize, random);
        if (boardSize != this.boardSize) {
            this.bestScore = scoreStorage.loadBestScore(boardSize);
        }
        this.board = newBoard;
        this.boardSize = boardSize;
        score = 0;
        state = GameState.PLAYING;
        board.spawnRandomTile();
        board.spawnRandomTile();
    }

    /**
     * 朝指定方向移动并结算：生成新方块、累计得分、更新胜负状态。
     * 遮罩显示期间（WON / GAME_OVER）不接受移动。
     *
     * @return 本次移动结果
     */
    public MoveResult move(Direction direction) {
        Objects.requireNonNull(direction);
        if (state == GameState.WON || state == GameState.GAME_OVER) {
            return MoveResult.NONE;
        }

        MoveResult boardResult = board.move(direction);
        if (!boardResult.changed()) {
            return boardResult;
        }

        score += boardResult.scoreGained();
        if (score > bestScore) {
            bestScore = score;
            scoreStorage.saveBestScore(boardSize, bestScore);
        }

        boolean spawned = board.spawnRandomTile();

        // 胜利判定优先于失败判定
        if (state == GameState.PLAYING && board.hasValue(Board.WIN_VALUE)) {
            state = GameState.WON;
        } else if (!board.canMove()) {
            state = GameState.GAME_OVER;
        }

        return new MoveResult(true, boardResult.scoreGained(), spawned);
    }

    /** 胜利遮罩点「继续游戏」：本局不再重复提示胜利。 */
    public void continueAfterWin() {
        if (state != GameState.WON) {
            return;
        }
        // 若继续时棋盘已无法移动，直接进入结束状态
        state = board.canMove() ? GameState.CONTINUED : GameState.GAME_OVER;
    }

    public Board getBoard() {
        return board;
    }

    public int getBoardSize() {
        return boardSize;
    }

    public int getScore() {
        return score;
    }

    public int getBestScore() {
        return bestScore;
    }

    public GameState getState() {
        return state;
    }
}
