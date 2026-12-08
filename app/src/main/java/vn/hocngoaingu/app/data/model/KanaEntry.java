package vn.hocngoaingu.app.data.model;

public final class KanaEntry {
    private final String section;
    private final String row;
    private final int column;
    private final String character;
    private final String romaji;

    public KanaEntry(String section, String row, int column, String character, String romaji) {
        this.section = section;
        this.row = row;
        this.column = column;
        this.character = character;
        this.romaji = romaji;
    }

    public String getSection() { return section; }
    public String getRow() { return row; }
    public int getColumn() { return column; }
    public String getCharacter() { return character; }
    public String getRomaji() { return romaji; }
}
