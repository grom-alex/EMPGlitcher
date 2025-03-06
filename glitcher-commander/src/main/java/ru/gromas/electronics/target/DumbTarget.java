package ru.gromas.electronics.target;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Random;

public class DumbTarget implements Target {

    private static final Logger log = LoggerFactory.getLogger(DumbTarget.class);
    private Random random = new Random();

    @Override
    public boolean connect() {
        return true;
    }

    @Override
    public ScanResult scan(Duration duration) {
        ScanResult result = new ScanResult();
        for (int i = 0; i < 3; i++) {
            switch (random.nextInt(3)) {
                case 0:
                    result.incGlitchCount();
                    break;
                case 1:
                    result.incRebootCount();
                    break;
                case 2:
                    result.incWorkCount();
                    break;
            }
        }
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException e) {
            log.error("", e);
        }
        return result;
    }
}
