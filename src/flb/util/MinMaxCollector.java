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
 * Collector for Min/Max information.
 *
 * This class is useful when iterating through a list of items looking
 * for a minimum and/or maximum value.
 * <p>
 *
 * Using this class is a simple matter of creating an initial value
 * setting the initial-minimum to the likely expected maximum, and
 * initial-maximum to the likely expected minimum.
 *
 * </p><p>
 *
 * Then either iterate through the collection calling {@link #consider(T)}
 * for each value as it is being processed during iteration, or simple
 * calling {@link #considerAll(Collection)} for the collection to have this
 * instance perform the iteration for you.
 *
 * </p>
 *
 * @param <T> Type of Comparable value to "Collect".
 *
 ***************************************************************************
 */
public class MinMaxCollector<T extends Comparable<T>>
{
    private T mMin;
    private T mMax;

    /**
     * Constructor for class MinMaxCollector
     * <p>
     * Initializes with given initial values.  When T is a numeric value,
     * then that type's minimum and maximum values can be passed to this
     * constructor such that the initMin=TypeMax, and initMax=TypeMin.
     * </p><p>
     * Alternatively, both can be initially set to null.
     * </p>
     *
     * @param initMin Initial Minimum value.
     * @param initMax Initial Maximum value.
     *
     ***********************************************************************
     */
    public MinMaxCollector(T initMin, T initMax)
    {
        mMin = initMin;
        mMax = initMax;

    } /* MinMaxCollector */

    /**
     * Gets the current Minimum value.
     *
     * @return The current Minimum value.
     *
     ***********************************************************************
     */
    public T getMin()
    {
        return mMin;
    }

    /**
     * Gets the current Maximum value.
     *
     * @return The current Maximum value.
     *
     ***********************************************************************
     */
    public T getMax()
    {
        return mMax;
    }

    /**
     * Considers a given value as potential replacement for the current
     * Minimum and Maximum values and updates them as necessary.
     *
     * @param val Value to consider as new minimum or maximum.
     *
     ***********************************************************************
     */
    public void consider(T val)
    {
        if (null == mMin){
            mMin = val;
        }
        else if (0 < mMin.compareTo(val)){
            mMin = val;
        }
        if (null == mMax){
            mMax = val;
        }
        else if (0 > mMax.compareTo(val)){
            mMax = val;
        }
    }

    /**
     * Considers the current minimum and maximum values of another
     * instance as potential replacement for the current Minimum and
     * Maximum values and updates them as necessary.
     *
     * @param other MinMaxCollector whose values should be considered
     *      as potential bounds for this instance.
     *
     ***********************************************************************
     */
    public void consider(MinMaxCollector<T> other)
    {
        this.consider(other.mMin);
        this.consider(other.mMax);
    }

    /**
     * Updates current Minimum and Maximum values using a Collection's content
     *
     * @param values Collection of values to be considered.
     *
     * @param <V> Child-type of T to be "considered".
     *
     ***********************************************************************
     */
    public <V extends T> void considerAll(Collection<V> values)
    {
        for (T thisVal : values) {
            this.consider(thisVal);
        }
    }

    /**
     * Creates a string representation for this collector content.
     *
     * The returned string is of the form:
     * <code>(min=getMin().toString(), max=getMax().toString())</code>
     *
     * @return String representation for this collector content.
     *
     ***********************************************************************
     */
    public String toString()
    {
        StringBuilder result = new StringBuilder();

        result.append("(min=");
        result.append(mMin.toString());
        result.append(", max=");
        result.append(mMax.toString());
        result.append(")");

        return result.toString();
    }
} /* end class MinMax */
