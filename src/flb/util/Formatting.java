/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251019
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
package flb.util;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Interface collection of static methods for formatting strings.
 *
 * @see flb.doc.text.PlainTextFormatter
 *
 ***************************************************************************
 */
public interface Formatting
{

    /**
     * Appends a "pad character" a number of times to a given StringBuilder.
     *
     * @param builder StringBuilder to append padChar to.
     * @param count Number of times padChar should be appended.
     * @param padChar Character to use for padding.
     *
     ***********************************************************************
     */
    public static void appendPadding(
        StringBuilder builder, int count, char padChar)
    {
        /*
        for (int i = 0; count > i; ++i)
        {
            builder.append(padChar);
        }*/
        builder.append(fill(padChar, count));
    } /* appendPadding */

    /**
     * Appends a given string with enough occurrances of a given character
     * to meet a minumum length requirement.
     *
     * @param ch Character to append "str" with as needed.
     * @param width Minimum number of characters required in the result.
     * @param str String to add needed suffix to.
     * @return The given str suffixed with enough occurrances of 'ch' to
     *      ensure length is at least 'width'.
     *
     * @see #prefixToWidth
     *
     ***********************************************************************
     */
    public static String appendToWidth(char ch, int width, String str)
    {
        return (str + fill(ch, width - str.length()));
    } /* appendToWidth */

    /**
     * Prefixes a given string with enough occurrances of a given character
     * to meet a minumum length requirement.
     *
     * @param ch Character to prefix "str" with as needed.
     * @param width Minimum number of characters required in the result.
     * @param str String to add needed prefix to.
     * @return The given str prefixed with enough occurrances of 'ch' to
     *      ensure length is at least 'width'.
     *
     ***********************************************************************
     */
    public static String prefixToWidth(char ch, int width, String str)
    {
        return (fill(ch, width - str.length()) + str);
    } /* prefixToWidth */

    /**
     * Pads a given string so as to center it within a given width, using
     * spaces with any odd space on the right.
     * <p>
     *
     * Note that when the content is longer that the given width, the returned
     * string will be the same as the given content.  Otherwise, the length of
     * the returned string will equal the given width.
     *
     * </p>
     * @param content String containing the content to be centered.
     * @param width Width to to center the content within.
     * @return String of given width with centered content.
     *
     ***********************************************************************
     */
    public static String center(String content, int width)
    {
        return center(content, width, false, ' ');
    } /* center */

    /**
     * Pads a given string so as to center it within a given width, using
     * spaces with any odd space where specified.
     * <p>
     *
     * Note that when the content is longer that the given width, the returned
     * string will be the same as the given content.  Otherwise, the length of
     * the returned string will equal the given width.
     *
     * </p>
     * @param content String containing the content to be centered.
     * @param width Width to to center the content within.
     * @param onLeft Set true to place any extra padding to the left of the
     *      content, false to place it on the right.
     * @return String of given width with centered content.
     *
     ***********************************************************************
     */
    public static String center(String content, int width, boolean onLeft)
    {
        return center(content, width, onLeft, ' ');
    } /* center */

    /**
     * Pads a given string so as to center it within a given width, using a
     * specified pad character.
     * <p>
     *
     * Note that when the content is longer that the given width, the returned
     * string will be the same as the given content.  Otherwise, the length of
     * the returned string will equal the given width.
     *
     * </p>
     * @param content String containing the content to be centered.
     * @param width Width to to center the content within.
     * @param onLeft Set true to place any extra padding to the left of the
     *      content, false to place it on the right.
     * @param padChar Character to use for padding.
     * @return String of given width with centered content.
     *
     ***********************************************************************
     */
    public static String center(
        String content, int width, boolean onLeft, char padChar)
    {
        StringBuilder result = new StringBuilder(width);
        final int strLen = content.length();

        if (strLen >= width)
        {
            result.append(content);
        }
        else
        {
            int leftLen = 0;
            int rightLen = 0;
            int minLen = (width - strLen) / 2;
            int otherLen = (width - strLen) - minLen;
            if (onLeft)
            {
                leftLen = otherLen;
                rightLen = minLen;
            }
            else
            {
                leftLen = minLen;
                rightLen = otherLen;
            }
            appendPadding(result, leftLen, padChar);
            result.append(content);
            appendPadding(result, rightLen, padChar);
        }
        return result.toString();
    } /* center */

    /**
     * Appends strings to a given {@link StringBuilder} with a given
     * delimiter between them.
     *
     * The delimiter will neither preceed the first item nor follow the last.
     *
     * @param builder {@link StringBuilder} where strings should be appended.
     *
     * @param delim {@link String} containing the "delimiter" to place
     *      between each appended item.
     *
     * @param items {@link String} instances to be appended.
     *
     ***********************************************************************
     */
    public static void appendConcatenated(
        StringBuilder builder, String delim, String... items)
    {
        boolean isFirst = true;
        for (String thisItem : items)
        {
            if (isFirst)
            {
                isFirst = false;
            }
            else
            {
                builder.append(delim);
            }
            builder.append(thisItem);
        }
    } /* appendConcatenated */

    /**
     * Appends strings in a {@link Collection} to a given
     * {@link StringBuilder} with a given delimiter between them.
     *
     * The delimiter will neither preceed the first item nor follow the last.
     *
     * @param builder {@link StringBuilder} where strings should be appended.
     *
     * @param delim {@link String} containing the "delimiter" to place
     *      between each appended item.
     *
     * @param items {@link Collection} of {@link String} instances to be
     *      appended.
     *
     ***********************************************************************
     */
    public static void appendConcatenated(
        StringBuilder builder, String delim, Collection<String> items)
    {
        boolean isFirst = true;
        for (String thisItem : items)
        {
            if (isFirst)
            {
                isFirst = false;
            }
            else
            {
                builder.append(delim);
            }
            builder.append(thisItem);
        }
    } /* appendConcatenated */

    /**
     * Append strings to a given {@link StringBuilder} with a prefix and
     * suffix applied.
     *
     * For each given {@code item}, this will append {@code pfx},
     * {@code item}, then {@code sfx} to the supplied {@code builder}.
     *
     * @param builder {@link StringBuilder} where strings should be appended.
     * @param pfx {@link String} containing the prefix for each appended item.
     * @param sfx {@link String} containing the suffix for each appended item.
     * @param items {@link String} instances to be appended.
     *
     ***********************************************************************
     */
    public static void appendStrings(
        StringBuilder builder, String pfx, String sfx, String... items)
    {
        if (0 != items.length)
        {
            builder.append(pfx);
            appendConcatenated(builder, sfx + pfx, items);
            builder.append(sfx);
        }
    } /* appendStrings */

    /**
     * Append strings in a {@link Collection} to a given
     * {@link StringBuilder} with a prefix and suffix applied.
     *
     * For each given {@code item} in the given {@link Collection}, this
     * will append {@code pfx}, {@code item}, then {@code sfx} to the
     * supplied {@code builder}.
     *
     * @param builder {@link StringBuilder} where strings should be appended.
     * @param pfx {@link String} containing the prefix for each appended item.
     * @param sfx {@link String} containing the suffix for each appended item.
     * @param items {@link Collection} of {@link String} instances to be
     *      appended.
     *
     ***********************************************************************
     */
    public static void appendStrings(
        StringBuilder builder, String pfx, String sfx,
        Collection<String> items)
    {
        if (!items.isEmpty())
        {
            builder.append(pfx);
            appendConcatenated(builder, sfx + pfx, items);
            builder.append(sfx);
        }
    } /* appendStrings */

    /**
     * Assemble strings together, with a prefix and suffix applied to each,
     * into a single string.
     *
     * @param pfx {@link String} containing the prefix for each appended item.
     * @param sfx {@link String} containing the suffix for each appended item.
     * @param items {@link String} instances to be assembled.
     *
     * @return {@link String} containing the assembled result.
     *
     ***********************************************************************
     */
    public static String assemble(String pfx, String sfx, String... items)
    {
        StringBuilder builder = new StringBuilder();
        appendStrings(builder, pfx, sfx, items);
        return builder.toString();
    } /* assemble */

    /**
     * Assemble strings in a {@link Collection} together, with a prefix and
     * suffix applied to each, into a single string.
     *
     * @param pfx {@link String} containing the prefix for each appended item.
     * @param sfx {@link String} containing the suffix for each appended item.
     * @param items {@link Collection} of {@link String} instances to be
     *      assembled.
     *
     * @return {@link String} containing the assembled result.
     *
     ***********************************************************************
     */
    public static String assemble(
        String pfx, String sfx, Collection<String> items)
    {
        StringBuilder builder = new StringBuilder();
        appendStrings(builder, pfx, sfx, items);
        return builder.toString();
    } /* assemble */

    /**
     * Concatenates strings together with a given delimiter between them.
     *
     * @param delim {@link String} containing the "delimiter" to place
     *      between each {@code item}.
     *
     * @param items {@link String} instances to concatenate.
     *
     * @return {@link String} containing the concatenated result.
     *
     ***********************************************************************
     */
    public static String concatenate(String delim, String... items)
    {
        StringBuilder builder = new StringBuilder();
        appendConcatenated(builder, delim, items);
        return builder.toString();
    } /* concatenate */

    /**
     * Concatenates strings in a {@link Collection} together with a given
     * delimiter between them.
     *
     * @param delim {@link String} containing the "delimiter" to place
     *      between each {@code item}.
     *
     * @param items {@link Collection} of {@link String} instances to
     *      concatenate.
     *
     * @return {@link String} containing the concatenated result.
     *
     ***********************************************************************
     */
    public static String concatenate(String delim, Collection<String> items)
    {
        StringBuilder builder = new StringBuilder();
        appendConcatenated(builder, delim, items);
        return builder.toString();
    } /* concatenate */

    /**
     * Fills a string with a given number of occurrances of a given character.
     * When count is zero or negative, an empty string will be returned.
     *
     * @param ch Character to fill the string with.
     * @param count Number of characters to place in the string.
     * @return String of given length containing that number of the given
     *      characters.
     *
     ***********************************************************************
     */
    public static String fill(char ch, int count)
    {
        String result = "";

        if (0 < count)
        {
            StringBuilder buff = new StringBuilder(count);

            for (int i = 0; i < count; ++i)
            {
                buff.append(ch);
            }
            result = buff.toString();
        }
        return result;
    } /* fill */

    /**
     * Converts a double to a string with a fixed number of decimal places.
     *
     * @param val Double to convert to string.
     * @param decimalPlaces number of decimal places to show.
     *
     * @return String representing the given double with the intended number
     *      of decimal places.
     *
     ***********************************************************************
     */
    public static String formatDbl(double val, int decimalPlaces)
    {
        String result = "?";
        final int MAX_DEC_PLACES = Long.toString(Long.MAX_VALUE).length() - 1;

        int places = 0;

        if (0 < decimalPlaces) // replace negative decPlaces with zero
        {
            if (MAX_DEC_PLACES < decimalPlaces)
            {
                places = MAX_DEC_PLACES;
            }
            else
            {
                places = decimalPlaces;
            }
        }
        double placesFactor = Math.pow(10, places);
        double roundOffset = 0.5 / placesFactor;

        if (0.0 > val)
        {
            roundOffset = -roundOffset;
        }
        double rndVal = val + roundOffset;

        if ((Long.MIN_VALUE >= rndVal) && (Long.MIN_VALUE >= rndVal))
        {
            // integer portion too large for long
            String valStr = Double.toString(rndVal);
            result = valStr;
            //result = truncateDecimalPlaces(valStr, places);
        }
        else
        {
            StringBuilder buff = new StringBuilder();

            // guard against loosing sign for value between -1.0 and 0.0
            if (0 > rndVal)
            {
                buff.append('-');
                rndVal = -rndVal;
            }
            long longVal = Double.valueOf(rndVal).longValue();
            buff.append(Long.toString(longVal));

            if (0 < places)
            {
                double fracDbl = (rndVal - longVal) * placesFactor;
                long fracVal = Double.valueOf(fracDbl).longValue();

                buff.append('.');
                buff.append(zeroPfxNumStr(places, fracVal));
            }
            result = buff.toString();
        }
        return result;

    } /* formatDbl */

    /**
     * Converts a double to a string with a fixed number of decimal places
     * and prefixes it with spaces to satisfy a minimum width.
     *
     * @param val Double to convert to string.
     * @param decimalPlaces number of decimal places to show.
     * @param minWidth Minimum length of the returned string.
     *
     * @return String representing the given double with the intended number
     *      of decimal places right-justified within a minimum length.
     *
     ***********************************************************************
     */
    public static String formatDbl(
        double val, int decimalPlaces, int minWidth)
    {
        return formatDbl(val, decimalPlaces, minWidth, true);
    } /* formatDbl */

    /**
     * Converts a double to a string with a fixed number of decimal places
     * and pads it with spaces to fill a minimum width.
     *
     * @param val Double to convert to string.
     * @param decimalPlaces number of decimal places to show.
     * @param minWidth Minimum length of the returned string.
     *
     * @param rightJustify Set true to place the value at the end of the
     *      string, false to place it at the beginning.
     *
     * @return String representing the given double with the intended number
     *      of decimal places properly justified within a minimum length.
     *
     ***********************************************************************
     */
    public static String formatDbl(
        double val, int decimalPlaces, int minWidth, boolean rightJustify)
    {
        String result = formatDbl(val, decimalPlaces);
        if (result.length() < minWidth)
        {
            String padding = fill(' ', minWidth - result.length());
            if (rightJustify)
            {
                result = padding + result;
            }
            else // left justify
            {
                result = result + padding;
            }
        }
        return result;

    } /* formatDbl */

    /**
     * Applies a prefix to each member of a collection and returns them in a
     * {@link List}.
     *
     *
     * @param pfx {@link String} containing the prefix for each item.
     * @param items {@link Collection} of {@link String} instances to prefix.
     *
     * @return {@link List} of {@link String} instances for all menbers in
     *      {@code items}.
     *
     ***********************************************************************
     */
    public static List<String> prefixAll(String pfx, Collection<String> items)
    {
        List<String> result = new LinkedList<>();

        for (String thisStr : items)
        {
            result.add(pfx + thisStr);
        }
        return result;
    } /* prefixAll */

    /**
     * Produces a string representing a given long value with leading zeros
     * to a minimum length.
     *
     * <p>
     *
     * This is useful when creating time formats like HH:MM:SS by ensuring
     * the positive value is represented by at least two digits. Negative
     * values produce a string that makes sense, although potentially less
     * palatable.  For example:
     *
     * <ul>
     *   <li> zeroPfixNumStr(3,2) returns "03".</li>
     *   <li>zeroPfixNumStr(-3,2) returns "-3".</li>
     *   <li>zeroPfixNumStr(-3,3) returns "-03".</li>
     * </ul>
     *
     * @param minWidth Minimum number of digits needed in the result.
     * @param val Value to convert to padded string.
     *
     * @return Resulting string with any needed padding.
     *
     ***********************************************************************
     */
    public static  String zeroPfxNumStr(int minWidth, long val)
    {
        String valStr =
            ((0 > val) ? Long.toString(-val) : Long.toString(val));
        int padCnt = minWidth - valStr.length();
        StringBuilder buff = new StringBuilder();

        if (0 > val)
        {
            --padCnt;
            buff.append("-");
        }
        if (0 < padCnt)
        {
            for (int i = 0; i < padCnt; ++i)
            {
                buff.append("0");
            }
        }
        buff.append(valStr);
        return buff.toString();
    } /* zeroPfxNumStr */

    /**
     * Produces a hex representation for a given long value of minimum
     * length.
     *
     * <p>
     *
     * This is useful when trying to output fixed-width information.
     * Negative values will have any extra 'f' characters removed.
     *
     * </p><p>
     *
     * <b>Note</b> that this returns hex values using lower-case as is the
     * default for {@link Long#toHexString} so .toUpperCase() will need to
     * be appended to the call is upper-case is desired.
     *
     * </p>
     *
     * @param minWidth Minimum number of "digits" needed in the result.
     * @param val Value to convert to padded string.
     *
     * @return Resulting string with any needed padding.
     *
     ***********************************************************************
     */
    public static String hexNumStrMinWidth(int minWidth, long val)
    {
        String valStr = Long.toHexString(val);

        if (0 > val)
        {
            // correct negative value
            while ((minWidth < valStr.length())
                   && (valStr.length() > 1)
                   && (valStr.charAt(0) == 'f'))
            {
                valStr = valStr.substring(1);
            }
            // ensure first char has high-bit set
            final char ch0 = valStr.charAt(0);

            if ('f' != ch0)
            {
                if (('0' <= ch0) && ('7' >= ch0))
                {
                    // put back one leading 'f'
                    valStr = 'f' + valStr;
                }
            }
        }
        else
        {
            // prefix positive value with zeros
            valStr = prefixToWidth('0', minWidth, valStr);
        }
        return valStr;
    } /* zeroPfxNumStr */

    /**
     * Returns a potentially truncated version of a given string.
     *
     * This will check if the length of the given string exceeds a given
     * maximum and returns the beginning of that string when it does.  A
     * reference to the given string is returned when it is not too long.
     *
     * @param str String to potentially truncate.
     * @param maxLen Maximum number of characters allowed in the result.
     *
     * @return Resulting string with any needed padding.
     *
     * @throws IndexOutOfBoundsException When maxLen is negative.
     *
     ***********************************************************************
     */
    public static String truncateStr(String str, int maxLen)
        throws IndexOutOfBoundsException
    {
        String result = str;

        if (str.length() > maxLen)
        {
            result = str.substring(0, maxLen);
        }
        return result;
    } /* truncateStr */
}
