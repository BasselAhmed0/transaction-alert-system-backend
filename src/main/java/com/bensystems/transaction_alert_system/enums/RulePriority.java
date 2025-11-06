package com.bensystems.transaction_alert_system.enums;

public enum RulePriority {
    HIGH(1), MEDIUM(2), LOW(3);

    private final int level;

    RulePriority(int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }

    // ✅ optional: provide a default value
    public static final RulePriority DEFAULT = HIGH;
}
