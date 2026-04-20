package com.bey.marketflux.core.objects;

public class Modifier {
    public enum Operation { MULTIPLY, ADD, OVERRIDE }
    public enum Type { BUY, SELL, BOTH }

    private final String targetGroupId;
    private final Operation operation;
    private final double value;
    private final Type type;

    public Modifier(String targetGroupId, Operation operation, double value, Type type) {
        this.targetGroupId = targetGroupId;
        this.operation = operation;
        this.value = value;
        this.type = type;
    }

    public double calculate(double basePrice) {
        switch (operation) {
            case MULTIPLY: return basePrice * value;
            case ADD: return basePrice + value;
            case OVERRIDE: return value;
            default: return basePrice;
        }
    }

    public String getTargetGroupId() { return targetGroupId; }
    public Type getType() { return type; }
}