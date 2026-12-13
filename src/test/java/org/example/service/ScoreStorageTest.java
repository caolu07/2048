package org.example.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 最高分持久化测试：分尺寸记录、V1 兼容、缺失/损坏兜底与目录创建。
 */
class ScoreStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void missingFileLoadsZeroForAnySize() {
        ScoreStorage storage = new ScoreStorage(tempDir.resolve("not-exists.properties"));
        assertEquals(0, storage.loadBestScore(4));
        assertEquals(0, storage.loadBestScore(8));
    }

    @Test
    void saveThenLoadRoundTripsPerSize() {
        ScoreStorage storage = new ScoreStorage(tempDir.resolve("best-score.properties"));
        storage.saveBestScore(5, 1234);

        assertEquals(1234, storage.loadBestScore(5));
        assertEquals(0, storage.loadBestScore(4));
    }

    @Test
    void sizesAreStoredIndependently() {
        ScoreStorage storage = new ScoreStorage(tempDir.resolve("best-score.properties"));
        storage.saveBestScore(4, 100);
        storage.saveBestScore(5, 200);
        storage.saveBestScore(8, 300);

        assertEquals(100, storage.loadBestScore(4));
        assertEquals(200, storage.loadBestScore(5));
        assertEquals(300, storage.loadBestScore(8));
        assertEquals(0, storage.loadBestScore(6));
    }

    @Test
    void savingOneSizePreservesOtherSizes() {
        ScoreStorage storage = new ScoreStorage(tempDir.resolve("best-score.properties"));
        storage.saveBestScore(5, 200);
        storage.saveBestScore(6, 300);
        storage.saveBestScore(5, 250);

        assertEquals(250, storage.loadBestScore(5));
        assertEquals(300, storage.loadBestScore(6));
    }

    @Test
    void saveOverwritesPreviousValueOfSameSize() {
        ScoreStorage storage = new ScoreStorage(tempDir.resolve("best-score.properties"));
        storage.saveBestScore(4, 100);
        storage.saveBestScore(4, 200);

        assertEquals(200, storage.loadBestScore(4));
    }

    @Test
    void saveCreatesParentDirectories() {
        Path file = tempDir.resolve("nested").resolve("dir").resolve("best-score.properties");
        ScoreStorage storage = new ScoreStorage(file);
        storage.saveBestScore(7, 64);

        assertTrue(Files.isRegularFile(file));
        assertEquals(64, storage.loadBestScore(7));
    }

    @Test
    void legacySingleScoreIsUsedForFourByFour() throws IOException {
        Path file = tempDir.resolve("legacy.properties");
        Files.writeString(file, "bestScore=960");
        ScoreStorage storage = new ScoreStorage(file);

        assertEquals(960, storage.loadBestScore(4));
        assertEquals(0, storage.loadBestScore(5));

        storage.saveBestScore(4, 2000);

        assertEquals(2000, storage.loadBestScore(4));
        assertEquals(0, storage.loadBestScore(5));
        assertTrue(Files.readString(file).contains("bestScore.4=2000"));
    }

    @Test
    void corruptedValueLoadsZeroOnlyForThatSize() throws IOException {
        Path file = tempDir.resolve("corrupted.properties");
        Files.writeString(file, "bestScore.5=not-a-number\nbestScore.6=128\n");
        ScoreStorage storage = new ScoreStorage(file);

        assertEquals(0, storage.loadBestScore(5));
        assertEquals(128, storage.loadBestScore(6));
    }

    @Test
    void malformedFileDoesNotThrow() throws IOException {
        Path file = tempDir.resolve("malformed.properties");
        Files.writeString(file, "bestScore.4=\\uZZZZ");
        ScoreStorage storage = new ScoreStorage(file);

        assertEquals(0, storage.loadBestScore(4));
    }
}
