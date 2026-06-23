/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260210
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
package flb.function;

import java.io.InputStream;
import java.io.IOException;
//import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.Objects;

/**
 * {@link Supplier} that uses an {@link InputStream} as its input source.
 *
 * This type of {@link Supplier} returns the value of
 * 
 * {@link InputStream#read} until {@link InputStream#available} returns zero.
 * At that point -1 is returned.
 *
 * <p>
 *
 * It is important to note that normally an unsigned byte value in the range
 * of 0 to 255 is returned.  Therefore, is would be safe to cast the
 * returned value to a byte or any other numeric type.  The only down-side
 * of casting to a byte is that 255 will also become -1.
 *
 * </p><p>
 *
 * The {@link #andThen} and {@link andThenWhenPositive} methods exist to
 * simplify converting an instance of this function type into a standard
 * {@link Supplier} that returns an object type rather thqn a primitive int.
 *
 * </p>
 * <p><b><u>Usage Notes</u>:</b></p>
 * <ul>
 *   <li>
 *     
 *   </li>
 *   <li>
 *     Normally an unsigned byte value in the range of 0 to 255 is returned.
 *     Therefore, is would be safe to cast the returned value to a byte or
 *     any other numeric type.  The only down-side of casting to a byte is
 *     that 255 will also become -1.
 *   </li>
 *   <li>
 *     The {@link #getAsInt} method translates any {@link IOException} that
 *     occurs and translates it into a {@link RuntimeException} with the same
 *     message and the original exception as the cause.
 *   </li>
 *   <li>
 *     The {@link #andThen} and {@link andThenWhenPositive} methods exist to
 *     simplify converting an instance of this function type into a standard
 *     {@link Supplier} that returns an object type rather thqn a primitive
 *     int.
 *   </li>
 * </ul>
 ***************************************************************************
 */
public class IntSupplierFromInputStream implements IntSupplier
{
    private final InputStream mSource;
    
    /**
     * Constructor for class IntSupplierFromInputStream
     *
     * @param source {@link InputStream} to use at the source of this supply.
     *
     * @throws NullPointerException When {@code source} is {@code null}.
     *
     ***********************************************************************
     */
    public IntSupplierFromInputStream(InputStream source)
    {
        mSource =
            Objects.requireNonNull(
                source, "'source' stream must not be null");
    } /* IntSupplierFromInputStream */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public int getAsInt()
        throws RuntimeException
    {
        int result = -1;

        try
        {
            if (0 != mSource.available())
            {
                result = mSource.read();
            }
        }
        catch (IOException ex)
        {
            throw new RuntimeException(ex.getMessage(), ex);
        }
        return result;
    } /* getAsInt */

    /**
     * Returns a composed {@link Supplier} function that passes the output
     * of this function as input to the {@code after} function then returns
     * its result.
     *
     * Note that when this function returns -1 that is what it passes to
     * {@code after}, so the {@code after} function needs to be able to
     * handle that properly.
     *
     * <p>
     *
     * If evaluation of either function throws an exception, it is relayed
     * to the caller of the composed function.
     *
     * @param <V> The type or output of the {@code after} function, and of
     *      the composed function.
     *
     * @param after The function to apply after this function is applied.
     *
     * @return A composed {@link Supplier} function that first applies this
     *      function and then applies the {@code after} function.
     *
     * @throws NullPointerException When {@code after} is null.
     *
     ***********************************************************************
     */
    public <V> Supplier<V> andThen(
        IntFunction<? extends V> after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return () -> after.apply(getAsInt());
    } /* andThen */

    /**
     * Returns a composed {@link Supplier} function that passes the output,
     * when it is positive (not negative), of this function as input to the
     * {@code after} function then returns its result.
     *
     * Note that when this function does not return a positive value , the
     * composed function will return {@code null} without calling the
     * 
     * {@code after} function.
     *
     * <p>
     *
     * If evaluation of either function throws an exception, it is relayed
     * to the caller of the composed function.
     *
     * @param <V> The type or output of the {@code after} function, and of
     *      the composed function.
     *
     * @param after The function to apply after this function is applied.
     *
     * @return A composed {@link Supplier} function that first applies this
     *      function and then applies the {@code after} function.
     *
     * @throws NullPointerException When {@code after} is null.
     *
     ***********************************************************************
     */
    public <V> Supplier<V> andThenWhenPositive(
        IntFunction<? extends V> after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return () -> {
            V result = null;
            int val = getAsInt();
            if (0 <= val)
            {
                result = after.apply(val);
            }
            return result;
        };
    } /* andThenWhenPositive */
}
