package org.example.pagemap.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.pagemap.editor.BookSession;

import java.io.IOException;
import java.nio.file.Path;

public class PageMapApp extends Application {

    private static final Path LAST_FOLDER = Path.of(System.getProperty("user.home"), ".pagemap");

    @Override
    public void start(Stage stage) throws IOException {
        BookSession session;
        String message = "";
        try {
            session = new BookSession(LAST_FOLDER);
        } catch (IOException e) {
            message = "前の内容を読み込めませんでした: " + e.getMessage();
            session = new BookSession(LAST_FOLDER);
        }

        stage.setTitle("ページ把握アプリ");
        stage.setScene(new Scene(new MainView(session, message), 1100, 700));
        stage.show();
    }
}