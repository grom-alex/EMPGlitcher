package ru.gromas.electronics.target;

import java.time.Duration;

public interface Target {

    public boolean connect();
    public ScanResult scan(Duration duration);

}
