/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260115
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

//import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Predicate;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

//import flb.function.ByteFunction;

/**
 * Extension to {@link java.util.Collections} that provides utility methods
 * for {@link Collection} and {@link List} objects.
 *
 * <p>
 *
 * This interface contains a number of methods, that operate on a 
 * {@link Collection} or {@link List},
 * that are similar to methods found in those objects and/or
 *
 * {@link String}.  The difference between the built-in methods and those
 * provided herein is that the ones provided here are more flexible because
 * they use {@link FunctionalInterface}  {@link Predicate}, and/or
 * 
 * {@link Iterator} objects to facilitate their functionality.  See the
 * table below for some comparisons.
 *
 * </p>
 * <table border="1" style="margin-left: 1em;">
 *  <caption>Comparison between Java and local implementations</caption>
 *   <tr>
 *     <th>Java</th>  
 *     <th>Herein</th>  
 *   </tr>
 *   <tr>
 *     <td>
 *       {@link Collection#addAll}<br/>
 *       or {@link List#addAll(Collection)}, etc.
 *     </td>  
 *     <td>
 *       {@link #addAllTo}
 *     </td>  
 *   </tr>
 *   <tr>
 *     <td>
 *       {@link Collection#contains}<br/>
 *       or {@link List#contains}, etc.
 *     </td>  
 *     <td>
 *       {@link #containsMatch}<br/>
 *       {@link #containsNoMatch}<br/>...
 *     </td>  
 *   </tr>
 *   <tr>
 *     <td>
 *       {@link List#indexOf}
 *     </td>  
 *     <td>
 *       {@link #indexOf}
 *     </td>  
 *   </tr>
 *   <tr>
 *     <td>
 *       {@link List#lastIndexOf}
 *     </td>  
 *     <td>
 *       {@link #lastIndexOf}
 *     </td>  
 *   </tr>
 *
 * </table>
 ***************************************************************************
 */
public interface CollectionsExt
{
    /**
     * Appends all of the elements returned by the specified 
     *
     * {@link Iterator} to specified collection using its 
     * {@link Collection#add} method.
     *
     * <p>
     *
     * If execution of the {@link Collection#add} method throws an
     * exception, it will be relayed to the caller.  See
     *
     * {@link Collection#add}, or its replacement in the specific
     * {@link Collection} implementation being used, for the list of possible
     * exceptions and the reasons for them.
     * 
     *
     * </p>
     *
     * @param <E> Type of object the {@code dest} collection contains and
     *      {@link Iterator} {@code it} returns.
     *
     * @param dest {@link Collection} that items should be added to.
     * @param it {@link Iterator} that supplies all items to add.
     *
     * @throws NullPointerException when {@code dest} or {@code it} is null.
     *
     ***********************************************************************
     */
    public static <E> void addAllTo(Collection<E> dest, Iterator<E> it)
        throws NullPointerException
    {
        while (it.hasNext())
        {
            dest.add(it.next());
        }
    } /* addAllTo */

    /**
     * Determines if a {@link Collection} contains a matching item as
     * defined by a given {@link Predicate} function.  This will return true
     * if the given "{@link Predicate} test" returns true for an item in the
     * 
     * {@link Collection}.
     *
     * <p>
     *
     * For example, one could determine if a collection of integers can be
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
     * @param <T> Type of members in the {@link Collection}.
     *
     * @param c {@link Collection} to be searched.
     * @param p {@link Predicate} that returns true for matching items.
     *
     * @return True if the given "{@link Predicate} test" returns true for
     *     an item in the {@link Collection}; false otherwise.
     *
     * @throws NullPointerException when either c or p is null.
     *
     * @see containsNoMatch
     * @see firstMatch
     * @see nextMatch
     *
     ***********************************************************************
     */
    public static <T> boolean containsMatch(Collection<T> c, Predicate<T> p)
        throws NullPointerException
    {
        boolean result = false;

        for (T v : c)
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
     * Determines if a {@link Collection} does not contain a matching item
     * as defined by a given {@link Predicate} function.  This will return
     * false if the given "{@link Predicate} test" returns true for an item
     * in the
     * 
     * {@link Collection}.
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
     * @param <T> Type of members in the {@link Collection}.
     *
     * @param c {@link Collection} to be searched.
     * @param p {@link Predicate} that returns true for matching items.
     *
     * @return True if the given "{@link Predicate} test" returns true for
     *     an item in the {@link Collection}; false otherwise.
     *
     * @throws NullPointerException when either c or p is null.
     *
     * @see containsMatch
     *
     ***********************************************************************
     */
    public static <T> boolean containsNoMatch(Collection<T> c, Predicate<T> p)
        throws NullPointerException
    {
        boolean result = true;

        for (T v : c)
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
     * Obtains the first "matching" item in a {@link Collection} as defined
     * by a given {@link Predicate} function.
     * 
     * This will iterate through the items in the collection and return the
     * first one that the given "{@link Predicate} test" returns true for.
     * It will return null when the {@link Predicate} returns false for all
     * items.
     *
     * @param <T> Type of members in the {@link Collection}.
     *
     * @param c {@link Collection} to be searched.
     * @param p {@link Predicate} that returns true for matching items.
     *
     * @return The first item in the {@link Collection} that the given
     *     {@link Predicate#test} returns true for; null when it returns
     *     false for all.
     *
     * @throws NullPointerException when either c or p is null.
     *
     * @see nextMatch
     *
     ***********************************************************************
     */
    public static <T> T firstMatch(Collection<T> c, Predicate<T> p)
        throws NullPointerException
    {
        /*
        T result = null;

        for (T v : c)
        {
            if (p.test(v))
            {
                result = v;
                break;
            }
        }
        return result;
        */
        return nextMatch(c.iterator(), p);
    } /* firstMatch */

    /**
     * Obtains the next "matching" item from an {@link Iterator} as defined
     * by a given {@link Predicate} function.
     *
     * This will iterate while it.hasNext() passing each it.next() to the
     * given {@link Predicate#test} until it returns true.  This will
     * return null when {@link Predicate#test} returns false for all
     * remaining "next" items.
     *
     * <p>
     *
     * An example of how this method might be used would be a need to move
     * all items in a list that can be identified by a {@link Predicate},
     * from one list to another.  Given the creation of such a
     * "matchPredicate", the logic could look something like.
     *
     * </p>
     * <pre>{@code    List<T> matches = new LinkedList<>();
     *   Iterator<T> it = inputList.iterator();
     *   while (it.hasNext())
     *   {
     *       T item = nextMatch(it, matchPredicate);
     *       if (null != item)
     *       {
     *           matches.add(item);
     *       }
     *   }}</pre>
     *
     * @param <T> Type of members returned by the {@link Iterator}.
     *
     * @param it {@link Iterator} whose remaining values are to be searched.
     * @param p {@link Predicate} that returns true for matching items.
     *
     * @return The first {@link Iterator#next} "item" that the given
     *     {@link Predicate#test} returns true for; null when it returns
     *     false for all.
     *
     * @throws NullPointerException when either c or p is null.
     *
     * @see firstMatch
     *
     ***********************************************************************
     */
    public static <T> T nextMatch(Iterator<T> it, Predicate<T> p)
        throws NullPointerException
    {
        T result = null;

        while ((null == result) && it.hasNext())
        {
            T v = it.next();
            if (p.test(v))
            {
                result = v;
                break;
            }
        }
        return result;

    } /* nextMatch */

    /**
     * Finds the index of the first list-item that the given
     * "{@link Predicate} test" returns true for.
     *
     * This will iterate forward, starting at startIndex, passing each
     * "next" item to the given {@link Predicate} until it returns true.
     *
     * @param <T> Type of members in the {@link List}.
     *
     * @param source {@link List} to be searched.
     * @param startIndex Index of the first item to check.
     *      Use zero to start at the first item.
     * @param p {@link Predicate} that returns true for matching items.
     *
     * @return The index of the first list-item that the given
     *      "{@link Predicate} test" returns true for;
     *      -1 when no items match.
     *
     * @throws NullPointerException when either source or p is null.
     *
     * @throws IndexOutOfBoundsException When the startIndex is out of range
     *      (startIndex &lt; 0 || startIndex &gt; source.size())
     *
     * @see ListIterator
     *
     ***********************************************************************
     */
     public static <T> int indexOf(
        List<T> source, int startIndex, Predicate<T> p)
         throws NullPointerException, IndexOutOfBoundsException
    {
        int result = -1;
        ListIterator<T> it = source.listIterator(startIndex);

        while (it.hasNext())
        {
            T v = it.next();
            if (p.test(v))
            {
                result = it.nextIndex() - 1;
                break;
            }
        }
        return result;

    } /* indexOf */

    /**
     * Finds the index of the last list-item that the given
     * "{@link Predicate} test" returns true for.
     *
     * This will iterate backward, starting at startIndex, passing each
     * "previous" item to the given {@link Predicate} until it returns true.
     *
     * @param <T> Type of members in the {@link List}.
     *
     * @param source {@link List} to be searched.
     * @param startIndex Index after the first item to check.
     *      Use source.size() to start at the last item.
     * @param p {@link Predicate} that returns true for matching items.
     *
     * @return The index of the last list-item that the given
     *      "{@link Predicate} test" returns true for;
     *      -1 when no items match.
     *
     * @throws NullPointerException when either source or p is null.
     *
     * @throws IndexOutOfBoundsException When the startIndex is out of range
     *      (startIndex &lt; 0 || startIndex &gt; source.size())
     *
     * @see ListIterator
     *
     ***********************************************************************
     */
    public static <T> int lastIndexOf(
        List<T> source, int startIndex, Predicate<T> p)
        throws NullPointerException
    {
        int result = -1;
        int index = 0;
        ListIterator<T> it = source.listIterator(startIndex);

        while (it.hasPrevious())
        {
            T v = it.previous();
            if (p.test(v))
            {
                result = it.previousIndex() + 1;
                break;
            }
        }
        return result;

    } /* lastIndexOf */

    /* *
     * template
     *
     ***********************************************************************
     * /
    public static # ~()
    {
        # result = new #();

        throw new RuntimeException("Not yet implemented.");

        return result;
    } /* ~ */

}
