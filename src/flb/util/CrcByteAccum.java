/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250429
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
 * CRC accumulator that handles one byte at a time.
 *
 * <p>
 *
 * A cyclic redundancy check (CRC) is an error-detecting code used detect
 * changes to digital data.
 *
 * This is accomplished by attaching a short check value, based on the
 * remainder of a polynomial division of the content, to said content.
 *
 * On retrieval, the CRC calculation is repeated and, in the event the check
 * values do not match, appropriate action can be taken with regard to the
 * detected data corruption.
 *
 * </p><p>
 *
 * CRCs are so called because the check (data verification) value is a
 * redundancy (it expands the data without adding information) and the
 * algorithm is based on cyclic codes. CRCs are popular because they are
 * simple to implement in binary hardware, easy to analyze mathematically,
 * and particularly good at detecting common errors caused by noise in
 * transmission channels. Because the check value has a fixed length, the
 * function that generates it is occasionally used as a hash function.
 *
 * </p><p>
 *
 * <b>Note:</b> Since the pattern is defined by a 32-bit integer value, and
 * produces a 32-bit result, at most a 32-bit CRC can be calculated.  Keep
 * in mind that when the high-order bit of the pattern is one, 33 bits of
 * pattern will actually be used, but only a 32-bit result will be produced.
 *
 * </p>
 *
 * See 
 * <a
 * href="https://en.wikipedia.org/wiki/Cyclic_redundancy_check">https://en.wikipedia.org/wiki/Cyclic_redundancy_check
 * </a>
 * for patern encoding details, etc.
 *
 * @see flb.tests.TestCrc flb.tests.TestCrc source for proof logic.
 *
 ***************************************************************************
 */
public class CrcByteAccum
{
    /**
     * Maximum number of CRC bytes supported is {@value} as defined by the
     * size of the integer implementation.
     */
    public static final int MAX_CRC_BYTE_CNT = Integer.BYTES;

    private final int mPattern;
    private final int mCrcByteCount;
    private final int mAlignMask;
    private final int mCrcValMask;
    private final int mLeftShift;
    private int mAccum = 0;
    private int mCrcVal = 0;

    /**
     * Constructor for class CrcByteAccum
     *
     * Pattern is assumed to actually contain a single one in the low-order
     * bit of the byte above the most significant byte of the given pattern.
     * Therefore the resulting CRC is always byte-aligned.
     *
     * @param pattern CRC generator pattern.
     *
     * @throws IllegalArgumentException When pattern is zero.
     *
     ***********************************************************************
     */
    public CrcByteAccum(int pattern)
        throws IllegalArgumentException
    {
        mPattern = pattern;
        if (0 == mPattern)
        {
            throw new IllegalArgumentException(
                "CRC generator pattern cannot be zero.");
        }
        mCrcByteCount = patternByteCount(mPattern);
        mAlignMask = 1 << ((8 * mCrcByteCount) - 1);
        mLeftShift = 8 * (mCrcByteCount - 1);
        // The next failed: 32-bit int and CRC yielded mask=0 for some reason
        mCrcValMask = (int)(~(~((long)0) << (8 * mCrcByteCount)));
        /*
        System.out.println(
            "CrcByteAccum: byteCnt="
            + Integer.toString(mCrcByteCount)
            + ", alignMsk=0x"
            + Integer.toHexString(mAlignMask).toUpperCase()
            + ", crcValMsk=0x"
            + Integer.toHexString(mCrcValMask).toUpperCase()
            + ", leftShift="
            + Integer.toString(mLeftShift)
            );
        //*/

    } /* CrcByteAccum */

    /**
     * Clears any accumulated information.
     *
     * Causes {@link #getCrc} and {@link #getCrcBytes} to return zero.
     *
     ***********************************************************************
     */
    public void clear()
    {
        mAccum = 0;
        mCrcVal = 0;
    } /* clear */

    /**
     * Gets the number of bytes required to containg the CRC result.
     *
     * @return The number of bytes required to containg the CRC result.
     *
     ***********************************************************************
     */
    public int getByteCount()
    {
        return mCrcByteCount;
    } /* getByteCount */

    /**
     * Gets the integer CRC result.
     *
     * @return The integer CRC result.
     *
     ***********************************************************************
     */
    public int getCrc()
    {
        return mCrcVal & mCrcValMask;
    } /* getCrc */

    /**
     * Gets the CRC result as a list of bytes.
     *
     * @return The CRC result as a list of bytes.
     *
     ***********************************************************************
     */
    public List<Byte> getCrcBytes()
    {
        int crcVal = getCrc();
        LinkedList<Byte> result = new LinkedList<>();

        for (int i = 0; i < mCrcByteCount; ++i)
        {
            result.addFirst((byte)(crcVal & 0x00FF));
            crcVal = crcVal >>> 8;
        }
        return result;

    } /* getCrcBytes */

    /**
     * Accumulates another byte into the CRC result.
     *
     * @param b Byte to accumulate into the CRC result.
     *
     ***********************************************************************
     */
    public void accum(byte b)
    {
        /*
        System.out.print(
            "  0x"
            + Integer.toHexString(mCrcVal).toUpperCase()
            + ".accum(0x"
            + Integer.toHexString(Byte.toUnsignedInt(b)).toUpperCase()
            + ")->0x"
            );
        //*/
        // Align byte with pattern.MSB and XOR into CRC
        mCrcVal ^= Byte.toUnsignedInt(b) << mLeftShift;

        for (int i = 0; i < 8; i++)
        {
            if (0 != (mCrcVal & mAlignMask)) /* test for MSB */
            {
                mCrcVal = ((mCrcVal << 1) ^ mPattern);
            }
            else
            {
                mCrcVal <<= 1;
            }
        }
        /*
        System.out.println(
            Integer.toHexString(mCrcVal).toUpperCase()
            );
        //*/
    } /* accum */

    /**
     * Accumulates all bytes in a given collection into the CRC result.
     *
     * @param bytes Collection of bytes to accumulate into the CRC result.
     *
     ***********************************************************************
     */
    public void accum(Collection<Byte> bytes)
    {
        for (byte b : bytes)
        {
            accum(b);
        }
    } /* accum */

    /**
     * Gets the number of bytes needed to contain the CRC calculated from a
     * given pattern.
     *
     * @param pattern CRC grenerator pattern to consider.
     *
     * @return The number of bytes needed to contain the CRC calculated
     *      using the given pattern.
     *
     ***********************************************************************
     */
    public static int patternByteCount(int pattern)
    {
        int leadZeroCnt = Integer.numberOfLeadingZeros(pattern);
        int sigBitCnt = Integer.SIZE - leadZeroCnt;
        int result = sigBitCnt / 8;

        /*
        System.out.println(
            "Integer size is "
            + Integer.toString(Integer.SIZE)
            + " bits == "
            + Integer.toString(Integer.BYTES)
            + " bytes.");
        //*/
        if (0 != (sigBitCnt % 8))
        {
            ++result;
        }
        if (Integer.BYTES < result)
        {
            throw new IllegalArgumentException(
                "CRC generator pattern ("
                + Integer.toString(result)
                + " bytes) cannot be larger than "
                + Integer.toString(Integer.BYTES)
                + " bytes.");
        }
        return result;
    } /* patternByteCount */
}
