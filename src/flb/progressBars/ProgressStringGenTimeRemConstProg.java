/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20261121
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

import java.util.LinkedList;

import flb.util.DurationStrings;
import flb.util.TimePoint;

/**
 * {@link ProgressStringGenerator} that attempts to predict the remaining
 * time until completion assuming a somewhat constant average "time per
 * progress-step".
 *
 * This provides a construction-time choice of using the overall progress
 * progress for average step-time, of a limited number progress steps.
 *
 * <p>
 *
 * <br/><b>Note</b> that when progress is not always incremented by one, the
 * number of steps used in the average may temporarily exceed the given
 * limit. This implementation currently uses the extra increments rather
 * than using fewer than the given limit.
 *
 * </p>
 *
 ***************************************************************************
 */
public class ProgressStringGenTimeRemConstProg
    extends ProgressStringGenTimeRem
{
    private static class ProgressData
    {
        public final double mElapsedSecs;
        public final int mStepCount;

        public ProgressData(double elapsedSecs, int stepCount)
        {
            mElapsedSecs = elapsedSecs;
            mStepCount = stepCount;
        }

    } /* class ProgressData */

    private static final boolean DEFAULT_USE_HMS = false;
    private static final int DEFAULT_STEP_LIMIT = -1;

    private final int mStepCountLimit;

    private final LinkedList<ProgressData> mProgressList =
        new LinkedList<>();
    private double mElapsedSecs = 0.0;
    private int mStepCount = 0;

    /**
     * Default constructor creates a generator that uses overall average
     * progress-step, default suffix and always provides units.
     *
     ***********************************************************************
     */
    public ProgressStringGenTimeRemConstProg()
    {
        this(DEFAULT_STEP_LIMIT);
    } /* ProgressStringGenTimeRemConstProg */

    /**
     * Constructor creates a generator that uses overall average
     * progress-step, default suffix and may choose between HH:MM:SS.ss
     * versus "value units" for the result.
     *
     * @param useHms Set true to display time remaining in the form
     *      HH:M:SS.sss unless it is very large or small.
     *
     ***********************************************************************
     */
    public ProgressStringGenTimeRemConstProg(boolean useHms)
    {
        this(useHms, DEFAULT_SUFFIX);
    } /* ProgressStringGenTimeRemConstProg */

    /**
     * Constructor creates a generator that uses overall average
     * progress-step, given suffix and may choose between HH:MM:SS.ss versus
     * "value units" for the result.
     *
     * @param useHms Set true to display time remaining in the form
     *      HH:M:SS.sss unless it is very large or small.
     *
     * @param suffix Suffix string to apply to the time string.
     *
     ***********************************************************************
     */
    public ProgressStringGenTimeRemConstProg(boolean useHms, String suffix)
    {
        this(DEFAULT_STEP_LIMIT, useHms, suffix);
    } /* ProgressStringGenTimeRemConstProg */

    /**
     * Constructor that creates a generator that uses an average over a
     * limited number of progress-steps, default suffix and always provides
     * units.
     *
     * @param stepAveLimit Number of progress steps to limit the average
     *      step time over.
     *
     ***********************************************************************
     */
    public ProgressStringGenTimeRemConstProg(int stepAveLimit)
    {
        this(stepAveLimit, DEFAULT_USE_HMS, DEFAULT_SUFFIX);
    } /* ProgressStringGenTimeRemConstProg */

    /**
     * Constructor that creates a generator that uses an average over a
     * limited number of progress-steps, default suffix and may choose
     * between HH:MM:SS.ss versus "value units" for the result.
     *
     * @param stepAveLimit Number of progress steps to limit the average
     *      step time over.
     *
     * @param useHms Set true to display time remaining in the form
     *      HH:M:SS.sss unless it is very large or small.
     *
     ***********************************************************************
     */
    public ProgressStringGenTimeRemConstProg(int stepAveLimit, boolean useHms)
    {
        this(stepAveLimit, useHms, DEFAULT_SUFFIX);
    } /* ProgressStringGenTimeRemConstProg */

    /**
     * Constructor that creates a generator that uses an average over a
     * limited number of progress-steps, given suffix and may choose between
     * HH:MM:SS.ss versus "value units" for the result.
     *
     * @param stepAveLimit Number of progress steps to limit the average
     *      step time over.
     *
     * @param useHms Set true to display time remaining in the form
     *      HH:M:SS.sss unless it is very large or small.
     *
     * @param suffix Suffix string to apply to the time string.
     *
     ***********************************************************************
     */
    public ProgressStringGenTimeRemConstProg(
        int stepAveLimit, boolean useHms, String suffix)
    {
        super(useHms, suffix);
        mStepCountLimit = stepAveLimit;
        reset();
    } /* ProgressStringGenTimeRemConstProg */

    /**
     * Constructor that creates a generator that uses an average over a
     * limited number of progress-steps, given suffix and always provides
     * units.
     *
     * @param stepAveLimit Number of progress steps to limit the average
     *      step time over.
     *
     * @param suffix Suffix string to apply to the time string.
     *
     ***********************************************************************
     */
    public ProgressStringGenTimeRemConstProg(int stepAveLimit, String suffix)
    {
        this(stepAveLimit, DEFAULT_USE_HMS, suffix);
    } /* ProgressStringGenTimeRemConstProg */

    /**
     * Constructor creates a generator that uses overall average
     * progress-step, a given suffix and always provides units.
     *
     * @param suffix Suffix string to apply to the time string.
     *
     ***********************************************************************
     */
    public ProgressStringGenTimeRemConstProg(String suffix)
    {
        this(DEFAULT_USE_HMS, suffix);
    } /* ProgressStringGenTimeRemConstProg */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    protected void addSteps(double elapsedSecs, int stepCount)
    {
        if ((0 < stepCount) && (0.0 < elapsedSecs))
        {
            mElapsedSecs += elapsedSecs;
            mStepCount += stepCount;

            if (0 < mStepCountLimit)
            {
                mProgressList.add(new ProgressData(elapsedSecs, stepCount));
                boolean needRm = (mStepCountLimit < mStepCount);

                while (needRm)
                {
                    int nextTotal =
                        mStepCount - mProgressList.getFirst().mStepCount;
                    if (mStepCountLimit > nextTotal)
                    {
                        needRm = false;
                    }
                    else
                    {
                        needRm = (mStepCountLimit != nextTotal);
                        ProgressData old = mProgressList.removeFirst();
                        mElapsedSecs -= old.mElapsedSecs;
                        mStepCount -= old.mStepCount;
                    }
                }
            }
        }
    } /* addSteps */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    protected double getSecsRem(int stepsRem)
    {
        double result = (0 == stepsRem) ? 0.0 : -1.0;

        if ((0 < mStepCount) && (0 < stepsRem))
        {
            result = stepsRem * mElapsedSecs / mStepCount;
        }
        return result;
    } /* getSecsRem */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    protected void reset()
    {
        mProgressList.clear();
        mElapsedSecs = 0.0;
        mStepCount = 0;
    } /* reset */
}
