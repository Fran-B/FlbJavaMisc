/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250220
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
 * Defines comparison operations for Comparable objects.
 *
 * The Comparable interface defines a single simple comparison
 * operation that returns an integer value capable of providing a full
 * set of boolean comparison operations. However, checking less or
 * greater than zero can be confusing for some, and that can make code
 * more difficult to read.  This interface provides mor readable
 * operations that are based on the results of the CompareTo()
 * operation.
 *
 * @see ComparableOpsClass ComparableOpsClass for an implementation example.
 *
 * @param <T> Main type for comparison operations.
 *
 ***************************************************************************
 */
public interface ComparableOps<T> extends Comparable<T>
{
    /**
     * Provides an Equals comparison operation.
     *
     * @param other Value placed to the right of the comparison operator.
     * @return True if (this is-equal-to other), false otherwise.
     *
     ***********************************************************************
     */
    public boolean EQ(T other);

    /**
     * Provides a Greater-Than comparison operation.
     *
     * @param other Value placed to the right of the comparison operator.
     * @return True if (this is-greater-than other), false otherwise.
     *
     ***********************************************************************
     */
    public boolean GT(T other);

    /**
     * Provides a Greater-Than-or-Equal-To comparison operation.
     *
     * @param other Value placed to the right of the comparison operator.
     * @return True if (this is-greater-than-or-equal-to other),
     *      false otherwise.
     *
     ***********************************************************************
     */
    public boolean GE(T other);

    /**
     * Defines a Less-Than comparison operation.
     *
     * @param other Value placed to the right of the comparison operator.
     * @return True if (this is-less-than other), false otherwise.
     *
     ***********************************************************************
     */
    public boolean LT(T other);

    /**
     * Defines a Less-Than-or-Equal-To comparison operation.
     *
     * @param other Value placed to the right of the comparison operator.
     * @return True if (this is-less-than-or-equal-to other), false otherwise.
     *
     ***********************************************************************
     */
    public boolean LE(T other);

    /**
     * Implements an Equals comparison.
     *
     * @param left Value placed to the left of the comparison operator.
     * @param right Value placed to the right of the comparison operator.
     * @return True if (left is-equal-to right), false otherwise.
     *
     * @param <T> Type for object to the left of the operator
     * @param <V> Type for object to the right of the operator
     *
     ***********************************************************************
     */
    public static <T extends Comparable<V>, V> boolean EQ(
        T left, V right)
    {
        return (0 == left.compareTo(right));
    } /* EQ */

    /**
     * Implements a Greater-Than comparison.
     *
     * @param left Value placed to the left of the comparison operator.
     * @param right Value placed to the right of the comparison operator.
     * @return True if (left is-greater-than right), false otherwise.
     *
     * @param <T> Type for object to the left of the operator
     * @param <V> Type for object to the right of the operator
     *
     ***********************************************************************
     */
    public static <T extends Comparable<V>, V> boolean GT(
        T left, V right)
    {
        return (0 < left.compareTo(right));
    } /* GT */

    /**
     * Implements a Greater-Than-or-Equal-To comparison.
     *
     * @param left Value placed to the left of the comparison operator.
     * @param right Value placed to the right of the comparison operator.
     * @return True if (left is-greater-than-or-equal-to right),
     *      false otherwise.
     *
     * @param <T> Type for object to the left of the operator
     * @param <V> Type for object to the right of the operator
     *
     ***********************************************************************
     */
    public static <T extends Comparable<V>, V> boolean GE(
        T left, V right)
    {
        return (0 <= left.compareTo(right));
    } /* GE */

    /**
     * Implements a Less-Than comparison.
     *
     * @param left Value placed to the left of the comparison operator.
     * @param right Value placed to the right of the comparison operator.
     * @return True if (left is-less-than right), false otherwise.
     *
     * @param <T> Type for object to the left of the operator
     * @param <V> Type for object to the right of the operator
     *
     ***********************************************************************
     */
    public static <T extends Comparable<V>, V> boolean LT(
        T left, V right)
    {
        return (0 > left.compareTo(right));
    } /* LT */

    /**
     * Implements a Less-Than-or-Equal-To comparison.
     *
     * @param left Value placed to the left of the comparison operator.
     * @param right Value placed to the right of the comparison operator.
     * @return True if (left is-less-than-or-equal-to right), false otherwise.
     *
     * @param <T> Type for object to the left of the operator
     * @param <V> Type for object to the right of the operator
     *
     ***********************************************************************
     */
    public static <T extends Comparable<V>, V> boolean LE(
        T left, V right)
    {
        return (0 >= left.compareTo(right));
    } /* LE */
}
