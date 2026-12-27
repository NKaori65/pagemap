package org.example.pagemap.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.pagemap.domain.Book;
import org.example.pagemap.editor.BookEditor;
import org.example.pagemap.storage.LastBook;

import java.io.IOException;
import java.nio.file.Path;

public class PageMapApp extends Application {

    private static final Path LAST_FILE = Path.of(System.getProperty("user.home"), ".pagemap", "last.json");

    @Override
    public void start(Stage stage) {
        LastBook lastBook = new LastBook(LAST_FILE);
        Book book = Book.empty();
        String message = "";
        try {
            book = lastBook.load();
        } catch (IOException e) {
            message = "前の内容を読み込めませんでした: " + e.getMessage();
        }

        stage.setTitle("ページ把握アプリ");
        stage.setScene(new Scene(new MainView(new BookEditor(book), lastBook, message), 1100, 700));
        stage.show();
    }
}