package com.mobileoptimizer.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Конфиг мода. Хранится в config/mobile_optimizer.json.
 * Поля public без transient попадают в JSON. Статические и transient поля Gson пропускает.
 */
public final class MobileOptimizerConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("MobileOptimizer");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // Значения по умолчанию, пока файл не прочитан
    private static MobileOptimizerConfig instance = createDefault();

    // ---------- Сущности ----------
    public boolean enableEntityCulling = true;
    /** Дальше этой дистанции (в блоках) сущности не рисуются. Рекомендуется 24-32. */
    public double maxEntityDistance = 32.0;
    public boolean cullMobs = true;
    public boolean cullItems = true;          // предметы на земле и шары опыта
    public boolean cullArmorStands = true;
    public boolean cullItemFrames = true;

    // ---------- Частицы ----------
    public boolean limitParticles = true;
    /** Ванильный лимит 16384, здесь 1500. */
    public int maxParticles = 1500;
    /** Не создавать дым, взрывы, порталы и пузыри. */
    public boolean disableHeavyParticles = true;

    // ---------- Таблички ----------
    public boolean enableSignTextCulling = true;
    /** Дальше этой дистанции текст на табличках не рисуется (12-16). */
    public double maxSignTextDistance = 12.0;

    // ---------- Туман ----------
    public boolean enableAggressiveFog = true;
    /** Множитель дальности тумана: 0.85 значит туман начинается и кончается на 85% от дальности. */
    public double fogScale = 0.85;

    // ---------- Анимированные текстуры ----------
    public boolean throttleAnimatedTextures = true;
    /** Обновлять анимации раз в N тиков (1 = как в ванилле, 2 = вдвое реже). */
    public int textureAnimationInterval = 2;

    // ---------- Предвычисленные значения (в JSON не пишутся) ----------
    public transient double entityDistanceSq;
    public transient double signDistanceSq;

    public static MobileOptimizerConfig get() {
        return instance;
    }

    private static MobileOptimizerConfig createDefault() {
        MobileOptimizerConfig c = new MobileOptimizerConfig();
        c.sanitize();
        return c;
    }

    /** Ограничиваем значения разумными пределами и считаем квадраты дистанций. */
    private void sanitize() {
        maxEntityDistance = Math.max(8.0, Math.min(256.0, maxEntityDistance));
        maxSignTextDistance = Math.max(4.0, Math.min(64.0, maxSignTextDistance));
        maxParticles = Math.max(100, Math.min(16384, maxParticles));
        fogScale = Math.max(0.3, Math.min(1.0, fogScale));
        textureAnimationInterval = Math.max(1, Math.min(10, textureAnimationInterval));
        // Сравниваем квадраты, чтобы не вызывать sqrt каждый кадр
        entityDistanceSq = maxEntityDistance * maxEntityDistance;
        signDistanceSq = maxSignTextDistance * maxSignTextDistance;
    }

    public static void load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("mobile_optimizer.json");
        MobileOptimizerConfig loaded = null;

        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                loaded = GSON.fromJson(reader, MobileOptimizerConfig.class);
            } catch (Exception e) {
                LOGGER.warn("Не удалось прочитать конфиг, используются значения по умолчанию", e);
            }
        }

        if (loaded == null) {
            loaded = new MobileOptimizerConfig();
        }
        loaded.sanitize();
        instance = loaded;

        // Перезаписываем файл: так в нём появятся новые поля и исправленные значения
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(instance, writer);
            }
        } catch (Exception e) {
            LOGGER.warn("Не удалось сохранить конфиг", e);
        }
    }
}
