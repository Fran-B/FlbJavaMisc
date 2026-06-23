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

//import java.util.Collection;
import java.util.List;
import java.util.LinkedList;

/**
 * Abstraction that defines top-level class for packing and unpacking
 * positive integers with fewer significant bits than are contained by
 * normal integers.
 *
 * <p>
 *
 * Packing integers typically produces a list of bytes in order to minimize
 * the amount of unused space for packed information. Unpacking would
 * logically produce a list of integers since that is the smallest value
 * that can contain more than eight bits.
 *
 * </p><p>
 *
 * Enforced Assumptions:
 * </p>
 * <ul>
 *   <li>
 *     All coded integers must be positive so the supported maximum number
 *     of significant bits is one less than the number of bits in an
 *     integer.
 *   </li>
 *   <li>
 *     Algorithms that use a varying number of significant bits will process
 *     input values individually in order to alter the number of significant
 *     bits at appropriate points during the pack, or unpack, process.
 *   </li>
 * </ul>
 *
 * @param <T> Type of value stored in output list.
 *
 ***************************************************************************
 */
public abstract class SmallIntBitPacking<T>
{
    /** Maximum number of significant bits supported. */
    public static final int MAX_BIT_COUNT = Integer.SIZE - 1;

    /** {@link List} where output values are collected. */
    protected final List<T> mOutputList;
    /**
     * Current number of significant bits in each integer (packed input or
     * unpacked output)
     */
    protected int mSigBitCount = MAX_BIT_COUNT;
    /** Flag to enable debug output to STDOUT. */
    protected boolean mDbgEnabled = false;

    /**
     * Default constructor for class SmallIntBitPacking
     *
     * Uses MAX_BIT_COUNT and output list created during construction.
     *
     ***********************************************************************
     */
    public SmallIntBitPacking()
    {
        this(MAX_BIT_COUNT);
    } /* SmallIntBitPacking */

    /**
     * Simple constructor for class SmallIntBitPacking.
     *
     * Uses an output list created during construction.
     *
     * @param sigBitCount Initial number of significant bits in an unpacked
     *      integer.
     *
     * @throws IllegalArgumentException When sigBitCount is not valid.
     *
     ***********************************************************************
     */
    public SmallIntBitPacking(int sigBitCount)
        throws IllegalArgumentException
    {
        this(sigBitCount, null);
    } /* SmallIntBitPacking */

    /**
     * Full constructor for class SmallIntBitPacking.
     *
     * @param sigBitCount Initial number of significant bits in an unpacked
     *      integer.
     *
     * @param outputList List of values to accumulate output values into.
     *      Passing null will cause one to be created.
     *
     * @throws IllegalArgumentException When sigBitCount is not valid.
     *
     ***********************************************************************
     */
    public SmallIntBitPacking(int sigBitCount, List<T> outputList)
        throws IllegalArgumentException
    {
        assertValidBitCount(sigBitCount);
        mSigBitCount = sigBitCount;

        if (null == outputList)
        {
            outputList = new LinkedList<T>();
        }
        mOutputList = outputList;
    } /* SmallIntBitPacking */

    /**
     * Gets the current size of the list being used to accumulate output
     * values.
     *
     * @return The current size of the list being used to accumulate output
     *      values.
     *
     ***********************************************************************
     */
    public int getOutputSize()
    {
        return mOutputList.size();
    } /* getOutputList */

    /**
     * Gets the list being used to accumulate output values into.
     *
     * @return The list being used to accumulate output values into.
     *
     ***********************************************************************
     */
    public List<T> getOutputList()
    {
        return mOutputList;
    } /* getOutputList */

    /**
     * Gets the current number of significant bits in an unpacked integer.
     *
     * @return The current number of significant bits in an unpacked
     *      integer.
     *
     ***********************************************************************
     */
    public int getSigBitCount()
    {
        return mSigBitCount;
    } /* getSigBitCount */

    /**
     * Sets the number of significant bits in an unpacked integer.
     *
     * @param sigBitCount Number of significant bits in an unpacked integer
     *      after this call.
     *
     * @throws IllegalArgumentException When sigBitCount is not valid.
     *
     ***********************************************************************
     */
    public void setSigBitCount(int sigBitCount)
        throws IllegalArgumentException
    {
        assertValidBitCount(sigBitCount);
        mSigBitCount = sigBitCount;
    } /* setSigBitCount */

    /**
     * Returns true if no bits have yet been accumulated.
     *
     * @return true if no bits have yet been accumulated.
     *
     ***********************************************************************
     */
    public boolean isEmpty()
    {
        return mOutputList.isEmpty() && isBufferEmpty();
    } /* isEmpty */

    /**
     * Returns true when all accumulated bits have been added to the list.
     * <p>
     *
     * Accumulating a number of bits that differs from a multiple of eight
     * will often cause a number of "remainder" bits to be held in a
     * bit-buffer waiting to be "joined" with bits from the next value.
     * This method determines if that buffer is empty.
     *
     * </p>
     * @return true when all accumulated bits have been added to the list.
     *
     ***********************************************************************
     */
    abstract public boolean isBufferEmpty();

    /**
     * Adds or discards any buffered bits as appropriate for the process
     * being implemented.
     * 
     * <ul>
     *   <li>
     *     Will cause no change if {@link #isBufferEmpty()} returns true
     *     upon entry.
     *   </li>
     *   <li>
     *     {@link #isBufferEmpty()} will return false after this call.
     *   </li>
     *   <li>
     *     Processing more "input" after this call may corrupt the integrity
     *     of values in the output list.
     *   </li>
     * </ul>
     *
     ***********************************************************************
     */
    abstract public void flush();

    /**
     * Asserts that the given value is a valid number of significant bits.
     *
     * @param sigBitCount Number of significant bits to initially accumulate
     *      from each integer.
     *
     * @throws IllegalArgumentException When sigBitCount is not valid.
     *
     ***********************************************************************
     */
    protected static void assertValidBitCount(int sigBitCount)
        throws IllegalArgumentException
    {
        if (MAX_BIT_COUNT < sigBitCount)
        {
            throw new IllegalArgumentException(
                "Significant bit count of "
                + Integer.toString(sigBitCount)
                + " exceeds allowed maximum of "
                + Integer.toString(MAX_BIT_COUNT));
        }
        else if (0 > sigBitCount)
        {
            throw new IllegalArgumentException(
                "Negative significant bit count not allowed");
        }
    } /* assertValidBitCount */

    /**
     * Enables, or disables, debug output.
     *
     * @param isEnabled Set true to enable debug output, false to disable.
     *
     ***********************************************************************
     */
    public void setDebugEnabled(boolean isEnabled)
    {
        mDbgEnabled = isEnabled;
    } /* setDebugEnabled */

    /**
     * Publishes a debug message to STDOUT.
     *
     * @param msg String to be output with newline appended.
     *
     ***********************************************************************
     */
    protected void dbgPub(String msg)
    {
        if (mDbgEnabled)
        {
            System.out.println(msg);
        }
    }

    /**
     * Converts an integer value to a hex string with a minimum of two digits.
     *
     * @param val Value to convert.
     * @return {@code val} converted to a hex string prefixed with 0x.
     *
     ***********************************************************************
     */
    protected static String intToHex(int val)
    {
        //return "0x" + Integer.toHexString(val).toUpperCase();
        return "0x" + Formatting.hexNumStrMinWidth(2, val).toUpperCase();
    }
}
