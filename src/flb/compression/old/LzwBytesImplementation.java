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
package flb.compression.old;

import java.math.BigInteger;
import java.util.function.Predicate;
import java.util.LinkedList;
import java.util.List;

import flb.util.DataMethods;
import flb.util.Formatting;
import flb.util.SmallIntUnpacker;

/**
 * LZW compression implementation that uses lists of bytes.
 *
 * The number if significant bits in the input bytes, and the maximum number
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
 * list of bytes returned by the {@link #compress} method.  The method
 * used for this "packing" is custom to this implementation.  Therefore, the
 * {@link #decompress} expects the provided bytes to exactly match the
 * internal packing scheme.
 *
 * </p>
 ***************************************************************************
 */
public class LzwBytesImplementation
{
    /** Maximum number of input bits allowed ({@value}). */
    public static final int MAX_IN_BIT_COUNT = Byte.SIZE;

    /** Maximum number of bits allowed for a code value ({@value}). */
    public static final int MAX_CODE_BIT_COUNT = Integer.SIZE - 1;

    /** Number of significant bits in an input value */
    protected final int mInputBitCount;
    /** Maximum number of bits allowed in a "compression code" value. */
    protected final int mMaxCodeBitCount;
    /** {@link LzwBigIntConverter} to use for needed conversions. */
    protected final LzwBigIntConverter<Byte,Integer> mBigIntConverter =
        new LzwBigIntConverter<>()
        {
            @Override
            public Byte bigIntToInputValue(BigInteger bigInt)
                throws ArithmeticException
            {
                return LzwBigIntConverter.bigIntToByteValue(bigInt);
            }
            @Override
            public Integer bigIntToCodeValue(BigInteger bigInt)
                throws ArithmeticException
            {
                return LzwBigIntConverter.bigIntToIntegerValue(bigInt);
            }
        };
    LzwSizeIncAccum mSizeIncAccum;
    /**
     * Used to count the number of dictionary resets during
     * compress/decompress calls.
     */
    protected int mResetCount = 0;

    /**
     * Constructor for class LzwBytesImplementation
     *
     * The inputBitCount must be greater than zero and the maxCodeBitCount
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
    public LzwBytesImplementation(int inputBitCount, int maxCodeBitCount)
        throws IllegalArgumentException
    {
        mInputBitCount = inputBitCount;
        mMaxCodeBitCount = maxCodeBitCount;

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
        if (MAX_CODE_BIT_COUNT < maxCodeBitCount)
        {
            throw new IllegalArgumentException(
                "Illegal maximum code bit count of "
                + Integer.toString(maxCodeBitCount)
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
        mSizeIncAccum =
            new LzwSizeIncAccum(mInputBitCount, mMaxCodeBitCount, true);

    } /* LzwBytesImplementation */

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
     * Gets the number of times the dictionary was reset during last
     * previous call of a {@code compress()} or {@code decompress()}
     * method.
     *
     * @return The number of times the dictionary was reset during last
     *      previous call of either {@link #compress} or {@link #decompress}
     *      methods.
     *
     ***********************************************************************
     */
    public int getResetCount()
    {
        return mResetCount;
    }

    /**
     * Compress the content of a give list of bytes.
     *
     * @param input List of bytes to compress.
     * @return List of bytes containing the compressed information.
     *
     ***********************************************************************
     */
    public List<Byte> compress(List<Byte> input)
    {
        mSizeIncAccum.reset();

        LzwCompressionDictionary<Byte, Integer> dictionary =
            new LzwCompressionDictionary<>(mInputBitCount, mBigIntConverter);

        LzwCompressedOutput output =
            new LzwCompressedOutput(mSizeIncAccum);

        List<Byte> currentSeq = new LinkedList<Byte>();
        int inputCnt = 0;

        mResetCount = 0;

        final boolean DBG_COMP = false;
        if (DBG_COMP)
        {
            System.out.println(
                "Compressing " + Integer.toString(input.size()) + " bytes:");
        }
        for (Byte b : input)
        {
            inputCnt++;
            int val = ((int)b) & 0x00FF;
            List<Byte> nextSeq = dictionary.createSeqList(b, currentSeq);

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
                output.add(code);
                currentSeq.clear();
                currentSeq.add(b);

                // Note: reset will erase this code, but that is okay
                int nextCodeVal = dictionary.createCodeFor(nextSeq);

                /* *** Obsolete
                if (sizeIncAccum.isStepCode(nextCodeVal))
                {
                    // Signal change
                    output.add(sizeIncAccum.getStepCode());

                    if (sizeIncAccum.isAtMaxStepCode())
                    {
                        // No more codes allowed, reset things
                        dictionary.reset();
                        sizeIncAccum.reset();
                        ++mResetCount;
                        if (DBG_COMP)
                        {
                            System.out.print(
                                ", reset "
                                + Integer.toString(mResetCount)
                                + ", ic="
                                + Integer.toString(inputCnt)
                                + ", oc="
                                + Integer.toString(output.getAccumValCount())
                                + "");
                        }
                    }
                    else
                    {
                        // Increment to next size
                        sizeIncAccum.increment();
                    }
                    output.setSigBitCount(sizeIncAccum.getCodeBitCount());
                } // end if isStepCode
                *** end Obsolete */
                // \/\/ replacement conditional next
                if (mSizeIncAccum.isMaxStepCode(nextCodeVal))
                {
                    // No more codes allowed, reset things
                    dictionary.reset();
                    output.reset();
                    ++mResetCount;
                    if (DBG_COMP)
                    {
                        System.out.print(
                            ", reset "
                            + Integer.toString(mResetCount)
                            + ", ic="
                            + Integer.toString(inputCnt)
                            + ", oc="
                            + Integer.toString(output.getAccumValCount())
                            + "");
                    }
                }
            }
            if (DBG_COMP)
            {
                System.out.println("");
            }
        }

        if (!currentSeq.isEmpty())
        {
            if (DBG_COMP)
            {
                System.out.println("  compress: appending current.");
            }
            output.add(dictionary.getCodeVal(currentSeq));
        }
        output.flush();
        if (DBG_COMP)
        {
            System.out.println(
                "Compress returning "
                + Integer.toString(output.getOutputSize())
                + " bytes.");
        }
        return output.getOutputList();
    } /* compress */

    private List<Integer> unpackCompressionCodes(List<Byte> compressed)
    {
        final boolean DBG_UNPACK = false;
        final boolean DBG_VALID = false;
        final boolean DBG_DO_DUMP = false;

        mSizeIncAccum.reset();
        SmallIntUnpacker unpacker =
            new SmallIntUnpacker(mSizeIncAccum.getCodeBitCount());
        Predicate<Integer> codeValidator =
            new Predicate<>()
            {
                LzwSizeIncAccum mSizeIncAcc = mSizeIncAccum;
                SmallIntUnpacker mUnpacker = unpacker;

                @Override
                public boolean test(Integer source)
                {
                    boolean result = true;
                    if (DBG_VALID)
                    {
                        System.out.print(
                            "    validating("
                            + Formatting.hexNumStrMinWidth(2, source) + ")");
                    }
                    if (mSizeIncAccum.isStepCode(source))
                    {
                        if (mSizeIncAccum.isAtMaxStepCode())
                        {
                            // have reset code so keep it but start over.
                            mSizeIncAccum.reset();
                            if (DBG_VALID)
                            {
                                System.out.print(" reset");
                            }
                        }
                        else
                        {
                            // At size step point so increment and discard
                            mSizeIncAccum.increment();
                            result = false;
                            if (DBG_VALID)
                            {
                                System.out.print(" inc");
                            }
                        }
                        // set new code size
                        mUnpacker.setSigBitCount(
                            mSizeIncAccum.getCodeBitCount());
                        if (DBG_VALID)
                        {
                            System.out.print(
                                ", size->"
                                + Integer.toString(
                                    mSizeIncAccum.getCodeBitCount()));
                        }
                    }
                    if (DBG_VALID)
                    {
                        System.out.println(
                            "; returning " + Boolean.toString(result));
                    }
                    return result;
                } /* test */
            };
        if (DBG_UNPACK)
        {
            System.out.println(
                "\nunpacking " + Integer.toString(compressed.size()));
        }
        unpacker.setValidator(codeValidator);
        unpacker.addAll(compressed);
        if (DBG_UNPACK)
        {
            System.out.println(
                "  buffEmpty="
                + Boolean.toString(unpacker.isBufferEmpty())
                + ", flushing.");
        }
        unpacker.flush();
        List<Integer> result = unpacker.getOutputList();
        if (DBG_DO_DUMP)
        {
            System.out.println(
                DataMethods.getHexByteDump("unpackIn", compressed, 4, 16));
            System.out.println(
                DataMethods.getHexIntDump("unpckOut", result, 4, 16, 2));
        }
        return result;
    } /* unpackCompressionCodes */

    /**
     * Decompress the content of a give list of bytes.
     *
     * @param compressed List of bytes to decompress.
     * @return List of bytes containing the decompressed information.
     *
     ***********************************************************************
     */
    public List<Byte> decompress(List<Byte> compressed)
    {
        final int RESET_DICT_CODE =
            LzwSizeIncAccum.getStepDictCode(mMaxCodeBitCount);

        LzwDecompressionDictionary<Byte, Integer> dictionary =
            new LzwDecompressionDictionary<>(mInputBitCount, mBigIntConverter);
        List<Integer> input = unpackCompressionCodes(compressed);
        List<Byte> prev = new LinkedList<Byte>();
        List<Byte> output = new LinkedList<Byte>();

        mResetCount = 0;

        final boolean DBG_DECOMP = false;
        if (DBG_DECOMP)
        {
            System.out.println(
                "Decompressing "
                + Integer.toString(input.size())
                + " codes from "
                + Integer.toString(compressed.size())
                + " bytes:");
        }

        for (Integer codeInt : input)
        {
            if (DBG_DECOMP)
            {
                System.out.print(
                    "    dec: ci= "
                    + Integer.toHexString(codeInt).toUpperCase());
            }
            if (RESET_DICT_CODE == codeInt)
            {
                // Reinit dictionary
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
                List<Byte> entry = dictionary.getSequence(codeInt);
                if (entry == null)
                {
                    entry = dictionary.createSeqList(prev.get(0), prev);
                    //entry = new LinkedList<Byte>(prev);
                    //entry.add(prev.get(0));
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
                    for (Byte thisByte : entry)
                    {
                        System.out.print(
                            " 0x" + Formatting.hexNumStrMinWidth(2, thisByte)
                            );
                    }
                }
                output.addAll(entry);
                if (!prev.isEmpty())
                {
                    //Integer newCode = dictionary.size();
                    prev.add(entry.get(0));
                    //dictionary.put(newCode, prev);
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
                prev = new LinkedList<Byte>(entry);
                //prev = entry;
            }
            if (DBG_DECOMP)
            {
                System.out.println(
                    ", out len=" + Integer.toString(output.size()));
            }
        }
        if (DBG_DECOMP)
        {
            System.out.println(
                "Decompress returning "
                + Integer.toString(output.size())
                + " bytes.");
        }
        return output;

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
