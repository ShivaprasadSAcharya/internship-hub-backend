package com.internshiphub.enums;

public enum InternshipRole {
    ai_ml, java, vlsi, mern;

    // Map from DB value "ai-ml" -> enum "ai_ml"
    public static InternshipRole fromDbValue(String val) {
        if (val == null) return null;
        return switch (val) {
            case "ai-ml" -> ai_ml;
            default -> InternshipRole.valueOf(val);
        };
    }

    public String toDbValue() {
        return this == ai_ml ? "ai-ml" : this.name();
    }
}
