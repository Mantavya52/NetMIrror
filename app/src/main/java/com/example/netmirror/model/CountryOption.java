package com.example.netmirror.model;

/**
 * Represents a selectable country/region option in onboarding.
 */
public class CountryOption {
    private final String isoCode;
    private final String displayName;

    public CountryOption(String isoCode, String displayName) {
        this.isoCode = isoCode;
        this.displayName = displayName;
    }

    public String getIsoCode() {
        return isoCode;
    }

    public String getDisplayName() {
        return displayName;
    }
}
