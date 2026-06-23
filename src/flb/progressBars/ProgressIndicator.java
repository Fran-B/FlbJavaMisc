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
 * implementation similar to a {@link javax.swing.ProgressMonitor} with the
 * following differences:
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
 *     Supports an optional {@link ProgressStringSetter} in place of the
 *     standard percentage.  The standard percentage only shows an integer
 *     percentage.  The "setter" interface allows for implementation of an
 *     arbitrary string that can be made functional regardless of range.
 *    </li>
 *   </ul>
 *
 * Note that swing is not thread-safe so interactions should only occur
 * either before active use or from the event thread using property-changes.
 * This applies to all "set" methods of this object also.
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
    private final ProgressStringSetter mStringSetter;
    private final JProgressBar mProgressBar = new JProgressBar();

    /*
    // Constants to later inherit from UiGlobals
    private final int H_SPACE = 2;
    private final int V_SPACE = 2;
    //*/

    private boolean mDebug = false;

    /**
     * Default constructor for class ProgressIndicator
     *
     * Sets up a simple horizontal progress bar without Label or Note
     * support with default range of {@code 0..100}.
     *
     ***********************************************************************
     */
    public ProgressIndicator()
    {
        this(null);
    } /* ProgressIndicator */

    /**
     * Min-Max constructor for class ProgressIndicator
     *
     * Sets up a simple horizontal progress bar without Label or Note
     * support, using a specified progress range.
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
     * Constructor for class ProgressIndicator
     *
     * Sets up a progress-indicator with the given label but without note
     * support using a default progress range of {@code 0..100}.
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
     * @param progStrSetter {@link ProgressStringSetter} to use for setting
     *      the progress string.  May be null to do nothing.
     *
     ***********************************************************************
     */
    public ProgressIndicator(
        String label, boolean supportNote, ProgressStringSetter progStrSetter)
    {
        this(0, 100, label, supportNote, progStrSetter);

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
     * @param progStrSetter {@link ProgressStringSetter} to use for setting
     *      the progress string.  May be null to do nothing.
     *
     ***********************************************************************
     */
    public ProgressIndicator(
        int min, int max,
        String label, boolean supportNote, ProgressStringSetter progStrSetter)
    {
        mLabel = createLabel(label);
        mNote = createLabel(supportNote ? " " : null);
        mStringSetter =
            (null == progStrSetter)
            ? ProgressStringSetter.DO_NOTHING
            : progStrSetter;

        /* **** Indicator height does not seem to change
        JLabel lbl = new JLabel(" ");
        System.out.println(
            "ProgInd Label minSize=" + lbl.getMinimumSize().toString()
            + ", prefSize=" + lbl.getPreferredSize().toString());
        System.out.println(
            "progIndBar minSize=" + mProgressBar.getMinimumSize().toString()
            + ", prefSize=" + mProgressBar.getPreferredSize().toString()
            + ", maxSize=" + mProgressBar.getMaximumSize().toString()
            );

        int baseH = (int)mProgressBar.getPreferredSize().getHeight();
        int width = (int)mProgressBar.getPreferredSize().getWidth();
        int height = (int)(baseH * 5);

        mProgressBar.setMinimum(min);
        mProgressBar.setMaximum(max);
        mProgressBar.setPreferredSize(new Dimension(width, height));

        width = (int)mProgressBar.getMinimumSize().getWidth();
        mProgressBar.setMinimumSize(new Dimension(width, height));

        width = (int)mProgressBar.getMaximumSize().getWidth();
        mProgressBar.setMaximumSize(new Dimension(width, baseH * 5));

        System.out.println(
            "progIndBar minSize=" + mProgressBar.getMinimumSize().toString()
            + ", prefSize=" + mProgressBar.getPreferredSize().toString()
            + ", maxSize=" + mProgressBar.getMaximumSize().toString()
            );

        System.out.println(
            "progInd progSetter="
            + mStringSetter.getClass().toGenericString());
        // **** */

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
     * Directly sets the progress value and updates the "progress string"
     * when a "progress string" is being supported.
     *
     * @param value new value for progress.
     *
     ***********************************************************************
     */
    public void setValue(int value)
    {
        mProgressBar.setValue(value);
        mStringSetter.setProgressString(mProgressBar);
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
     *
     ***********************************************************************
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt)
    {
        try
        {
            ProgressPropertyNames eventId =
                ProgressPropertyNames.valueOf(evt.getPropertyName());

            switch(eventId)
            {
            case progress:
                int progress = (Integer)evt.getNewValue();
                this.setValue(progress);
                break;
            case note:
                setLabelText(mNote, evt.getNewValue().toString());
                break;
            case label:
                setLabelText(mLabel, evt.getNewValue().toString());
                break;
            case maximum:
                mProgressBar.setMaximum((Integer)evt.getNewValue());
                break;
            case minimum:
                mProgressBar.setMinimum((Integer)evt.getNewValue());
                break;
            case state:
                SwingWorker.StateValue newState =
                    (SwingWorker.StateValue)evt.getNewValue();
                switch(newState)
                {
                case DONE:
                    break;
                case STARTED:
                    this.setValue(mProgressBar.getMinimum());
                    break;
                default:
                    if (mDebug) // else ignore
                    {
                        System.out.println(
                            "ProgInd: Unexpected new State value: "
                            + newState.toString());
                    }
                    break;
                }
                break;
            default:
                if (mDebug) // else ignore
                {
                    System.out.println(
                        "ProgInd: Unexpected EventName value: "
                        + eventId.toString());
                }
                break;
            }
        }
        catch (Exception ex)
        {
            if (mDebug) // else ignore
            {
                System.out.println(
                    "ProgInd: Unexpected change event exception: "
                    + ex.getMessage());
            }
        }
    }
}
