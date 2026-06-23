/**
 *
 * Copyright (C) 2024 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20240310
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

/**
 * Object that counts the number of occurances of minimum and maximum
 * values.
 * <p>
 *
 * There is often the need to determine the percentage of values that
 * equal minumum and/or maximum.  Therefore, this object also counts
 * the total number of values considered when determining the counts.
 *
 * </p><p>
 *
 * The task of collecting such counts requires two passes over the
 * entire collection of values to be considered.  The first pass
 * determines the Minimum and Maximum values that exist.  The second
 * pass can then determine the number of times each occurs.
 *
 * </p><p>
 *
 * Therefore, the user must take care to ensure that the overall
 * minimum and maximm values have been determined before starting to
 * increment the counts.
 *
 * </p><p>
 *
 * Usage could be as simple as constructing an instance in a manner
 * similar to {@link MinMaxCollector} and then calling
 * {@link #updateAllFrom(Collection)}.
 *
 * </p><p>
 *
 * Alternatively, when other processing might be needed during iteration,
 * the process might be something like:
 * </p>
 * <ul>
 *   <li>Construct the same as for {@link MinMaxCollector}.</li>
 *   <li>Call {@link #considerAll(Collection)}.</li>
 *   <li>Iterate over the collection calling {@link #incrementCount(T)}
 *       for each member during iteration.</li>
 * </ul>
 *
 * @param <T> Type of Comparable value to "Collect".
 *
 ***************************************************************************
 */
public class MinMaxCountCollector<T extends Comparable<T>>
    extends MinMaxCollector<T>
{
    private int mMinCount = 0;
    private int mMaxCount = 0;
    private int mTotalCount = 0;

    /**
     * Constructor for class MinMaxCountCollector
     * 
     * Initializes current Minimum and Maximum values with the given
     * initial values.
     *
     * @see MinMaxCollector#MinMaxCollector MinMaxCollector constructor for further details.
     *
     * @param initMin Initial Minimum value.
     * @param initMax Initial Maximum value.
     *
     ***********************************************************************
     */
    public MinMaxCountCollector(T initMin, T initMax)
    {
        super(initMin, initMax);

    } /* MinMaxCountCollector */

    /**
     * Constructor for class MinMaxCountCollector using a MinMaxCollector.
     * 
     * Initializes current Minimum and Maximum values with the values
     * from a given MinMaxCollector.
     *
     * @param other MinMaxCollector whose values should be considered
     *      as initial bounds for this instance.
     *
     ***********************************************************************
     */
    public MinMaxCountCollector(MinMaxCollector<T> other)
    {
        super(other.getMin(), other.getMax());

    } /* MinMaxCountCollector */

    /**
     * Gets the current number of minimum values counted.
     *
     * @return The current number of minimum values counted.
     *
     ***********************************************************************
     */
    public int getMinValCount()
    {
        return mMinCount;
    }

    /**
     * Gets the current number of maximum values counted.
     *
     * @return The current number of maximum values counted.
     *
     ***********************************************************************
     */
    public int getMaxValCount()
    {
        return mMaxCount;
    }

    /**
     * Gets the current total number of values considered.
     *
     * @return The current total number of values considered.
     *
     ***********************************************************************
     */
    public int getTotalValCount()
    {
        return mTotalCount;
    }

    /**
     * Compares a given value to the current minimum and maximum
     * values and increments the appropriate count values.
     * 
     * @param val value to check.
     *
     ***********************************************************************
     */
    public void incrementCount(T val)
    {
        ++mTotalCount;

        if (0 == getMin().compareTo(val)) {
            ++mMinCount;
        }
        if (0 == getMax().compareTo(val)) {
            ++mMaxCount;
        }
    } /* incrementCount */

    /**
     * Calls incrementCount() for each member of a given Collection.
     * 
     * @param values Collection of values to increment from.
     *
     * @param <V> Child-type of T in the values Collection.
     *
     ***********************************************************************
     */
    public <V extends T> void incrementFromAll(Collection<V> values)
    {
        for (T thisVal : values) {
            this.incrementCount(thisVal);
        }
    } /* incrementFromAll */

    /**
     * Calls considerAll() then incrementCount() for a given Collection.
     *
     * This is a all-encompassing method available for use when only
     * one collection is being considered.  However, when there is a
     * need to collect from more than one collection, the method
     * considerAll() must first be called for each collection, in
     * order to collect the overall Min/Max values before beginning to
     * increment counts.
     *
     * @param values Collection of values to update from.
     *
     * @param <V> Child-type of T in the values Collection.
     *
     ***********************************************************************
     */
    public <V extends T> void updateAllFrom(Collection<V> values)
    {
        this.considerAll(values);
        this.incrementFromAll(values);
    } /* updateAllFrom */
};

