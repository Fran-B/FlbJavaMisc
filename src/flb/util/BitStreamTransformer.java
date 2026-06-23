/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260204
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

import java.util.function.LongFunction;
import java.util.Objects;

/*
//import java.util.Collection;
import java.util.List;
import java.util.LinkedList;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
*/

/**
 * Object that transforms values in a bit-stream into compacted or
 * uncompacted values.
 * <p>
 *
 * Compacting is similar to compression in that it reduces or expands the
 * amount of memory used by items as defined by the number of significant
 * bits in input and output values.  The difference is that compaction only
 * discards bits that are known to not be in use.  Compression makes an
 * effort to discover repeated patterns in the input and replace them with
 * smaller "replacement values".
 * 
 * An example might be "compacting" 12-bit integer values into 8-bit bytes
 * such that every two input values (24 bits) is represented by three bytes
 * (24 bits) of output rather than three whole integers (96 bits).  The
 * reverse is also possible.
 *
 * </p><p>
 *
 * An instance of this class implements a simple engine that accepts input
 * values until it has accumulated enough bits to create an output value.
 * Using an iterator for {@code input} and an instance of this class called
 * {@code transform}, usage would go something like:
 *
 * </p>
 * <pre>{@code     while (input.hasNext())
 *    {
 *        while (!transform.isFull() && input.hasNext())
 *        {
 *            transform.input(input.next());
 *        }
 *        while (transform.isFull())
 *        {
 *            output.add(transform.getValue());
 *        }
 *    }
 *    // assuming extra bits should not be discarded
 *    if (!transform.isEmpty())
 *    {
 *        while (!transform.isFull())
 *        {
 *            transform.input(PAD_VAL);
 *        }
 *        while (transform.isFull())
 *        {
 *            output.add(transform.getValue());
 *        }
 *    }
 *    // discard anything remaining
 *    transform.flush();
 * }</pre>
 * <p>
 *
 * <b>Note</b> that when compacting, any leftover bits that do not fill an
 * output value need to be moved into an output value.  That is the reason
 * for adding {@code PAD_VAL} before flushing anything that remains.  This
 * would not be needed when expanding, because the remaining bits are known
 * to not be part of the original input that was compacted.
 *
 * </p><p>
 *
 * The choice of {@code PAD_VAL} is important when compacting input values
 * containing fewer bits than output values.  This is because it is possible
 * that only one bit is waiting to be output when no more input exists.  In
 * that case, the output will contain an entire {@code PAV_VAL} that was not
 * part of the original input.  Therefore, care must be taken so that the
 * using logic known if the last value obtained during expansion should be
 * discarded or not.
 *
 * </p>
 * @param <T> Type of {@link Number} used as input.
 * @param <V> Type of object, usually {@link Number}, used as output.
 *
 ***************************************************************************
 */
public class BitStreamTransformer<T extends Number,V>
{
    private final LongFunction<V> mLongOutTransform;

    private long mAccumVal = 0;
    private long mOverflowVal = 0;
    private long mValMaskIn;
    private long mValMaskOut;

    private int mAccumValBitCnt = 0;
    private int mOverflowBitCnt = 0;

    private int mInValueBitCnt;
    private int mOutValueBitCnt;

    /**
     * Constructor for class BitStreamTransformer
     *
     *
     * @param inputBitCount Initial number of bits in an input value.
     * @param outputBitCount Initial number of bits in an output value.
     * @param longOutTransform {@link LongFunction} returning type {@code V}
     *      for transforming a primitive long value into a {@code V} instance.
     *
     * @throws IllegalArgumentException When one of the bit-count values is
     *      illegal.
     * @throws NullPointerException When {@code longOutTransform} is null.
     *
     ***********************************************************************
     */
    public BitStreamTransformer(
        int inputBitCount, int outputBitCount, LongFunction<V> longOutTransform)
        throws IllegalArgumentException, NullPointerException
    {
        assertBitCountValid(inputBitCount, "input");
        assertBitCountValid(outputBitCount, "output");

        mLongOutTransform =
            Objects.requireNonNull(
                longOutTransform,
                "longOutTransform function must not be null.");
        mInValueBitCnt  = inputBitCount;
        mOutValueBitCnt = outputBitCount;

        mValMaskIn  = createValueMask(inputBitCount);
        mValMaskOut = createValueMask(outputBitCount);

    } /* BitStreamTransformer */

    /**
     * Internal method used to update the bit processing buffer with any
     * bits currently held in the overflow buffer.
     *
     ***********************************************************************
     */
    protected void accumulateOverflow()
    {
        if ((0 != mOverflowBitCnt) && (mAccumValBitCnt < mOutValueBitCnt))
        {
            int availBitCnt = mOutValueBitCnt - mAccumValBitCnt;
            if (availBitCnt > mOverflowBitCnt)
            {
                availBitCnt = mOverflowBitCnt;
            }
            int rshift = mOverflowBitCnt - availBitCnt;
            long newBits =
                (mOverflowVal >>> rshift) & createValueMask(availBitCnt);
            mAccumVal = (mAccumVal << availBitCnt) | newBits;
            mAccumValBitCnt += availBitCnt;
            mOverflowBitCnt -= availBitCnt;

            if (0 == mOverflowBitCnt)
            {
                mOverflowVal = 0;
            }
            else
            {
                mOverflowVal &= createValueMask(mOverflowBitCnt);
            }
        }
    } /* accumulateOverflow */

    /**
     * Obtains the current maximum input value.
     *
     * @return The current maximum input value.
     *
     ***********************************************************************
     */
    public long getMaxIn()
    {
        return mValMaskIn;
    } /* getMaxIn */

    /**
     * Obtains the current maximum output value.
     *
     * @return The current maximum output value.
     *
     ***********************************************************************
     */
    public long getMaxOut()
    {
        return mValMaskOut;
    } /* getMaxOut */

    /**
     * Obtains the value currently held in the processing buffer.
     *
     * @return Value currently held in the processing buffer.
     *
     * @throws BitStreamException if {@link isFull} returns false.
     *
     ***********************************************************************
     */
    public V getValue()
        throws BitStreamException
    {
        long longResult = 0;
        if (!isFull())
        {
            throw new BitStreamException(
                "Transformer has no value for get to return.");
        }
        if (mAccumValBitCnt < mOutValueBitCnt)
        {
            accumulateOverflow();
        }
        if (mAccumValBitCnt < mOutValueBitCnt)
        {
            int xtraBitCnt = mOutValueBitCnt - mAccumValBitCnt;
            longResult = (mAccumVal >>> xtraBitCnt);

            mAccumVal &= createValueMask(xtraBitCnt);
            mAccumValBitCnt = xtraBitCnt;
        }
        else if (mAccumValBitCnt == mOutValueBitCnt)
        {
            longResult = mAccumVal;
            mAccumValBitCnt = 0;
        }
        else // should never happen
        {
            throw new BitStreamException(
                "Transformer bit-count logic error.");
        }
        longResult &= mValMaskOut;
        return mLongOutTransform.apply(longResult);
    } /* getValue */

    /**
     * Clears all bufferred input.
     * <p>
     *
     * <b>Note</b> that this method will discard all bits waiting to be
     * output, as indicated by {@link #isEmpty} returning false.  It is up
     * to the caller to know if it is okay to discard those bits, or to
     * input bits until {@link #isFull} indicates that {@link #getValue} can
     * be used to obtain them.
     *
     * </p>
     ***********************************************************************
     */
    public void flush()
    {
        mAccumVal = 0;
        mOverflowVal = 0;
        mAccumValBitCnt = 0;
        mOverflowBitCnt = 0;
    } /* flush */

    /**
     * Gets the current number of bits in an input value.
     *
     * @return Current number of bits to place in an input value.
     *
     ***********************************************************************
     */
    public int getBitCountInput()
    {
        return mInValueBitCnt;
    } /* getBitCountInput */

    /**
     * Gets the current number of bits in an output value.
     *
     * @return Current number of bits to place in an output value.
     *
     ***********************************************************************
     */
    public int getBitCountOutput()
    {
        return mOutValueBitCnt;
    } /* getBitCountOutput */

    /**
     * Determines if a given value is less than the current maximum input
     * value.
     *
     * The parameter is a primitive long value in order to force the caller
     * to appropriately deal with any potential sign extension during
     * conversion.
     *
     * @param val Long value to check.
     *
     * @return True if the {@code val} is less than the current maximum
     *      input value; false if not.
     *
     ***********************************************************************
     */
    public boolean isLessThanMaxIn(long val)
    {
        return (val < mValMaskIn);
    } /* isLessThanMaxIn */

    /**
     * Determines if a given value is less than the current maximum output
     * value.
     *
     * The parameter is a primitive long value in order to force the caller
     * to appropriately deal with any potential sign extension during
     * conversion.
     *
     * @param val Long value to check.
     *
     * @return True if the {@code val} is less than the current maximum
     *      output value; false if not.
     *
     ***********************************************************************
     */
    public boolean isLessThanMaxOut(long val)
    {
        /*
        System.out.printf(
            "  ****  BST.iLTMO(0x%02X < 0x%02X)->%b\n",
            val, mValMaskOut, (val < mValMaskOut));
        //*/
        return (val < mValMaskOut);
    } /* isLessThanMaxOut */

    /**
     * Delivers input into the processing buffer.
     *
     * @param bits Value to input.
     *
     * @throws BitStreamException if {@link isFull} returns true.
     * @throws NullPointerException if {@code bits} is null.
     *
     ***********************************************************************
     */
    public void input(T bits)
        throws BitStreamException,  NullPointerException
    {
        inputLong(bits.longValue() & mValMaskIn);
    } /* input */

    /**
     * Delivers the currently allowed maximum input value into the
     * processing buffer.
     *
     * @throws BitStreamException if {@link isFull} returns true.
     *
     ***********************************************************************
     */
    public void inputMaxIn()
    {
        inputLong(mValMaskIn);
    } /* inputMaxIn */

    /**
     * Delivers properly masked long input into the processing buffer.
     *
     * @param longVal Masked long value to input.
     *
     * @throws BitStreamException if {@link isFull} returns true.
     *
     ***********************************************************************
     */
    protected void inputLong(long longVal)
    {
        if (isFull())
        {
            throw new BitStreamException(
                "Transformer buffer is full; no room to add bits.");
        }
        accumulateOverflow();
        if (0 != mOverflowBitCnt)
        {
            int newOverflowBitCnt = mOverflowBitCnt + mInValueBitCnt;

            if (Long.SIZE < newOverflowBitCnt)
            {
                throw new BitStreamException(
                    "Transformer overflow; cannot add "
                    + Integer.toString(mInValueBitCnt)
                    + " bits to "
                    + Integer.toString(mOverflowBitCnt)
                    + " bits currently being held.");
            }
            mOverflowVal = mOverflowVal << mInValueBitCnt;
        }
        mOverflowVal |= longVal;
        mOverflowBitCnt += mInValueBitCnt;
    } /* inputLong */

    /**
     * Determines if there are no bits currently stored in the processing
     * buffer.
     *
     * This is not the opposite of {@link isFull} in that it is possible for
     * input bits to exist in the processing buffer that do not "complete" an
     * output value.
     *
     * @return True if there are no bits currently stored in the processing
     *      buffer, false otherwise.
     *
     ***********************************************************************
     */
    public boolean isEmpty()
    {
        return (0 == mAccumValBitCnt) && (0 == mOverflowBitCnt);
    } /* isEmpty */

    /**
     * Determines if there currently is a value waiting to be gotten.
     *
     * It is important to note that the provided answer requires a
     * comparison between the number of bits currently held in the
     * processing buffer and the currently set number of bits in an output
     * value.  If this returns true and then {@link setBitCountOutput} is
     * called, it is entirely possible this method will then return false
     * even though {@link getValue} has not yet been called.  The opposite
     * transition from false to true is also possible depending on how the
     * new bit-count value compares to the previous one.
     *
     * @return True if there currently is a value waiting to be gotten;
     *      false if not.
     *
     ***********************************************************************
     */
    public boolean isFull()
    {
        return ((mAccumValBitCnt + mOverflowBitCnt) >= mOutValueBitCnt);
    } /* isFull */

    /**
     * Sets the number of bits in an input value.
     *
     * @param count Number of bits to place in an input value.
     *
     * @throws IllegalArgumentException When {@link #assertBitCountValid} is
     *      called with {@code count} as input.
     *
     ***********************************************************************
     */
    public void setBitCountInput(int count)
        throws IllegalArgumentException
    {
        assertBitCountValid(count, "input");
        /*
        System.out.printf(
            "    *** new BC-In: %d -> %d\n", mInValueBitCnt, count);
        //*/
        mInValueBitCnt = count;
        mValMaskIn = createValueMask(mInValueBitCnt);
    } /* setBitCountInput */

    /**
     * Sets the number of bits in an output value.
     *
     * @param count Number of bits to place in an output value.
     *
     * @throws IllegalArgumentException When {@link #assertBitCountValid} is
     *      called with {@code count} as input.
     *
     ***********************************************************************
     */
    public void setBitCountOutput(int count)
        throws IllegalArgumentException
    {
        assertBitCountValid(count, "output");
        /*
        System.out.printf(
            "    *** new BC-Out: %d -> %d\n", mOutValueBitCnt, count);
        //*/
        mOutValueBitCnt = count;
        mValMaskOut = createValueMask(mOutValueBitCnt);
    } /* setBitCountOutput */

    /**
     * Obtains buffer contents in string form as a usage debug aid.
     *
     * @return String containing the buffer contents in string form.
     *
     ***********************************************************************
     */
    public String buffsToString()
    {
        StringBuilder buff = new StringBuilder();

        buff.append("AccumVal = 0x");
        buff.append(Long.toHexString(mAccumVal));
        buff.append(", OverflowVal = 0x");
        buff.append(Long.toHexString(mOverflowVal));

        return buff.toString();
    } /* buffsToString */

    /**
     * Obtains state information in string form as a usage debug aid.
     *
     * @return String containing the state information in string form.
     *
     ***********************************************************************
     */
    public String stateToString()
    {
        StringBuilder buff = new StringBuilder();

        buff.append("AccumValBitCnt = 0x");
        buff.append(Long.toHexString(mAccumValBitCnt));
        buff.append(", OverflowValBitCnt = 0x");
        buff.append(Long.toHexString(mOverflowBitCnt));
        buff.append(", OutValBitCnt = 0x");
        buff.append(Integer.toHexString(mOutValueBitCnt));
        buff.append(", InValBitCnt = 0x");
        buff.append(Integer.toHexString(mInValueBitCnt));

        return buff.toString();
    } /* stateToString */

    /**
     * Obtains state information and buffer contents in string form
     * as a usage debug aid.
     *
     * @return String containing the state information and buffer
     *      contents in string form.
     *
     ***********************************************************************
     */
    public String toString()
    {
        StringBuilder buff = new StringBuilder();

        buff.append(this.stateToString());
        buff.append(", ");
        buff.append(this.buffsToString());

        return buff.toString();
    } /* toString */

    /**
     * Creates a bit mask that clears all non-significant bits in a value.
     *
     * @param sigBitCount Number of significant bits to keep.
     *
     * @return Mask with only the low-order {@code sigBitCount} bits set.
     *
     ***********************************************************************
     */
    public static long createValueMask(int sigBitCount)
    {
        return ~( (~((long)0)) << sigBitCount );
    } /* createValueMask */

    /**
     * Asserts that a given count is a valid number of signficant bits.
     *
     * The message provided to the exception is of the form:<br/>
     *
     * <pre>{@code    "Invalid idStr bit count value #; allowed..."}</pre>
     *
     * <p>
     *
     * Where {@code idStr} is substituted where shown and # is the integer
     * value of the provided {@code count}.
     *
     * </p><p>
     *
     * <b>Note</b> that the allowed maximum number of significant bits is one
     * less than the size of a "long" value.  This limit is used to ensure
     * that bit-manipulations and value-comparisons avoid potential
     * complications caused by sign extension.
     *
     * </p>
     * @param count Number of significant bits to check.
     *
     * @param idStr {@link String} to identify the "bit count value" being
     *      checked.
     *
     * @throws IllegalArgumentException When {@code count} is not a valid
     *      number of significant bits.
     *
     ***********************************************************************
     */
    public static void assertBitCountValid(int count, String idStr)
        throws IllegalArgumentException
    {
        if ((1 > count) || (Long.SIZE-1 < count))
        {
            StringBuilder buff = new StringBuilder();
            buff.append("Invalid ");
            buff.append(idStr);
            buff.append(" bit count value ");
            buff.append(Integer.toString(count));
            buff.append("; allowed range is 1..");
            buff.append(Integer.toString(Long.SIZE-1));
            throw new IllegalArgumentException(buff.toString());
        }
    } /* assertBitCountValid */
}
