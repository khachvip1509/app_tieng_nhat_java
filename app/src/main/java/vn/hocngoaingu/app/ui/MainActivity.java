package vn.hocngoaingu.app.ui;

import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import vn.hocngoaingu.app.R;
import vn.hocngoaingu.app.data.model.EnglishLearningCatalog;
import vn.hocngoaingu.app.data.model.LanguageOption;
import vn.hocngoaingu.app.data.model.KanaEntry;
import vn.hocngoaingu.app.data.model.KanaScript;
import vn.hocngoaingu.app.data.model.StudyMode;
import vn.hocngoaingu.app.data.model.StudyUnit;
import vn.hocngoaingu.app.data.model.VocabularyItem;
import vn.hocngoaingu.app.data.repository.InMemoryLearningRepository;
import vn.hocngoaingu.app.data.repository.SharedPreferencesLearningRepository;

public final class MainActivity extends AppCompatActivity {
    private static final int COLOR_PRIMARY = Color.rgb(98, 87, 201);
    private static final int COLOR_TEXT = Color.rgb(32, 33, 42);
    private static final int COLOR_MUTED = Color.rgb(110, 112, 128);
    private static final int COLOR_BG = Color.rgb(247, 247, 251);
    private static final int PHASE_KANA_QUIZ_QUESTION_COUNT = 10;
    private static final int PHASE_KANA_QUIZ_PASSING_SCORE = 8;

    private enum Screen {
        HOME, LEARN, REVIEW, PROFILE, MODE, TOPICS, ENGLISH_DIALOGUES,
        ENGLISH_DIALOGUE, ENGLISH_VIDEOS, ENGLISH_SONGS, ENGLISH_SONG, EXAM, SETTINGS
    }

    private LearningViewModel viewModel;
    private LinearLayout pageContent;
    private TextView toolbarTitle;
    private BottomNavigationView bottomNavigation;
    private Screen currentScreen = Screen.HOME;
    private StudyMode selectedMode = StudyMode.VOCABULARY;
    private String selectedStudyUnitId = "";
    private boolean kanaReviewMode;
    private boolean kanaAnswerVisible;
    private int kanaReviewIndex;
    private boolean kanaQuizMode;
    private boolean kanaQuizAnswered;
    private int kanaQuizQuestionIndex;
    private int kanaQuizCorrectCount;
    private String selectedKanaQuizAnswer = "";
    private boolean phaseKanaQuizMode;
    private boolean phaseKanaQuizAnswered;
    private int phaseKanaQuizQuestionIndex;
    private int phaseKanaQuizCorrectCount;
    private String selectedPhaseKanaQuizAnswer = "";
    private String phaseKanaQuizUnitId = "";
    private List<KanaEntry> phaseKanaQuizEntries = new ArrayList<>();
    private int writingKanaIndex;
    private int examQuestionIndex;
    private int examScore;
    private int examQuestionCount;
    private KanaStrokeCatalog kanaStrokeCatalog;
    private boolean kanaStrokeCatalogLoadAttempted;
    private TextToSpeech japaneseTextToSpeech;
    private boolean japaneseVoiceReady;
    private boolean japaneseVoiceUnavailable;
    private TextToSpeech englishTextToSpeech;
    private boolean englishVoiceReady;
    private boolean englishVoiceUnavailable;
    private EnglishLearningCatalog.ConversationTopic selectedEnglishConversation;
    private EnglishLearningCatalog.Song selectedEnglishSong;
    private List<MaterialCardView> activeEnglishLineCards = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        viewModel = new ViewModelProvider(
                this,
                new LearningViewModelFactory(new SharedPreferencesLearningRepository(
                        getApplicationContext(), new InMemoryLearningRepository()))
        ).get(LearningViewModel.class);

        initializeJapaneseSpeech();
        initializeEnglishSpeech();
        buildShell();
        viewModel.getLanguageCode().observe(this, code -> render());
        viewModel.getCompletedCount().observe(this, count -> {
            if (currentScreen == Screen.HOME || currentScreen == Screen.LEARN
                    || currentScreen == Screen.REVIEW || currentScreen == Screen.PROFILE) {
                render();
            }
        });
    }

    private void buildShell() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(
                    view.getPaddingLeft(),
                    systemBars.top,
                    view.getPaddingRight(),
                    systemBars.bottom);
            return insets;
        });

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(20), dp(10), dp(14), dp(8));
        toolbarTitle = new TextView(this);
        toolbarTitle.setTextColor(COLOR_TEXT);
        toolbarTitle.setTextSize(22);
        toolbarTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        toolbar.addView(toolbarTitle, new LinearLayout.LayoutParams(0, dp(48), 1f));

        ImageButton menuButton = new ImageButton(this);
        menuButton.setImageResource(R.drawable.ic_more);
        menuButton.setBackground(null);
        menuButton.setContentDescription("Mở menu");
        toolbar.addView(menuButton, new LinearLayout.LayoutParams(dp(44), dp(44)));
        menuButton.setOnClickListener(this::showMenu);
        root.addView(toolbar);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setClipToPadding(false);
        scrollView.setFillViewport(false);
        pageContent = new LinearLayout(this);
        pageContent.setOrientation(LinearLayout.VERTICAL);
        pageContent.setPadding(dp(20), dp(8), dp(20), dp(24));
        scrollView.addView(pageContent);
        root.addView(scrollView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        bottomNavigation = new BottomNavigationView(this);
        bottomNavigation.setLabelVisibilityMode(BottomNavigationView.LABEL_VISIBILITY_LABELED);
        bottomNavigation.setBackgroundColor(Color.WHITE);
        bottomNavigation.getMenu().add(0, 1, 0, "Trang chủ").setIcon(R.drawable.ic_home);
        bottomNavigation.getMenu().add(0, 2, 1, "Học tập").setIcon(R.drawable.ic_book);
        bottomNavigation.getMenu().add(0, 3, 2, "Ôn tập").setIcon(R.drawable.ic_history);
        bottomNavigation.getMenu().add(0, 4, 3, "Cá nhân").setIcon(R.drawable.ic_person);
        bottomNavigation.setOnItemSelectedListener(item -> {
            if (item.getItemId() == 1) navigate(Screen.HOME);
            else if (item.getItemId() == 2) navigate(Screen.LEARN);
            else if (item.getItemId() == 3) navigate(Screen.REVIEW);
            else if (item.getItemId() == 4) navigate(Screen.PROFILE);
            return true;
        });
        root.addView(bottomNavigation);

        setContentView(root);
    }

    private void showMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add("Chủ đề học");
        menu.getMenu().add("Bài thi");
        menu.getMenu().add("Cài đặt");
        menu.setOnMenuItemClickListener(item -> {
            String title = item.getTitle().toString();
            if ("Chủ đề học".equals(title) && "ja".equals(currentLanguageCode())) {
                openStudyUnit(findStudyUnit("topic-ja"));
            } else if ("Bài thi".equals(title) && "ja".equals(currentLanguageCode())) {
                openStudyUnit(findStudyUnit("exam-ja"));
            } else if ("Chủ đề học".equals(title)) navigate(Screen.TOPICS);
            else if ("Bài thi".equals(title)) startExam();
            else navigate(Screen.SETTINGS);
            return true;
        });
        menu.show();
    }

    private void navigate(Screen screen) {
        if (currentScreen == Screen.ENGLISH_DIALOGUE && screen != Screen.ENGLISH_DIALOGUE
                && englishTextToSpeech != null) {
            englishTextToSpeech.stop();
        }
        currentScreen = screen;
        if (screen == Screen.EXAM) {
            examQuestionIndex = 0;
            examScore = 0;
        }
        render();
    }

    private void render() {
        if (pageContent == null) return;
        pageContent.removeAllViews();
        toolbarTitle.setText(titleFor(currentScreen));
        if (currentScreen == Screen.HOME) renderHome();
        else if (currentScreen == Screen.LEARN) renderLearn();
        else if (currentScreen == Screen.REVIEW) renderReview();
        else if (currentScreen == Screen.PROFILE) renderProfile();
        else if (currentScreen == Screen.MODE) renderMode();
        else if (currentScreen == Screen.TOPICS) renderTopics();
        else if (currentScreen == Screen.ENGLISH_DIALOGUES) renderEnglishDialogues();
        else if (currentScreen == Screen.ENGLISH_DIALOGUE) renderEnglishDialogue();
        else if (currentScreen == Screen.ENGLISH_VIDEOS) renderEnglishVideos();
        else if (currentScreen == Screen.ENGLISH_SONGS) renderEnglishSongs();
        else if (currentScreen == Screen.ENGLISH_SONG) renderEnglishSong();
        else if (currentScreen == Screen.EXAM) renderExam();
        else renderSettings();

        pageContent.setAlpha(0f);
        pageContent.setTranslationY(dp(8));
        pageContent.animate().alpha(1f).translationY(0f).setDuration(220).start();
        updateBottomSelection();
    }

    private String titleFor(Screen screen) {
        switch (screen) {
            case HOME: return "Kotoba";
            case LEARN: return "Lộ trình học";
            case REVIEW: return "Ôn tập";
            case PROFILE: return "Cá nhân";
            case MODE: return selectedMode.getTitle();
            case TOPICS: return "Chủ đề";
            case ENGLISH_DIALOGUES: return "Hội thoại";
            case ENGLISH_DIALOGUE: return "Luyện hội thoại";
            case ENGLISH_VIDEOS: return "Video YouTube";
            case ENGLISH_SONGS: return "Bài hát tiếng Anh";
            case ENGLISH_SONG: return "Lời bài hát";
            case EXAM: return "Bài kiểm tra";
            default: return "Cài đặt";
        }
    }

    private void updateBottomSelection() {
        if (bottomNavigation == null) return;
        int selected = currentScreen == Screen.HOME ? 1
                : currentScreen == Screen.REVIEW ? 3
                : currentScreen == Screen.PROFILE || currentScreen == Screen.SETTINGS ? 4 : 2;
        bottomNavigation.getMenu().findItem(selected).setChecked(true);
    }

    private void renderHome() {
        addText("Chào bạn 👋", 15, COLOR_MUTED, false, 0, 2);
        addText("Hôm nay mình học gì nhỉ?", 25, COLOR_TEXT, true, 0, 14);
        renderLanguageSelector();
        renderHero();

        addSectionTitle("Tiếp tục hành trình", "Xem tất cả", () -> navigate(Screen.LEARN));
        if ("ja".equals(currentLanguageCode())) {
            renderJapaneseRoadmap();
        } else {
            List<StudyUnit> units = currentUnits();
            for (StudyUnit unit : units) {
                addModeCard(unit.getMode(), unit.getSubtitle(), () -> openStudyUnit(unit));
            }
        }
    }

    private void renderLanguageSelector() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(4), 0, dp(14));
        String current = currentLanguageCode();
        for (LanguageOption language : viewModel.getLanguages()) {
            boolean selected = language.getCode().equals(current);
            MaterialButton chip = new MaterialButton(this, null,
                    selected ? com.google.android.material.R.attr.materialButtonOutlinedStyle
                            : com.google.android.material.R.attr.materialButtonOutlinedStyle);
            chip.setText(getString(R.string.language_selector,
                    language.getFlag(), language.getNativeName()));
            chip.setTextSize(13);
            chip.setCornerRadius(dp(18));
            chip.setStrokeColor(android.content.res.ColorStateList.valueOf(
                    selected ? COLOR_PRIMARY : 0xFFD8D5F2));
            chip.setTextColor(selected ? COLOR_PRIMARY : COLOR_MUTED);
            chip.setMinHeight(dp(40));
            chip.setInsetTop(0);
            chip.setInsetBottom(0);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, dp(42));
            params.rightMargin = dp(8);
            row.addView(chip, params);
            chip.setOnClickListener(v -> viewModel.selectLanguage(language.getCode()));
        }
        pageContent.addView(row);
    }

    private void renderHero() {
        MaterialCardView card = card(COLOR_PRIMARY);
        LinearLayout content = vertical(dp(20), dp(18), dp(20), dp(18));
        TextView eyebrow = text("MỤC TIÊU HÔM NAY", 12, 0xFFDCD8FF, true);
        content.addView(eyebrow);
        TextView heading = text("Mỗi ngày một chút,\ntự tin hơn mỗi ngày.", 21, Color.WHITE, true);
        LinearLayout.LayoutParams headingParams = wrap();
        headingParams.topMargin = dp(8);
        content.addView(heading, headingParams);

        LinearLayout progressRow = new LinearLayout(this);
        progressRow.setGravity(Gravity.CENTER_VERTICAL);
        progressRow.setPadding(0, dp(14), 0, 0);
        TextView completed = text(getResources().getQuantityString(R.plurals.completed_count,
                valueOrZero(viewModel.getCompletedCount().getValue()),
                valueOrZero(viewModel.getCompletedCount().getValue())), 13, Color.WHITE, false);
        progressRow.addView(completed, new LinearLayout.LayoutParams(0, dp(32), 1f));
        MaterialButton go = new MaterialButton(this);
        go.setText(R.string.home_learn_now);
        go.setTextColor(COLOR_PRIMARY);
        go.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
        go.setCornerRadius(dp(18));
        go.setMinHeight(dp(40));
        go.setInsetTop(0);
        go.setInsetBottom(0);
        progressRow.addView(go);
        go.setOnClickListener(v -> {
            if ("ja".equals(currentLanguageCode())) openNextLesson();
            else openMode(StudyMode.VOCABULARY);
        });
        content.addView(progressRow);
        card.addView(content);
        addCard(card, 0, 8);
    }

    private void renderLearn() {
        renderLanguageSelector();
        if ("ja".equals(currentLanguageCode())) {
            addText("Học theo đúng thứ tự; hoàn thành mỗi bài để mở bài tiếp theo.", 15, COLOR_MUTED, false, 0, 8);
            renderJapaneseRoadmap();
            return;
        }
        addText("Chọn cách bạn muốn học hôm nay.", 15, COLOR_MUTED, false, 0, 16);
        for (StudyMode mode : StudyMode.values()) {
            if (mode == StudyMode.KANA || mode == StudyMode.COMPOUND_VOCABULARY) continue;
            addModeCard(mode, mode.getDescription(), () -> openMode(mode));
        }
    }

    private void renderJapaneseRoadmap() {
        List<StudyUnit> units = currentUnits();
        int completed = 0;
        for (StudyUnit unit : units) {
            boolean done = viewModel.isStudyUnitCompleted(unit.getId());
            boolean unlocked = viewModel.isStudyUnitUnlocked(unit.getId());
            if (done) completed++;
            String state = done ? "✓  Đã hoàn thành"
                    : unlocked ? "▶  Bài tiếp theo · chạm để học"
                    : "🔒  Hoàn thành bài trước để mở";
            addSimpleCard(done ? "✓" : unlocked ? unit.getMode().getSymbol() : "🔒",
                    unit.getTitle(), unit.getSubtitle() + "\n" + state,
                    () -> openStudyUnit(unit));
        }
        if (!units.isEmpty()) {
            addText(completed + " / " + units.size() + " chặng đã hoàn thành",
                    13, COLOR_MUTED, false, 4, 12);
        }
    }

    private void renderReview() {
        addText("Ôn đúng lúc giúp bạn ghi nhớ lâu hơn.", 15, COLOR_MUTED, false, 0, 16);
        if ("ja".equals(currentLanguageCode())) {
            addSectionTitle("Ôn bảng chữ kana", null, null);
            addSimpleCard("あ", "Ôn Hiragana", "Luyện nhận diện và cách đọc", () -> openKanaReview(KanaScript.HIRAGANA));
            addSimpleCard("ア", "Ôn Katakana", "Luyện nhận diện và cách đọc", () -> openKanaReview(KanaScript.KATAKANA));
            addSimpleCard("✓", "Ôn tập chọn đáp án đúng",
                    "Luyện nhận diện kana qua 10 câu trắc nghiệm", () -> openMode(StudyMode.REVIEW));
        }
        addStatCard("Từ đã ghi nhớ", String.valueOf(Math.max(12, valueOrZero(viewModel.getCompletedCount().getValue()) * 8)), "Tăng dần qua mỗi buổi học", "✦");
        addStatCard("Bài học hoàn thành", String.valueOf(valueOrZero(viewModel.getCompletedCount().getValue())), "Tiến độ trong ngôn ngữ đang học", "✓");
        addSectionTitle("Đến giờ ôn tập", null, null);
        addModeCard(StudyMode.REVIEW, "5 từ đang chờ bạn ôn lại", () -> openMode(StudyMode.REVIEW));
        MaterialButton reviewButton = primaryButton("Bắt đầu ôn tập");
        pageContent.addView(reviewButton, fullWidth(52, 4, 12));
        reviewButton.setOnClickListener(v -> openMode(StudyMode.REVIEW));
    }

    private void renderProfile() {
        MaterialCardView profile = card(Color.WHITE);
        LinearLayout content = vertical(dp(18), dp(18), dp(18), dp(18));
        TextView avatar = text("🌱", 38, COLOR_PRIMARY, true);
        avatar.setGravity(Gravity.CENTER);
        content.addView(avatar, new LinearLayout.LayoutParams(dp(64), dp(64)));
        TextView name = text("Người học chăm chỉ", 20, COLOR_TEXT, true);
        content.addView(name);
        content.addView(text("Bắt đầu hành trình ngoại ngữ của bạn", 14, COLOR_MUTED, false));
        profile.addView(content);
        addCard(profile, 0, 16);
        addSectionTitle("Thống kê học tập", null, null);
        addStatCard("Chuỗi ngày học", "3 ngày", "Duy trì thói quen mỗi ngày", "🔥");
        addStatCard("Bài đã hoàn thành", String.valueOf(valueOrZero(viewModel.getCompletedCount().getValue())), "Trên ngôn ngữ đang học", "📚");
        MaterialButton settings = outlinedButton("Cài đặt ứng dụng");
        pageContent.addView(settings, fullWidth(50, 8, 0));
        settings.setOnClickListener(v -> navigate(Screen.SETTINGS));
    }

    private void renderMode() {
        addText(selectedMode.getDescription(), 15, COLOR_MUTED, false, 0, 16);
        if (phaseKanaQuizMode) renderPhaseKanaQuiz();
        else if (selectedMode == StudyMode.KANA) renderKanaLesson();
        else if (selectedMode == StudyMode.COMPOUND_VOCABULARY) renderCompoundVocabulary();
        else if (selectedMode == StudyMode.VOCABULARY) renderVocabulary();
        else if (selectedMode == StudyMode.WRITING) renderWriting();
        else if (selectedMode == StudyMode.TOPICS) renderTopics();
        else if (selectedMode == StudyMode.REVIEW) renderReviewMode();
        else startExam();
    }

    private void renderKanaLesson() {
        KanaScript script = selectedKanaScript();
        boolean advancedOnly = selectedStudyUnitId.contains("-sounds-");
        boolean dedicatedReview = selectedStudyUnitId.startsWith("kana-review-");
        addText(script.getNativeName() + "  ·  " + script.getName(), 18, COLOR_TEXT, true, 0, 10);
        if (dedicatedReview) {
            addText("Xem lại từng nhóm chữ hoặc luyện đọc bằng thẻ ôn tập.", 14, COLOR_MUTED, false, 0, 8);
        } else {
            addText(advancedOnly
                    ? "Âm đục, âm bán đục và các âm ghép với ゃ・ゅ・ょ."
                    : "Bảng 46 chữ cơ bản theo thứ tự hàng nguyên âm.",
                    14, COLOR_MUTED, false, 0, 8);
        }
        addText(getString(R.string.kana_table_audio_hint), 13, COLOR_PRIMARY, true, 0, 8);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        MaterialButton chartTab = outlinedButton(kanaReviewMode ? "Bảng chữ" : "✓  Bảng chữ");
        MaterialButton reviewTab = outlinedButton(kanaReviewMode ? "✓  Ôn tập" : "Ôn tập");
        tabs.addView(chartTab, new LinearLayout.LayoutParams(0, dp(46), 1f));
        LinearLayout.LayoutParams reviewParams = new LinearLayout.LayoutParams(0, dp(46), 1f);
        reviewParams.leftMargin = dp(8);
        tabs.addView(reviewTab, reviewParams);
        pageContent.addView(tabs, fullWidth(46, 8, 12));
        chartTab.setOnClickListener(v -> {
            kanaReviewMode = false;
            render();
        });
        reviewTab.setOnClickListener(v -> {
            if (!kanaReviewMode) {
                kanaReviewMode = true;
                kanaReviewIndex = 0;
                kanaAnswerVisible = false;
                render();
            }
        });

        if (kanaReviewMode) {
            renderKanaFlashcard(script, advancedOnly, dedicatedReview);
        } else {
            List<KanaEntry> entries = dedicatedReview
                    ? getAllKana(script) : viewModel.getKanaTable(script, advancedOnly);
            renderKanaChart(entries);
        }

        if (!dedicatedReview) {
            addText("Đạt ít nhất 8/10 câu để mở chặng tiếp theo.",
                    13, COLOR_MUTED, false, 8, 0);
            MaterialButton check = primaryButton("Kiểm tra chặng này · 10 câu");
            pageContent.addView(check, fullWidth(52, 4, 12));
            check.setOnClickListener(v -> startPhaseKanaQuiz());
        }
    }

    private void renderKanaChart(List<KanaEntry> entries) {
        String currentSection = "";
        int index = 0;
        while (index < entries.size()) {
            KanaEntry first = entries.get(index);
            if (!currentSection.equals(first.getSection())) {
                currentSection = first.getSection();
                addSectionTitle(currentSection, null, null);
            }
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            int column = 0;
            String rowKey = first.getRow();
            String sectionKey = first.getSection();
            while (index < entries.size()) {
                KanaEntry entry = entries.get(index);
                if (!rowKey.equals(entry.getRow()) || !sectionKey.equals(entry.getSection())) break;
                while (column < entry.getColumn()) {
                    row.addView(new View(this), kanaCellParams());
                    column++;
                }
                row.addView(kanaCell(entry), kanaCellParams());
                column++;
                index++;
            }
            while (column < 5) {
                row.addView(new View(this), kanaCellParams());
                column++;
            }
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.bottomMargin = dp(7);
            pageContent.addView(row, rowParams);
        }
    }

    private View kanaCell(KanaEntry entry) {
        MaterialCardView cell = card(Color.WHITE);
        cell.setRadius(dp(12));
        LinearLayout content = vertical(0, dp(4), 0, dp(4));
        KanaGlyphView character = new KanaGlyphView(this, entry.getCharacter(), 22,
                COLOR_TEXT, true);
        content.addView(character, fullWidth(44, 0, 0));
        TextView reading = text(entry.getRomaji(), 11, COLOR_MUTED, false);
        reading.setGravity(Gravity.CENTER);
        content.addView(reading, fullWidth(24, 0, 0));
        cell.addView(content);
        cell.setClickable(true);
        cell.setFocusable(true);
        cell.setContentDescription(getString(R.string.kana_cell_content_description,
                entry.getCharacter(), entry.getRomaji()));
        cell.setOnClickListener(v -> speakKana(entry.getCharacter()));
        return cell;
    }

    private LinearLayout.LayoutParams kanaCellParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(80), 1f);
        params.leftMargin = dp(2);
        params.rightMargin = dp(2);
        return params;
    }

    private void renderKanaFlashcard(KanaScript script, boolean advancedOnly, boolean dedicatedReview) {
        List<KanaEntry> entries = dedicatedReview
                ? getAllKana(script) : viewModel.getKanaTable(script, advancedOnly);
        if (entries.isEmpty()) {
            addText("Chưa có nội dung ôn tập cho phần này.", 14, COLOR_MUTED, false, 0, 12);
            return;
        }
        kanaReviewIndex = kanaReviewIndex % entries.size();
        KanaEntry entry = entries.get(kanaReviewIndex);
        addText("THẺ " + (kanaReviewIndex + 1) + " / " + entries.size(), 12, COLOR_PRIMARY, true, 0, 10);
        MaterialCardView card = card(Color.WHITE);
        LinearLayout content = vertical(dp(16), dp(24), dp(16), dp(24));
        KanaGlyphView character = new KanaGlyphView(this, entry.getCharacter(), 76,
                COLOR_TEXT, true);
        character.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        character.setClickable(true);
        character.setFocusable(true);
        character.setContentDescription(getString(R.string.kana_audio_hint, entry.getCharacter()));
        character.setOnClickListener(v -> speakKana(entry.getCharacter()));
        content.addView(character, fullWidth(156, 0, 0));
        if (kanaAnswerVisible) {
            TextView answer = text(entry.getRomaji(), 24, COLOR_PRIMARY, true);
            answer.setGravity(Gravity.CENTER);
            content.addView(answer, fullWidth(48, 0, 0));
        } else {
            TextView prompt = text("Hãy đọc chữ này thành tiếng", 14, COLOR_MUTED, false);
            prompt.setGravity(Gravity.CENTER);
            content.addView(prompt, fullWidth(48, 0, 0));
        }
        card.addView(content);
        addCard(card, 0, 16);
        addText(getString(R.string.kana_audio_hint, entry.getCharacter()),
                13, COLOR_MUTED, false, 0, 8);
        MaterialButton reveal = outlinedButton(kanaAnswerVisible ? "Ẩn cách đọc" : "Hiện cách đọc");
        pageContent.addView(reveal, fullWidth(50, 0, 10));
        reveal.setOnClickListener(v -> {
            kanaAnswerVisible = !kanaAnswerVisible;
            render();
        });
        MaterialButton next = primaryButton("Thẻ tiếp theo");
        pageContent.addView(next, fullWidth(52, 0, 12));
        next.setOnClickListener(v -> {
            kanaReviewIndex = (kanaReviewIndex + 1) % entries.size();
            kanaAnswerVisible = false;
            render();
        });
    }

    private List<KanaEntry> getAllKana(KanaScript script) {
        List<KanaEntry> entries = new ArrayList<>(viewModel.getKanaTable(script, false));
        entries.addAll(viewModel.getKanaTable(script, true));
        return entries;
    }

    private void renderCompoundVocabulary() {
        addText("Ghép kanji thành từ, xem cách đọc rồi tự nhớ nghĩa trước khi lật thẻ.", 14, COLOR_MUTED, false, 0, 12);
        List<VocabularyItem> words = viewModel.getCompoundVocabulary();
        for (int i = 0; i < words.size(); i++) {
            VocabularyItem item = words.get(i);
            MaterialCardView wordCard = card(Color.WHITE);
            LinearLayout content = vertical(dp(18), dp(14), dp(18), dp(14));
            content.addView(text("TỪ GHÉP " + String.format(Locale.ROOT, "%02d", i + 1),
                    11, COLOR_PRIMARY, true));
            TextView term = text(item.getTerm(), 28, COLOR_TEXT, true);
            LinearLayout.LayoutParams termParams = wrap();
            termParams.topMargin = dp(4);
            content.addView(term, termParams);
            content.addView(text(item.getHint(), 14, COLOR_MUTED, false));
            TextView meaning = text(item.getMeaning(), 16, COLOR_TEXT, true);
            meaning.setVisibility(View.GONE);
            LinearLayout.LayoutParams meaningParams = wrap();
            meaningParams.topMargin = dp(6);
            content.addView(meaning, meaningParams);
            MaterialButton reveal = outlinedButton("Hiện nghĩa");
            LinearLayout.LayoutParams buttonParams = wrap();
            buttonParams.topMargin = dp(8);
            content.addView(reveal, buttonParams);
            reveal.setOnClickListener(v -> {
                boolean visible = meaning.getVisibility() != View.VISIBLE;
                meaning.setVisibility(visible ? View.VISIBLE : View.GONE);
                reveal.setText(visible ? "Ẩn nghĩa" : "Hiện nghĩa");
            });
            wordCard.addView(content);
            addCard(wordCard, 0, 10);
        }
        addLessonCompleteButton();
    }

    private KanaScript selectedKanaScript() {
        return selectedStudyUnitId.startsWith("katakana")
                || selectedStudyUnitId.endsWith("katakana")
                ? KanaScript.KATAKANA : KanaScript.HIRAGANA;
    }

    private void openKanaReview(KanaScript script) {
        selectedMode = StudyMode.KANA;
        selectedStudyUnitId = "kana-review-" + script.name().toLowerCase(Locale.ROOT);
        kanaQuizMode = false;
        phaseKanaQuizMode = false;
        kanaReviewMode = true;
        kanaReviewIndex = 0;
        kanaAnswerVisible = false;
        navigate(Screen.MODE);
    }

    private void openStudyUnit(StudyUnit unit) {
        if (unit == null) return;
        if (!viewModel.isStudyUnitUnlocked(unit.getId())) {
            Toast.makeText(this, "Hoàn thành chặng trước để mở bài này.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!unit.getId().equals(selectedStudyUnitId)) writingKanaIndex = 0;
        selectedStudyUnitId = unit.getId();
        selectedMode = unit.getMode();
        kanaQuizMode = false;
        phaseKanaQuizMode = false;
        kanaReviewMode = false;
        kanaReviewIndex = 0;
        navigate(Screen.MODE);
    }

    private void addLessonCompleteButton() {
        MaterialButton complete = primaryButton("Hoàn thành chặng này");
        pageContent.addView(complete, fullWidth(52, 8, 12));
        complete.setOnClickListener(v -> {
            if (selectedStudyUnitId.isEmpty()) {
                navigate(Screen.LEARN);
                return;
            }
            viewModel.completeUnit(selectedStudyUnitId);
            Toast.makeText(this, "Đã mở khóa chặng tiếp theo.", Toast.LENGTH_SHORT).show();
            navigate(Screen.LEARN);
        });
    }

    private void renderVocabulary() {
        List<VocabularyItem> vocabulary = viewModel.getCurrentLanguage().getVocabulary();
        for (int i = 0; i < vocabulary.size(); i++) {
            VocabularyItem item = vocabulary.get(i);
            MaterialCardView wordCard = card(Color.WHITE);
            LinearLayout content = vertical(dp(18), dp(16), dp(18), dp(16));
            content.addView(text("TỪ " + String.format(Locale.ROOT, "%02d", i + 1), 11, COLOR_PRIMARY, true));
            TextView word = text(item.getTerm(), 27, COLOR_TEXT, true);
            LinearLayout.LayoutParams wordParams = wrap();
            wordParams.topMargin = dp(5);
            content.addView(word, wordParams);
            TextView meaning = text(item.getHint() + " · " + item.getMeaning(), 14, COLOR_MUTED, false);
            meaning.setVisibility(View.GONE);
            LinearLayout.LayoutParams meaningParams = wrap();
            meaningParams.topMargin = dp(4);
            content.addView(meaning, meaningParams);
            MaterialButton reveal = outlinedButton("Hiện nghĩa");
            LinearLayout.LayoutParams buttonParams = wrap();
            buttonParams.topMargin = dp(10);
            content.addView(reveal, buttonParams);
            reveal.setOnClickListener(v -> {
                meaning.setVisibility(meaning.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
                reveal.setText(meaning.getVisibility() == View.VISIBLE ? "Ẩn nghĩa" : "Hiện nghĩa");
                if (meaning.getVisibility() == View.VISIBLE) meaning.animate().alpha(1f).setDuration(160).start();
            });
            wordCard.addView(content);
            addCard(wordCard, 0, 12);
        }
        addCompleteButton();
    }

    private void renderWriting() {
        if ("ja".equals(currentLanguageCode())
                && selectedStudyUnitId.endsWith("-writing-ja")) {
            renderKanaWriting();
            return;
        }
        LanguageOption language = viewModel.getCurrentLanguage();
        addText("Quan sát mẫu, sau đó dùng ngón tay luyện viết.", 14, COLOR_MUTED, false, 0, 12);
        MaterialCardView practiceCard = card(Color.WHITE);
        LinearLayout content = vertical(dp(12), dp(12), dp(12), dp(12));
        TracePracticeView trace = new TracePracticeView(this);
        trace.setSample(language.getWritingSample());
        content.addView(trace, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(250)));
        TextView hint = text(getString(R.string.writing_sample_hint,
                language.getWritingHint()), 14, COLOR_MUTED, false);
        hint.setGravity(Gravity.CENTER);
        content.addView(hint, fullWidth(36, 0, 0));
        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        MaterialButton clear = outlinedButton("Xóa nét");
        actions.addView(clear);
        content.addView(actions);
        clear.setOnClickListener(v -> trace.clear());
        practiceCard.addView(content);
        addCard(practiceCard, 0, 14);
        addCompleteButton();
    }

    private void renderKanaWriting() {
        KanaScript script = selectedStudyUnitId.startsWith("katakana")
                ? KanaScript.KATAKANA : KanaScript.HIRAGANA;
        List<KanaEntry> entries = viewModel.getKanaTable(script, false);
        writingKanaIndex = Math.min(writingKanaIndex, entries.size() - 1);
        KanaEntry entry = entries.get(writingKanaIndex);
        List<String> strokePaths = getKanaStrokePaths(entry.getCharacter());
        if (strokePaths == null || strokePaths.isEmpty()) {
            addText("Không tải được dữ liệu hướng dẫn nét cho chữ này. Hãy thử mở lại bài học.",
                    14, COLOR_MUTED, false, 0, 12);
            return;
        }
        addText(script.getName() + " · chữ " + (writingKanaIndex + 1) + " / " + entries.size(),
                17, COLOR_TEXT, true, 0, 4);
        addText("Xem thứ tự nét, sau đó viết lại bằng ngón tay.", 14, COLOR_MUTED, false, 0, 12);

        MaterialCardView practiceCard = card(Color.WHITE);
        LinearLayout content = vertical(dp(12), dp(12), dp(12), dp(12));
        TracePracticeView trace = new TracePracticeView(this);
        trace.setSample(entry.getCharacter());
        trace.setStrokeData(strokePaths);
        content.addView(trace, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(270)));
        TextView hint = text(getString(R.string.writing_sample_hint, entry.getRomaji()),
                15, COLOR_MUTED, false);
        hint.setGravity(Gravity.CENTER);
        content.addView(hint, fullWidth(36, 0, 0));
        TextView assessment = text("Viết thử để xem thứ tự nét và độ chính xác.", 13,
                COLOR_MUTED, false);
        assessment.setGravity(Gravity.CENTER);
        content.addView(assessment, fullWidth(40, 4, 0));
        trace.setOnAssessmentListener(result -> {
            assessment.setText("Nét: " + result.getWrittenStrokeCount() + "/"
                    + result.getExpectedStrokeCount() + " · đúng thứ tự: "
                    + result.getCorrectInOrderCount() + "/"
                    + result.getExpectedStrokeCount() + " · độ chính xác: "
                    + result.getAccuracyPercent() + "%");
        });

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        MaterialButton guide = outlinedButton("Hướng dẫn nét");
        MaterialButton clear = outlinedButton("Xóa nét");
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(0, dp(48), 1f);
        actions.addView(guide, actionParams);
        LinearLayout.LayoutParams clearParams = new LinearLayout.LayoutParams(0, dp(48), 1f);
        clearParams.leftMargin = dp(8);
        actions.addView(clear, clearParams);
        content.addView(actions, fullWidth(48, 4, 0));
        guide.setOnClickListener(v -> trace.playStrokeOrder());
        clear.setOnClickListener(v -> trace.clear());
        practiceCard.addView(content);
        addCard(practiceCard, 0, 14);
        addText("Điểm là ước lượng dựa trên hình dạng, hướng và thứ tự nét.",
                12, COLOR_MUTED, false, 0, 8);

        String actionLabel = writingKanaIndex == entries.size() - 1
                ? "Kiểm tra chặng này · 10 câu" : "Chữ tiếp theo";
        MaterialButton next = primaryButton(actionLabel);
        pageContent.addView(next, fullWidth(52, 4, 12));
        next.setOnClickListener(v -> {
            if (writingKanaIndex < entries.size() - 1) {
                writingKanaIndex++;
                render();
            } else {
                startPhaseKanaQuiz();
            }
        });
    }

    private void startPhaseKanaQuiz() {
        boolean advancedOnly = selectedStudyUnitId.contains("-sounds-");
        phaseKanaQuizEntries = new ArrayList<>(
                viewModel.getKanaTable(selectedKanaScript(), advancedOnly));
        if (phaseKanaQuizEntries.isEmpty()) {
            Toast.makeText(this, "Phase này chưa có dữ liệu kana để kiểm tra.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        phaseKanaQuizUnitId = selectedStudyUnitId;
        phaseKanaQuizMode = true;
        phaseKanaQuizAnswered = false;
        phaseKanaQuizQuestionIndex = 0;
        phaseKanaQuizCorrectCount = 0;
        selectedPhaseKanaQuizAnswer = "";
        render();
    }

    private void renderPhaseKanaQuiz() {
        if (!phaseQuizUnitIdMatchesCurrentPhase()) {
            addText("Không tìm thấy phase kana cần kiểm tra.", 15, COLOR_MUTED, false, 0, 12);
            return;
        }
        if (phaseKanaQuizQuestionIndex >= PHASE_KANA_QUIZ_QUESTION_COUNT) {
            renderPhaseKanaQuizResult();
            return;
        }

        boolean romajiToKana = phaseKanaQuizQuestionIndex % 2 == 1;
        List<KanaEntry> questionPool = KanaPhaseQuizSupport.questionPool(
                phaseKanaQuizEntries, romajiToKana);
        int targetIndex = (phaseKanaQuizQuestionIndex * 7) % questionPool.size();
        KanaEntry question = questionPool.get(targetIndex);
        String correctAnswer = KanaPhaseQuizSupport.correctAnswer(question, romajiToKana);
        List<String> choices = KanaPhaseQuizSupport.createChoices(
                questionPool, targetIndex, romajiToKana, phaseKanaQuizQuestionIndex);

        addText("KIỂM TRA " + (phaseKanaQuizQuestionIndex + 1) + " / "
                        + PHASE_KANA_QUIZ_QUESTION_COUNT,
                12, COLOR_PRIMARY, true, 0, 8);
        addText("Đúng ít nhất 8/10 câu để mở phase tiếp theo.",
                13, COLOR_MUTED, false, 0, 12);
        MaterialCardView prompt = card(Color.WHITE);
        LinearLayout promptContent = vertical(dp(16), dp(18), dp(16), dp(18));
        if (romajiToKana) {
            TextView romaji = text(question.getRomaji(), 38, COLOR_TEXT, true);
            romaji.setGravity(Gravity.CENTER);
            promptContent.addView(romaji, fullWidth(120, 0, 0));
        } else {
            KanaGlyphView character = new KanaGlyphView(this, question.getCharacter(),
                    60, COLOR_TEXT, true);
            character.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
            character.setClickable(true);
            character.setFocusable(true);
            character.setContentDescription(getString(R.string.kana_audio_hint,
                    question.getCharacter()));
            character.setOnClickListener(v -> speakKana(question.getCharacter()));
            promptContent.addView(character, fullWidth(120, 0, 0));
        }
        TextView instruction = text(romajiToKana
                ? "Chọn chữ tiếng Nhật đúng" : "Chọn phiên âm đúng",
                15, COLOR_MUTED, false);
        instruction.setGravity(Gravity.CENTER);
        promptContent.addView(instruction, fullWidth(36, 4, 0));
        prompt.addView(promptContent);
        addCard(prompt, 0, 14);

        for (String answer : choices) {
            MaterialButton choice = outlinedButton(answer);
            choice.setTextSize(romajiToKana ? 22 : 17);
            choice.setEnabled(!phaseKanaQuizAnswered);
            if (phaseKanaQuizAnswered && answer.equals(correctAnswer)) {
                choice.setTextColor(Color.rgb(31, 125, 87));
                choice.setStrokeColor(android.content.res.ColorStateList.valueOf(
                        Color.rgb(31, 125, 87)));
            } else if (phaseKanaQuizAnswered && answer.equals(selectedPhaseKanaQuizAnswer)) {
                choice.setTextColor(Color.rgb(190, 50, 50));
                choice.setStrokeColor(android.content.res.ColorStateList.valueOf(
                        Color.rgb(190, 50, 50)));
            }
            pageContent.addView(choice, fullWidth(58, 0, 9));
            choice.setOnClickListener(v -> {
                if (phaseKanaQuizAnswered) return;
                selectedPhaseKanaQuizAnswer = answer;
                phaseKanaQuizAnswered = true;
                if (correctAnswer.equals(answer)) phaseKanaQuizCorrectCount++;
                render();
            });
        }

        if (phaseKanaQuizAnswered) {
            boolean correct = correctAnswer.equals(selectedPhaseKanaQuizAnswer);
            addText(correct ? "Chính xác!" : "Đáp án đúng: " + correctAnswer,
                    15, correct ? Color.rgb(31, 125, 87) : Color.rgb(190, 50, 50),
                    true, 4, 8);
            MaterialButton next = primaryButton(
                    phaseKanaQuizQuestionIndex == PHASE_KANA_QUIZ_QUESTION_COUNT - 1
                            ? "Xem kết quả" : "Câu tiếp theo");
            pageContent.addView(next, fullWidth(52, 0, 12));
            next.setOnClickListener(v -> {
                phaseKanaQuizQuestionIndex++;
                phaseKanaQuizAnswered = false;
                selectedPhaseKanaQuizAnswer = "";
                render();
            });
        }
    }

    private boolean phaseQuizUnitIdMatchesCurrentPhase() {
        return !phaseKanaQuizUnitId.isEmpty()
                && phaseKanaQuizUnitId.equals(selectedStudyUnitId)
                && !phaseKanaQuizEntries.isEmpty();
    }

    private void renderPhaseKanaQuizResult() {
        boolean passed = phaseKanaQuizCorrectCount >= PHASE_KANA_QUIZ_PASSING_SCORE;
        addText(passed ? "Đã đạt bài kiểm tra" : "Chưa đạt bài kiểm tra",
                22, COLOR_TEXT, true, 0, 8);
        addText("Bạn đúng " + phaseKanaQuizCorrectCount + " / "
                        + PHASE_KANA_QUIZ_QUESTION_COUNT + " câu. Cần ít nhất "
                        + PHASE_KANA_QUIZ_PASSING_SCORE + " câu đúng.",
                16, COLOR_MUTED, false, 0, 16);
        MaterialCardView result = card(passed ? 0xFFE7F5EE : 0xFFFFF0E8);
        TextView score = text(phaseKanaQuizCorrectCount + " / "
                + PHASE_KANA_QUIZ_QUESTION_COUNT, 36, COLOR_TEXT, true);
        score.setGravity(Gravity.CENTER);
        result.addView(score, fullWidth(140, 8, 8));
        addCard(result, 0, 18);

        if (passed) {
            MaterialButton continueButton = primaryButton("Mở phase tiếp theo");
            pageContent.addView(continueButton, fullWidth(52, 0, 10));
            continueButton.setOnClickListener(v -> {
                viewModel.completeUnit(phaseKanaQuizUnitId);
                phaseKanaQuizMode = false;
                Toast.makeText(this, "Đã mở khóa phase tiếp theo.", Toast.LENGTH_SHORT).show();
                navigate(Screen.LEARN);
            });
        } else {
            MaterialButton retry = primaryButton("Làm lại bài kiểm tra");
            pageContent.addView(retry, fullWidth(52, 0, 10));
            retry.setOnClickListener(v -> startPhaseKanaQuiz());
        }

        MaterialButton study = outlinedButton("Quay lại ôn phase này");
        pageContent.addView(study, fullWidth(50, 0, 10));
        study.setOnClickListener(v -> {
            phaseKanaQuizMode = false;
            render();
        });
    }

    private void renderTopics() {
        if ("en".equals(currentLanguageCode())) {
            renderEnglishLearningHub();
            return;
        }
        addText("Chọn tình huống gần gũi để học từ và mẫu câu.", 14, COLOR_MUTED, false, 0, 12);
        String[] topics = {"Chào hỏi & làm quen", "Du lịch & phương hướng", "Món ăn & gọi món", "Mua sắm hàng ngày"};
        String[] subtitles = {"12 từ · 5 mẫu câu", "18 từ · 6 mẫu câu", "15 từ · 4 mẫu câu", "14 từ · 5 mẫu câu"};
        String[] symbols = {"☀", "✈", "♡", "◇"};
        for (int i = 0; i < topics.length; i++) {
            final String topic = topics[i];
            addSimpleCard(symbols[i], topic, subtitles[i], () -> new AlertDialog.Builder(this)
                    .setTitle(topic)
                    .setMessage("Bài học gồm từ vựng, mẫu câu giao tiếp và bài luyện nghe ngắn.")
                    .setPositiveButton("Bắt đầu", (dialog, which) -> openMode(StudyMode.VOCABULARY))
                    .setNegativeButton("Để sau", null)
                    .show());
        }
        if ("topic-ja".equals(selectedStudyUnitId)) addLessonCompleteButton();
    }

    private void renderEnglishLearningHub() {
        addText("Luyện nghe và giao tiếp qua những tình huống quen thuộc.",
                14, COLOR_MUTED, false, 0, 12);
        addEnglishFeatureCard(R.drawable.english_illustration_greeting,
                "Hội thoại giao tiếp", "4 chủ đề · 12 lượt thoại mỗi bài",
                () -> navigate(Screen.ENGLISH_DIALOGUES));
        addEnglishFeatureCard(R.drawable.english_illustration_video,
                "Video giao tiếp trên YouTube", "Chọn video phù hợp từ kết quả tìm kiếm",
                () -> navigate(Screen.ENGLISH_VIDEOS));
        addEnglishFeatureCard(R.drawable.english_illustration_music,
                "Bài hát có lời và phụ đề", "Lời bài hát kèm bản dịch từng câu",
                () -> navigate(Screen.ENGLISH_SONGS));
    }

    private void renderEnglishDialogues() {
        addEnglishBackButton(Screen.TOPICS, "Quay lại chủ đề");
        addText("Mỗi bài có 12 lượt thoại. Chạm nút nghe để luyện phát âm từng câu.",
                14, COLOR_MUTED, false, 0, 12);
        for (EnglishLearningCatalog.ConversationTopic topic
                : viewModel.getEnglishLearningCatalog().getConversations()) {
            addEnglishCatalogCard(illustrationFor(topic.getIllustrationKey()),
                    topic.getTitle(), topic.getDescription() + " · "
                            + topic.getLines().size() + " lượt thoại",
                    () -> {
                        selectedEnglishConversation = topic;
                        navigate(Screen.ENGLISH_DIALOGUE);
                    });
        }
    }

    private void renderEnglishDialogue() {
        EnglishLearningCatalog.ConversationTopic topic = selectedEnglishConversation;
        if (topic == null) {
            navigate(Screen.ENGLISH_DIALOGUES);
            return;
        }
        activeEnglishLineCards = new ArrayList<>();
        addEnglishBackButton(Screen.ENGLISH_DIALOGUES, "Tất cả hội thoại");
        addEnglishHero(illustrationFor(topic.getIllustrationKey()), topic.getTitle(),
                topic.getDescription() + " · " + topic.getLines().size() + " lượt thoại");
        MaterialButton playAll = primaryButton("▶  Phát cả hội thoại");
        pageContent.addView(playAll, fullWidth(52, 4, 12));
        playAll.setOnClickListener(v -> speakEnglishConversation(topic));

        for (int i = 0; i < topic.getLines().size(); i++) {
            EnglishLearningCatalog.DialogueLine line = topic.getLines().get(i);
            addEnglishSubtitleCard(line.getSpeaker(), line.getEnglish(),
                    line.getTranslation(), i, true);
        }
    }

    private void renderEnglishVideos() {
        addEnglishBackButton(Screen.TOPICS, "Quay lại chủ đề");
        addText("Mở YouTube để chọn video hội thoại phù hợp. Video và phụ đề do kênh đăng tải cung cấp.",
                14, COLOR_MUTED, false, 0, 12);
        for (EnglishLearningCatalog.VideoResource video
                : viewModel.getEnglishLearningCatalog().getVideos()) {
            addEnglishCatalogCard(R.drawable.english_illustration_video,
                    video.getTitle(), video.getDescription(),
                    () -> openYoutubeSearch(video.getSearchQuery()));
        }
    }

    private void renderEnglishSongs() {
        addEnglishBackButton(Screen.TOPICS, "Quay lại chủ đề");
        addText("Các bài hát truyền thống có lời tiếng Anh và bản dịch theo từng câu.",
                14, COLOR_MUTED, false, 0, 12);
        for (EnglishLearningCatalog.Song song
                : viewModel.getEnglishLearningCatalog().getSongs()) {
            addEnglishCatalogCard(R.drawable.english_illustration_music,
                    song.getTitle(), song.getAttribution() + " · "
                            + song.getLines().size() + " câu",
                    () -> {
                        selectedEnglishSong = song;
                        navigate(Screen.ENGLISH_SONG);
                    });
        }
    }

    private void renderEnglishSong() {
        EnglishLearningCatalog.Song song = selectedEnglishSong;
        if (song == null) {
            navigate(Screen.ENGLISH_SONGS);
            return;
        }
        activeEnglishLineCards = new ArrayList<>();
        addEnglishBackButton(Screen.ENGLISH_SONGS, "Tất cả bài hát");
        addEnglishHero(R.drawable.english_illustration_music, song.getTitle(),
                song.getAttribution());
        MaterialButton playSong = primaryButton("▶  Nghe bài hát trên YouTube");
        pageContent.addView(playSong, fullWidth(52, 4, 12));
        playSong.setOnClickListener(v -> openYoutubeSearch(song.getSearchQuery()));
        addText("Lời bài hát · chạm “Hiện dịch” để xem phụ đề tiếng Việt.",
                14, COLOR_MUTED, false, 0, 8);

        for (int i = 0; i < song.getLines().size(); i++) {
            EnglishLearningCatalog.SongLine line = song.getLines().get(i);
            addEnglishSubtitleCard("Câu " + (i + 1), line.getEnglish(),
                    line.getTranslation(), i, false);
        }
    }

    private void addEnglishBackButton(Screen destination, String label) {
        MaterialButton back = outlinedButton("‹  " + label);
        pageContent.addView(back, fullWidth(46, 0, 8));
        back.setOnClickListener(v -> navigate(destination));
    }

    private void addEnglishFeatureCard(int illustration, String title, String subtitle,
                                       Runnable action) {
        addEnglishCatalogCard(illustration, title, subtitle, action);
    }

    private void addEnglishCatalogCard(int illustration, String title, String subtitle,
                                       Runnable action) {
        MaterialCardView catalogCard = card(Color.WHITE);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(12), dp(14), dp(12));
        ImageView image = new ImageView(this);
        image.setImageResource(illustration);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setContentDescription(title);
        row.addView(image, new LinearLayout.LayoutParams(dp(76), dp(68)));
        LinearLayout labels = vertical(dp(12), 0, dp(4), 0);
        labels.addView(text(title, 16, COLOR_TEXT, true));
        TextView detail = text(subtitle, 13, COLOR_MUTED, false);
        LinearLayout.LayoutParams detailParams = wrap();
        detailParams.topMargin = dp(4);
        labels.addView(detail, detailParams);
        row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1f));
        row.addView(text("›", 28, COLOR_MUTED, false));
        catalogCard.addView(row);
        addCard(catalogCard, 0, 10);
        catalogCard.setClickable(true);
        catalogCard.setFocusable(true);
        catalogCard.setOnClickListener(v -> action.run());
    }

    private void addEnglishHero(int illustration, String title, String detail) {
        MaterialCardView hero = card(0xFFEAE8FF);
        LinearLayout content = vertical(dp(16), dp(14), dp(16), dp(14));
        ImageView image = new ImageView(this);
        image.setImageResource(illustration);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setContentDescription(title);
        content.addView(image, fullWidth(150, 0, 10));
        content.addView(text(title, 20, COLOR_TEXT, true));
        TextView description = text(detail, 14, COLOR_MUTED, false);
        LinearLayout.LayoutParams descriptionParams = wrap();
        descriptionParams.topMargin = dp(4);
        content.addView(description, descriptionParams);
        hero.addView(content);
        addCard(hero, 0, 12);
    }

    private void addEnglishSubtitleCard(String speaker, String english,
                                       String translation, int lineIndex,
                                       boolean canSpeak) {
        MaterialCardView lineCard = card(Color.WHITE);
        LinearLayout content = vertical(dp(14), dp(12), dp(14), dp(12));
        content.addView(text(speaker, 12, COLOR_PRIMARY, true));
        TextView subtitle = text(english, 17, COLOR_TEXT, true);
        LinearLayout.LayoutParams subtitleParams = wrap();
        subtitleParams.topMargin = dp(4);
        content.addView(subtitle, subtitleParams);
        TextView translated = text(translation, 14, COLOR_MUTED, false);
        translated.setVisibility(View.GONE);
        LinearLayout.LayoutParams translatedParams = wrap();
        translatedParams.topMargin = dp(6);
        content.addView(translated, translatedParams);
        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        MaterialButton translationButton = outlinedButton("Hiện dịch");
        translationButton.setTextSize(12);
        translationButton.setSingleLine(true);
        actions.addView(translationButton, new LinearLayout.LayoutParams(0, dp(42), 1f));
        translationButton.setOnClickListener(v -> {
            boolean show = translated.getVisibility() != View.VISIBLE;
            translated.setVisibility(show ? View.VISIBLE : View.GONE);
            translationButton.setText(show ? "Ẩn dịch" : "Hiện dịch");
        });
        if (canSpeak) {
            MaterialButton speak = outlinedButton("▶  Nghe");
            LinearLayout.LayoutParams speakParams = new LinearLayout.LayoutParams(0, dp(42), 1f);
            speakParams.leftMargin = dp(8);
            actions.addView(speak, speakParams);
            speak.setOnClickListener(v -> speakEnglishLine(english, lineIndex));
        }
        LinearLayout.LayoutParams actionsParams = wrap();
        actionsParams.topMargin = dp(8);
        content.addView(actions, actionsParams);
        lineCard.addView(content);
        addCard(lineCard, 0, 8);
        activeEnglishLineCards.add(lineCard);
    }

    private int illustrationFor(String key) {
        if ("cafe".equals(key)) return R.drawable.english_illustration_cafe;
        if ("directions".equals(key)) return R.drawable.english_illustration_directions;
        if ("shopping".equals(key)) return R.drawable.english_illustration_shopping;
        return R.drawable.english_illustration_greeting;
    }

    private void openYoutubeSearch(String query) {
        Uri uri = Uri.parse("https://www.youtube.com/results?search_query="
                + Uri.encode(query));
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, "Không tìm thấy ứng dụng để mở liên kết YouTube.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void speakEnglishConversation(EnglishLearningCatalog.ConversationTopic topic) {
        if (!isEnglishVoiceReady()) return;
        englishTextToSpeech.stop();
        for (int i = 0; i < topic.getLines().size(); i++) {
            int queueMode = i == 0 ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD;
            int result = englishTextToSpeech.speak(topic.getLines().get(i).getEnglish(),
                    queueMode, null, englishUtteranceId(i));
            if (result == TextToSpeech.ERROR) {
                Toast.makeText(this, R.string.tts_playback_error, Toast.LENGTH_SHORT).show();
                return;
            }
        }
    }

    private void speakEnglishLine(String text, int lineIndex) {
        if (!isEnglishVoiceReady()) return;
        int result = englishTextToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH,
                null, englishUtteranceId(lineIndex));
        if (result == TextToSpeech.ERROR) {
            Toast.makeText(this, R.string.tts_playback_error, Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isEnglishVoiceReady() {
        if (englishVoiceUnavailable) {
            showEnglishVoiceSetup();
            return false;
        }
        if (!englishVoiceReady || englishTextToSpeech == null) {
            Toast.makeText(this, R.string.tts_initializing, Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private String englishUtteranceId(int lineIndex) {
        return "english-line-" + lineIndex + "-" + System.nanoTime();
    }

    private void highlightEnglishLine(int lineIndex) {
        for (int i = 0; i < activeEnglishLineCards.size(); i++) {
            activeEnglishLineCards.get(i).setCardBackgroundColor(
                    i == lineIndex ? 0xFFEAE8FF : Color.WHITE);
        }
    }

    private void renderReviewMode() {
        if ("ja".equals(currentLanguageCode())) {
            if (kanaQuizMode) {
                renderKanaQuiz();
                return;
            }
            addText("Ôn Hiragana và Katakana, sau đó làm bài chọn cách đọc đúng.",
                    15, COLOR_MUTED, false, 0, 14);
            addSimpleCard("あ", "Ôn Hiragana", "Lật thẻ để tự kiểm tra cách đọc",
                    () -> openKanaReview(KanaScript.HIRAGANA));
            addSimpleCard("ア", "Ôn Katakana", "Lật thẻ để tự kiểm tra cách đọc",
                    () -> openKanaReview(KanaScript.KATAKANA));
            addSimpleCard("✓", "Bắt đầu trắc nghiệm kana",
                    "10 câu · chọn romaji đúng cho từng chữ", this::startKanaQuiz);
            return;
        }
        addText("Ôn lại những từ đã học gần đây.", 15, COLOR_MUTED, false, 0, 14);
        addModeCard(StudyMode.VOCABULARY, "Ôn 5 từ vựng gần nhất", () -> openMode(StudyMode.VOCABULARY));
        addModeCard(StudyMode.WRITING, "Luyện lại các từ viết chưa chuẩn", () -> openMode(StudyMode.WRITING));
        addCompleteButton();
    }

    private void startKanaQuiz() {
        kanaQuizMode = true;
        kanaQuizAnswered = false;
        kanaQuizQuestionIndex = 0;
        kanaQuizCorrectCount = 0;
        selectedKanaQuizAnswer = "";
        render();
    }

    private void renderKanaQuiz() {
        List<KanaEntry> entries = getAllKana(KanaScript.HIRAGANA);
        entries.addAll(getAllKana(KanaScript.KATAKANA));
        final int questionCount = 10;
        if (kanaQuizQuestionIndex >= questionCount) {
            renderKanaQuizResult(questionCount);
            return;
        }

        int targetIndex = (kanaQuizQuestionIndex * 13) % entries.size();
        KanaEntry question = entries.get(targetIndex);
        List<String> choices = createKanaQuizChoices(entries, targetIndex);
        addText("CÂU " + (kanaQuizQuestionIndex + 1) + " / " + questionCount,
                12, COLOR_PRIMARY, true, 0, 8);
        MaterialCardView prompt = card(Color.WHITE);
        LinearLayout promptContent = vertical(dp(16), dp(18), dp(16), dp(18));
        KanaGlyphView character = new KanaGlyphView(this, question.getCharacter(), 60,
                COLOR_TEXT, true);
        character.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        character.setClickable(true);
        character.setFocusable(true);
        character.setContentDescription(getString(R.string.kana_audio_hint,
                question.getCharacter()));
        character.setOnClickListener(v -> speakKana(question.getCharacter()));
        promptContent.addView(character, fullWidth(120, 0, 0));
        TextView instruction = text("Chọn cách đọc đúng", 15, COLOR_MUTED, false);
        instruction.setGravity(Gravity.CENTER);
        promptContent.addView(instruction, fullWidth(36, 4, 0));
        prompt.addView(promptContent);
        addCard(prompt, 0, 14);

        for (String answer : choices) {
            MaterialButton choice = outlinedButton(answer);
            choice.setTextSize(17);
            choice.setEnabled(!kanaQuizAnswered);
            if (kanaQuizAnswered && answer.equals(question.getRomaji())) {
                choice.setTextColor(Color.rgb(31, 125, 87));
                choice.setStrokeColor(android.content.res.ColorStateList.valueOf(Color.rgb(31, 125, 87)));
            } else if (kanaQuizAnswered && answer.equals(selectedKanaQuizAnswer)) {
                choice.setTextColor(Color.rgb(190, 50, 50));
                choice.setStrokeColor(android.content.res.ColorStateList.valueOf(Color.rgb(190, 50, 50)));
            }
            pageContent.addView(choice, fullWidth(54, 0, 9));
            choice.setOnClickListener(v -> {
                if (kanaQuizAnswered) return;
                selectedKanaQuizAnswer = answer;
                kanaQuizAnswered = true;
                if (question.getRomaji().equals(answer)) kanaQuizCorrectCount++;
                render();
            });
        }

        if (kanaQuizAnswered) {
            boolean correct = question.getRomaji().equals(selectedKanaQuizAnswer);
            addText(correct ? "Chính xác!" : "Đáp án đúng: " + question.getRomaji(),
                    15, correct ? Color.rgb(31, 125, 87) : Color.rgb(190, 50, 50),
                    true, 4, 8);
            MaterialButton next = primaryButton(kanaQuizQuestionIndex == questionCount - 1
                    ? "Xem kết quả" : "Câu tiếp theo");
            pageContent.addView(next, fullWidth(52, 0, 12));
            next.setOnClickListener(v -> {
                kanaQuizQuestionIndex++;
                kanaQuizAnswered = false;
                selectedKanaQuizAnswer = "";
                render();
            });
        }
    }

    private List<String> createKanaQuizChoices(List<KanaEntry> entries, int targetIndex) {
        List<String> choices = new ArrayList<>();
        choices.add(entries.get(targetIndex).getRomaji());
        for (int offset = 1; choices.size() < 4; offset++) {
            int candidateIndex = (targetIndex + offset * 5) % entries.size();
            String candidate = entries.get(candidateIndex).getRomaji();
            if (!choices.contains(candidate)) choices.add(candidate);
        }
        Collections.rotate(choices, kanaQuizQuestionIndex % choices.size());
        return choices;
    }

    private void renderKanaQuizResult(int questionCount) {
        addText("Hoàn thành phần ôn tập", 22, COLOR_TEXT, true, 0, 8);
        addText("Bạn chọn đúng " + kanaQuizCorrectCount + " / " + questionCount + " câu.",
                16, COLOR_MUTED, false, 0, 16);
        MaterialCardView scoreCard = card(0xFFEAE8FF);
        TextView score = text(kanaQuizCorrectCount + " / " + questionCount,
                42, COLOR_PRIMARY, true);
        score.setGravity(Gravity.CENTER);
        scoreCard.addView(score, fullWidth(140, 8, 8));
        addCard(scoreCard, 0, 16);

        MaterialButton retry = outlinedButton("Làm lại");
        pageContent.addView(retry, fullWidth(50, 0, 10));
        retry.setOnClickListener(v -> startKanaQuiz());

        MaterialButton finish = primaryButton("Quay lại ôn tập");
        pageContent.addView(finish, fullWidth(52, 0, 10));
        finish.setOnClickListener(v -> {
            kanaQuizMode = false;
            render();
        });

        if ("review-ja".equals(selectedStudyUnitId)) {
            MaterialButton complete = primaryButton("Hoàn thành chặng ôn tập");
            pageContent.addView(complete, fullWidth(52, 0, 12));
            complete.setOnClickListener(v -> {
                viewModel.completeUnit(selectedStudyUnitId);
                Toast.makeText(this, "Đã mở khóa chặng tiếp theo.", Toast.LENGTH_SHORT).show();
                navigate(Screen.LEARN);
            });
        }
    }

    private void renderExam() {
        List<VocabularyItem> vocabulary = viewModel.getCurrentLanguage().getVocabulary();
        examQuestionCount = Math.min(3, vocabulary.size());
        if (examQuestionIndex >= examQuestionCount) {
            showExamResult();
            return;
        }
        VocabularyItem current = vocabulary.get(examQuestionIndex);
        VocabularyItem next = vocabulary.get((examQuestionIndex + 1) % vocabulary.size());
        VocabularyItem previous = vocabulary.get((examQuestionIndex + vocabulary.size() - 1) % vocabulary.size());
        String[] choices = {next.getMeaning(), current.getMeaning(), previous.getMeaning()};
        addText("CÂU " + (examQuestionIndex + 1) + " / " + examQuestionCount, 12, COLOR_PRIMARY, true, 0, 8);
        MaterialCardView questionCard = card(Color.WHITE);
        TextView questionText = text("“" + current.getTerm() + "” có nghĩa là gì?", 22, COLOR_TEXT, true);
        questionText.setPadding(dp(20), dp(24), dp(20), dp(24));
        questionCard.addView(questionText);
        addCard(questionCard, 0, 20);
        for (int i = 0; i < choices.length; i++) {
            final int answer = i;
            MaterialButton choice = outlinedButton(choices[i]);
            choice.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            pageContent.addView(choice, fullWidth(54, 0, 10));
            choice.setOnClickListener(v -> {
                if (answer == 1) examScore++;
                examQuestionIndex++;
                render();
            });
        }
    }

    private void showExamResult() {
        addText("Hoàn thành bài kiểm tra 🎉", 22, COLOR_TEXT, true, 0, 10);
        addText("Bạn trả lời đúng " + examScore + " / " + examQuestionCount + " câu.", 16, COLOR_MUTED, false, 0, 18);
        MaterialCardView result = card(0xFFEAE8FF);
        TextView score = text(examScore + "/" + examQuestionCount, 48, COLOR_PRIMARY, true);
        score.setGravity(Gravity.CENTER);
        result.addView(score, fullWidth(150, 8, 8));
        addCard(result, 0, 20);
        MaterialButton finish = primaryButton("Hoàn thành");
        pageContent.addView(finish, fullWidth(52, 0, 0));
        finish.setOnClickListener(v -> {
            List<StudyUnit> units = currentUnits();
            if (!units.isEmpty()) viewModel.completeUnit(units.get(units.size() - 1).getId());
            navigate(Screen.HOME);
        });
    }

    private void renderSettings() {
        addText("Tùy chỉnh trải nghiệm học của bạn.", 15, COLOR_MUTED, false, 0, 16);
        addSimpleCard("🌐", "Ngôn ngữ đang học", currentLanguageName(), this::showLanguageDialog);
        addSimpleCard("🔔", "Nhắc nhở học tập", "Mỗi ngày lúc 19:00", () ->
                Toast.makeText(this, "Tính năng nhắc nhở sẽ sớm có mặt.", Toast.LENGTH_SHORT).show());
        addSimpleCard("ℹ", "Về Kotoba", "Phiên bản 1.0 · Học mỗi ngày", () ->
                new AlertDialog.Builder(this).setTitle("Kotoba")
                        .setMessage("Ứng dụng học ngoại ngữ với lộ trình từ vựng, luyện viết, chủ đề, ôn tập và bài kiểm tra.")
                        .setPositiveButton("Đóng", null).show());
    }

    private void showLanguageDialog() {
        List<LanguageOption> languages = viewModel.getLanguages();
        List<String> labels = new ArrayList<>();
        for (LanguageOption language : languages) {
            labels.add(language.getFlag() + "  " + language.getName() + " (" + language.getNativeName() + ")");
        }
        String[] options = labels.toArray(new String[0]);
        new AlertDialog.Builder(this)
                .setTitle("Chọn ngôn ngữ")
                .setItems(options, (dialog, which) -> viewModel.selectLanguage(languages.get(which).getCode()))
                .setNegativeButton("Đóng", null)
                .show();
    }

    private void addCompleteButton() {
        MaterialButton complete = primaryButton("Đánh dấu đã học");
        pageContent.addView(complete, fullWidth(52, 4, 8));
        complete.setOnClickListener(v -> {
            for (StudyUnit unit : currentUnits()) {
                if (unit.getMode() == selectedMode) {
                    viewModel.completeUnit(unit.getId());
                    break;
                }
            }
            Toast.makeText(this, "Đã lưu tiến độ học tập", Toast.LENGTH_SHORT).show();
        });
    }

    private void addModeCard(StudyMode mode, String subtitle, Runnable action) {
        addSimpleCard(mode.getSymbol(), mode.getTitle(), subtitle, action);
    }

    private void addSimpleCard(String symbol, String title, String subtitle, Runnable action) {
        MaterialCardView card = card(Color.WHITE);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(14), dp(14), dp(14));

        TextView badge = text(symbol, 21, COLOR_PRIMARY, true);
        badge.setGravity(Gravity.CENTER);
        badge.setBackgroundTintList(null);
        badge.setBackgroundColor(0xFFEAE8FF);
        row.addView(badge, new LinearLayout.LayoutParams(dp(48), dp(48)));

        LinearLayout labels = vertical(dp(12), 0, 0, 0);
        labels.addView(text(title, 16, COLOR_TEXT, true));
        TextView detail = text(subtitle, 13, COLOR_MUTED, false);
        LinearLayout.LayoutParams detailParams = wrap();
        detailParams.topMargin = dp(3);
        labels.addView(detail, detailParams);
        row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView arrow = text("›", 28, COLOR_MUTED, false);
        row.addView(arrow);

        card.addView(row);
        addCard(card, 0, 10);
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> action.run());
    }

    private void addStatCard(String label, String value, String hint, String symbol) {
        MaterialCardView stat = card(Color.WHITE);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout texts = vertical(0, 0, 0, 0);
        texts.addView(text(label, 14, COLOR_MUTED, false));
        TextView number = text(value, 24, COLOR_TEXT, true);
        LinearLayout.LayoutParams numberParams = wrap();
        numberParams.topMargin = dp(2);
        texts.addView(number, numberParams);
        TextView description = text(hint, 12, COLOR_MUTED, false);
        LinearLayout.LayoutParams descriptionParams = wrap();
        descriptionParams.topMargin = dp(2);
        texts.addView(description, descriptionParams);
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView icon = text(symbol, 26, COLOR_PRIMARY, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackgroundColor(0xFFEAE8FF);
        row.addView(icon, new LinearLayout.LayoutParams(dp(48), dp(48)));
        stat.addView(row);
        addCard(stat, 0, 10);
    }

    private void addSectionTitle(String title, String actionText, Runnable action) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(18), 0, dp(10));
        row.addView(text(title, 18, COLOR_TEXT, true), new LinearLayout.LayoutParams(0, -2, 1f));
        if (actionText != null) {
            TextView actionView = text(actionText, 13, COLOR_PRIMARY, true);
            row.addView(actionView);
            actionView.setOnClickListener(v -> action.run());
        }
        pageContent.addView(row);
    }

    private void addText(String value, int size, int color, boolean bold, int top, int bottom) {
        TextView text = text(value, size, color, bold);
        LinearLayout.LayoutParams params = wrap();
        params.topMargin = dp(top);
        params.bottomMargin = dp(bottom);
        pageContent.addView(text, params);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        if (bold) text.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return text;
    }

    private LinearLayout vertical(int left, int top, int right, int bottom) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(left, top, right, bottom);
        return layout;
    }

    private MaterialCardView card(int color) {
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(color);
        card.setRadius(dp(22));
        card.setCardElevation(dp(1));
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(0xFFEDEDF3);
        return card;
    }

    private void addCard(View card, int top, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(top);
        params.bottomMargin = dp(bottom);
        pageContent.addView(card, params);
    }

    private MaterialButton primaryButton(String label) {
        MaterialButton button = new MaterialButton(this);
        button.setText(label);
        button.setTextSize(15);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(COLOR_PRIMARY));
        button.setCornerRadius(dp(16));
        button.setInsetTop(0);
        button.setInsetBottom(0);
        return button;
    }

    private MaterialButton outlinedButton(String label) {
        MaterialButton button = new MaterialButton(this, null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle);
        button.setText(label);
        button.setTextColor(COLOR_PRIMARY);
        button.setCornerRadius(dp(14));
        button.setStrokeColor(android.content.res.ColorStateList.valueOf(0xFFD8D5F2));
        button.setInsetTop(0);
        button.setInsetBottom(0);
        return button;
    }

    private LinearLayout.LayoutParams fullWidth(int height, int top, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(height));
        params.topMargin = dp(top);
        params.bottomMargin = dp(bottom);
        return params;
    }

    private LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private List<StudyUnit> currentUnits() {
        List<StudyUnit> units = viewModel.getStudyUnits().getValue();
        return units == null ? new ArrayList<>() : units;
    }

    private String currentLanguageCode() {
        String code = viewModel.getLanguageCode().getValue();
        return code == null ? "ja" : code;
    }

    private String currentLanguageName() {
        for (LanguageOption language : viewModel.getLanguages()) {
            if (language.getCode().equals(currentLanguageCode())) return language.getName();
        }
        return "Tiếng Nhật";
    }

    private int valueOrZero(Integer value) {
        return value == null ? 0 : value;
    }

    private void openMode(StudyMode mode) {
        kanaQuizMode = false;
        if ("ja".equals(currentLanguageCode())) {
            for (StudyUnit unit : currentUnits()) {
                if (unit.getMode() == mode) {
                    if (viewModel.isStudyUnitUnlocked(unit.getId())) {
                        openStudyUnit(unit);
                    } else if (mode == StudyMode.REVIEW) {
                        selectedMode = mode;
                        selectedStudyUnitId = "";
                        navigate(Screen.MODE);
                    } else {
                        Toast.makeText(this, "Học theo lộ trình để mở phần này.", Toast.LENGTH_SHORT).show();
                    }
                    return;
                }
            }
        }
        selectedMode = mode;
        selectedStudyUnitId = "";
        navigate(Screen.MODE);
    }

    private StudyUnit findStudyUnit(String unitId) {
        for (StudyUnit unit : currentUnits()) {
            if (unit.getId().equals(unitId)) return unit;
        }
        return null;
    }

    private void openNextLesson() {
        for (StudyUnit unit : currentUnits()) {
            if (!viewModel.isStudyUnitCompleted(unit.getId())
                    && viewModel.isStudyUnitUnlocked(unit.getId())) {
                openStudyUnit(unit);
                return;
            }
        }
    }

    private void startExam() {
        examQuestionIndex = 0;
        examScore = 0;
        currentScreen = Screen.EXAM;
        render();
    }

    private List<String> getKanaStrokePaths(String kana) {
        if (!kanaStrokeCatalogLoadAttempted) {
            kanaStrokeCatalogLoadAttempted = true;
            try {
                kanaStrokeCatalog = KanaStrokeCatalog.load(getAssets());
            } catch (IOException | JSONException exception) {
                Log.e("Kotoba", "Unable to load kana stroke-order data", exception);
                Toast.makeText(this, "Không tải được dữ liệu hướng dẫn nét kana.",
                        Toast.LENGTH_LONG).show();
            }
        }
        if (kanaStrokeCatalog == null) return null;
        List<String> paths = kanaStrokeCatalog.getStrokes(kana);
        if (paths == null) {
            Log.e("Kotoba", "No kana stroke paths found for " + kana);
        }
        return paths;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void initializeJapaneseSpeech() {
        japaneseTextToSpeech = new TextToSpeech(getApplicationContext(), status -> {
            if (status != TextToSpeech.SUCCESS) {
                japaneseVoiceUnavailable = true;
                return;
            }
            int languageStatus = japaneseTextToSpeech.setLanguage(Locale.JAPAN);
            japaneseVoiceUnavailable = languageStatus == TextToSpeech.LANG_MISSING_DATA
                    || languageStatus == TextToSpeech.LANG_NOT_SUPPORTED;
            japaneseVoiceReady = !japaneseVoiceUnavailable;
        });
    }

    private void initializeEnglishSpeech() {
        englishTextToSpeech = new TextToSpeech(getApplicationContext(), status -> {
            if (status != TextToSpeech.SUCCESS) {
                englishVoiceUnavailable = true;
                return;
            }
            int languageStatus = englishTextToSpeech.setLanguage(Locale.US);
            englishVoiceUnavailable = languageStatus == TextToSpeech.LANG_MISSING_DATA
                    || languageStatus == TextToSpeech.LANG_NOT_SUPPORTED;
            englishVoiceReady = !englishVoiceUnavailable;
            if (!englishVoiceReady) return;

            englishTextToSpeech.setSpeechRate(0.92f);
            englishTextToSpeech.setOnUtteranceProgressListener(
                    new UtteranceProgressListener() {
                        @Override
                        public void onStart(String utteranceId) {
                            int lineIndex = englishLineIndex(utteranceId);
                            if (lineIndex >= 0) {
                                runOnUiThread(() -> highlightEnglishLine(lineIndex));
                            }
                        }

                        @Override
                        public void onDone(String utteranceId) { }

                        @Override
                        public void onError(String utteranceId) {
                            runOnUiThread(() -> Toast.makeText(MainActivity.this,
                                    R.string.tts_playback_error, Toast.LENGTH_SHORT).show());
                        }
                    });
        });
    }

    private int englishLineIndex(String utteranceId) {
        String prefix = "english-line-";
        if (!utteranceId.startsWith(prefix)) return -1;
        int separator = utteranceId.indexOf('-', prefix.length());
        if (separator < 0) return -1;
        return Integer.parseInt(utteranceId.substring(prefix.length(), separator));
    }

    private void speakKana(String kana) {
        if (japaneseVoiceUnavailable) {
            showJapaneseVoiceSetup();
            return;
        }
        if (!japaneseVoiceReady || japaneseTextToSpeech == null) {
            Toast.makeText(this, R.string.tts_initializing, Toast.LENGTH_SHORT).show();
            return;
        }
        int result = japaneseTextToSpeech.speak(
                kana,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "kana-" + System.nanoTime());
        if (result == TextToSpeech.ERROR) {
            Toast.makeText(this, R.string.tts_playback_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void showJapaneseVoiceSetup() {
        Intent installIntent = new Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA);
        AlertDialog.Builder dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.tts_japanese_unavailable_title)
                .setMessage(R.string.tts_japanese_unavailable_message)
                .setNegativeButton(R.string.close, null);
        dialog.setPositiveButton(R.string.tts_install_voice, (view, which) -> {
            try {
                startActivity(installIntent);
            } catch (ActivityNotFoundException exception) {
                Toast.makeText(this, R.string.tts_install_unavailable,
                        Toast.LENGTH_LONG).show();
            }
        });
        dialog.show();
    }

    private void showEnglishVoiceSetup() {
        Intent installIntent = new Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA);
        AlertDialog.Builder dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.tts_english_unavailable_title)
                .setMessage(R.string.tts_english_unavailable_message)
                .setNegativeButton(R.string.close, null);
        dialog.setPositiveButton(R.string.tts_install_voice, (view, which) -> {
            try {
                startActivity(installIntent);
            } catch (ActivityNotFoundException exception) {
                Toast.makeText(this, R.string.tts_install_unavailable,
                        Toast.LENGTH_LONG).show();
            }
        });
        dialog.show();
    }

    @Override
    protected void onDestroy() {
        if (japaneseTextToSpeech != null) {
            japaneseTextToSpeech.stop();
            japaneseTextToSpeech.shutdown();
            japaneseTextToSpeech = null;
        }
        if (englishTextToSpeech != null) {
            englishTextToSpeech.stop();
            englishTextToSpeech.shutdown();
            englishTextToSpeech = null;
        }
        super.onDestroy();
    }
}
