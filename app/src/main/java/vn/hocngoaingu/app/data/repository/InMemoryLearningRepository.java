package vn.hocngoaingu.app.data.repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import vn.hocngoaingu.app.data.model.LanguageOption;
import vn.hocngoaingu.app.data.model.EnglishLearningCatalog;
import vn.hocngoaingu.app.data.model.KanaEntry;
import vn.hocngoaingu.app.data.model.KanaScript;
import vn.hocngoaingu.app.data.model.StudyMode;
import vn.hocngoaingu.app.data.model.StudyUnit;
import vn.hocngoaingu.app.data.model.VocabularyItem;

public final class InMemoryLearningRepository implements LearningRepository {
    private static final List<KanaEntry> HIRAGANA = createKanaTable(KanaScript.HIRAGANA);
    private static final List<KanaEntry> KATAKANA = createKanaTable(KanaScript.KATAKANA);
    private final EnglishLearningCatalog englishLearningCatalog = createEnglishLearningCatalog();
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
    public EnglishLearningCatalog getEnglishLearningCatalog() {
        return englishLearningCatalog;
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

    private static EnglishLearningCatalog createEnglishLearningCatalog() {
        List<EnglishLearningCatalog.ConversationTopic> conversations = Arrays.asList(
                new EnglishLearningCatalog.ConversationTopic("first-meeting",
                        "Gặp gỡ lần đầu", "Làm quen trong lớp học tiếng Anh", "greeting",
                        Arrays.asList(
                                line("Alex", "Hi, is this seat taken?", "Chào bạn, chỗ này có ai ngồi chưa?"),
                                line("Mia", "No, go ahead.", "Chưa, bạn cứ ngồi đi."),
                                line("Alex", "Thanks. I'm Alex.", "Cảm ơn nhé. Mình là Alex."),
                                line("Mia", "Nice to meet you, Alex. I'm Mia.", "Rất vui được gặp bạn, Alex. Mình là Mia."),
                                line("Alex", "Are you new to the class?", "Bạn mới tham gia lớp này à?"),
                                line("Mia", "Yes, I started today.", "Ừ, hôm nay là buổi đầu tiên của mình."),
                                line("Alex", "What brings you here?", "Điều gì đưa bạn đến lớp học này vậy?"),
                                line("Mia", "I want to feel more confident speaking English.", "Mình muốn tự tin hơn khi nói tiếng Anh."),
                                line("Alex", "You're in the right place. Everyone is friendly.", "Bạn đến đúng chỗ rồi. Mọi người đều thân thiện."),
                                line("Mia", "That's good to hear. Do you come here often?", "Nghe vậy mừng quá. Bạn thường đến đây không?"),
                                line("Alex", "Every Tuesday and Thursday after work.", "Thứ Ba và thứ Năm nào mình cũng đến sau giờ làm."),
                                line("Mia", "Great. Maybe we can practice together sometime.", "Hay quá. Hôm nào chúng ta có thể cùng luyện tập nhé.")
                        )),
                new EnglishLearningCatalog.ConversationTopic("at-the-cafe",
                        "Gọi đồ ở quán cà phê", "Gọi món lịch sự và hỏi thêm về đồ uống", "cafe",
                        Arrays.asList(
                                line("Barista", "Hi there! What can I get for you?", "Xin chào! Tôi có thể giúp bạn gọi món gì?"),
                                line("Customer", "Could I have a medium latte, please?", "Cho tôi một ly latte cỡ vừa nhé."),
                                line("Barista", "Sure. Would you like it hot or iced?", "Được ạ. Bạn muốn uống nóng hay lạnh?"),
                                line("Customer", "Iced, please. It's pretty warm today.", "Cho tôi loại lạnh nhé. Hôm nay khá nóng."),
                                line("Barista", "Would you like any syrup in that?", "Bạn có muốn thêm si-rô không?"),
                                line("Customer", "Just a little vanilla, please.", "Cho tôi một chút vani thôi nhé."),
                                line("Barista", "No problem. Anything to eat?", "Không vấn đề gì. Bạn có muốn ăn gì không?"),
                                line("Customer", "What do you recommend?", "Bạn gợi ý món nào vậy?"),
                                line("Barista", "The blueberry muffin is really popular.", "Bánh muffin việt quất được nhiều người chọn lắm."),
                                line("Customer", "That sounds good. I'll take one.", "Nghe hấp dẫn đấy. Cho tôi một cái."),
                                line("Barista", "Your total is six dollars and fifty cents.", "Tổng cộng là sáu đô la năm mươi xu."),
                                line("Customer", "Here you go. Thanks!", "Của bạn đây. Cảm ơn nhé!")
                        )),
                new EnglishLearningCatalog.ConversationTopic("asking-directions",
                        "Hỏi đường", "Hỏi đường đến ga tàu và xác nhận lộ trình", "directions",
                        Arrays.asList(
                                line("Tourist", "Excuse me, could you help me?", "Xin lỗi, bạn có thể giúp tôi được không?"),
                                line("Local", "Of course. Where are you trying to go?", "Tất nhiên rồi. Bạn đang muốn đến đâu?"),
                                line("Tourist", "I'm looking for the central train station.", "Tôi đang tìm ga tàu trung tâm."),
                                line("Local", "It's about a ten-minute walk from here.", "Từ đây đi bộ khoảng mười phút."),
                                line("Tourist", "Should I go straight down this street?", "Tôi đi thẳng con phố này phải không?"),
                                line("Local", "Yes. Go straight until you reach the traffic lights.", "Đúng vậy. Đi thẳng đến khi gặp đèn giao thông."),
                                line("Tourist", "Then do I turn left?", "Sau đó tôi rẽ trái à?"),
                                line("Local", "Exactly. The station will be on your right.", "Đúng rồi. Nhà ga sẽ ở bên phải bạn."),
                                line("Tourist", "Is it easy to spot?", "Có dễ nhận ra không?"),
                                line("Local", "Yes, it has a big glass entrance.", "Có, ga có lối vào bằng kính rất lớn."),
                                line("Tourist", "Thanks for your help!", "Cảm ơn bạn đã giúp đỡ!"),
                                line("Local", "You're welcome. Have a safe trip!", "Không có gì. Chúc bạn đi đường an toàn!")
                        )),
                new EnglishLearningCatalog.ConversationTopic("clothes-shopping",
                        "Mua sắm quần áo", "Hỏi kích cỡ, thử đồ và thanh toán", "shopping",
                        Arrays.asList(
                                line("Customer", "Hi, I'm looking for a blue shirt.", "Xin chào, tôi đang tìm một chiếc áo sơ mi màu xanh."),
                                line("Assistant", "Sure. Do you have a style in mind?", "Được ạ. Bạn muốn kiểu dáng nào?"),
                                line("Customer", "Something simple for work.", "Một kiểu đơn giản để mặc đi làm."),
                                line("Assistant", "How about this one? It's one of our best sellers.", "Chiếc này thì sao ạ? Đây là một trong những mẫu bán chạy nhất."),
                                line("Customer", "I like it. Do you have it in a medium?", "Tôi thích chiếc này. Có cỡ vừa không?"),
                                line("Assistant", "Let me check. Yes, here's a medium.", "Để tôi kiểm tra. Có ạ, đây là cỡ vừa."),
                                line("Customer", "Can I try it on?", "Tôi có thể mặc thử không?"),
                                line("Assistant", "Of course. The fitting rooms are right over there.", "Tất nhiên. Phòng thử đồ ở ngay đằng kia."),
                                line("Customer", "It fits well. How much is it?", "Áo vừa vặn lắm. Giá bao nhiêu vậy?"),
                                line("Assistant", "It's thirty dollars, and it's twenty percent off today.", "Áo giá ba mươi đô, hôm nay được giảm hai mươi phần trăm."),
                                line("Customer", "Great, I'll take it.", "Tuyệt, tôi lấy chiếc này."),
                                line("Assistant", "Would you like a bag with that?", "Bạn có cần túi đựng không ạ?")
                        ))
        );
        List<EnglishLearningCatalog.VideoResource> videos = Arrays.asList(
                new EnglishLearningCatalog.VideoResource("Tiếng Anh giao tiếp ở quán cà phê",
                        "Hội thoại gọi đồ uống, phù hợp luyện nghe cơ bản",
                        "beginner English conversation at a coffee shop with subtitles"),
                new EnglishLearningCatalog.VideoResource("Tiếng Anh giao tiếp khi đi du lịch",
                        "Hỏi đường, sân bay và các tình huống thường gặp",
                        "English travel conversation asking for directions subtitles"),
                new EnglishLearningCatalog.VideoResource("Tiếng Anh giao tiếp khi mua sắm",
                        "Luyện nghe hội thoại về giá cả và chọn kích cỡ",
                        "English shopping conversation asking price size subtitles"),
                new EnglishLearningCatalog.VideoResource("Hội thoại tiếng Anh hàng ngày",
                        "Các mẫu hội thoại ngắn cho người mới bắt đầu",
                        "daily English conversation for beginners with subtitles")
        );
        List<EnglishLearningCatalog.Song> songs = Arrays.asList(
                new EnglishLearningCatalog.Song("Twinkle, Twinkle, Little Star",
                        "Bài hát thiếu nhi truyền thống, lời bài hát thuộc phạm vi công cộng",
                        "Twinkle Twinkle Little Star lyrics subtitles song",
                        Arrays.asList(
                                lyric("Twinkle, twinkle, little star,", "Lấp lánh, lấp lánh, ngôi sao nhỏ,"),
                                lyric("How I wonder what you are!", "Tôi tự hỏi bạn là gì!"),
                                lyric("Up above the world so high,", "Ở trên cao phía trên thế gian,"),
                                lyric("Like a diamond in the sky.", "Tựa như viên kim cương trên bầu trời."),
                                lyric("Twinkle, twinkle, little star,", "Lấp lánh, lấp lánh, ngôi sao nhỏ,"),
                                lyric("How I wonder what you are!", "Tôi tự hỏi bạn là gì!")
                        )),
                new EnglishLearningCatalog.Song("Row, Row, Row Your Boat",
                        "Bài hát dân gian thiếu nhi truyền thống, lời bài hát thuộc phạm vi công cộng",
                        "Row Row Row Your Boat lyrics subtitles song",
                        Arrays.asList(
                                lyric("Row, row, row your boat,", "Chèo, chèo, chèo thuyền của bạn,"),
                                lyric("Gently down the stream.", "Nhẹ nhàng xuôi theo dòng suối."),
                                lyric("Merrily, merrily, merrily, merrily,", "Vui vẻ, vui vẻ, vui vẻ, vui vẻ,"),
                                lyric("Life is but a dream.", "Cuộc đời tựa như một giấc mơ.")
                        ))
        );
        return new EnglishLearningCatalog(conversations, videos, songs);
    }

    private static EnglishLearningCatalog.DialogueLine line(
            String speaker, String english, String translation) {
        return new EnglishLearningCatalog.DialogueLine(speaker, english, translation);
    }

    private static EnglishLearningCatalog.SongLine lyric(
            String english, String translation) {
        return new EnglishLearningCatalog.SongLine(english, translation);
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
