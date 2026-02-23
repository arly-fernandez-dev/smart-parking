package com.iag.smartpark.domain.model;

public enum Occupation {
    MANAGER,
    ADMINISTRATIVE,
    ANALYST;

    public static boolean isAllowedTopark(String occupation) {
        try {
            valueOf(occupation.toUpperCase());
            return true;
        } catch (IllegalArgumentException | NullPointerException e) {
            return false;
        }
    }
}
