package org.example.pagemap.storage;

import org.example.pagemap.domain.Book;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LastBookTest {

    @TempDir
    Path folder;

    private final Book book = Book.empty().withTitle("短編集").add(Book.empty().newStory("1話"));

    @Test
    void 初めて起動したときは部品がない本になる() throws IOException {
        assertEquals(Book.empty(), new LastBook(folder.resolve("last.json")).load());
    }

    @Test
    void フォルダがなくても残せて次に読み込める() throws IOException {
        Path file = folder.resolve("pagemap").resolve("last.json");

        new LastBook(file).save(book);

        assertEquals(book, new LastBook(file).load());
    }

    @Test
    void 読めないファイルは別の名前で残す() throws IOException {
        Path file = folder.resolve("last.json");
        Files.writeString(file, "壊れた中身");
        LastBook lastBook = new LastBook(file);

        assertThrows(BookFileException.class, lastBook::load);

        assertEquals("壊れた中身", Files.readString(folder.resolve("broken-last.json")));
        assertEquals(Book.empty(), lastBook.load());
    }
}