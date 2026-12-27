package org.example.pagemap.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.pagemap.editor.BookEditor;

/** 画面全体。左に入力、右に結果を並べる */
public class MainView extends SplitPane {

    private final SettingsPane settings;
    private final PartsPane parts;
    private final SummaryPane summary;
    private final Label error = new Label();

    public MainView(BookEditor editor) {
        settings = new SettingsPane(editor, this::apply);
        parts = new PartsPane(editor, this::apply);
        summary = new SummaryPane(editor, this::apply);

        error.setStyle("-fx-text-fill: #b00020;");
        error.setWrapText(true);
        VBox left = new VBox(12, settings, parts, error);
        left.setPadding(new Insets(12));
        VBox.setVgrow(parts, Priority.ALWAYS);

        setStyle("-fx-font-size: 14px;");
        getItems().addAll(left, summary);
        setDividerPositions(0.55);
        refresh();
    }

    /** 操作を行い、画面をすべて更新する。入力が正しくなければ理由を出す */
    private void apply(Runnable operation) {
        try {
            operation.run();
            error.setText("");
        } catch (IllegalArgumentException e) {
            error.setText(e.getMessage());
        }
        refresh();
    }

    private void refresh() {
        settings.refresh();
        parts.refresh();
        summary.refresh();
    }
}