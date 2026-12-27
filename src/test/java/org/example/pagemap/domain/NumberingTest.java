package org.example.pagemap.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NumberingTest {

    @Test
    void 開始番号が1ならページ位置と同じ() {
        Numbering numbering = new Numbering(1);

        assertEquals(1, numbering.numberAt(1));
        assertEquals(22, numbering.numberAt(22));
    }

    @Test
    void 開始番号が3なら2つ大きい番号になる() {
        Numbering numbering = new Numbering(3);

        assertEquals(3, numbering.numberAt(1));
        assertEquals(6, numbering.numberAt(4));
        assertEquals(24, numbering.numberAt(22));
    }

    @Test
    void 開始番号が0以下ならエラー() {
        assertThrows(IllegalArgumentException.class, () -> new Numbering(0));
    }

    @Test
    void ページ位置が0以下ならエラー() {
        assertThrows(IllegalArgumentException.class, () -> new Numbering(1).numberAt(0));
    }
}