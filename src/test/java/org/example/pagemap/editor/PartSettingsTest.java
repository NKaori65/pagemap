package org.example.pagemap.editor;

import org.example.pagemap.domain.Book;
import org.example.pagemap.domain.StartSide;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PartSettingsTest {

    private static final int FIRST_CHAPTER_TITLE = 3;
    private static final int FIRST_STORY_BODY = 4;
    private static final int SECOND_CHAPTER_TITLE = 6;

    private final BookEditor editor = SpreadTest.sampleEditor();

    private EditorRow row(int index) {
        return editor.rows().get(index);
    }

    @Test
    void ノンブルを見せる設定にすると集計に入る() {
        EditorRow row = row(FIRST_CHAPTER_TITLE);

        editor.changePart(row, editor.partOf(row).withShowsNumber(true));

        assertEquals(18, editor.book().totals().numberedPages());
    }

    @Test
    void 目次に載せない設定にすると目次用の一覧から消える() {
        EditorRow row = row(FIRST_STORY_BODY);

        editor.changePart(row, editor.partOf(row).withInContents(false));

        assertEquals(List.of(new ContentsEntry("2話", 14)), ContentsEntry.listOf(editor.book()));
    }

    @Test
    void 始まる位置をどちらでもにすると知らせが出ない() {
        editor.changePages(row(FIRST_STORY_BODY), "8");
        assertEquals(1, editor.book().layout().notices().size());
        EditorRow row = row(SECOND_CHAPTER_TITLE);

        editor.changePart(row, editor.partOf(row).withStartSide(StartSide.ANY));

        assertEquals(List.of(), editor.book().layout().notices());
    }

    @Test
    void 設定の変更も元に戻せる() {
        Book before = editor.book();
        EditorRow row = row(FIRST_CHAPTER_TITLE);

        editor.changePart(row, editor.partOf(row).withShowsNumber(true));
        editor.undo();

        assertEquals(before, editor.book());
    }
}