package vn.hocngoaingu.app.data.repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import vn.hocngoaingu.app.data.model.LanguageOption;
import vn.hocngoaingu.app.data.model.KanaEntry;
import vn.hocngoaingu.app.data.model.KanaScript;
import vn.hocngoaingu.app.data.model.StudyMode;
import vn.hocngoaingu.app.data.model.StudyUnit;
import vn.hocngoaingu.app.data.model.VocabularyItem;

public final class InMemoryLearningRepository implements LearningRepository {
    private static final List<KanaEntry> HIRAGANA = createKanaTable(KanaScript.HIRAGANA);
    private static final List<KanaEntry> KATAKANA = createKanaTable(KanaScript.KATAKANA);
    private final List<LanguageOption> languages = Collections.unmodifiableList(Arrays.asList(
            new LanguageOption("ja", "Tiếng Nhật", "日本語", "🇯🇵", "あ", "あ · a",
                    "Luyện viết kana và kanji cơ bản", Arrays.asList(
                    new VocabularyItem("ありがとう", "arigatou", "cảm ơn"),
                    new VocabularyItem("水", "みず · mizu", "nước"),
                    new VocabularyItem("友だち", "ともだち · tomodachi", "bạn bè")
            )),
            new LanguageOption("en", "Tiếng Anh", "English", "🇬🇧", "A", "Apple · quả táo",
                    "Luyện viết từ vựng tiếng Anh", Arrays.asList(
                    new VocabularyItem("learn", "verb", "học"),
                    new VocabularyItem("beautiful", "adjective", "xinh đẹp"),
                    new VocabularyItem("journey", "noun", "hành trình")
            ))
    ));
    private final Set<String> completedUnits = new HashSet<>();

    @Override
    public List<LanguageOption> getLanguages() {
        return languages;
    }

    @Override
    public List<StudyUnit> getStudyUnits(String languageCode) {
        LanguageOption language = findLanguage(languageCode);
        String suffix = language.getCode();
        if ("ja".equals(suffix)) {
            return Arrays.asList(
                    new StudyUnit("hiragana-basic-ja", "1. Hiragana cơ bản", "46 chữ · nguyên âm và các hàng K/S/T/N/H/M/Y/R/W", StudyMode.KANA),
                    new StudyUnit("hiragana-writing-ja", "2. Luyện viết Hiragana", "Tập viết lần lượt 46 chữ cơ bản", StudyMode.WRITING),
                    new StudyUnit("hiragana-sounds-ja", "3. Hiragana âm đục & âm ghép", "が・ぱ・きゃ và các biến thể", StudyMode.KANA),
                    new StudyUnit("katakana-basic-ja", "4. Katakana cơ bản", "46 chữ · nhận diện từ mượn", StudyMode.KANA),
                    new StudyUnit("katakana-writing-ja", "5. Luyện viết Katakana", "Tập viết lần lượt 46 chữ cơ bản", StudyMode.WRITING),
                    new StudyUnit("katakana-sounds-ja", "6. Katakana âm đục & âm ghép", "ガ・パ・キャ và các biến thể", StudyMode.KANA),
                    new StudyUnit("compound-ja", "7. Từ mới ghép", "Từ ghép kanji thông dụng", StudyMode.COMPOUND_VOCABULARY),
                    new StudyUnit("vocab-ja", "8. Từ vựng N5", "Từ cơ bản và cách đọc", StudyMode.VOCABULARY),
                    new StudyUnit("topic-ja", "9. Học theo chủ đề", "Chào hỏi, du lịch, ăn uống", StudyMode.TOPICS),
                    new StudyUnit("review-ja", "10. Ôn tập", "Ôn kana và làm câu hỏi chọn đáp án", StudyMode.REVIEW),
                    new StudyUnit("exam-ja", "11. Bài kiểm tra", "Kiểm tra kiến thức đã học", StudyMode.EXAM)
            );
        }
        return Arrays.asList(
                new StudyUnit("vocab-" + suffix, "Từ vựng mỗi ngày", "Từ thông dụng · 10 phút", StudyMode.VOCABULARY),
                new StudyUnit("write-" + suffix, "Viết theo nét", language.getWritingDescription(), StudyMode.WRITING),
                new StudyUnit("topic-" + suffix, "Chủ đề giao tiếp", "Chào hỏi, du lịch, ăn uống", StudyMode.TOPICS),
                new StudyUnit("review-" + suffix, "Ôn tập hôm nay", "Ôn lại những từ bạn đã học", StudyMode.REVIEW),
                new StudyUnit("exam-" + suffix, "Bài kiểm tra nhanh", "10 câu · kiểm tra tiến độ", StudyMode.EXAM)
        );
    }

    @Override
    public List<KanaEntry> getKanaTable(KanaScript script, boolean advancedOnly) {
        List<KanaEntry> source = script == KanaScript.HIRAGANA ? HIRAGANA : KATAKANA;
        List<KanaEntry> selected = new ArrayList<>();
        for (KanaEntry entry : source) {
            if ("Cơ bản".equals(entry.getSection()) != advancedOnly) selected.add(entry);
        }
        return Collections.unmodifiableList(selected);
    }

    @Override
    public List<VocabularyItem> getCompoundVocabulary(String languageCode) {
        if (!"ja".equals(findLanguage(languageCode).getCode())) return Collections.emptyList();
        return Collections.unmodifiableList(Arrays.asList(
                new VocabularyItem("日本語", "にほんご · nihongo", "tiếng Nhật"),
                new VocabularyItem("学校", "がっこう · gakkou", "trường học"),
                new VocabularyItem("学生", "がくせい · gakusei", "học sinh, sinh viên"),
                new VocabularyItem("先生", "せんせい · sensei", "giáo viên"),
                new VocabularyItem("電車", "でんしゃ · densha", "tàu điện"),
                new VocabularyItem("食べ物", "たべもの · tabemono", "đồ ăn"),
                new VocabularyItem("飲み物", "のみもの · nomimono", "đồ uống"),
                new VocabularyItem("友達", "ともだち · tomodachi", "bạn bè"),
                new VocabularyItem("火山", "かざん · kazan", "núi lửa"),
                new VocabularyItem("毎日", "まいにち · mainichi", "mỗi ngày")
        ));
    }

    @Override
    public int getCompletedCount(String languageCode) {
        int count = 0;
        for (String id : completedUnits) {
            if (id.endsWith("-" + languageCode)) count++;
        }
        return count;
    }

    @Override
    public boolean isStudyUnitCompleted(String languageCode, String unitId) {
        return completedUnits.contains(unitId);
    }

    @Override
    public boolean isStudyUnitUnlocked(String languageCode, String unitId) {
        if (!"ja".equals(findLanguage(languageCode).getCode())) return true;
        for (StudyUnit unit : getStudyUnits(languageCode)) {
            if (unit.getId().equals(unitId)) return true;
            if (!isStudyUnitCompleted(languageCode, unit.getId())) return false;
        }
        return false;
    }

    @Override
    public void markUnitCompleted(String languageCode, String unitId) {
        if (!"ja".equals(findLanguage(languageCode).getCode())
                || isStudyUnitUnlocked(languageCode, unitId)) {
            completedUnits.add(unitId);
        }
    }

    private static List<KanaEntry> createKanaTable(KanaScript script) {
        boolean hiragana = script == KanaScript.HIRAGANA;
        List<KanaEntry> entries = new ArrayList<>();
        addRow(entries, "Cơ bản", "a", hiragana, new String[]{"あ", "い", "う", "え", "お"}, new String[]{"a", "i", "u", "e", "o"});
        addRow(entries, "Cơ bản", "k", hiragana, new String[]{"か", "き", "く", "け", "こ"}, new String[]{"ka", "ki", "ku", "ke", "ko"});
        addRow(entries, "Cơ bản", "s", hiragana, new String[]{"さ", "し", "す", "せ", "そ"}, new String[]{"sa", "shi", "su", "se", "so"});
        addRow(entries, "Cơ bản", "t", hiragana, new String[]{"た", "ち", "つ", "て", "と"}, new String[]{"ta", "chi", "tsu", "te", "to"});
        addRow(entries, "Cơ bản", "n", hiragana, new String[]{"な", "に", "ぬ", "ね", "の"}, new String[]{"na", "ni", "nu", "ne", "no"});
        addRow(entries, "Cơ bản", "h", hiragana, new String[]{"は", "ひ", "ふ", "へ", "ほ"}, new String[]{"ha", "hi", "fu", "he", "ho"});
        addRow(entries, "Cơ bản", "m", hiragana, new String[]{"ま", "み", "む", "め", "も"}, new String[]{"ma", "mi", "mu", "me", "mo"});
        addRow(entries, "Cơ bản", "y", hiragana, new String[]{"や", "", "ゆ", "", "よ"}, new String[]{"ya", "", "yu", "", "yo"});
        addRow(entries, "Cơ bản", "r", hiragana, new String[]{"ら", "り", "る", "れ", "ろ"}, new String[]{"ra", "ri", "ru", "re", "ro"});
        addRow(entries, "Cơ bản", "w", hiragana, new String[]{"わ", "", "", "", "を"}, new String[]{"wa", "", "", "", "wo"});
        addRow(entries, "Cơ bản", "n-final", hiragana, new String[]{"ん"}, new String[]{"n"});

        String voicedSection = "Âm đục";
        addSoundRow(entries, voicedSection, "g", hiragana, "がぎぐげご", new String[]{"ga", "gi", "gu", "ge", "go"});
        addSoundRow(entries, voicedSection, "z", hiragana, "ざじずぜぞ", new String[]{"za", "ji", "zu", "ze", "zo"});
        addSoundRow(entries, voicedSection, "d", hiragana, "だぢづでど", new String[]{"da", "ji", "zu", "de", "do"});
        addSoundRow(entries, voicedSection, "b", hiragana, "ばびぶべぼ", new String[]{"ba", "bi", "bu", "be", "bo"});
        addSoundRow(entries, "Âm bán đục", "p", hiragana, "ぱぴぷぺぽ", new String[]{"pa", "pi", "pu", "pe", "po"});
        if (!hiragana) addSoundRow(entries, voicedSection, "v", false, "ヴ", new String[]{"vu"});

        String[] comboHeads = hiragana
                ? new String[]{"き", "し", "ち", "に", "ひ", "み", "り", "ぎ", "じ", "び", "ぴ"}
                : new String[]{"キ", "シ", "チ", "ニ", "ヒ", "ミ", "リ", "ギ", "ジ", "ビ", "ピ"};
        String[] comboRoman = {"k", "sh", "ch", "n", "h", "m", "r", "g", "j", "b", "p"};
        String[] smallY = hiragana ? new String[]{"ゃ", "ゅ", "ょ"} : new String[]{"ャ", "ュ", "ョ"};
        String[] yRoman = {"ya", "yu", "yo"};
        for (int i = 0; i < comboHeads.length; i++) {
            for (int j = 0; j < smallY.length; j++) {
                entries.add(new KanaEntry("Âm ghép", "combo-" + i, j,
                        comboHeads[i] + smallY[j], comboRoman[i] + yRoman[j]));
            }
        }
        return Collections.unmodifiableList(entries);
    }

    private static void addRow(List<KanaEntry> entries, String section, String row, boolean hiragana,
                               String[] hiraganaChars, String[] romaji) {
        String[] katakanaChars = {"ア", "イ", "ウ", "エ", "オ"};
        if ("k".equals(row)) katakanaChars = new String[]{"カ", "キ", "ク", "ケ", "コ"};
        else if ("s".equals(row)) katakanaChars = new String[]{"サ", "シ", "ス", "セ", "ソ"};
        else if ("t".equals(row)) katakanaChars = new String[]{"タ", "チ", "ツ", "テ", "ト"};
        else if ("n".equals(row)) katakanaChars = new String[]{"ナ", "ニ", "ヌ", "ネ", "ノ"};
        else if ("h".equals(row)) katakanaChars = new String[]{"ハ", "ヒ", "フ", "ヘ", "ホ"};
        else if ("m".equals(row)) katakanaChars = new String[]{"マ", "ミ", "ム", "メ", "モ"};
        else if ("y".equals(row)) katakanaChars = new String[]{"ヤ", "", "ユ", "", "ヨ"};
        else if ("r".equals(row)) katakanaChars = new String[]{"ラ", "リ", "ル", "レ", "ロ"};
        else if ("w".equals(row)) katakanaChars = new String[]{"ワ", "", "", "", "ヲ"};
        else if ("n-final".equals(row)) katakanaChars = new String[]{"ン"};
        String[] chars = hiragana ? hiraganaChars : katakanaChars;
        for (int column = 0; column < chars.length; column++) {
            if (!chars[column].isEmpty()) entries.add(new KanaEntry(section, row, column, chars[column], romaji[column]));
        }
    }

    private static void addSoundRow(List<KanaEntry> entries, String section, String row, boolean hiragana,
                                    String hiraganaChars, String[] romaji) {
        String katakanaChars;
        switch (row) {
            case "g": katakanaChars = "ガギグゲゴ"; break;
            case "z": katakanaChars = "ザジズゼゾ"; break;
            case "d": katakanaChars = "ダヂヅデド"; break;
            case "b": katakanaChars = "バビブベボ"; break;
            case "p": katakanaChars = "パピプペポ"; break;
            default: katakanaChars = hiraganaChars; break;
        }
        String chars = hiragana ? hiraganaChars : katakanaChars;
        for (int column = 0; column < chars.length(); column++) {
            entries.add(new KanaEntry(section, row, column,
                    String.valueOf(chars.charAt(column)), romaji[column]));
        }
    }

    private LanguageOption findLanguage(String languageCode) {
        for (LanguageOption language : languages) {
            if (language.getCode().equals(languageCode)) return language;
        }
        return languages.get(0);
    }
}
