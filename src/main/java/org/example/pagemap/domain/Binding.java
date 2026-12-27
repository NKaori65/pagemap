package org.example.pagemap.domain;

/** 綴じ方向。ページ位置から左右を決める */
public enum Binding {
    RIGHT_BOUND(Side.LEFT, Side.RIGHT),
    LEFT_BOUND(Side.RIGHT, Side.LEFT);

    private final Side oddSide;
    private final Side evenSide;

    Binding(Side oddSide, Side evenSide) {
        this.oddSide = oddSide;
        this.evenSide = evenSide;
    }

    public Side sideOf(int position) {
        if (position < 1) {
            throw new IllegalArgumentException("ページ位置は1以上にしてください: " + position);
        }
        return position % 2 == 1 ? oddSide : evenSide;
    }
}