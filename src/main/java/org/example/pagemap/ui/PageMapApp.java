package org.example.pagemap.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.pagemap.editor.BookEditor;

public class PageMapApp extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("ページ把握アプリ");
        stage.setScene(new Scene(new MainView(new BookEditor()), 1100, 700));
        stage.show();
    }
}