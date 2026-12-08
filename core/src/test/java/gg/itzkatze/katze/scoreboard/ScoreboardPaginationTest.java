package gg.itzkatze.katze.scoreboard;

import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScoreboardPaginationTest {

    private static Component[] lines(int content, int blankPadding) {
        Component[] lines = new Component[content + blankPadding];
        Arrays.setAll(lines, i -> i < content ? Component.text("line " + i) : Component.text(" "));
        return lines;
    }

    @Test void trailingBlankPaddingDoesNotCreateExtraPages() {
        assertEquals(1, ScoreboardManager.pageCount(lines(4, 11), 13));
    }

    @Test void longContentStillPages() {
        assertEquals(3, ScoreboardManager.pageCount(lines(30, 0), 13));
        assertEquals(2, ScoreboardManager.pageCount(lines(14, 0), 13));
    }

    @Test void emptyOrNullTrailingLinesDoNotCreateExtraPages() {
        Component[] padded = new Component[15];
        padded[0] = Component.text("board");
        Arrays.fill(padded, 1, 15, Component.empty());
        padded[14] = null;
        assertEquals(1, ScoreboardManager.pageCount(padded, 13));
    }

    @Test void allBlankContentStaysOnePage() {
        assertEquals(1, ScoreboardManager.pageCount(lines(0, 11), 13));
    }
}
