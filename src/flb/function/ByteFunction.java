/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260116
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

import java.util.function.Function;
import java.util.Objects;

/**
 * Represents a function that accepts a primitive byte value argument and
 * produces an Object-type result.
 *
 * This is the primitive byte-consuming primitive specialization for
 * 
 * {@link java.util.function.Function}.  
 *
 * <p>
 *
 * This is a {@link FunctionalInterface} whose functional method is 
 * {@link #apply}.  
 * 
 * Since it takes a primitive value input, it can only implement the
 * 
 * {@link #andThen} default required by the {@link Function} interface.
 * 
 * Some useful type-conversion implementations are:
 *
 * </p>
 * <ul>
 *   <li>ByteFunction&lt;Byte&gt; toByte = b -> Byte.valueOf(b);</li>
 *   <li>
 *    ByteFunction&lt;Integer&gt; toInt =
 *        b -> Integer.valueOf((int)b);
 *   </li>
 *   <li>
 *    ByteFunction&lt;Integer&gt; toUint =
 *        b -> Integer.valueOf(Byte.toUnsignedInt(b));
 *   </li>
 * </ul>
 *
 * @param <R> The type of the result of the function.
 *
 * @see ToByteFunction
 * @see java.util.function.Function
 *
 ***************************************************************************
 */
@FunctionalInterface
public interface ByteFunction<R>
{
    /**
     * Returns a composed function that first applies this function to its
     * input, and then applies the {@code after} function to the result.
     *
     * If evaluation of either function throws an exception, it is relayed
     * to the caller of the composed function.
     *
     * @param <V> The type or output of the {@code after} function, and of
     *      the composed function.
     *
     * @param after The function to apply after this function is applied.
     *
     * @return A composed function that first applies this function and then
     *      applies the {@code after} function.
     *
     * @throws NullPointerException When {@code after} is null.
     *
     ***********************************************************************
     */
    public default <V> ByteFunction<V> andThen(
        Function<? super R,? extends V> after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return (t) -> after.apply(apply(t));
    } /* andThen */

    /**
     * Applies this function to the given argument.
     *
     * @param value The function argument.
     * @return The function result.
     *
     ***********************************************************************
     */
    public R apply(byte value);

    /**
     * Returns a composed function that first applies the {@code before}
     * function to its input, and then applies this function to the
     * result.
     *
     * If evaluation of either function throws an exception, it is relayed
     * to the caller of the composed function.
     *
     * @param <V> The type of input to the before function, and to the
     *      composed function.
     *
     * @param before The function to apply before this function is applied.
     *
     * @return A composed function that first applies the {@code before}
     *      function to its input, and then applies this function to the
     *      result.
     *
     * @throws NullPointerException When {@code before} is null.
     *
     ***********************************************************************
     */
    public default <V> Function<V, R> compose(
        ToByteFunction<? super V> before)
        throws NullPointerException
    {
        Objects.requireNonNull(before, "'before' must not be null");
        return (t) -> apply(before.applyAsByte(t));
    } /* compose */
}

