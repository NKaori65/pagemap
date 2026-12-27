package org.example.pagemap.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.example.pagemap.domain.Side.LEFT;
import static org.example.pagemap.domain.Side.RIGHT;
import static org.junit.jupiter.api.Assertions.assertEquals;

class LayoutTest {

    private Layout layoutOf(List<Part> parts) {
        return Layout.of(parts, Binding.RIGHT_BOUND, new Numbering(1));
    }

    private List<Side> sidesOf(Layout layout) {
        return layout.placedParts().stream().map(PlacedPart::side).toList();
    }

    @Test
    void 基準の例のページ位置() {
        List<PlacedPart> placed = layoutOf(TotalsTest.sampleParts(9)).placedParts();

        assertEquals(List.of(1, 2, 3, 4, 13, 14, 22), placed.stream().map(PlacedPart::firstPosition).toList());
        assertEquals(List.of(1, 2, 3, 12, 13, 21, 22), placed.stream().map(PlacedPart::lastPosition).toList());
    }

    @Test
    void 基準の例の左右() {
        Layout layout = layoutOf(TotalsTest.sampleParts(9));

        assertEquals(List.of(LEFT, RIGHT, LEFT, RIGHT, LEFT, RIGHT, RIGHT), sidesOf(layout));
        assertEquals(List.of(), layout.notices());
    }

    @Test
    void 開始番号を3にすると番号だけが変わる() {
        Layout layout = Layout.of(TotalsTest.sampleParts(9), Binding.RIGHT_BOUND, new Numbering(3));
        List<PlacedPart> placed = layout.placedParts();

        assertEquals(List.of(3, 4, 5, 6, 15, 16, 24), placed.stream().map(PlacedPart::firstNumber).toList());
        assertEquals(List.of(3, 4, 5, 14, 15, 23, 24), placed.stream().map(PlacedPart::lastNumber).toList());
        assertEquals(List.of(LEFT, RIGHT, LEFT, RIGHT, LEFT, RIGHT, RIGHT), sidesOf(layout));
    }

    @Test
    void 左綴じで始まる位置も入れ替えると知らせは出ない() {
        List<Part> parts = TotalsTest.sampleParts(9).stream().map(Part::mirrored).toList();
        Layout layout = Layout.of(parts, Binding.LEFT_BOUND, new Numbering(1));

        assertEquals(List.of(RIGHT, LEFT, RIGHT, LEFT, RIGHT, LEFT, LEFT), sidesOf(layout));
        assertEquals(List.of(), layout.notices());
    }

    @Test
    void 章扉が右に来たら白ページが必要と知らせる() {
        List<SideNotice> notices = layoutOf(TotalsTest.sampleParts(8)).notices();

        assertEquals(1, notices.size());
        assertEquals(12, notices.get(0).target().firstPosition());
        assertEquals(BlankFix.ADD, notices.get(0).fix());
        assertEquals("2話の章扉が右ページに来ています。前に白ページが1枚必要です", notices.get(0).message());
    }

    @Test
    void 白ページで左に来ていれば知らせない() {
        List<Part> parts = TotalsTest.sampleParts(8);
        parts.add(4, PartType.BLANK.newPart("白ページ"));

        assertEquals(List.of(), layoutOf(parts).notices());
    }

    @Test
    void 白ページのせいで右に来たら外すと知らせる() {
        List<Part> parts = TotalsTest.sampleParts(9);
        parts.add(4, PartType.BLANK.newPart("白ページ"));
        List<SideNotice> notices = layoutOf(parts).notices();

        assertEquals(1, notices.size());
        assertEquals(14, notices.get(0).target().firstPosition());
        assertEquals(BlankFix.REMOVE, notices.get(0).fix());
        assertEquals("2話の章扉が右ページに来ています。前の白ページを1枚外すと左に戻ります", notices.get(0).message());
    }
}