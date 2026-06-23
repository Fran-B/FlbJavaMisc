/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250616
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
import flb.doc.text.PlainTextFormatter;

/**
 * Utility methods for dealing with data.
 *
 *
 ***************************************************************************
 */
public interface DataMethods
{
    /**
     * Gets a dump of bytes, in hex, from a collection.
     * <p>
     *
     * This outputs the given "label" followed by a colon.  Then at
     * most "maxPerLine" values per line.
     *
     * When the number of values in the collection is less than, or equal
     * to, the maxPerLine value, a single line of output is produced.
     *
     * When more than one of line of output is required, the "label" and
     * colon will appear alone on the first line and all values will be
     * output prefixed by the given number of indentation spaces.
     *
     * </p>
     * @param label String to prefix the dump with.
     * @param bytes Collection of Byte instances to dump.
     * @param indent Number of spaces to prefix dump lines with.
     * @param maxPerLine Maximum number of bytes to output per line.
     *
     * @return String containing the formatted dump
     *
     ***********************************************************************
     */
    public static String getHexByteDump(
        String label, Collection<Byte> bytes, int indent, int maxPerLine)
    {
        StringBuilder buff = new StringBuilder();
        final String indentStr = Formatting.fill(' ', indent);
        final String indentPfx = "\n" + indentStr;
        int curCount = 0;
        String pfx = " ";

        if (label.isEmpty())
        {
            pfx = indentStr;
        }
        else
        {
            buff.append(label + ":");

            if (maxPerLine < bytes.size())
            {
                pfx = indentPfx;
            }
        }
        for (Byte thisByte: bytes)
        {
            buff.append(pfx);
            String valStr = Integer.toHexString(Byte.toUnsignedInt(thisByte));
            if (1 == valStr.length())
            {
                buff.append('0');
            }
            buff.append(valStr);
            ++curCount;
            if (maxPerLine <= curCount)
            {
                pfx = indentPfx;
                curCount = 0;
            }
            else
            {
                pfx = " ";
            }
        }
        return buff.toString();

    } /* getHexByteDump */

    /**
     * Gets a dump of integers, in hex, from a collection using a minimum
     * of 8 digits per value.
     *
     * @param label String to prefix the dump with.
     * @param ints Collection of Integer instances to dump.
     * @param indent Number of spaces to prefix dump lines with.
     * @param maxPerLine Maximum number of values to output per line.
     *
     * @return String containing the formatted dump
     *
     * @see getHexIntDump(String, Collection, int, int, int)
     *
     ***********************************************************************
     */
    public static String getHexIntDump(
        String label, Collection<Integer> ints, int indent, int maxPerLine)
    {
        return getHexIntDump(label, ints, indent, maxPerLine, 8);
    }

    /**
     * Gets a dump of integers, in hex, from a collection using a
     * given minimum number of digits per value.
     *
     * <p>
     *
     * This outputs the given "label" followed by a colon.  Then at
     * most "maxPerLine" values per line.
     *
     * When the number of values in the collection is less than, or equal
     * to, the maxPerLine value, a single line of output is produced.
     *
     * When more than one of line of output is required, the "label" and
     * colon will appear alone on the first line and all values will be
     * output prefixed by the given number of indentation spaces.
     *
     * </p>
     * @param label String to prefix the dump with.
     * @param ints Collection of Integer instances to dump.
     * @param indent Number of spaces to prefix dump lines with.
     * @param maxPerLine Maximum number of values to output per line.
     * @param minWidth Minimum number of digits to output per value.
     *
     * @return String containing the formatted dump
     *
     ***********************************************************************
     */
    public static String getHexIntDump(
        String label, Collection<Integer> ints, int indent, int maxPerLine,
        int minWidth)
    {
        StringBuilder buff = new StringBuilder();
        final String indentStr = Formatting.fill(' ', indent);
        final String indentPfx = "\n" + indentStr;
        int curCount = 0;
        String pfx = " ";

        if (label.isEmpty())
        {
            pfx = indentStr;
        }
        else
        {
            buff.append(label + ":");

            if (maxPerLine < ints.size())
            {
                pfx = indentPfx;
            }
        }
        for (Integer thisInt: ints)
        {
            buff.append(pfx);
            buff.append(
                Formatting.hexNumStrMinWidth(
                    minWidth, Integer.toUnsignedLong(thisInt))
                );
            ++curCount;
            if (maxPerLine <= curCount)
            {
                pfx = indentPfx;
                curCount = 0;
            }
            else
            {
                pfx = " ";
            }
        }
        return buff.toString();

    } /* getHexIntDump */
}
