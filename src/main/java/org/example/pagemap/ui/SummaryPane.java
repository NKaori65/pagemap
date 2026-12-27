package org.example.pagemap.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import org.example.pagemap.domain.BlankFix;
import org.example.pagemap.domain.SideNotice;
import org.example.pagemap.domain.Totals;
import org.example.pagemap.editor.BookEditor;

import java.util.List;
import java.util.function.Consumer;

/** ページ数の集計と、始まる位置の知らせ */
public class SummaryPane extends VBox {

    private final BookEditor editor;
    private final Consumer<Runnable> apply;
    private final Label content = new Label();
    private final Label withCover = new Label();
    private final Label numbered = new Label();
    private final Label shortage = new Label();
    private final VBox notices = new VBox(8);

    public SummaryPane(BookEditor editor, Consumer<Runnable> apply) {
        super(16);
        this.editor = editor;
        this.apply = apply;

        GridPane totals = new GridPane();
        totals.setHgap(16);
        totals.setVgap(8);
        totals.addRow(0, new Label("本文データの合計"), content);
        totals.addRow(1, new Label("表紙込み"), withCover);
        totals.addRow(2, new Label("ノンブルを見せるページ"), numbered);
        totals.addRow(3, new Label("そろえるのに必要なページ"), shortage);

        setPadding(new Insets(12));
        getChildren().addAll(totals, notices);
    }

    public void refresh() {
        Totals totals = editor.book().totals();
        content.setText(totals.contentPages() + "ページ");
        withCover.setText(totals.withCover() + "ページ");
        numbered.setText(totals.numberedPages() + "ページ");
        shortage.setText(totals.shortage() == 0 ? "そろっています" : "あと" + totals.shortage() + "ページ");
        showNotices(editor.book().layout().notices());
    }

    private void showNotices(List<SideNotice> list) {
        notices.getChildren().clear();
        if (list.isEmpty()) {
            notices.getChildren().add(new Label("左右の位置：問題ありません"));
            return;
        }
        for (SideNotice notice : list) {
            Label message = new Label(notice.message());
            message.setWrapText(true);
            notices.getChildren().add(message);
            if (notice == list.get(0)) {
                notices.getChildren().add(fixButton(notice.fix()));
            }
        }
    }

    private Button fixButton(BlankFix fix) {
        Button button = new Button(fix == BlankFix.ADD ? "白ページを入れる" : "白ページを外す");
        button.setOnAction(event -> apply.accept(editor::fixFirstNotice));
        return button;
    }
}