/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260208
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
import java.util.function.Supplier;

import java.util.Iterator;
import java.util.Objects;

/**
 * {@link Supplier} that uses an {@link Iterator} as its input source.
 *
 * This type of {@link Supplier} returns the value of {@link Iterator#next}
 * until {@link Iterator#hasNext} returns false.  At that point {@code null}
 * is returned.
 *
 * @param <T> Type of results supplied by this {@link Supplier}.
 *
 ***************************************************************************
 */
public class SupplyFromIterator<T> implements Supplier<T>
{
    private final Iterator<T> mIterator;

    /**
     * Constructor for class SupplyFromIterator
     *
     * @param source {@link Iterator} to use at the source of this supply.
     *
     * @throws NullPointerException When {@code source} is {@code null}.
     *
     ***********************************************************************
     */
    public SupplyFromIterator(Iterator<T> source)
        throws NullPointerException
    {
        mIterator =
            Objects.requireNonNull(
                source, "'source' iterator must not be null");
    } /* SupplyFromIterator */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public T get()
    {
        T result = null;

        if (mIterator.hasNext())
        {
            result = mIterator.next();
        }
        return result;
    } /* get */

    /**
     * Returns a composed {@link Supplier} function that passes the output
     * of this function as input to the {@code after} function then returns
     * its result.
     *
     * Note that when this function returns {@code null} that is what it
     * passes to {@code after}, so the {@code after} function needs to be
     * able to handle that.
     *
     * <p>
     *
     * If evaluation of either function throws an exception, it is relayed
     * to the caller of the composed function.
     *
     * @param <V> The type of output of the {@code after} function, and of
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
        Function<? super T, ? extends V> after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return () -> after.apply(get());
    } /* andThen */

    /**
     * Returns a composed {@link Supplier} function that passes the output
     * of this function, when it is not null, as input to the {@code after}
     * function then returns its result.
     *
     * Note that when this function returns {@code null}, the composed
     * function will also return {@code null}.
     *
     * <p>
     *
     * If evaluation of either function throws an exception, it is relayed
     * to the caller of the composed function.
     *
     * @param <V> The type of output of the {@code after} function, and of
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
    public <V> Supplier<V> andThenWhenNotNull(
        Function<? super T, ? extends V> after)
        throws NullPointerException
    {
        Objects.requireNonNull(after, "'after' must not be null");
        return () -> {
            V result = null;
            T val = get();
            if (null != val)
            {
                result = after.apply(val);
            }
            return result;
        };
    } /* andThenWhenNotNull */
}

