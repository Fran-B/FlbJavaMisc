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

import javax.swing.JProgressBar;

import flb.util.Reporter;

/**
 * This extends {@link AbstractProgressListener} in order to provide a
 * {@link java.beans.PropertyChangeListener}
 *  implementation for a {@link JProgressBar}
 * that supports all {@link ProgressPropertyNames} that can be supported.
 *
 ***************************************************************************
 */
public class ProgressListenerForProgressBar extends AbstractProgressListener
{
    /** Progress display object. */
    private final JProgressBar mProgDisp;

    /**
     * Minimal constructor for class ProgressListenerForProgressBar.
     *
     * @param progIndicator {@link JProgressBar} that this listener should
     *      update.
     *
     ***********************************************************************
     */
    public ProgressListenerForProgressBar(JProgressBar progIndicator)
    {
        this(progIndicator, null);
    } /* ProgressListenerForProgressBar */

    /**
     * Full constructor for class ProgressListenerForProgressBar
     *
     * @param progIndicator {@link JProgressBar} that this listener should
     *      update.
     *
     * @param reporter {@link Reporter} to call when something unexpected
     *      occurs.
     *
     ***********************************************************************
     */
    public ProgressListenerForProgressBar(
        JProgressBar progIndicator, Reporter reporter)
    {
        super(reporter);
        mProgDisp = progIndicator;

    } /* ProgressListenerForProgressBar */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public int getMaximum()
    {
        return mProgDisp.getMaximum();
    } /* getMaximum */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public int getMinimum()
    {
        return mProgDisp.getMinimum();
    } /* getMinimum */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public int getProgress()
    {
        return mProgDisp.getValue();
    } /* getProgress */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setLabel(String text)
    {
        // Label not supported; ignore.
    } /* setLabel */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setMaximum(int newVal)
    {
        mProgDisp.setMaximum(newVal);
        this.fireUpdaters();
    } /* setMaximum */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setMinimum(int newVal)
    {
        mProgDisp.setMinimum(newVal);
        this.fireUpdaters();
    } /* setMinimum */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setProgress(int newVal)
    {
        mProgDisp.setValue(newVal);
        this.fireUpdaters();
    } /* setProgress */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    protected void setNote(String text)
    {
        // note not supported; ignore tbhis call
    } /* setNote */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setText(String text)
    {
        //System.out.println("ProgBar string->'" + text + "'");
        mProgDisp.setStringPainted(null != text);
        mProgDisp.setString(text);
    } /* setText */
}
