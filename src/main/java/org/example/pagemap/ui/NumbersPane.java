package org.example.pagemap.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.pagemap.editor.BookEditor;
import org.example.pagemap.editor.NumberRow;

/** 開始ノンブルの一覧。Wordのファイルごとに設定する番号を見る */
public class NumbersPane extends VBox {

    private final BookEditor editor;
    private final TableView<NumberRow> table = new TableView<>();

    public NumbersPane(BookEditor editor) {
        super(8);
        this.editor = editor;

        table.getColumns().add(PartsPane.column("部品", 160, NumberRow::name));
        table.getColumns().add(PartsPane.column("種類", 80, NumberRow::type));
        table.getColumns().add(PartsPane.column("開始", 60, row -> String.valueOf(row.first())));
        table.getColumns().add(PartsPane.column("終了", 60, row -> String.valueOf(row.last())));
        table.getColumns().add(PartsPane.column("左右", 60, NumberRow::side));
        table.getColumns().add(PartsPane.column("ページ数", 80, row -> String.valueOf(row.pages())));
        table.setPlaceholder(new Label("部品がありません"));
        VBox.setVgrow(table, Priority.ALWAYS);

        setPadding(new Insets(12));
        getChildren().add(table);
    }

    public void refresh() {
        table.getItems().setAll(NumberRow.listOf(editor.book()));
    }
}