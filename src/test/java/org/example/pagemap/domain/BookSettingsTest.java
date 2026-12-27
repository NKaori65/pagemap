package org.example.pagemap.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookSettingsTest {

    private final Book book = BookTest.sampleBook();

    @Test
    void 書名を変えられる() {
        assertEquals("短編集", book.withTitle("短編集").title());
        assertEquals(book.sections(), book.withTitle("短編集").sections());
    }

    @Test
    void 左綴じにすると始まる位置も入れ替わる() {
        Book changed = book.withBinding(Binding.LEFT_BOUND);

        assertEquals(StartSide.RIGHT, changed.sections().get(2).parts().get(0).startSide());
        assertEquals(List.of(), changed.layout().notices());
        assertEquals(book, changed.withBinding(Binding.RIGHT_BOUND));
    }

    @Test
    void 同じ綴じ方向を選んでも何も変わらない() {
        assertEquals(book, book.withBinding(Binding.RIGHT_BOUND));
    }

    @Test
    void 開始番号を変えられる() {
        Book changed = book.withNumbering(new Numbering(3));

        assertEquals(6, changed.layout().placedParts().get(3).firstNumber());
    }

    @Test
    void そろえる単位を変えられる() {
        assertEquals(6, book.withUnit(16).totals().shortage());
    }

    @Test
    void 選べない単位ならエラー() {
        assertThrows(IllegalArgumentException.class, () -> book.withUnit(3));
        assertThrows(IllegalArgumentException.class, () -> book.withUnit(0));
    }

    @Test
    void 左綴じの本で作る話は章扉が右始まりになる() {
        Section story = book.withBinding(Binding.LEFT_BOUND).newStory("3話");

        assertEquals(StartSide.RIGHT, story.parts().get(0).startSide());
        assertEquals(StartSide.LEFT, book.newStory("3話").parts().get(0).startSide());
    }

    @Test
    void 単独の部品は種類の名前で作られる() {
        Section colophon = book.newSingle(PartType.COLOPHON);

        assertEquals("奥付", colophon.parts().get(0).name());
        assertEquals(false, colophon.isStory());
    }
}