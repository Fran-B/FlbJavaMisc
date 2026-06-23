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

import java.util.Objects;

/**
 * Performs a binary search for a minimum value.
 *
 * The concept is to search a range of integers to find the minimum value
 * that satisfies some criteria.
 *
 *
 ***************************************************************************
 */
public class BinarySearchMinimum
{
    private final IntComparison mCompFunc;
    private int mStartMinValue = 0;
    private int mStartMaxValue = Integer.MAX_VALUE;

    /**
     * Constructor for class BinarySearchMinimum creates a "default" search
     * between zero and {@link Integer#MAX_VALUE}.
     *
     * @param compFunc {@link IntComparison} function to use for determining
     *      if a given search value is too-low, in-range, or too-high.
     *
     * @throws NullPointerException If {@code compFunc} is null.
     *
     ***********************************************************************
     */
    public BinarySearchMinimum(IntComparison compFunc)
        throws NullPointerException
    {
        this(compFunc, Integer.MAX_VALUE, 0);
    } /* BinarySearchMinimum */

    /**
     * Constructor for class BinarySearchMinimum creates a "default" search
     * between zero and a specified maximum.
     *
     * @param compFunc {@link IntComparison} function to use for determining
     *      if a given search value is too-low, in-range, or too-high.
     *
     * @param maxVal Value to set as the maximum to consider during a
     *      "default" search.
     *
     * @throws NullPointerException If {@code compFunc} is null.
     *
     * @throws IllegalArgumentException If {@code maxVal} is not greater
     *      than zero.
     *
     ***********************************************************************
     */
    public BinarySearchMinimum(IntComparison compFunc, int maxVal)
        throws NullPointerException, IllegalArgumentException
    {
        this(compFunc, maxVal, 0);
    } /* BinarySearchMinimum */

    /**
     * Constructor for class BinarySearchMinimum creates a "default" search
     * between 
     *
     * @param compFunc {@link IntComparison} function to use for determining
     *      if a given search value is too-low, in-range, or too-high.
     *
     * @param maxVal Value to set as the maximum to consider during a
     *      "default" search.
     *
     * @param minVal Value to set as the minimum to consider during a
     *      "default" search.
     *
     * @throws NullPointerException If {@code compFunc} is null.
     *
     * @throws IllegalArgumentException If {@code maxVal} is not greater
     *      than {@code minVal}.
     *
     ***********************************************************************
     */
    public BinarySearchMinimum(IntComparison compFunc, int maxVal, int minVal)
        throws NullPointerException, IllegalArgumentException
    {
        mCompFunc =
            Objects.requireNonNull(compFunc, "'compFunc' must not be null");
        mStartMaxValue = maxVal;
        mStartMinValue = minVal;
        assertSearchRangeIsValid();
    } /* BinarySearchMinimum */

    /**
     * Sets the maximum value to consider during a "default" search.
     *
     * @param val Value to set as the maximum to consider during a "default"
     *      search.
     *
     * @throws IllegalArgumentException When the given value is not greater
     *      than the current minimum.
     *
     ***********************************************************************
     */
    public void setStartMaximum(int val)
        throws IllegalArgumentException
    {
        assertSearchRangeIsValid(mStartMinValue, val);
        mStartMaxValue = val;
    } /* setStartMaximum */

    /**
     * Sets the minimum value to consider during a "default" search.
     *
     * @param val Value to set as the minimum to consider during a "default"
     *      search.
     *
     * @throws IllegalArgumentException When the given value is not less
     *      than the current maximum.
     *
     ***********************************************************************
     */
    public void setStartMinimum(int val)
        throws IllegalArgumentException
    {
        assertSearchRangeIsValid(val, mStartMaxValue);
        mStartMinValue = val;
    } /* setStartMinimum */

    /**
     * Performs a "default" search between the predefined minimum and
     * maximum values.
     *
     * @return Minimum value found that meets the criteria.
     *
     * @throws AlgorithmFailureException If search fails to find a minimum.
     *
     ***********************************************************************
     */
    public int findMinimum()
        throws AlgorithmFailureException
    {
        return findMinimum(mStartMinValue, mStartMaxValue);
    } /* findMinimum */

    /**
     * Performs a search between a specified set of minimum and maximum
     * values.
     *
     * @param minVal Minimum value to be included in the search.
     * @param maxVal Maximum value to be included in the search.
     *
     * @return Minimum value found that meets the criteria.
     *
     * @throws AlgorithmFailureException If search fails to find a minimum.
     *
     * @throws IllegalArgumentException If {@code maxVal} is not greater
     *      than {@code minVal}.
     *
     ***********************************************************************
     */
    public int findMinimum(int minVal, int maxVal)
        throws AlgorithmFailureException, IllegalArgumentException
    {
        assertSearchRangeIsValid(minVal, maxVal);
        int max = maxVal;
        int min = minVal;
        int prev = min;
        int cur = getNext(min, max);
        boolean notDone = true;

        //System.out.printf("fm(%d, %d)...\n", minVal, maxVal);

        while (notDone)
        {
            int compVal = mCompFunc.compareTo(cur);
            if (0 > compVal)
            {
                min = cur;
                //System.out.printf(" ...min=%d...\n", min);
            }
            /* not needed for minimum ***
            else if (0 == compVal)
            {
                max = cur;
            }
            // *** */
            else
            {
                max = cur;
                //System.out.printf(" ...max=%d...\n", max);
            }
            // check exit conditions
            if ((max - min) > 1)
            {
                int next = getNext(min, max);
                //System.out.printf("  ...next=%d...\n", next);

                if ((next == cur) || (next == prev))
                {
                    //System.out.printf(" fm->Fail; delta=%d...\n", max-min);
                    throw new AlgorithmFailureException(
                        "Convergence logic failure");
                }
                else
                {
                    prev = cur;
                    cur = next;
                }
            }
            else
            {
                if (0 > mCompFunc.compareTo(min))
                {
                    min = max; // min is too small
                }
                else
                {
                    max = min; // min is okay?
                }
                // check potentially new min for uccess
                if (0 == mCompFunc.compareTo(min))
                {
                    notDone = false;
                }
                else
                {
                    //System.out.printf(" fm->Fail; min=%d, max=%d\n", min, max);
                    throw new AlgorithmFailureException(
                        "Convergence failure");
                }
            }
        }
        //System.out.printf(" fm->%d\n", min);
        return min;

    } /* findMinimum */

    private static int getNext(int min, int max)
    {
        /*
         * Normally one would expect to simply use: (min + max) / 2;
         * However, when (min > 0) and (max == MAX_VALUE) the sum overflows
         * to a negative value.
         *
         * The solution is to use long for the sum and convert the result back.
         *
         * Even if both are maximum positive or negative, half the sum will
         * never overflow.
         *
         * Note that (min/2) + (max/2) is one short when both are odd values.
         */
        int result = (int) ( (((long)min) + ((long)max)) / ((long)2) );

        //System.out.printf("   gn(%d, %d)->%d\n", min, max, result);
        return result;
    } /* getNext */

    /*
     ***********************************************************************
     * Range validation assertions
     ***********************************************************************
     */
    private void assertSearchRangeIsValid()
        throws IllegalArgumentException
    {
        assertSearchRangeIsValid(mStartMinValue, mStartMaxValue);

    } /* assertSearchRangeIsValid */

    private static void assertSearchRangeIsValid(int min, int max)
        throws IllegalArgumentException
    {
        if (min >= max)
        {
            throw new IllegalArgumentException(
                "Search range maximum ("
                + Integer.toString(max)
                + ") must be greater than the minumum ("
                + Integer.toString(min)
                + ")");
        }
    } /* assertSearchRangeIsValid */

}
