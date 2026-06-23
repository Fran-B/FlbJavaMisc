/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250314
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
 *
 ***************************************************************************
 */
package flb.doc.text;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

import flb.util.Formatting;

/**
 * Interface for formatting things using plain text.
 * <p>
 *
 * When formatting plain text information, one recurring task is converting
 * string content onto a block of text that fits into a given rectangular
 * amount of space.
 *
 * </p><p>
 *
 * If that is meant to be a cell in a table, then it would not make sense for
 * the the "formatting" to produce a single string containing newlines. That
 * is because each "line" in the cell would need to be concatenated with the
 * same line of text in other cells in order to produce the "line of text"
 * that represents the table row.  That can be further complicated when a
 * row must be split horizontally accross multiple pages.
 *
 * </p><p>
 *
 * The solution employed by this family of "formatters" is to return lists
 * of strings so that each "line" of text is in a separate string that can
 * then be easily combined into the overall context of a "rectangle" of
 * plain-text within a document/page.  That could be a "multi-line table
 * cell", a paragraph in a column, an entire page, or whatever a document
 * requires to produce a desired layout.
 *
 * </p><p>
 *
 * This interface requires nothing to implement.  It simply provides some
 * basic methods for combining strings and collections of strings.
 *
 * </p>
 * @see Formatting 
 *
 ***************************************************************************
 */
public interface PlainTextFormatter extends Formatting
{
    /**
     * Appends a suffix character to each string in a collection that has room.
     * <p>
     *
     * Suffixes each line with a given character if it is not already too
     * long.  When maximum length is zero or negative, the prefx will be
     * unconditionally added.
     *
     * </p>
     * @param lines Collection of strings to apply suffix to.
     * @param sfxChar Suffix to place at the start of each string.
     * @param maxLen Maximum length for each string; ignored when not greater
     *      than zero.
     *
     * @return List of strings with suffix applied.
     *
     ***********************************************************************
     */
    public static List<String> appendToEach(
        Collection<String> lines, char sfxChar, int maxLen)
    {
        LinkedList<String> result = new LinkedList<>();

        for (String thisLine : lines)
        {
            if ((0 >= maxLen) || (thisLine.length() < maxLen))
            {
                StringBuilder buff = new StringBuilder(thisLine.length() + 1);
                buff.append(thisLine);
                buff.append(sfxChar);
                result.add(buff.toString());
            }
            else
            {
                result.add(thisLine);
            }
        }
        return result;
    } /* appendToEach */

    /**
     * Appends a string suffix to each string in a collection.
     *
     * @param lines Collection of strings to apply suffix to.
     * @param sfx String containing suffix to apply.
     *
     * @return List of strings with suffix applied.
     *
     ***********************************************************************
     */
    public static List<String> appendToEach(
        Collection<String> lines, String sfx)
    {
        LinkedList<String> result = new LinkedList<>();
        int sfxLen = sfx.length();

        for (String thisLine : lines)
        {
            StringBuilder buff =
                new StringBuilder(thisLine.length() + sfxLen);
            buff.append(thisLine);
            buff.append(sfx);
            result.add(buff.toString());
        }
        return result;
    } /* appendToEach */

    /**
     * Concatenates a collection of strings together into a single string.
     *
     * @param lines Collection of strings to concatenate together.
     * @param pfx Prefix to place at the start of each line.
     * @param sfx Suffix to append to each line, including the last.
     *
     * @return String containing the concatenation result.
     *
     ***********************************************************************
     */
    public static String concatenate(
         Collection<String> lines, String pfx, String sfx)
    {
        return concatenate(lines, pfx, sfx, pfx);
    }

    /**
     * Concatenates a collection of strings together into a single string.
     *
     * @param lines Collection of strings to concatenate together.
     * @param pfx Prefix to place at the start of each line.
     * @param sfx Suffix to append to each line, including the last.
     * @param firstPfx String to use in place of pfx for the first line only.
     *
     * @return String containing the concatenation result.
     *
     ***********************************************************************
     */
    public static String concatenate(
         Collection<String> lines, String pfx, String sfx, String firstPfx)
    {
        StringBuilder buff = new StringBuilder();
        for (String thisLine : lines)
        {
            if (0 == buff.length())
            {
                buff.append(firstPfx);
            }
            else
            {
                buff.append(pfx);
            }
            buff.append(thisLine);
            buff.append(sfx);
        }
        return buff.toString();
    } /* concatenate */

    /**
     * Adds a prefix character to each string in a collection that has room.
     * <p>
     *
     * Prefixes each line with a given character if it is not already too
     * long.  When maximum length is zero or negative, the prefx will be
     * unconditionally added.
     *
     * </p>
     * @param lines Collection of strings to apply prefix to.
     * @param pfxChar Prefix to place at the start of each string.
     * @param maxLen Maximum length for each string; ignored when not greater
     *      than zero.
     *
     * @return List of strings with prefix applied.
     *
     ***********************************************************************
     */
    public static List<String> prefixEach(
        Collection<String> lines, char pfxChar, int maxLen)
    {
        LinkedList<String> result = new LinkedList<>();

        for (String thisLine : lines)
        {
            if ((0 >= maxLen) || (thisLine.length() < maxLen))
            {
                StringBuilder buff = new StringBuilder(thisLine.length() + 1);
                buff.append(pfxChar);
                buff.append(thisLine);
                result.add(buff.toString());
            }
            else
            {
                result.add(thisLine);
            }
        }
        return result;
    } /* prefixEach */

    /**
     * Adds a string prefix to each string in a collection.
     *
     * @param lines Collection of strings to apply prefix to.
     * @param pfx String containing prefix to apply.
     *
     * @return List of strings with prefix applied.
     *
     ***********************************************************************
     */
    public static List<String> prefixEach(
        Collection<String> lines, String pfx)
    {
        LinkedList<String> result = new LinkedList<>();
        int pfxLen = pfx.length();

        for (String thisLine : lines)
        {
            StringBuilder buff =
                new StringBuilder(thisLine.length() + pfxLen);
            buff.append(pfx);
            buff.append(thisLine);
            result.add(buff.toString());
        }
        return result;
    } /* prefixEach */

    /**
     * Pads a list of strings to make them all the same length.
     * <p>
     *
     * Appends the correct number of spaces to pad the length of each string
     * to the desired width.
     *
     * </p>
     * @param lines Collection of strings to apply prefix to.
     * @param width Width to pad each string out to (max length).
     * @return List of strings with padding applied.
     *
     ***********************************************************************
     */
    public static List<String> padFixedWidth(
        Collection<String> lines, int width)
    {
        return padFixedWidth(lines, width, true);
    }

    /**
     * Pads a list of strings to make them all the same length.
     * <p>
     *
     * Appends, or prefixes, the correct number of spaces to pad the length of
     * each string to the desired width.
     *
     * </p>
     * @param lines Collection of strings to apply prefix to.
     * @param width Width to pad each string out to (max length).
     * @param leftJustified Set true to append padding, false to pad on the
     *      left.
     * @return List of strings with padding applied.
     *
     ***********************************************************************
     */
    public static List<String> padFixedWidth(
        Collection<String> lines, int width, boolean leftJustified)
    {
        return padFixedWidth(lines, width, true, ' ');
    }

    /**
     * Pads a list of strings to make them all the same length.
     * <p>
     *
     * Appends, or prefixes, the correct number of pad-characters to pad the
     * length of each string to the desired width.
     *
     * </p>
     * @param lines Collection of strings to apply prefix to.
     * @param width Width to pad each string out to (max length).
     * @param leftJustified Set true to append padding, false to pad on the
     *      left.
     * @param padChar Character to use for padding.
     * @return List of strings with padding applied.
     *
     ***********************************************************************
     */
    public static List<String> padFixedWidth(
        Collection<String> lines,
        int width,
        boolean leftJustified,
        char padChar)
    {
        LinkedList<String> result = new LinkedList<>();

        for (String thisLine : lines)
        {
            if (thisLine.length() < width)
            {
                StringBuilder buff = new StringBuilder(width);
                int delta = width - thisLine.length();
                if (!leftJustified)
                {
                    Formatting.appendPadding(buff, delta, padChar);
                }
                buff.append(thisLine);
                if (leftJustified)
                {
                    Formatting.appendPadding(buff, delta, padChar);
                }
                result.add(buff.toString());
            }
            else
            {
                // line already fills the width
                result.add(thisLine);
            }
        }
        return result;
    } /* padFixedWidth */

    /**
     * Pads a collection of strings so as to center each within a given width,
     * using spaces with any extra space on the right.
     * <p>
     *
     * Note that when the content is longer that the given width, the returned
     * string will be the same as the given content.  Otherwise, the length of
     * the returned string will equal the given width.
     *
     * </p>
     * @param lines Collection of strings whose content is to be centered.
     * @param width Width to to center the content within.
     * @return String of given width with centered content.
     *
     ***********************************************************************
     */
    public static List<String> centerAll(
        Collection<String> lines, int width)
    {
        return centerAll(lines, width, false, ' ');
    } /* centerAll */

    /**
     * Pads a collection of strings so as to center each within a given width,
     * using spaces with any extra space where specified.
     * <p>
     *
     * Note that when the content is longer that the given width, the returned
     * string will be the same as the given content.  Otherwise, the length of
     * the returned string will equal the given width.
     *
     * </p>
     * @param lines Collection of strings whose content is to be centered.
     * @param width Width to to center the content within.
     * @param onLeft Set true to place any extra padding to the left of the
     *      content, false to place it on the right.
     * @return String of given width with centered content.
     *
     ***********************************************************************
     */
    public static List<String> centerAll(
        Collection<String> lines, int width, boolean onLeft)
    {
        return centerAll(lines, width, onLeft, ' ');
    } /* centerAll */

    /**
     * Pads a collection of strings so as to center each within a given width,
     * using a specified pad character.
     * <p>
     *
     * Note that when the content is longer that the given width, the returned
     * string will be the same as the given content.  Otherwise, the length of
     * the returned string will equal the given width.
     *
     * </p>
     * @param lines Collection of strings whose content is to be centered.
     * @param width Width to to center the content within.
     * @param onLeft Set true to place any extra padding to the left of the
     *      content, false to place it on the right.
     * @param padChar Character to use for padding.
     * @return String of given width with centered content.
     *
     ***********************************************************************
     */
    public static List<String> centerAll(
        Collection<String> lines, int width, boolean onLeft, char padChar)
    {
        LinkedList<String> result = new LinkedList<>();

        for (String thisLine : lines)
        {
            result.add(Formatting.center(thisLine, width, onLeft, padChar));
        }
        return result;
    } /* centerAll */
}
