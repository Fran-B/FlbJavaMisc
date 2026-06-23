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

import java.util.function.LongFunction;
import java.util.LinkedList;
import java.util.List;

import java.util.HashMap;
import java.util.Map;

/**
 * Dictionary implementation for LZW decompression codings.
 * <p>
 *
 * The LZW decompression algorithm takes in a list of "compression code"
 * values and outputs a list of original "input" values. The number of bits available
 * in a "compression code value" always exceeds the number of significant bits in an
 * "input value".
 *
 * This implements the dictionary required to:"
 *
 * </p>
 * <ul>
 *   <li>
 *     Associate a "compression code" "working value" with a sequence of
 *     input "working values".
 *   </li>
 *   <li>
 *     Look up the sequence of input "working values" associated with a
 *     "compression code" "working value".
 *   </li>
 * </ul>
 *
 * @param <T> Type of "working value" to use.
 *
 ***************************************************************************
 */
public class LzwDecompressionDictionary<T extends Number>
    extends LzwCodesDictionary<T>
{
    private final Map<T, List<T>> mDictMap = new HashMap<>();

    /**
     * Constructor for class LzwDecompressionDictionary.
     *
     * Creates a new dictionary initialized as defined by the {@link #reset}
     * method.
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
    public LzwDecompressionDictionary(
        int inputBitCount, LongFunction<T> longToWorkingConverter)
        throws IllegalArgumentException, NullPointerException
    {
        super(inputBitCount, longToWorkingConverter);
        reset();
    } /* LzwDecompressionDictionary */

    /**
     * Determines if this dictionary has an "input sequence" defined for a
     * given "compression code".
     *
     * @param codeVal Compression code to check.
     *
     * @return True if a mapping exists, false if not.
     *
     ***********************************************************************
     */
    public boolean containsKey(T codeVal)
    {
        return mDictMap.containsKey(codeVal);
    } /* containsKey */

    /**
     * Creates a mapping for the given inputSeq to the value returned by
     * {@link #peekNextCodeVal}.
     *
     * @param inputSeq List of "input value" instances to be mapped.
     *
     * @return The value of the newly mapped code.
     *
     * @throws IllegalArgumentException When a mapping already exists for
     *      the given input sequence.
     *
     ***********************************************************************
     */
    public T createCodeFor(List<T> inputSeq)
        throws ArithmeticException, IllegalArgumentException
    {
        T result = peekNextCodeVal();

        if (this.containsKey(result))
        {
            throw new IllegalArgumentException(
                "Dictionary mapping replacement not allowed.");
        }
        addDictMapping(new LinkedList<>(inputSeq), result);

        return result;
    } /* createCodeFor */

    /**
     * Obtains the input sequence mapped to the given compression code value.
     *
     * @param codeVal Compression code value whose associated sequence is
     *      desired.
     *
     * @return List of input values representing the input sequence
     *      associated with the given compression code value; null when none
     *      exists.
     *
     ***********************************************************************
     */
    public List<T> getSequence(T codeVal)
    {
        return mDictMap.get(codeVal);
    } /* getSequence */

    /**
     * Obtains the value of the next code to be created.
     *
     * @return The value of the next code to be created.
     *
     ***********************************************************************
     */
    public T peekNextCodeVal()
    {
        return mLongToWorkingConverter.apply(mDictMap.size());
    } /* peekNextCodeVal */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    protected void addDictMapping(List<T> inputSeq, T codeVal)
    {
        if (containsKey(codeVal))
        {
            throw new IllegalArgumentException(
                "Duplicate code-seq mapping attempted for compression code "
                + codeVal.toString());
        }
        mDictMap.put(codeVal, new LinkedList<>(inputSeq));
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
