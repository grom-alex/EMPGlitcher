package ru.gromas.electronics.emp;

public interface EmpCommander {
    boolean connect();
    boolean enable();
    boolean disable();
    boolean pulse();
}
