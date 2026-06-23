/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260405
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
package flb.gui;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Window;

//import javax.swing.Box;
//import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;

/**
 * Dialog template to obtain an input value/object from the user.
 *
 * @param <V> Type of value being obtained from the user.
 *
 * @param <T> Type of {@link JComponent} being used to obtain input from the
 *      user.
 *
 * @see TextInputDialog
 *
 ***************************************************************************
 */
public class InputDialog<V, T extends JComponent & LabeledInput<V>>
    extends JDialog implements UiGlobals
{
    /** Default title used for the dialog is simply "Input" */
    public static String DEFAULT_TITLE = "Input";

    /** Supplied LabeledInput JComponent. */
    private final T mInput;

    private final CancelOkayControlPanel mButtonPanel =
        new CancelOkayControlPanel(this, -1);

    /**
     * Minimal constructor for class InputDialog
     *
     * Creates modal dialog using the {@link DEFAULT_TITLE}.
     *
     * @param owner {@link Window} that owns this dialog.
     *
     * @param inputComponent {@link JComponent} that implements the
     *      {@link LabeledInput} interface for the value being obtained.
     *
     ***********************************************************************
     */
    public InputDialog(Window owner, T inputComponent)
    {
        this(owner, inputComponent, DEFAULT_TITLE);
    } /* InputDialog */

    /**
     * Basic constructor for class InputDialog.
     *
     * Creates a modal dialog with the given title.
     *
     * @param owner {@link Window} that owns this dialog.
     * @param title String to use as dialog title.  May be null or empty.
     *
     * @param inputComponent {@link JComponent} that implements the
     *      {@link LabeledInput} interface for the value being obtained.
     *
     ***********************************************************************
     */
    public InputDialog(Window owner, T inputComponent, String title)
    {
        this(owner, inputComponent, title, true);
    } /* InputDialog */

    /**
     * Simple constructor for class InputDialog with title and modal
     * choice.
     *
     * @param owner {@link Window} that owns this dialog.
     * @param title String to use as dialog title.  May be null or empty.
     *
     * @param inputComponent {@link JComponent} that implements the
     *      {@link LabeledInput} interface for the value being obtained.
     *
     * @param isModal Specifies whether dialog blocks user input to other
     *      top-level windows when shown. If true, the modality type
     *      property is set to DEFAULT_MODALITY_TYPE, otherwise the dialog
     *      is modeless.
     *
     ***********************************************************************
     */
    public InputDialog(Window owner, T inputComponent, String title, boolean isModal)
    {
        this(owner, inputComponent, title,
            (isModal
               ? DEFAULT_MODALITY_TYPE
               : java.awt.Dialog.ModalityType.MODELESS));
    } /* InputDialog */

    /**
     * Full control constructor for class InputDialog.
     *
     * @param owner {@link Window} that owns this dialog.
     * @param title String to use as dialog title.  May be null or empty.
     *
     * @param inputComponent {@link JComponent} that implements the
     *      {@link LabeledInput} interface for the value being obtained.
     *
     * @param modalityType Specifies the {@link ModalityType} for the dialog.
     *
     ***********************************************************************
     */
    public InputDialog(
        Window owner, T inputComponent, String title, ModalityType modalityType)
    {
        super(owner, title, modalityType);

        mInput = inputComponent;

        setLayout(new BorderLayout());

        add(mInput, BorderLayout.NORTH);
        add(mButtonPanel, BorderLayout.SOUTH);
        // *** add(createButtonPanel(), BorderLayout.SOUTH);

        this.validate();
        this.pack();

    } /* InputDialog */

    /* ****
    private JComponent createButtonPanel()
    {
        return new CancelOkayControlPanel(this, -1);
    } /* createButtonPanel */

    /* OBSOLETE begin ****
    private Box createButtonPanel()
    {
        Box box = Box.createHorizontalBox();
        box.add(Box.createHorizontalGlue());

        JButton thisButton = null;

        thisButton = new JButton("Okay");
        thisButton.addActionListener(new OkayActionListener(this));
        box.add(thisButton);
        box.add(Box.createHorizontalGlue());

        thisButton = new JButton("Cancel");
        thisButton.addActionListener(new CancelActionListener(this));
        box.add(thisButton);
        box.add(Box.createHorizontalGlue());

        return box;

    } /* createButtonPanel * /

    private class CancelActionListener implements ActionListener
    {
        private final JDialog mParent;

        public CancelActionListener(JDialog parent)
        {
            mParent = parent;
        }
        public void actionPerformed(ActionEvent e)
        {
            mParent.setVisible(false);
        }

    } /* CancelActionListener * /

    private class OkayActionListener implements ActionListener
    {
        private final JDialog mParent;

        public OkayActionListener(JDialog parent)
        {
            mParent = parent;
        }
        public void actionPerformed(ActionEvent e)
        {
            mIsOkay = true;
            mParent.setVisible(false);
        }

    } /* OkayActionListener * /
    **** OBSOLETE end **** */

    /**
     * Clears any input content entered during a previous use.
     *
     * When an instance of this dialog is used multiple times during
     * applicaiton operation subsequent uses will still contain the previous
     * user input.  Calling this before calling {@link #requestUserInput}
     * will clear any such previous input thus preventing reuse by the user.
     *
     * <p>
     *
     * <b>Note</b> that leaving previous input in place will not prevent
     * null from being returned when the user cancels the input.  Therefore,
     * it is safe to not call this method.
     *
     * </p>
     ***********************************************************************
     */
    public void clearInput()
    {
    }

    /**
     * Displays this dialog with a given prompt title.
     *
     * @param promptStr Single line of text to use as a prompt title.
     *      Use null to not change dialog title.
     *
     * @return Value the user input, null when user cancelled.
     *
     ***********************************************************************
     */
    public V requestUserInput(String promptStr)
    {
        V result = null;

        if (null != promptStr)
        {
            this.setTitle(promptStr);
        }
        mButtonPanel.initializeState();

        this.setVisible(true);

        if (!mButtonPanel.isCancelled())
        {
            result = mInput.getValue();
        }
        return result;

    } /* requestUserInput */
}
