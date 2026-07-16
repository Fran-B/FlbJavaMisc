/**
 *
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20251012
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
package flb.progressBars;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.Box;
//import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

import flb.util.Reporter;
import flb.gui.UiGlobals;

/**
 * {@link javax.swing.JComponent} to display progress information.
 * <p>
 *
 * A {@link JProgressBar} is a simple object that fills all available
 * horizontal space and does not provide for any type of label.
 *
 * A {@link javax.swing.ProgressMonitor} provides a popup-style progress
 * dialog that allows for both a static description and dynamic state-note.
 *
 * This {@link javax.swing.JComponent} provides a display panel
 * implementation containing a {@link JProgressBar} and other components
 * similar to a {@link javax.swing.ProgressMonitor} with the following
 * differences:
 *
 * <ul>
 *   <li>
 *     Allows the description to also be dynamically changed.
 *   </li>
 *   <li>
 *      Implements the {@link PropertyChangeListener} interface that
 *      responds to the {@link ProgressPropertyNames}.<br/>
 *
 *      This automatically sets the progress to minimum when the
 *
 *      {@link SwingWorker} or {@link ProgressWorker} starts.
 *   </li>
 *   <li>
 *     Provides access to its {@link ProgressListenerForProgressIndicator}
 *     allowing one to set the various features supported by that
 *     implementation.
 *    </li>
 *   </ul>
 *
 * Note that swing is not thread-safe so interactions should only occur
 * either before active use or from the event thread using property-changes.
 * This applies to all "set" methods of this object as well as those of its
 * {@link JProgressBar} and {@link ProgressListenerForProgressIndicator}
 * implementations.
 *
 * @see MultiProgressIndicator
 * @see flb.gui.PropertyDisplayDialog
 *
 ***************************************************************************
 */
public class ProgressIndicator extends JPanel
    implements PropertyChangeListener, UiGlobals
{
    private final JLabel mLabel;
    private final JLabel mNote;
    private final JProgressBar mProgressBar = new JProgressBar();
    private final ProgressListenerForProgressIndicator mProgressListener;

    private boolean mDebug = false;

    /**
     * Default constructor for class ProgressIndicator
     *
     * Sets up a simple horizontal progress bar without support for Label,
     * Note or listener-reporter, using a default range of {@code 0..100}.
     *
     ***********************************************************************
     */
    public ProgressIndicator()
    {
        this(null);
    } /* ProgressIndicator */

    /**
     * Constructor for class ProgressIndicator with support only for a
     * Note.
     *
     * Sets up a simple horizontal progress bar with support only for a
     * Note, using a default range of {@code 0..100}.
     *
     * @param supportNote Set true to create support for a note, false to
     *      disable it.   Initial note will be blank.
     *
     ***********************************************************************
     */
    public ProgressIndicator(boolean supportNote)
    {
        this(null, supportNote);
    } /* ProgressIndicator */

    /**
     * Constructor for class ProgressIndicator with label.
     *
     * Sets up a progress-indicator with the given label but without Note or
     * listener-reporter support using a default progress range of
     *
     * {@code 0..100}.
     *
     * <b>Note</b> that a null label will cause label to also not be
     * supported, but an empty label will support a label that can be
     * altered at runtime.
     *
     * @param label String to use as the label text, at least initially.
     *
     ***********************************************************************
     */
    public ProgressIndicator(String label)
    {
        this(label, false);

    } /* ProgressIndicator */

    /**
     * Min-Max constructor for class ProgressIndicator
     *
     * Sets up a simple horizontal progress bar without support for Label,
     * Note or listener-reporter, using a specified progress range.
     *
     * @param min Minimum progress value.
     * @param max Maximum progress value.
     *
     ***********************************************************************
     */
    public ProgressIndicator(int min, int max)
    {
        this(min, max, null);
    } /* ProgressIndicator */

    /**
     * Min-Max, Note constructor for class ProgressIndicator
     *
     * Sets up a simple horizontal progress bar without support for Label
     * or listener-reporter, using a specified progress range.
     *
     * @param min Minimum progress value.
     * @param max Maximum progress value.
     *
     * @param supportNote Set true to create support for a note, false to
     *      disable it.   Initial note will be blank.
     *
     ***********************************************************************
     */
    public ProgressIndicator(int min, int max, boolean supportNote)
    {
        this(min, max, null, supportNote);
    } /* ProgressIndicator */

    /**
     * Constructor for class ProgressIndicator
     *
     * Sets up a progress-indicator with the given label but without note
     * support using a specified progress range.
     *
     * <b>Note</b> that a null label will cause label to also not be
     * supported, but an empty label will support a label that can be
     * altered at runtime.
     *
     * @param min Minimum progress value.
     * @param max Maximum progress value.
     *
     * @param label String to use as the label text, at least initially.
     *
     ***********************************************************************
     */
    public ProgressIndicator(int min, int max, String label)
    {
        this(min, max, label, false);

    } /* ProgressIndicator */

    /**
     * Constructor for class ProgressIndicator with support for a "note"
     * string.
     *
     * Sets up a progress indicator with the given label and support for a
     * note-string as defined using a default progress range of
     * {@code 0..100}.
     *
     * <b>Note</b> that a null label will cause the "label" to also not be
     * supported, but an empty label will support a "label" that can be
     * altered at runtime.
     *
     * @param label String to use as the label text, at least initially.
     *
     * @param supportNote Set true to create support for a note, false to
     *      disable it.   Initial note will be blank.
     *
     ***********************************************************************
     */
    public ProgressIndicator(String label, boolean supportNote)
    {
        this(label, supportNote, null);

    } /* ProgressIndicator */

    /**
     * Constructor for class ProgressIndicator with support for a "note"
     * string.
     *
     * Sets up a progress indicator with the given label and support for a
     * note-string as defined using a specified progress range.
     *
     * <b>Note</b> that a null label will cause the "label" to also not be
     * supported, but an empty label will support a "label" that can be
     * altered at runtime.
     *
     * @param min Minimum progress value.
     * @param max Maximum progress value.
     *
     * @param label String to use as the label text, at least initially.
     *
     * @param supportNote Set true to create support for a note, false to
     *      disable it.   Initial note will be blank.
     *
     ***********************************************************************
     */
    public ProgressIndicator(
        int min, int max, String label, boolean supportNote)
    {
        this(min, max, label, supportNote, null);

    } /* ProgressIndicator */

    /**
     * Default range constructor for class ProgressIndicator
     *
     * Sets up a progress indicator with the given label and optional note
     * support and {@link ProgressStringSetter}, using a default progress
     * range of {@code 0..100}
     *
     * <b>Note</b> that a null label will cause the "label" to also not be
     * supported, but an empty label will support a "label" that can be
     * altered at runtime.
     *
     * @param label String to use as the label text, at least initially.
     *
     * @param supportNote Set true to create support for a note, false to
     *      disable it.
     *
     * @param reporter {@link Reporter} for Listener to use for reporting
     *      issues dureing event processing.  May be null to ignore.
     *
     ***********************************************************************
     */
    public ProgressIndicator(
        String label, boolean supportNote, Reporter reporter)
    {
        this(0, 100, label, supportNote, reporter);

    } /* ProgressIndicator */

    /**
     * Full constructor for class ProgressIndicator
     *
     * Sets up a progress indicator with the given label and optional note
     * support and {@link ProgressStringSetter} using a specified progress
     * range.
     *
     * <b>Note</b> that a null label will cause the "label" to also not be
     * supported, but an empty label will support a "label" that can be
     * altered at runtime.
     *
     * @param min Minimum progress value.
     * @param max Maximum progress value.
     *
     * @param label String to use as the label text, at least initially.
     *
     * @param supportNote Set true to create support for a note, false to
     *      disable it.
     *
     * @param reporter {@link Reporter} for Listener to use for reporting
     *      issues dureing event processing.  May be null to ignore.
     *
     ***********************************************************************
     */
    public ProgressIndicator(
        int min, int max,
        String label, boolean supportNote, Reporter reporter)
    {
        mLabel = createLabel(label);
        mNote = createLabel(supportNote ? " " : null);
        mProgressListener =
            new ProgressListenerForProgressIndicator(this, reporter);
        setup();

    } /* ProgressIndicator */

    /**
     * Gets the {@link JLabel} on this panel so that it can be
     * customized as desired.
     *
     * <p>Note that this may return null when no label is supported.
     *
     * @return The {@link JLabel} on this panel.
     *
     ***********************************************************************
     */
    public JLabel getLabel()
    {
        return mLabel;
    }

    /**
     * Gets the {@link ProgressListenerForProgressIndicator} that this is
     * using for its {@link PropertyChangeListener} implementation so that
     * it can be customized as desired.
     *
     * @return The {@link ProgressListenerForProgressIndicator} in use by
     *      this panel.
     *
     ***********************************************************************
     */
    public ProgressListenerForProgressIndicator getListener()
    {
        return mProgressListener;
    }

    /**
     * Gets the {@link JProgressBar} on this panel so that it can be
     * customized as desired.
     *
     * <p>Note that swing is not thread-safe so interactions should occur
     * either before active use or from the event thread.
     *
     * @return The {@link JProgressBar} on this panel.
     *
     ***********************************************************************
     */
    public JProgressBar getProgressBar()
    {
        return mProgressBar;
    }

    /**
     * Directly sets the text of the label if one is supported.
     *
     * @param text String containing new text for the label.
     *
     ***********************************************************************
     */
    public void setLabel(String text)
    {
        setLabelText(mLabel, text);
    }

    /**
     * Directly sets the text of the note if one is supported.
     *
     * @param text String containing new text for the note.
     *
     ***********************************************************************
     */
    public void setNote(String text)
    {
        setLabelText(mNote, text);
    }

    /**
     * Internal method to conditionally set a label's text.
     *
     * @param label JLabel whose text should be changed.
     *
     * @param text String containing the text for the label.  Passing null
     *      will cause empty string to be used when label is not null.
     *
     ***********************************************************************
     */
    private void setLabelText(JLabel label, String text)
    {
        if (null != label)
        {
            label.setText((null != text) ? text : "");
        }
    }

    /**
     * Internal setup method used to conditionally create a {@link JLabel}
     *
     * @param text String containing the text for the label.  Use null to
     *      cause null to be returned.
     *
     * @return {@link JLabel} initially containing the text when provided.
     *      Null when the provided string is null.
     *
     ***********************************************************************
     */
    private JLabel createLabel(String text)
    {
        JLabel result = null;
        if (null != text)
        {
            result = new JLabel(text.isEmpty() ? " " : text,
                                SwingConstants.CENTER);
        }
        return result;
    }

    /**
     * Internal method used to setup this {@link javax.swing.JComponent}.
     *
     ***********************************************************************
     */
    private void setup()
    {
        this.setLayout(new BorderLayout());
        if (null != mLabel)
        {
            this.add(mLabel, BorderLayout.NORTH);
        }
        int hSpace = 5;
        Box hBox = Box.createHorizontalBox();
        hBox.add(Box.createHorizontalStrut(hSpace));
        hBox.add(mProgressBar);
        hBox.add(Box.createHorizontalStrut(hSpace));
        this.add(hBox, BorderLayout.CENTER);

        if (null != mNote)
        {
            this.add(mNote, BorderLayout.SOUTH);
        }
    }

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt)
    {
        mProgressListener.processChangeEvent(evt);
    }
}
