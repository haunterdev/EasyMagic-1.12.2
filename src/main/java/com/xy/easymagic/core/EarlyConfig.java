package com.xy.easymagic.core;

import org.apache.logging.log4j.LogManager;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Reads a single on/off option out of a Forge config file as text. Mixins are chosen before Forge loads
 * configs, so an option that decides whether a mixin applies is looked up here.
 */
public final class EarlyConfig {

    private EarlyConfig() {
    }

    /** The option's value, or fallback when the file or the line is missing. */
    public static boolean getBoolean(File file, String name, boolean fallback) {
        if (!file.isFile()) {
            return fallback;
        }
        String prefix = "B:" + name + "=";
        try {
            for (String line : new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8).split("\\R")) {
                String option = line.trim();
                if (option.startsWith(prefix)) {
                    return Boolean.parseBoolean(option.substring(prefix.length()).trim());
                }
            }
        } catch (IOException e) {
            LogManager.getLogger("easymagic-mixin").warn("Could not read {}, using {}={}", file, name, fallback, e);
        }
        return fallback;
    }
}
