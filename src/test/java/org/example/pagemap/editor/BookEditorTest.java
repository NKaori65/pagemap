package org.example.pagemap.editor;

import org.example.pagemap.domain.Binding;
import org.example.pagemap.domain.Book;
import org.example.pagemap.domain.PartType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookEditorTest {

    private final BookEditor editor = new BookEditor();

    private List<String> names() {
        return editor.rows().stream().map(EditorRow::name).toList();
    }

    private EditorRow row(int index) {
        return editor.rows().get(index);
    }

    @Test
    void 話は見出しと中の部品の行になる() {
        editor.addPart(PartType.TITLE_PAGE, null);
        editor.addStory(null);

        assertEquals(List.of(
                new EditorRow(0, 0, false, "本扉", "本扉", 1),
                new EditorRow(1, EditorRow.STORY_HEADER, true, "1話", "話", 2),
                new EditorRow(1, 0, true, "1話の章扉", "章扉", 1),
                new EditorRow(1, 1, true, "1話", "本文", 1)), editor.rows());
    }

    @Test
    void 選んだ行のまとまりの後ろに足す() {
        editor.addStory(null);
        editor.addPart(PartType.COLOPHON, null);

        int index = editor.addPart(PartType.AFTERWORD, row(1));

        assertEquals(1, index);
        assertEquals(List.of("1話", "1話の章扉", "1話", "あとがき", "奥付"), names());
    }

    @Test
    void 話の名前は使っていない番号になる() {
        editor.addStory(null);
        editor.addStory(null);
        editor.delete(row(0));

        editor.addStory(null);

        assertEquals(List.of("2話", "3話"),
                editor.rows().stream().filter(EditorRow::isStoryHeader).map(EditorRow::name).toList());
    }

    @Test
    void 見出しを消すと話ごと消え部品を消すとその部品だけ消える() {
        editor.addStory(null);
        editor.addStory(null);

        editor.delete(row(1));
        assertEquals(List.of("1話", "1話", "2話", "2話の章扉", "2話"), names());

        editor.delete(row(0));
        assertEquals(List.of("2話", "2話の章扉", "2話"), names());
    }

    @Test
    void 動かしたあとの位置を返す() {
        editor.addPart(PartType.TITLE_PAGE, null);
        editor.addPart(PartType.CONTENTS, null);

        assertEquals(0, editor.moveUp(row(1)));
        assertEquals(List.of("目次", "本扉"), names());
        assertEquals(0, editor.moveUp(row(0)));
        assertEquals(1, editor.moveDown(row(0)));
        assertEquals(1, editor.moveDown(row(1)));
        assertEquals(List.of("本扉", "目次"), names());
    }

    @Test
    void 話の名前を変えると章扉と本文の名前も変わる() {
        editor.addStory(null);

        editor.rename(row(0), "春の夜");

        assertEquals(List.of("春の夜", "春の夜の章扉", "春の夜"), names());
    }

    @Test
    void 部品の名前だけを変えられる() {
        editor.addStory(null);

        editor.rename(row(1), "飾り扉");

        assertEquals(List.of("1話", "飾り扉", "1話"), names());
    }

    @Test
    void 空の名前にはできない() {
        editor.addStory(null);

        assertThrows(IllegalArgumentException.class, () -> editor.rename(row(0), "　"));
    }

    @Test
    void ページ数は全角の数字でも入力できる() {
        editor.addStory(null);

        editor.changePages(row(2), "9");
        assertEquals(9, row(2).pages());

        editor.changePages(row(2), "１２");
        assertEquals(12, row(2).pages());
    }

    @Test
    void 使えないページ数はエラーになり元の値のまま() {
        editor.addStory(null);

        for (String text : List.of("0", "-1", "1000", "九", "")) {
            assertThrows(IllegalArgumentException.class, () -> editor.changePages(row(2), text));
        }
        assertEquals(1, row(2).pages());
    }

    @Test
    void 話の見出しのページ数は変えられない() {
        editor.addStory(null);

        assertThrows(IllegalArgumentException.class, () -> editor.changePages(row(0), "9"));
    }

    @Test
    void 設定を変えられる() {
        editor.changeTitle("短編集");
        editor.changeBinding(Binding.LEFT_BOUND);
        editor.changeStart("3");
        editor.changeUnit(8);

        assertEquals("短編集", editor.book().title());
        assertEquals(Binding.LEFT_BOUND, editor.book().binding());
        assertEquals(3, editor.book().numbering().start());
        assertEquals(8, editor.book().unit());
        assertThrows(IllegalArgumentException.class, () -> editor.changeStart("0"));
    }

    @Test
    void 元に戻せる() {
        editor.addStory(null);
        assertEquals(true, editor.canUndo());

        editor.undo();

        assertEquals(Book.empty(), editor.book());
        assertEquals(false, editor.canUndo());
    }
    @Test
    void リセットすると部品も設定も初めの状態になる() {
        assertEquals(false, editor.canReset());
        editor.changeTitle("短編集");
        editor.addStory(null);
        Book before = editor.book();
        assertEquals(true, editor.canReset());

        editor.reset();
        assertEquals(Book.empty(), editor.book());

        editor.undo();
        assertEquals(before, editor.book());
    }

    @Test
    void 前の本から始められる() {
        Book book = Book.empty().withTitle("短編集");

        BookEditor restored = new BookEditor(book);

        assertEquals(book, restored.book());
        assertEquals(false, restored.canUndo());
    }
}