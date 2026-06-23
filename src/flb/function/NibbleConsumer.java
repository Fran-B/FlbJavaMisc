/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260214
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
package flb.function;

import java.util.function.Consumer;
import java.util.function.LongFunction;
import java.util.Objects;

/**
 * Function that takes numeric input values, with only four significant
 * low-order bits, and assembles them into a numeric value to pass to a
 * consumer of that type.
 *
 * Input values are expected to be ordered with most-significant nibble
 * first.
 *
 * <p>
 *
 * This requires that consumed values be buffered until enough have been
 * accepted to pass on to the {@link Consumer} {@code output}.  The
 *
 * {@link isBufferEmpty} and {@link #flush} methods exist to provide control
 * over how consumption is completed.
 *
 * </p>
 * @param <T> Type of numeric input value.
 *
 * @param <V> Type of value nibbles are assembled into for the subsequent
 *      {@link Consumer}
 *
 ***************************************************************************
 */
public class NibbleConsumer<T extends Number, V> implements Consumer<T>
{
    private final Consumer<V> mOutput;
    private final LongFunction<V> mTransformer;
    private final int mNibbleCount;
    private int mAccumCount;
    private long mAccumulator = 0;

    /**
     * Constructor for class NibbleConsumer
     *
     * @param output {@link Consumer} where assembled nibbles should be output
     *
     * @param longTransform {@link LongFunction} for converting primitive
     *      long values into the type needed by {@code output}.
     *
     * @param nibbleCount Number of nibbles to assemble into each value
     *      delivered to {@code output}.
     *
     ***********************************************************************
     */
    public NibbleConsumer(
        Consumer<V> output, LongFunction<V> longTransform, int nibbleCount)
    {
        mOutput =
            Objects.requireNonNull(output, "'output' must not be null.");
        mTransformer =
            Objects.requireNonNull(
                longTransform, "'longTransform' must not be null.");

        if (0 >= nibbleCount)
        {
            throw new IllegalArgumentException(
                "'nibbleCount' must be greater than zero; not "
                + Integer.toString(nibbleCount));
        }
        mNibbleCount = nibbleCount;
    } /* NibbleConsumer */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void accept(T nibbleVal)
    {
        accumNibble(nibbleVal.longValue());
    } /* accept */

    /**
     * Accepts zero values while {@link #isBufferEmpty} to ensure all
     * consumed nibble values have been passed to the output.
     *
     ***********************************************************************
     */
    public void flush()
    {
        while (!isBufferEmpty())
        {
            accumNibble(0);
        }
    } /* flush */

    /**
     * Determines if enough nibbles have been accepted to fill a value for
     * output.
     *
     * @return True if enough nibbles have been accepted to fill a value for
     *      output, false otherwise.
     *
     ***********************************************************************
     */
    public boolean isBufferEmpty()
    {
        return (0 == mAccumCount);
    } /* isBufferEmpty */

    /**
     * Accumlates a nibble value into the accumumlation buffer.
     *
     * @param nibble Primitive long value containing the nibble to consume.
     *
     ***********************************************************************
     */
    protected void accumNibble(long nibble)
    {
        mAccumulator = (mAccumulator << 4) | (nibble & 0x00F);
        ++mAccumCount;
        if (mNibbleCount <= mAccumCount)
        {
            mOutput.accept(mTransformer.apply(mAccumulator));
            mAccumulator = 0;
            mAccumCount = 0;
        }
    } /* accumNibble */
}
