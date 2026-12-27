package org.example.pagemap.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 1冊の本。変更する操作は、元の本を変えずに新しい本を返す */
public record Book(String title, List<Section> sections, Binding binding, Numbering numbering, int unit) {

    /** ページ数をそろえる単位として選べる値 */
    public static final List<Integer> UNITS = List.of(2, 4, 8, 16);

    public Book {
        if (!UNITS.contains(unit)) {
            throw new IllegalArgumentException("そろえる単位は2・4・8・16から選んでください: " + unit);
        }
        sections = List.copyOf(sections);
    }

    /** 初期設定の、部品がない本を作る */
    public static Book empty() {
        return new Book("", List.of(), Binding.RIGHT_BOUND, new Numbering(1), 4);
    }

    public List<Part> parts() {
        return sections.stream().flatMap(section -> section.parts().stream()).toList();
    }

    public Layout layout() {
        return Layout.of(parts(), binding, numbering);
    }

    public Totals totals() {
        return Totals.of(parts(), unit);
    }

    public Book withTitle(String newTitle) {
        return new Book(newTitle, sections, binding, numbering, unit);
    }

    /** 綴じ方向を変える。すべての部品の始まる位置の左と右も入れ替える */
    public Book withBinding(Binding newBinding) {
        if (newBinding == binding) {
            return this;
        }
        List<Section> mirrored = sections.stream().map(Section::mirrored).toList();
        return new Book(title, mirrored, newBinding, numbering, unit);
    }

    public Book withNumbering(Numbering newNumbering) {
        return new Book(title, sections, binding, newNumbering, unit);
    }

    public Book withUnit(int newUnit) {
        return new Book(title, sections, binding, numbering, newUnit);
    }

    /** この本の綴じ方向に合わせた初期値で、話を作る（まだ本には入れない） */
    public Section newStory(String name) {
        return oriented(Section.story(name));
    }

    /** この本の綴じ方向に合わせた初期値で、単独の部品を作る（まだ本には入れない） */
    public Section newSingle(PartType type) {
        return oriented(Section.single(type.newPart(type.label())));
    }

    private Section oriented(Section section) {
        return binding == Binding.RIGHT_BOUND ? section : section.mirrored();
    }

    public Book add(Section section) {
        return insert(sections.size(), section);
    }

    public Book insert(int index, Section section) {
        List<Section> changed = new ArrayList<>(sections);
        changed.add(index, section);
        return withSections(changed);
    }

    public Book remove(int index) {
        List<Section> changed = new ArrayList<>(sections);
        changed.remove(index);
        return withSections(changed);
    }

    /** 1つ上へ動かす。先頭なら何も変えない */
    public Book moveUp(int index) {
        return index == 0 ? this : swap(index, index - 1);
    }

    /** 1つ下へ動かす。最後なら何も変えない */
    public Book moveDown(int index) {
        return index == sections.size() - 1 ? this : swap(index, index + 1);
    }

    public Book replacePart(int sectionIndex, int partIndex, Part part) {
        return replaceSection(sectionIndex, sections.get(sectionIndex).replacePart(partIndex, part));
    }

    /** 部品を1つ消す。まとまりが空になったら、まとまりごと消す */
    public Book removePart(int sectionIndex, int partIndex) {
        Section changed = sections.get(sectionIndex).removePart(partIndex);
        return changed.parts().isEmpty() ? remove(sectionIndex) : replaceSection(sectionIndex, changed);
    }

    /** 先頭の知らせに従って、白ページを1枚入れるか外す。知らせがなければ何も変えない */
    public Book fixFirstNotice() {
        Layout layout = layout();
        List<SideNotice> notices = layout.notices();
        if (notices.isEmpty()) {
            return this;
        }
        SideNotice notice = notices.get(0);
        int target = layout.placedParts().indexOf(notice.target());
        return switch (notice.fix()) {
            case ADD -> addBlankBefore(target);
            case REMOVE -> removeBlankPage(target - 1);
        };
    }

    private Book addBlankBefore(int flatIndex) {
        Location at = locate(flatIndex);
        Part blank = PartType.BLANK.newPart(PartType.BLANK.label());
        if (at.part() == 0) {
            return insert(at.section(), Section.single(blank));
        }
        return replaceSection(at.section(), sections.get(at.section()).insertPart(at.part(), blank));
    }

    private Book removeBlankPage(int flatIndex) {
        Location at = locate(flatIndex);
        Part blank = parts().get(flatIndex);
        if (blank.pages() > 1) {
            return replacePart(at.section(), at.part(), blank.withPages(blank.pages() - 1));
        }
        return removePart(at.section(), at.part());
    }

    /** 全体で何番目かを、何番目のまとまりの何番目の部品かに直す */
    private Location locate(int flatIndex) {
        int rest = flatIndex;
        for (int i = 0; i < sections.size(); i++) {
            int size = sections.get(i).parts().size();
            if (rest < size) {
                return new Location(i, rest);
            }
            rest -= size;
        }
        throw new IndexOutOfBoundsException(flatIndex);
    }

    private record Location(int section, int part) {
    }

    private Book swap(int a, int b) {
        List<Section> changed = new ArrayList<>(sections);
        Collections.swap(changed, a, b);
        return withSections(changed);
    }

    private Book replaceSection(int index, Section section) {
        List<Section> changed = new ArrayList<>(sections);
        changed.set(index, section);
        return withSections(changed);
    }

    private Book withSections(List<Section> changed) {
        return new Book(title, changed, binding, numbering, unit);
    }
}