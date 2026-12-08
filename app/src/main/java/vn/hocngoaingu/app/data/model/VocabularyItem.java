package vn.hocngoaingu.app.data.model;

public final class VocabularyItem {
    private final String term;
    private final String hint;
    private final String meaning;

    public VocabularyItem(String term, String hint, String meaning) {
        this.term = term;
        this.hint = hint;
        this.meaning = meaning;
    }

    public String getTerm() { return term; }
    public String getHint() { return hint; }
    public String getMeaning() { return meaning; }
}
