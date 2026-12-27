package org.example.pagemap.storage;

import org.example.pagemap.domain.Binding;
import org.example.pagemap.domain.Book;
import org.example.pagemap.domain.Numbering;
import org.example.pagemap.domain.PartType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookStorageTest {

    @TempDir
    Path folder;

    private final BookStorage storage = new BookStorage();

    private Book sampleBook() {
        Book book = Book.empty().withTitle("短編集").withBinding(Binding.LEFT_BOUND)
                .withNumbering(new Numbering(3)).withUnit(8);
        return book.add(book.newSingle(PartType.TITLE_PAGE))
                .add(book.newStory("1話"))
                .add(book.newSingle(PartType.COLOPHON));
    }

    private void assertCannotLoad(String json) throws IOException {
        Path path = folder.resolve("broken.json");
        Files.writeString(path, json);

        assertThrows(BookFileException.class, () -> storage.load(path));
    }

    @Test
    void 保存して開き直すと同じ本になる() throws IOException {
        Path path = folder.resolve("短編集.json");

        storage.save(path, sampleBook());

        assertEquals(sampleBook(), storage.load(path));
    }

    @Test
    void 部品がない本も保存できる() throws IOException {
        Path path = folder.resolve("empty.json");

        storage.save(path, Book.empty());

        assertEquals(Book.empty(), storage.load(path));
    }

    @Test
    void 上書き保存できる() throws IOException {
        Path path = folder.resolve("book.json");
        storage.save(path, Book.empty());

        storage.save(path, sampleBook());

        assertEquals(sampleBook(), storage.load(path));
    }

    @Test
    void 壊れたJSONは読めない() throws IOException {
        assertCannotLoad("{\"version\": 1, \"book\": {");
    }

    @Test
    void 空のファイルは読めない() throws IOException {
        assertCannotLoad("");
    }

    @Test
    void 別のアプリのJSONは読めない() throws IOException {
        assertCannotLoad("{\"name\": \"別のアプリ\"}");
    }

    @Test
    void 中身が足りないファイルは読めない() throws IOException {
        assertCannotLoad("{\"version\": 1}");
        assertCannotLoad("{\"version\": 1, \"book\": {}}");
        assertCannotLoad("{\"version\": 1, \"book\": {\"title\": \"\", \"sections\": [], \"unit\": 4}}");
    }

    @Test
    void ページ数が範囲の外のファイルは読めない() throws IOException {
        Path path = folder.resolve("book.json");
        storage.save(path, sampleBook());

        assertCannotLoad(Files.readString(path).replaceFirst("\"pages\": 1", "\"pages\": 0"));
    }

    @Test
    void ファイルがなければエラー() {
        assertThrows(IOException.class, () -> storage.load(folder.resolve("none.json")));
    }
}