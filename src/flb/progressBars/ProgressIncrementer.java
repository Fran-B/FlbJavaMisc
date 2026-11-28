/**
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
 ***************************************************************************
 */
package flb.progressBars;

/**
 * Interface for object capable of incrementing a progress value.
 *
 * When using progress bars and monitors there is often a need for an
 * implementation to be able to set the progress value to one more
 * than the current value.  This defines the interface method needed
 * to perform that task.
 *
 * <p>
 *
 * There are also times when the initiating method does not have access to
 * the maximum progress value that a process may report.  Therefore, the
 * ability to set said maximum is also required by this interface.
 *
 * </p>
 ***************************************************************************
 */
public interface ProgressIncrementer
{
    /**
     * ProgressIncrementer to use when there is no need to report progress.
     *
     * This is useful as an argument when methods designed to report
     * progress are being called in instances where there is no reason to
     * actually report progress.
     */
    public static ProgressIncrementer IGNORE_ALL =
        new ProgressIncrementer()
        {
            @Override
            public void increaseProgressBy(int amount) {/* do nothing */}
            @Override
            public void incrementProgress() {/* do nothing */}
            @Override
            public void setProgressMax(int maxVal) {/* do nothing */}
        };

    /**
     * Increases the current progress value by the given amount.
     *
     * The default implementation iterates {@code amount} time calling
     * {@link #incrementProgress}.  Therefore, zero or negative
     * amounts will cause no increase.
     *
     * @param amount Amount to add to the current progress value.
     *
     ***********************************************************************
     */
    public default void increaseProgressBy(int amount)
    {
        for (int i = 0; i < amount; ++i)
        {
            incrementProgress();
        }
    } /* increaseProgressBy */

    /**
     * Adds one to the current progress value and fires the event needed to
     * publish the new value.
     *
     ***********************************************************************
     */
    public void incrementProgress();

    /**
     * Sets the maximum value expected for progress.
     *
     * @param maxVal Maximum value progress is expected to reach.
     *
     ***********************************************************************
     */
    public void setProgressMax(int maxVal);
}
