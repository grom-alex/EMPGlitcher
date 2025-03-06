package ru.gromas.electronics.glitcher;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import ru.gromas.electronics.emp.EmpCommanderType;
import ru.gromas.electronics.printer.Position;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Data
@Slf4j
@ConfigurationProperties(prefix = "emp.scanner")
public class ScannerConfiguration {

    private Position start;
    private Position size;
    private double scanResolution = 0.5;

    public boolean saveStart(Path filePath) {
        Yaml yaml = new Yaml();
        Map<String, Object> data = null;
        try(FileInputStream inputStream = new FileInputStream(filePath.toFile())) {
            data = yaml.load(inputStream);
        } catch (FileNotFoundException e) {
            log.error("File not found {}", e.getLocalizedMessage());
        } catch (IOException e) {
            log.error("Error load file", e);
            return false;
        }

        if(Objects.isNull(data)) {
            data = new LinkedHashMap<>();
        }
        LinkedHashMap<String, Object> emp = (LinkedHashMap) data.compute("emp", (key, value) -> value == null ? new LinkedHashMap<>() : value);
        LinkedHashMap<String, Object> scanner = (LinkedHashMap) emp.compute("scanner", (key, value) -> value == null ? new LinkedHashMap<>() : value);
        LinkedHashMap<String, Double> start = (LinkedHashMap) scanner.compute("start", (key, value) -> value == null ? new LinkedHashMap<>() : value);
        start.put("x", this.start.x());
        start.put("y", this.start.y());
        start.put("z", this.start.z());

        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK); // Используем блочный стиль
        options.setPrettyFlow(false); // Отключаем потоковый стиль
        options.setIndent(2); // Устанавливаем отступ для вложенных элементов
        options.setDefaultScalarStyle(DumperOptions.ScalarStyle.PLAIN); // Используем обычный стиль для строк
        Yaml yamlWriter = new Yaml(options);
        try(FileWriter writer = new FileWriter(filePath.toFile())) {
            yamlWriter.dump(data, writer);
        } catch (IOException e) {
            log.error("Error save file", e);
            return false;
        }
        return true;
    }

}
