/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260123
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
package flb.util;

import java.util.Iterator;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * {@link Iterator} that is implemented by a pair of coordinated
 * {@link Supplier} functions.
 * <p>
 *
 * The expectation here is to extend this class with member data that
 * provides a "supply source" and a "supply pointer/index".  Then create a
 * {@link Supplier} function that returns the currently indexed value from
 * the "supply" while post-incrementing the index.  Then create a
 * 
 * {@link BooleanSupplier} that checks the index and returns false only when
 * it has reached the end of the supply.  When the "supply" contains
 * primitive values, then a combined {@link Supplier} function could be
 * created like what {@link flb.function.ByteSupplier#andThen} does.
 *
 * </p>
 *
 * @param <E> Type of value returned by this {@link Iterator}.
 *
 ***************************************************************************
 */
public class SupplyIterator<E> implements Iterator<E>
{
    /** {@link Supplier} used by {@link #next} to obtain its return value. */
    protected final Supplier<E> mSupplier;
    /** {@link BooleanSupplier} used by {@link #hasNext} to obtain its result. */
    protected final BooleanSupplier mHasNext;

    /**
     * Constructor for class SupplyIterator
     *
     * @param supplier {@link Supplier} of elements for iteration.
     *
     * @param hasNext {@link BooleanSupplier} that returns true until the
     *      {@code supplier} has been exhausted.
     *
     ***********************************************************************
     */
    public SupplyIterator(Supplier<E> supplier, BooleanSupplier hasNext)
    {
        mSupplier = supplier;
        mHasNext = hasNext;

    } /* SupplyIterator */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public boolean hasNext()
    {
        return mHasNext.getAsBoolean();
    } /* hasNext */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public E next()
    {
        return mSupplier.get();
    } /* next */
}
