
package com.thijs226.grammarfix.config;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

public class Config {

    public static final String DEFAULT_BOT_SLUG = "Grammar-GPT-5";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "grammarfix.json");
    private static Config instance;

    /**
     * @deprecated Legacy field migrated into {@link #model}. Retained for backwards compatibility with older config files.
     */
    @Deprecated
    public Boolean turboMode = null;

    public String apiKey = "";

    @Deprecated
    public String model = null;

    private Config() {}

    public static Config getInstance() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static void load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                instance = GSON.fromJson(reader, Config.class);
            } catch (IOException e) {
                instance = new Config();
            }
        } else {
            instance = new Config();
            save();
        }

        instance.ensureDefaults();
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(instance, writer);
        } catch (IOException e) {
            // ignore
        }
    }

    public String getBotSlug() {
        return DEFAULT_BOT_SLUG;
    }

    private void ensureDefaults() {
        if (instance != this) {
            return;
        }

        if (apiKey == null) {
            apiKey = "";
        }

        turboMode = null;
        model = null;
    }
}
