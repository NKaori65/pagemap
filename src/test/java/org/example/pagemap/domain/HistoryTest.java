package org.example.pagemap.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HistoryTest {

    private final Book book = BookTest.sampleBook();
    private final History history = new History(book);

    @Test
    void 初めは戻すものがない() {
        assertEquals(false, history.canUndo());

        history.undo();

        assertEquals(book, history.current());
    }

    @Test
    void 並べ替えを元に戻せる() {
        history.update(book.moveUp(3));

        history.undo();

        assertEquals(book, history.current());
        assertEquals(false, history.canUndo());
    }

    @Test
    void 話の削除を元に戻せる() {
        history.update(book.remove(2));

        history.undo();

        assertEquals(book, history.current());
    }

    @Test
    void 変わらない操作は履歴に残さない() {
        history.update(book.moveUp(0));

        assertEquals(false, history.canUndo());
    }

    @Test
    void 戻せるのは50回まで() {
        for (int i = 1; i <= 51; i++) {
            history.update(book.withTitle("書名" + i));
        }
        int count = 0;
        while (history.canUndo()) {
            history.undo();
            count++;
        }

        assertEquals(50, count);
        assertEquals("書名1", history.current().title());
    }

    @Test
    void 新しい本に入れ替えると履歴が消える() {
        history.update(book.moveUp(3));

        history.reset(Book.empty());

        assertEquals(Book.empty(), history.current());
        assertEquals(false, history.canUndo());
        assertEquals(false, history.hasUnsavedChanges());
    }

    @Test
    void 保存していない変更があるかわかる() {
        assertEquals(false, history.hasUnsavedChanges());

        history.update(book.moveUp(3));
        assertEquals(true, history.hasUnsavedChanges());

        history.markSaved();
        assertEquals(false, history.hasUnsavedChanges());
        assertEquals(true, history.canUndo());

        history.undo();
        assertEquals(true, history.hasUnsavedChanges());
    }
}