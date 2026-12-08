package vn.hocngoaingu.app.data.model;

public enum KanaScript {
    HIRAGANA("Hiragana", "ひらがな"),
    KATAKANA("Katakana", "カタカナ");

    private final String name;
    private final String nativeName;

    KanaScript(String name, String nativeName) {
        this.name = name;
        this.nativeName = nativeName;
    }

    public String getName() { return name; }
    public String getNativeName() { return nativeName; }
}
