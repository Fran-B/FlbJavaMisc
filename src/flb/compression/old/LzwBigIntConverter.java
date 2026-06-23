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

/**
 * LZW operations interface for converting between the {@link BigInteger}
 * values, used by the dictionary initialization logic, and the "input
 * value" or "compression code value" types.
 *
 * <br/><br/>
 *
 * Note that there is no reason for the implementation to retain state and
 * therefore should be able to function as a reusable static final
 * instantiation.
 *
 * <br/><br/>
 *
 * This interface includes static functions that satisfy the needed
 * conversion functions.  These can be used to implement the required
 * methods.  The functions provided do not guard against overflow
 * because LZW logic requires unsigned conversion and a positive
 * BigInteger that fills all bits in a value is considered to "not
 * fit" because the conversion changes the value from positive to
 * negative.
 *
 * @param <T> Type of numeric "compression code" value being used.
 *
 * @param <V> Type of numeric "compression input" value being used.
 *
 ***************************************************************************
 */
public interface LzwBigIntConverter<T extends Number, V extends Number>
{
    /**
     * Converts a {@link BigInteger} value into an "input" value.
     *
     * @param bigInt {@link BigInteger} to convert.
     *
     * @return Byte containing the value held by the bigInt.
     *
     * @throws ArithmeticException When the bigInt value will not exactly
     *      fit in the returned value.
     *
     * @see bigIntToByteValue
     * @see bigIntToIntegerValue
     * @see bigIntToLongValue
     *
     ***********************************************************************
     */
    public T bigIntToInputValue(BigInteger bigInt)
        throws ArithmeticException;

    /**
     * Converts a {@link BigInteger} value into a "code" value.
     *
     * @param bigInt {@link BigInteger} to convert.
     *
     * @return Byte containing the value held by the bigInt.
     *
     * @throws ArithmeticException When the bigInt value will not exactly
     *      fit in the returned value.
     *
     * @see bigIntToByteValue
     * @see bigIntToIntegerValue
     * @see bigIntToLongValue
     *
     ***********************************************************************
     */
    public V bigIntToCodeValue(BigInteger bigInt)
        throws ArithmeticException;

    /**
     * Converts a {@link BigInteger} value into a {@link Byte} value.
     *
     * @param bigInt {@link BigInteger} to convert.
     *
     * @return Byte containing the value held by the bigInt.
     *
     * @throws ArithmeticException When the bigInt value will not exactly
     *      fit in a byte.
     *
     ***********************************************************************
     */
    public static Byte bigIntToByteValue(BigInteger bigInt)
        throws ArithmeticException
    {
        return bigInt.byteValue();
    } /* bigIntToByteValue */

    /**
     * Converts a {@link BigInteger} value into a {@link Integer} value.
     *
     * @param bigInt {@link BigInteger} to convert.
     *
     * @return Integer containing the value held by the bigInt.
     *
     * @throws ArithmeticException When the bigInt value will not exactly
     *      fit in an integer.
     *
     ***********************************************************************
     */
    public static Integer bigIntToIntegerValue(BigInteger bigInt)
        throws ArithmeticException
    {
        return bigInt.intValue();
    } /* bigIntToIntegerValue */

    /**
     * Converts a {@link BigInteger} value into a {@link Long} value.
     *
     * @param bigInt {@link BigInteger} to convert.
     *
     * @return Long containing the value held by the bigInt.
     *
     * @throws ArithmeticException When the bigInt value will not exactly
     *      fit in a long.
     *
     ***********************************************************************
     */
    public static Long bigIntToLongValue(BigInteger bigInt)
        throws ArithmeticException
    {
        return bigInt.longValue();
    } /* bigIntToLongValue */
}
