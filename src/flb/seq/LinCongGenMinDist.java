/**
 * Copyright (C) 2024 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20240529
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
 ***************************************************************************
 */
package flb.seq;

import java.util.Iterator;
import java.util.LinkedList;

/**
 * Implements a general Linear Congruential Generator with a "minimum
 * distance" enforced.
 *
 * <p>
 *
 * It can be difficult to determine a set of Linear Congruential Generator
 * parameters that do not occasionally produce nearly sequential results.
 * This implementation adds a parameter that represents a "minimum distance"
 * required between sequentially returned values.  It is important that said
 * value not be very large compared to the "range".
 *
 * </p><p>
 *
 * Note that it is entirely possible that the {@link #next} operation will
 * search beyond the end of the set "sequence bound" in order to find the
 * next value that satisfies the "distance" criteria.  Therefore, careful
 * testing may be needed in some situations where this needs to be avoided.
 *
 * </p>
 ***************************************************************************
 */
public class LinCongGenMinDist extends LinearCongruentialGen
{
    private final int mMinDist;
    private final LinkedList<Integer> mDelayedList =
        new LinkedList<Integer>();
    private int mPrevVal;

    /**
     * General parameter constructor for class LinCongGenMinDist
     *
     * @param p1 First equation parameter.
     * @param p2 Second equation parameter.
     * @param rng Range parameter used in the equation.
     * @param x0 Initial value to use for X in the equation.
     * @param minDist Minimum value separation to enforce.
     *
     ***********************************************************************
     */
    public LinCongGenMinDist(
        int p1, int p2, int rng, int x0, int minDist)
    {
        this(p1, p2, rng, x0, 0, minDist);

    } /* LinCongGenMinDist */

    /**
     * Full parameter constructor for class LinCongGenMinDist
     *
     * @param p1 First equation parameter.
     * @param p2 Second equation parameter.
     * @param rng Range parameter used in the equation.
     * @param x0 Initial value to use for X in the equation.
     * @param offset Value added to the LCG result by the {@link next} method.
     *      This is the only parameter that is allowed to be negative.
     * @param minDist Minimum value separation to enforce.
     *
     ***********************************************************************
     */
    public LinCongGenMinDist(
        int p1, int p2, int rng, int x0, int offset, int minDist)
    {
        super(p1, p2, rng, x0, offset);
        mMinDist = minDist % getRange();

        initSetup();

    } /* LinCongGenMinDist */

    /**
     * Constructor for class LinCongGenMinDist copying LinearCongruentialGen
     *
     * @param lcg LinearCongruentialGen to use.
     * @param minDist Minimum value separation to enforce.
     *
     ***********************************************************************
     */
    public LinCongGenMinDist(LinearCongruentialGen lcg, int minDist)
    {
        super(lcg);
        mMinDist = minDist % getRange();

        initSetup();

    } /* LinCongGenMinDist */

    private void initSetup()
    {
        mPrevVal = getSeed();
        if (mMinDist > (getRange() / 2))
        {
            throw new RuntimeException(
                "Min distance more than half LCG range not allowed.");
        }
    } /* initSetup */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public Integer next()
    {
        Integer result = null;
        int zeroDistCnt = 0;

        Iterator<Integer> it = mDelayedList.iterator();
        while (it.hasNext() && (null == result))
        {
            Integer tmp = it.next();
            int dist = Math.abs(mPrevVal - tmp);
            if (mMinDist < dist)
            {
                result = tmp;
                mDelayedList.remove(tmp);
            }
        }
        while (null == result)
        {
            Integer tmp = nextOffsetValue();
            int dist = Math.abs(mPrevVal - tmp);
            if (mMinDist < dist)
            {
                result = tmp;
            }
            else if (0 == dist)
            {
                // ignore repeats, but not too many
                if (2 < ++zeroDistCnt)
                {
                    throw new RuntimeException(
                        "LCG-Min-Dist failed to obtain new value");
                }
            }
            else
            {
                mDelayedList.addLast(tmp);
            }
        }
        mPrevVal = result;

        return result;

    } /* next */

}
