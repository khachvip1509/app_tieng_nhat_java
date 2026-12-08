package vn.hocngoaingu.app.data.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import vn.hocngoaingu.app.data.model.StudyMode;
import vn.hocngoaingu.app.data.model.KanaScript;
import vn.hocngoaingu.app.data.model.EnglishLearningCatalog;

public class InMemoryLearningRepositoryTest {
    @Test
    public void languagesProvideTheirOwnLearningContent() {
        InMemoryLearningRepository repository = new InMemoryLearningRepository();

        assertEquals("あ", repository.getLanguages().get(0).getWritingSample());
        assertEquals("A", repository.getLanguages().get(1).getWritingSample());
        assertNotEquals(
                repository.getLanguages().get(0).getVocabulary().get(0).getTerm(),
                repository.getLanguages().get(1).getVocabulary().get(0).getTerm());
        assertTrue(repository.getStudyUnits("ja").stream()
                .anyMatch(unit -> unit.getMode() == StudyMode.KANA));
    }

    @Test
    public void completionProgressIsScopedToTheSelectedLanguage() {
        InMemoryLearningRepository repository = new InMemoryLearningRepository();
        repository.markUnitCompleted("ja", "hiragana-basic-ja");

        assertEquals(1, repository.getCompletedCount("ja"));
        assertEquals(0, repository.getCompletedCount("en"));
    }

    @Test
    public void kanaTablesIncludeBasicAndAdvancedSoundsForBothScripts() {
        InMemoryLearningRepository repository = new InMemoryLearningRepository();

        assertEquals(46, repository.getKanaTable(KanaScript.HIRAGANA, false).size());
        assertEquals(46, repository.getKanaTable(KanaScript.KATAKANA, false).size());
        assertEquals(58, repository.getKanaTable(KanaScript.HIRAGANA, true).size());
        assertEquals(59, repository.getKanaTable(KanaScript.KATAKANA, true).size());
        assertTrue(repository.getKanaTable(KanaScript.HIRAGANA, true).stream()
                .anyMatch(entry -> "きゃ".equals(entry.getCharacter())
                        && "kya".equals(entry.getRomaji())));
    }

    @Test
    public void japaneseRoadmapUnlocksOneLessonAtATime() {
        InMemoryLearningRepository repository = new InMemoryLearningRepository();
        assertEquals(11, repository.getStudyUnits("ja").size());
        assertTrue(repository.isStudyUnitUnlocked("ja", "hiragana-basic-ja"));
        assertFalse(repository.isStudyUnitUnlocked("ja", "hiragana-writing-ja"));
        assertEquals(StudyMode.WRITING, repository.getStudyUnits("ja").get(1).getMode());
        assertEquals("katakana-writing-ja", repository.getStudyUnits("ja").get(4).getId());

        repository.markUnitCompleted("ja", "hiragana-writing-ja");
        assertFalse(repository.isStudyUnitCompleted("ja", "hiragana-writing-ja"));
        repository.markUnitCompleted("ja", "hiragana-basic-ja");

        assertTrue(repository.isStudyUnitUnlocked("ja", "hiragana-writing-ja"));
        repository.markUnitCompleted("ja", "hiragana-writing-ja");
        assertTrue(repository.isStudyUnitUnlocked("ja", "hiragana-sounds-ja"));
        assertFalse(repository.isStudyUnitUnlocked("ja", "katakana-basic-ja"));
    }

    @Test
    public void japaneseRoadmapDoesNotLockOtherLanguages() {
        InMemoryLearningRepository repository = new InMemoryLearningRepository();

        assertTrue(repository.isStudyUnitUnlocked("en", "exam-en"));
    }

    @Test
    public void compoundVocabularyHasReadingsAndVietnameseMeanings() {
        InMemoryLearningRepository repository = new InMemoryLearningRepository();

        assertTrue(repository.getCompoundVocabulary("ja").size() >= 8);
        assertEquals("にほんご · nihongo", repository.getCompoundVocabulary("ja").get(0).getHint());
        assertTrue(repository.getCompoundVocabulary("ja").get(0).getMeaning().contains("tiếng Nhật"));
        assertTrue(repository.getCompoundVocabulary("en").isEmpty());
    }

    @Test
    public void englishCatalogProvidesSubtitledDialoguesVideosAndSongs() {
        EnglishLearningCatalog catalog =
                new InMemoryLearningRepository().getEnglishLearningCatalog();

        assertEquals(4, catalog.getConversations().size());
        for (EnglishLearningCatalog.ConversationTopic topic : catalog.getConversations()) {
            assertEquals(12, topic.getLines().size());
            assertTrue(topic.getLines().stream()
                    .allMatch(line -> !line.getEnglish().isEmpty()
                            && !line.getTranslation().isEmpty()));
        }
        assertTrue(catalog.getVideos().stream()
                .allMatch(video -> video.getSearchQuery().contains("English")));
        assertTrue(catalog.getSongs().stream()
                .allMatch(song -> !song.getLines().isEmpty()
                        && song.getLines().stream()
                        .allMatch(line -> !line.getTranslation().isEmpty())));
    }
}
