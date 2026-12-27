package org.example.pagemap.storage;

import org.example.pagemap.domain.Book;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** 最後に入力していた本を残しておき、次に起動したときに読み込む */
public class LastBook {

    private final Path file;
    private final BookStorage storage = new BookStorage();

    public LastBook(Path file) {
        this.file = file;
    }

    public void save(Book book) throws IOException {
        Files.createDirectories(file.getParent());
        storage.save(file, book);
    }

    /** まだ何も残していなければ、部品がない本を返す。読めないファイルは、上書きで消えないよう別の名前で残す */
    public Book load() throws IOException {
        if (Files.notExists(file)) {
            return Book.empty();
        }
        try {
            return storage.load(file);
        } catch (IOException e) {
            Files.move(file, file.resolveSibling("broken-" + file.getFileName()), StandardCopyOption.REPLACE_EXISTING);
            throw e;
        }
    }
}