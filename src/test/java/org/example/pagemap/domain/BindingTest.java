package org.example.pagemap.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BindingTest {

    @Test
    void 右綴じの奇数ページは左() {
        assertEquals(Side.LEFT, Binding.RIGHT_BOUND.sideOf(1));
        assertEquals(Side.LEFT, Binding.RIGHT_BOUND.sideOf(13));
    }

    @Test
    void 右綴じの偶数ページは右() {
        assertEquals(Side.RIGHT, Binding.RIGHT_BOUND.sideOf(2));
        assertEquals(Side.RIGHT, Binding.RIGHT_BOUND.sideOf(22));
    }

    @Test
    void 左綴じの奇数ページは右() {
        assertEquals(Side.RIGHT, Binding.LEFT_BOUND.sideOf(1));
        assertEquals(Side.RIGHT, Binding.LEFT_BOUND.sideOf(13));
    }

    @Test
    void 左綴じの偶数ページは左() {
        assertEquals(Side.LEFT, Binding.LEFT_BOUND.sideOf(2));
        assertEquals(Side.LEFT, Binding.LEFT_BOUND.sideOf(22));
    }

    @Test
    void ページ位置が0以下ならエラー() {
        assertThrows(IllegalArgumentException.class, () -> Binding.RIGHT_BOUND.sideOf(0));
    }
}