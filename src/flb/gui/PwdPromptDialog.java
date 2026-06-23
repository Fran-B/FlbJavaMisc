/**
 *
 * Copyright (C) 2024 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20240707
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

import javax.swing.event.DocumentListener;
//import java.beans.VetoableChangeListener;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;


/**
 * Dialog to use as prompt for password.
 *
 * 
 *
 ***************************************************************************
 */
public class PwdPromptDialog extends JDialog implements UiGlobals
{
    /** Absolute minimum password length requirement. */
    public final int ABSOLUTE_MIN_PWD_LEN = 8;

    /** Label containing message for user. */
    private final JTextArea mMsgLabel = new JTextArea();
    //private final JLabel mMsgLabel = new JLabel();
    /** Panel containing password input. */
    private final PwdPanel mPwdPanel = new PwdPanel();
    /** Button for user to indicate Cancel. */
    //private final JButton mOkayBtn = new JButton("Okay");
    /** Buttons for used to indicate Okay. */
    //private final JButton mCancelBtn = new JButton("Cancel");
    /** Flag indicating result of password validation. */
    private boolean mIsPwdOkay = false;
    /** Minumum required password length. */
    private int mMinPwdLen = ABSOLUTE_MIN_PWD_LEN;

    /** Panel containing control buttons. */
    private final CancelOkayControlPanel mButtonPanel =
        new CancelOkayControlPanel(this, -1, ()->this.validatePwd());


    /**
     * Constructor for class PwdPromptDialog without a password-change
     * listener.
     *
     * @param owner JFrame to set as owner of this dialog.
     *
     ***********************************************************************
     */
    public PwdPromptDialog(JFrame owner)
    {
        this(owner, null);
    } /* PwdPromptDialog */

    /**
     * Constructor for class PwdPromptDialog with support fora
     * password-change listener.
     *
     * <p>
     *
     * <b>Note</b> that when {@code pwdExtra} is also a
     * {@link PasswordChangeListener}, it will be added as a listener to the
     * {@link PwdPanel} .
     *
     * </p>
     * @param owner JFrame to set as owner of this dialog.
     *
     * @param pwdExtra {@link JComponent} to add to the dialog and
     *      potentially as listener for password changes.
     *
     ***********************************************************************
     */
    public PwdPromptDialog(JFrame owner, JComponent pwdExtra)
    {
        super(owner, true);  // initialize as modal

        BorderLayout theLayout = new BorderLayout();

        this.getContentPane().setLayout(theLayout);

        this.add(createContentPanel(pwdExtra), BorderLayout.CENTER);
        this.add(createButtonPanel(),  BorderLayout.SOUTH);

        if (pwdExtra instanceof PasswordChangeListener)
        {
            mPwdPanel.addPwdChangeListener((PasswordChangeListener)pwdExtra);
        }
        setPassword("");

        this.validate();
        this.pack();

    } /* PwdPromptDialog */

    /**
     * Determines if there is curently a valid password.
     *
     * @return True is there is currently a valid password.
     *
     ***********************************************************************
     */
    public boolean isPasswordSet()
    {
        return mIsPwdOkay;
    }

    /**
     * Gets the current password entry.
     *
     * @return String containing the current password entry.
     *      Empty string when isPasswordSet() returns false.
     *
     ***********************************************************************
     */
    public String getPassword()
    {
        if (mIsPwdOkay)
            return mPwdPanel.getPassword();
        else
            return new String();
    }

    /**
     * Gets the current minimum password length requirement.
     *
     * @return The current minimum password length requirement.
     *
     ***********************************************************************
     */
    public int getMinPwdLen()
    {
        return mMinPwdLen;
    }

    /**
     * Sets the current minimum password length requirement.
     *
     * @param len new length to use.
     *
     * @throws RuntimeException when value is less than ABSOLUTE_MIN_PWD_LEN.
     *
     ***********************************************************************
     */
    public void setMinPwdLen(int len)
    {
        if (len < ABSOLUTE_MIN_PWD_LEN)
        {
            throw new RuntimeException(
                "Minimum password setting of "
                + Integer.toString(len)
                + " violates the absolute minimum of "
                + Integer.toString(ABSOLUTE_MIN_PWD_LEN));
        }
        mMinPwdLen = len;
    }

    /**
     * Sets the current password value.
     *
     * @param newPwd String containing the new password value.
     *
     ***********************************************************************
     */
    public void setPassword(final String newPwd)
    {
        mPwdPanel.setPassword(newPwd);
    }

    /**
     * Shows the dialog to the user.
     *
     * @return True when a valid password has been set, false when not.
     *
     ***********************************************************************
     */
    public boolean showPrompt()
    {
        return showPrompt("");

    } /* showPrompt */

    /**
     * Shows the dialog to the user.
     *
     * @param msg String containing message to include.
     *      Empty causes no change.
     *
     * @return True when a valid password has been set, false when not.
     *
     ***********************************************************************
     */
    public boolean showPrompt(final String msg)
    {
        if (!msg.isEmpty())
        {
            mPwdPanel.setLabel(msg);
        }
        mPwdPanel.showPassword(false);
        this.validate();
        this.setVisible(true);

        return mIsPwdOkay;

    } /* showPrompt */

    /**
     * Creates the panel containing the main dialog content.
     *
     * @param extra Extra {@link JComponent} to add to the content if
     *      not null.
     *
     * @return The panel containing the main dialog content.
     *
     ***********************************************************************
     */
    protected Box createContentPanel(JComponent extra)
    {
        Box result = Box.createVerticalBox();
        Box msgBox = Box.createHorizontalBox();
        StringBuilder msg = new StringBuilder();

        msg.append("Press Okay to validate and accept current content.");
        msg.append("\n        Press Cancel to abort action.");

        mMsgLabel.setText(msg.toString()); 
        mMsgLabel.setEditable(false); 
        mMsgLabel.setOpaque(false);
        //mMsgLabel.setRows(2);
        mMsgLabel.setMaximumSize(mMsgLabel.getPreferredSize());

        msgBox.add(Box.createHorizontalStrut(H_SPACE));
        msgBox.add(Box.createHorizontalGlue());
        msgBox.add(mMsgLabel);
        msgBox.add(Box.createHorizontalGlue());
        msgBox.add(Box.createHorizontalStrut(H_SPACE));

        result.add(Box.createVerticalGlue());
        result.add(mPwdPanel);
        if (null != extra)
        {
            result.add(Box.createVerticalStrut(2));
            result.add(extra);
        }
        result.add(Box.createVerticalStrut(2));
        //result.add(mMsgLabel);
        result.add(msgBox);
        result.add(Box.createVerticalGlue());

        return result;
    } /* createContentPanel */

    /**
     * Creates the panel containing the control buttons.
     *
     * @return The panel containing the control buttons.
     *
     ***********************************************************************
     */
    protected Box createButtonPanel()
    {
        Box result = Box.createHorizontalBox();

        result.add(Box.createHorizontalGlue());
        result.add(mButtonPanel);
        result.add(Box.createHorizontalGlue());

        return result;
    } /* createButtonPanel */


    /* *** OBSOLETE begin ***
    protected Box createButtonPanel()
    {
        Box result = Box.createHorizontalBox();

        result.add(Box.createHorizontalGlue());
        result.add(Box.createHorizontalGlue());
        result.add(mCancelBtn);
        result.add(Box.createHorizontalGlue());
        result.add(mOkayBtn);
        result.add(Box.createHorizontalGlue());
        result.add(Box.createHorizontalGlue());

        mCancelBtn.addActionListener(
            new ActionListener()
            {
                public void actionPerformed(ActionEvent e)
                {
                    doCancelAction();
                }
            });

        mOkayBtn.addActionListener(
            new ActionListener()
            {
                public void actionPerformed(ActionEvent e)
                {
                    doOkayAction();
                }
            });

        return result;
    } /* createButtonPanel * /

    /**
     * Performs the action expected of the Cancel button.
     *
     ***********************************************************************
     * /
    private void doCancelAction()
    {
        this.setVisible(false);
    } /* doCancelAction * /

    /**
     * Performs the action expected of the Okay button.
     *
     ***********************************************************************
     * /
    private void doOkayAction()
    {
        if (validatePwd())
        {
            mIsPwdOkay = true;
            this.setVisible(false);
        }
    } /* doOkayAction * OBEOLETE end *** /

    /**
     * Validates the current password.
     *
     * @return True if the current password is valid, false otherwise.
     *
     ***********************************************************************
     */
    private boolean validatePwd()
    {
        boolean result = false;

        String pwd = mPwdPanel.getPassword();
        if (pwd.length() >= mMinPwdLen)
        {
            result = true;
        }
        else
        {
            StringBuilder buff = new StringBuilder("Password too short.  ");
            buff.append(pwd.length());
            buff.append(" characters is less than the minimum ");
            buff.append(mMinPwdLen);
            buff.append(" characters required.");

            JOptionPane.showMessageDialog(this, buff.toString());
        }
        return result;

    } /* validatePwd */
}
