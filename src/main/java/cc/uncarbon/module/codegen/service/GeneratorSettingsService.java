package cc.uncarbon.module.codegen.service;

import cc.uncarbon.module.codegen.model.setting.GeneratorSettings;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.*;

@Service
public class GeneratorSettingsService {

    private static final String SETTINGS_FILE = System.getProperty("user.dir") + File.separator + "generator-settings.json";
    private static final JsonMapper OBJECT_MAPPER = JsonMapper.builder().build();

    public GeneratorSettings getSettings() {
        File file = new File(SETTINGS_FILE);
        if (!file.exists()) {
            return new GeneratorSettings();
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            return OBJECT_MAPPER.readValue(fis, GeneratorSettings.class);
        } catch (IOException | JacksonException e) {
            return new GeneratorSettings();
        }
    }

    public void saveSettings(GeneratorSettings settings) {
        try (Writer writer = new FileWriter(SETTINGS_FILE)) {
            OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValue(writer, settings);
        } catch (IOException | JacksonException e) {
            throw new RuntimeException("保存设置文件失败", e);
        }
    }
}
