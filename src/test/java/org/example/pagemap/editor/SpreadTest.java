package org.example.pagemap.editor;

import org.example.pagemap.domain.Binding;
import org.example.pagemap.domain.Book;
import org.example.pagemap.domain.PartType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpreadTest {

    private static final int FIRST_STORY_BODY = 4;
    private static final int SECOND_STORY_BODY = 7;

    /** 仕様書10-1の基準の例 */
    private BookEditor sampleEditor() {
        BookEditor editor = new BookEditor();
        editor.addPart(PartType.TITLE_PAGE, null);
        editor.addPart(PartType.CONTENTS, null);
        editor.addStory(null);
        editor.addStory(null);
        editor.addPart(PartType.COLOPHON, null);
        editor.changePages(editor.rows().get(FIRST_STORY_BODY), "9");
        editor.changePages(editor.rows().get(SECOND_STORY_BODY), "8");
        return editor;
    }

    private List<Spread> spreadsOf(BookEditor editor) {
        return Spread.listOf(editor.book());
    }

    @Test
    void 最初は表1だけで次は表2と1ページ目() {
        List<Spread> spreads = spreadsOf(sampleEditor());

        assertEquals(14, spreads.size());
        assertEquals(new Spread(SpreadPage.cover("表1"), null), spreads.get(0));
        assertEquals(new Spread(new SpreadPage("本扉", PartType.TITLE_PAGE, "(1)", false), SpreadPage.cover("表2")),
                spreads.get(1));
    }

    @Test
    void 最後は奥付と表3で次は表4だけ() {
        List<Spread> spreads = spreadsOf(sampleEditor());

        assertEquals(new Spread(SpreadPage.cover("表3"), new SpreadPage("奥付", PartType.COLOPHON, "(22)", false)),
                spreads.get(12));
        assertEquals(new Spread(null, SpreadPage.cover("表4")), spreads.get(13));
    }

    @Test
    void 見せるノンブルはそのまま見せないノンブルはかっこ書き() {
        Spread spread = spreadsOf(sampleEditor()).get(7);

        assertEquals("(13)", spread.left().number());
        assertEquals("12", spread.right().number());
    }

    @Test
    void 左綴じは左右が逆になる() {
        BookEditor editor = sampleEditor();
        editor.changeBinding(Binding.LEFT_BOUND);

        Spread spread = spreadsOf(editor).get(1);

        assertEquals("表2", spread.left().name());
        assertEquals("本扉", spread.right().name());
    }

    @Test
    void 合計が奇数なら表3の隣に1ページ不足と出す() {
        BookEditor editor = sampleEditor();
        editor.changePages(editor.rows().get(FIRST_STORY_BODY), "8");
        List<Spread> spreads = spreadsOf(editor);

        assertEquals(new Spread(SpreadPage.cover("表3"), SpreadPage.missing()), spreads.get(12));
    }

    @Test
    void 右に来た章扉に印がつく() {
        BookEditor editor = sampleEditor();
        editor.changePages(editor.rows().get(FIRST_STORY_BODY), "8");

        Spread spread = spreadsOf(editor).get(7);

        assertEquals(new SpreadPage("2話の章扉", PartType.CHAPTER_TITLE, "(12)", true), spread.right());
        assertEquals(new SpreadPage("2話", PartType.BODY, "13", false), spread.left());
    }

    @Test
    void 部品がなければ表紙だけになる() {
        assertEquals(List.of(
                new Spread(SpreadPage.cover("表1"), null),
                new Spread(SpreadPage.cover("表3"), SpreadPage.cover("表2")),
                new Spread(null, SpreadPage.cover("表4"))), Spread.listOf(Book.empty()));
    }
}