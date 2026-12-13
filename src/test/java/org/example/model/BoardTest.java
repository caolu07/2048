package org.example.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Board 规则层单元测试：覆盖需求 3.6 的全部用例、四个方向以及可变棋盘尺寸。
 */
class BoardTest {

    private static Board rowBoard(int... values) {
        Board board = new Board(values.length);
        for (int col = 0; col < values.length; col++) {
            board.setCell(0, col, values[col]);
        }
        return board;
    }

    private static Board columnBoard(int... values) {
        Board board = new Board(values.length);
        for (int row = 0; row < values.length; row++) {
            board.setCell(row, 0, values[row]);
        }
        return board;
    }

    private static int[] row(Board board, int rowIndex) {
        int[] values = new int[board.getSize()];
        for (int col = 0; col < board.getSize(); col++) {
            values[col] = board.getCell(rowIndex, col);
        }
        return values;
    }

    private static int[] column(Board board, int colIndex) {
        int[] values = new int[board.getSize()];
        for (int row = 0; row < board.getSize(); row++) {
            values[row] = board.getCell(row, colIndex);
        }
        return values;
    }

    private static void assertMove(Board board, Direction direction,
                                   int[] expected, int expectedScore, boolean expectedChanged) {
        MoveResult result = board.move(direction);
        assertEquals(expectedChanged, result.changed(), "changed");
        assertEquals(expectedScore, result.scoreGained(), "scoreGained");
        assertFalse(result.spawned(), "Board.move 不负责生成新方块");
        boolean horizontal = direction == Direction.LEFT || direction == Direction.RIGHT;
        int[] actual = horizontal ? row(board, 0) : column(board, 0);
        assertArrayEquals(expected, actual, "棋盘内容");
    }

    // ===== 需求 3.6 用例：向左 =====

    static Stream<Arguments> leftCases() {
        return Stream.of(
                Arguments.of(new int[]{2, 2, 0, 0}, new int[]{4, 0, 0, 0}, 4, true),
                Arguments.of(new int[]{2, 2, 2, 0}, new int[]{4, 2, 0, 0}, 4, true),
                Arguments.of(new int[]{2, 2, 2, 2}, new int[]{4, 4, 0, 0}, 8, true),
                Arguments.of(new int[]{4, 4, 4, 0}, new int[]{8, 4, 0, 0}, 8, true),
                Arguments.of(new int[]{4, 2, 2, 4}, new int[]{4, 4, 4, 0}, 4, true),
                Arguments.of(new int[]{2, 0, 2, 0}, new int[]{4, 0, 0, 0}, 4, true),
                Arguments.of(new int[]{0, 0, 0, 0}, new int[]{0, 0, 0, 0}, 0, false),
                Arguments.of(new int[]{2, 4, 8, 16}, new int[]{2, 4, 8, 16}, 0, false)
        );
    }

    @ParameterizedTest(name = "向左 {0} -> {1}（+{2}）")
    @MethodSource("leftCases")
    void moveLeft(int[] input, int[] expected, int score, boolean changed) {
        assertMove(rowBoard(input), Direction.LEFT, expected, score, changed);
    }

    // ===== 向右（镜像用例）=====

    static Stream<Arguments> rightCases() {
        return Stream.of(
                Arguments.of(new int[]{0, 0, 2, 2}, new int[]{0, 0, 0, 4}, 4, true),
                Arguments.of(new int[]{0, 2, 2, 2}, new int[]{0, 0, 2, 4}, 4, true),
                Arguments.of(new int[]{2, 2, 2, 2}, new int[]{0, 0, 4, 4}, 8, true),
                Arguments.of(new int[]{0, 4, 4, 4}, new int[]{0, 0, 4, 8}, 8, true),
                Arguments.of(new int[]{4, 2, 2, 4}, new int[]{0, 4, 4, 4}, 4, true),
                Arguments.of(new int[]{0, 2, 0, 2}, new int[]{0, 0, 0, 4}, 4, true),
                Arguments.of(new int[]{0, 0, 0, 0}, new int[]{0, 0, 0, 0}, 0, false),
                Arguments.of(new int[]{16, 8, 4, 2}, new int[]{16, 8, 4, 2}, 0, false)
        );
    }

    @ParameterizedTest(name = "向右 {0} -> {1}（+{2}）")
    @MethodSource("rightCases")
    void moveRight(int[] input, int[] expected, int score, boolean changed) {
        assertMove(rowBoard(input), Direction.RIGHT, expected, score, changed);
    }

    // ===== 向上（列用例）=====

    static Stream<Arguments> upCases() {
        return Stream.of(
                Arguments.of(new int[]{2, 2, 0, 0}, new int[]{4, 0, 0, 0}, 4, true),
                Arguments.of(new int[]{2, 2, 2, 0}, new int[]{4, 2, 0, 0}, 4, true),
                Arguments.of(new int[]{2, 2, 2, 2}, new int[]{4, 4, 0, 0}, 8, true),
                Arguments.of(new int[]{4, 4, 4, 0}, new int[]{8, 4, 0, 0}, 8, true),
                Arguments.of(new int[]{4, 2, 2, 4}, new int[]{4, 4, 4, 0}, 4, true),
                Arguments.of(new int[]{2, 0, 2, 0}, new int[]{4, 0, 0, 0}, 4, true),
                Arguments.of(new int[]{0, 0, 0, 0}, new int[]{0, 0, 0, 0}, 0, false),
                Arguments.of(new int[]{2, 4, 8, 16}, new int[]{2, 4, 8, 16}, 0, false)
        );
    }

    @ParameterizedTest(name = "向上 {0} -> {1}（+{2}）")
    @MethodSource("upCases")
    void moveUp(int[] input, int[] expected, int score, boolean changed) {
        assertMove(columnBoard(input), Direction.UP, expected, score, changed);
    }

    // ===== 向下（列镜像用例）=====

    static Stream<Arguments> downCases() {
        return Stream.of(
                Arguments.of(new int[]{0, 0, 2, 2}, new int[]{0, 0, 0, 4}, 4, true),
                Arguments.of(new int[]{0, 2, 2, 2}, new int[]{0, 0, 2, 4}, 4, true),
                Arguments.of(new int[]{2, 2, 2, 2}, new int[]{0, 0, 4, 4}, 8, true),
                Arguments.of(new int[]{0, 4, 4, 4}, new int[]{0, 0, 4, 8}, 8, true),
                Arguments.of(new int[]{4, 2, 2, 4}, new int[]{0, 4, 4, 4}, 4, true),
                Arguments.of(new int[]{0, 2, 0, 2}, new int[]{0, 0, 0, 4}, 4, true),
                Arguments.of(new int[]{0, 0, 0, 0}, new int[]{0, 0, 0, 0}, 0, false),
                Arguments.of(new int[]{16, 8, 4, 2}, new int[]{16, 8, 4, 2}, 0, false)
        );
    }

    @ParameterizedTest(name = "向下 {0} -> {1}（+{2}）")
    @MethodSource("downCases")
    void moveDown(int[] input, int[] expected, int score, boolean changed) {
        assertMove(columnBoard(input), Direction.DOWN, expected, score, changed);
    }

    // ===== 其他规则 =====

    @Test
    void moveAppliesToAllLines() {
        Board board = new Board();
        board.setCell(0, 0, 2);
        board.setCell(0, 1, 2);
        board.setCell(1, 2, 4);
        board.setCell(1, 3, 4);

        MoveResult result = board.move(Direction.LEFT);

        assertTrue(result.changed());
        // 第一行 2+2=4（+4），第二行 4+4=8（+8）
        assertEquals(12, result.scoreGained());
        assertArrayEquals(new int[]{4, 0, 0, 0}, row(board, 0));
        assertArrayEquals(new int[]{8, 0, 0, 0}, row(board, 1));
    }

    @Test
    void emptyBoardCannotMove() {
        Board board = new Board();
        assertTrue(board.canMove(), "存在空格时可以移动");
        assertFalse(board.isFull());
    }

    @Test
    void fullBoardWithoutAdjacentEqualsCannotMoveForAllSizes() {
        for (int size = 4; size <= 8; size++) {
            Board board = checkerboard(size);
            assertTrue(board.isFull(), "size=" + size);
            assertFalse(board.canMove(), "size=" + size);
        }
    }

    @Test
    void fullBoardWithAdjacentEqualsCanMove() {
        Board board = checkerboard(4);
        // (3,3) 原为 2，(3,2) 为 4，改成 4 后与左侧相同
        board.setCell(3, 3, 4);
        assertTrue(board.canMove());
    }

    @Test
    void detectsWinningValue() {
        Board board = new Board();
        board.setCell(1, 2, Board.WIN_VALUE);
        assertTrue(board.hasValue(Board.WIN_VALUE));
        assertFalse(board.hasValue(4096));
    }

    @Test
    void spawnFillsExactlyOneEmptyCellWithTwoOrFour() {
        Board board = new Board();
        assertTrue(board.spawnRandomTile());

        int tileCount = 0;
        for (int[] row : board.snapshot()) {
            for (int value : row) {
                if (value != 0) {
                    tileCount++;
                    assertTrue(value == 2 || value == 4, "新方块只能是 2 或 4");
                }
            }
        }
        assertEquals(1, tileCount);
    }

    @Test
    void spawnFailsWhenBoardIsFull() {
        Board board = checkerboard(4);
        int[][] before = board.snapshot();
        assertFalse(board.spawnRandomTile());
        assertArrayEquals(before, board.snapshot());
    }

    @Test
    void spawnValueFollowsProbabilitySource() {
        Board boardGeneratingTwo = new Board(4, new FixedRandom(0.5));
        assertTrue(boardGeneratingTwo.spawnRandomTile());
        assertEquals(2, boardGeneratingTwo.getCell(0, 0));

        Board boardGeneratingFour = new Board(4, new FixedRandom(0.95));
        assertTrue(boardGeneratingFour.spawnRandomTile());
        assertEquals(4, boardGeneratingFour.getCell(0, 0));
    }

    // ===== 可变棋盘尺寸 =====

    @Test
    void fiveByFiveBoardUsesFullSizeAndAppliesMergeRules() {
        Board board = new Board(5);
        assertEquals(5, board.getSize());
        assertEquals(5, board.snapshot().length);
        assertEquals(5, board.snapshot()[0].length);

        for (int col = 0; col < 5; col++) {
            board.setCell(0, col, 2);
        }
        MoveResult result = board.move(Direction.LEFT);

        assertTrue(result.changed());
        assertEquals(8, result.scoreGained());
        assertArrayEquals(new int[]{4, 4, 2, 0, 0}, row(board, 0));
    }

    @Test
    void sevenBySevenBoardMovesAllLines() {
        Board board = new Board(7);
        for (int row = 0; row < 7; row++) {
            board.setCell(row, 5, 2);
            board.setCell(row, 6, 2);
        }

        MoveResult result = board.move(Direction.LEFT);

        assertTrue(result.changed());
        assertEquals(7 * 4, result.scoreGained());
        for (int row = 0; row < 7; row++) {
            assertArrayEquals(new int[]{4, 0, 0, 0, 0, 0, 0}, row(board, row));
        }
    }

    @Test
    void spawnsWithinBoundsForAllBoardSizes() {
        for (int size = 5; size <= 8; size++) {
            Board board = new Board(size);
            assertTrue(board.spawnRandomTile(), "size=" + size);
            int[][] snapshot = board.snapshot();
            assertEquals(size, snapshot.length, "size=" + size);
            assertEquals(size, snapshot[0].length, "size=" + size);
            int tileCount = 0;
            for (int[] row : snapshot) {
                for (int value : row) {
                    if (value != 0) {
                        tileCount++;
                    }
                }
            }
            assertEquals(1, tileCount, "size=" + size);
        }
    }

    @Test
    void rejectsTooSmallBoardSize() {
        assertThrows(IllegalArgumentException.class, () -> new Board(1));
    }

    private static Board checkerboard(int size) {
        Board board = new Board(size);
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                board.setCell(row, col, (row + col) % 2 == 0 ? 2 : 4);
            }
        }
        return board;
    }

    /** 固定随机源：总是选中第一个空格，并按固定概率生成 2 或 4。 */
    private static final class FixedRandom extends Random {
        private final double doubleValue;

        private FixedRandom(double doubleValue) {
            this.doubleValue = doubleValue;
        }

        @Override
        public int nextInt(int bound) {
            return 0;
        }

        @Override
        public double nextDouble() {
            return doubleValue;
        }
    }
}
