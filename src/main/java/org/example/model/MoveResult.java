package org.example.model;

/**
 * 一次移动的结算结果。
 *
 * @param changed     棋盘是否发生变化（即是否为有效移动）
 * @param scoreGained 本次移动获得的分数
 * @param spawned     移动后是否生成了新方块
 */
public record MoveResult(boolean changed, int scoreGained, boolean spawned) {

    /** 无效移动：棋盘无变化、无得分、无生成。 */
    public static final MoveResult NONE = new MoveResult(false, 0, false);
}
