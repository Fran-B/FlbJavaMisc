/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260412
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

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Class that maintains a count of the number of unique members of a
 * collection.
 *
 * <b>Note</b> that this object maintains a {@link Set} of all objects
 * considered so it does consume memory as items are "considered".
 * Therefore, the concept of "uniqueness" is exactly as that described for
 * the {@link Set}.
 *
 * @param <T> Type of object being "considered" for uniqueness.
 *
 ***************************************************************************
 */
public class UniqueCollector<T>
{
    private final HashSet<T> mItemSet = new HashSet<>();

    /**
     * Default constructor for class UniqueCollector
     *
     * Creates an empty count instance.
     *
     ***********************************************************************
     */
    public UniqueCollector()
    {
        // nothing needed here.
    } /* UniqueCollector */

    /**
     * Constructor for class UniqueCollector that automatically considers all
     * members of a given collection.
     *
     * Creates an empty count instance then calls {@link #considerAll} for
     * for the given {@code items} in order to create the initial count.
     *
     * @param items {@link Collection} of items to consider.
     *
     ***********************************************************************
     */
    public UniqueCollector(Collection<? extends T> items)
    {
        this.considerAll(items);
    } /* UniqueCollector */

    /**
     * Clears all collected items considered for uniqueness.
     *
     ***********************************************************************
     */
    public void clear()
    {
        mItemSet.clear();
    } /* clear */

    /**
     * Considers the uniqueness of a given item and updates this count
     * accordingly.
     *
     * @param item Item whose uniqueness is to be considered.
     *
     * @return True if the item was unique, false if not.
     *
     ***********************************************************************
     */
    public boolean consider(T item)
    {
        //System.out.printf("isU(%s)->%b\n", item.toString(), isUnique(item));
        return mItemSet.add(item);
    } /* consider */

    /**
     * Considers the uniqueness of all members of a given collection.
     *
     * <b>Note</b> that this will return true when the given collection is
     * empty.
     *
     * @param items Collection of items whose uniqueness is to be considered.
     *
     * @return True if all items were unique, false if not.
     *
     ***********************************************************************
     */
    public boolean considerAll(Collection<? extends T> items)
    {
        boolean result = true;

        for (T thisItem : items)
        {
            result &= this.consider(thisItem);
        }
        return result;
    } /* considerAll */

    /**
     * Gets the number of unique items considered up to this point.
     *
     * @return The number of unique items considered up to this point.
     *
     ***********************************************************************
     */
    public int getCount()
    {
        return mItemSet.size();
    } /* getCount */

    /**
     * Gets a {@link Set} of the unique items considered up to this point.
     *
     * <b>Note</b> that the returned set is a different instance than
     * the one maintained by this instance.  Changes to it, or this,
     * will not be reflected in the other.
     *
     * @return A {@link Set} of the unique items considered up to this point.
     *
     ***********************************************************************
     */
    public Set<T> getUniqueItems()
    {
        return new HashSet<>(mItemSet);
    } /* getUniqueSet */

    /**
     * Determines it a given item is unique without updating the set of
     * items considered.
     *
     * @param item Item whose uniqueness is to be checked.
     *
     * @return True if the item is unique, false if not.
     *
     ***********************************************************************
     */
    public boolean isUnique(T item)
    {
        return !mItemSet.contains(item);
    } /* isUnique */
}
