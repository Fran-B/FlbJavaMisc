/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250927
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
import java.util.List;
import java.util.LinkedList;

/**
 * Object to pack significant bits of "small integers".
 *
 * Sequentially accumulates "significant" bits from
 * integers into a list of bytes.
 * <p>
 *
 * When the number of significant bits varies within the overall list
 * of values, a specialized implementation must be created that
 * modifies the number of significant bits being packed at the
 * appropriate point between calls of the {@link #add} method.
 *
 * </p>
 *
 * @see SmallIntBitPacking SmallIntBitPacking for assumptions etc.
 * @see SmallIntUnpacker
 *
 ***************************************************************************
 */
public class SmallIntPacker extends SmallIntBitPacking<Byte>
{
    private int mAccumBitCount = 0;
    private int mAccumBits = 0;
    private int mAccumValCount = 0;

    /**
     * Default constructor for class SmallIntPacker.
     *
     * Uses MAX_BIT_COUNT and internally created list.
     *
     ***********************************************************************
     */
    public SmallIntPacker()
    {
        super();
    } /* SmallIntPacker */

    /**
     * Simple constructor for class SmallIntPacker.
     *
     * Uses an internally created list of bytes.
     *
     * @param sigBitCount Number of significant bits to initially accumulate
     *      from each integer.
     *
     * @throws IllegalArgumentException When sigBitCount is not valid.
     *
     ***********************************************************************
     */
    public SmallIntPacker(int sigBitCount)
        throws IllegalArgumentException
    {
        super(sigBitCount);
    } /* SmallIntPacker */

    /**
     * Full constructor for class SmallIntPacker.
     *
     * @param sigBitCount Number of significant bits to initially accumulate
     *      from each integer.
     *
     * @param outputList List of bytes to append accumulated bytes into.
     *      Passing null will cause one to be created.
     *
     * @throws IllegalArgumentException When sigBitCount is not valid.
     *
     ***********************************************************************
     */
    public SmallIntPacker(int sigBitCount, List<Byte> outputList)
        throws IllegalArgumentException
    {
        super(sigBitCount, outputList);
    } /* SmallIntPacker */

    /**
     * {@inheritDoc}
     *
     ***********************************************************************
     */
    public boolean isBufferEmpty()
    {
        return (0 == mAccumBitCount);
    } /* isBufferEmpty */

    /**
     * {@inheritDoc}
     *
     * Adds any buffered bits into the list as if a zero value was added and
     * any extra bits were discarded.  
     *
     ***********************************************************************
     */
    public void flush()
    {
        //*
        dbgPub(
            "    flush: abc=" + Integer.toString(mAccumBitCount)
            + ", ab=" + intToHex(mAccumBits)
            + "");
        // */
        if (!isBufferEmpty())
        {
            appendAccumBits();
        }
    } /* flush */

    /**
     * Gets the total number of values accumulated.
     *
     * @return the total number of values accumulated.
     *
     ***********************************************************************
     */
    public int getAccumValCount()
    {
        return mAccumValCount;
    } /* getAccumValCount */

    private int getLeftShift(int outBitCount)
    {
        // how much must the rem-bits be shifted into position
        int leftShift = 8 - (mAccumBitCount + outBitCount);
        if (0 > leftShift)
        {
            throw new RuntimeException(
                "Unexpectred left-shift " + Integer.toString(leftShift));
        }
        //*
        dbgPub(
            "    ls=" + Integer.toString(leftShift)
            );
        //*/
        return leftShift;
    } /* getLeftShift */

    /**
     * Method that unconditionally appends the currently accumulated bits to
     * the output list, then clears the bit buffer information.
     *
     ***********************************************************************
     */
    protected void appendAccumBits()
    {
        //*
        dbgPub(
            "    append " + intToHex(mAccumBits)
            + ", abc=" + Integer.toString(mAccumBitCount)
            );
        //*/
        mOutputList.add((byte)(mAccumBits & 0x0FF));
        mAccumBits = 0;
        mAccumBitCount = 0;
    } /* appendAccumBits */

    /**
     * Appends the significant bits from the given value to the currently
     * accumulated bits.
     *
     * @param value Value whose significant bits should be added.
     *
     ***********************************************************************
     */
    public void add(int value)
    {
        ++mAccumValCount;

        // number of value-bits that remain to be accumulated
        int remBitCount = mSigBitCount;
        int remBitMask = ~((~0) << remBitCount);

        // discard unwanted high-order bits
        value &= remBitMask;

        //*
        dbgPub(
            "Packing " + intToHex(value)
            + " for " + Integer.toString(mSigBitCount)
            + " bits; abc="
            + Integer.toString(mAccumBitCount)
            + ", ab=" + intToHex(mAccumBits)
            );
        //*/
        if (!isBufferEmpty())
        {
            // number of bits that can be output
            int outBitCount = 8 - mAccumBitCount;
            //*
            dbgPub(
                "    rbc=" + Integer.toString(remBitCount)
                + ", obc=" + Integer.toString(outBitCount)
                );
            //*/

            if (outBitCount <= remBitCount)
            {
                // what will remain after bit accumulation
                remBitCount -= outBitCount;
                remBitMask = ~((~0) << remBitCount);
            }
            else
            {
                outBitCount = remBitCount;
                remBitCount = 0;
            }
            // accumulate bits
            int leftShift = getLeftShift(outBitCount);
            mAccumBits |= (value >>> remBitCount) << leftShift;
            mAccumBitCount += outBitCount;

            // discard accumulated bits
            value &= remBitMask;

            if (8 == mAccumBitCount)
            {
                appendAccumBits();
            }
            else if (8 < mAccumBitCount)
            {
                throw new RuntimeException(
                    Integer.toString(mAccumBitCount)
                    + " bits accumulated into byte!");
            }
        }
        while ((8 <= remBitCount) && isBufferEmpty())
        {
            // prepard to accumulate the next 8 bits
            remBitCount -= 8;
            remBitMask = ~((~0) << remBitCount);
            //*
            dbgPub(
                "    rbc=" + Integer.toString(remBitCount)
                + ", rbm=" + intToHex(remBitMask)
                + ", val=" + intToHex(value)
                );
            //*/
            // 8 bits so OR is not required
            mAccumBits = value >>> remBitCount;
            appendAccumBits();

            // discard accumulated bits
            value &= remBitMask;
        }
        if ((8 <= remBitCount) && !isBufferEmpty())
        {
            throw new RuntimeException(
                Integer.toString(mAccumBitCount)
                + " bits accumulated when expecting zero!");
        }
        if (0 < remBitCount)
        {
            // number of bits that can be output
            int outBitCount = 8 - mAccumBitCount;
            //*
            dbgPub(
                "    rbc=" + Integer.toString(remBitCount)
                + ", obc=" + Integer.toString(outBitCount)
                );
            //*/

            if (outBitCount <= remBitCount)
            {
                remBitCount -= outBitCount;
            }
            else
            {
                outBitCount = remBitCount;
                remBitCount = 0;
            }
            // how much must the rem-bits be shifted into position
            int leftShift = getLeftShift(outBitCount);
            mAccumBits |= (value >>> remBitCount) << leftShift;
            mAccumBitCount += outBitCount;

            if (8 == mAccumBitCount)
            {
                appendAccumBits();
            }
            else if (8 < mAccumBitCount)
            {
                throw new RuntimeException(
                    Integer.toString(mAccumBitCount)
                    + " bits accumulated into byte!");
            }
            else if (0 < remBitCount)
            {
                throw new RuntimeException(
                    Integer.toString(remBitCount)
                    + " bits remain upon add() completion!");
            }
        }
        //*
        dbgPub(
            "    addend: abc=" + Integer.toString(mAccumBitCount)
            + ", ab=" + intToHex(mAccumBits)
            + "");
        // */
    } /* add */

    /**
     * Appends the significant bits from all values in the given collection
     * to the currently accumulated bits.
     *
     * @param values {@link Collection} of {@link Integer} values whose
     *      significant bits should all be accumulated.
     *
     ***********************************************************************
     */
    public void addAll(Collection<Integer> values)
    {
        for (Integer value : values)
        {
            add(value);
        }
    } /* addAll */

    /**
     * Appends the significant bits from all bytes in the given collection
     * to the currently accumulated bits.
     *
     * @param values {@link Collection} of {@link Byte} values whose
     *      significant bits should all be accumulated.
     *
     * @throws RuntimeException When SigBitCount exceeds 8
     *
     ***********************************************************************
     */
    public void addAllBytes(Collection<Byte> values)
        throws RuntimeException
    {
        if (8 < mSigBitCount)
        {
            throw new RuntimeException(
                "Bytes cannot supply "
                + Integer.toString(mSigBitCount)
                + " significant bits.");
        }
        for (Byte value : values)
        {
            add(Byte.toUnsignedInt(value));
        }
    } /* addAllBytes */
}
