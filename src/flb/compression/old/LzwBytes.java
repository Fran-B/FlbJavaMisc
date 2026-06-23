/**
 *
 * Copyright (C) 2024 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20241130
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
package flb.compression.old;

import java.util.LinkedList;
import java.util.List;

import java.util.HashMap;
import java.util.Map;


/**
 * LZW compression methods for lists of bytes.
 *
 ***************************************************************************
 */
public interface LzwBytes
{
    /** Code used to indicate dictionary reset */
    public static final int RESET_DICT_CODE = 0x0FFF;
    /** Compile-time flag controls System.out information */
    public static final boolean PUB_STATS = false;

    /** Internal class to use for counting things */
    public static class Counter
    {
        private int mCount = 0;
        /** Default constructor creates a zero count. */
        public Counter()
        {
        }
        /** Resets this count to zero */
        public void reset()
        {
            mCount = 0;
        }
        /** Increments this count by one. */
        public void increment()
        {
            ++mCount;
        }
        /** Obtains this count as an integer. 
         * @return This count as an integer. 
         */
        public int intValue()
        {
            return mCount;
        }
        /** Ontains this count as a string.
         * @return This count as a string.
         */
        public String toString()
        {
            return Integer.toString(mCount);
        }
    };

    /**
     * Used to count the number of dictionary resets during
     * compress/decompress calls.
     */
    public static Counter mResetCnt = new Counter();

    /**
     * Gets the number of times the dictionary was reset during last
     * operation.
     *
     * @return The number of times the dictionary was reset during last
     *      previous call of either {@link #compress} or {@link #decompress}
     *      methods.
     *
     ***********************************************************************
     */
    public static int getResetCount()
    {
        return mResetCnt.intValue();
    }

    /**
     * Compress the content of a give list of bytes.
     *
     * @param input List of bytes to compress.
     * @return List of bytes containing the compressed information.
     *
     ***********************************************************************
     *OK: Rot, tmp, r, NS,
     *NG: lcg, JpwUi, misc.jar
     */
    public static List<Byte> compress(List<Byte> input)
    {
        Map<List<Byte>, Integer> dictionary = new HashMap<>();
        initCompDict(dictionary);

        List<Byte> current = new LinkedList<Byte>();
        List<Integer> output = new LinkedList<Integer>();

        int inputCnt = 0;

        mResetCnt.reset();

        final boolean DBG_COMP = false;
        if (DBG_COMP)
        {
            System.out.println(
                "Compressing " + Integer.toString(input.size()) + " bytes:");
        }
        for (Byte b : input)
        {
            inputCnt++;
            int val = ((int)b) & 0x00FF;
            List<Byte> next = new LinkedList<Byte>(current);
            next.add(b);

            if (DBG_COMP)
            {
                System.out.print(
                    "  Cmp: b="+ Integer.toHexString(val).toUpperCase() + ", ");
            }
            if (dictionary.containsKey(next))
            {
                if (DBG_COMP)
                {
                    System.out.print("key found");
                }
                current = next;
            }
            else
            {
                Integer code = dictionary.get(current);
                if (DBG_COMP)
                {
                    System.out.print(
                        "key not found; output code "
                        + Integer.toHexString(code).toUpperCase());
                }
                output.add(code);
                if (dictionary.size() == RESET_DICT_CODE)
                {
                    output.add(RESET_DICT_CODE);
                    // Reinit dictionary
                    initCompDict(dictionary);
                    mResetCnt.increment();
                    if (DBG_COMP)
                    {
                        System.out.print(
                            ", reset "
                            + mResetCnt.toString()
                            + ", ic="
                            + Integer.toString(inputCnt)
                            + ", oc="
                            + Integer.toString(output.size())
                            + "");
                    }
                }
                else
                {
                    dictionary.put(next, dictionary.size());
                }
                current.clear();
                current.add(b);
            }
            if (DBG_COMP)
            {
                System.out.println("");
            }
        }
        if (!current.isEmpty())
        {
            if (DBG_COMP)
            {
                System.out.println("  Cmp: appending current.");
            }
            output.add(dictionary.get(current));
        }
        if (PUB_STATS)
        {
            System.out.println(
                "  Cmp: reset count = " + mResetCnt.toString());
        }
        if (DBG_COMP)
        {
            System.out.println(
                "Compress returning "
                + Integer.toString(output.size())
                + " codes.");
        }
        return int4kListToByteList(output);
    } /* compress */

    /**
     * Decompress the content of a give list of bytes.
     *
     * @param compressed List of bytes to decompress.
     * @return List of bytes containing the decompressed information.
     *
     ***********************************************************************
     */
    public static List<Byte> decompress(List<Byte> compressed)
    {
        Map<Integer, List<Byte>> dictionary = new HashMap<>();
        initDecompDict(dictionary);

        List<Integer> input = byteListToInt4kList(compressed);
        List<Byte> prev = new LinkedList<Byte>();
        List<Byte> output = new LinkedList<Byte>();

        mResetCnt.reset();

        final boolean DBG_DECOMP = false;
        if (DBG_DECOMP)
        {
            System.out.println(
                "Decompressing "
                + Integer.toString(input.size())
                + " codes from "
                + Integer.toString(compressed.size())
                + " bytes:");
        }
        for (Integer codeInt : input)
        {
            if (DBG_DECOMP)
            {
                System.out.print(
                        "  Dec: ci= "
                        + Integer.toHexString(codeInt).toUpperCase());
            }
            if (RESET_DICT_CODE == codeInt)
            {
                // Reinit dictionary
                initDecompDict(dictionary);
                prev.clear();
                mResetCnt.increment();
                if (DBG_DECOMP)
                {
                    System.out.print(
                        ",  reset " + mResetCnt.toString());
                }
            }
            else
            {
                List<Byte> entry = dictionary.get(codeInt);
                if (entry == null)
                {
                    entry = new LinkedList<Byte>(prev);
                    //entry.addAll(prev);
                    entry.add(prev.get(0));
                    if (DBG_DECOMP)
                    {
                        System.out.print(", not found");
                    }
                }
                else if (DBG_DECOMP)
                {
                    System.out.print(
                        ", elen=" + Integer.toString(entry.size()));
                }
                output.addAll(entry);
                if (!prev.isEmpty())
                {
                    Integer newCode = dictionary.size();
                    prev.add(entry.get(0));
                    dictionary.put(newCode, prev);
                    /*
                    if (DBG_DECOMP)
                    {
                        System.out.print(
                            ", add "
                            + Integer.toHexString(newCode).toUpperCase()
                            + ", len="
                            + Integer.toString(prev.size()));
                    }
                    //*/
                }
                prev = new LinkedList<Byte>(entry);
            }
            if (DBG_DECOMP)
            {
                System.out.println(
                    ", out len=" + Integer.toString(output.size()));
            }
        }
        if (PUB_STATS)
        {
            System.out.println(
                "  Dec: reset count = " + mResetCnt.toString());
        }
        if (DBG_DECOMP)
        {
            System.out.println(
                "Decompress returning "
                + Integer.toString(output.size())
                + " bytes.");
        }
        return output;

    } /* decompress */

    private static void initCompDict(Map<List<Byte>, Integer> dictionary)
    {
        List<Byte> mapKey = null;
        dictionary.clear();

        for (int i = 0; i < 256; i++)
        {
            mapKey = new LinkedList<Byte>();
            mapKey.add((byte)i);
            dictionary.put(mapKey, i);
        }
    } /* initCompDict */

    private static void initDecompDict(Map<Integer, List<Byte>> dictionary)
    {
        List<Byte> mapEntry = null;
        dictionary.clear();

        for (int mapKey = 0; mapKey < 256; mapKey++)
        {
            mapEntry = new LinkedList<Byte>();
            mapEntry.add((byte)mapKey);
            dictionary.put(mapKey, mapEntry);
            /*
            if (1 < mapEntry.size())
            {
                System.out.println(
                    "WARNING: decomp-map entry["
                    + Integer.toHexString(mapKey).toUpperCase()
                    + "] has len "
                    + Integer.toString(mapEntry.size()));
            }
            //*/
        }
    } /* initDecompDict */

    private static List<Byte> int4kListToByteList(List<Integer> input)
    {
        List<Byte> output = new LinkedList<Byte>();
        boolean havePrev = false;
        byte prevBits = 0;

        for (Integer thisVal : input)
        {
            if (havePrev)
            {
                output.add((byte)(prevBits | ((thisVal >> 8) & 0x0F)));
                output.add((byte)(thisVal & 0x0FF));
                havePrev = false;
            }
            else
            {
                output.add((byte)((thisVal >> 4) & 0x0FF));
                prevBits = (byte)((thisVal << 4) & 0x0F0);
                havePrev = true;
            }
        }
        if (havePrev)
        {
            output.add(prevBits);
        }
        return output;

    } /* int4kListToByteList */

    private static List<Integer> byteListToInt4kList(List<Byte> input)
    {
        List<Integer> output = new LinkedList<Integer>();
        int prevNibCnt = 0;
        int prevVal = 0;

        for (Byte thisVal : input)
        {
            int thisInt = ((int)thisVal) & 0x0FF;
            switch (prevNibCnt)
            {
            case 0:
                prevVal = (thisInt << 4) & 0x0FF0;
                prevNibCnt = 2;
                break;
            case 1:
                output.add(prevVal | thisInt);
                prevNibCnt = 0;
                break;
            case 2:
                output.add(prevVal | ((thisInt >>> 4) & 0x00F));
                prevNibCnt = 1;
                prevVal = (thisInt << 8) & 0x0F00;
                break;
            default:
                throw new RuntimeException(
                    "Unexpected Nib-Cnt ("
                    + Integer.toString(prevNibCnt)
                    + ") in byteListToInt4kList");
            }
        }
        /*
         * No leftover nibbles is great.
         * One leftover nibble is padding to ignore.
         * Two leftover nibbles means something is wrong.
         */
        if (2 == prevNibCnt)
        {
            throw new RuntimeException(
                "Invalid LZW decode byte count "
                + Integer.toString(input.size()));
        }
        return output;

    } /* byteListToInt4kList */
}
