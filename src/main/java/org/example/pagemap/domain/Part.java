package org.example.pagemap.domain;

/** 本に並べる部品 */
public record Part(String name, PartType type, int pages,
                   boolean showsNumber, StartSide startSide, boolean inContents) {

    public static final int MAX_PAGES = 999;

    public Part {
        if (pages < 1 || pages > MAX_PAGES) {
            throw new IllegalArgumentException("ページ数は1〜999にしてください: " + pages);
        }
    }

    /** 名前だけを変えた部品を返す */
    public Part withName(String newName) {
        return new Part(newName, type, pages, showsNumber, startSide, inContents);
    }

    /** ページ数だけを変えた部品を返す */
    public Part withPages(int newPages) {
        return new Part(name, type, newPages, showsNumber, startSide, inContents);
    }

    /** ノンブルを見せるかだけを変えた部品を返す */
    public Part withShowsNumber(boolean newShowsNumber) {
        return new Part(name, type, pages, newShowsNumber, startSide, inContents);
    }

    /** 始まる位置だけを変えた部品を返す */
    public Part withStartSide(StartSide newStartSide) {
        return new Part(name, type, pages, showsNumber, newStartSide, inContents);
    }

    /** 目次に載せるかだけを変えた部品を返す */
    public Part withInContents(boolean newInContents) {
        return new Part(name, type, pages, showsNumber, startSide, newInContents);
    }

    /** 始まる位置の左と右を入れ替えた部品を返す */
    public Part mirrored() {
        return new Part(name, type, pages, showsNumber, startSide.mirrored(), inContents);
    }
}