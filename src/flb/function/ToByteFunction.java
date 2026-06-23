/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260117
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
 * Represents a function that accepts an Object-type argument and
 * produces a primitive byte value result.
 *
 * This is the primitive byte-returning primitive specialization for
 * 
 * {@link java.util.function.Function}.  
 *
 * <p>
 *
 * This is a {@link FunctionalInterface} whose functional method is 
 * {@link #applyAsByte}.
 *
 * @param <T> The type of the input to the function.
 *
 * @see ByteFunction
 * @see java.util.function.Function
 *
 ***************************************************************************
 */
@FunctionalInterface
public interface ToByteFunction<T>
{
    /**
     * Returns a composed function that first applies this function to its
     * input, and then applies the {@code after} function to the result.
     *
     * If evaluation of either function throws an exception, it is relayed
     * to the caller of the composed function.
     *
     * @param <V> The type of output of the {@code after} function, and of
     *      the composed function.
     *
     * @param after The function to apply after this function is applied.
     *
     * @return A composed function that first applies this function and then
     *      applies the {@code after} function.
     *
     * @throws NullPointerException When {@code after} is null.
     *
     * @see #compose
     *
     ***********************************************************************
     */
    public default <V> Function<T,V> andThen(
        ByteFunction<? extends V> after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return (t) -> after.apply(applyAsByte(t));
    } /* andThen */

    /**
     * Applies this function to the given argument.
     *
     * @param value The function argument.
     * @return The function result.
     *
     ***********************************************************************
     */
    public byte applyAsByte(T value);

    /**
     * Returns a composed function that first applies the {@code before}
     * function to its input, and then applies this function to the
     * result.
     *
     * If evaluation of either function throws an exception, it is
     * relayed to the caller of the composed function.
     *
     *
     * @param <V> The type of input to the {@code before} function,
     *      and to the composed function.
     *
     * @param before The function to apply before this function is applied.
     *
     * @return {@link ToByteFunction} that is a composed function that
     *      first applies the {@code before} function and then applies
     *      this function.
     *
     * @throws NullPointerException When {@code before} is null.
     *
     * @see #andThen
     *
     ***********************************************************************
     */
    public default <V> ToByteFunction<V> compose(
        Function<? super V,? extends T> before)
        throws NullPointerException
    {
        Objects.requireNonNull(before, "'before' must not be null");
        return (t) -> applyAsByte(before.apply(t));
    } /* compose */
}
