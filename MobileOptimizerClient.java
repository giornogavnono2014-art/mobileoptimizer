package com.mobileoptimizer;

import com.mobileoptimizer.config.MobileOptimizerConfig;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MobileOptimizerClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("MobileOptimizer");

    @Override
    public void onInitializeClient() {
        // Читаем (или создаём) config/mobile_optimizer.json
        MobileOptimizerConfig.load();
        LOGGER.info("Mobile Optimizer загружен");
    }
}
