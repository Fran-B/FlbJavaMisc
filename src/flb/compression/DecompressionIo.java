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

import java.util.function.Function;
import java.util.function.LongFunction;
import java.util.Objects;

import java.util.function.Consumer;
import java.util.function.Supplier;

import java.util.Collection;

import flb.util.BitStreamTransformer;
import flb.util.DebugOutMgr;

/**
 * I/O object for use by a decompression method implementation.
 *
 * The implementation must interact with this object in terms of what is
 * called a "working value" to be used by the implemented "decompression"
 * algorithm.  This object takes care of all conversions needed between
 * actual input and output values.
 *
 * Thus the generated output values are expected to be compatible with the
 * input expected by an instance of the {@link DecompressionIo} class.
 *
 * This object satisfies the generic I/O needs for a decompression algorthm.
 * Those are:
 *
 * <ul>
 *   <li>
 *     {@link #getNext} method supplies "working value" objects containing a
 *     varying number of significant bits to be used as input to the
 *     process.
 *     <ul>
 *       <li>
 *         A maximum "working value" is returned when the number of
 *         significant bits in an input value needs to be reset.
 *       </li>
 *       <li>
 *         A {@code null} is returned when input has been exhausted.
 *       </li>
 *     </ul>
 *   </li>
 *   <li>
 *     {@link #put} method that accepts a "working value" for output.
 *   </li>
 *   <li>
 *     {@link reset} method resets the number of significant bits in an
 *     input "working value" back to its minimum.
 *   </li>
 * </ul>
 *
 * <p>
 *
 * The {@link #getNext} implementation gets values from the input
 *
 * {@link Supplier} provided to the constructor.  That implementation is
 * expected to return {@code null} when the "supply" is exhausted.
 *
 * Values from said input {@link Supplier} are unpacked into the correct
 * number of significant bits in an input "working value".  The resulting
 * values are then checked, and when they represent a "need to increment"
 * the number of significant bint in an input value, the value is discarded
 * and the number of significant input bits is incremented.  Then more
 * values are input until a "usable" "working value" is obtained and
 * returned.
 *
 * When a maximum "working value" is found, it is returned in order to
 * signal the decompression process that a "reset" is needed.  The
 * decompression process is expected to call {@link #reset} when that
 * occurs as well as "reset" its internal processing state.
 *
 * </p><p>
 *
 * The {@link #put} method is significantly simpler in that it just passes
 * the given "working value" to a "working to output" transformation
 *
 * {@link Function}, provided during construction, and passes the value
 * returned from that to the output {@link Consumer} also provided during
 * construction. Thus "working values" are transformed into "output values"
 * and sent to the output of the decompression process.
 *
 * The following "input" rules apply:
 * </p>
 * <ul>
 *   <li>
 *     The number of bits extracted from each value obtained from the input
 *     {@link Supplier} is fixed as the "input bit count" during
 *     construction; it does not change.
 *   </li>
 *   <li>
 *     There is a maximum "working value" bit count that is supplied during
 *     construction.  The {@link #getNext} method will return said maximum
 *     value when the decompression algorithm needs to perform a "process
 *     reset".  Said "process reset" must also call the {@link #reset}
 *     method of this instance in order to return the number of significant
 *     bits in an input working value back to ites minimum.
 *   </li>
 *   <li>
 *     The number of significant bits in each output "working value"
 *     is fixed by the "working value to output" transform function
 *     supplied during construction.
 *   </li>
 *   <li>
 *     The {@link reset} method will set the number of significant bits in
 *     an input "working value" back to its minimum that was supplied during
 *     construction.
 *   </li>
 * </ul>
 *
 * <p>
 *
 * The {@link #getNext} implementation allows the input side of the
 * decompression to transparently track the compression output bit count while
 * allowing it to know when a "process reset" is required.
 *
 * </p><p>
 * <b>Usage:</b></p>
 * <div style="margin-left: 2em;">
 * <pre>{@code    do
 *   {
 *       V input = io.getValue();
 *       if (null != input)
 *       {
 *           if (input == PROCESS_RESET)
 *           {
 *               io.reset();
 *               this.reset();
 *           }
 *           else
 *           {
 *               List<V> result = process(input);
 *               io.putAll(result);
 *           }
 *       }
 *   } while (null != input);
 *  io.flush();
 * }</pre></div>
 *
 * @param <T> Numeric type of algorithm input values.
 * @param <V> Numeric type of the "working value".
 * @param <R> Type of value consumed by the output.
 *
 * @see CompressionIo
 *
 ***************************************************************************
 */
public class DecompressionIo<T extends Number, V extends Number, R>
    extends AbstractCompressionIo<V,R>
{
    private final DebugOutMgr mDbgGet = new DebugOutMgr();//true);

    private final Supplier<T> mInputSupplier;
    private final Consumer<R> mOutputConsumer;
    private final BitStreamTransformer<T,V> mInputTransformer;
    private final Function<V,R> mWorkingToOutput;
    private final int mMaxWorkingBitCount;
    private final int mMinWorkingBitCount;

    /**
     * Constructor for class DecompressionIo
     *
     * @param inputSupplier {@link Supplier} of "working values" to use as
     *      input to the compression process.
     *
     * @param outputConsumer {@link Consumer} of compression output values.
     *
     * @param workingToOutput {@link Function} to use for performing
     *      conversion of a "working value" into an output value type.
     *
     * @param maxWorkingBitCount Maximum number of bits allowed in a
     *      "working value".
     *
     * @param minWorkingBitCount Minimum number of bits allowed in a
     *      "working value".
     *
     * @param longToWorking {@link LongFunction} for converting primitive
     *      long values into "working value" type objects.
     *
     * @param inputBitCount Number of significant bits in an input value.
     *
     * @throws NullPointerException When a parameter is null.
     * @throws IllegalArgumentException When a bit-count is not valid.
     *
     ***********************************************************************
     */
    public DecompressionIo(
        Supplier<T> inputSupplier,
        Consumer<R> outputConsumer,
        Function<V,R> workingToOutput,
        int maxWorkingBitCount,
        int minWorkingBitCount,
        LongFunction<V> longToWorking,
        int inputBitCount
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
        mWorkingToOutput =
            Objects.requireNonNull(
                workingToOutput, "'workingToOutput' must not be null");

        BitStreamTransformer.assertBitCountValid(
            maxWorkingBitCount, "maximum working");
        BitStreamTransformer.assertBitCountValid(
            minWorkingBitCount, "minimum working");

        mInputTransformer =
            new BitStreamTransformer<T,V>(
                inputBitCount, minWorkingBitCount, longToWorking);

        if (maxWorkingBitCount < minWorkingBitCount)
        {
            throw new IllegalArgumentException(
                "Minimum working bit count not allowed to exceed maximum.");
        }
        mMaxWorkingBitCount = maxWorkingBitCount;
        mMinWorkingBitCount = minWorkingBitCount;
    } /* DecompressionIo */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void flush()
    {
        mDbgGet.flush();
        mDbgGet.close();
        if (mInputTransformer.isFull())
        {
            throw new RuntimeException("Flush called with input pending.");
        }
        // nothing more needed here
    } /* flush */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public V getNext()
    {
        V result = null;

        mDbgGet.pushIndent();
        mDbgGet.printf("dget() mo=0x%02X...", mInputTransformer.getMaxOut());
        mDbgGet.pushIndent();

        while (!mInputTransformer.isFull())
        {
            T input = mInputSupplier.get();
            if (null == input)
            {
                break;
            }
            mInputTransformer.input(input);
        }
        if (mInputTransformer.isFull())
        {
            result = mInputTransformer.getValue();
            if (!mInputTransformer.isLessThanMaxOut(result.longValue()))
            {
                mDbgGet.printf(
                    "bc=%d, mwbc=%d\n",
                    mInputTransformer.getBitCountOutput(), mMaxWorkingBitCount);
                // result is a signal value
                if (mInputTransformer.getBitCountOutput() < mMaxWorkingBitCount)
                {
                    // result is increment signal
                    int bitCount = mInputTransformer.getBitCountOutput();
                    mDbgGet.printf("got 0x%02X with bc=%d\n", result, bitCount);
                    mInputTransformer.setBitCountOutput(1 + bitCount);
                    result = getNext();
                }
                // else result is reset; return max value
            }
            // else return this result
        }
        // else input exhausted without producing an input value

        mDbgGet.printf(
            "...dget()->"
            + ((null == result) ? "null" : "0x%02X")
            + "\n",
            result);
        mDbgGet.popIndentLevels(2);
        return result;
    } /* getNext */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void put(V value)
        throws RuntimeException
    {
        mOutputConsumer.accept(mWorkingToOutput.apply(value));
    } /* put */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void reset()
    {
        mInputTransformer.setBitCountOutput(mMinWorkingBitCount);

    } /* reset */
}
