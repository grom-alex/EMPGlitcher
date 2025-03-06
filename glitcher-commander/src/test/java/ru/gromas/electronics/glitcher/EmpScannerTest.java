package ru.gromas.electronics.glitcher;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.test.context.SpringBootTest;
import ru.gromas.electronics.printer.PrinterPositioner;

@SpringBootTest(classes = {
        //ScannerConfiguration.class,
        PrinterPositioner.class,
        EmpScanner.class
})
@ConfigurationPropertiesScan
class EmpScannerTest {

    @Autowired
    EmpScanner scanner;

    @Test
    void scan() {
        //scanner.scan();
    }
}