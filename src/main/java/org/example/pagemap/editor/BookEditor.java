package org.example.pagemap.editor;

import org.example.pagemap.domain.Binding;
import org.example.pagemap.domain.Book;
import org.example.pagemap.domain.History;
import org.example.pagemap.domain.Numbering;
import org.example.pagemap.domain.Part;
import org.example.pagemap.domain.PartType;
import org.example.pagemap.domain.Section;

import java.util.ArrayList;
import java.util.List;

/** 画面での操作を、本の変更に直す。入力が正しくないときはIllegalArgumentExceptionを出す */
public class BookEditor {

    private final History history;

    public BookEditor() {
        this(Book.empty());
    }

    public BookEditor(Book book) {
        this(book, book);
    }

    /** savedは、ファイルに保存してある本 */
    public BookEditor(Book book, Book saved) {
        history = new History(book, saved);
    }

    /** 別の本に入れ替える。元に戻すための履歴は消える */
    public void open(Book book) {
        history.reset(book);
    }

    public void markSaved() {
        history.markSaved();
    }

    public boolean hasUnsavedChanges() {
        return history.hasUnsavedChanges();
    }

    public Book book() {
        return history.current();
    }

    /** 一覧に出す行。話は、見出しの行のあとに中の部品の行が続く */
    public List<EditorRow> rows() {
        List<EditorRow> rows = new ArrayList<>();
        List<Section> sections = book().sections();
        for (int i = 0; i < sections.size(); i++) {
            Section section = sections.get(i);
            if (section.isStory()) {
                int pages = section.parts().stream().mapToInt(Part::pages).sum();
                rows.add(new EditorRow(i, EditorRow.STORY_HEADER, true, section.storyName(), "話", pages));
            }
            for (int j = 0; j < section.parts().size(); j++) {
                Part part = section.parts().get(j);
                rows.add(new EditorRow(i, j, section.isStory(), part.name(), part.type().label(), part.pages()));
            }
        }
        return rows;
    }

    /** 選んだ行のまとまりの後ろに話を足す。選んでいなければ（null）最後に足す。足した位置を返す */
    public int addStory(EditorRow selected) {
        return insertAfter(selected, book().newStory(nextStoryName()));
    }

    /** 選んだ行のまとまりの後ろに部品を足す。選んでいなければ（null）最後に足す。足した位置を返す */
    public int addPart(PartType type, EditorRow selected) {
        return insertAfter(selected, book().newSingle(type));
    }

    /** 話の見出しなら話ごと、部品ならその部品だけを消す */
    public void delete(EditorRow row) {
        history.update(row.isStoryHeader()
                ? book().remove(row.sectionIndex())
                : book().removePart(row.sectionIndex(), row.partIndex()));
    }

    /** まとまりごと1つ上へ動かし、動かしたあとの位置を返す */
    public int moveUp(EditorRow row) {
        history.update(book().moveUp(row.sectionIndex()));
        return Math.max(row.sectionIndex() - 1, 0);
    }

    /** まとまりごと1つ下へ動かし、動かしたあとの位置を返す */
    public int moveDown(EditorRow row) {
        history.update(book().moveDown(row.sectionIndex()));
        return Math.min(row.sectionIndex() + 1, book().sections().size() - 1);
    }

    public void rename(EditorRow row, String name) {
        if (name.isBlank()) {
            throw new IllegalArgumentException("名前を入力してください");
        }
        if (row.isStoryHeader()) {
            Section renamed = book().sections().get(row.sectionIndex()).renameStory(name.strip());
            history.update(book().replaceSection(row.sectionIndex(), renamed));
        } else {
            replace(row, partOf(row).withName(name.strip()));
        }
    }

    public void changePages(EditorRow row, String text) {
        if (row.isStoryHeader()) {
            throw new IllegalArgumentException("ページ数は、話の中の章扉や本文の行で変えてください");
       }
        replace(row, partOf(row).withPages(parse(text, "ページ数")));
    }

    public void changeTitle(String title) {
        history.update(book().withTitle(title));
    }

    public void changeBinding(Binding binding) {
        history.update(book().withBinding(binding));
    }

    public void changeStart(String text) {
        history.update(book().withNumbering(new Numbering(parse(text, "開始番号"))));
    }

    public void changeUnit(int unit) {
        history.update(book().withUnit(unit));
    }

    public void fixFirstNotice() {
        history.update(book().fixFirstNotice());
    }

    /** 部品と設定をすべて初めの状態にする。元に戻すこともできる */
    public void reset() {
        history.update(Book.empty());
    }

    public boolean canReset() {
        return !book().equals(Book.empty());
    }

    public boolean canUndo() {
        return history.canUndo();
    }

    public void undo() {
        history.undo();
    }

    private int insertAfter(EditorRow selected, Section section) {
        int index = selected == null ? book().sections().size() : selected.sectionIndex() + 1;
        history.update(book().insert(index, section));
        return index;
    }

    private String nextStoryName() {
        List<String> used = book().sections().stream().filter(Section::isStory).map(Section::storyName).toList();
        int number = used.size() + 1;
        while (used.contains(number + "話")) {
            number++;
        }
        return number + "話";
    }

    /** 部品の設定を変えた部品に置き換える。話の見出しの行には使えない */
    public void changePart(EditorRow row, Part part) {
        replace(row, part);
    }

    /** 行の部品を返す。話の見出しの行には使えない */
    public Part partOf(EditorRow row) {
        return book().sections().get(row.sectionIndex()).parts().get(row.partIndex());
    }

    private void replace(EditorRow row, Part part) {
        history.update(book().replacePart(row.sectionIndex(), row.partIndex(), part));
    }

    private int parse(String text, String label) {
        try {
            return Integer.parseInt(text.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + "は整数で入力してください: " + text);
        }
    }
}