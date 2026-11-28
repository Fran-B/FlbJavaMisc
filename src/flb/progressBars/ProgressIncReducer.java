/**
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author FLB
 * @since 20260720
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
package flb.progressBars;

import java.util.Objects;

import flb.util.ParamChecks;

/**
 * {@link ProgressIncrementer} that reduces the actual number of progress
 * increments reported.
 *
 * This class is useful where one wishes to take a variable number of
 * potential progress increments and reduce them to a fixed number of
 * increments.
 *
 * <p>
 *
 * Some example uses are:
 *
 * </p>
 * <ul>
 *   <li>
 *     For every file being processed, increment progress N times.  This
 *     allows progress to be incremented for each byte in the file, while
 *     progress is only incremented N times total.
 *   </li>
 *   <li>
 *     For every element in a list, increment progress N times.  This allows
 *     progress to be incremented each time an element is processed, while
 *     progress is only incremented N times total.
 *   </li>
 * </ul>
 * <p>
 *
 * <b>Note</b> that {@link #reset} should be called at the end of each use
 * in order ensure that the correct number of increments occur when N is
 * greater than the number of times {@link #incrementProgress} will be
 * called.
 *
 * </p>
 ***************************************************************************
 */
public class ProgressIncReducer implements ProgressIncrementer
{
    /*
     * Implementation notes:
     *
     * Normal implementation where the size is greater than the desired
     * number of increments is easy enough to handle.  However, there is
     * always the possibility where a large number of increments is
     * requested for file handling, but a tiny file is encountered.  It
     * would be best to increment multiple times on each call in order to
     * smooth out the progress.  However, it does not seem reasonable to do
     * a lot of extra work for such a boundary case.
     *
     * Therefore, the implementation decides to bundle a constant number of
     * increments on ech iteration, and then "catch up" with any missing
     * ones when reset is called.
     *
     * The implementation automatically covers the "error case" where
     * too many progress increments are called for.
     *
     * localProgressMax (size) is number of times this will be incremented
     * maxProgressIncrements (maxCnt) is maximum number of progress increments
     *      to actually report.
     * localProgCnt is number of this has been incremented
     * lastProg is the "progress total" reported so far
     *
     * localProgCnt = 0
     * lastProg = 0
     *
     * increment()
     * {
     *     recCnt = (++localProgCnt * maxCnt) / size
     *
     *     if (lastProg < recCnt)
     *     {
     *         progInc.increaseProgressBy(recCnt - lastProg);
     *         lastProg = recCnt;
     *     }
     * }
     *
     * Tables showing RecCnt progression for various sizes, etc.
     *
     *  maxCnt=3
     *    |    |    recCnt for size
     *  i | rc |  8 |  9 | 10 | 11 | 12 |
     * ---+----+----+----+----+----+----|
     *  0 |  3 |  0 |  0 |  0 |  0 |  0
     *  1 |  6 |  0 |  0 |  0 |  0 |  0
     *  2 |  9 |  1 |  1 |  0 |  0 |  0
     *  3 | 12 |  1 |  1 |  1 |  1 |  1
     *  4 | 15 |  1 |  1 |  1 |  1 |  1
     *  5 | 18 |  2 |  2 |  1 |  1 |  1
     *  6 | 21 |  2 |  2 |  2 |  1 |  1
     *  7 | 24 |  3 |  2 |  2 |  2 |  2
     *  8 | 27 |  - |  3 |  2 |  2 |  2
     *  9 | 30 |  - |  - |  3 |  2 |  2
     * 10 | 33 |  - |  - |  - |  3 |  2
     * 11 | 36 |  - |  - |  - |  - |  3
     *
     *  maxCnt=8
     *    |    |    recCnt for size
     *  i | rc | 12 | 11 | 10 | 9 | 8 | 7 | 6 | 5 | 4 | 3 | 2 | 1 |
     * ---+----+----+----+----+---+---+---+---+---+---+---+---+---|
     *  0 |  8 |  0 |  0 |  0 | 0 | 1 | 1 | 1 | 1 | 2 | 2 | 4 | 8
     *  1 | 16 |  1 |  1 |  1 | 1 | 2 | 2 | 2 | 3 | 4 | 5 | 8 | -
     *  2 | 24 |  2 |  2 |  2 | 2 | 3 | 3 | 4 | 4 | 6 | 8 | - | -
     *  3 | 32 |  2 |  2 |  3 | 3 | 4 | 4 | 5 | 6 | 8 | - | - | -
     *  4 | 40 |  3 |  3 |  4 | 4 | 5 | 5 | 6 | 8 | - | - | - | -
     *  5 | 48 |  4 |  4 |  4 | 5 | 6 | 6 | 8 | - | - | - | - | -
     *  6 | 56 |  4 |  5 |  5 | 6 | 7 | 8 | - | - | - | - | - | -
     *  7 | 64 |  5 |  5 |  6 | 7 | 8 | - | - | - | - | - | - | -
     *  8 | 72 |  6 |  6 |  7 | 8 | - | - | - | - | - | - | - | -
     *  9 | 80 |  6 |  7 |  8 | - | - | - | - | - | - | - | - | -
     * 10 | 88 |  7 |  8 |  - | - | - | - | - | - | - | - | - | -
     * 11 | 96 |  8 |  - |  - | - | - | - | - | - | - | - | - | -
     *
     *  maxCnt=16
     *    |    |    recCnt for size
     *  i | rc | 12 | 11 | 10 |  9 |  8 |  7 |  6 |  5 |  4 |  3 |  2 |
     * ---+----+----+----+----+----+----+----+----+----+----+----+----|
     *  0 | 16 |  1 |  1 |  1 |  1 |  2 |  2 |  2 |  3 |  4 |  5 |  8
     *  1 | 32 |  2 |  2 |  3 |  3 |  4 |  4 |  5 |  6 |  8 | 10 | 16
     *  2 | 48 |  4 |  4 |  4 |  5 |  6 |  6 |  8 |  9 | 12 | 16 |  -
     *  3 | 64 |  5 |  5 |  6 |  7 |  8 |  9 | 10 | 12 | 16 |  - |  -
     *  4 | 80 |  6 |  7 |  8 |  8 | 10 | 11 | 13 | 16 |  - |  - |  -
     *  5 | 96 |  8 |  8 |  9 | 10 | 12 | 13 | 16 |  - |  - |  - |  -
     *  6 |112 |  9 | 10 | 11 | 12 | 14 | 16 |  - |  - |  - |  - |  -
     *  7 |128 | 10 | 11 | 12 | 14 | 16 |  - |  - |  - |  - |  - |  -
     *  8 |144 | 12 | 13 | 14 | 16 |  - |  - |  - |  - |  - |  - |  -
     *  9 |160 | 13 | 14 | 16 |  - |  - |  - |  - |  - |  - |  - |  -
     * 10 |176 | 14 | 16 |  - |  - |  - |  - |  - |  - |  - |  - |  -
     * 11 |192 | 16 |  - |  - |  - |  - |  - |  - |  - |  - |  - |  -
     *
     */

    /** {@link ProgressIncrementer} to use for posting actual progress increments */
    private final ProgressIncrementer mProgInc;

    /** Maximum number of increment requests expected between resets. */
    private final int mMaxIncCnt;
    /** Maximum amount of progress to report between resets. */
    private final int mMaxProg;

    /** Number of increment requests processed. */
    private int mIncCnt = 0;
    /** Last "progress" value published; total published so far. */
    private int mProgValue = 0;

    /**
     * Constructor for class ProgressIncReducer
     *
     * @param reqCount Required number of "progress steps" to report to
     *      {@code procInc} per {@code sizeCount} progress increments.
     *
     * @param sizeCount Total number of progress steps expected to be
     *      reported.
     *
     * @param progInc {@link ProgressIncrementer} to use for reporting
     *      {@code reqCount} progress increments.
     *
     * @throws IllegalArgumentException when {@code incCount} or
     *      {@code sizeCount} are not greater than zero.
     * @throws NullPointerException when {@code progInc} is null.
     *
     ***********************************************************************
     */
    public ProgressIncReducer(
        int reqCount, int sizeCount, ProgressIncrementer progInc)
    {
        mProgInc =
            Objects.requireNonNull(progInc, "'progInc' must not be null.");
        mMaxProg = ParamChecks.requireGTZero(reqCount, "reqCount");
        mMaxIncCnt = ParamChecks.requireGTZero(sizeCount, "sizeCount");

    } /* ProgressIncReducer */

    /**
     * Increases progress to cover any required increments not yet requested,
     * and resets the current progress amounts back to the start.
     *
     ***********************************************************************
     */
    public void reset()
    {
        int remProg = mMaxProg - mProgValue;
        if (0 < remProg)
        {
            mProgInc.increaseProgressBy(remProg);
        }
        mProgValue = 0;
        mIncCnt = 0;
    } /* reset */

    /*
     ***********************************************************************
     * Implementations required by ProgressIncrementer
     ***********************************************************************
     */
    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void incrementProgress()
    {
        if (mMaxIncCnt > mIncCnt)
        {
            int recProgVal = (++mIncCnt * mMaxProg) / mMaxIncCnt;
            if (recProgVal > mProgValue)
            {
                mProgInc.increaseProgressBy(recProgVal - mProgValue);
                mProgValue = recProgVal;
            }
        }
    } /* incrementProgress */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setProgressMax(int maxVal)
    {
        mProgInc.setProgressMax(maxVal);
    }
}
