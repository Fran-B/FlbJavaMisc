/**
 *
 * Copyright (C) 2024 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20240809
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
package flb.seq;

/**
 * Implementation for a sequence of integers from first to last with
 *      a defined increment.
 *
 ***************************************************************************
 */
public class IntSequence implements SequenceBoundable<Integer>
{
    /**
     * Constructor for class IntSequence
     *
     * @param first First value returned by the sequence
     * @param last Last value returned by the sequence before starting over.
     * @param inc Amount to increment value between calls of {@link #next}
     *
     ***********************************************************************
     */
    public IntSequence(int first, int last, int inc)
    {
        mFirstVal = first;
        mLastVal = last;
        Integer theInc = inc;

        if (0 == theInc.compareTo(Integer.valueOf(0)))
        {
            throw new RuntimeException(
                "IntSequence increment cannot be zero.");
        }
        if (0 == mFirstVal.compareTo(mLastVal))
        {
            throw new RuntimeException(
                "IntSequence first cannot equal last.");
        }
        if (0 > mFirstVal.compareTo(mLastVal))
        {
            // First .LT. Last: need positive Inc
            if (0 > theInc.compareTo(Integer.valueOf(0)))
            {
                // Have negative Inc; make positive
                theInc = 0 - theInc;
            }
        }
        else
        {
            // not First .LT. Last: need negative Inc
            if (0 < theInc.compareTo(0))
            {
                // Have positive Inc; make negative
                theInc = 0 - theInc;
            }
        }
        mInc = theInc;
        mNextVal = mFirstVal;
        mEndVal = mFirstVal;

    } /* IntSequence */

    private final Integer mFirstVal;
    private final Integer mLastVal;
    private final Integer mInc;
    private Integer mNextVal;
    private Integer mEndVal;
    private boolean mHasNext = true;

    /**
     * Gets the next value in the sequence.
     *
     * Interface method required by Sequence
     *
     * @return Next integer value in the sequence plus the offset.
     *
     ***********************************************************************
     */
    public Integer next()
    {
        Integer result = mNextVal;

        if (0 == mLastVal.compareTo(result))
        {
            mNextVal = mFirstVal;
        }
        else
        {
            mNextVal = Integer.valueOf(mNextVal.intValue() + mInc.intValue());
        }
        if (0 == mEndVal.compareTo(mNextVal))
        {
            mHasNext = false;
        }
        /*
        System.out.println(
            "  IS.n("
            + "F=" + Integer.toString(mFirstVal) + ", "
            + "L=" + Integer.toString(mLastVal) + ", "
            + "I=" + Integer.toString(mInc)
            + ") >= " + Integer.toString(result) + "("
            + "N=" + Integer.toString(mNextVal) + ", "
            + "hN=" + (mHasNext ? "T" : "F")
            + ")"
            );
        //*/
        return result;

    } /* next */

    /**
      * Determines if iteration has completed.
     *
     * Interface method required by Iterator
     *
     * @return True if iteration has not yet reached the set boundary.
     *
     ***********************************************************************
     */
    public boolean hasNext()
    {
        return mHasNext;

    } /* hasNext */

    /**
     * Sets the end-point for iteration.
     *
     * Interface method required by SequenceBoundable
     *
     * Sets the iteration end-point to last returned base value.
     *
     ***********************************************************************
     */
    public void setBoundary()
    {
        mEndVal = mNextVal;

    } /* setBoundary */
}
