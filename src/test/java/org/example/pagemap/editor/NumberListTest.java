package org.example.pagemap.editor;

import org.example.pagemap.domain.Book;
import org.example.pagemap.domain.PartType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NumberListTest {

    private final BookEditor editor = SpreadTest.sampleEditor();

    @Test
    void 部品ごとの開始と終了がわかる() {
        List<NumberRow> rows = NumberRow.listOf(editor.book());

        assertEquals(7, rows.size());
        assertEquals(new NumberRow("1話の章扉", "章扉", 3, 3, "左", 1), rows.get(2));
        assertEquals(new NumberRow("1話", "本文", 4, 12, "右", 9), rows.get(3));
        assertEquals(new NumberRow("2話の章扉", "章扉", 13, 13, "左", 1), rows.get(4));
        assertEquals(new NumberRow("2話", "本文", 14, 21, "右", 8), rows.get(5));
    }

    @Test
    void 目次用の一覧は話の名前と本文の最初のノンブル() {
        assertEquals(List.of(new ContentsEntry("1話", 4), new ContentsEntry("2話", 14)),
                ContentsEntry.listOf(editor.book()));
    }

    @Test
    void 目次用の一覧はあとがきも載せ開始番号に合わせる() {
        editor.addPart(PartType.AFTERWORD, null);
        editor.changeStart("3");

        assertEquals(List.of(new ContentsEntry("1話", 6), new ContentsEntry("2話", 16), new ContentsEntry("あとがき", 25)),
                ContentsEntry.listOf(editor.book()));
    }

    @Test
    void 名前とノンブルをタブで区切った文字にする() {
        assertEquals("1話\t4\n2話\t14", ContentsEntry.toText(ContentsEntry.listOf(editor.book())));
    }

    @Test
    void 部品がなければどちらも空になる() {
        assertEquals(List.of(), NumberRow.listOf(Book.empty()));
        assertEquals("", ContentsEntry.toText(ContentsEntry.listOf(Book.empty())));
    }
}