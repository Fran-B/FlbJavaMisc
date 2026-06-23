/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260122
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
 * Represents an operation that accepts an object-valued and a byte-valued
 * argument, and returns an object result.
 *
 * This is the (reference, byte) specialization of
 *
 * {@link java.util.function.BiFunction}.
 *
 * <p>
 *
 * This is a {@link FunctionalInterface} whose functional method is
 * {@link #apply}.
 *
 * </p>
 *
 * @param <T> Type of first argument to this function.
 * @param <R> Type of result returned by this function.
 *
 * @see java.util.function.BiFunction
 * @see ByteBiFunction
 * @see ToByteBiFunction
 *
 ***************************************************************************
 */
@FunctionalInterface
public interface ObjByteBiFunction<T, R>
{
    /**
     * Returns a composed {@link ObjByteBiFunction} that performs, in
     * sequence, this operation followed by the {@code after} operation.
     * 
     * If performing either operation throws an exception, it is relayed to
     * the caller of the composed operation. If performing this operation
     * throws an exception, the after operation will not be performed.
     *
     * @param after The {@link Function} to apply after this function
     *      is applied.
     *
     * @param <V> Type of value returned by both {@code after} and the
     *      returned function.
     *
     * @return A composed {@link ObjByteBiFunction} that performs in
     *      sequence this operation followed by the {@code after} operation.
     *
     * @throws NullPointerException When {@code after} is null.
     *
     ***********************************************************************
     */
    public default <V> ObjByteBiFunction<T, V> andThen(
        Function<? super R, ? extends V> after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return (t,u) -> after.apply(apply(t,u));
    } /* andThen */

    /**
     * Applies this function to the given arguments.
     *
     * @param t The first function argument.
     * @param right The second function argument.
     * @return The function result.
     *
     ***********************************************************************
     */
    public R apply(T t, byte right);
}
