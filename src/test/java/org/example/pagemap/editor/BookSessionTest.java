package org.example.pagemap.editor;

import org.example.pagemap.domain.Book;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookSessionTest {

    @TempDir
    Path folder;

    private BookSession start() throws IOException {
        return new BookSession(folder.resolve("last"));
    }

    @Test
    void 初めは保存先がなく未保存の変更もない() throws IOException {
        BookSession session = start();

        assertNull(session.path());
        assertEquals(false, session.editor().hasUnsavedChanges());
    }

    @Test
    void 名前をつけて保存すると未保存の変更がなくなる() throws IOException {
        BookSession session = start();
        session.editor().addStory(null);
        assertEquals(true, session.editor().hasUnsavedChanges());

        session.saveAs(folder.resolve("短編集.json"));

        assertEquals(folder.resolve("短編集.json"), session.path());
        assertEquals(false, session.editor().hasUnsavedChanges());
    }

    @Test
    void 新規のあとに保存した本を開ける() throws IOException {
        BookSession session = start();
        session.editor().addStory(null);
        Book saved = session.editor().book();
        Path file = folder.resolve("短編集.json");
        session.saveAs(file);

        session.newBook();
        assertEquals(Book.empty(), session.editor().book());
        assertNull(session.path());

        session.open(file);
        assertEquals(saved, session.editor().book());
        assertEquals(file, session.path());
        assertEquals(false, session.editor().canUndo());
    }

    @Test
    void 上書き保存は同じファイルに書く() throws IOException {
        BookSession session = start();
        Path file = folder.resolve("短編集.json");
        session.saveAs(file);
        session.editor().addStory(null);

        session.save();
        session.newBook();
        session.open(file);

        assertEquals(1, session.editor().book().sections().size());
    }

    @Test
    void 読めないファイルを開いても今の本は変わらない() throws IOException {
        BookSession session = start();
        session.editor().addStory(null);
        Book before = session.editor().book();
        Path broken = folder.resolve("broken.json");
        Files.writeString(broken, "壊れた中身");

        assertThrows(IOException.class, () -> session.open(broken));

        assertEquals(before, session.editor().book());
        assertNull(session.path());
    }

    @Test
    void 起動し直しても保存先と未保存の変更がわかる() throws IOException {
        BookSession session = start();
        Path file = folder.resolve("短編集.json");
        session.saveAs(file);
        assertEquals(false, start().editor().hasUnsavedChanges());

        session.editor().addStory(null);
        session.keep();
        BookSession restarted = start();

        assertEquals(session.editor().book(), restarted.editor().book());
        assertEquals(file, restarted.path());
        assertEquals(true, restarted.editor().hasUnsavedChanges());
    }

    @Test
    void 保存先のファイルが消えていたら保存先がない状態になる() throws IOException {
        BookSession session = start();
        session.editor().addStory(null);
        Path file = folder.resolve("短編集.json");
        session.saveAs(file);
        Files.delete(file);

        BookSession restarted = start();

        assertNull(restarted.path());
        assertEquals(1, restarted.editor().book().sections().size());
        assertEquals(true, restarted.editor().hasUnsavedChanges());
    }
}