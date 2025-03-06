package ru.gromas.electronics.emp;

public class EmpCommanderFactory {

    public static EmpCommander createCommander(EmpCommanderType type) {
        return switch (type) {
            case DUMB -> new DumbEmpCommander();
        };
    }

}
