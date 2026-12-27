package org.example.pagemap.editor;

import org.example.pagemap.domain.Book;
import org.example.pagemap.storage.BookStorage;
import org.example.pagemap.storage.LastBook;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** 編集中の本と、その保存先を持つ。最後の状態は決まったフォルダに残し、次に起動したときに戻す */
public class BookSession {

    private final BookStorage storage = new BookStorage();
    private final LastBook lastBook;
    private final Path lastPathFile;
    private final BookEditor editor;
    private Path path;

    /** folderは、最後の状態を残すフォルダ。残した本が読めないときは例外を出し、次に作ると部品がない本になる */
    public BookSession(Path folder) throws IOException {
        lastBook = new LastBook(folder.resolve("last.json"));
        lastPathFile = folder.resolve("last-path.txt");
        Book book = lastBook.load();
        editor = new BookEditor(book, loadSaved());
    }

    public BookEditor editor() {
        return editor;
    }

    /** 保存先のファイル。まだ決めていなければnull */
    public Path path() {
        return path;
    }

    /** 今の状態を、次に起動したときのために残す */
    public void keep() throws IOException {
        lastBook.save(editor.book());
        Files.writeString(lastPathFile, path == null ? "" : path.toString());
    }

    public void newBook() throws IOException {
        editor.open(Book.empty());
        path = null;
        keep();
    }

    /** 読めないファイルなら例外を出し、今の本は変えない */
    public void open(Path file) throws IOException {
        editor.open(storage.load(file));
        path = file;
        keep();
    }

    public void saveAs(Path file) throws IOException {
        storage.save(file, editor.book());
        path = file;
        editor.markSaved();
        keep();
    }

    /** 今の保存先に上書きする。保存先が決まっているときだけ使う */
    public void save() throws IOException {
        saveAs(path);
    }

    /** 前の保存先と、そこに保存してある本を読む。読めなければ、保存先が決まっていない状態にする */
    private Book loadSaved() {
        try {
            String text = Files.exists(lastPathFile) ? Files.readString(lastPathFile) : "";
            if (!text.isEmpty()) {
                Path file = Path.of(text);
                Book saved = storage.load(file);
                path = file;
                return saved;
            }
        } catch (IOException e) {
            path = null;
        }
        return Book.empty();
    }
}