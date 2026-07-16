/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author FLB
 * @since 20260703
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

import flb.util.Reporter;

/**
 * This extends {@link AbstractProgressListener} in order to provide a
 * {@link java.beans.PropertyChangeListener} implementation for a
 *
 * {@link ProgressIndicator} that supports all
 *
 * {@link ProgressPropertyNames} that can be supported.
 *
 ***************************************************************************
 */
public class ProgressListenerForProgressIndicator
    extends ProgressListenerForProgressBar
{
    /** Progress display object. */
    private final ProgressIndicator mProgDisp;

    /**
     * Minimal constructor for class ProgressListenerForProgressIndicator.
     *
     * @param progIndicator {@link ProgressIndicator} that this listener
     *      should update.
     *
     ***********************************************************************
     */
    public ProgressListenerForProgressIndicator(
        ProgressIndicator progIndicator)
    {
        this(progIndicator, null);
    } /* ProgressListenerForProgressIndicator */

    /**
     * Full constructor for class ProgressListenerForProgressIndicator
     *
     * @param progIndicator {@link ProgressIndicator} that this listener
     *      should update.
     *
     * @param reporter {@link Reporter} to call when something unexpected
     *      occurs.
     *
     ***********************************************************************
     */
    public ProgressListenerForProgressIndicator(
        ProgressIndicator progIndicator, Reporter reporter)
    {
        super(progIndicator.getProgressBar(), reporter);
        mProgDisp = progIndicator;

    } /* ProgressListenerForProgressIndicator */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setLabel(String text)
    {
        mProgDisp.setLabel(text);
    } /* setLabel */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    protected void setNote(String text)
    {
        mProgDisp.setNote(text);
    } /* setNote */
}
