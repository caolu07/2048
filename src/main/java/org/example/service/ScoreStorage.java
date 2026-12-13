package org.example.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 最高分本地存储：读写 {@code ${user.home}/.2048-javafx/best-score.properties}。
 * 不同棋盘尺寸分别记录最高分，键名形如 {@code bestScore.5}。
 * 兼容 V1 的单一 {@code bestScore} 键（作为 4×4 的最高分）。
 * 任何 IO 异常只记录日志，不阻塞游戏。
 */
public class ScoreStorage {

    private static final Logger LOGGER = Logger.getLogger(ScoreStorage.class.getName());
    private static final String KEY_PREFIX = "bestScore.";
    private static final String LEGACY_KEY = "bestScore";
    private static final int LEGACY_BOARD_SIZE = 4;
    private static final Path DEFAULT_FILE =
            Paths.get(System.getProperty("user.home"), ".2048-javafx", "best-score.properties");

    private final Path file;

    public ScoreStorage() {
        this(DEFAULT_FILE);
    }

    /**
     * @param file 存储文件路径，测试时可指向临时目录
     */
    public ScoreStorage(Path file) {
        this.file = file;
    }

    /**
     * 读取指定棋盘尺寸的历史最高分。
     * 文件不存在、键缺失、内容损坏或解析失败时按 0 处理。
     *
     * @param boardSize 棋盘边长
     */
    public int loadBestScore(int boardSize) {
        Properties properties = readProperties();
        String raw = properties.getProperty(key(boardSize));
        if (raw == null && boardSize == LEGACY_BOARD_SIZE) {
            // V1 只支持 4×4，旧文件中的 bestScore 即 4×4 的最高分
            raw = properties.getProperty(LEGACY_KEY);
        }
        if (raw == null) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING,
                    "最高分内容无效（棋盘 " + boardSize + "×" + boardSize + "），按 0 处理：" + file, e);
            return 0;
        }
    }

    /**
     * 写入指定棋盘尺寸的最高分，保留其他尺寸的记录。
     * 先写临时文件再替换，避免写入一半导致文件损坏。
     */
    public void saveBestScore(int boardSize, int score) {
        Properties properties = readProperties();
        properties.setProperty(key(boardSize), Integer.toString(score));

        Path parent = file.toAbsolutePath().getParent();
        Path tempFile = null;
        try {
            Files.createDirectories(parent);
            tempFile = Files.createTempFile(parent, "best-score", ".tmp");
            try (OutputStream output = Files.newOutputStream(tempFile)) {
                properties.store(output, "2048 best score by board size");
            }
            try {
                Files.move(tempFile, file,
                        StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempFile, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "保存最高分失败：" + file, e);
            deleteQuietly(tempFile);
        }
    }

    /** 读取整个配置文件；文件缺失或损坏时返回空 Properties。 */
    private Properties readProperties() {
        Properties properties = new Properties();
        if (!Files.isRegularFile(file)) {
            return properties;
        }
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        } catch (IOException | IllegalArgumentException e) {
            LOGGER.log(Level.WARNING, "读取最高分文件失败，按空记录处理：" + file, e);
        }
        return properties;
    }

    private static String key(int boardSize) {
        return KEY_PREFIX + boardSize;
    }

    private static void deleteQuietly(Path path) {
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // 清理临时文件失败不影响游戏
        }
    }
}
