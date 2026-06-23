/**
 *
 * Copyright (C) 2023 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20231227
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
package flb.ascii;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Methods for compacting ASCII strings into list of bytes.
 *
 * Note that the methods herein work fine as long as neither the NULL
 * or DELETE character exist in the string.  The reason for this is
 * that these characters interfere with the expansion logic when they
 * exist as the last character and that fully fills the last byte.
 * Therefore, this is only a problem for strings whose length is an
 * exact multiple of eight characters.
 *
 ***************************************************************************
 */
public interface CompactAscii
{
    /** Charset implementation for ASCII characters */
    public static final Charset ASCII_CHARSET = Charset.forName("US-ASCII");
    /** Bit-mask to use for extractig ASCII-Char bits from an integer. */
    public static final byte FULL_MASK = 0x7F; // ASCII Delete char
    /** set of Characters not allowed in strings being compacted. */
    public static final Set<Character> BAD_CHAR_SET =
        new TreeSet<Character>(
            Arrays.asList(AsciiCharList.CHAR_NULL, AsciiCharList.CHAR_DELETE));

    /**
     * Method used to compact an ASCII string by removing the
     * high-order bit from each character.
     *
     * @param str String to compact.
     *
     * @return List of bytes containing the compacted string content.
     *
     * @throws RuntimeException when string contains either a NULL '\u0000'
     *      or DELETE '\u007F' character.
     *
     ***********************************************************************
     */
    public static List<Byte> compactString(String str)
    {
        List<Byte> result = new ArrayList<Byte>();
        byte[] charBytes = str.getBytes(ASCII_CHARSET);
        final int strLen = charBytes.length;
        int bits = 0;
        boolean haveVal = false;
        byte curVal = 0;
        byte nextVal = 0;

        for (int i = 0; i < strLen; ++i)
        {
            byte thisByte = charBytes[i];

            if (AsciiCharList.CHAR_NULL == thisByte)
            {
                throw new RuntimeException(
                    "NULL char not allowed in string; found at index "
                    + Integer.toString(i));
            }
            else if (AsciiCharList.CHAR_DELETE == thisByte)
            {
                throw new RuntimeException(
                    "DELETE char not allowed in string; found at index "
                    + Integer.toString(i));
            }
            if (0 == bits)
            {
                curVal = thisByte;
                bits = 7;
            }
            else if (1 == bits)
            {
                curVal = (byte)((curVal << 7) | (thisByte));
                result.add(curVal);
                bits = 0;
                haveVal = false;
            }
            else
            {
                int shiftL = 8 - bits;
                int shiftR = 7 - shiftL;
                curVal = (byte)((curVal << shiftL) | (thisByte >>> shiftR));
                result.add(curVal);
                curVal = (byte)(thisByte & (FULL_MASK >>> shiftL));
                bits = shiftR;
            }
        } // end for all bytes

        if (0 != bits)
        {
            curVal = (byte)(curVal << (8 - bits));
            result.add(curVal);
        }
        // Stop last from usually ending with zeros
        {
            int lastPos = result.size() - 1;
            byte last  = (byte)(result.get(lastPos) ^ 0x0FF);
            result.set(lastPos, last);
        }
        return result;

    } /* compactString */

    /**
     * Method used to expand a compacted ASCII string by replacing the
     * high-order bit for each character.
     *
     * @param dataList List of bytes containing the compacted string content.
     *
     * @return String containing the expanded content.
     *
     ***********************************************************************
     */
    public static String expandString(final List<Byte> dataList)
    {
        StringBuilder result = new StringBuilder();
        final boolean debug = false;

        // create modifiable list
        List<Byte> data = new ArrayList<Byte>(dataList);

        // repair last byte
        {
            int lastPos = data.size() - 1;
            byte last  = (byte)(data.get(lastPos) ^ 0x0FF);
            if (debug)
            {
                System.out.println(
                    " decomp.LB: " + Integer.toHexString(data.get(lastPos))
                    + "->" + Integer.toHexString(last));
            }
            data.set(lastPos, last);
        }
        byte curVal = 0;
        int shiftR = 1;

        for (Byte theByte: data)
        {
            // bit manipulation only occurs as int; kill auto sign extension
            int byteVal = ((int)theByte) & 0x00FF;
            if (debug)
            {
                System.out.println(
                    "  decomp.cvi: " + Integer.toHexString(curVal)
                    + ", tb = "  + Integer.toHexString(byteVal)
                    + ", sr = " + Integer.toString(shiftR));
            }
            if (0 == shiftR) // curVal already full
            {
                // empty it and restart with this byte
                result.append((char)curVal);
                shiftR = 1;
                curVal = 0;
            }
            curVal = (byte)(curVal | (byteVal >> shiftR));
            result.append((char)curVal); // only works because msb=0
            if (debug)
            {
                System.out.print(
                    "  decomp.cvo: " + Integer.toHexString(curVal));
            }
            int shiftL = 7 - shiftR;
            shiftR = ((0 == shiftL) ? 0 : (8 - shiftL));
            curVal = (byte)((byteVal << shiftL) & FULL_MASK);
            if (debug)
            {
                System.out.println(
                    " -> cv = " + Integer.toHexString(curVal)
                    + ", sr = " + Integer.toString(shiftR));
            }
        }
        /*
         * There are some corner-case issues with processing the last byte:
         *   1. It contains only the LSB to be appended to the previous.
         *   2. It contains the LSB for the prevous plus the last char.
         *   3. It contains some number of low-order bits of the previous.
         *
         * These can only be resolved after the last byte is processed.
         *
         * Loop processing is such that the "previous" will have been
         * completely handled by the last loop iteration.  That covers
         * cases 1 & 3.  However, there is a need to detect and handle
         * case 2.  The exit conditions for the cases are:
         *
         *   1. shiftR==0 && curVal==00
         *   2. shiftR==0 && curVal==lastChar
         *   3. shiftR!=0 && curVal==garbage
         *
         * Therefore to have a "last char" in curVal to append, there
         * is no shift required and the value is not FULL_MASK.
         */
        if ((shiftR == 0) && (0 != curVal))
        {
            result.append((char)curVal);
        }
        return result.toString();

    } /* expandString */

    /**
     * Method used to number of bytes required to represent a compacted
     * ASCII string of a given length.
     *
     * @param charCnt Number of characters to be compacted; length of string.
     *
     * @return Number of bytes needed to contain the compacted characters.
     *
     ***********************************************************************
     */
    public static int neededCompactByteCount(int charCnt)
    {
        int result = ((charCnt + 1) * 7) / 8;
        return result;

    } /* neededCompactByteCount */

}
