/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260420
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
package flb.enc;

import flb.progressBars.ProgressIncrementer;

/**
 * Interface for object that manages a list of "steps" to be processed.
 *
 * When a process abstraction contains a number of "steps" it is often
 * the case that said process will need to provide a "progress
 * indicator" to the user provide them with an idea of the processing
 * progress being made.  That requires the following:
 *
 * <ul>
 *   <li>
 *     The caller must be able to determine the number of "steps" that
 *     progress will be reported on.
 *   </li>
 *   <li>
 *     The processor must be able to update progress while it is processing
 *     its steps.  The expectation here is that "progress" will be
 *     "incremented" each time a "step" is completed.
 *   </li>
 * </ul>
 *
 * Things can be further complicated by the face that a "step" may actually
 * also be a "manager of steps".  This interface defines the methods that
 * must be implemented in order to satisfy the above requirements.
 *
 ***************************************************************************
 */
public interface StepMgr
{
    /**
     * Obtains the total number of "steps" that this manager expects to
     * "increment progress" for.
     *
     * When a manager contains steps that are also a {@link StepMgr}, those
     * "steps" must also be included in the provided total.
     *
     * @return The total number of "steps" that this manager expects to
     *      "increment progress" for.
     *
     ***********************************************************************
     */
    public int getStepCount();

    /**
     * Sets the {@link ProgressIncrementer} to be used for incrementing
     * progress during processing.
     *
     * When a manager contains steps that may also be a {@link StepMgr}, the
     * implementation of this method must also call this method for each of
     * them.
     *
     * <b>Note</b> that the provided {@code progInc} is allowed to be null
     * in order to indicate that no progress need be reported.
     * Implementations should pass the provided value to
     * 
     * {@link validIncrementer} and assign the result to their member
     * variable in order to eleminate the need to check for a null
     * incrementer each time a steo is completed.
     *
     * @param progInc {@link ProgressIncrementer} to be used for incrementing
     *      progress during processing.
     *
     ***********************************************************************
     */
    public void setProgressIncrementer(ProgressIncrementer progInc);

    /**
     * Ensures that a valid {@link ProgressIncrementer} is returned.
     *
     * This checks the given {@code progInc} and returns it if it is not
     * null.  When it is null, a new {@link ProgressIncrementer} that does
     * nothing is returned.
     *
     * @param progInc {@link ProgressIncrementer} to be checked.
     *
     * @return A valid {@link ProgressIncrementer} for use during processing.
     *
     ***********************************************************************
     */
    public static ProgressIncrementer validIncrementer(
        ProgressIncrementer progInc)
    {
        ProgressIncrementer result = progInc;

        if (null == result)
        {
            result =
                new ProgressIncrementer()
                {
                    public void incrementProgress()
                    {
                        // do nothing
                    }
                    public void setProgressMax(int maxVal)
                    {
                        // do nothing
                    }
                };
        }
        return result;
    }
}
