package org.example.pagemap.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import org.example.pagemap.editor.BookSession;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;

/** ファイルの操作のボタンと、今のファイルの名前 */
public class FilePane extends FlowPane {

    /** ファイルを読み書きする操作 */
    public interface FileOperation {
        void run() throws IOException;
    }

    private final BookSession session;
    private final Consumer<FileOperation> apply;
    private final Button save = new Button("上書き保存");
    private final Label state = new Label();

    public FilePane(BookSession session, Consumer<FileOperation> apply) {
        super(8, 8);
        this.session = session;
        this.apply = apply;

        Button create = new Button("新規");
        create.setOnAction(event -> create());
        Button open = new Button("開く");
        open.setOnAction(event -> open());
        save.setOnAction(event -> save());
        Button saveAs = new Button("名前をつけて保存");
        saveAs.setOnAction(event -> saveAs());

        getChildren().addAll(create, open, save, saveAs, state);
    }

    public void refresh() {
        boolean unsaved = session.editor().hasUnsavedChanges();
        String name = session.path() == null ? "ファイル未作成" : session.path().getFileName().toString();
        state.setText(name + (unsaved ? "（未保存の変更あり）" : ""));
        save.setDisable(!unsaved);
    }

    private void create() {
        if (canDiscard()) {
            apply.accept(session::newBook);
        }
    }

    private void open() {
        if (!canDiscard()) {
            return;
        }
        File file = chooser().showOpenDialog(window());
        if (file != null) {
            apply.accept(() -> session.open(file.toPath()));
        }
    }

    private void save() {
        if (session.path() == null) {
            saveAs();
        } else {
            apply.accept(session::save);
        }
    }

    private void saveAs() {
        FileChooser chooser = chooser();
        chooser.setInitialFileName(initialName());
        File file = chooser.showSaveDialog(window());
        if (file != null) {
            apply.accept(() -> session.saveAs(file.toPath()));
        }
    }

    /** 未保存の変更があるときだけ、続けてよいか確かめる */
    private boolean canDiscard() {
        if (!session.editor().hasUnsavedChanges()) {
            return true;
        }
        ButtonType discard = new ButtonType("保存せずに続ける", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("やめる", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "未保存の変更があります。続けると、今の内容は消えます。", discard, cancel);
        alert.setHeaderText(null);
        alert.initOwner(window());
        return alert.showAndWait().orElse(cancel) == discard;
    }

    private FileChooser chooser() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("ページ把握アプリのファイル", "*.json"));
        Path folder = session.path() == null ? null : session.path().getParent();
        if (folder != null && Files.isDirectory(folder)) {
            chooser.setInitialDirectory(folder.toFile());
        }
        return chooser;
    }

    /** 今のファイル名か書名。書名のうち、Windowsのファイル名に使えない記号は_にする */
    private String initialName() {
        if (session.path() != null) {
            return session.path().getFileName().toString();
        }
        String title = session.editor().book().title().strip().replaceAll("[\\\\/:*?\"<>|]", "_");
        return (title.isEmpty() ? "新しい本" : title) + ".json";
    }

    private Window window() {
        return getScene().getWindow();
    }
}