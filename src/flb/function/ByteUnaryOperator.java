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
 * Represents an operation on a single byte-valued operand that produces a
 * byte-valued result.
 *
 * This is the primitive type specialization of
 *
 * {@link java.util.function.UnaryOperator} for byte.
 *
 *
 * <p>
 *
 * This is a {@link FunctionalInterface} whose functional method is
 * {@link #applyAsByte}.
 *
 * </p>
 *
 * @see java.util.function.UnaryOperator
 *
 ***************************************************************************
 */
@FunctionalInterface
public interface ByteUnaryOperator
{
    /**
     * Returns a composed {@link ByteUnaryOperator} that first applies this
     * operator to its input, and then applies the {@code after} operator to
     * the result.
     * 
     * If evaluation of either operator throws an exception, it is relayed
     * to the caller of the composed operator.
     *
     * @param after The {@link ByteUnaryOperator} to apply after this
     *      operator is applied.
     *
     * @return A composed {@link ByteUnaryOperator} that first applies this
     *      operator and then applies the {@code after} operator.
     *
     * @throws NullPointerException When {@code after} is null.
     *
     * @see #compose
     *
     ***********************************************************************
     */
    public default ByteUnaryOperator andThen(ByteUnaryOperator after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return (t) -> after.applyAsByte(applyAsByte(t));
    } /* andThen */

    /**
     * Applies this operator to the given operand.
     *
     * @param operand The oprand.
     * @return The function result.
     *
     ***********************************************************************
     */
    public byte applyAsByte(byte operand);

    /**
     * Returns a composed {@link ByteUnaryOperator} that first applies the
     * {@code before} operator to its input, and then applies this operator
     * to the result.
     *
     * If evaluation of either operator throws an exception, it is relayed
     * to the caller of the composed operator.
     *
     * @param before The {@link ByteUnaryOperator} to apply before this
     *      operator is applied.
     *
     * @return A composed {@link ByteUnaryOperator} that first applies the
     *      {@code before} operator and then applies this operator.
     *
     * @throws NullPointerException When {@code before} is null.
     *
     * @see #andThen
     *
     ***********************************************************************
     */
    public default ByteUnaryOperator compose(ByteUnaryOperator before)
        throws NullPointerException
    {
        Objects.requireNonNull(before, "'before' must not be null");
        return (t) -> applyAsByte(before.applyAsByte(t));
    } /* compose */

    /**
     * Returns a {@link ByteUnaryOperator} that always returns its input
     * argument.
     *
     * @return A {@link ByteUnaryOperator} that always returns its input
     *      argument.
     *
     ***********************************************************************
     */
    public static ByteUnaryOperator identity()
    {
        return (t) -> (t);
    } /* identity */
}
