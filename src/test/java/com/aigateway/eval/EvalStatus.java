package com.aigateway.eval;

public enum EvalStatus {
    PASS("PASS"),
    FAIL("FAIL"),
    TRACKED("—");

    private final String label;

    EvalStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
