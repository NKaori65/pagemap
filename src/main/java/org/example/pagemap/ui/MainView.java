package org.example.pagemap.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.pagemap.domain.Book;
import org.example.pagemap.editor.BookEditor;
import org.example.pagemap.storage.LastBook;

import java.io.IOException;

/** 画面全体。左に入力、右に結果を並べる */
public class MainView extends SplitPane {

    private final BookEditor editor;
    private final LastBook lastBook;
    private final SettingsPane settings;
    private final PartsPane parts;
    private final SummaryPane summary;
    private final SpreadsPane spreads;
    private final NumbersPane numbers;
    private final ContentsPane contents;
    private final Label error = new Label();

    public MainView(BookEditor editor, LastBook lastBook, String firstMessage) {
        this.editor = editor;
        this.lastBook = lastBook;
        settings = new SettingsPane(editor, this::apply);
        parts = new PartsPane(editor, this::apply);
        summary = new SummaryPane(editor, this::apply);
        spreads = new SpreadsPane(editor);
        numbers = new NumbersPane(editor);
        contents = new ContentsPane(editor);

        error.setText(firstMessage);
        error.setStyle("-fx-text-fill: #b00020;");
        error.setWrapText(true);
        VBox left = new VBox(12, settings, parts, error);
        left.setPadding(new Insets(12));
        VBox.setVgrow(parts, Priority.ALWAYS);
        TabPane tabs = new TabPane(new Tab("見開き", spreads), new Tab("開始ノンブル", numbers), new Tab("目次用", contents));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox right = new VBox(summary, tabs);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        setStyle("-fx-font-size: 14px;");
        getItems().addAll(left, right);
        setDividerPositions(0.45);
        refresh();
    }

    /** 操作を行い、変わっていれば残し、画面をすべて更新する。入力が正しくなければ理由を出す */
    private void apply(Runnable operation) {
        Book before = editor.book();
        try {
            operation.run();
            error.setText("");
        } catch (IllegalArgumentException e) {
            error.setText(e.getMessage());
        }
        if (!editor.book().equals(before)) {
            keep();
        }
        refresh();
    }

    private void keep() {
        try {
            lastBook.save(editor.book());
        } catch (IOException e) {
            error.setText("今の内容を残せませんでした。アプリを閉じると消えます: " + e.getMessage());
        }
    }

    private void refresh() {
        settings.refresh();
        parts.refresh();
        summary.refresh();
        spreads.refresh();
        numbers.refresh();
        contents.refresh();
    }
}