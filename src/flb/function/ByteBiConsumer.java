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
 * Represents an operation that accepts a pair of primitive byte arguments
 * and returns no result.
 *
 * This is the (byte, byte) specialization of
 *
 * {@link java.util.function.BiConsumer}. 
 * 
 * Unlike most other functional interfaces, ByteBiConsumer is expected to
 * operate via side-effects.
 *
 * <p>
 *
 * This is a {@link FunctionalInterface} whose functional method is 
 * {@link #accept}.  
 *
 * @see java.util.function.BiConsumer
 * @see ByteConsumer
 *
 ***************************************************************************
 */
@FunctionalInterface
public interface ByteBiConsumer
{
    /**
     * Performs this operation on the given arguments.
     *
     * @param left The first input argument.
     * @param right The second input argument.
     *
     ***********************************************************************
     */
    public void accept(byte left, byte right);

    /**
     * Returns a composed {@link ByteBiConsumer} that performs, in sequence,
     * this operation followed by the after operation.
     * 
     * If performing either operation throws an exception, it is relayed to
     * the caller of the composed operation. If performing this operation
     * throws an exception, the after operation will not be performed.
     *
     * @param after The {@link ByteBiConsumer} to apply after this function
     *      is applied.
     *
     * @return A composed {@link ByteBiConsumer} that performs in sequence
     *      this operation followed by the {@code after} operation.
     *
     * @throws NullPointerException When {@code after} is null.
     *
     ***********************************************************************
     */
    public default ByteBiConsumer andThen(ByteBiConsumer after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return (t,u) ->
            {
                accept(t,u);
                after.accept(t,u);
            };
    } /* andThen */
}
