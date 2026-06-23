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

import java.util.HashMap;
import java.util.Map;

/**
 * Dictionary implementation for LZW compression codings.
 * <p>
 *
 * The LZW compression algorithm takes in a list of values and outputs a
 * list of compression code values. The number of bits in a "compression
 * code value" always exceeds the number of bits in an "input value".
 *
 * This implements the dictionary required to:"
 *
 * </p>
 * <ul>
 *   <li>Associate a sequence of "input values" with a "compression code".</li>
 *   <li>
 *
 *     Look up the "compression code" associated with a sequence of "input
 *     values".
 *
 *   </li>
 * </ul>
 *
 * @param <T> Type of "input value" to hold in the "key" list.
 * @param <V> Type of "compression code value" to store.
 *
 *
 ***************************************************************************
 */
public class LzwCompressionDictionary
    <T extends Number, V extends Number>
    extends LzwCodesDictionary<T,V>
{
    private final Map<List<T>, V> mDictMap = new HashMap<>();

    /**
     * Constructor for class LzwCompressionDictionary.
     *
     * Creates a new dictionary initialized as defined by the {@link #reset}
     * method.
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
    public LzwCompressionDictionary(
        int inputBitCount, LzwBigIntConverter<T,V> bigIntConverter)
        throws IllegalArgumentException
    {
        super(inputBitCount, bigIntConverter);
        reset();
    } /* LzwCompressionDictionary */

    /**
     * Determines if this dictionary has a code defined for a given input
     * sequence.
     *
     * @param inputSeq List of input values representing the input sequence
     *      to check.
     *
     * @return True if a mapping exists, false if not.
     *
     ***********************************************************************
     */
    public boolean containsKey(List<T> inputSeq)
    {
        return mDictMap.containsKey(inputSeq);
    } /* containsKey */

    /**
     * Creates a mapping for the given inputSeq to the value returned by
     * {@link #peekNextCodeVal}.
     *
     * @param inputSeq List of "input value" instances to be mapped.
     *
     * @return The value of the newly mapped code.
     *
     * @throws ArithmeticException When 
     *      {@link LzwBigIntConverter#bigIntToCodeValue} cannot
     *      convert the next code value.
     *
     * @throws IllegalArgumentException When a mapping already exists for
     *      the given input sequence.
     *
     ***********************************************************************
     */
    public V createCodeFor(List<T> inputSeq)
        throws ArithmeticException, IllegalArgumentException
    {
        if (this.containsKey(inputSeq))
        {
            throw new IllegalArgumentException(
                "Dictionary mapping replacement not allowed.");
        }
        V result = peekNextCodeVal();

        addDictMapping(new LinkedList<>(inputSeq), result);

        return result;
    } /* createCodeFor */

    /**
     * Obtains the "compression code value" associated with a given input
     * sequence.
     *
     * @param inputSeq List of "input value" instances to be mapped.
     *
     * @return The "compression code value" associated with the given input
     *      sequence; null when none.
     *
     ***********************************************************************
     */
    public V getCodeVal(List<T> inputSeq) throws ArithmeticException
    {
        return mDictMap.get(inputSeq);
    } /* getCodeVal */

    /**
     * Obtains the value of the next code to be created.
     *
     * @return The value of the next code to be created.
     *
     * @throws ArithmeticException When 
     *      {@link LzwBigIntConverter#bigIntToCodeValue} cannot
     *      convert the next code value.
     *
     ***********************************************************************
     */
    public V peekNextCodeVal() throws ArithmeticException
    {
        return mBigIntConverter.bigIntToCodeValue(
            BigInteger.valueOf(mDictMap.size()));
    } /* peekNextCodeVal */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    protected void addDictMapping(List<T> inputSeq, V codeVal)
    {
        if (containsKey(inputSeq))
        {
            throw new IllegalArgumentException(
                "Duplicate code-seq mapping attempted for compression code "
                + codeVal.toString());
        }
        mDictMap.put(new LinkedList<>(inputSeq), codeVal);
    } /* addDictMapping */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    protected void clearMap()
    {
        mDictMap.clear();
    } /* clearMap */
}
