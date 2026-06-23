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
 * and returns a boolean result.
 *
 * This is the (byte, byte) specialization of
 *
 * {@link java.util.function.BiPredicate}. 
 *
 * <p>
 *
 * This is a {@link FunctionalInterface} whose functional method is 
 * {@link #test}.  
 *
 * @see java.util.function.BiPredicate
 * @see BytePredicate
 *
 ***************************************************************************
 */
@FunctionalInterface
public interface ByteBiPredicate
{
    /**
     * Returns a composed predicate that represents a short-circuiting
     * logical AND of this predicate and another.
     *
     * When evaluating the composed predicate, if this predicate is false,
     * then the other predicate is not evaluated.
     *
     * <p>
     *
     * Any exceptions thrown during evaluation of either predicate are
     * relayed to the caller; if evaluation of this predicate throws an
     * exception, the other predicate will not be evaluated.
     *
     * </p>
     *
     * @param other A predicate that will be logically AND-ed with this
     *      predicate.
     *
     * @return A composed predicate that represents a short-circuiting
     *      logical AND of this predicate and then the {@code other}.
     *
     * @throws NullPointerException When {@code other} is null.
     *
     ***********************************************************************
     */
    public default ByteBiPredicate and(ByteBiPredicate other)
    {
        Objects.requireNonNull(other, "'other' must not be null");
        return (t,u) -> test(t,u) && other.test(t,u);
    } /* and */

    /**
     * Returns a predicate that represents the logical negation of this
     * predicate.
     *
     * @return A predicate that represents the logical negation of this
     *      predicate.
     *
     ***********************************************************************
     */
    public default ByteBiPredicate negate()
    {
        return (t,u) -> !test(t,u);
    } /* negate */

    /**
     * Returns a composed predicate that represents a short-circuiting
     * logical OR of this predicate and another.
     *
     * When evaluating the composed predicate, if this predicate is true,
     * then the other predicate is not evaluated.
     *
     * <p>
     *
     * Any exceptions thrown during evaluation of either predicate are
     * relayed to the caller; if evaluation of this predicate throws an
     * exception, the other predicate will not be evaluated.
     *
     * </p>
     *
     * @param other A predicate that will be logically OR-ed with this
     *      predicate.
     *
     * @return A composed predicate that represents a short-circuiting
     *      logical OR of this predicate followed by the {@code other}.
     *
     * @throws NullPointerException When {@code other} is null.
     *
     ***********************************************************************
     */
    public default ByteBiPredicate or(ByteBiPredicate other)
        throws NullPointerException
    {
        Objects.requireNonNull(other, "'other' must not be null");
        return (t,u) -> test(t,u) || other.test(t,u);
    } /* or */

    /**
     * Evaluates this predicate on the given arguments.
     *
     * @param left The first input argument.
     * @param right The second input argument.
     *
     * @return True if the input arguments match the predicate, otherwise
     *      false.
     *
     ***********************************************************************
     */
    public boolean test(byte left, byte right);
}
