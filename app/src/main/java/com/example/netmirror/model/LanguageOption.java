package com.example.netmirror.model;

/**
 * Represents a selectable language option in onboarding.
 */
public class LanguageOption {
    private final String code;
    private final String englishName;
    private final String nativeName;

    public LanguageOption(String code, String englishName, String nativeName) {
        this.code = code;
        this.englishName = englishName;
        this.nativeName = nativeName;
    }

    public String getCode() {
        return code;
    }

    public String getEnglishName() {
        return englishName;
    }

    public String getNativeName() {
        return nativeName;
    }
}
