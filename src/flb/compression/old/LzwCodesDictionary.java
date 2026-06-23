/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260107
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
import java.util.LinkedList;
import java.util.List;

/**
 * Top-level LZW Codes dictionary for by LZW compression or decompression.
 * <p>
 *
 * LZW compression requires the ability to map sequences of "input values"
 * to "compression code values" (Codes).  LZW decompression requires the
 * opposite mapping for converting a sequence of "compression code values"
 * into sequences of "input values".  There is a lot of commonality between
 * the two.  This provides the common portion of those implementations.
 *
 * </p><p>
 *
 * The number of bits in a "compression code value" always exceeds the
 * number of bits in an "input value".  A typical implementation is to take
 * in bytes and replace them with twelve bit integer values.  However, it is
 * entirely possible to apply the scheme to 9-bit integer input values.  It
 * is also conceivable to accept 32-bit integers as input and use a number
 * of bits in a long for compression code values.  However, since a
 * 
 * {@link java.util.Map} cannot hold that many values, the maximum size of a
 * "compression code value" is 31 bits making the maximum size of an "input
 * value" 30 bits.
 *
 * </p><p>
 *
 * Therefore, this is a template class that provides the ability to define
 * both the "input" and "compression code" value types.  The implementation
 * is similar to a map. However, the {@link java.util.Map} interface is not
 * implemented because it contains a lot of operations not needed for
 * dictionary use.
 *
 * </p><p>
 * <b><u>Limitations</u>:</b>
 * </p>
 * <ol>
 *
 *   <li>
 *
 *     The maximum number of bits allowed in a "compression code value" is
 *     one less than the number of bits that an Integer contains.  This is
 *     because a map cannot contain more than that number of entries.
 *
 *     <br/>Checked during construction.
 *
 *   </li>
 *   <li>
 *
 *     The maximum number of bits allowed in an "input value" is two less
 *     than the number of bits that an Integer contains.  This is because
 *     the dictionary map must be initialized to contain a mapping for every
 *     possible input value while leaving room of compression code values.
 *
 *     <br/>Checked during construction.
 *
 *   </li>
 *   <li>
 *
 *     The "size" of the "input value" type must be large enough to contain
 *     the specified number of bits.
 *
 *     <br/><b><u>Not</u></b> checked during construction.
 *
 *   </li>
 *   <li>
 *
 *     The "size" of the "compression code value" type must be large enough
 *     to contain at least one more than the specified number of bits.
 *
 *     <br/><b><u>Not</u></b> checked during construction.
 *
 *   </li>
 *
 * </ol>
 *
 * <p>
 * <b><u>Reason for BigIntConverter</u>:</b><br/>
 *
 * Coding the dictionary initialization logic without specifically knowing
 * the actual T and V types required the use of {@link BigInteger}.  This
 * created the need for implementations to provide conversion methods from
 * {@link BigInteger} to the input and code value types.  Static
 * implementations are provided for the three most likely needed conversion
 * methods.  Implementations need simply choose the correct one for
 * providing the needed implementations.
 *
 * </p>
 *
 * @todo Modify construction logic to check all limitation violations.
 *
 * @param <T> Type of "input value" to hold in the "sequence" list.
 * @param <V> Type of "compression code value" to store.
 *
 ***************************************************************************
 */
public abstract class LzwCodesDictionary
    <T extends Number, V extends Number>
{
    /** Maximum number of input bits allowed ({@value}) */
    public static final int MAX_INPUT_BIT_COUNT = (Integer.SIZE - 2);

    private final int mInputBitCount;

    /** Object to use for needed value conversions. */
    protected final LzwBigIntConverter<T,V> mBigIntConverter;
    
    /**
     * Constructor for class LzwCodesDictionary
     *
     * Creates a new dictionary with an uninitialized map.  Implementations
     * must call {@link #reset} after their map has been created.
     *
     * @param inputBitCount Number of significant bits in an input value.
     *
     * @param bigIntConverter {@link LzwBigIntConverter} to use when
     *      converting value types.
     *
     * @throws IllegalArgumentException When inputBitCount is not valid.
     *
     ***********************************************************************
     */
    public LzwCodesDictionary(
        int inputBitCount, LzwBigIntConverter<T,V> bigIntConverter)
        throws IllegalArgumentException
    {
        mInputBitCount = inputBitCount;
        mBigIntConverter = bigIntConverter;

        if (0 >= mInputBitCount)
        {
            throw new IllegalArgumentException(
                "Invalid number of input bits ("
                + Integer.toString(mInputBitCount)
                + ")");
        }
        if (MAX_INPUT_BIT_COUNT < mInputBitCount)
        {
            throw new IllegalArgumentException(
                "Defined number of input bits ("
                + Integer.toString(mInputBitCount)
                + ") exceeds the allowed maximum of "
                + Integer.toString(MAX_INPUT_BIT_COUNT));
        }
        if (null == bigIntConverter)
        {
            throw new IllegalArgumentException(
                "Big-int-converter cnnot be null");
        }
    } /* LzwCodesDictionary */

    /**
     * Creates an "input value" sequence that contains only the single input
     * value provided.
     *
     * @param value Input value for the sequence to contain.
     *
     * @return List of input value types containing only the given value.
     *
     * @throws IllegalArgumentException When {@code value} is null.
     *
     ***********************************************************************
     */
    public List<T> createSeqList(T value)
        throws IllegalArgumentException
    {
        return createSeqList(value, null);
    } /* createSeqList */

    /**
     * Creates an "input value" sequence that contains a given list with a
     * given input value appended.
     *
     * @param value Input value to append to the given input value list.
     *
     * @param prevSeq Previous sequence list that the given value should be
     *      added to; this may be null or empty to create a list with only
     *      the single given value.
     *
     * @return List of input value types containing all the given values.
     *
     * @throws IllegalArgumentException When {@code value} is null.
     *
     ***********************************************************************
     */
    public List<T> createSeqList(T value, List<T> prevSeq)
        throws IllegalArgumentException
    {
        if (null == value)
        {
            throw new IllegalArgumentException(
                "Sequence value members are not allowed to be null.");
        }
        List<T> result = new LinkedList<>();

        if (null != prevSeq)
        {
            result.addAll(prevSeq);
        }
        result.add(value);

        return result;

    } /* createSeqList */

    /**
     * Created a {@link BigInteger} value with a given number of low-order
     * bits set.
     *
     * @param bitCount Number of low-order bits to set in the result.
     *
     * @return {@link BigInteger} with the given number of low-order bits
     *      set.
     *
     ***********************************************************************
     */
    protected static final BigInteger createBigIntBitMask(int bitCount)
    {
        BigInteger result = BigInteger.ONE;

        for (int i = 0; i < bitCount; ++i)
        {
            result = result.setBit(i);
        }
        return result;
    } /* createBigIntBitMask */

    /**
     * Adds a mapping between a given input sequence and compression code
     * value.
     *
     * @param inputSeq List of "input value" instances to be added to the map
     *
     * @param codeVal "Compression code value" type instance to associate
     *      with the given input sequence.
     *
     * @throws IllegalArgumentException When a mapping already exists for
     *      the given input sequence.
     *
     ***********************************************************************
     */
    protected abstract void addDictMapping(List<T> inputSeq, V codeVal);

    /**
     * Method used to clear the compression-code map.
     *
     * The top-level implementation does not have access to the map.
     * Therefore, this must be implemented at a level that has access
     * to the map.  This is needed as a first step during reset.
     *
     ***********************************************************************
     */
    protected abstract void clearMap();

    /**
     * Resets the dictionary such that it contains only the list of possible
     * input values.
     *
     ***********************************************************************
     */
    public void reset() 
    {
        clearMap();
        BigInteger valCount =
            createBigIntBitMask(mInputBitCount).add(BigInteger.ONE);

        for (BigInteger i = BigInteger.ZERO;
             !i.equals(valCount);
             i = i.add(BigInteger.ONE))
        {
            addDictMapping(
                createSeqList(mBigIntConverter.bigIntToInputValue(i)),
                mBigIntConverter.bigIntToCodeValue(i));
        }
    } /* reset */
}
