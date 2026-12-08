package vn.hocngoaingu.app.data.model;

import java.util.Collections;
import java.util.List;

public final class LanguageOption {
    private final String code;
    private final String name;
    private final String nativeName;
    private final String flag;
    private final String writingSample;
    private final String writingHint;
    private final String writingDescription;
    private final List<VocabularyItem> vocabulary;

    public LanguageOption(String code, String name, String nativeName, String flag,
                          String writingSample, String writingHint, String writingDescription,
                          List<VocabularyItem> vocabulary) {
        this.code = code;
        this.name = name;
        this.nativeName = nativeName;
        this.flag = flag;
        this.writingSample = writingSample;
        this.writingHint = writingHint;
        this.writingDescription = writingDescription;
        this.vocabulary = Collections.unmodifiableList(vocabulary);
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getNativeName() { return nativeName; }
    public String getFlag() { return flag; }
    public String getWritingSample() { return writingSample; }
    public String getWritingHint() { return writingHint; }
    public String getWritingDescription() { return writingDescription; }
    public List<VocabularyItem> getVocabulary() { return vocabulary; }
}
