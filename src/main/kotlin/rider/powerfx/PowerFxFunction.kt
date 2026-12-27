package com.puppyworkbooks.rider.powerfx;

public record PowerFxFunction(String name, String parameters, String description) {
    public String signature() {
        return name + "(" + parameters + ")";
    }
}
