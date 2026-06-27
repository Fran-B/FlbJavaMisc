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
package flb.compression;

import java.util.function.LongFunction;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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
 * The number of bits available in a "compression code value" must exceed
 * the number of significant bits in an "input value".  A typical
 * implementation is to take in bytes and replace them with twelve bit
 * integer values.  However, it is entirely possible to apply the scheme to
 * 9-bit integer input values.  It is also conceivable to accept 32-bit
 * integers as input and use a number of bits in a long for compression code
 * values.  However, since a
 *
 * {@link java.util.Map} cannot hold that many values.  Therefore, the
 * maximum size of a "compression code value" is 31 bits making the maximum
 * size of an "input value" 30 bits.
 *
 * </p><p>
 *
 * The compression process uses a dictionary to look-up list of input values
 * in order to obtain the associated "compression code".  The decompression
 * process uses a dictionary to look-up a "compression code" to obtain a
 * list of "input values".  Dictionary initialization creates mappings
 * between single-value lists and compression codes for all possible input
 * values.  That initial mapping uses said "input value" as both the
 * "compression code" and the only value in the list.  Thus the concept of a
 * "working value" has been coined to cover both value types.
 *
 * </p><p>
 *
 * This template class provides the ability to define both the "working
 * value" type and requires the number of significant bits in an input value
 * in order to initialize the dictionary.  The implementation is similar to
 * a map. However, the {@link java.util.Map} interface is not implemented
 * because it contains a lot of operations not needed for dictionary use.
 * This template is abstract because it hides which item is the map-key in
 * the list-vs-code association.  Thus an implementation for each type of
 * dictionary must be created to contain the actual map with the appropriate
 * key defined.
 *
 * </p><p>
 * <b><u>Limitations</u>:</b>
 * </p>
 * <ol>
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
 *     possible input value while leaving room, at least one bit, for
 *     compression code values.
 *
 *     <br/>Checked during construction.
 *
 *   </li>
 *   <li>
 *
 *     The "size" of the "working value" type should be large enough to
 *     contain at least one more than the specified number of bits in order
 *     to avoid problemw caused by negative values.
 *
 *     <br/><b><u>Not</u></b> checked during construction.
 *
 *   </li>
 * </ol>
 *
 * <p>
 * <b><u>Reason for LongFuction</u>:</b><br/>
 *
 * Coding the dictionary initialization logic without specifically knowing
 * the actual T type uses a primitive long value to perform the required
 * math.  This created the need for implementations to provide a conversion
 * function from a primitive long value to the "working value" type.
 *
 * </p>
 *
 * @todo Modify construction logic to check all limitation violations.
 *
 * @param <T> Type of "working value" or "compression code" to use.
 *
 ***************************************************************************
 */
public abstract class LzwCodesDictionary<T extends Number>
{
    /** Maximum number of "input value" bits allowed ({@value}) */
    public static final int MAX_INPUT_BIT_COUNT = (Integer.SIZE - 2);

    private final int mInputBitCount;

    /** Object to use for needed value conversions. */
    protected final LongFunction<T> mLongToWorkingConverter;

    /**
     * Constructor for class LzwCodesDictionary
     *
     * Creates a new dictionary with an uninitialized map.  Implementations
     * must call {@link #reset} after their map has been created.
     *
     * @param inputBitCount Number of significant bits in an input value.
     *
     * @param longToWorkingConverter {@link LongFunction} to use when
     *      converting a primitive long value into a "working value".
     *
     * @throws IllegalArgumentException When inputBitCount is not valid.
     * @throws NullPointerException When {@code longConverter} is {@code null}.
     *
     ***********************************************************************
     */
    public LzwCodesDictionary(
        int inputBitCount, LongFunction<T> longToWorkingConverter)
        throws IllegalArgumentException, NullPointerException
    {
        mInputBitCount = inputBitCount;
        mLongToWorkingConverter =
            Objects.requireNonNull(
                longToWorkingConverter,
                "'longToWorkingConverter' may not be null");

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
     * Creates a primitive long value with a given number of low-order bits
     * set.
     *
     * @param bitCount Number of low-order bits to set in the result.
     *
     * @return Primitive long with the given number of low-order bits set.
     *
     * @throws IllegalArgumentException When {@code bitCount} is larger than
     *      the number of bits in a long value.
     *
     ***********************************************************************
     */
    protected static final long createLongBitMask(int bitCount)
        throws IllegalArgumentException
    {
        long result = (~((long)0));

        if (Long.SIZE > bitCount)
        {
            result = ~(result << bitCount);
        }
        else if (Long.SIZE < bitCount)
        {
            throw new IllegalArgumentException(
                "Bit count ("
                + Integer.toString(bitCount)
                + ") exceeds allowed maximum of "
                + Integer.toString(Long.SIZE - 1)
                );
        }
        return result;
    } /* createLongBitMask */

    /**
     * Adds a mapping between a given value sequence and compression code
     * value.
     *
     * The top-level implementation does not have access to the map.
     * Nor does it know when is the map key and which is it mapped value.
     * Therefore, this must be implemented at a level that has access
     * to the map and knowledge of which is the map key.
     *
     * @param valSeq List of "input value" instances to be added to the map
     *
     * @param codeVal "Compression code value" type instance to associate
     *      with the given value sequence.
     *
     * @throws IllegalArgumentException When a mapping already exists for
     *      the given input sequence.
     *
     ***********************************************************************
     */
    protected abstract void addDictMapping(List<T> valSeq, T codeVal);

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
     * Method used to add any "pre-set" compression code mappings to the
     * dictionary after reset.
     *
     * It is entirely possible that a specialized dictionary will have some
     * pre-set compression-code mappings in additional to those defined by
     * the number of input bits.  This method is automatically called as the
     * last step in the {@link #reset} process to add any such pre-set codes
     * to the dictionary.  The default implementation adds none.
     *
     ***********************************************************************
     */
    protected void addPresets()
    {
        // nothing needed here
    } /* addPresets */

    /**
     * Resets the dictionary such that it contains only the list of possible
     * input values.
     *
     * The default implementation sets all values from zero to the maximum
     * unsigned value supported by the input bit count.  Then it calls
     * {@link #addPresets} to complete the initial dictionary content.
     *
     * <p>
     *
     * Specialized implementations may override this implementation in order
     * to create an initial dictionary that omits some portion of the default
     * range of initial values.  However, the mapped "compression code" values
     * should always be a contoguous range of values starting with zero.
     *
     * </p>
     ***********************************************************************
     */
    public void reset()
    {
        clearMap();
        long inMask = 1 << mInputBitCount;

        for (long i = 0; i < inMask; ++i)
        {
            T val = mLongToWorkingConverter.apply(i);
            addDictMapping(createSeqList(val), val);
        }
        // update with any presets
        addPresets();
    } /* reset */

    /**
     * Obtains the next "compression code" available in the dictionary.
     *
     * @param dictMap {@link Map} representing the dictionary of compression
     *      codes.
     *
     * @return Next available "compression code" value.
     *
     ***********************************************************************
     */
    protected T nextCodeValue(Map dictMap)
    {
        return mLongToWorkingConverter.apply(dictMap.size());
    } /* nextCodeVal */
}
