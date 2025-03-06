package ru.gromas.electronics.printer;

import de.slg.ddnss.printertool.clients.*;
import de.slg.ddnss.printertool.exceptions.FlashForgePrinterException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PrinterPositioner {

    private static final double MAX_X = 110.1;
    private static final double MAX_Y = 110.1;
    private static final double MAX_Z = 220;
    private static final double MIN_X = -110;
    private static final double MIN_Y = -110;
    private static final double MIN_Z = 100;

    private AdventurerClient printerClient;

    private String printerIp;

    private double currentX = 0;
    private double currentY = 0;
    private double currentZ = 0;

    private boolean isAbsolute = true;

    public boolean find() {
        try {
            FlashForgeDiscoverClient discoverClient = new FlashForgeDiscoverClient().discoverPrinter();
            printerIp = discoverClient.getPrinterAddress();
            log.info("Found printer: {}, ip: {}", printerIp, discoverClient.getPrinterName());
            return true;
        } catch (FlashForgePrinterException e) {
            log.error("Can't find printer", e);
            return false;
        }
    }

    public boolean connect() {
        try {
            printerClient = new AdventurerClient(printerIp);
            return true;
        } catch (Exception e) {
            log.error("Can't connect to printer", e);
            return false;
        }
    }

    public boolean init() {
        try {
            PrinterInfo printerInfo = printerClient.getPrinterInfo();
            log.info(printerInfo.toString());
            boolean result = printerClient.moveHome();
            PrinterPosition printerPosition = printerClient.getCurrentPosition();
            currentX = printerPosition.x();
            currentY = printerPosition.y();
            currentZ = printerPosition.z();
            log.info("Printer {} is connected", printerIp);
            result = result && printerClient.setAbsoluteMove();
            isAbsolute = result;
            return result;
        } catch (FlashForgePrinterException e) {
            log.error("Can't init printer", e);
            return false;
        }
    }

    public Position getPosition() {
        return getPosition(false);
    }

    public Position getPosition(boolean update) {
        if (update) {
            PrinterPosition printerPosition = null;
            try {
                printerPosition = printerClient.getCurrentPosition();
                currentX = printerPosition.x();
                currentY = printerPosition.y();
                currentZ = printerPosition.z();
            } catch (FlashForgePrinterException e) {
                log.error("Error grp current position", e);
            }
        }
        return new Position(currentX, currentY, currentZ);
    }

    private boolean validAbsPosition(double x, double y, double z) {
        boolean result = x >= MIN_X && x <= MAX_X && y >= MIN_Y && y <= MAX_Y && z >= MIN_Z && z <= MAX_Z;
        if (!result) {
            log.debug("Position out of range x={} y={} z={}", x, y, z);
        }
        return result;
    }

    public boolean absoluteMove(Position position) {
        return absoluteMove(position.x(), position.y(), position.z());
    }

    public boolean absoluteMove(double x, double y, double z) {
        try {
            if(!validAbsPosition(x, y, z)) {
                return false;
            }
            if (!isAbsolute) {
                if (printerClient.setAbsoluteMove()) {
                    isAbsolute = true;
                } else {
                    return false;
                }
            }
            if (printerClient.moveXYZ(x, y, z)) {
                currentX = x;
                currentY = y;
                currentZ = z;
                return true;
            }
        } catch (FlashForgePrinterException e) {
            log.error("Can't absolute move printer", e);
        }
        return false;
    }

    private boolean validRelPosition(double x, double y, double z) {
        x += currentX;
        y += currentY;
        z += currentZ;
        return validAbsPosition(x, y, z);
    }

    public boolean relativeMove(Position position) {
        return relativeMove(position.x(), position.y(), position.z());
    }

    public boolean relativeMove(double x, double y, double z) {
        try {
            if(! validRelPosition(x, y, z)) {
                return false;
            }
            if (isAbsolute) {
                if (printerClient.setRelativeMove()) {
                    isAbsolute = false;
                } else {
                    return false;
                }
            }
            if (printerClient.moveXYZ(x, y, z)) {
                currentX += x;
                currentY += y;
                currentZ += z;
                return true;
            }
        } catch (FlashForgePrinterException e) {
            log.error("Can't relative move printer", e);
        }
        return false;
    }

}
