package org.example.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * 可变尺寸的方阵棋盘（默认 4×4）：负责格子数据与滑动合并算法。
 * 该类不依赖 JavaFX，可独立单元测试。
 */
public class Board {

    /** 默认棋盘边长。 */
    public static final int DEFAULT_SIZE = 4;

    /** 允许的最小棋盘边长。 */
    public static final int MIN_SIZE = 2;

    /** 胜利目标值。 */
    public static final int WIN_VALUE = 2048;

    /** 新方块为 2 的概率，其余 10% 概率为 4。 */
    private static final double TWO_PROBABILITY = 0.9;

    private final int size;
    private final int[][] cells;
    private final Random random;

    public Board() {
        this(DEFAULT_SIZE);
    }

    public Board(int size) {
        this(size, new Random());
    }

    /**
     * @param size   棋盘边长（不小于 {@link #MIN_SIZE}）
     * @param random 随机源，测试时可注入固定序列
     */
    public Board(int size, Random random) {
        if (size < MIN_SIZE) {
            throw new IllegalArgumentException("棋盘边长不能小于 " + MIN_SIZE);
        }
        this.size = size;
        this.cells = new int[size][size];
        this.random = Objects.requireNonNull(random);
    }

    /** 棋盘边长。 */
    public int getSize() {
        return size;
    }

    public int getCell(int row, int col) {
        return cells[row][col];
    }

    /** 设置格子值，供测试等场景直接构造棋盘状态。 */
    public void setCell(int row, int col, int value) {
        cells[row][col] = value;
    }

    /** 清空棋盘。 */
    public void clear() {
        for (int[] row : cells) {
            Arrays.fill(row, 0);
        }
    }

    /** 返回棋盘数据的副本，避免外部直接修改内部状态。 */
    public int[][] snapshot() {
        int[][] copy = new int[size][size];
        for (int row = 0; row < size; row++) {
            copy[row] = Arrays.copyOf(cells[row], size);
        }
        return copy;
    }

    /**
     * 所有方块朝指定方向滑动并合并，仅修改棋盘，不生成新方块。
     *
     * @return 本次移动结果（changed / scoreGained，spawned 恒为 false）
     */
    public MoveResult move(Direction direction) {
        int[][] before = snapshot();
        int scoreGained = 0;
        for (int index = 0; index < size; index++) {
            int[] line = readLine(direction, index);
            scoreGained += mergeLine(line);
            writeLine(direction, index, line);
        }
        boolean changed = !Arrays.deepEquals(before, cells);
        return new MoveResult(changed, changed ? scoreGained : 0, false);
    }

    /** 是否还存在有效移动：有空位，或上下左右存在相邻相同数字。 */
    public boolean canMove() {
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (cells[row][col] == 0) {
                    return true;
                }
                if (col + 1 < size && cells[row][col] == cells[row][col + 1]) {
                    return true;
                }
                if (row + 1 < size && cells[row][col] == cells[row + 1][col]) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 棋盘上是否存在指定值的方块。 */
    public boolean hasValue(int value) {
        for (int[] row : cells) {
            for (int cell : row) {
                if (cell == value) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 棋盘是否已满。 */
    public boolean isFull() {
        for (int[] row : cells) {
            for (int cell : row) {
                if (cell == 0) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * 在随机空格生成一个新方块（90% 为 2，10% 为 4）。
     *
     * @return 是否成功生成；棋盘已满时返回 false
     */
    public boolean spawnRandomTile() {
        List<int[]> emptyCells = new ArrayList<>();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (cells[row][col] == 0) {
                    emptyCells.add(new int[]{row, col});
                }
            }
        }
        if (emptyCells.isEmpty()) {
            return false;
        }
        int[] position = emptyCells.get(random.nextInt(emptyCells.size()));
        cells[position[0]][position[1]] = random.nextDouble() < TWO_PROBABILITY ? 2 : 4;
        return true;
    }

    /** 读取一行或一列，数组顺序始终为「沿移动方向的先后顺序」。 */
    private int[] readLine(Direction direction, int index) {
        int[] line = new int[size];
        for (int i = 0; i < size; i++) {
            line[i] = switch (direction) {
                case LEFT -> cells[index][i];
                case RIGHT -> cells[index][size - 1 - i];
                case UP -> cells[i][index];
                case DOWN -> cells[size - 1 - i][index];
            };
        }
        return line;
    }

    /** 将处理后的行或列按同一顺序写回棋盘。 */
    private void writeLine(Direction direction, int index, int[] line) {
        for (int i = 0; i < size; i++) {
            switch (direction) {
                case LEFT -> cells[index][i] = line[i];
                case RIGHT -> cells[index][size - 1 - i] = line[i];
                case UP -> cells[i][index] = line[i];
                case DOWN -> cells[size - 1 - i][index] = line[i];
            }
        }
    }

    /**
     * 对单行（已按移动方向排列）执行压缩与合并，结果写回 line。
     * 靠近移动方向的方块优先合并，每个方块一次移动最多合并一次。
     *
     * @return 本次合并得分
     */
    private int mergeLine(int[] line) {
        int[] compact = new int[line.length];
        int count = 0;
        for (int value : line) {
            if (value != 0) {
                compact[count++] = value;
            }
        }

        int scoreGained = 0;
        for (int i = 0; i + 1 < count; i++) {
            if (compact[i] == compact[i + 1]) {
                compact[i] *= 2;
                scoreGained += compact[i];
                compact[i + 1] = 0;
                i++; // 已合并的方块本次不再参与合并
            }
        }

        int writeIndex = 0;
        for (int i = 0; i < compact.length; i++) {
            if (compact[i] != 0) {
                line[writeIndex++] = compact[i];
            }
        }
        while (writeIndex < line.length) {
            line[writeIndex++] = 0;
        }
        return scoreGained;
    }
}
