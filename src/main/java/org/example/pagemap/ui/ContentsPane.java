package org.example.pagemap.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.pagemap.editor.BookEditor;
import org.example.pagemap.editor.ContentsEntry;

/** 目次用の一覧。まとめてコピーできる */
public class ContentsPane extends VBox {

    private final BookEditor editor;
    private final TableView<ContentsEntry> table = new TableView<>();
    private final Button copy = new Button("コピー");
    private final Label copied = new Label();

    public ContentsPane(BookEditor editor) {
        super(8);
        this.editor = editor;

        table.getColumns().add(PartsPane.column("名前", 260, ContentsEntry::name));
        table.getColumns().add(PartsPane.column("ノンブル", 80, entry -> String.valueOf(entry.number())));
        table.setPlaceholder(new Label("目次に載せる部品がありません"));
        VBox.setVgrow(table, Priority.ALWAYS);
        copy.setOnAction(event -> copyToClipboard());

        setPadding(new Insets(12));
        getChildren().addAll(table, new FlowPane(8, 8, copy, copied));
    }

    public void refresh() {
        table.getItems().setAll(ContentsEntry.listOf(editor.book()));
        copy.setDisable(table.getItems().isEmpty());
        copied.setText("");
    }

    private void copyToClipboard() {
        ClipboardContent content = new ClipboardContent();
        content.putString(ContentsEntry.toText(table.getItems()));
        Clipboard.getSystemClipboard().setContent(content);
        copied.setText("コピーしました");
    }
}