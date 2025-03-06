package ru.gromas.electronics.web;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/printer")
@RequiredArgsConstructor
public class PrinterController {

    private final PrinterService printerService;

    @PostMapping("/move")
    public String move(@RequestParam String direction, @RequestParam double distance) {
        log.trace("Moving " + direction + " " + distance);
        return printerService.move(direction, distance);
    }

    @PostMapping("/absoluteMove")
    public String absoluteMove(@RequestParam double x, @RequestParam double y, @RequestParam double z) {
        log.trace("Moving to x={}, y={}, z={} ", x, y, z);
        return printerService.absoluteMove(x, y, z);
    }

    @GetMapping("/position")
    public String getPosition() {
        return printerService.getPosition();
    }
}
