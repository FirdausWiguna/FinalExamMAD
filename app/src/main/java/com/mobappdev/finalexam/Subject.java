package com.mobappdev.finalexam;

public class Subject {
    public int id;
    public String code;
    public String name;
    public int credits;

    public Subject(int id, String code, String name, int credits) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.credits = credits;
    }

    @Override
    public String toString() {
        return code + " - " + name + " (" + credits + " credits)";
    }
}
