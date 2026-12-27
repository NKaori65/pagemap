package org.example.pagemap.domain;

/** 部品の種類と、追加したときの初期値（右綴じの場合） */
public enum PartType {
    TITLE_PAGE("本扉", false, StartSide.LEFT, false),
    CONTENTS("目次", false, StartSide.ANY, false),
    CHAPTER_TITLE("章扉", false, StartSide.LEFT, false),
    BODY("本文", true, StartSide.ANY, true),
    AFTERWORD("あとがき", true, StartSide.ANY, true),
    COLOPHON("奥付", false, StartSide.ANY, false),
    BLANK("白ページ", false, StartSide.ANY, false),
    OTHER("その他", false, StartSide.ANY, false);

    private final String label;
    private final boolean showsNumber;
    private final StartSide startSide;
    private final boolean inContents;

    PartType(String label, boolean showsNumber, StartSide startSide, boolean inContents) {
        this.label = label;
        this.showsNumber = showsNumber;
        this.startSide = startSide;
        this.inContents = inContents;
    }

    public String label() {
        return label;
    }

    /** この種類の初期値で、1ページの部品を作る */
    public Part newPart(String name) {
        return new Part(name, this, 1, showsNumber, startSide, inContents);
    }
}