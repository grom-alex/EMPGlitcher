package ru.gromas.electronics.emp;

public class DumbEmpCommander implements EmpCommander {
    @Override
    public boolean connect() {
        return true;
    }

    @Override
    public boolean enable() {
        return true;
    }

    @Override
    public boolean disable() {
        return true;
    }

    @Override
    public boolean pulse() {
        return true;
    }
}
