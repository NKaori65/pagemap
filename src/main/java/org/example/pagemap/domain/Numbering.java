package org.example.pagemap.domain;

/** ノンブルの振り方。startは開始番号 */
public record Numbering(int start) {

    public Numbering {
        if (start < 1) {
            throw new IllegalArgumentException("開始番号は1以上にしてください: " + start);
        }
    }

    public int numberAt(int position) {
        if (position < 1) {
            throw new IllegalArgumentException("ページ位置は1以上にしてください: " + position);
        }
        return position + start - 1;
    }
}