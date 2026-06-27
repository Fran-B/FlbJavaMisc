/**
 *
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260206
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
package flb.compression;

import java.util.function.LongFunction;
import java.util.function.ToLongFunction;
import java.util.Objects;

import java.util.function.Consumer;
import java.util.function.Supplier;

import java.util.Collection;

import flb.util.BitStreamTransformer;
import flb.util.DebugOutMgr;
import flb.util.Formatting;

/**
 * I/O object for use by a compression method implementation.
 *
 * The implementation must interact with this object in terms of what is
 * called a "working value" to be used by the implemented "compression"
 * algorithm.  This object takes care of all conversions needed between actual
 * input and output values.
 *
 * Thus the generated output values are expected to be compatible with the
 * input expected by an instance of the {@link DecompressionIo} class.
 *
 * This object satisfies the generic I/O needs for a compression algorthm.
 * Those are:
 *
 * <ul>
 *   <li>
 *     {@link #getNext} method supplies "working value" objects with a fixed
 *     number of significant bits to be used as input to the process. A
 *     {@code null} is returned when input has been exhausted.
 *   </li>
 *   <li>
 *     {@link #put} method that accepts a "working value" whose number of
 *     significant bits must be monitored and automatically increased
 *     during transformation into "output values".
 *   </li>
 *   <li>
 *     {@link reset} method that resets the number of significant bits in an
 *     output "working value" back to its minimum.
 *   </li>
 * </ul>
 *
 * <p>
 *
 * The {@link #getNext} implementation simply returns a "working value" from
 * the input {@link Supplier} provided to the constructor.  That
 * implementation is expected to return {@code null} when the "supply" is
 * exhausted.  Any operations needed to convert a compression input value
 * into a "working value" are expected to be handled within the given input
 *
 * {@link Supplier}.
 *
 * </p><p>
 *
 * The {@link #put} method is more complex in that it needs to eliminate all
 * insignificant high-order bits in a "working value" and "pack" those
 * significant bits into an output value before passing it to the output
 * {@link Consumer} provided to the constructor.  Said "packing" is done using
 * a primitive long value and the result, containing only the fixed number of
 * output bits, is passed through a {@link LongFunction} and that result is
 * passed to the output {@link Consumer}.  There is no restriction on the
 * number of bits in an output value.  The output value often contains fewer
 * bits than a working value so there are times when a single call to the
 * {@link #put} method will produce more that one value to the output
 *
 * {@link Comsumer}.
 *
 * The following "output" rules apply:
 * </p>
 * <ul>
 *   <li>
 *     The number of bits passed to the "{@code longToOutput}"
 *     {@link LongFunction} is
 *     fixed as the "output bit count" during construction; it does not
 *     change.  It is expected to be the total number of bits that the output
 *     type value contains.
 *   </li>
 *   <li>
 *     The number of significant bits in an output "working value" starts
 *     out at a minimum that is usually equal to the number of significant
 *     bits in the values returned by the {@link getNext} function.
 *   </li>
 *   <li>
 *     When {@link put} is passed a value requiring a bit-count larger than,
 *     or equal to, the maximum allowed by the current number of significant
 *     bits in a working value, the current maximum representable value is
 *     output and the number of significant output bits is increased by one
 *     until there are enough output bits available to safely represent the
 *     value.
 *   </li>
 *   <li>
 *     There is a maximum "working value" bit count that is supplied during
 *     construction.  The {@link #put} method will throw an exception when
 *     given a value larger than, or equal to, the maximum allowed "working
 *     value" as defined by that maximum bit count.  The compression logic
 *     must prevent this from happening by calling the {@link reset} method
 *     when it has run out of "working values".
 *   </li>
 *   <li>
 *     The {@link reset} method will output the maximum "working value" as a
 *     signal to the decompression logic that the "reset" has occurred.
 *     Then it will reset the number of significant output bits back to the
 *     specified minimum.
 *   </li>
 * </ul>
 *
 * <p>
 *
 * The input side of the decompression input must track the compression
 * output bit count and "reset" codes to reverse what this {@link #put}
 * method does.
 *
 * </p><p>
 * <b>Usage:</b></p>
 * <div style="margin-left: 2em;">
 * <pre>{@code    do
 *   {
 *       V input = io.getValue();
 *       if (null != input)
 *       {
 *           if (resetNeeded)
 *           {
 *               io.reset();
 *               this.reset();
 *           }
 *           List<V> result = process(input);
 *           io.putAll(result);
 *       }
 *   } while (null != input);
 *   io.flush();
 * }</pre></div>
 *
 * @param <V> Numeric type of a "working value".
 * @param <R> Type of value consumed by the output.
 *
 * @see DecompressionIo
 *
 ***************************************************************************
 */
public class CompressionIo<V extends Number, R>
    extends AbstractCompressionIo<V,R>
{
    private final DebugOutMgr mDbgPut = new DebugOutMgr(false);//true, "    ");

    private final Supplier<V> mInputSupplier;
    private final Consumer<R> mOutputConsumer;
    private final BitStreamTransformer<V,R> mOutputTransformer;
    private final ToLongFunction<V> mToUnsignedLongV;
    private final int mMaxWorkingBitCount;
    private final int mMinWorkingBitCount;

    /**
     * Constructor for class CompressionIo
     *
     * @param inputSupplier {@link Supplier} of "working values" to use as
     *      input to the compression process.
     *
     * @param outputConsumer {@link Consumer} of compression output values.
     *
     * @param toUnsignedLongV {@link ToLongFunction} to use for performing
     *      an unsigned conversion of a "working value" into a primitive
     *      long value.
     *
     * @param maxWorkingBitCount Maximum number of bits allowed in a
     *      "working value".
     *
     * @param minWorkingBitCount Minimum number of bits allowed in a
     *      "working value".
     *
     * @param longToOutput {@link LongFunction} for converting primitive
     *      long values into output type objects.
     *
     * @param outputBitCount Number of bits an output value is able to
     *      contain.
     *
     * @throws NullPointerException When a parameter is null.
     * @throws IllegalArgumentException When a bit-count is not valid.
     *
     ***********************************************************************
     */
    public CompressionIo(
        Supplier<V> inputSupplier,
        Consumer<R> outputConsumer,
        ToLongFunction<V> toUnsignedLongV,
        int maxWorkingBitCount,
        int minWorkingBitCount,
        LongFunction<R> longToOutput,
        int outputBitCount
        )
        throws NullPointerException, IllegalArgumentException
    {
        super(maxWorkingBitCount);
        mInputSupplier =
            Objects.requireNonNull(
                inputSupplier, "'inputSupplier' must not be null");
        mOutputConsumer =
            Objects.requireNonNull(
                outputConsumer, "'outputConsumer' must not be null");
        mToUnsignedLongV =
            Objects.requireNonNull(
                toUnsignedLongV,
                "'toUnsignedLongV' function must not be null");
        BitStreamTransformer.assertBitCountValid(
            maxWorkingBitCount, "maximum working");
        BitStreamTransformer.assertBitCountValid(
            minWorkingBitCount, "minimum working");

        mOutputTransformer =
            new BitStreamTransformer<V,R>(
                minWorkingBitCount, outputBitCount, longToOutput);

        if (maxWorkingBitCount < minWorkingBitCount)
        {
            throw new IllegalArgumentException(
                "Minimum working bit count not allowed to exceed maximum.");
        }
        mMaxWorkingBitCount = maxWorkingBitCount;
        mMinWorkingBitCount = minWorkingBitCount;
    } /* CompressionIo */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void flush()
    {
        // First ensure nothing is waiting
        acceptAvailOutput();  // not-full is now guaranteed

        if (!mOutputTransformer.isEmpty())
        {
            /*
             * Still have significant bits waiting to be output.
             * Must add padding until leftover bits can be accepted.
             * Using "increment signal" should prevent padding from being
             * included in decompression process.
             */
            mOutputTransformer.inputMaxIn();
            /*
             * Something is odd if the above did not fill the transformer, but
             * bit-count must be incremented to comply with decompression
             * input expectations.
             */
            while(!mOutputTransformer.isFull())
            {
                incrementBitCount();
                mOutputTransformer.inputMaxIn();
            }
            /*
             * Output is now available, but only the first value contains
             * needed bits.
             */
            mOutputConsumer.accept(mOutputTransformer.getValue());
            // discard everything else
            mOutputTransformer.flush();
            mOutputTransformer.setBitCountInput(mMinWorkingBitCount);
        }
    } /* flush */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public V getNext()
    {
        return mInputSupplier.get();
    } /* getNext */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void put(V value)
        throws RuntimeException
    {
        long longVal = mToUnsignedLongV.applyAsLong(value);
        mDbgPut.pushIndent();
        mDbgPut.print("cput:");
        while (isBitCountTooLow(longVal) && !isBitCountAtMax())
        {
            signalAndIncrementBitCount();
        }
        if (isBitCountAtMax() && isBitCountTooLow(longVal))
        {
            throw new RuntimeException(
                "Value 0x"
                + Formatting.hexNumStrMinWidth(2, longVal).toUpperCase()
                + " exceeds allowed maximum.");
        }
        mDbgPut.println(
            " v=0x"
            + Formatting.hexNumStrMinWidth(2, longVal).toUpperCase());

        mOutputTransformer.input(value);
        acceptAvailOutput();
        mDbgPut.popIndent();

    } /* put */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void reset()
    {
        while (!isBitCountAtMax())
        {
            signalAndIncrementBitCount();
        }
        // signal reset also
        signalAndIncrementBitCount();
        // bit count is now too high; reset it
        mOutputTransformer.setBitCountInput(mMinWorkingBitCount);

    } /* reset */

    /**
     * Consumes all output currently available.
     *
     * @return True if output was consumed, false if none was available.
     *
     ***********************************************************************
     */
    private boolean acceptAvailOutput()
    {
        boolean result = mOutputTransformer.isFull();
        while (mOutputTransformer.isFull())
        {
            mOutputConsumer.accept(mOutputTransformer.getValue());
        }
        return result;
    }

    /**
     * Increases the current output significant bit count by one.
     *
     ***********************************************************************
     */
    private void incrementBitCount()
    {
        mOutputTransformer.setBitCountInput(
            1 + mOutputTransformer.getBitCountInput());
    }

    /**
     * Determines if the current output significant bit count is at maximum.
     *
     * @return True if the current output significant bit count is at
     *      maximum, false if not.
     *
     ***********************************************************************
     */
    private boolean isBitCountAtMax()
    {
        return mOutputTransformer.getBitCountInput() >= mMaxWorkingBitCount;
    } /* isBitCountAtMax */

    /**
     * Determines if the current output significant bit count is too low to
     * encode a given value.
     *
     * @param value Long value to check.
     *
     * @return True if the current output significant bit count too low to
     *      encode the given {@code value}, false if not.
     *
     ***********************************************************************
     */
    private boolean isBitCountTooLow(long value)
    {
        return !mOutputTransformer.isLessThanMaxIn(value);
    } /* isBitCountTooLow */

    /**
     * Signals the need for an increase in bit count, accepts all available
     * output and increases the output significant bit count by one.
     *
     * This method assumes that the "output transformer" is not full when it
     * is called, and ensures that is also the case when it returns.
     *
     ***********************************************************************
     */
    private boolean signalAndIncrementBitCount()
    {
        mDbgPut.print(
            " s+bc="
            + Integer.toString(mOutputTransformer.getBitCountInput()));
        mOutputTransformer.inputMaxIn();
        boolean result = acceptAvailOutput();
        incrementBitCount();

        return result;
    } /* signalAndIncrementBitCount */
}
