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

import java.util.function.Supplier;
import java.util.Objects;

/**
 * Represents a supplier of byte-valued results.
 *
 * This is the byte-producing primitive specialization of
 *
 * {@link java.util.function.Supplier}.
 *
 * <p>
 *
 * There is no requirement that a distinct result be returned each time the
 * supplier is invoked.
 *
 * </p><p>
 *
 * This is a {@link FunctionalInterface} whose functional method is
 * {@link #getAsByte}.
 *
 * </p>
 *
 * @see java.util.function.Supplier
 *
 ***************************************************************************
 */
@FunctionalInterface
public interface ByteSupplier
{
    /**
     * Returns a composed {@link Supplier} function that first applies
     * this function, and then applies the {@code after}
     * function to the result.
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
    public default <V> Supplier<V> andThen(
        ByteFunction<? extends V> after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return () -> after.apply(getAsByte());
    } /* andThen */

    /**
     * Gets a result.
     *
     * @return A result.
     *
     ***********************************************************************
     */
    public byte getAsByte();
}
