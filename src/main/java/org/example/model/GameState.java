package org.example.model;

/**
 * 游戏状态。
 */
public enum GameState {
    /** 进行中。 */
    PLAYING,
    /** 已达成 2048，等待玩家选择继续或重开。 */
    WON,
    /** 胜利后已选择继续游戏，本局不再重复提示胜利。 */
    CONTINUED,
    /** 游戏结束（棋盘已满且无法移动）。 */
    GAME_OVER
}
