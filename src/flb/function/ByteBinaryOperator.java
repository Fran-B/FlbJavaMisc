/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260120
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
 * Represents an operation upon two byte-valued operands and producing a
 * byte-valued result.
 *
 * This is the primitive type specialization of
 * 
 * {@link java.util.function.BinaryOperator} for byte.
 *
 * <p>
 *
 * This is a {@link FunctionalInterface} whose functional method is 
 * {@link #applyAsByte}.
 *
 * @see java.util.function.BinaryOperator
 * @see ByteBiFunction
 * @see ByteUnaryOperator
 *
 ***************************************************************************
 */
@FunctionalInterface
public interface ByteBinaryOperator
{
    /**
     * Returns a composed {@link ByteBinaryOperator} that first applies this
     * operator to its input, and then applies the {@code after} operator to
     * the result.
     * 
     * If evaluation of either operator throws an exception, it is relayed
     * to the caller of the composed operator.
     *
     * @param after The {@link ByteUnaryOperator} to apply after this
     *      operator is applied.
     *
     * @return A composed {@link ByteBinaryOperator} that first applies this
     *      operator and then applies the {@code after} operator.
     *
     * @throws NullPointerException When {@code after} is null.
     *
     ***********************************************************************
     */
    public default ByteBinaryOperator andThen(ByteUnaryOperator after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return (t,u) -> after.applyAsByte(applyAsByte(t,u));
    } /* andThen */

    /**
     * Applies this operator to the given operands.
     *
     * @param left The first input operand.
     * @param right The second input operand.
     * @return The operator result.
     *
     ***********************************************************************
     */
    public byte applyAsByte(byte left, byte right);
}
