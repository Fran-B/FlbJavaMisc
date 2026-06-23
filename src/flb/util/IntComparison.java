/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260519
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

/**
 * This is a functional interface that implements a {@link Comparable}
 * function that takes a primitive integer as input and compares it to
 * something.
 *
 * This allows for implementing something that looks like
 * Integer.compareTo(), but does something more complex to determine
 * the result.
 *
 * <p>
 *
 * One use would be to determine if a value falls within some range;
 * such as {@code (5..8)}.  Values less than 5 would return -1, values
 * greater than 8 would return +1 and those "in range" would return
 * zero.  Although that seems simple enough to implement, it would
 * gets more complicated when the "range" needs to be the result of
 * passing the "comparison value" to some function whose result needs
 * to be in some range.
 *
 * </p>
 ***************************************************************************
 */
@FunctionalInterface
public interface IntComparison
{
    /**
     * Compares the specified object for order relative to some
     * arbitrary criteria.
     *
     * @param val The value to compare to the criteria.
     *
     * @return A negative integer, zero, or a positive integer as
     *
     *      {@code val} is considered less than, equal to, or greater than
     *      the target criteria.
     *
     ***********************************************************************
     */
    public int compareTo(int val);

}
