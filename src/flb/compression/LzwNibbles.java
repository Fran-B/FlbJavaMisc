/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260213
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

import java.util.function.Consumer;
/*
import java.io.InputStream;
import java.io.OutputStream;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;
import java.util.LinkedList;
import java.util.List;

import flb.function.IntConsumerIntoOutputStream;
import flb.function.IntSupplierFromInputStream;
*/
import java.util.function.LongFunction;
import java.util.function.Supplier;

import flb.function.NibbleConsumer;
import flb.function.NibbleSupplier;

/**
 * LZW compression implementation that uses lists of bytes split into
 * nibbles.
 *
 * <p>
 *
 * LZW compression creates sequences of input bit patterns and puts them
 * into a dictionary for reuse when a pattern is repeated.  The process
 * begins by initializing the dictionary with all expected input patterns.
 * That is 256 values for 8-bit bytes or 128 for 7-bit values.  The
 * difference between using 8-bit or 7-bit input becomes a burden on the
 * user to recognize that all input bytes do not use the high-order bit.
 * Character input also has nearly 30 easly values that are virtually never
 * used and very few documents use the full set of upper-case characters or
 * the full set of symbols.
 *
 * </p><p>
 *
 * This class attempts to avoid those potential inefficiencies by splitting
 * each byte into a pair of 4-bit nibbles.  This produces the following
 * potential improvements:
 *
 * </p>
 * <ul>
 *   <li>
 *     Initial dictionary content is only 16 values.
 *   </li>
 *   <li>
 *     Unused byte values are never assigned a dictionary pattern.
 *   </li>
 *   <li>
 *     Early byte reuse might be compressed into only five or six bits.
 *   </li>
 *   <li>
 *     The 7-bit input is automatically discovered.
 *   </li>
 *   <li>
 *     When there is a high-probability for some patterns to exist early,
 *     they can be pre-assigned smaller code values.  This is useful for:
 *     <ul>
 *       <li>
 *         Character documents where common lower-case letters can be
 *         assigned codes requiring smaller bit counts to encode.
 *       </li>
 *       <li>
 *         XML and HTML documents where common characters, such as '&lt;',
 *         '&gt;' and '/' are known to appear often can be pre-assigned.
 *       </li>
 *     </ul>
 *   </li>
 * </ul>
 *
 * @todo Add constructor to provide predefined dictionary entries.
 *
 ***************************************************************************
 */
public class LzwNibbles extends LzwBytes
{
    /** Default maximum number of bits in a compression code: {@value} */
    public static final int DEFAULT_MAX_CODE_BIT_COUNT = 12;

    /**
     * Default constructor for class LzwNibbles
     *
     * Creates an object with no special pre-existing dictionary entries
     * using the {@link DEFAULT_MAX_CODE_BIT_COUNT}.
     *
     ***********************************************************************
     */
    public LzwNibbles()
    {
        this(DEFAULT_MAX_CODE_BIT_COUNT);
    } /* LzwNibbles */

    /**
     * Constructor for class LzwNibbles that accepts a maximum code bit
     * count.
     *
     * Creates an object with no special pre-existing dictionary entries
     * using a given maximum code bit count.
     *
     * @param maxCodeBitCount Maximum number of bits allowed in compression
     *      code.
     *
     ***********************************************************************
     */
    public LzwNibbles(int maxCodeBitCount)
    {
        super(4, maxCodeBitCount);
    } /* LzwNibbles */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    protected void compress(
        Supplier<Integer> inSupplier, Consumer<Byte> outConsumer)
    {
        NibbleSupplier<Integer> nibbleSupplier =
            new NibbleSupplier<>(inSupplier, 2);
        Supplier<Integer> ioSupplier =
            nibbleSupplier.andThenWhenNotNull(mInputToWorking);
        CompressionIo<Integer, Byte> io =
            new CompressionIo<>(
                ioSupplier, outConsumer, mWorkingToLongp,
                mMaxCodeBitCount, mInputBitCount,
                mLongpToOutput, Byte.SIZE);
        LzwCompressionDictionary<Integer> dictionary =
            new LzwCompressionDictionary<>(mInputBitCount, mLongpToWorking);
        compress(io, dictionary);
    } /* compress */

    /**
     * {@link LongFunction} to convert a long value to a byte value.
     ***********************************************************************
     */
    protected static final LongFunction<Byte> mLongpToByte =
        (v) -> Byte.valueOf((byte)v);

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    protected void decompress(
        Supplier<Byte> inSupplier, Consumer<Byte> outConsumer)
    {
        NibbleConsumer<Byte, Byte> ioConsumer =
            new NibbleConsumer<>(outConsumer, mLongpToByte, 2);
        DecompressionIo<Byte, Integer, Byte> io =
            new DecompressionIo<>(
                inSupplier, ioConsumer, mWorkingToOutput,
                mMaxCodeBitCount, mInputBitCount,
                mLongpToWorking, Byte.SIZE);
        LzwDecompressionDictionary<Integer> dictionary =
            new LzwDecompressionDictionary<>(mInputBitCount, mLongpToWorking);

        decompress(io, dictionary);
    } /* decompress */

}
