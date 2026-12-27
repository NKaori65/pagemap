package org.example.pagemap.ui;

import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;
import org.example.pagemap.domain.Binding;
import org.example.pagemap.domain.Book;
import org.example.pagemap.editor.BookEditor;

import java.util.function.Consumer;
import java.util.function.Function;

/** 本全体の設定の欄 */
public class SettingsPane extends GridPane {

    private final BookEditor editor;
    private final Consumer<Runnable> apply;
    private final TextField title = new TextField();
    private final TextField start = new TextField();
    private final ComboBox<Binding> binding = new ComboBox<>();
    private final ComboBox<Integer> unit = new ComboBox<>();

    public SettingsPane(BookEditor editor, Consumer<Runnable> apply) {
        this.editor = editor;
        this.apply = apply;

        binding.getItems().addAll(Binding.values());
        binding.setConverter(labels(value -> value == Binding.RIGHT_BOUND ? "右綴じ" : "左綴じ"));
        unit.getItems().addAll(Book.UNITS);
        unit.setConverter(labels(value -> value + "の倍数"));
        start.setPrefColumnCount(5);

        onCommit(title, this::commitTitle);
        onCommit(start, this::commitStart);
        binding.setOnAction(event -> commitBinding());
        unit.setOnAction(event -> commitUnit());

        setHgap(8);
        setVgap(8);
        add(new Label("書名"), 0, 0);
        add(title, 1, 0, 3, 1);
        add(new Label("綴じ方向"), 0, 1);
        add(binding, 1, 1);
        add(new Label("ノンブルの開始番号"), 2, 1);
        add(start, 3, 1);
        add(new Label("そろえる単位"), 0, 2);
        add(unit, 1, 2);
    }

    public void refresh() {
        Book book = editor.book();
        title.setText(book.title());
        start.setText(String.valueOf(book.numbering().start()));
        binding.setValue(book.binding());
        unit.setValue(book.unit());
    }

    private void commitTitle() {
        String text = title.getText();
        if (!text.equals(editor.book().title())) {
            apply.accept(() -> editor.changeTitle(text));
        }
    }

    private void commitStart() {
        String text = start.getText();
        if (!text.equals(String.valueOf(editor.book().numbering().start()))) {
            apply.accept(() -> editor.changeStart(text));
        }
    }

    private void commitBinding() {
        Binding value = binding.getValue();
        if (value != editor.book().binding()) {
            apply.accept(() -> editor.changeBinding(value));
        }
    }

    private void commitUnit() {
        int value = unit.getValue();
        if (value != editor.book().unit()) {
            apply.accept(() -> editor.changeUnit(value));
        }
    }

    /** Enterを押したときと、ほかの場所へ移ったときに確定する */
    private void onCommit(TextField field, Runnable commit) {
        field.setOnAction(event -> commit.run());
        field.focusedProperty().addListener((property, before, focused) -> {
            if (!focused) {
                commit.run();
            }
        });
    }

    private <T> StringConverter<T> labels(Function<T, String> label) {
        return new StringConverter<>() {
            @Override
            public String toString(T value) {
                return value == null ? "" : label.apply(value);
            }

            @Override
            public T fromString(String text) {
                throw new UnsupportedOperationException();
            }
        };
    }
}