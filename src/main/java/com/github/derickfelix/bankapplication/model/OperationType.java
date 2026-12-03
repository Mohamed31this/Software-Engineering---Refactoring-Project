package com.github.derickfelix.bankapplication.model;

public enum OperationType {
    DEPOSIT("Deposit"),
    WITHDRAW("Withdraw");

    private final String label;

    OperationType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
