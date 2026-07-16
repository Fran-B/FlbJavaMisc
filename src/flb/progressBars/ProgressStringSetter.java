/**
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20251018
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

import javax.swing.JProgressBar;

/**
 * Interface for an object that sets the "progress string" of a
 * {@link JProgressBar} based on its range and current progress value.
 * <p>
 *
 * Implementations of this interface may be useful in ordinary situations
 * where a {@link JProgressBar} is being used.  The implementation should be
 * aware, and take into account, that the minimum and maximum progress
 * values may change during the life of the object's use.
 *
 * </p><p>
 *
 * <b>Note</b> that this class hierarchy has been made obsolete by the more
 * general {@link ProgressStringGenerator} hierarchy.  This hierarchy is
 * only useful when using a {@link JProgressBar} and will likely be
 * deprecated at some point in the future.
 *
 * </p>
 * @see ProgressStringSetterPercent
 * @see ProgressStringSetterRemainder
 *
 ***************************************************************************
 */
public interface ProgressStringSetter
{
    /**
     * Default setter that does nothing.
     *
     ***********************************************************************
     */
    public static final ProgressStringSetter DO_NOTHING =
        new ProgressStringSetter()
        {
            public void setProgressString(JProgressBar progBar)
            { /* Do Nothing here */ }
        };

    /**
     * Method that is expected to be called each time the progress-value of
     * the given {@link JProgressBar} is updated in order to have the
     * progress-string updated to match the new value.
     *
     * @param progBar {@link JProgressBar} whose progress-string is to be
     *      set.
     *
     ***********************************************************************
     */
    public void setProgressString(JProgressBar progBar);
}
