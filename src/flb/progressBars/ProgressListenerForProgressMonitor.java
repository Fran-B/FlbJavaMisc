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

import java.beans.PropertyChangeEvent;
import javax.swing.ProgressMonitor;

import flb.util.Reporter;

/**
 * This extends {@link AbstractProgressListener} in order to provide a
 * {@link java.beans.PropertyChangeListener}
 * implementation for a {@link ProgressMonitor}
 * that supports all {@link ProgressPropertyNames} that can be supported.
 *
 * <p>
 *
 * This implementation is also abstract because there is a need to handle
 * the potential "cancel" button provided in the {@link ProgressMonitor}.
 * That is the reason for the abstract {@link #cancelExecution} method
 * requiring implementation.  A typical implementation will look something
 * like:
 *
 * </p>
 * <pre style="margin-left: +2em; border-style: solid; border-radius: 0.5em; width: 90%;">{@code
 *     Reporter reporter =
 *         new Reporter()
 *         {
 *             @Override
 *             protected void record(Reporter.Level lvl, String msg)
 *             {
 *                 // potentially only report errors?
 *                 informUser(msg);
 *             }
 *         };
 *     ProgressWorker<T,V> procThread =
 *         new ProgressWorker()
 *         {
 *             @Override
 *             public T doInBackground() throws Exception
 *             {
 *                 // call local implementation method
 *                 return implementationMethod();
 *             }
 *         };
 *     // Create monitor with knowledge of owning window
 *     ProgressMonitor progMon =
 *         new ProgressMonitor(owner, "Title", "", 0, 100);
 *
 *     // Create listener with knowledge of background thread instance
 *     ProgressListenerForProgressMonitor progListen =
 *         new ProgressListenerForProgressMonitor(progMon, reporter)
 *         {
 *             @Override
 *             public void cancelExecution()
 *             {
 *                 if (!procThread.isDone())
 *                 {
 *                     procThread.cancel(true);
 *                 }
 *             }
 *         };
 *     // Register the listener
 *     procThread.addPropertyChangeListener(progListen);
 *     procThread.execute();
 * }</pre>
 *
 * That is the minimum requirement, but it leaves out how to process the
 * value returned by the {@code implementationMethod()}.  When that method
 * is not local to the GUI, the result will somehow need to be sent to a GUI
 * method.  The solution recommended here is to also override the
 *
 * {@code handleDone()} method in the "progress listener" as recommended in
 * the "<a href="AbstractProgressListener.html#handling-thread-results-heading">
 *
 * Handling Thread Results</a>" section of the
 *
 * {@link AbstractProgressListener} class.
 *
 ***************************************************************************
 */
public abstract class ProgressListenerForProgressMonitor
    extends AbstractProgressListener
{
    /** Progress display object. */
    private final ProgressMonitor mProgDisp;
    /** Current progress value; get not supported by monitor. */
    private int mProgress = 0;

    /**
     * Minimal constructor for class ProgressListenerForProgressMonitor.
     *
     * @param progIndicator {@link ProgressMonitor} that this listener should
     *      update.
     *
     ***********************************************************************
     */
    public ProgressListenerForProgressMonitor(ProgressMonitor progIndicator)
    {
        this(progIndicator, null);
    } /* ProgressListenerForProgressMonitor */

    /**
     * Full constructor for class ProgressListenerForProgressMonitor
     *
     * @param progIndicator {@link ProgressMonitor} that this listener should
     *      update.
     *
     * @param reporter {@link Reporter} to call when something unexpected
     *      occurs.
     *
     ***********************************************************************
     */
    public ProgressListenerForProgressMonitor(
        ProgressMonitor progIndicator, Reporter reporter)
    {
        super(reporter);
        mProgDisp = progIndicator;

    } /* ProgressListenerForProgressMonitor */

    /**
     * Method used to close the monitor in case thread ended before
     * progress completion.
     ***********************************************************************
     */
    protected void closeMonitor()
    {
        mProgDisp.close();
    } /* closeMonitor */

    /**
     * A {@link ProgressMonitor} contains a "Cancel" button that cannot be
     * disabled.  When clicked, the monitor goes away as if the task
     * completed.  At that point the task will continue to report progress,
     * or it will report "DONE".  Therefore, at least one more event is
     * likely to occur after that button is clicked by the user.  Therefore,
     * this method must be implemented with knowledge of the thread so that
     * the thread's {@link javax.swing.SwingWorker#cancel} method can be
     * called with true as its argument.
     *
     ***********************************************************************
     */
    public abstract void cancelExecution();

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
        return mProgress;
    } /* getProgress */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setLabel(String text)
    {
        // Label is immutable; ignore thi call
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
        mProgDisp.setProgress(newVal);
        mProgress = newVal;
        this.fireUpdaters();
    } /* setProgress */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    protected void setNote(String text)
    {
        mProgDisp.setNote(text);
    } /* setNote */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setText(String text)
    {
        // Text String not supported; ignore this call.
    } /* setText */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    protected void processChangeEvent(PropertyChangeEvent evt)
    {
        if (mProgDisp.isCanceled())
        {
            this.cancelExecution();
        }
        super.processChangeEvent(evt);

    } /* ProcessChangeEvent */
}
