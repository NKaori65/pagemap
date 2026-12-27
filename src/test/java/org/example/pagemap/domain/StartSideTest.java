package org.example.pagemap.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StartSideTest {

    @Test
    void 左の指定は左だけに合う() {
        assertEquals(true, StartSide.LEFT.accepts(Side.LEFT));
        assertEquals(false, StartSide.LEFT.accepts(Side.RIGHT));
    }

    @Test
    void 右の指定は右だけに合う() {
        assertEquals(false, StartSide.RIGHT.accepts(Side.LEFT));
        assertEquals(true, StartSide.RIGHT.accepts(Side.RIGHT));
    }

    @Test
    void どちらでもの指定は両方に合う() {
        assertEquals(true, StartSide.ANY.accepts(Side.LEFT));
        assertEquals(true, StartSide.ANY.accepts(Side.RIGHT));
    }

    @Test
    void 左と右を入れ替えられる() {
        assertEquals(StartSide.RIGHT, StartSide.LEFT.mirrored());
        assertEquals(StartSide.LEFT, StartSide.RIGHT.mirrored());
        assertEquals(StartSide.ANY, StartSide.ANY.mirrored());
    }
}