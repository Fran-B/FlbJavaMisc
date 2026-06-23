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

import java.util.Collection;

import flb.util.BitStreamTransformer;

/**
 * I/O abstraction for use by a compression and decompression method
 * implementations.
 *
 * <p>
 *
 * Compression, and decompression, implementations interact with this object
 * is in terms of what is called a "working value" to be used by the
 * implemented algorithm.  This object takes care of all conversions needed
 * between actual input and output values.  At a high-level, algorithmic
 * usage looks something like:
 *
 * </p><p>
 * <b>Usage:</b></p>
 * <div style="margin-left: 2em;">
 * <pre>{@code    do
 *   {
 *       V input = io.getValue();
 *       if (null != input)
 *       {
 *           List<V> result = process(input);
 *           io.putAll(result);
 *       }
 *   } while (null != input);
 *   io.flush();
 * }</pre></div>
 * <p>
 *
 * However, that is an over-simplification because it ignores the need to
 * occasionally call the {@link #reset} method when {@code input} is not
 * {@code null}.  How that need is determined is different between the
 * compression and decompression implementations.  That is why it is omitted
 * from the above example.
 *
 * </p>
 * @see CompressionIo
 * @see DecompressionIo
 *
 * @param <V> Numeric type of a "working value".
 * @param <R> Type of value consumed by the output.
 *
 *
 ***************************************************************************
 */
public abstract class AbstractCompressionIo<V extends Number, R>
{
    /** Maximum number of bits allowed in a "working value". */
    protected final int mMaxWorkingBitCount;
    /** Value that signals when algorithm should reset the dictionary. */
    protected final long mResetCodeValue;

    /**
     * Constructor for class AbstractCompressionIo
     *
     * @param maxWorkingBitCount Specifies the maximum number of bits
     *      allowed in a "working value".
     *
     ***********************************************************************
     */
    public AbstractCompressionIo(int maxWorkingBitCount)
        throws NullPointerException
    {
        mMaxWorkingBitCount = maxWorkingBitCount;
        mResetCodeValue =
            BitStreamTransformer.createValueMask(mMaxWorkingBitCount);
    } /* AbstractCompressionIo */

    /**
     * Clears out (flushes) any pending output bits.
     *
     * This must be called by the algorithm after all input has been
     * processed and all needed values have been {@link #put}.
     *
     ***********************************************************************
     */
    public abstract void flush();

    /**
     * Obtains the next "working value" to be processed.
     *
     * <p><b>Decompression I/O:</b></p><p>
     *
     * Must also discard any values that signal a need to increase the
     * number of significant bits in a "working value" and return a maximum
     * "working value" as a "reset signal" to the decompression algorithm.
     *
     * </p>
     *
     * @return Next object of type "V" to be processed; null when there are
     *      no more.
     *
     ***********************************************************************
     */
    public abstract V getNext();

    /**
     * Puts a given "working value" into the output stream.
     *
     * The maximum allowed "working value" is defined by the maximum number
     * of output bits specified during construction.
     *
     * @param value The "working value" to be output.
     *
     * @throws RuntimeException When the given value is greater than or
     *      equal to the maximum allowed "working value".
     *
     ***********************************************************************
     */
    public abstract void put(V value);

    /**
     * Resets the variable "working value" bit count back to minimum
     * automatically performing any necessary output.
     *
     * <p><b>Compression I/O:</b></p><p>
     *
     * Must also output a maximum "working value" as a "reset signal" to the
     * decompression algorithm input.
     *
     * </p>
     ***********************************************************************
     */
    public abstract void reset();

    /**
     * Convenience method that calls {@link #put} for all values in a given
     * collection.
     *
     * @param values {@link Collection} of working values to {@link #put}.
     *      May be empty, but not allowed to be null.
     *
     * @throws NullPointerException when {@code} is {@code null}.
     *
     * @throws RuntimeException When {@link #put} does.
     *
     ***********************************************************************
     */
    public void putAll(Collection<V> values)
        throws RuntimeException, NullPointerException
    {
        for (V thisVal : values)
        {
            put(thisVal);
        }
    } /* putAll */

    /**
     * Determines if a given value is the "code value" used to signal reset.
     *
     * @param value Value to check.
     *
     * @return True if the {@code value} is the "code value" used to signal
     *      reset; false otherwise.
     *
     * @throws NullPointerException When value is {@code null}.
     *
     ***********************************************************************
     */
    public boolean isResetCodeVal(V value) throws NullPointerException
    {
        return (value.longValue() == mResetCodeValue);
    } /* isResetCodeVal */
}
