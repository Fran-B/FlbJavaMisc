/**
 * Copyright (C) 2023 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20231123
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
package flb.gui;

import java.util.function.Predicate;
import java.util.List;

import java.awt.BorderLayout;
import java.awt.Dialog.ModalityType;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Window;
import java.util.Collection;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/**
 * Dialog for entering or modifying information in Multiple String Fields.
 *
 * When editing an object that contains multiple fields, it is useful
 * to be able to provide user access to all those fields.  This dialog
 * provides the ability to display that information and provide user
 * controls for properly responding to the caller by providing the
 * user with two choices: Save or Cancel.
 *
 * <p>
 *
 * Use of either one will cause the setVisible() method to return. The
 * {@link isSaveNeeded} method can then be called to determine if the user
 * chose "save" rather than "cancel".
 *
 * </p><p>
 *
 * There is also the ability to supply a "validating"
 *
 * {@link Predicate} for this dialog to help ensure the input is
 * valid.  When this is supplied, the user will not be allowed to use
 * the "save" button to close this dialog unless the provided
 *
 * {@link Predicate} returns true.
 *
 * </p>
 ***************************************************************************
 */
public class MultiStringFieldDialog extends JDialog
{
    /** Panel containing field content. */
    protected final MultiStringFieldContentPanel mContentPanel;

    /** Button for user to use to cancel changes. */
    //private final JButton mCancelButton = new JButton("Cancel");
    /** Button for user to use to Save the input changes. */
    //private final JButton mSaveButton = new JButton("Save");
    //private final Predicate<MultiStringFieldDialog> mValidator;
    /** Flag indicating that Save is needed. */
    //private boolean mNeedSave = false;

    /** Panel containing control buttons. */
    private final CancelOkayControlPanel mButtonPanel;

    /**
     * Constructor for class MultiStringFieldDialog.
     *
     * <b>Note</b> that the {@code validator} is expected to return true
     * only when the fields contain strings that are considered "valid".
     * Said {@code validator} is expected to provide the user with a dialog
     * indicating what is not valid about the provided strings before
     * returning false.
     *
     * @param owner Window that owns the dialog.
     * @param modal Set true if dialog should be modal.
     * @param labels Collection of strings defining the labels for the input
     *      fields.
     *
     * @param validator {@link Predicate} to use for validating content
     *      before returning with {@link #isSaveNeeded} true.  This may
     *      be null to bypass validation.
     *
     ***********************************************************************
     */
    public MultiStringFieldDialog(
        Window owner,
        boolean modal,
        final Collection<String> labels,
        Predicate<MultiStringFieldDialog> validator)
    {
        super(owner,
              (modal ? ModalityType.DOCUMENT_MODAL : ModalityType.MODELESS));
        mContentPanel = new MultiStringFieldContentPanel(labels);
        //mValidator = validator;

        mButtonPanel =
            ((null == validator)
             ? new CancelOkayControlPanel(this, -1)
             : new CancelOkayControlPanel(this, -1, ()->validator.test(this))
             );
        mButtonPanel.setOkayBtnText("Save");

        setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);

        this.add(mContentPanel, BorderLayout.CENTER);
        this.add(mButtonPanel, BorderLayout.SOUTH);
        this.pack();
    } /* MultiStringFieldDialog */

    /**
     * Gets the panel containing field content.
     *
     * @return {@link MultiStringFieldContentPanel} containing field content.
     *
     *************************************************************************
     */
    public MultiStringFieldContentPanel getContentPanel()
    {
        return mContentPanel;
    } /* getContentPanel */

    /**
     * Gets the current information held by this dialog
     *
     * @return List of Strings containing the information.
     *
     *************************************************************************
     */
    public List<String> getInfo()
    {
        return mContentPanel.getContent();
    } /* getInfo */

    /**
     * Sets the information to be shown and potentially modified.
     *
     * @param data Collection of entry information (strings) to operate upon.
     *
     *************************************************************************
     */
    public void setInfo(Collection<String> data)
    {
        mContentPanel.setContent(data);
        this.pack();
    } /* setInfo */

    /**
     * Creates a panel containing the needed control buttons.
     *
     *************************************************************************
     *  OBSOLETE *** /
    private JPanel createButtonPanel()
    {
        JPanel result = new JPanel();
        Box content = Box.createHorizontalBox();
        content.add(Box.createHorizontalGlue());
        content.add(mCancelButton);
        content.add(Box.createHorizontalGlue());
        content.add(mSaveButton);
        content.add(Box.createHorizontalGlue());

        mCancelButton.addActionListener(new ButtonListener(this, false));
        mSaveButton.addActionListener(new ButtonListener(this, true));

        result.add(content);
        return result;

    } /* createButtonPanel */

    /**
     * Determines if save is needed after dialog is no longer visible.
     *
     * @return True if save is needed.
     *
     *************************************************************************
     */
    public boolean isSaveNeeded()
    {
        return !mButtonPanel.isCancelled();
    } /* isSaveNeeded */

    /**
     * {@inheritDoc}
     *
     * When being made visible, the isSaveNeeded() state is set false
     * so that the caller can use that method to determine if the
     * dialog was closed because the user clicked the "save" button or
     * not.
     *
     *************************************************************************
     */
    public void setVisible(boolean b)
    {
        if (b)
        {
            mButtonPanel.initializeState();
        }
        super.setVisible(b);
    } /* isSaveNeeded */

    /**
     * ActionListener for local buttons
     *
     *************************************************************************
     * OBEOLETE *** /
    private class ButtonListener implements ActionListener
    {
        private final boolean mIsSave;
        private final MultiStringFieldDialog mOwner;

        public ButtonListener(MultiStringFieldDialog owner, boolean isSave)
        {
            mOwner = owner;
            mIsSave = isSave;
        }

        public void actionPerformed(ActionEvent e)
        {
            boolean isOkayToClose = true;
            if (mIsSave)
            {
                if (null != mValidator)
                {
                    isOkayToClose = mValidator.test(mOwner);
                }
            }
            if (isOkayToClose)
            {
                mNeedSave = mIsSave;
                mOwner.setVisible(false);
            }
        }
    } /* ButtonListener */
}
