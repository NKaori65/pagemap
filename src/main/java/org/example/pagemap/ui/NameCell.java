package org.example.pagemap.ui;

import javafx.geometry.Insets;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.util.converter.DefaultStringConverter;
import org.example.pagemap.editor.EditorRow;

import java.util.List;

/** 名前の欄。話の中の部品は字下げする */
class NameCell extends TextFieldTableCell<EditorRow, String> {

    NameCell() {
        super(new DefaultStringConverter());
    }

    @Override
    public void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        setPadding(new Insets(4, 4, 4, !empty && isInsideStory() ? 32 : 8));
    }

    private boolean isInsideStory() {
        List<EditorRow> rows = getTableView().getItems();
        int index = getIndex();
        if (index < 0 || index >= rows.size()) {
            return false;
        }
        EditorRow row = rows.get(index);
        return row.inStory() && !row.isStoryHeader();
    }
}