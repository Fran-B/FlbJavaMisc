/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260607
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

import java.util.function.Predicate;

/**
 * Extension to {@link java.util.Arrays} that provides Array utility methods.
 * <p>
 *
 * This interface contains a number of methods, that operate on an array,
 * that are similar to methods found in 
 *
 * {@link String}, {@link java.util.Collections} or {@link java.util.List}.
 * 
 * The difference between the built-in methods and those
 * provided herein is that the ones provided here are more flexible because
 * they use a {@link FunctionalInterface}  {@link Predicate}
 * 
 * to facilitate their functionality.  See the table below for some
 * comparisons.
 *
 * </p>
 * <table border="1" style="margin-left: 1em;">
 *  <caption>Comparison between Java and local implementations</caption>
 *   <tr>
 *     <th>Herein</th>  
 *     <th>Java</th>  
 *   </tr>
 *   <tr>
 *     <td>
 *       {@link #containsMatch}<br/>
 *       {@link #containsNoMatch}<br/>...
 *     </td>  
 *     <td>
 *       {@link String#contains}<br/>
 *       or {@link java.util.Collection#contains}, etc.
 *     </td>
 *   </tr>
 *   <tr>
 *     <td>
 *       {@link #indexOf}
 *     </td>  
 *     <td>
 *       {@link String#indexOf}
 *       {@link java.util.List#indexOf}
 *     </td>  
 *   </tr>
 *   <tr>
 *     <td>
 *       {@link #lastIndexOf}
 *     </td>  
 *     <td>
 *       {@link String#lastIndexOf}
 *       {@link java.util.List#lastIndexOf}
 *     </td>  
 *   </tr>
 *
 * </table>
 *
 *
 ***************************************************************************
 */
public interface ArraysExt
{
    /**
     * Determines if a given array contains a matching item as defined by a
     * given {@link Predicate} function.  This will return true if the given
     * "{@link Predicate} test" returns true for an item in the array.
     *
     * <p>
     *
     * For example, one could determine if an array of integers can be
     * safely converted into a list of bytes by using a predicate that
     * returns true when the byte value of an item is different than the
     * integer value.  That predicate would look something like:
     *
     * </p>
     * 
     * <pre>{@code
     *     Predicate<Integer> isByteSized = i -> ((int)(i.byteValue()) != i.intValue());
     * }</pre>
     *
     * @param <T> Type of members in the array.
     *
     * @param a Array to be searched.
     * @param p {@link Predicate} that returns true for matching items.
     *
     * @return True if the given "{@link Predicate} test" returns true for
     *     an item in the array; false otherwise.
     *
     * @throws NullPointerException when either a or p is null.
     *
     * @see containsNoMatch
     * @see firstMatch
     * @see indexOf
     *
     ***********************************************************************
     */
    @SafeVarargs
    public static <T> boolean containsMatch(Predicate<T> p, T... a)
        throws NullPointerException
    {
        boolean result = false;

        for (T v : a)
        {
            if (p.test(v))
            {
                result = true;
                break;
            }
        }
        return result;

    } /* containsMatch */

    /*
     * List = ABCDE
     * p = i -> (i == 'D')
     *
     * containsMatch(p) = true at 3
     * containsMatch(!p) = true at 0
     * containsNoMatch(p) = false at 3
     */
    /**
     * Determines if a given array does not contain a matching item
     * as defined by a given {@link Predicate} function.  This will return
     * false if the given "{@link Predicate} test" returns true for an item
     * in the array.
     *
     * <p>
     *
     * Although this is effectively !{@link #containsMatch}, that expression
     * would need to test every item in the collection in order to return
     * false before the result can be inverted.  This method can be faster
     * because it returns false as soon as p.test() returns true.
     *
     * </p>
     *
     * @param <T> Type of members in the array.
     *
     * @param p {@link Predicate} that returns true for matching items.
     *
     * @param a Array to be searched.
     *
     * @return True if the given "{@link Predicate} test" returns true for
     *     an item in the array; false otherwise.
     *
     * @throws NullPointerException when either a or p is null.
     *
     * @see containsMatch
     *
     ***********************************************************************
     */
    @SafeVarargs
    public static <T> boolean containsNoMatch(Predicate<T> p, T... a)
        throws NullPointerException
    {
        boolean result = true;

        for (T v : a)
        {
            if (p.test(v))
            {
                result = false;
                break;
            }
        }
        return result;

    } /* containsNoMatch */

    /**
     * Obtains the first "matching" item in a given array as defined
     * by a given {@link Predicate} function.
     * 
     * This will iterate through the items in the array and return the
     * first one that the given "{@link Predicate} test" returns true for.
     * It will return null when the {@link Predicate} returns false for all
     * items.
     *
     * @param <T> Type of members in the array.
     *
     * @param p {@link Predicate} that returns true for matching items.
     * @param a Array to be searched.
     *
     * @return The first item in the array that the given
     *     {@link Predicate#test} returns true for; null when it returns
     *     false for all.
     *
     * @throws NullPointerException when either a or p is null.
     *
     * @see indexOf
     *
     ***********************************************************************
     */
    @SafeVarargs
    public static <T> T firstMatch(Predicate<T> p, T... a)
        throws NullPointerException
    {
        T result = null;
        int i = indexOf(0, p, a);

        if (0 <= i)
        {
            result = a[i];
        }
        return result;

    } /* firstMatch */

    /**
     * Finds the index of the first list-item that the given
     * "{@link Predicate} test" returns true for.
     *
     * This will iterate forward, starting at startIndex, passing each
     * "next" item to the given {@link Predicate} until it returns true.
     *
     * @param <T> Type of members in the array.
     *
     * @param startIndex Index of the first item to check.
     *      Use zero to start at the first item.
     * @param p {@link Predicate} that returns true for matching items.
     * @param a Array to be searched.
     *
     * @return The index of the first list-item that the given
     *      "{@link Predicate} test" returns true for;
     *      -1 when no items match.
     *
     * @throws NullPointerException when either source or p is null.
     *
     * @throws IndexOutOfBoundsException When the startIndex is out of range
     *      (startIndex &lt; 0 || startIndex &gt;= a.length())
     *
     * @see firstMatch
     *
     ***********************************************************************
     */
    @SafeVarargs
     public static <T> int indexOf(
         int startIndex, Predicate<T> p, T... a)
         throws NullPointerException, IndexOutOfBoundsException
    {
        int result = -1;

        for (int i = 0; i < a.length; ++i)
        {
            if (p.test(a[i]))
            {
                result = i;
                break;
            }
        }
        return result;

    } /* indexOf */

    /**
     * Finds the index of the last list-item that the given
     * "{@link Predicate} test" returns true for.
     * <p>
     *
     * This will iterate backward, starting at startIndex, passing each
     * "previous" item to the given {@link Predicate} until it returns true.
     *
     * </p><p>
     *
     * This will modify {@code startIndex} when it is greater than or equal
     * to the length of array {@code a}.
     * 
     * Therefore, {@link Integer#MAX_VALUE} can be used when the length is
     * not easily detetmined.
     *
     * </p>
     *
     * @param <T> Type of members in the array.
     *
     * @param startIndex Index of the first item to check;
     *      {@code (length - 1)} or greater to start with the last item.
     *
     * @param p {@link Predicate} that returns true for matching items.
     * @param a Array to be searched.
     *
     * @return The index of the last item that the given
     *      "{@link Predicate} test" returns true for;
     *      -1 when no items match.
     *
     * @throws NullPointerException when either {@code a} or {@code p} is
     *      null.
     *
     * @throws IndexOutOfBoundsException When the startIndex is out of range
     *      {@code (startIndex &lt; 0)}
     *
     * @see indexOf
     *
     ***********************************************************************
     */
    @SafeVarargs
    public static <T> int lastIndexOf(
        int startIndex, Predicate<T> p, T... a)
        throws NullPointerException
    {
        int result = -1;
        int firstIndex =
            (a.length <= startIndex) ? (a.length - 1) : startIndex;

        for (int i = firstIndex; i >= 0; --i)
        {
            if (p.test(a[i]))
            {
                result = i;
                break;
            }
        }
        return result;

    } /* lastIndexOf */
}
