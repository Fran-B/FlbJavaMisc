/**
 *
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260108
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

import java.io.InputStream;
import java.io.OutputStream;
//import java.math.BigInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import java.util.function.LongFunction;
import java.util.function.ToLongFunction;
import java.util.function.Supplier;
import java.util.LinkedList;
import java.util.List;

import flb.function.IntConsumerIntoOutputStream;
import flb.function.IntSupplierFromInputStream;
import flb.function.ConsumerIntoList;
import flb.function.SupplyFromIterator;
import flb.util.Formatting;

/**
 * LZW compression implementation that uses bytes for input and output.
 *
 * The number of significant bits in the input bytes, and the maximum number
 * of bits allowed for a "compression code" are parameters defined when
 * creating an instance of this implementation.
 *
 * <p>
 *
 * LZW compression requires the ability to map sequences of "input values"
 * (inVals) to "compression code values" (codeVals).  LZW decompression
 * requires the opposite mapping for converting a sequence of "compression
 * code values" into sequences of "input values" sent to its output.
 *
 * </p><p>
 *
 * The number of significant bits in a codeVal can never be less than the
 * number of significant bits in an inVal. Also, a codeVal needs to be able
 * to contain more significant bits than an inVal.  A typical implementation
 * is to take in eight-bit byte values and replace them with twelve-bit
 * integer values.  However, it is entirely possible to apply the scheme to
 * 7-bit inVals.
 *
 * It is also conceivable to accept 32-bit integers as input and use a
 * number of bits in a long for compression code values.  However, since a
 * {@link java.util.Map} cannot hold that many values, the maximum size of a
 * codeVal is 31 bits making the maximum size of an inVal 30 bits.
 *
 * </p><p>
 *
 * This implementation expects each byte in the input list to be compressed
 * to fully contain a single inVal.  However, since each codeVal may be
 * nearly as large as an integer they will be sequentially packed into the
 * bytes output by the {@code compress()} methods.  The method used for this
 * "packing" is custom to this implementation.  Therefore, the
 *
 * {@code decompress()} methods expect the provided bytes to exactly match
 * the internal packing scheme.  Said packing and unpacking is handled using
 * implementation instances of {@link AbstractCompressionIo}.
 *
 * </p>
 ***************************************************************************
 */
public class LzwBytes
{
    /** Maximum number of input bits allowed ({@value}). */
    public static final int MAX_IN_BIT_COUNT = Byte.SIZE;

    /** Maximum number of bits allowed for a code value ({@value}). */
    public static final int MAX_CODE_BIT_COUNT = Integer.SIZE - 1;

    private static final boolean DBG_COMP = false;
    private static final boolean DBG_VALID = false;
    private static final boolean DBG_DO_DUMP = false;
    private static final boolean DBG_DECOMP = false;

    /* *** static functions ************************************************/
    /*
     * This implementation expects the following:
     *   - Input = Byte
     *   - Working = Integer
     *   - Output = Byte
     *
     * The following functions are needed to deal with I/O and Dictionary
     * setup.
     */
    /** {@link Function} to use for conversions from <b>input</b> to
     * <b>working</b> values.
     */
    protected static final Function<Byte, Integer> mInputToWorking =
        (b) -> Integer.valueOf(Byte.toUnsignedInt(b.byteValue()));
    /** {@link Function} to use for conversions from <b>working</b> to
     * <b>output</b> values.
     */
    protected static final Function<Integer, Byte> mWorkingToOutput =
        (v) -> Byte.valueOf(v.byteValue());
    /** {@link Function} to use for conversions from <b>working</b> to
     * <b>long</b> values.
     **/
    protected static final ToLongFunction<Integer> mWorkingToLongp =
        (v) -> Integer.toUnsignedLong(v.intValue());
    /** {@link Function} to use for conversions from <b>long</b> to
     * <b>working</b> values.
     */
    protected static final LongFunction<Integer> mLongpToWorking =
        (v) -> Integer.valueOf((int)v);
    /** {@link Function} to use for conversions from <b>long</b> to
     * <b>output</b> values.
     */
    protected static final LongFunction<Byte> mLongpToOutput =
       (r) -> Byte.valueOf((byte)r);
    /* *** end static functions ********************************************/


    /** Number of significant bits in an input value */
    protected final int mInputBitCount;
    /** Maximum number of bits allowed in a "compression code" value. */
    protected final int mMaxCodeBitCount;
    /** Minimum number of bits allowed in a "compression code" value. */
    protected final int mMinCodeBitCount;
    /**
     * Used to count the number of dictionary resets during
     * compress/decompress calls.
     */
    protected int mResetCount = 0;

    /**
     * Minimum constructor for class LzwBytes assumes the minimum working
     * value bit count equals the input bit count.
     *
     * The inputBitCount must be greater than one and the maxCodeBitCount
     * must be one less than the size of an Integer.  Furthermore,
     * inputBitCount must be less than maxCodeBitCount.
     *
     * @param inputBitCount Number of significant bits in each input byte.
     *
     * @param maxCodeBitCount Maximum number of bits allowed in a
     *      compression code.
     *
     * @throws IllegalArgumentException When the given counts do not make
     *      sense.
     *
     ***********************************************************************
     */
    public LzwBytes(int inputBitCount, int maxCodeBitCount)
        throws IllegalArgumentException
    {
        this(inputBitCount, maxCodeBitCount, 0);
    } /* LzwBytes */

    /**
     * Full constructor for class LzwBytes allows the minimum working
     * value bit count to be greater than the input bit count.
     *
     * The inputBitCount must be greater than one and the maxCodeBitCount
     * must be one less than the size of an Integer.  Furthermore,
     * inputBitCount must be less than maxCodeBitCount.
     *
     * @param inputBitCount Number of significant bits in each input byte.
     *
     * @param maxCodeBitCount Maximum number of bits allowed in a
     *      compression code (working value).
     *
     * @param minCodeBitCount Minimum number of bits allowed in a
     *      compression code (working value).  Using zero, or less, will
     *      cause {@code inputBitCount} to be used.
     *
     * @throws IllegalArgumentException When the given counts do not make
     *      sense.
     *
     ***********************************************************************
     */
    public LzwBytes(
        int inputBitCount, int maxCodeBitCount, int minCodeBitCount)
        throws IllegalArgumentException
    {
        mInputBitCount = inputBitCount;
        mMaxCodeBitCount = maxCodeBitCount;
        mMinCodeBitCount =
            (0 >= minCodeBitCount) ? mInputBitCount : minCodeBitCount;

        if (1 >= mInputBitCount)
        {
            throw new IllegalArgumentException(
                "Invalid input bit count ("
                + Integer.toString(mInputBitCount)
                + ")");
        }
        if (MAX_IN_BIT_COUNT < mInputBitCount)
        {
            throw new IllegalArgumentException(
                "Illegal input bit count of "
                + Integer.toString(mInputBitCount)
                + " exceeds the allowed maximum of "
                + Integer.toString(MAX_IN_BIT_COUNT));
        }
        if (MAX_CODE_BIT_COUNT < mMaxCodeBitCount)
        {
            throw new IllegalArgumentException(
                "Illegal maximum code bit count of "
                + Integer.toString(mMaxCodeBitCount)
                + " exceeds the allowed maximum of "
                + Integer.toString(MAX_CODE_BIT_COUNT));
        }
        if (mInputBitCount >= mMaxCodeBitCount)
        {
            throw new IllegalArgumentException(
                "Illegal setup: the input bit count of "
                + Integer.toString(mInputBitCount)
                + " must be less than the maximum code bit count of "
                + Integer.toString(mMaxCodeBitCount));
        }
        if (mMinCodeBitCount < mInputBitCount)
        {
            throw new IllegalArgumentException(
                "Illegal minimum code bit count of "
                + Integer.toString(mMinCodeBitCount)
                + " must not be less than the input bit count of "
                + Integer.toString(mInputBitCount));
        }
    } /* LzwBytes */

    /**
     * Gets the number of significant bits in each input byte.
     *
     * @return Number of significant bits in each input byte.
     *
     ***********************************************************************
     */
    public int getInputBitCount()
    {
        return mInputBitCount;
    }

    /**
     * Gets the maximum number of bits allowed in a compression code.
     *
     * @return Maximum number of bits allowed in a compression code.
     *
     ***********************************************************************
     */
    public int getMaxCodeBitCount()
    {
        return mMaxCodeBitCount;
    }

    /**
     * Gets the minimum number of bits allowed in a compression code.
     *
     * @return Minimum number of bits allowed in a compression code.
     *
     ***********************************************************************
     */
    public int getMinCodeBitCount()
    {
        return mMinCodeBitCount;
    }

    /**
     * Gets the number of times the dictionary was reset during last
     * previous call of a {@code compress()} or {@code decompress()}
     * method.
     *
     * @return The number of times the dictionary was reset during last
     *      previous call of a {@code compress()} or {@code decompress()}
     *      method.
     *
     ***********************************************************************
     */
    public int getResetCount()
    {
        return mResetCount;
    } /* getResetCount */

    /**
     * Compress the content of an {@link InputStream} to an
     *
     * {@link OutputStream}
     *
     * @param input {@link InputStream} to compress.
     * @param output {@link OutputStream} where compressed bytes should be
     *      sent.
     *
     ***********************************************************************
     */
    public void compress(InputStream input, OutputStream output)
    {
        if (DBG_COMP)
        {
            System.out.println(
                "Compressing InputStream bytes to OutputStream bytes");
        }
        ToIntFunction<Byte> byteObjToIntp = (v) -> v.intValue();
        IntFunction<Integer> intpToIntObj = (v) -> Integer.valueOf(v);

        Consumer<Byte> outConsumer =
            new IntConsumerIntoOutputStream(output).compose(byteObjToIntp);
        IntSupplierFromInputStream inSupplier =
            new IntSupplierFromInputStream(input);
        Supplier<Integer> ioSupplier =
            inSupplier.andThenWhenPositive(intpToIntObj);

        compress(ioSupplier, outConsumer);

    } /* compress */

    /** @todo protected List<Byte> compress(InputStream input) */

    /**
     * Compress the content of a given list of bytes.
     *
     * @param input List of bytes to compress.
     * @return List of bytes containing the compressed information.
     *
     ***********************************************************************
     */
    public List<Byte> compress(List<Byte> input)
    {
        if (DBG_COMP)
        {
            System.out.println(
                "Compressing " + Integer.toString(input.size()) + " bytes:");
        }
        //ConsumerIntoList<Byte> outputConsumer = new ConsumerIntoList<>();
        SupplyFromIterator<Byte> inSupplier =
            new SupplyFromIterator<>(input.iterator());
        Supplier<Integer> ioSupplier =
            inSupplier.andThenWhenNotNull(mInputToWorking);

        return compress(ioSupplier);
    } /* compress */

    /**
     * Compress the content from an input {@link Supplier} into a
     *
     * {@link List} of bytes and return the resulting list.
     *
     * @param inSupplier {@link Supplier} to obtain input from.
     * @return List of bytes containing the compressed information.
     *
     ***********************************************************************
     */
    public List<Byte> compress(Supplier<Integer> inSupplier)
    {
        if (DBG_COMP)
        {
            System.out.println("  ...into List of bytes");
        }
        ConsumerIntoList<Byte> outConsumer = new ConsumerIntoList<>();
        compress(inSupplier, outConsumer);
        if (DBG_COMP)
        {
            System.out.println(
                "  ...Compress returning "
                + Integer.toString(outConsumer.getSize())
                + " bytes.");
        }
        return outConsumer.getList();
    } /* compress */

    /**
     * Compress the content from an input {@link Supplier} into an output
     * {@link Consumer}.
     *
     * Output must be obtained from wherever the output consumer puts it.
     *
     * @param inSupplier {@link Supplier} to obtain input from.
     * @param outConsumer {@link Consumer} where output should be sent.
     *
     ***********************************************************************
     */
    protected void compress(
        Supplier<Integer> inSupplier, Consumer<Byte> outConsumer)
    {
        CompressionIo<Integer, Byte> io =
            new CompressionIo<>(
                inSupplier, outConsumer, mWorkingToLongp,
                mMaxCodeBitCount, mMinCodeBitCount,
                mLongpToOutput, Byte.SIZE);
        compress(io, createCompressionDictionary());
    } /* compress */

    /**
     * Compress the content of a give list of bytes.
     *
     * @param io {@link CompressionIo} instance to use for obtaining input
     *      values to compress and outputting compressed data.
     *
     * @param dictionary {@link LzwCompressionDictionary} instance to
     *      use during compression.
     *
     ***********************************************************************
     */
    public void compress(
        CompressionIo<Integer,Byte> io,
        LzwCompressionDictionary<Integer> dictionary)
    {
        boolean haveMore = true;
        //mSizeIncAccum.reset();

        if (DBG_COMP)
        {
            System.out.printf(
                "  Compressing(%d, %d)\n",
                mInputBitCount, mMaxCodeBitCount);
        }
        List<Integer> currentSeq = new LinkedList<Integer>();
        int inputCnt = 0;

        mResetCount = 0;

        //for (Byte b : input)
        while (haveMore)
        {
            Integer val = io.getNext();
            if (null == val)
            {
                haveMore = false;
            }
            else
            {
                inputCnt++;
                List<Integer> nextSeq =
                    dictionary.createSeqList(val, currentSeq);

                if (DBG_COMP)
                {
                    System.out.print(
                        "    cmp: b="
                        + Integer.toHexString(val).toUpperCase()
                        + ", ");
                }
                if (dictionary.containsKey(nextSeq))
                {
                    if (DBG_COMP)
                    {
                        System.out.print("key found");
                    }
                    currentSeq = nextSeq;
                }
                else
                {
                    Integer code = dictionary.getCodeVal(currentSeq);

                    if (DBG_COMP)
                    {
                        System.out.print(
                            "key not found; output code "
                            + Integer.toHexString(code).toUpperCase());
                    }
                    io.put(code);
                    currentSeq.clear();
                    currentSeq.add(val);

                    // Note: reset will erase this code, but that is okay
                    int nextCodeVal = dictionary.createCodeFor(nextSeq);

                    if (io.isResetCodeVal(nextCodeVal))
                    {
                        // No more codes allowed, reset things
                        dictionary.reset();
                        io.reset();
                        ++mResetCount;
                        if (DBG_COMP)
                        {
                            System.out.print(
                                ", reset "
                                + Integer.toString(mResetCount)
                                + ", ic="
                                + Integer.toString(inputCnt)
                                //+ ", oc="
                                //+ Integer.toString(output.getAccumValCount())
                                + "");
                        }
                    }
                }
                if (DBG_COMP)
                {
                    System.out.println("");
                }
            }
        }

        if (!currentSeq.isEmpty())
        {
            if (DBG_COMP)
            {
                System.out.println("  compress: appending current.");
            }
            io.put(dictionary.getCodeVal(currentSeq));
        }
        io.flush();
        //return output.getOutputList();
    } /* compress */

    /**
     * Creates an {@link LzwCompressionDictionary} for {@link Integer}
     * instances compatible with this compression instance.
     *
     * <p>
     *
     * This method exists to allow specialized child implmentations the
     * ability to create specialized dictionary for use by this compression
     * algorithm. The default implementation creates a dictionary
     * initialized for all possible input values from zero to the maximum
     * unsigned value that can be represented in {@link #mInputBitCount}
     * bits.
     *
     * </p>
     *
     * @return an {@link LzwCompressionDictionary} for {@link Integer}
     *      instances compatible with this compression instance.
     *
     ***********************************************************************
     */
    protected LzwCompressionDictionary<Integer> createCompressionDictionary()
    {
        return new LzwCompressionDictionary<Integer>(
            mInputBitCount, mLongpToWorking);
    }

    /**
     * Creates an {@link LzwDecompressionDictionary} for {@link Integer}
     * instances compatible with this decompression instance.
     *
     * <p>
     *
     * This method exists to allow specialized child implmentations the
     * ability to create specialized dictionary for use by this
     * decompression algorithm. The default implementation creates a
     * dictionary initialized for all possible input values from zero to the
     * maximum unsigned value that can be represented in {@link
     * #mInputBitCount} bits.
     *
     * </p>
     *
     * @return an {@link LzwDecompressionDictionary} for {@link Integer}
     *      instances compatible with this decompression instance.
     *
     ***********************************************************************
     */
    protected LzwDecompressionDictionary<Integer>
        createDecompressionDictionary()
    {
        return new LzwDecompressionDictionary<Integer>(
            mInputBitCount, mLongpToWorking);
    }

    /**
     * Decompress the content of an {@link InputStream} to an
     *
     * {@link OutputStream}
     *
     * @param input {@link InputStream} to decompress.
     * @param output {@link OutputStream} where decompressed bytes should be
     *      sent.
     *
     ***********************************************************************
     */
    public void decompress(InputStream input, OutputStream output)
    {
        if (DBG_DECOMP)
        {
            System.out.println(
                "Decompressing InputStream bytes to OutputStream bytes");
        }
        ToIntFunction<Byte> byteObjToIntp = (v) -> v.intValue();
        IntFunction<Byte> intpToByteObj = (v) -> Byte.valueOf((byte)v);

        Consumer<Byte> outConsumer =
            new IntConsumerIntoOutputStream(output).compose(byteObjToIntp);
        IntSupplierFromInputStream inSupplier =
            new IntSupplierFromInputStream(input);
        Supplier<Byte> ioSupplier =
            inSupplier.andThenWhenPositive(intpToByteObj);

        decompress(ioSupplier, outConsumer);

    } /* decompress */

    /** @todo List<public Byte> decompress(InputStream input) */

    /**
     * Decompress the content of a given list of bytes.
     *
     * @param compressed List of bytes to decompress.
     * @return List of bytes containing the decompressed information.
     *
     ***********************************************************************
     */
    public List<Byte> decompress(List<Byte> compressed)
    {
        if (DBG_DECOMP)
        {
            System.out.println(
                "Decompressing "
                + Integer.toString(compressed.size())
                + " bytes:");
        }
        //ConsumerIntoList<Byte> outputConsumer = new ConsumerIntoList<>();
        SupplyFromIterator<Byte> inSupplier =
            new SupplyFromIterator<>(compressed.iterator());

        return decompress(inSupplier);
    } /* decompress */

    /**
     * Decompress the content from an input {@link Supplier} into a
     *
     * {@link List} of bytes and return the resulting list.
     *
     * @param inSupplier {@link Supplier} to obtain input from.
     * @return List of bytes containing the compressed information.
     *
     ***********************************************************************
     */
    public List<Byte> decompress(Supplier<Byte> inSupplier)
    {
        if (DBG_DECOMP)
        {
            System.out.println("  ...into List of bytes");
        }
        ConsumerIntoList<Byte> outConsumer = new ConsumerIntoList<>();
        decompress(inSupplier, outConsumer);
        if (DBG_DECOMP)
        {
            System.out.println(
                "  ...Decompress returning "
                + Integer.toString(outConsumer.getSize())
                + " bytes.");
        }
        return outConsumer.getList();

    } /* decompress */

    /**
     * Decompress the content from an input {@link Supplier} into an output
     * {@link Consumer}.
     *
     * Output must be obtained from wherever the output consumer puts it.
     *
     * @param inSupplier {@link Supplier} to obtain input from.
     * @param outConsumer {@link Consumer} where output should be sent.
     *
     ***********************************************************************
     */
    protected void decompress(
        Supplier<Byte> inSupplier, Consumer<Byte> outConsumer)
    {
        DecompressionIo<Byte, Integer, Byte> io =
            new DecompressionIo<>(
                inSupplier, outConsumer, mWorkingToOutput,
                mMaxCodeBitCount, mMinCodeBitCount,
                mLongpToWorking, Byte.SIZE);
        decompress(io, createDecompressionDictionary());
    } /* decompress */

    /**
     * Decompress the content provided by an I/O instance and giv en
     * dictionary.
     *
     * Decompressed results are also delivered to the given I/O instance.
     *
     * @param io {@link DecompressionIo} instance to use for both input and
     *      output.
     *
     * @param dictionary {@link LzwDecompressionDictionary} to use during
     *      processing.
     *
     * @throws NullPointerException is either parameter is {@code null}.
     *
     ***********************************************************************
     */
    public void decompress(
        DecompressionIo<Byte, Integer, Byte> io,
        LzwDecompressionDictionary<Integer> dictionary)
        throws NullPointerException
    {
        List<Integer> prev = new LinkedList<>();
        List<Integer> output = new LinkedList<>();

        mResetCount = 0;
        boolean haveMore = true;

        //for (Integer codeInt : input)
        while (haveMore)
        {
            Integer codeInt = io.getNext();
            if (null == codeInt)
            {
                haveMore = false;
            }
            else
            {
                if (DBG_DECOMP)
                {
                    System.out.print(
                        "    dec: ci= "
                        + Integer.toHexString(codeInt).toUpperCase());
                }
                if (io.isResetCodeVal(codeInt))
                {
                    // Reinit io, dictionary, etc
                    io.reset();
                    dictionary.reset();
                    prev.clear();
                    ++mResetCount;
                    if (DBG_DECOMP)
                    {
                        System.out.print(
                            ", reset " + Integer.toString(mResetCount));
                    }
                }
                else
                {
                    List<Integer> entry = dictionary.getSequence(codeInt);
                    if (entry == null)
                    {
                        entry = dictionary.createSeqList(prev.get(0), prev);
                        if (DBG_DECOMP)
                        {
                            System.out.print(", not found");
                        }
                    }
                    else if (DBG_DECOMP)
                    {
                        System.out.print(
                            ", eLen=" + Integer.toString(entry.size()));
                    }
                    if (DBG_DECOMP)
                    {
                        System.out.print(", out+=");
                        for (Integer thisVal : entry)
                        {
                            System.out.print(
                                " 0x" + Formatting.hexNumStrMinWidth(2, thisVal)
                                );
                        }
                    }
                    io.putAll(entry);
                    if (!prev.isEmpty())
                    {
                        prev.add(entry.get(0));
                        Integer newCode = dictionary.createCodeFor(prev);

                        if (DBG_DECOMP)
                        {
                            System.out.print(
                                ", add 0x"
                                + Integer.toHexString(newCode).toUpperCase()
                                + ", len="
                                + Integer.toString(prev.size()));
                        }
                    }
                    prev = new LinkedList<Integer>(entry);
                }
                if (DBG_DECOMP)
                {
                    System.out.println(
                        ", out len=" + Integer.toString(output.size()));
                }
            }
        }
        //return output;

    } /* decompress */

    /**
     * Determines if a given "bit count" is greater than zero and not
     * greater than the maximum allowed value.
     *
     * @param inputBitCount Value to check.
     *
     * @throws IllegalArgumentException When inputBitCount is less than 1 or
     *      greater than {@link MAX_IN_BIT_COUNT}.
     *
     ***********************************************************************
     */
    public static void assertInputBitCount(int inputBitCount)
    {
        if (0 >= inputBitCount)
        {
            throw new IllegalArgumentException(
                "Invalid input bit count ("
                + Integer.toString(inputBitCount)
                + ")");
        }
        if (MAX_IN_BIT_COUNT < inputBitCount)
        {
            throw new IllegalArgumentException(
                "Illegal input bit count of "
                + Integer.toString(inputBitCount)
                + " exceeds the allowed maximum of "
                + Integer.toString(MAX_IN_BIT_COUNT));
        }
    } /* assertInputBitCount */

    /**
     * Determines if a given list of bytes only contains values compatible
     * with a given bit count.
     *
     * @param inputBitCount Number of significant bits expected in each
     *      input byte.
     *
     * @param theList List of bytes to check.
     *
     * @return True if all instances in theList do not have any bits above
     *      inputBitCount set.
     *
     * @throws IllegalArgumentException When inputBitCount is less than 1 or
     *      greater than 8.
     *
     ***********************************************************************
     */
    public static boolean isInputCompatibleList(
        List<Byte> theList, int inputBitCount)
    {
        boolean result = true;

        assertInputBitCount(inputBitCount);

        // everything fits in 8 bits
        if (8 > inputBitCount)
        {
            final byte BIT_MASK = (byte)((~0) << inputBitCount);
            int i = 0;

            for (Byte thisByte : theList)
            {
                if (0 != (BIT_MASK & thisByte))
                {
                    /*
                    System.out.println(
                        "  @b["
                        + Integer.toString(i)
                        + "] 0x"
                        + flb.util.Formatting.hexNumStrMinWidth(2, thisByte)
                        + " & "
                        + flb.util.Formatting.hexNumStrMinWidth(2, BIT_MASK)
                        + " = "
                        + flb.util.Formatting.hexNumStrMinWidth(2, BIT_MASK & thisByte)
                        );
                    //*/
                    result = false;
                    break;
                }
                ++i;
            }
        }
        /*
        System.out.println(
            "isCompatList("
            + Integer.toString(inputBitCount)
            + ")->"
            + Boolean.toString(result));
        //*/
        return result;
    }
}
