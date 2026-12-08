package vn.hocngoaingu.app.data.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class EnglishLearningCatalog {
    private final List<ConversationTopic> conversations;
    private final List<VideoResource> videos;
    private final List<Song> songs;

    public EnglishLearningCatalog(List<ConversationTopic> conversations,
                                  List<VideoResource> videos,
                                  List<Song> songs) {
        this.conversations = immutableCopy(conversations);
        this.videos = immutableCopy(videos);
        this.songs = immutableCopy(songs);
    }

    public List<ConversationTopic> getConversations() { return conversations; }
    public List<VideoResource> getVideos() { return videos; }
    public List<Song> getSongs() { return songs; }

    private static <T> List<T> immutableCopy(List<T> values) {
        return Collections.unmodifiableList(new ArrayList<>(values));
    }

    public static final class ConversationTopic {
        private final String id;
        private final String title;
        private final String description;
        private final String illustrationKey;
        private final List<DialogueLine> lines;

        public ConversationTopic(String id, String title, String description,
                                 String illustrationKey, List<DialogueLine> lines) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.illustrationKey = illustrationKey;
            this.lines = immutableCopy(lines);
        }

        public String getId() { return id; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getIllustrationKey() { return illustrationKey; }
        public List<DialogueLine> getLines() { return lines; }
    }

    public static final class DialogueLine {
        private final String speaker;
        private final String english;
        private final String translation;

        public DialogueLine(String speaker, String english, String translation) {
            this.speaker = speaker;
            this.english = english;
            this.translation = translation;
        }

        public String getSpeaker() { return speaker; }
        public String getEnglish() { return english; }
        public String getTranslation() { return translation; }
    }

    public static final class VideoResource {
        private final String title;
        private final String description;
        private final String searchQuery;

        public VideoResource(String title, String description, String searchQuery) {
            this.title = title;
            this.description = description;
            this.searchQuery = searchQuery;
        }

        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getSearchQuery() { return searchQuery; }
    }

    public static final class Song {
        private final String title;
        private final String attribution;
        private final String searchQuery;
        private final List<SongLine> lines;

        public Song(String title, String attribution, String searchQuery,
                    List<SongLine> lines) {
            this.title = title;
            this.attribution = attribution;
            this.searchQuery = searchQuery;
            this.lines = immutableCopy(lines);
        }

        public String getTitle() { return title; }
        public String getAttribution() { return attribution; }
        public String getSearchQuery() { return searchQuery; }
        public List<SongLine> getLines() { return lines; }
    }

    public static final class SongLine {
        private final String english;
        private final String translation;

        public SongLine(String english, String translation) {
            this.english = english;
            this.translation = translation;
        }

        public String getEnglish() { return english; }
        public String getTranslation() { return translation; }
    }
}
