package ru.gromas.electronics.glitcher;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.ResourceUtils;
import ru.gromas.electronics.emp.EmpCommander;
import ru.gromas.electronics.emp.EmpCommanderFactory;
import ru.gromas.electronics.emp.EmpCommanderType;
import ru.gromas.electronics.printer.Position;
import ru.gromas.electronics.printer.PrinterPositioner;
import ru.gromas.electronics.target.ScanResult;
import ru.gromas.electronics.target.Target;
import ru.gromas.electronics.target.TargetFactory;
import ru.gromas.electronics.target.TargetType;

import java.io.FileNotFoundException;
import java.time.Duration;
import java.util.HashMap;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmpScanner {

    @Value("${commander.type}")
    private EmpCommanderType empCommanderType;

    @Value("${target.type}")
    private TargetType targetType;

    private final ScannerConfiguration configuration;
    private final PrinterPositioner printer;

    private EmpCommander empCommander;
    private Target target;

    private final HashMap<Position, ScanResult> scanResults = new HashMap<>();

    public boolean init() {
        empCommander = EmpCommanderFactory.createCommander(empCommanderType);
        target = TargetFactory.createTarget(targetType);
        empCommander.connect();
        target.connect();
        if(printer.find()){
            return printer.connect();
        }
        return false;
    }

    public void scan() {
        empCommander.enable();
        Position start = configuration.getStart();
        Position size = configuration.getSize();
        Position end = new Position(start.x() + size.x(), start.y() + size.y(), start.z() + size.z());
        double resolution = configuration.getScanResolution();
        //printer.absoluteMove(start);
        for(double x = start.x(); x <= end.x(); x+=resolution) {
            for(double y = start.y(); y <= end.y(); y+=resolution) {
                for(double z = start.z(); z <= end.z(); z+=resolution) {
                    printer.absoluteMove(x, y, z);
                    CompletableFuture<ScanResult> future =
                            CompletableFuture.supplyAsync(() -> target.scan(Duration.ofSeconds(1)));
                    empCommander.pulse();
                    ScanResult scanResult = future.join();
                    log.info("Position x = {}, y = {}, z = {} - result = {}", x, y, z, scanResult);
                }
            }
        }
    }

    public boolean moveRelative(double x, double y, double z) {
        return printer.relativeMove(x, y, z);
    }

    public boolean saveCurrentAsStart() {
        Position currentPosition = printer.getPosition(true);
        configuration.setStart(currentPosition);
        try {
            return configuration.saveStart(ResourceUtils.getFile("classpath:application.yaml").toPath());
        } catch (FileNotFoundException e) {
            log.error("Error save start position", e);
            return false;
        }
    }

}
