/**
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20251014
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
 * Enumeration of property names supported by a {@link ProgressIndicator}
 * property-change listeners as well as the {@link ProgressWorker}
 * implementation of {@link javax.swing.SwingWorker}.
 *
 * <p>
 *
 * <b>Note</b> that one might think it reasonable to have a property
 * listener perform a read-modify-write action such as "increment progress".
 * However, that does not work because the action event processing will
 * collapse multiple property settings of the same property into a single
 * action.  That something like multiple "increments" to be collapsed into a
 * single one thus causing some to not occur.  Therefore, all property
 * changes must be implemented as "replace value", rather than "modify
 * value".
 *
 * </p>
 * @see AbstractProgressListener
 * @see ProgressWorker
 *
 ***************************************************************************
 */
public enum ProgressPropertyNames
{
    /** Replaces "label text" with new value. */
    label,
    /** Changes the progress bar's maximum value. */
    maximum,
    /** Changes the progress bar's minimum value. */
    minimum,
    /** Replaces "note text" with new value. */
    note,
    /** Replaces the "prefix" applied to generated "note text" with new value. */
    note_prefix,
    /** Replaces the "suffix" applied to generated "note text" with new value. */
    note_suffix,
    /**
     * Assumes new value is integer in the progress-range supported by this
     * indicator's {@link javax.swing.JProgressBar}.  Uses this value to
     * update the progress indication.
     *
     * <br/>This provides support for the
     * {@link javax.swing.SwingWorker#setProgress}
     *
     * method when progress range is within the 0..100 range, as well as the
     * {@link flb.progressBars.ProgressWorker#setProgressValue} method.
     */
    progress,
    /**
     * This provides support for the
     * {@link javax.swing.SwingWorker.StateValue}
     *
     * updates by setting progress to current minimum when new value is
     * STARTED.  All other values are ignored.  Thus progress is
     * automatically reset when the {@link javax.swing.SwingWorker} or
     * {@link flb.progressBars.ProgressWorker#setProgressValue} being
     * listened to starts executing.
     */
    state
    ;

    /**
     * Constructor for class ProgressPropertyNames
     *
     ***********************************************************************
     */
    private ProgressPropertyNames()
    {
        // nothng needed here
    } /* ProgressPropertyNames */

}
