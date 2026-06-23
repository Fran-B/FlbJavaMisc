/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251006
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
import java.util.function.Predicate;
import java.util.List;
import java.util.LinkedList;

/**
 * Object for unpacking n-bit integer values.
 * <p>
 *
 * This class is useful for recovering a list of n-bit integers from a
 * collection of Byte values that do not include any insignificant zero
 * bits.
 *
 * </p><p>
 *
 * The process of unpacking integers that were packed using varying lengths
 * is that the unpack process needs to check each unpacked value to see if
 * it signals a need to change the number of siginficant bits to unpack.  It
 * can be further complicated when it is undesirable to store the "signal
 * value" in the output.  A "validating" {@link Predicate} is used to
 * accomplish that task by only storing "valid" integer values that are
 * identified by the "validator" returning true.
 *
 * </p><p>
 *
 * A default validator that considers all values valid is created by default.
 * The reason for not accepting a validator during construction is that most
 * validators will want to be able to reference the instance calling them in
 * order to alter the number of significant bits during the call.
 *
 * </p>
 *
 * @see SmallIntBitPacking SmallIntBitPacking for assumptions etc.
 * @see SmallIntPacker
 *
 ***************************************************************************
 */
public class SmallIntUnpacker extends SmallIntBitPacking<Integer>
{
    /* * Maximum number of significant bits supported. * /
    public static final int MAX_BIT_COUNT = Integer.SIZE - 1;

    private final List<Integer> mOutputList;
    private int mSigBitCount = MAX_BIT_COUNT;
    // */

    private int mAccumBitCount = 0;
    private int mAccumBits = 0;

    private static final Predicate<Integer> ALWAYS_TRUE =
        new Predicate<>()
        {
            @Override
            public boolean test(Integer source)
            {
                return true;
            }
        };

    private Predicate<Integer> mValidator = ALWAYS_TRUE;

    /**
     * Default constructor for class SmallIntUnpacker
     *
     * Uses MAX_BIT_COUNT and internally created list.
     *
     ***********************************************************************
     */
    public SmallIntUnpacker()
    {
        super();
    } /* SmallIntUnpacker */

    /**
     * Simple constructor for class SmallIntUnpacker
     *
     * Uses an internally created list of bytes.
     *
     * @param sigBitCount Initial number of significant bits to unpack into
     *      each integer.
     *
     * @throws IllegalArgumentException When sigBitCount is not valid.
     *
     ***********************************************************************
     */
    public SmallIntUnpacker(int sigBitCount)
        throws IllegalArgumentException
    {
        super(sigBitCount);
    } /* SmallIntUnpacker */

    /**
     * Full constructor for class SmallIntUnpacker
     *
     * @param sigBitCount Initial number of significant bits to unpack into
     *      each integer.
     *
     * @param outputList List of integers to unpack values into.
     *      Passing null will cause one to be created.
     *
     * @throws IllegalArgumentException When sigBitCount is not valid.
     *
     ***********************************************************************
     */
    public SmallIntUnpacker(int sigBitCount, List<Integer> outputList)
    {
        super(sigBitCount, outputList);
    } /* SmallIntUnpacker */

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
     * Discards any buffered bits considering them to be padding used to
     * fill the last byte.
     *
     ***********************************************************************
     */
    public void flush()
    {
        /*
        dbgPub(
            "Flushing " + Integer.toString(mAccumBitCount) + " bits.");
        //*/
        if (!isBufferEmpty())
        {
            clearAccumBits();
        }
    } /* flush */

    /**
     * Method that unconditionally appends the currently accumulated bits to
     * the output list, then calls {@link #clearAccumBits}.
     *
     ***********************************************************************
     */
    protected void appendAccumBits()
    {
        mOutputList.add(mAccumBits);
        clearAccumBits();
    } /* appendAccumBits */

    /**
     * Method that unconditionally clears all information regarding
     * partially accumulated bits.
     *
     ***********************************************************************
     */
    protected void clearAccumBits()
    {
        mAccumBits = 0;
        mAccumBitCount = 0;
    } /* clearAccumBits */

    /**
     * Sets the value validator to use going forward.  This method is
     * expected to be called only once before any values are unpacked, but
     * it should be safe to call at any time.  The given validator should
     * return true when the given value should be appended to the output and
     * false when it should be discarded.  It is perfectly safe to modify
     * the number of significant bits to unpack during the validation call.
     *
     * @param newVal {@link Predicate} accepting integer to check if said
     *      integer is validate to be appended to the output.
     *
     * @throws IllegalArgumentException When newVal is null.
     *
     ***********************************************************************
     */
    public void setValidator(Predicate<Integer> newVal)
        throws IllegalArgumentException
    {
        if (null == newVal)
        {
            throw new IllegalArgumentException(
                "Validator not allowed to be null");
        }
        mValidator = newVal;
    } /* setValidator */

    /**
     * Appends the bits from the given byte-value to the currently
     * accumulated bits and conditionally adds new integers to the output as
     * enough significant bits are accumulated.
     *
     * @param bits Byte-value whose bits should be added.
     *
     ***********************************************************************
     */
    public void add(byte bits)
    {
        int remBitCount = 8;
        int remBits = Byte.toUnsignedInt(bits);
        int max = 9;

        /*
        dbgPub(
            "Unpacking " + byteToHex(bits)
            + " for " + Integer.toString(mSigBitCount)
            + " bits.");
        //*/
        while ((0 < remBitCount) && (0 <= max--))
        {
            int neededBitCount = mSigBitCount - mAccumBitCount;

            /*
            dbgPub(
                "    rbc=" + Integer.toString(remBitCount)
                + ", nbc=" + Integer.toString(neededBitCount)
                );
            //*/
            if (neededBitCount > remBitCount)
            {
                mAccumBits = (mAccumBits << remBitCount) | remBits;
                mAccumBitCount += remBitCount;
                remBitCount = 0;
            }
            else // will fill sig bits
            {
                remBitCount -= neededBitCount;

                int addBits = remBits >> remBitCount;

                mAccumBits = (mAccumBits << neededBitCount) | addBits;
                mAccumBitCount += neededBitCount;

                remBits &= ~((~0) << remBitCount);

                if (mAccumBitCount >= mSigBitCount) // bit buffer is full
                {
                    if (mValidator.test(mAccumBits))
                    {
                        appendAccumBits();
                    }
                    else
                    {
                        clearAccumBits();
                    }
                }
            } // end will fill sig bits
        }
    } /* add */

    /*
    private static String byteToHex(byte val)
    {
        StringBuilder buff = new StringBuilder("0x");
        String hex =
            Integer.toHexString(Byte.toUnsignedInt(val)).toUpperCase();
        if (1 == hex.length())
        {
            buff.append("0");
        }
        buff.append(hex);
        return buff.toString();
    } /**/

    /**
     * Appends the bits from all values in the given collection
     * to the currently accumulated bits.
     *
     * @param values {@link Collection} of {@link Byte} values whose
     *      bits should all be accumulated.
     *
     * @see #add
     *
     ***********************************************************************
     */
    public void addAll(Collection<Byte> values)
    {
        /*
        dbgPub(
            "unpacking "
            + Integer.toString(mSigBitCount)
            + "-bit values from "
            + Integer.toString(values.size())
            + " bytes.");
        //*/
        for (Byte value : values)
        {
            add(value);
        }
    } /* addAll */
}
