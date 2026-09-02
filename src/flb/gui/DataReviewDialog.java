/**
 * Copyright (C) 2024 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20240113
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

import java.awt.BorderLayout;
//import java.awt.Dialog;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Window;

import java.io.File;
import java.io.FileWriter;

import java.util.Collection;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
//import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import flb.util.Formatting;

/**
 * Dialog to show, and potentially save, data.
 *
 * Data is displayed in a scroll pane using a monospaced font so that any
 * purposeful text alignment can be seen.
 *
 * <p>
 *
 * Typically, "data review" is modal because one would want to prevent
 * applicaiton interaction while the user is reviewing data produced
 * by the application.  However, this dialog has proven useful for
 * displaying pre-formatted "help text", and that is better done in a
 * non-modal manner.
 *
 * </p>
 ***************************************************************************
 */
public class DataReviewDialog extends JDialog
{
    /** File chooser to obtain file for saving data from user. */
    private final JFileChooser mChooser = new JFileChooser();
    /** Text area where data is displayed. */
    private final JTextArea mTextPanel = new JTextArea();
    /** Button for used to request informationbe saved. */
    private final JButton mSaveButton = new JButton("Save");

    /** Flag indicating user said Okay. */
    private boolean mIsOkay = false;
    /** Flag indicating Save button is allowed to be used. */
    private boolean mIsSaveAllowed = true;

    /**
     * Constructor for class DataReviewDialog
     *
     * @param owner {@link Window} that owns this dialog.
     *
     ***********************************************************************
     */
    public DataReviewDialog(Window owner)
    {
        this(owner, null);
    } /* DataReviewDialog */

    /**
     * Constructor for class DataReviewDialog
     *
     * @param owner {@link Window} that owns this dialog.
     * @param pwd String containing working directory where file-chooser
     *      should start browsing when saving data.  Use null for user home.
     *
     ***********************************************************************
     */
    public DataReviewDialog(Window owner, String pwd)
    {
        this(owner, pwd, true);
    } /* DataReviewDialog */

    /**
     * Constructor for class DataReviewDialog
     *
     * @param owner {@link Window} that owns this dialog.
     * @param pwd String containing working directory where file-chooser
     *      should start browsing when saving data.  Use null for user home.
     *
     * @param isModal Specifies whether dialog blocks user input to
     *      other top-level windows when shown. If true, the modality
     *      type property is set to DEFAULT_MODALITY_TYPE, otherwise
     *      the dialog is modeless.
     *
     ***********************************************************************
     */
    public DataReviewDialog(Window owner, String pwd, boolean isModal)
    {
        this(owner, pwd,
              (isModal
               ? DEFAULT_MODALITY_TYPE
               : java.awt.Dialog.ModalityType.MODELESS));

    } /* DataReviewDialog */

    /**
     * Full control constructor for class DataReviewDialog
     *
     * @param owner {@link Window} that owns this dialog.
     * @param pwd String containing working directory where file-chooser
     *      should start browsing when saving data.  Use null for user home.
     *
     * @param modalityType Specifies the {@link ModalityType} for the dialog.
     *
     ***********************************************************************
     */
    public DataReviewDialog(
        Window owner, String pwd, ModalityType modalityType)
    {
        super(owner, "Data", modalityType);
        setFileChooserDir(pwd);
        setupUi();

    } /* DataReviewDialog */

    /**
     * Sets the current directory for the file-chooser used by the "save"
     * option.
     *
     * @param dir {@link File} identifying the directory for file chooser;
     *      ignores null.
     *
     ***********************************************************************
     */
    public void setFileChooserDir(File dir)
    {
        if (null != dir)
        {
            mChooser.setCurrentDirectory(dir);
        }
    } /* setFileChooserDir */

    /**
     * Sets the current directory for the file-chooser used by the "save"
     * option.
     *
     * @param dir String containing directory for file chooser; ignores null.
     *
     ***********************************************************************
     */
    public void setFileChooserDir(String dir)
    {
        if (null != dir)
        {
            setFileChooserDir(new File(dir));
        }
    } /* setFileChooserDir */

    private void setupUi()
    {
        Font origTextFont = mTextPanel.getFont();
        int fontSize = origTextFont.getSize();
        if (11 < fontSize)
        {
            //System.out.println("Orig font size = " + Integer.toString(fontSize));
            fontSize = 11;
        }
        mTextPanel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, fontSize));

        setLayout(new BorderLayout());

        add(createButtonPanel(), BorderLayout.NORTH);

        add(new JScrollPane(mTextPanel), BorderLayout.CENTER);

    } /* setupUi */

    /**
     * Determines if the user used the okay button to close the dialog.
     *
     * @return True if the dialog was closed using the okay button.
     *      False if it was closed another way.
     *
     ***********************************************************************
     */
    public boolean isOkay()
    {
        return mIsOkay;
    } /* isOkay */

    /**
     * Blocking call that shows the dialog to the user and waits for
     * user action with default title of "Data".
     *
     * Allows data to be saved, and sets {@link #isOkay()} false
     * before showing the dialog.
     *
     * Each {@link String} in the given {@link Collection} will concatenated
     * together with a newline between them such that they each represent a
     * separate "line" of "data" to show.
     *
     * @param lines {@link Collection} of {@link String} instances
     *      representing lines of information to show the user.
     *
     ***********************************************************************
     */
    public void show(Collection<String> lines)
    {
        this.show(lines, "Data", true);

    } /* show */

    /**
     * Blocking call that shows the dialog to the user and waits for
     * user action with a given title.
     *
     * Allows data to be saved, and sets {@link #isOkay()} false
     * before showing the dialog.
     *
     * @param lines {@link Collection} of {@link String} instances
     *      representing lines of information to show the user.
     *
     * @param title String to use as a dialog title.
     *
     ***********************************************************************
     */
    public void show(Collection<String> lines, String title)
    {
        this.show(lines, title, true);

    } /* show */

    /**
     * Blocking call that shows the dialog to the user and waits for
     * user action with a given title.
     *
     * Sets {@link #isOkay()} false before showing the dialog.
     *
     * @param lines {@link Collection} of {@link String} instances
     *      representing lines of information to show the user.
     *
     * @param title String to use as a dialog title.
     *
     * @param allowSave Set true to provide the user with a "Save" button to
     *      save the data.  False provides replaces "Save" with "Cancel".
     *
     ***********************************************************************
     */
    public void show(Collection<String> lines, String title, boolean allowSave)
    {
        String data = Formatting.assemble("", "\n", lines);
        this.show(data, title, allowSave);
    } /* show */

    /**
     * Blocking call that shows the dialog to the user and waits for
     * user action with default title of "Data".
     *
     * Allows data to be saved, and sets {@link #isOkay()} false
     * before showing the dialog.
     *
     * @param data String containing information to show the user.
     *
     ***********************************************************************
     */
    public void show(String data)
    {
        this.show(data, "Data", true);

    } /* show */

    /**
     * Blocking call that shows the dialog to the user and waits for
     * user action with a given title.
     *
     * Allows data to be saved, and sets {@link #isOkay()} false
     * before showing the dialog.
     *
     * @param data String containing information to show the user.
     * @param title String to use as a dialog title.
     *
     ***********************************************************************
     */
    public void show(String data, String title)
    {
        this.show(data, title, true);

    } /* show */

    /**
     * Blocking call that shows the dialog to the user and waits for
     * user action with a given title.
     *
     * Sets {@link #isOkay()} false before showing the dialog.
     *
     * @param data String containing information to show the user.
     * @param title String to use as a dialog title.
     *
     * @param allowSave Set true to provide the user with a "Save" button to
     *      save the data.  False provides replaces "Save" with "Cancel".
     *
     ***********************************************************************
     */
    public void show(String data, String title, boolean allowSave)
    {
        this.setTitle(title);
        if (allowSave)
        {
            mSaveButton.setText("Save");
        }
        else
        {
            mSaveButton.setText("Cancel");
        }
        mIsSaveAllowed = allowSave;
        mIsOkay = false;
        mTextPanel.setText(data);
        this.pack();
        this.setVisible(true);

    } /* show */

    private Box createButtonPanel()
    {
        Box box = Box.createHorizontalBox();
        box.add(Box.createHorizontalGlue());

        mSaveButton.addActionListener(new SaveActionListener(this));
        box.add(mSaveButton);
        box.add(Box.createHorizontalGlue());

        JButton thisButton = new JButton("Okay");
        thisButton.addActionListener(new OkayActionListener(this));
        box.add(thisButton);
        box.add(Box.createHorizontalGlue());

        return box;

    } /* addButtonPanel */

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

    } /* OkayActionListener */

    private class SaveActionListener implements ActionListener
    {
        private final JDialog mParent;

        public SaveActionListener(JDialog parent)
        {
            mParent = parent;
        }

        public void actionPerformed(ActionEvent e)
        {
            if (mIsSaveAllowed)
            {
                int choice = mChooser.showSaveDialog(mParent);
                if (JFileChooser.APPROVE_OPTION == choice)
                {
                    File theFile = mChooser.getSelectedFile();

                    if (null == theFile)
                    {
                        JOptionPane.showMessageDialog(mParent, "Selection needed");
                    }
                    else
                    {
                        try
                        {
                            FileWriter writer = new FileWriter(theFile);
                            writer.write(mTextPanel.getText());
                            writer.flush();
                            System.out.println("Data written to file '" + theFile.getName() + "'");
                            mParent.setVisible(false);
                        }
                        catch (Exception ex)
                        {
                            StringBuilder msg = new StringBuilder();

                            msg.append("Exception writing to file '");
                            msg.append(theFile.getName());
                            msg.append("'; ");
                            msg.append(ex.getLocalizedMessage());
                            JOptionPane.showMessageDialog(mParent, msg.toString());
                        }
                    }
                }
            }
            else
            {
                mParent.setVisible(false);
            } // end if mIsSaveAllowed else
        }
    } /* SaveActionListener */
}
