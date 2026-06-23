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

import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

import flb.resources.ResourceDefs;
import flb.resources.ResourceImageIconGetter;

/**
 * Panel to contain and manage a password entry.
 *
 * 
 *
 ***************************************************************************
 */
public class PwdPanel extends JPanel
{
    /** Minimum number of characters required in a password is {@value}. */
    public static final int MIN_PWD_LEN = 8;

    /** Default text for the password-field label */
    public static final String DEFAULT_LABEL = "Password";

    /** Label for password input field. */
    private final JLabel mLabel = new JLabel(DEFAULT_LABEL);
    /** Password input field for used input. */
    private final JPasswordField mInputField;
    /** Buttons for user to toggle password visibility. */
    private final JButton mShowPwdBtn = new JButton("<o>");

    /*
    private final IconButtonFactory mButtonFactory =
        new IconButtonFactory();

    */

    private final IconButtonInfo mShowBtnInfo;
    private final IconButtonInfo mHideBtnInfo;

    /*    new JButton("(@)");

    private static final ResourceImageIconGetter ICON_GETTER =
        new ResourceImageIconGetter(new ResourceLocator(PwdPanel.class));

    private static final IconButtonFactory BTN_FACTORY =
        new IconButtonFactory(new ResourceLocator(PwdPanel.class));

        JButton thisButton =
            btnFactory.createIconButton("resources/arrowUp.png", "/\\");
    //*/

    //private final JButton mShowPwdBtn = new JButton("(@)");
    /** Character to use when echoing password input. */
    private final char mEchoChar;

    /** Flag controlling password display. */
    private boolean mShowPwdText = false;

    private static class PasswordInputField extends JPasswordField
    {
        public PasswordInputField(String initPwd, int minLen)
        {
            super(initPwd, minLen);
        }
        //@Override
        
    };

    /**
     * Default constructor for class PwdPanel
     *
     ***********************************************************************
     */
    public PwdPanel()
    {
        this("");
    } /* PwdPanel */

    /**
     * Constructor for class PwdPanel
     *
     * @param initPwd String containing the initial password value.
     *
     ***********************************************************************
     */
    public PwdPanel(final String initPwd)
    {
        final int MIN_SPACE = 2;
        ResourceImageIconGetter iconGetter = new ResourceImageIconGetter();

        mShowBtnInfo =
            IconButtonInfo.createInfo(ResourceDefs.ShowButtonDef, iconGetter);
        mHideBtnInfo =
            IconButtonInfo.createInfo(ResourceDefs.HideButtonDef, iconGetter);

        mInputField = new JPasswordField(initPwd, MIN_PWD_LEN * 4);

        //this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        Box mainPanel = Box.createVerticalBox();

        mainPanel.add(Box.createVerticalStrut(MIN_SPACE));

        Box thisBox = Box.createHorizontalBox();
        thisBox.add(Box.createHorizontalStrut(MIN_SPACE));
        thisBox.add(mLabel);
        thisBox.add(Box.createHorizontalGlue());

        mainPanel.add(thisBox);
        mainPanel.add(Box.createVerticalStrut(MIN_SPACE));

        thisBox = Box.createHorizontalBox();

        thisBox.add(Box.createHorizontalStrut(MIN_SPACE));
        thisBox.add(mInputField);
        thisBox.add(Box.createHorizontalStrut(MIN_SPACE));
        thisBox.add(mShowPwdBtn);
        thisBox.add(Box.createHorizontalStrut(MIN_SPACE));

        mainPanel.add(thisBox);
        //mainPanel.add(Box.createVerticalStrut(MIN_SPACE));
        mainPanel.add(Box.createVerticalGlue());

        mShowPwdBtn.addActionListener(
            new ActionListener()
            {
                public void actionPerformed(ActionEvent e)
                {
                    showPassword(!mShowPwdText);
                }
            });
        mShowPwdText = true; // to enable "hide" functionality on next line
        showPassword(false);

        if (mInputField.echoCharIsSet())
        {
            mEchoChar = mInputField.getEchoChar();
        }
        else
        {
            mEchoChar = '*';
            mInputField.setEchoChar(mEchoChar);
        }
        Dimension maxDim = new Dimension();
        maxDim.setSize(
            mInputField.getMaximumSize().getWidth(),
            mInputField.getPreferredSize().getHeight());
        mInputField.setMaximumSize(maxDim);

        if (false)
        {
            StringBuilder buff = new StringBuilder();
            buff.append("PwdPanel:\n");
            /*
            buff.append("    isEchoCharSet = ");
            buff.append(Boolean.toString(mInputField.echoCharIsSet()));

            buff.append("\n");
            //*/
            buff.append("    Input Size pref = ");
            buff.append(mInputField.getPreferredSize().toString());

            buff.append("\n");
            buff.append("    Input Size min  = ");
            buff.append(mInputField.getMinimumSize().toString());

            buff.append("\n");
            buff.append("    Input Size max  = ");
            buff.append(mInputField.getMaximumSize().toString());

            System.out.println(buff.toString());
        }
        this.add(mainPanel);
        this.validate();

    } /* PwdPanel */

    /**
     * Adds a {@link PasswordChangeListener} that listens for changes to the
     * password field.
     *
     * The given listener will be ignored when it is null so callers need not
     * check input arguments.
     *
     * @param listener {@link PasswordChangeListener} for the
     *      {@link JPasswordField}; this may be null.
     *
     ***********************************************************************
     */
    public void addPwdChangeListener(PasswordChangeListener listener)
    {
        if (null != listener)
        {
            mInputField.getDocument().addDocumentListener(listener);
        }
    } /* addPwdChangeListener */

    /**
     * Gets the current password entry.
     *
     * @return String containing the current password entry.
     *
     ***********************************************************************
     */
    public String getPassword()
    {
        return new String(mInputField.getPassword());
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
        mInputField.setText(newPwd);
    }

    /**
     * Sets the label content.
     *
     * @param msg String containing the message to put in the label.
     *
     ***********************************************************************
     */
    public void setLabel(final String msg)
    {
        mLabel.setText(msg);
    }

    /**
     * Sets the current password as "plain text" visible or hidden.
     *
     * @param asVisibleText Set true to make the password visible,
     *      false to hide it.
     *
     ***********************************************************************
     */
    public void showPassword(boolean asVisibleText)
    {
        if (asVisibleText != mShowPwdText)
        {
            if (asVisibleText)
            {
                mInputField.setEchoChar((char)0);
                mHideBtnInfo.setDefault(mShowPwdBtn);
                mShowPwdBtn.setToolTipText("Hide password text");
                //System.out.println("Pwd made visible");
            }
            else
            {
                mInputField.setEchoChar(mEchoChar);
                mShowBtnInfo.setDefault(mShowPwdBtn);
                mShowPwdBtn.setToolTipText("Show password text");
                //System.out.println("Pwd made hidden");
            }
        }
        mShowPwdText = asVisibleText;
    }

}
