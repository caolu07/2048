package org.example.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import org.example.model.Board;

/**
 * 棋盘视图：渲染可变尺寸的棋盘（4×4 / 5×5 / 6×6 / 7×7），
 * 根据尺寸自动调整格子大小，根据数值决定配色与字号。
 * 只负责展示，不包含任何游戏规则。
 */
public class BoardView extends GridPane {

    /** 棋盘区域的目标宽度（像素），不同尺寸下格子会相应缩小。 */
    private static final int TARGET_BOARD_WIDTH = 434;
    /** 棋盘内边距。 */
    private static final int PADDING = 10;
    /** 格子间距。 */
    private static final int GAP = 10;

    private int boardSize;
    private int cellSize;
    private Label[][] tiles;

    public BoardView() {
        getStyleClass().add("board");
        setHgap(GAP);
        setVgap(GAP);
        setPadding(new Insets(PADDING));
        setBoardSize(Board.DEFAULT_SIZE);
    }

    /**
     * 切换棋盘尺寸，重建全部格子。窗口大小固定，格子尺寸随棋盘尺寸缩小。
     */
    public void setBoardSize(int boardSize) {
        this.boardSize = boardSize;
        this.cellSize = (TARGET_BOARD_WIDTH - 2 * PADDING - (boardSize - 1) * GAP) / boardSize;
        this.tiles = new Label[boardSize][boardSize];

        getChildren().clear();
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                Label tile = new Label();
                tile.getStyleClass().add("cell");
                tile.setMinSize(cellSize, cellSize);
                tile.setPrefSize(cellSize, cellSize);
                tile.setMaxSize(cellSize, cellSize);
                tile.setAlignment(Pos.CENTER);
                tiles[row][col] = tile;
                add(tile, col, row);
            }
        }

        getStyleClass().removeIf(style -> style.startsWith("board-size-"));
        getStyleClass().add("board-size-" + boardSize);
    }

    public int getBoardSize() {
        return boardSize;
    }

    /**
     * 根据棋盘数据刷新全部格子。
     *
     * @param cells 方阵棋盘数据，0 表示空格
     */
    public void render(int[][] cells) {
        if (cells.length != boardSize) {
            setBoardSize(cells.length);
        }
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                Label tile = tiles[row][col];
                int value = cells[row][col];
                if (value == 0) {
                    tile.setText("");
                    tile.getStyleClass().setAll("cell");
                } else {
                    tile.setText(Integer.toString(value));
                    tile.getStyleClass().setAll("cell", "tile", valueClass(value), fontClass(value));
                }
            }
        }
    }

    private static String valueClass(int value) {
        return switch (value) {
            case 2 -> "tile-2";
            case 4 -> "tile-4";
            case 8 -> "tile-8";
            case 16 -> "tile-16";
            case 32 -> "tile-32";
            case 64 -> "tile-64";
            case 128 -> "tile-128";
            case 256 -> "tile-256";
            case 512 -> "tile-512";
            case 1024 -> "tile-1024";
            case 2048 -> "tile-2048";
            default -> "tile-super";
        };
    }

    /** 字号档位：位数越多字号越小，具体像素由 CSS 按棋盘尺寸指定。 */
    private static String fontClass(int value) {
        int digits = Integer.toString(value).length();
        if (digits <= 2) {
            return "tile-font-lg";
        }
        if (digits == 3) {
            return "tile-font-md";
        }
        if (digits == 4) {
            return "tile-font-sm";
        }
        return "tile-font-xs";
    }
}
