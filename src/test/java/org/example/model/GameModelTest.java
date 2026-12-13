package org.example.model;

import org.example.service.ScoreStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * GameModel 单元测试：初始状态、计分、胜负判定、继续游戏与最高分持久化。
 */
class GameModelTest {

    @TempDir
    Path tempDir;

    private ScoreStorage storage;

    private GameModel newModel() {
        storage = new ScoreStorage(tempDir.resolve("best-score.properties"));
        return new GameModel(Board.DEFAULT_SIZE, new FixedRandom(), storage);
    }

    @Test
    void newGameStartsWithTwoTilesAndZeroScore() {
        GameModel model = newModel();

        assertEquals(2, countTiles(model.getBoard()));
        assertEquals(0, model.getScore());
        assertEquals(0, model.getBestScore());
        assertEquals(GameState.PLAYING, model.getState());
    }

    @Test
    void validMoveAddsScoreAndSpawnsExactlyOneTile() {
        GameModel model = newModel();
        Board board = model.getBoard();
        board.clear();
        board.setCell(0, 0, 2);
        board.setCell(0, 1, 2);

        MoveResult result = model.move(Direction.LEFT);

        assertTrue(result.changed());
        assertTrue(result.spawned());
        assertEquals(4, result.scoreGained());
        assertEquals(4, model.getScore());
        assertEquals(4, model.getBestScore());
        // 合并后的 4 与随机生成的 1 个新方块
        assertEquals(2, countTiles(board));
        assertEquals(4, board.getCell(0, 0));
    }

    @Test
    void invalidMoveChangesNothing() {
        GameModel model = newModel();
        Board board = model.getBoard();
        board.clear();
        board.setCell(0, 0, 2);
        board.setCell(0, 1, 4);

        MoveResult result = model.move(Direction.LEFT);

        assertFalse(result.changed());
        assertFalse(result.spawned());
        assertEquals(0, model.getScore());
        assertEquals(0, model.getBestScore());
        assertEquals(2, countTiles(board), "无效移动不生成新方块");
        assertEquals(GameState.PLAYING, model.getState());
    }

    @Test
    void reaching2048TriggersWinAndPersistsBestScore() {
        GameModel model = newModel();
        Board board = model.getBoard();
        board.clear();
        board.setCell(0, 0, 1024);
        board.setCell(0, 1, 1024);

        MoveResult result = model.move(Direction.LEFT);

        assertTrue(result.changed());
        assertEquals(2048, result.scoreGained());
        assertEquals(GameState.WON, model.getState());
        assertEquals(2048, model.getScore());
        assertEquals(2048, model.getBestScore());
        assertEquals(2048, storage.loadBestScore(4));
        assertTrue(board.hasValue(Board.WIN_VALUE));

        // 遮罩显示期间（WON）不接受移动
        MoveResult blocked = model.move(Direction.RIGHT);
        assertFalse(blocked.changed());
        assertEquals(2048, model.getScore());
    }

    @Test
    void continueAfterWinDoesNotRepeatWinPrompt() {
        GameModel model = newModel();
        Board board = model.getBoard();
        board.clear();
        board.setCell(0, 0, 1024);
        board.setCell(0, 1, 1024);
        model.move(Direction.LEFT);

        model.continueAfterWin();
        assertEquals(GameState.CONTINUED, model.getState());

        // 继续后再合成一个 2048，不应再次触发胜利
        board.clear();
        board.setCell(1, 0, 1024);
        board.setCell(1, 1, 1024);
        MoveResult again = model.move(Direction.LEFT);

        assertTrue(again.changed());
        assertEquals(GameState.CONTINUED, model.getState());
        assertEquals(4096, model.getScore());
    }

    @Test
    void fullStuckBoardTriggersGameOver() {
        GameModel model = newModel();
        Board board = model.getBoard();
        board.clear();
        int[][] cells = {
                {2, 2, 8, 16},
                {32, 4, 64, 128},
                {256, 512, 1024, 4},
                {8, 16, 32, 64}
        };
        for (int row = 0; row < cells.length; row++) {
            for (int col = 0; col < cells[row].length; col++) {
                board.setCell(row, col, cells[row][col]);
            }
        }

        MoveResult result = model.move(Direction.LEFT);

        assertTrue(result.changed());
        assertEquals(4, result.scoreGained());
        assertEquals(4, model.getScore());
        assertEquals(GameState.GAME_OVER, model.getState());
        assertTrue(board.isFull());
        assertFalse(board.canMove());
    }

    @Test
    void newGameResetsScoreButKeepsBestScore() {
        GameModel model = newModel();
        Board board = model.getBoard();
        board.clear();
        board.setCell(0, 0, 4);
        board.setCell(0, 1, 4);
        model.move(Direction.LEFT);
        assertEquals(8, model.getScore());
        assertEquals(8, model.getBestScore());

        model.newGame();

        assertEquals(0, model.getScore());
        assertEquals(8, model.getBestScore());
        assertEquals(8, storage.loadBestScore(4));
        assertEquals(GameState.PLAYING, model.getState());
        assertEquals(2, countTiles(board));
    }

    @Test
    void changingBoardSizeUsesSeparateBestScores() {
        GameModel model = newModel();
        Board board = model.getBoard();
        board.clear();
        board.setCell(0, 0, 4);
        board.setCell(0, 1, 4);
        model.move(Direction.LEFT);
        assertEquals(8, model.getBestScore());
        assertEquals(8, storage.loadBestScore(4));

        // 7×7 尚无历史最高分
        model.newGame(7);

        assertEquals(7, model.getBoardSize());
        assertEquals(7, model.getBoard().getSize());
        assertEquals(7, model.getBoard().snapshot().length);
        assertEquals(2, countTiles(model.getBoard()));
        assertEquals(0, model.getScore());
        assertEquals(0, model.getBestScore());
        assertEquals(GameState.PLAYING, model.getState());

        // 新尺寸下可正常移动：7 列两端的 2 合并为 4，最高分记录到 7×7
        Board resized = model.getBoard();
        resized.clear();
        resized.setCell(0, 0, 2);
        resized.setCell(0, 6, 2);
        MoveResult result = model.move(Direction.LEFT);

        assertTrue(result.changed());
        assertEquals(4, result.scoreGained());
        assertEquals(4, model.getScore());
        assertEquals(4, model.getBestScore());
        assertEquals(4, storage.loadBestScore(7));

        // 切回 4×4，恢复该尺寸自己的最高分
        model.newGame(4);
        assertEquals(0, model.getScore());
        assertEquals(8, model.getBestScore());
        assertEquals(8, storage.loadBestScore(4));
        assertEquals(4, storage.loadBestScore(7));

        // 不带参数的 newGame 保持当前棋盘尺寸
        model.newGame();
        assertEquals(4, model.getBoardSize());
    }

    @Test
    void bestScoreIsLoadedFromStorageOnStartup() {
        ScoreStorage saved = new ScoreStorage(tempDir.resolve("saved.properties"));
        saved.saveBestScore(5, 512);

        GameModel model = new GameModel(5, new FixedRandom(), saved);

        assertEquals(5, model.getBoardSize());
        assertEquals(512, model.getBestScore());
        assertEquals(0, model.getScore());
    }

    private static int countTiles(Board board) {
        int count = 0;
        for (int[] row : board.snapshot()) {
            for (int value : row) {
                if (value != 0) {
                    count++;
                }
            }
        }
        return count;
    }

    /** 固定随机源：总是选中第一个空格，且总是生成 2。 */
    private static final class FixedRandom extends Random {
        @Override
        public int nextInt(int bound) {
            return 0;
        }

        @Override
        public double nextDouble() {
            return 0.5;
        }
    }
}
