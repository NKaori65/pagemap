package org.example.pagemap.domain;

/** 始まる位置の知らせ */
public record SideNotice(PlacedPart target, BlankFix fix) {

    public String message() {
        String current = target.side() == Side.LEFT ? "左" : "右";
        String wanted = target.side() == Side.LEFT ? "右" : "左";
        String advice = switch (fix) {
            case ADD -> "前に白ページが1枚必要です";
            case REMOVE -> "前の白ページを1枚外すと" + wanted + "に戻ります";
        };
        return target.part().name() + "が" + current + "ページに来ています。" + advice;
    }
}