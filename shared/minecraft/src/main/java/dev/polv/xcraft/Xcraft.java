package dev.polv.xcraft;

import dev.polv.xcraft.config.XcraftConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.nio.file.Path;

public final class Xcraft {
    public static final String MOD_ID = "xcraft";
    public static final String MOD_VERSION = "1.1.0-alpha.1";
    public static final Logger LOGGER = LoggerFactory.getLogger("Twice the Yield");
    private Xcraft() {}
    public static void init(Path configDir) {
        XcraftConfig.init(configDir);
        LOGGER.info("Twice the Yield {} loaded: {}", MOD_VERSION, XcraftConfig.summary());
    }
}
