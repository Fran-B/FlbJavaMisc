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
import java.util.function.Consumer;

import java.util.Iterator;
import java.util.List;
import java.util.LinkedList;
import java.util.Objects;

/**
 * {@link Consumer} that uses a {@link List} as its destination.
 *
 * @param <T> Type of value consumed by this {@link Consumer}.
 *
 ***************************************************************************
 */
public class ConsumerIntoList<T> implements Consumer<T>
{
    private final LinkedList<T> mDestList = new LinkedList<>();

    /**
     * Default constructor for class ConsumerIntoList
     *
     * Creates a consumer with an empty list.
     *
     ***********************************************************************
     */
    public ConsumerIntoList()
    {
        // nothing needed here
    } /* ConsumerIntoList */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void accept(T val)
    {
        mDestList.add(val);
    } /* accept */

    /**
     * Returns a composed function that first applies the before function to
     * its input, and then applies this function to the result.
     *
     * <p>
     *
     * If evaluation of either function throws an exception, it is relayed
     * to the caller of the composed function.
     *
     * @param <V> The type of input to the {@code before} function, and to
     *      the composed function.
     *
     * @param before The {@link Function} function to apply before this
     *      function is applied.
     *
     * @return A composed function that first applies the {@code before}
     *      function to its input and then applies this function to the
     *      result.
     *
     * @throws NullPointerException When {@code before} is null.
     *
     ***********************************************************************
     */
    public <V> Consumer<V> compose(Function<? super V, ? extends T> before)
        throws NullPointerException
    {
        Objects.requireNonNull(before, "'before' must not be null");
        return (v) -> accept(before.apply(v));
    } /* compose */

    /**
     * Gets the list where consumed input is collected.
     *
     * @return List where consumed input is collected.
     *
     ***********************************************************************
     */
    public List<T> getList()
    {
        return mDestList;
    } /* getList */

    /**
     * Gets the current size of the list where consumed input is collected.
     *
     * @return Size of the list where consumed input is collected.
     *
     ***********************************************************************
     */
    public int getSize()
    {
        return mDestList.size();
    } /* getSize */
}
