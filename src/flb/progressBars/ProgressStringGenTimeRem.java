/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20261109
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

import flb.util.DurationStrings;
import flb.util.TimePoint;

/**
 * Abstract {@link ProgressStringGenerator} that attempts to predict the
 * remaining time until completion.
 *
 * This provides a top-level implementation for all types of "time
 * remaining" generation algorithms.  It also provides a construction-time
 * choice of value format and suffix. The default creates a string of like:
 *
 * <pre>{@code "value units remain"}</pre>
 *
 * Where {@code 'value'} is a floating-point amount of time with
 *
 * {@code 'units'} that make sense for the magnitude of the value. That is
 * followed by the default {@code ' remain'} suffix. A boolean flag is
 * available to allow the {@code 'value units'} portion to be formatted as
 * {@code 'HH:MM:SS.sss'} when the time remaining is not too large or small.
 * See {@link DurationStrings#secsToString} for details.
 *
 * <p>Usage assumptions are:</p>
 * <ul>
 *   <li>
 *     The minimum and/or maximum may change before progress values actually
 *     start increasing. Expect (min.EQ.prog) in those calls.
 *   </li>
 *   <li>
 *     The minimum is changed to non-zero in first report of actual progress.
 *     Expect (min.LT.prog) in this call.
 *   </li>
 *   <li>
 *     The first report is an actual progress report.
 *   </li>
 * </ul>
 * <p>
 *
 * Implementation requires the tracking of "step times" via {@link #addStep}
 * calls and the calculation of the remaining time based on the history of
 * "step times" via {@link #getSecsRem} implementation.  A {@link #reset}
 * method must also be implemented to restart step time collection when a
 * new set of progress reports begins. The {@link #reset} method is not
 * automatically called during construction so the implementation
 * constructor must also ensure that any state data properly initialized.
 *
 * </p><p>
 *
 * When an implementation requires more that one call to {@link #addStep}
 * in order to provide a prediction must have its {@link #getSecsRem} method
 * method return a negative value to prevent string generation.
 *
 * </p>
 ***************************************************************************
 */
public abstract class ProgressStringGenTimeRem
    implements ProgressStringGenerator
{
    /** Default suffix to apply after remaining value string. */
    public static final String DEFAULT_SUFFIX = " remain";
    private final boolean mUseHms;
    private final String mSuffix;
    private int mPrevMin = 0;
    private int mPrevProg = 0;
    private int mStartProg = 0;
    private TimePoint mPrevTime = new TimePoint();

    /**
     * Default constructor for class ProgressStringGenTimeRem creates an
     * initiailzed generator that always provides units and uses the default
     * suffix.
     *
     ***********************************************************************
     */
    public ProgressStringGenTimeRem()
    {
        this(false, DEFAULT_SUFFIX);
    } /* ProgressStringGenTimeRem */

    /**
     * Constructor for class ProgressStringGenTimeRem
     *
     * @param useHms Set true to display time remaining in the form
     *      HH:M:SS.sss unless it is very large or small.
     *
     ***********************************************************************
     */
    public ProgressStringGenTimeRem(boolean useHms)
    {
        this(useHms, DEFAULT_SUFFIX);
    } /* ProgressStringGenTimeRem */

    /**
     * Constructor for class ProgressStringGenTimeRem
     *
     * @param useHms Set true to display time remaining in the form
     *      HH:M:SS.sss unless it is very large or small.
     *
     * @param suffix Suffix string to apply to the time string.
     *
     ***********************************************************************
     */
    public ProgressStringGenTimeRem(boolean useHms, String suffix)
    {
        mUseHms = useHms;
        mSuffix = (null == suffix) ? "" : suffix;

    } /* ProgressStringGenTimeRem */

    /**
     * Constructor for class ProgressStringGenTimeRem
     *
     *
     * @param suffix Suffix string to apply to the time string.
     *
     ***********************************************************************
     */
    public ProgressStringGenTimeRem(String suffix)
    {
        this(false, suffix);
    } /* ProgressStringGenTimeRem */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public String genString(int min, int max, int prog)
    {
        String result = "";
        boolean haveData = (max == prog);

        if (min != mPrevMin)
        {
            mPrevMin = min;
            mStartProg = min;
        }
        if (prog > min)
        {
            if ((min >= mStartProg) || (prog <= mPrevProg))
            {
                mPrevTime.setNow();
                mStartProg = prog;
            }
            else
            {
                haveData = true;
            }
        }
        else // (prog <= min)
        {
            // set start to help identify first actual progress point.
            mStartProg = min;
        }
        if (mPrevProg < min)
        {
            mPrevProg = min;
        }
        if (!haveData)
        {
            reset();
        }
        else
        {
            double elapsedSecs = mPrevTime.getElapsedTime().getSeconds();
            mPrevTime.setNow();
            int cnt = prog - mPrevProg;
            if (0 < cnt)
            {
                addSteps(elapsedSecs, cnt);
                result = createRemString(getSecsRem(max - prog));
                if ((null != result) && (!result.isEmpty()))
                {
                    result += mSuffix;
                }
            }
        }
        mPrevProg = prog;

        return result;
    } /* genString */

    /**
     * Method used to create the string to be returned by the
     * {@link genString} method without the suffix.
     *
     * This is expected to return an empty string when the given
     *
     * {@code secsRem} value is negative.
     *
     * @param secsRem Number of remaining seconds to convert to a string.
     *
     * @return String containing the properly formatted remaining seconds.
     *
     ***********************************************************************
     */
    protected String createRemString(double secsRem)
    {
        String result = "";
        if (0 <= secsRem)
        {
            result =
                DurationStrings.secsToString(secsRem, mUseHms);
        }
        return result;
    } /* createRemString */

    /**
     * Method called to add the amount of time required to execute a single
     * "progress step" during the last progress update.
     *
     * <p><b><u>Note</u>:</b>
     *
     * The default implementation throws {@link UnsupportedOperationException}.
     *
     * Therefore, implementations must override either this method or
     * {@link #addSteps} in order to create a functional generator.
     *
     * </p>
     *
     * @param secs /number of seconds that the step needed to execute.
     *
     ***********************************************************************
     */
    protected void addStep(double secs)
        throws UnsupportedOperationException
    {
        throw new UnsupportedOperationException(
            "ProgressTimeGen.addStep(secs) is not supported.");
    } /* addStep */

    /**
     * Method called to add the time required to execute the number steps
     * indicated during the last progress update event.
     *
     * <p>
     *
     * There are many reasons why progress steps might be reported in groups
     * rather than one at a time; such as bytes per read/write. It is even
     * possible that multiple progress increment events may be collected
     * into a single event. This is the method actually called by the event
     * handler by each progress event that elapsed time is determined for.
     *
     * <p><b><u>Notes</u>:</b></p>
     * <ul>
     *   <li>
     *     The default implementation divides {@code elapsedSecs} by
     *     {@code stepCount} and then calls {@link #addStep} {@code stepCount}
     *     times passing it the results of the division. Therefore, it is
     *     normally better to override this method than {@link #addStep}.
     *   </li>
     *   <li>
     *     This default implementation will perform poorly when progress
     *     is reported in large increments.
     *   </li>
     *   <li>
     *     Implementations must override either this method or
     *     {@link #addStep} in order to create a functional generator.
     *   </li>
     * </ul>
     *
     * @param elapsedSecs total number of seconds elapsed during the number
     *      of steps being reported.
     *
     * @param stepCount Number of steps executed during the {@code elapsedSecs}
     *
     ***********************************************************************
     */
    protected void addSteps(double elapsedSecs, int stepCount)
    {
        if (0 < stepCount)
        {
            double stepSecs = elapsedSecs / stepCount;

            for (int i = 0; i < stepCount; ++i)
            {
                addStep(stepSecs);
            }
        }
    } /* addSteps */

    /**
     * Algorithm-specific method that returns the number of seconds required
     * to complete a given number of remaining steps.
     *
     * This is expected to return a negative value when either the given
     * {@code stepsRem} is negative, of the algorithm does not yet have
     * enough information to predict the time remaining.
     *
     * @param stepsRem Number of steps remaining to be completed.
     *
     * @return Number of seconds that the given number of {@code stepsRem}
     *      are expected to require to complete.
     *
     ***********************************************************************
     */
    protected abstract double getSecsRem(int stepsRem);

    /**
     * Method called when the algorithm should clear any collected
     * information and start the algorithm again.
     ***********************************************************************
     */
    protected abstract void reset();
}
