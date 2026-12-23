package com.tereeza.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TextCleanerTest {

    @Test
    void trimsAndKeepsNormalText() {
        assertThat(TextCleaner.clean("  Near the taxi park  ")).isEqualTo("Near the taxi park");
    }

    @Test
    void blankBecomesNull() {
        assertThat(TextCleaner.clean("   ")).isNull();
        assertThat(TextCleaner.clean(null)).isNull();
    }

    @Test
    void removesControlCharactersButKeepsNewLines() {
        assertThat(TextCleaner.clean("line one\u0000\u0007\nline two\r")).isEqualTo("line one\nline two");
    }

    @Test
    void removesTextDirectionOverrides() {
        assertThat(TextCleaner.clean("abc\u202Edef")).isEqualTo("abcdef");
    }

    @Test
    void doesNotEscapeMarkupBecauseOutputIsEscapedWhereItIsShown() {
        assertThat(TextCleaner.clean("<b>pipe</b>")).isEqualTo("<b>pipe</b>");
    }
}
