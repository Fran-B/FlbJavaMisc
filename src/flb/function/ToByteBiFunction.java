/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260121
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

import java.util.Objects;

/**
 * Represents a function that accepts two arguments and produces a
 * byte-valued result.
 * 
 * This is the byte-producing primitive specialization for 
 *
 * {@link java.util.function.BiFunction}.
 *
 * <p>
 *
 * This is a {@link FunctionalInterface} whose functional method is 
 * {@link #applyAsByte}.
 *
 * @param <T> The type of the first argument to the function.
 * @param <U> The type of the second argument to the function.
 *
 *
 * @see java.util.function.BiFunction
 * @see ToByteFunction
 *
 ***************************************************************************
 */
@FunctionalInterface
public interface ToByteBiFunction<T, U>
{
    /**
     * Returns a composed {@link ToByteBiFunction} that first applies this
     * operator to its inputs, and then applies the {@code after} operator
     * to the result.
     * 
     * If evaluation of either operator throws an exception, it is relayed
     * to the caller of the composed operator.
     *
     * @param after The {@link ByteUnaryOperator} to apply after this
     *      operator is applied.
     *
     * @return A composed {@link ToByteBiFunction} that first applies this
     *      operator and then applies the {@code after} operator.
     *
     * @throws NullPointerException When {@code after} is null.
     *
     ***********************************************************************
     */
    public default ToByteBiFunction<T,U> andThen(ByteUnaryOperator after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return (t,u) -> after.applyAsByte(applyAsByte(t,u));
    } /* andThen */

    /**
     * Applies this function to the given arguments.
     *
     * @param t The first function argument.
     * @param u The second function argument.
     * @return The function result.
     *
     ***********************************************************************
     */
    public byte applyAsByte(T t, U u);
}
