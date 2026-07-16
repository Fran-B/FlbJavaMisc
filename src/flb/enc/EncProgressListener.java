/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author FLB
 * @since 20260705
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
package flb.enc;

import java.util.function.Consumer;
import java.util.Objects;

import javax.swing.ProgressMonitor;
import javax.swing.SwingWorker;

import flb.function.BooleanConsumer;
import flb.progressBars.ProgressListenerForProgressMonitor;
import flb.util.Reporter;

/**
 * {@link ProgressListenerForProgressMonitor} for handling progress and
 * results of background encryption/decryption.
 *
 * <p>
 *
 * This implementation also optionally allows for control over disabling and
 * enabling the "action control" item that triggered the background
 * execution.
 *
 * </p><p>
 *
 * When execution is "started", the "monitor" progress will be set to zero
 * then the "action control" function is called with "false" indicating
 * "disable" is desired.
 *
 * </p><p>
 *
 * When execution completes it will either obtain the result or "report" the
 * exception that caused pre-mature completion.  Then it will call the
 * "action control" function with "true" to enable control again.
 *
 * </p>
 * @param <T> The result type returned by the SwingWorker's doInBackground
 *      and get methods.
 *
 * @param <V> The type used for carrying out intermediate results by the
 *      SwingWorker's publish and process methods.
 *
 ***************************************************************************
 */
public class EncProgressListener<T,V>
    extends ProgressListenerForProgressMonitor
{
    private final SwingWorker<T,V> mWorkerThread;
    private final Consumer<T> mResultProc;
    private final BooleanConsumer mActionEnableController;

    /**
     * Constructor for class EncProgressListener.
     *
     * @param progMonitor {@link ProgressMonitor} that this listener should
     *      update.
     *
     * @param reporter {@link Reporter} to call when something unexpected
     *      occurs.
     *
     * @param worker {@link SwingWorker} thread being listened to.
     *      Must not be null.
     *
     * @param resultProc {@link Consumer} of result returned by the
     *      {@code worker.get()} method.
     *      Must not be null.
     *
     * @param actionEnableController {@link BooleanConsumer} used to
     *      disable/enable the application control action that triggered the
     *      background operation.
     *      May be null to do nothing.
     *
     ***********************************************************************
     */
    public EncProgressListener(
        ProgressMonitor progMonitor,
        Reporter reporter,
        SwingWorker<T,V> worker,
        Consumer<T> resultProc,
        BooleanConsumer actionEnableController)
    {
        super(progMonitor, reporter);
        mWorkerThread =
            Objects.requireNonNull(worker, "'worker' must not be null");
        mResultProc =
            Objects.requireNonNull(
                resultProc, "'resultProc' must not be null");
        mActionEnableController =
            Objects.requireNonNullElse(
                actionEnableController, BooleanConsumer.DO_NOTHING);
    }

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void cancelExecution()
    {
        if (!mWorkerThread.isDone())
        {
            mWorkerThread.cancel(true);
        }
    } /* cancelExecution */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void handleDone()
    {
        try
        {
            if (!mWorkerThread.isCancelled())
            {
                mResultProc.accept(mWorkerThread.get());
            }
        }
        catch (Exception ex)
        {
            if (!mWorkerThread.isCancelled())
            {
                mReporter.report(ex);
            }
        }
        finally
        {
            closeMonitor();
            mActionEnableController.accept(true);
        }
    } /* handleDone */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void handleStarted()
    {
        super.handleStarted();
        mActionEnableController.accept(false);
    } /* handleStarted */
}
