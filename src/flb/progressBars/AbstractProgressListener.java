/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author FLB
 * @since 20260629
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
import java.beans.PropertyChangeListener;
import java.util.Objects;

import javax.swing.SwingWorker;

import flb.function.BooleanConsumer;
import flb.util.Reporter;

/**
 * This abstraction provides a {@link PropertyChangeListener} implementation
 * for handling all types of progress indicators: {@link ProgressIndicator},
 *
 * {@link javax.swing.JProgressBar}, and
 * {@link javax.swing.ProgressMonitor}.
 *
 * <p>
 *
 * All property members of {@link ProgressPropertyNames} are supported by
 * the provided {@link #processChangeEvent} method that is called by the
 * provided {@link #propertyChange} method implementation.
 *
 * </p><p>
 *
 * The various abstract methods do not have implementations at this level
 * because their implementation depends on the type of "progress indicator"
 * being used. However, this package provides implementations for each of
 * the the indicator types that solves that implementation issue.
 *
 * </p><p>
 *
 * Logic in the major method implementations contains debug and exception
 * reports that can be handled by a {@link Reporter} that allows the
 * application to implement some form of user notification for these issues.
 * Providing null for said reporter will silence all those reports.
 *
 * </p>
 *
 * <h2>Automated Updaters</h2>
 * <div style="margin-left: +2em;">
 *   <p>
 *
 *     The {@link javax.swing.JProgressBar} class provides for a string that
 *     overlays the progress indicator and therefore the
 *
 *     {@link ProgressIndicator} class does also.  That string can be either
 *     updated externally, or automatically as an integer percentage. The
 *     {@link javax.swing.ProgressMonitor} does not support that feature,
 *     but is does support a "note string" that can be updated externally.
 *     The {@link ProgressIndicator} class also supports a "note string" as
 *     well as a "label string" that can be externally updated.
 *
 *   </p><p>
 *
 *     Since this "listener" class supports all three types of progress
 *     displays, it also has the ability to provide for automatically
 *     updating any/all of those strings supported by the specific display
 *     implementation.  This implementation requires that:
 *
 *   </p>
 *   <ul>
 *     <li>
 *       The needed getters function properly. Those are:
 *       <ul>
 *         <li>{@link #getMaximum}</li>
 *         <li>{@link #getMinimum}</li>
 *         <li>{@link #getProgress}</li>
 *       </ul>
 *     </li>
 *     <li>
 *       The following setter implementations call the {@link fireUpdaters}
 *       method.
 *       <ul>
 *         <li>{@link #setMaximum}</li>
 *         <li>{@link #setMinimum}</li>
 *         <li>{@link #setProgress}</li>
 *       </ul>
 *     </li>
 *   </ul>
 *   <p>
 *
 *     Clearly these only work for the supported strings, but that does not
 *     place any additional requirements on an implementation of this class
 *     other than to silently ignore string setters that cannot be
 *     supported.
 *
 *     <br/><b>Note</b> that this class only supports a single automated
 *     setter per settable string item.
 *
 *   </p>
 *
 *   <h3>Regarding Note Values</h3>
 *   <div style="margin-left: +2em;">
 *     <p>
 *       The concept of a "note" being supported by both the
 *
 *       {@link javax.swing.ProgressMonitor} and {@link ProgressIndicator}
 *
 *       implementations, allows for some additional customization.  This
 *       abstraction allows for defining a prefix and suffix for the text
 *       being assigned to the "note".  This has the side-effect that when
 *       the "note" property is set by a change event, any pre-defined
 *       prefix and suffix are also applied to the given text value.
 *
 *     </p>
 *   </div>
 * </div>
 *
 * <h2>Handling Thread Results</h2>
 * <div style="margin-left: +2em;">
 *   <p>
 *     The results produced by the thread execution can be handled in one of
 *     the following ways:
 *   </p>
 *   <ul>
 *     <li>
 *       Totally internally within the methods called during thread
 *       execution.  <br/>Somehow one would likely still want to re-enable
 *       the control that triggered the background execution using one of
 *       the other methods in this list.
 *     </li>
 *     <li>
 *       By overriding the {@link javax.swing.SwingWorker#done} method in
 *       the thread implementation.
 *     </li>
 *     <li>
 *       By overriding the {@link #handleDone} method in this class.
 *     </li>
 *   </ul>
 *   <p>
 *
 *     Assuming that the {@link Reporter} instance handed to this class is
 *     also available in the "worker" implementation instance, the
 *     processing required in either of the last two method should look
 *     something like:
 *
 *   </p>
 *   <pre style="margin-left: +2em; border-style: solid; border-radius: 0.5em; width: 90%;">{@code
 *     // declare whichever "done method" is needed by the implementation.
 *     @Override
 *     void doneMethod()
 *     {
 *         try
 *         {
 *             resultType result = threadInstance.get();
 *             process(result);
 *         }
 *         catch (Exception ex)
 *         {
 *             // User should not need to be informed that cancel occurred.
 *             if (! threadInstance.isCancelled())
 *             {
 *                 reporter.report(ex);
 *             }
 *         }
 *         // re-enable background action trigger
 *     }
 *   }</pre>
 * </div>
 *
 * @see ProgressListenerForProgressBar
 * @see ProgressListenerForProgressIndicator
 * @see ProgressListenerForProgressMonitor
 *
 ***************************************************************************
 */
public abstract class AbstractProgressListener
    implements PropertyChangeListener
{
    /** {@link Reporter} to use for reporting unexpected issues. */
    protected final Reporter mReporter;

    private BooleanConsumer mEnableController = BooleanConsumer.DO_NOTHING;

    private ProgressStringGenerator mLabelStrGen = null;
    private ProgressStringGenerator mNoteStrGen = null;
    private ProgressStringGenerator mProgressStrGen = null;

    private String mNotePfx = "";
    private String mNoteSfx = "";
    private String mNoteMainText = "";

    /**
     * Default constructor for class AbstractProgressListener creates
     * a listener that ignores all reports.
     *
     ***********************************************************************
     */
    public AbstractProgressListener()
    {
        this(null);
    } /* AbstractProgressListener */

    /**
     * Constructor for class AbstractProgressListener creates a listener
     * that uses the given {@link Reporter} to report unexpected things that
     * occur.
     *
     * @param reporter {@link Reporter} to call when something unexpected
     *      occurs.
     *
     ***********************************************************************
     */
    public AbstractProgressListener(Reporter reporter)
    {
        mReporter = (null == reporter) ? Reporter.IGNORE : reporter;

    } /* AbstractProgressListener */

    /**
     * Progress-indicator access method to obtain the indicator's current
     * Maximum value.
     *
     * @return The indicator's current Maximum value.
     *
     ***********************************************************************
     */
    public abstract int getMaximum();

    /**
     * Progress-indicator access method to obtain the indicator's current
     * Minimum value.
     *
     * @return The indicator's current Minimum value.
     *
     ***********************************************************************
     */
    public abstract int getMinimum();

    /**
     * Progress-indicator access method to obtain the indicator's current
     * Progress value.
     *
     * @return The indicator's current Progress value.
     *
     ***********************************************************************
     */
    public abstract int getProgress();

    /**
     * Progress-indicator access method to set the indicator's current
     * Label value.
     *
     * @param text New value to set as the indicator's current Label
     *      value.
     *
     ***********************************************************************
     */
    public abstract void setLabel(String text);

    /**
     * Progress-indicator access method to set the indicator's current
     * Maximum value.
     *
     * @param newVal New value to set as the indicator's current Maximum
     *      value.
     *
     ***********************************************************************
     */
    public abstract void setMaximum(int newVal);

    /**
     * Progress-indicator access method to set the indicator's current
     * Minimum value.
     *
     * @param newVal New value to set as the indicator's current Minimum
     *      value.
     *
     ***********************************************************************
     */
    public abstract void setMinimum(int newVal);

    /**
     * Progress-indicator access method to set the indicator's current
     * Progress value.
     *
     * @param newVal New value to set as the indicator's current Progress
     *      value.
     *
     ***********************************************************************
     */
    public abstract void setProgress(int newVal);

    /**
     * Progress-indicator access method to set the indicator's current
     * Note value.
     *
     * <b>Note</b> that this method should only be called by the internal
     * listener logic.  Calling this method directly will result in setting
     * the progress "note" text directly without applying "prefix" and/or
     * "suffix" values.  The {@link #setNoteMainText} is the method that
     * should be called externally to properly set the note's text value.
     *
     * @param text New value to set as the indicator's current Note
     *      value.
     *
     ***********************************************************************
     */
    protected abstract void setNote(String text);

    /**
     * Progress-indicator access method to set the indicator's current
     * Text String value.
     *
     * @param text New value to set as the indicator's current Text String
     *      value.
     *
     ***********************************************************************
     */
    public abstract void setText(String text);

    /**
     * Method called when state-event DONE occurs.
     *
     * The default implementation calls
     * {@code mEnableController.accept(true)}
     *
     ***********************************************************************
     */
    public void handleDone()
    {
        mEnableController.accept(true);

    } /* handleDone */

    /**
     * Method called when state-event STARTED occurs.
     *
     * The default implementation calls
     * {@code mEnableController.accept(false)} followed by
     * {@code this.setProgress(this.getMinimum())}.
     *
     ***********************************************************************
     */
    public void handleStarted()
    {
        mEnableController.accept(false);
        this.setProgress(this.getMinimum());
    } /* handleStarted */

    /**
     * Method called after setting a value that would effect progress
     * percentage indication.
     *
     ***********************************************************************
     */
    protected void fireUpdaters()
    {
        int max = getMaximum();
        int min = getMinimum();
        int prog = getProgress();

        if (null != mLabelStrGen)
        {
            setLabel(mLabelStrGen.genString(min, max, prog));
        }
        if (null != mNoteStrGen)
        {
            setNoteMainText(mNoteStrGen.genString(min, max, prog));
        }
        if (null != mProgressStrGen)
        {
            setText(mProgressStrGen.genString(min, max, prog));
        }
        /*
        else
        {
            System.out.println("ProgStrGen is null");
        } // */
    } /* fireUpdaters */

    /**
     * Sets the {@link BooleanConsumer} called on the event thread when the
     * task being listened to is started and completes in order to disable
     * and enable the applicationn's thread action control.
     *
     * This function is passed false by the default {@link #handleStarted}
     * implementation and true by the default {@link #handleDone}
     * implementation so that it works as a simple call to a control item's
     *
     * {@code setEnabled()} method.
     *
     * @param enabler {@link BooleanConsumer} to call when thread is started
     *      and completed.
     *
     ***********************************************************************
     */
    public void setEnabler(BooleanConsumer enabler)
    {
        mEnableController =
            Objects.requireNonNullElse(enabler, BooleanConsumer.DO_NOTHING);
    } /* setEnabler */

    /**
     * Sets the automatic string-generator for the "label" string.
     *
     * @param strGen {@link ProgressStringGenerator} to be used; null can be
     *      used to delete an unwanted one.
     *
     ***********************************************************************
     */
    public void setLabelStrGen(ProgressStringGenerator strGen)
    {
        mLabelStrGen = strGen;
    } /* setLabelStrGen */

    /**
     * Sets the automatic string-generator for the "note" string.
     *
     * @param strGen {@link ProgressStringGenerator} to be used; null can be
     *      used to delete an unwanted one.
     *
     ***********************************************************************
     */
    public void setNoteStrGen(ProgressStringGenerator strGen)
    {
        mNoteStrGen = strGen;
    } /* setNoteStrGen */

    /**
     * Sets the "main" text for the "note" string.
     *
     * <b>Note</b> that this calls {@link #setNote} and therefore should not
     * be called from within that implementation.
     *
     * @param mainText {@link String} to place in the "note" between the
     *      current prefix and suffix.
     *
     ***********************************************************************
     */
    public void setNoteMainText(String mainText)
    {
        mNoteMainText = Objects.requireNonNullElse(mainText, "");
        updateNoteText();
    } /* setNoteMainText */

    /**
     * Sets the "prefix" text for the "note" string.
     *
     * @param text {@link String} to apply as a "prefix" to the "note"
     *      text value.
     *
     ***********************************************************************
     */
    public void setNotePrefix(String text)
    {
        mNotePfx = Objects.requireNonNullElse(text, "");
        updateNoteText();
    } /* setNotePrefix */

    /**
     * Sets the "suffix" text for the "note" string.
     *
     * @param text {@link String} to apply as a "suffix" to the "note"
     *      text value.
     *
     ***********************************************************************
     */
    public void setNoteSuffix(String text)
    {
        mNoteSfx = Objects.requireNonNullElse(text, "");
        updateNoteText();
    } /* setNoteSuffix */

    /**
     * Convenience method that sets the current progress value to the
     * current minimum progress value.
     *
     ***********************************************************************
     */
    public void setProgressToMinimum()
    {
        this.setProgress(this.getMinimum());
    }

    /**
     * Sets the automatic string-generator for the "progress" string. that
     * overlays the display when supported.
     *
     * @param strGen {@link ProgressStringGenerator} to be used; null can be
     *      used to delete an unwanted one.
     *
     ***********************************************************************
     */
    public void setProgressStrGen(ProgressStringGenerator strGen)
    {
        mProgressStrGen = strGen;
    } /* setProgressStrGen */

    /**
     * Updates the text for the "note" string by concatenating the current
     * values of the three segments and passing the result to
     *
     * {@link #setNote}.
     *
     ***********************************************************************
     */
    protected void updateNoteText()
    {
        setNote(mNotePfx + mNoteMainText + mNoteSfx);
    } /* setNoteMainText */

    /**
     * Action method that performs the actual event processing.
     *
     * @param evt {@link PropertyChangeEvent} to be processed.
     *
     ***********************************************************************
     */
    protected void processChangeEvent(PropertyChangeEvent evt)
    {
        try
        {
            ProgressPropertyNames eventId =
                ProgressPropertyNames.valueOf(evt.getPropertyName());

            switch(eventId)
            {
            case progress:
                this.setProgress((Integer)evt.getNewValue());
                break;
            case note:
                this.setNoteMainText(evt.getNewValue().toString());
                break;
            case note_prefix:
                this.setNotePrefix(evt.getNewValue().toString());
                break;
            case note_suffix:
                this.setNoteSuffix(evt.getNewValue().toString());
                break;
            case label:
                this.setLabel(evt.getNewValue().toString());
                break;
            case maximum:
                this.setMaximum((Integer)evt.getNewValue());
                break;
            case minimum:
                this.setMinimum((Integer)evt.getNewValue());
                break;
            case state:
                SwingWorker.StateValue newState =
                    (SwingWorker.StateValue)evt.getNewValue();
                switch(newState)
                {
                case DONE:
                    this.handleDone();
                    break;
                case STARTED:
                    this.handleStarted();
                    break;
                default:
                    mReporter.reportDebug(
                        "ProgressListener: Unexpected new State value: "
                        + newState.toString());
                    break;
                }
                break;
            default:
                mReporter.reportDebug(
                    "ProgressListener: Unexpected EventName value: "
                    + eventId.toString());
                break;
            }
        }
        catch (Exception ex)
        {
            mReporter.report("ProgressListener-", ex);
        }
    } /* processChangeEvent */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt)
    {
        processChangeEvent(evt);

    } /* propertyChange */
}
