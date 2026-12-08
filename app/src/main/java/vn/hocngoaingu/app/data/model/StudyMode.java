package vn.hocngoaingu.app.data.model;

public enum StudyMode {
    KANA("Bảng chữ cái", "Học và ôn Hiragana, Katakana", "あ"),
    COMPOUND_VOCABULARY("Từ mới ghép", "Học từ ghép tiếng Nhật", "語"),
    VOCABULARY("Từ mới", "Học từ vựng và cách dùng", "Aa"),
    WRITING("Luyện viết", "Viết từ theo nét", "✍"),
    TOPICS("Chủ đề", "Học theo tình huống thực tế", "◈"),
    REVIEW("Ôn tập", "Ghi nhớ lâu hơn với ôn tập thông minh", "↻"),
    EXAM("Bài thi", "Kiểm tra kiến thức của bạn", "✓");

    private final String title;
    private final String description;
    private final String symbol;

    StudyMode(String title, String description, String symbol) {
        this.title = title;
        this.description = description;
        this.symbol = symbol;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getSymbol() { return symbol; }
}
