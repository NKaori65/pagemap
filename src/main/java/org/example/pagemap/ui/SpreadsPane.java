package org.example.pagemap.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.example.pagemap.domain.PartType;
import org.example.pagemap.editor.BookEditor;
import org.example.pagemap.editor.Spread;
import org.example.pagemap.editor.SpreadPage;

/** 見開きの一覧。左右を実際の本と同じに並べる */
public class SpreadsPane extends ScrollPane {

    private static final double PAGE_WIDTH = 92;
    private static final double PAGE_HEIGHT = 124;

    private final BookEditor editor;
    private final FlowPane spreads = new FlowPane(16, 16);

    public SpreadsPane(BookEditor editor) {
        this.editor = editor;
        spreads.setPadding(new Insets(12));
        setContent(spreads);
        setFitToWidth(true);
    }

    public void refresh() {
        spreads.getChildren().clear();
        for (Spread spread : Spread.listOf(editor.book())) {
            spreads.getChildren().add(new HBox(pageBox(spread.left()), pageBox(spread.right())));
        }
    }

    private Region pageBox(SpreadPage page) {
        VBox box = new VBox(4);
        box.setMinSize(PAGE_WIDTH, PAGE_HEIGHT);
        box.setMaxSize(PAGE_WIDTH, PAGE_HEIGHT);
        if (page == null) {
            return box;
        }

        Label type = new Label(page.type() == null ? "" : page.type().label());
        type.setStyle("-fx-font-size: 11px; -fx-text-fill: #444444;");
        Label name = new Label(page.name());
        name.setWrapText(true);
        name.setStyle("-fx-font-size: 13px; -fx-text-fill: #111111;");
        Region space = new Region();
        VBox.setVgrow(space, Priority.ALWAYS);
        Label number = new Label(page.number());
        number.setMinHeight(Region.USE_PREF_SIZE);
        number.setStyle("-fx-font-size: 13px; -fx-text-fill: " + (page.number().startsWith("(") ? "#777777;" : "#111111;"));

        box.setPadding(new Insets(6));
        box.setStyle("-fx-background-color: " + colorOf(page.type()) + ";"
                + (page.warned()
                ? "-fx-border-color: #b00020; -fx-border-width: 3;"
                : "-fx-border-color: #999999; -fx-border-width: 1;"));
        box.getChildren().addAll(type, name, space, number);
        return box;
    }

    private String colorOf(PartType type) {
        if (type == null) {
            return "#dddddd";
        }
        return switch (type) {
            case TITLE_PAGE -> "#d7c9ec";
            case CONTENTS -> "#cfe3f7";
            case CHAPTER_TITLE -> "#fbd9b5";
            case BODY -> "#fffdf5";
            case AFTERWORD -> "#d5ecd0";
            case COLOPHON -> "#f5cfd9";
            case BLANK -> "#ffffff";
            case OTHER -> "#ece6b8";
        };
    }
}