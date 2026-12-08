package vn.hocngoaingu.app.data.model;

public final class StudyUnit {
    private final String id;
    private final String title;
    private final String subtitle;
    private final StudyMode mode;

    public StudyUnit(String id, String title, String subtitle, StudyMode mode) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.mode = mode;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }
    public StudyMode getMode() { return mode; }
}
