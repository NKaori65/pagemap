package org.example.pagemap.ui;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.pagemap.domain.PartType;
import org.example.pagemap.editor.BookEditor;
import org.example.pagemap.editor.EditorRow;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/** 部品の一覧と、操作のボタン */
public class PartsPane extends VBox {

    private static final int NONE = -1;

    private final BookEditor editor;
    private final Consumer<Runnable> apply;
    private final TableView<EditorRow> table = new TableView<>();
    private final PartSettingsPane partSettings;
    private final Button undo = new Button("元に戻す");
    private final Button reset = new Button("リセット");
    private int sectionToSelect = NONE;
    private boolean refreshing;

    public PartsPane(BookEditor editor, Consumer<Runnable> apply) {
        super(8);
        this.editor = editor;
        this.apply = apply;
        partSettings = new PartSettingsPane(editor, apply);

        TableColumn<EditorRow, String> name = column("名前", 260, EditorRow::name);
        name.setCellFactory(column -> new NameCell());
        editable(name, editor::rename);
        TableColumn<EditorRow, String> type = column("種類", 100, EditorRow::type);
        type.setEditable(false);
        TableColumn<EditorRow, String> pages = column("ページ数", 100, row -> String.valueOf(row.pages()));
        pages.setCellFactory(TextFieldTableCell.forTableColumn());
        editable(pages, editor::changePages);

        table.getColumns().add(name);
        table.getColumns().add(type);
        table.getColumns().add(pages);
        table.setEditable(true);
        table.setPlaceholder(new Label("「話を追加」か「部品を追加」を押してください"));
        table.getSelectionModel().selectedItemProperty().addListener((property, before, row) -> {
            if (!refreshing) {
                partSettings.show(row);
            }
        });
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(table, partSettings, buttons());
    }

    public void refresh() {
        refreshing = true;
        int selected = table.getSelectionModel().getSelectedIndex();
        List<EditorRow> rows = editor.rows();
        table.getItems().setAll(rows);
        table.refresh();
        undo.setDisable(!editor.canUndo());
        reset.setDisable(!editor.canReset());

        boolean moved = sectionToSelect != NONE;
        int next = moved ? firstRowOf(sectionToSelect) : Math.min(selected, rows.size() - 1);
        sectionToSelect = NONE;
        if (next >= 0) {
            table.getSelectionModel().select(next);
            if (moved) {
                table.scrollTo(next);
            }
        }
        refreshing = false;
        partSettings.show(selectedRow());
    }

    private FlowPane buttons() {
        Button addStory = new Button("話を追加");
        addStory.setOnAction(event -> apply.accept(() -> sectionToSelect = editor.addStory(selectedRow())));

        MenuButton addPart = new MenuButton("部品を追加");
        for (PartType type : PartType.values()) {
            MenuItem item = new MenuItem(type.label());
            item.setOnAction(event -> apply.accept(() -> sectionToSelect = editor.addPart(type, selectedRow())));
            addPart.getItems().add(item);
        }

        Button delete = rowButton("削除", editor::delete);
        Button up = rowButton("上へ", row -> sectionToSelect = editor.moveUp(row));
        Button down = rowButton("下へ", row -> sectionToSelect = editor.moveDown(row));
        undo.setOnAction(event -> apply.accept(editor::undo));
        reset.setOnAction(event -> apply.accept(editor::reset));
        return new FlowPane(8, 8, addStory, addPart, delete, up, down, undo, reset);
    }

    /** 行を選んでいるときだけ押せるボタンを作る */
    private Button rowButton(String text, Consumer<EditorRow> operation) {
        Button button = new Button(text);
        button.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        button.setOnAction(event -> {
            EditorRow row = selectedRow();
            apply.accept(() -> operation.accept(row));
        });
        return button;
    }

    private EditorRow selectedRow() {
        return table.getSelectionModel().getSelectedItem();
    }

    private int firstRowOf(int sectionIndex) {
        List<EditorRow> rows = table.getItems();
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).sectionIndex() == sectionIndex) {
                return i;
            }
        }
        return NONE;
    }

    static <R> TableColumn<R, String> column(String title, double width, Function<R, String> value) {
        TableColumn<R, String> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setSortable(false);
        column.setReorderable(false);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        return column;
    }

    private void editable(TableColumn<EditorRow, String> column, BiConsumer<EditorRow, String> change) {
        column.setOnEditCommit(event -> {
            EditorRow row = event.getRowValue();
            String text = event.getNewValue();
            apply.accept(() -> change.accept(row, text));
        });
    }
}