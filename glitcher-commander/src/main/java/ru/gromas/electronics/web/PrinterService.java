package ru.gromas.electronics.web;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.gromas.electronics.emp.EmpCommanderFactory;
import ru.gromas.electronics.printer.Position;
import ru.gromas.electronics.printer.PrinterPositioner;
import ru.gromas.electronics.target.TargetFactory;

@Service
@RequiredArgsConstructor
public class PrinterService {

    private final PrinterPositioner printerPositioner;

    @PostConstruct
    public boolean init() {
        if(printerPositioner.find()){
            return printerPositioner.connect() && printerPositioner.init();
        }
        return false;
    }

    public String move(String direction, double distance) {
        if(distance <= 0) {
            return "Invalid distance";
        }
        switch (direction.toLowerCase()) {
            case "x-up": printerPositioner.relativeMove(distance, 0, 0); break;
            case "x-down": printerPositioner.relativeMove(-distance, 0, 0); break;
            case "y-up": printerPositioner.relativeMove(0, distance, 0); break;
            case "y-down": printerPositioner.relativeMove(0, -distance, 0); break;
            case "z-up": printerPositioner.relativeMove(0, 0, distance); break;
            case "z-down": printerPositioner.relativeMove(0, 0, -distance); break;
            default: return "Invalid direction";
        }
        Position pos = printerPositioner.getPosition(true);
        String position = String.format(
                "Current position: X=%.2f mm, Y=%.2f mm, Z=%.2f mm",
                pos.x(),
                pos.y(),
                pos.z()
        );
        PrinterWebSocketHandler.broadcastPosition(pos);
        return position;
    }

    public String absoluteMove(double x, double y, double z) {
        printerPositioner.absoluteMove(x, y, z);
        Position pos = printerPositioner.getPosition(true);
        String position = String.format(
                "Current position: X=%.2f mm, Y=%.2f mm, Z=%.2f mm",
                pos.x(),
                pos.y(),
                pos.z()
        );
        PrinterWebSocketHandler.broadcastPosition(pos);
        return position;
    }

    public String getPosition() {
        Position pos = printerPositioner.getPosition(true);
        PrinterWebSocketHandler.broadcastPosition(pos);
        return String.format("Current position: X=%.2f mm, Y=%.2f mm, Z=%.2f mm", pos.x(), pos.y(), pos.z());
    }
}
