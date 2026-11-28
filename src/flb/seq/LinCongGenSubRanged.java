/**
 * Copyright (C) 2024 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20240430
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

/**
 * Implements a general Linear Congruential Generator (LCG) with a
 * sub-range applied.
 *
 * <p>
 *
 * This implementation for SequenceBoundable uses the implementation
 * from the LinearCongruentialGen and therefore will iterate over the
 * Super-Range number of values, not the sub-range. This means that
 * sub-ranged values will repeat before the bounded-range completes.
 *
 * </p><p>
 *
 * It is difficult to specify an LCG that will return all values in
 * the range.  When one is defined, the sequence becomes fixed.  There
 * is also the problem that the generated sequence will contain a
 * number of sequential values within the sequence.
 *
 * </p><p>
 *
 * It is thought that if such an LCG were defined for a range larger
 * than the desired range, then the overall generated sequence would
 * continue beyond just the numbers in the sequence.
 *
 * </p><p>
 *
 * For example, with X0 = <code>3</code>:
 *
 * </p>
 * <ul>
 *   <li>
 *     LCG(P1 = <code>17</code>, P2 = <code>7</code>, Range = <code>16</code>):
 *     <ul>
 *       <li>
 *         Produces sequence: <code>10, 1, 8, 15, 6, 13, 4, 11, 2, 9, 0, 7, 14, 5, 12, 3</code>
 *       </li>
 *       <li>
 *         With Sub-range <code>4</code>: <code>2, 1, 0, 3, 2, 1, 0, 3, 2, 1, 0, 3, 2, 1, 0, 3</code>
 *       </li>
 *       <li>
 *         So just a repeating sequence of <code>3, 2, 1, 0</code>
 *       </li>
 *     </ul>
 *   </li>
 *   <li>
 *     LCG(P1 = <code>19</code>, P2 = <code>7</code>, Range = <code>16</code>):
 *     <ul>
 *       <li>
 *         Produces sequence: <code>0, 7,12,11, 8,15, 4, 3, 0, 7,12,11, 8, 15, 4, 3</code>
 *       </li>
 *       <li>
 *         Repeats a sequence of <code>8</code> so that is not useful.
 *       </li>
 *     </ul>
 *   </li>
 *   <li>
 *     LCG(P1 = <code>29</code>, P2 = <code>7</code>, Range = <code>16</code>):
 *     <ul>
 *       <li>
 *         Produces sequence: <code>14, 13, 0, 7, 2, 1, 4, 11, 6, 5, 8, 15, 10, 9, 12, 3</code>
 *       </li>
 *       <li>
 *         With Sub-range <code>4</code>: <code>2, 1, 0, 3, 2, 1, 0, 3, 2, 1, 0, 3, 2, 1, 0, 3</code>
 *       </li>
 *       <li>
 *         So just a repeating sequence of <code>3, 2, 1, 0</code> again
 *       </li>
 *     </ul>
 *   </li>
 * </ul>
 *
 * <p>
 *
 * Clearly that does not look very useful since the subrange works out to
 * repeat the same sequence.  However, that is likely because
 * <code>(range % 4) = 0</code>
 *
 * </p><p>
 *
 * Trying again:
 *
 * </p>
 * <ul>
 *   <li>
 *     LCG(P1=<code>31</code>, P2=<code>7</code>, Range=<code>15</code>):
 *     <ul>
 *       <li>
 *         Produces sequence: <code>10, 2, 9, 1, 8, 0, 7, 14, 6, 13, 5, 12, 4, 11, 3</code>
 *       </li>
 *       <li>
 *         With Sub-range <code>4</code>: <code>2, 2, 1, 1, 2, 0, 3, 2, 2, 1, 1, 0, 1, 3, 3</code>
 *       </li>
 *       <li>
 *         There is alot of repeat here, but an interesting sequence.
 *         However, eliminating duplicates brings us back to <code>3, 2, 1, 0</code> again.
 *       </li>
 *     </ul>
 *   </li>
 *   <li>
 *     LCG(P1=<code>103</code>, P2=<code>7</code>, Range=<code>17</code>):
 *     <ul>
 *       <li>
 *         Produces sequence: <code>10, 0, 7, 14, 4, 11, 1, 8, 15, 5, 12, 2, 9, 16, 6, 13, 3</code>
 *       </li>
 *       <li>
 *         With Sub-range 4: <code>2, 0, 3, 2, 1, 3, 1, 0, 3, 1, 0, 2, 1, 0, 2, 1, 3</code>
 *       </li>
 *       <li>
 *         This is a slightly more interesting sequence.
 *       </li>
 *     </ul>
 *   </li>
 * </ul>
 * <p>
 *
 * All that means is that there is a need to choose parameters carefully.
 *
 * </p><p>
 *
 * One must also consider the effect of an offset when specifying the
 * generator for this to use.  Keep in mind that the sub-range will be
 * applied to the result after the offset is applied there.  This object
 * does not accept an offset for that generator, but it does allow for an
 * offset to be applied to the values generated by this object.
 *
 * </p>
 ***************************************************************************
 */
public class LinCongGenSubRanged implements SequenceBoundable<Integer>
{
    private final int mSubRange;
    private final int mOffset;
    private final LinearCongruentialGen mLCG;

    /**
     * Minimal constructor for class LinCongGenSubRanged
     *
     * @param lcg LinearCongruentialGen to base sequence on.
     * @param subRange Sub-range to apply to the LCG.
     *
     ***********************************************************************
     */
    public LinCongGenSubRanged(LinearCongruentialGen lcg, int subRange)
    {
        this(lcg, subRange, 0);

    } /* LinCongGenSubRanged */

    /**
     * Simple constructor for class LinCongGenSubRanged
     *
     * @param lcg LinearCongruentialGen to base sequence on.
     * @param subRange Sub-range to apply to the LCG.
     * @param offset Offset for {@link #next} to add to sub-ranged value.
     *
     ***********************************************************************
     */
    public LinCongGenSubRanged(
        LinearCongruentialGen lcg, int subRange, int offset)
    {
        mSubRange = subRange;
        mOffset = offset;
        mLCG = lcg.clone();

    } /* LinCongGenSubRanged */

    /**
     * Parameterized constructor for class LinCongGenSubRanged without offset.
     *
     * @param p1 First LCG equation parameter.
     * @param p2 Second LCG equation parameter.
     * @param rng LCG Range parameter used in the equation.
     * @param x0 Initial LCG value to use for X in the equation.
     * @param subRange Subrange to apply to each LCG result when nextVal()
     *      is called.
     *
     ***********************************************************************
     */
    public LinCongGenSubRanged(
        int p1, int p2, int rng, int x0, int subRange)
    {
        this(p1, p2, rng, x0, subRange, 0);

    } /* LinCongGenSubRanged */

    /**
     * Full parameter constructor for class LinCongGenSubRanged
     *
     * @param p1 First LCG equation parameter.
     * @param p2 Second LCG equation parameter.
     * @param rng LCG Range parameter used in the equation.
     * @param x0 Initial LCG value to use for X in the equation.
     * @param subRange Subrange to apply to each LCG result when nextVal()
     *      is called.
     * @param offset Value added to the LCG sub-ranged result by the
     *      {@link next} method.
     *      This is the only parameter that is allowed to be negative.
     *
     ***********************************************************************
     */
    public LinCongGenSubRanged(
        int p1, int p2, int rng, int x0, int subRange, int offset)
    {
        this(new LinearCongruentialGen(p1, p2, rng, x0), subRange, offset);

    } /* LinCongGenSubRanged */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public Integer next()
    {
        return (mLCG.next() % mSubRange) + mOffset;

    } /* next */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public boolean hasNext()
    {
        return mLCG.hasNext();

    } /* hasNext */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setBoundary()
    {
        mLCG.setBoundary();

    } /* setBoundary */

    /**
     * Gets the "offset" currently being applied.
     *
     * @return The "offset" currently being applied.
     *
     ***********************************************************************
     */
    public int getSubOffset()
    {
        return mOffset;
    }

    /**
     * Gets the range in use by the parent "generator" before the sub-range
     * is applied.
     *
     * @return The range in use by the parent "generator" before the sub-range
     *      is applied.
     *
     ***********************************************************************
     */
    public int getSuperRange()
    {
        return mLCG.getRange();
    } /* getSuperRange */

    /**
     * Gets the range in use by this generator.
     *
     * @return The range in use by this generator.
     *
     ***********************************************************************
     */
    public int getSubRange()
    {
        return mSubRange;
    } /* getSubRange */
}
