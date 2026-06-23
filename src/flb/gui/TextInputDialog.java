/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251230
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
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Window;

import javax.swing.Box;
//import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Dialog to obtain plain text input.
 *
 * This uses a text-area rather than a simple text-field thus allowing for
 * a large amount of text input.
 *
 * @see InputDialog
 *
 ***************************************************************************
 */
public class TextInputDialog extends JDialog implements UiGlobals
{
    /** Default title used for the dialog  is simply "Input" */
    public static String DEFAULT_TITLE = "Input";

    /** Area for displaying input prompt */
    private final JLabel mPromptDisplay = new JLabel("");

    /** Flag indicating user said Okay. */
    //private boolean mIsOkay = false;

    /** Text area where data is displayed. */
    private final JTextArea mTextPanel = new JTextArea();
    private final JScrollPane mScrollPane = new JScrollPane(mTextPanel);

    private final CancelOkayControlPanel mButtonPanel =
        new CancelOkayControlPanel(this, -1);

    /**
     * Minimal constructor for class TextInputDialog.
     *
     * Creates modal dialog using the {@link DEFAULT_TITLE}.
     *
     * @param owner {@link Window} that owns this dialog.
     *
     ***********************************************************************
     */
    public TextInputDialog(Window owner)
    {
        this(owner, DEFAULT_TITLE);
    } /* TextInputDialog */

    /**
     * Basic constructor for class TextInputDialog.
     *
     * Creates a modal dialog with the given title.
     *
     * @param owner {@link Window} that owns this dialog.
     * @param title String to use as dialog title.  May be null or empty.
     *
     ***********************************************************************
     */
    public TextInputDialog(Window owner, String title)
    {
        this(owner, title, true);
    } /* TextInputDialog */

    /**
     * Simple constructor for class TextInputDialog with title and modal
     * choice.
     *
     * @param owner {@link Window} that owns this dialog.
     * @param title String to use as dialog title.  May be null or empty.
     *
     * @param isModal Specifies whether dialog blocks user input to other
     *      top-level windows when shown. If true, the modality type
     *      property is set to DEFAULT_MODALITY_TYPE, otherwise the dialog
     *      is modeless.
     *
     ***********************************************************************
     */
    public TextInputDialog(Window owner, String title, boolean isModal)
    {
        this(owner, title,
            (isModal
               ? DEFAULT_MODALITY_TYPE
               : java.awt.Dialog.ModalityType.MODELESS));
    } /* TextInputDialog */

    /**
     * Full control constructor for class TextInputDialog.
     *
     * @param owner {@link Window} that owns this dialog.
     * @param title String to use as dialog title.  May be null or empty.
     *
     * @param modalityType Specifies the {@link ModalityType} for the dialog.
     *
     ***********************************************************************
     */
    public TextInputDialog(
        Window owner, String title, ModalityType modalityType)
    {
        super(owner, title, modalityType);

        setLayout(new BorderLayout());

        add(createPromptPanel(), BorderLayout.NORTH);
        add(mButtonPanel, BorderLayout.SOUTH);
        // *** add(createButtonPanel(), BorderLayout.SOUTH);

        mTextPanel.setEditable(true);
        mScrollPane.setPreferredSize(
            new Dimension(STD_DLG_COMPONENT_PREF_DIM));

        add(mScrollPane, BorderLayout.CENTER);

        //this.setSize(640, 480);

    } /* TextInputDialog */

    private Box createPromptPanel()
    {
        Box box = Box.createHorizontalBox();
        box.add(Box.createHorizontalStrut(2 * H_SPACE));

        box.add(mPromptDisplay);
        box.add(Box.createHorizontalGlue());
        box.add(Box.createHorizontalStrut(2 * H_SPACE));

        return box;

    } /* TextInputDialog */

    /* *** OBSOLETE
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
     * Displays this dialog with a given prompt text.
     *
     * @param promptStr Single line of text to use as a prompt.
     *
     * @return String containing the user input text, null when user
     *      cancelled.
     *
     ***********************************************************************
     */
    public String requestUserInput(String promptStr)
    {
        String result = null;
        mPromptDisplay.setText(promptStr);
        mTextPanel.setText("");
        //mIsOkay = false;
        mButtonPanel.initializeState();

        this.setVisible(true);

        if (!mButtonPanel.isCancelled())
        {
            result = mTextPanel.getText();
        }
        return result;

    } /* requestUserInput */
}
