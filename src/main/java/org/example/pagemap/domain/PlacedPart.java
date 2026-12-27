package org.example.pagemap.domain;

/** 本の中での位置が決まった部品 */
public record PlacedPart(Part part, int firstPosition, int lastPosition,
                         Side side, int firstNumber, int lastNumber) {

    /** 始まる位置の指定と、実際の左右が違うか */
    public boolean isMisplaced() {
        return !part.startSide().accepts(side);
    }
}