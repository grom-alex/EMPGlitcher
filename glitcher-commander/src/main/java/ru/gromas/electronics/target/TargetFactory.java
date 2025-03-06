package ru.gromas.electronics.target;

public class TargetFactory {

    public static Target createTarget(TargetType type) {
        return switch (type) {
            case DUMB -> new DumbTarget();
            case NXP_LPC -> null;
        };
    }

}
