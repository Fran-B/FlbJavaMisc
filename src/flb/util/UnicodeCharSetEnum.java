/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260303
 *
 * Permission is hereby granted, free of charge, to any person obtaining a
 * copy of this software and associated documentation files (the "Software"),
 * to deal in the Software without restriction, including without limitation
 * the rights to use, copy, modify, merge, publish, distribute, sublicense,
 * and/or sell copies of the Software, and to permit persons to whom the
 * Software is furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING
 * FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER
 * DEALINGS IN THE SOFTWARE.
 *
 ***************************************************************************
 */
package flb.util;

/**
 * Enumeration of Unicode character sets and value ranges.
 *
 * These are not official character-set names, but rather groupings of
 * unicode characters found at
 *
 * <a href="https://www.ssec.wisc.edu/~tomw/java/unicode.html">
 * https://www.ssec.wisc.edu/~tomw/java/unicode.html</a>
 *
 * Some gaps in the value ranges existed and those were filled with names
 * identified by a prefix of the form Undefined_Gap_; a boolean property has
 * also been added to identify those.
 *
 ***************************************************************************
 */
public enum UnicodeCharSetEnum
{
    /* Split off from Basic_Latin because they are not visible */
    /* Set of ASCII control characters */
    //ASCII_Control               (0x0000, 0x001F),
    /** Basic-Latin character set */
    Basic_Latin                 (0x0000, 0x007F),
    /** Latin-1 suppliment character set */
    Latin_1_Supplement          (0x0080, 0x00FF),
    /** Latin-extendex character set A */
    Latin_Extended_A            (0x0100, 0x017F),
    /** Latin-extended character set B */
    Latin_Extended_B            (0x0180, 0x024F),
    /** Character set of IPA extensions */
    IPA_Extensions              (0x0250, 0x02AF),
    /** Spacing-modifier character set */
    Spacing_Modifier_Letters    (0x02B0, 0x02FF),
    /** Character set of "combining diacritical marks" */
    Combining_Diacritical_Marks (0x0300, 0x036F),
    /** Greek character set */
    Greek                       (0x0370, 0x03FF),
    /** Cyrillic character set */
    Cyrillic                    (0x0400, 0x04FF),
    /** Next undefined "gap" in character values */
    Undefined_Gap_1             (0x0500, 0x05AF, true),
    /** Armenian character set */
    Armenian                    (0x0530, 0x058F),
    /** Hebrew character set */
    Hebrew                      (0x0590, 0x05FF),
    /** Arabic character set */
    Arabic                      (0x0600, 0x06FF),
    /** Syriac character set */
    Syriac                      (0x0700, 0x074F),
    /** Next undefined "gap" in character values */
    Undefined_Gap_2             (0x0750, 0x077F, true),
    /** Thaana character set */
    Thaana                      (0x0780, 0x07BF),
    /** Next undefined "gap" in character values */
    Undefined_Gap_3             (0x07C0, 0x08FF, true),
    /** Devanagari character set */
    Devanagari                  (0x0900, 0x097F),
    /** Bengali character set */
    Bengali                     (0x0980, 0x09FF),
    /** Gurmukhi character set */
    Gurmukhi                    (0x0A00, 0x0A7F),
    /** Gujarati character set */
    Gujarati                    (0x0A80, 0x0AFF),
    /** Oriya character set */
    Oriya                       (0x0B00, 0x0B7F),
    /** Tamil character set */
    Tamil                       (0x0B80, 0x0BFF),
    /** Telugu character set */
    Telugu                      (0x0C00, 0x0C7F),
    /** Kannada character set */
    Kannada                     (0x0C80, 0x0CFF),
    /** Malayalam character set */
    Malayalam                   (0x0D00, 0x0D7F),
    /** Sinhala character set */
    Sinhala                     (0x0D80, 0x0DFF),
    /** Thai character set */
    Thai                        (0x0E00, 0x0E7F),
    /** Lao character set */
    Lao                         (0x0E80, 0x0EFF),
    /** Tibetan character set */
    Tibetan                     (0x0F00, 0x0FFF),
    /** Myanmar character set */
    Myanmar                     (0x1000, 0x109F),
    /** Georgian character set */
    Georgian                    (0x10A0, 0x10FF),
    /** Hangul-Jamo character set */
    Hangul_Jamo                 (0x1100, 0x11FF),
    /** Ethiopic character set */
    Ethiopic                    (0x1200, 0x137F),
    /** Next undefined "gap" in character values */
    Undefined_Gap_4             (0x1380, 0x139F, true),
    /** Cherokee character set */
    Cherokee                    (0x13A0, 0x13FF),
    /** "Unified Canadian Aboriginal Syllabics" character set */
    Unified_Canadian_Aboriginal_Syllabics
                                (0x1400, 0x167F),
    /** Ogham character set */
    Ogham                       (0x1680, 0x169F),
    /** Runic character set */
    Runic                       (0x16A0, 0x16FF),
    /** Next undefined "gap" in character values */
    Undefined_Gap_5             (0x1700, 0x177F, true),
    /** Khmer character set */
    Khmer                       (0x1780, 0x17FF),
    /** Mongolian character set */
    Mongolian                   (0x1800, 0x18AF),
    /** Next undefined "gap" in character values */
    Undefined_Gap_6             (0x18B0, 0x1DFF, true),
    /** Additional Latin-Extended character set */
    Latin_Extended_Additional   (0x1E00, 0x1EFF),
    /** Greek-Extended character set */
    Greek_Extended              (0x1F00, 0x1FFF),
    /** General-Punctuation character set */
    General_Punctuation         (0x2000, 0x206F),
    /** Character set of Superscripts and Subscripts */
    Superscripts_and_Subscripts (0x2070, 0x209F),
    /** Character set of Currency-Symbols */
    Currency_Symbols            (0x20A0, 0x20CF),
    /** Character set of "Combining Marks for Symbols" */
    Combining_Marks_for_Symbols (0x20D0, 0x20FF),
    /** Character set of Letterlike Symbols */
    Letterlike_Symbols          (0x2100, 0x214F),
    /** Character set of Number Forms */
    Number_Forms                (0x2150, 0x218F),
    /** Character set of Arrows */
    Arrows                      (0x2190, 0x21FF),
    /** Character set of Mathematical Operators */
    Mathematical_Operators      (0x2200, 0x22FF),
    /** Miscellaneous-Technical character set */
    Miscellaneous_Technical     (0x2300, 0x23FF),
    /** Control-Pictures character set */
    Control_Pictures            (0x2400, 0x243F),
    /** Optical Character Recognition character set */
    Optical_Character_Recognition(0x2440, 0x245F),
    /** Enclosed-Alphanumerics character set */
    Enclosed_Alphanumerics      (0x2460, 0x24FF),
    /** Box-Drawing character set */
    Box_Drawing                 (0x2500, 0x257F),
    /** Character set of Block Elements */
    Block_Elements              (0x2580, 0x259F),
    /** Character set of Geometric Shapes */
    Geometric_Shapes            (0x25A0, 0x25FF),
    /** Character set of Miscellaneous Symbols */
    Miscellaneous_Symbols       (0x2600, 0x26FF),
    /** Dingbats character set */
    Dingbats                    (0x2700, 0x27BF),
    /** Next undefined "gap" in character values */
    Undefined_Gap_7             (0x27C0, 0x27FF, true),
    /** Braille-Patterns character set */
    Braille_Patterns            (0x2800, 0x28FF),
    /** CJK Radicals Supplement character set */
    CJK_Radicals_Supplement     (0x2E80, 0x2EFF),
    /** Kangxi-Radicals character set */
    Kangxi_Radicals             (0x2F00, 0x2FDF),
    /** Next undefined "gap" in character values */
    Undefined_Gap_8             (0x2FE0, 0x2FEF, true),
    /** Character set of Ideographic Description Chars */
    Ideographic_Description_Chars(0x2FF0, 0x2FFF),
    /** Character set of CJK Symbols and Punctuation */
    CJK_Symbols_and_Punctuation (0x3000, 0x303F),
    /** Hiragana character set */
    Hiragana                    (0x3040, 0x309F),
    /** Katakana character set */
    Katakana                    (0x30A0, 0x30FF),
    /** Bopomofo character set */
    Bopomofo                    (0x3100, 0x312F),
    /** Hangul-Compatibility-Jamo character set */
    Hangul_Compatibility_Jamo   (0x3130, 0x318F),
    /** Kanbun character set */
    Kanbun                      (0x3190, 0x319F),
    /** Bopomofo-Extended character set */
    Bopomofo_Extended           (0x31A0, 0x31BF),
    /** Next undefined "gap" in character values */
    Undefined_Gap_9             (0x31C0, 0x31FF, true),
    /** Character set of Enclosed CJK Letters and Months */
    Enclosed_CJK_Letters_and_Months
                                (0x3200, 0x32FF),
    /** CJK-Compatibility character set */
    CJK_Compatibility           (0x3300, 0x33FF),
    /** CJK-Unified-Ideographs Ext-A character set */
    CJK_Unified_Ideographs_Ext_A(0x3400, 0x4DB5),
    /** Next undefined "gap" in character values */
    Undefined_Gap_A             (0x4DB6, 0x4DFF, true),
    /** CJK-Unified-Ideographs character set */
    CJK_Unified_Ideographs      (0x4E00, 0x9FFF),
    /** Yi-Syllables character set */
    Yi_Syllables                (0xA000, 0xA48F),
    /** Yi-Radicals character set */
    Yi_Radicals                 (0xA490, 0xA4CF),
    /** Next undefined "gap" in character values */
    Undefined_Gap_B             (0xA4D0, 0xABFF, true),
    /** Hangul-Syllables character set */
    Hangul_Syllables            (0xAC00, 0xD7A3),
    /** Next undefined "gap" in character values */
    Undefined_Gap_C             (0xD7A4, 0xD7FF, true),
    /** High-Surrogates character set */
    High_Surrogates             (0xD800, 0xDB7F),
    /** High Private-Use-Surrogates character set */
    High_Private_Use_Surrogates (0xDB80, 0xDBFF),
    /** Low-Surrogates character set */
    Low_Surrogates              (0xDC00, 0xDFFF),
    /** Private-Use character set */
    Private_Use                 (0xE000, 0xF8FF),
    /** CJK-Compatibility-Ideographs character set */
    CJK_Compatibility_Ideographs(0xF900, 0xFAFF),
    /** Character set of Alphabetic Presentation Forms */
    Alphabetic_Presentation_Forms(0xFB00, 0xFB4F),
    /** Arabic-Presentation Forms-A character set */
    Arabic_Presentation_Forms_A (0xFB50, 0xFDFF),
    /** Next undefined "gap" in character values */
    Undefined_Gap_D             (0xFE00, 0xFE1F, true),
    /** Combining-Half-Marks character set */
    Combining_Half_Marks        (0xFE20, 0xFE2F),
    /** CJK-Compatibility-Forms character set */
    CJK_Compatibility_Forms     (0xFE30, 0xFE4F),
    /** Character set of Small Form Variants */
    Small_Form_Variants         (0xFE50, 0xFE6F),
    /** Arabic-Presentation Forms-B character set */
    Arabic_Presentation_Forms_B (0xFE70, 0xFEFE),
    /** Specials-A character set */
    Specials_A                  (0xFEFF, 0xFEFF),
    /** Character set of Halfwidth and Fullwidth Forms */
    Halfwidth_and_Fullwidth_Forms(0xFF00, 0xFFEF),
    /** Specials-B character set */
    Specials_B                  (0xFFF0, 0xFFFD),
    /** Next undefined "gap" in character values */
    Undefined_Gap_E             (0xFFFE, 0xFFFF, true)
    ;
    //*/
    private final int mFirst;
    private final int mLast;
    private final boolean mIsGapFiller;

    /**
     * Constructor for class UnicodeCharSetEnum
     *
     * @param first Value of the first chracter in the set.
     * @param last Value of the last chracter in the set.
     *
     ***********************************************************************
     */
    UnicodeCharSetEnum(int first, int last)
    {
        this(first, last, false);
    } /* UnicodeCharSetEnum */

    /**
     * Constructor for class UnicodeCharSetEnum
     *
     * @param first Value of the first chracter in the set.
     * @param last Value of the last chracter in the set.
     * @param isGapFiller Set true to identify this set as an "undefined gap
     *      filler" between known sharacter sets.
     *
     ***********************************************************************
     */
    UnicodeCharSetEnum(int first, int last, boolean isGapFiller)
    {
        mFirst = first;
        mLast = last;
        mIsGapFiller = isGapFiller;
    } /* UnicodeCharSetEnum */

    /**
     * Gets the value of the first chracter in this set.
     *
     * @return The value of the first chracter in the set.
     *
     ***********************************************************************
     */
    public int getFirstVal()
    {
        return mFirst;
    } /* getFirstVal */

    /**
     * Gets the value of the last chracter in this set.
     *
     * @return The value of the last chracter in the set.
     *
     ***********************************************************************
     */
    public int getLastVal()
    {
        return mLast;
    } /* getLastVal */

    /**
     * Gets the next {@link UnicodeCharSetEnum}, following this one, in the enumeration order.
     *
     * @return The {@link UnicodeCharSetEnum} that follows this one, in
     *      the enumeration order; null when none exists.
     *
     ***********************************************************************
     */
    public UnicodeCharSetEnum getNext()
    {
        UnicodeCharSetEnum result = null;

        if (this.getLastVal() < 0xFFFF)
        {
            result = lookupCharSet(mLast + 1);
        }
        return result;
    } /* getNext */

    /**
     * Gets the previous {@link UnicodeCharSetEnum}, to this one, in the
     * enumeration order.
     *
     * @return The {@link UnicodeCharSetEnum} that preceeds this one, in the
     *      enumeration order; null when none exists.
     *
     ***********************************************************************
     */
    public UnicodeCharSetEnum getPrevious()
    {
        UnicodeCharSetEnum result = null;

        if (this.ordinal() > 0)
        {
            result = lookupCharSet(mFirst - 1);
        }
        return result;
    } /* getPrevious */

    /**
     * Determines if this set identifies a gap in the named sets of
     * characters.
     *
     * @return True if this set identifies a gap in the named sets of
     *      characters.
     *
     ***********************************************************************
     */
    public boolean isGapFiller()
    {
        return mIsGapFiller;
    } /* isGapFiller */

    /**
     * Gets the character set that contains a given character value.
     *
     * @param charValue Integer charcter value whose character set is
     *      desired.
     *
     * @return {@link UnicodeCharSetEnum} that contains the given characgter
     *      value; null when {@code charValue} contains more than 16 bits.
     *
     ***********************************************************************
     */
    public static UnicodeCharSetEnum lookupCharSet(int charValue)
    {
        UnicodeCharSetEnum result = null;

        for (UnicodeCharSetEnum thisEnum : values())
        {
            if ((thisEnum.getFirstVal() <= charValue)
                && (thisEnum.getLastVal() >= charValue))
            {
                result = thisEnum;
                break; // enum found
            }
        }
        return result;
    } /* lookupCharSet */

}
