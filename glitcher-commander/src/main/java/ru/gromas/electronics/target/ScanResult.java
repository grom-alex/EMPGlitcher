package ru.gromas.electronics.target;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class ScanResult {

    private int rebootCount = 0;
    private int glitchCount = 0;
    private int workCount = 0;

    void incRebootCount() {
        rebootCount++;
    }

    void incGlitchCount() {
        glitchCount++;
    }

    void incWorkCount() {
        workCount++;
    }

}
