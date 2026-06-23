/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260411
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
package flb.util;

import java.util.function.ToLongFunction;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Generic class for calculating a checksum.
 *
 * Instances of this class do not remember any previous value.  Therefore,
 * reuse of a given instance will function perfectly well.
 *
 * @param <T> Type of value to calculate the checksum for.
 *
 ***************************************************************************
 */
public class ChecksumCalc<T>
{
    private final ToLongFunction<T> mToLongFunc;

    /**
     * Constructor for class ChecksumCalc.
     *
     * This requires a function for converting the values into a long so
     * that the "sum" is driven using either signed, unsigned or other
     * conversion.
     *
     * @param toLongFunc {@link ToLongFunction} for type being summed.
     *
     * @throws NullPointerException When {@code toLongFunc} is null.
     *
     ***********************************************************************
     */
    public ChecksumCalc(ToLongFunction<T> toLongFunc)
        throws NullPointerException
    {
        mToLongFunc =
            Objects.requireNonNull(
                toLongFunc, "'toLongFunc' must not be null.");
    } /* ChecksumCalc */

    /**
     * Calculates the sum of all collection members and returns the result
     * as a list of byte instances.
     *
     * @param vals {@link Collection} of instances to checksum.
     *
     * @param byteCount Number of bytes the resulting list should contain.
     *
     * @return {@link List} of {@link Byte} instances from the {@code longVal}
     *
     * @throws IllegalArgumentException When {@code byteCount} is not
     *      greater than zero.
     *
     ***********************************************************************
     */
    public List<Byte> calcChecksumBytes(
        Collection<? extends T> vals, int byteCount)
        throws IllegalArgumentException
    {
        return longToByteList(calcChecksumVal(vals), byteCount);
    } /* calsChecksumBytes */

    /**
     * Calculates the sum of all collection members and returns the result
     * as a primative long value.
     *
     * @param vals {@link Collection} of instances to checksum.
     *
     * @return Primative long value containing the checksum.
     *
     ***********************************************************************
     */
    public long calcChecksumVal(Collection<? extends T> vals)
    {
        long result = 0;

        for (T thisNum : vals)
        {
            result += mToLongFunc.applyAsLong(thisNum);
        }
        return result;
    } /* calsChecksumVal */

    /**
     * Converts a long value into a list of byte instances ordered from
     * least significant byte to most.
     *
     * It {@code byteCount} is larger than the number of bytes in a long
     * value, all the extra bytes will be zero.
     *
     * @param longVal Primative long value to convert.
     *
     * @param byteCount Number of bytes the resulting list should contain.
     *
     * @return {@link List} of {@link Byte} instances from the {@code longVal}
     *
     * @throws IllegalArgumentException When {@code byteCount} is not
     *      greater than zero.
     *
     ***********************************************************************
     */
    public static List<Byte> longToByteList(long longVal, int byteCount)
        throws IllegalArgumentException
    {
        if (0 >= byteCount)
        {
            throw new IllegalArgumentException(
                "'byteCount' must be greater than zero.");
        }
        long theVal = longVal;
        List<Byte> result = new ArrayList<>(byteCount);
        for (int i = 0; i < byteCount; ++i)
        {
            result.add(Byte.valueOf((byte)(theVal & 0x00FF)));
            theVal = theVal >>> 8;
        }
        return result;
    } /* longToByteList */
}
