package org.example.pagemap.domain;

/** 部品の始まる位置の指定 */
public enum StartSide {
    LEFT,
    RIGHT,
    ANY;

    /** 実際の左右が、この指定に合っているか */
    public boolean accepts(Side side) {
        return switch (this) {
            case LEFT -> side == Side.LEFT;
            case RIGHT -> side == Side.RIGHT;
            case ANY -> true;
        };
    }

    /** 左と右を入れ替えた指定を返す */
    public StartSide mirrored() {
        return switch (this) {
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
            case ANY -> ANY;
        };
    }
}