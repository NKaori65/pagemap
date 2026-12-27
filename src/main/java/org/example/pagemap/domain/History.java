package org.example.pagemap.domain;

import java.util.ArrayDeque;
import java.util.Deque;

/** 今の本と、元に戻すための前の本を持つ */
public class History {

    public static final int LIMIT = 50;

    private final Deque<Book> past = new ArrayDeque<>();
    private Book current;
    private Book saved;

    public History(Book book) {
        this(book, book);
    }

    /** savedは、ファイルに保存してある本。今の本と違えば、保存していない変更があることになる */
    public History(Book book, Book saved) {
        this.current = book;
        this.saved = saved;
    }

    public Book current() {
        return current;
    }

    /** 変更した本に置き換える。中身が同じなら履歴に残さない */
    public void update(Book next) {
        if (next.equals(current)) {
            return;
        }
        past.push(current);
        if (past.size() > LIMIT) {
            past.removeLast();
        }
        current = next;
    }

    public boolean canUndo() {
        return !past.isEmpty();
    }

    /** 1つ前に戻す。戻すものがなければ何もしない */
    public void undo() {
        if (canUndo()) {
            current = past.pop();
        }
    }

    /** 新規作成・ファイルを開いたとき。履歴を消し、保存済みの状態にする */
    public void reset(Book book) {
        past.clear();
        current = book;
        saved = book;
    }

    /** 保存したときに呼ぶ。履歴は残す */
    public void markSaved() {
        saved = current;
    }

    public boolean hasUnsavedChanges() {
        return !current.equals(saved);
    }
}