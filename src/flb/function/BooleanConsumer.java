/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author FLB
 * @since 20260706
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
 * Represents an operation that accepts a single primitive boolean argument
 * and returns no result.
 *
 * This is the primitive type specialization of
 *
 * {@link java.util.function.Consumer}
 *
 * for boolean. Unlike most other functional interfaces, BooleanConsumer is
 * expected to operate via side-effects.
 *
 * <p>
 *
 * This is a {@link FunctionalInterface} whose functional method is
 * {@link #accept}.
 *
 * @see java.util.function.Consumer
 *
 ***************************************************************************
 */
@FunctionalInterface
public interface BooleanConsumer
{
    /**
     * Performs this operation on the given argument.
     *
     * @param value The input argument.
     *
     ***********************************************************************
     */
    public void accept(boolean value);

    /**
     * Returns a composed {@link BooleanConsumer} that performs, in sequence,
     * this operation followed by the {@code after} operation.
     *
     * If performing either operation throws an exception, it is relayed to
     * the caller of the composed operation. If performing this operation
     * throws an exception, the after operation will not be performed.
     *
     * @param after The {@link BooleanConsumer} to apply after this function
     *      is applied.
     *
     * @return A composed {@link BooleanConsumer} that performs in sequence
     *      this operation followed by the {@code after} operation.
     *
     * @throws NullPointerException When {@code after} is null.
     *
     ***********************************************************************
     */
    public default BooleanConsumer andThen(BooleanConsumer after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return (t) ->
            {
                accept(t);
                after.accept(t);
            };
    } /* andThen */

    /**
     * {@link BooleanConsumer} that does nothbing when it is called.
     * This is useful where a BooleanConsumer is required but not needed.
     * Simple usage could be something like:
     *
     * <pre>{@code    myConsumer = java.util.Objects.requireNonNullElse(
     *         providedConsumer, BooleanConsumer.DO_NOTHING);}</pre>
     *
     ***********************************************************************
     */
    public static BooleanConsumer DO_NOTHING = (t)->{};
}
