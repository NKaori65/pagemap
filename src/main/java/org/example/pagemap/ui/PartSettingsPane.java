package org.example.pagemap.ui;

import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import org.example.pagemap.domain.Part;
import org.example.pagemap.domain.StartSide;
import org.example.pagemap.editor.BookEditor;
import org.example.pagemap.editor.EditorRow;

import java.util.function.Consumer;

/** 選んだ部品の設定の欄。話の見出しを選んでいるときは変えられない */
public class PartSettingsPane extends FlowPane {

    private final BookEditor editor;
    private final Consumer<Runnable> apply;
    private final CheckBox showsNumber = new CheckBox("ノンブルを見せる");
    private final CheckBox inContents = new CheckBox("目次に載せる");
    private final ComboBox<StartSide> startSide = new ComboBox<>();
    private EditorRow row;

    public PartSettingsPane(BookEditor editor, Consumer<Runnable> apply) {
        super(12, 8);
        this.editor = editor;
        this.apply = apply;

        startSide.getItems().addAll(StartSide.values());
        startSide.setConverter(SettingsPane.labels(value -> switch (value) {
            case LEFT -> "左から始める";
            case RIGHT -> "右から始める";
            case ANY -> "どちらでも";
        }));

        showsNumber.setOnAction(event -> change(partOfRow().withShowsNumber(showsNumber.isSelected())));
        inContents.setOnAction(event -> change(partOfRow().withInContents(inContents.isSelected())));
        startSide.setOnAction(event -> commitStartSide());

        getChildren().addAll(new Label("選んだ部品の設定"), showsNumber, inContents, startSide);
        show(null);
    }

    /** 選んだ行の設定を出す。選んでいないときはnull */
    public void show(EditorRow selected) {
        row = selected == null || selected.isStoryHeader() ? null : selected;
        setDisable(row == null);
        if (row == null) {
            return;
        }
        Part part = partOfRow();
        showsNumber.setSelected(part.showsNumber());
        inContents.setSelected(part.inContents());
        startSide.setValue(part.startSide());
    }

    private void commitStartSide() {
        StartSide value = startSide.getValue();
        if (row != null && value != partOfRow().startSide()) {
            change(partOfRow().withStartSide(value));
        }
    }

    private Part partOfRow() {
        return editor.partOf(row);
    }

    private void change(Part changed) {
        EditorRow target = row;
        apply.accept(() -> editor.changePart(target, changed));
    }
}