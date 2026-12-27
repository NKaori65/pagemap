package org.example.pagemap.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.example.pagemap.domain.Book;
import org.example.pagemap.domain.Part;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** 本をJSONファイルに保存し、読み込む */
public class BookStorage {

    private static final int VERSION = 1;

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /** ファイルの中身。versionは保存の形が変わったときに見分けるための番号 */
    private record BookFile(int version, Book book) {
    }

    /** 書いている途中で止まっても元のファイルが壊れないよう、別のファイルに書いてから置き換える */
    public void save(Path path, Book book) throws IOException {
        Path temporary = path.resolveSibling(path.getFileName() + ".tmp");
        Files.writeString(temporary, gson.toJson(new BookFile(VERSION, book)));
        Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
    }

    public Book load(Path path) throws IOException {
        BookFile file = parse(Files.readString(path));
        if (file == null || file.version() != VERSION) {
            throw new BookFileException("このアプリで保存したファイルではありません");
        }
        if (!isComplete(file.book())) {
            throw new BookFileException("ファイルの中身が足りません");
        }
        return file.book();
    }

    private BookFile parse(String json) throws BookFileException {
        try {
            return gson.fromJson(json, BookFile.class);
        } catch (RuntimeException e) {
            throw new BookFileException("ファイルの中身が正しくありません", e);
        }
    }

    private boolean isComplete(Book book) {
        return book != null && book.title() != null && book.binding() != null && book.numbering() != null
                && book.parts().stream().allMatch(this::isComplete);
    }

    private boolean isComplete(Part part) {
        return part.name() != null && part.type() != null && part.startSide() != null;
    }
}