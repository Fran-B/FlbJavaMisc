/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260821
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

import java.awt.Component;
import javax.swing.JOptionPane;

/**
 * Provides methods to a component extention the help with user interfacing.
 *
 * Many applications and components have need to quickly put up a dialog
 * to inform the user of something, or obtain a simple answer.  The java
 *
 * {@link JOptionPane} class provides a number of methods for that purpose.
 * However, using those methods can become cumbersome at times.  This
 * interface allows a class that extends {@link Component} to obtain default
 * methods that simplify such interactions in a consistant manner.
 *
 * <p>
 *
 * Implementing this interface requires only one method, {@link getThis} in
 * order to allow the provided methods a reference to the "parent component"
 * for the dialogs that they provide.  The easiest implementation is
 *
 * "{@code return this;}".  However, if a panel knows its parent "window",
 * then it would make more sense to return that.
 *
 * </p>
 * <h2>Usage Examples</h2>
 * <p style="margin-left: 2em;">Some usage examples are:</p>
 * <ul style="margin-left: 1em;">
 *   <li>
 *     {@code class MyApp extends JFrame implements UiComponent<JFrame>}
 *   </li>
 *   <li>
 *     {@code class MyDialog extends JDialog implements UiComponent<JDialog>}
 *   </li>
 *   <li>
 *     {@code class MyPanel extends JPanel implements UiComponent<JPanel>}
 *   </li>
 * </ul>
 *
 * @param <T> Type of {@link Component} implementing this interface.
 *
 ***************************************************************************
 */
public interface UiComponent<T extends Component> extends UiGlobals
{

    /** Icon that takes no space and does not paint. */
    public static final javax.swing.Icon NULL_ICON =
        new javax.swing.Icon()
        {
            @Override
            public int getIconHeight()
            {
                return 0;
            }
            @Override
            public int getIconWidth()
            {
                return 0;
            }
            @Override
            public void paintIcon(
                java.awt.Component c, java.awt.Graphics g, int x, int y)
            {
                // do nothing
            }
        };

    /**
     * Gets the {@link Component} that is implementing this interface.
     *
     * @return {@link Component} that is implementing this interface.
     *
     ***********************************************************************
     */
    T getThis();

    /**
     * Presents the user with the given message along with OK/CANCEL
     * buttons.
     *
     * @param msg Message to present the user with.
     *
     * @return True if the user chose okay; false if not.
     *
     ***********************************************************************
     */
    public default boolean askUserOkay(final String msg)
    {
        int ans =
            JOptionPane.showConfirmDialog(
                getThis(), msg, "?", JOptionPane.OK_CANCEL_OPTION);
        return ans == JOptionPane.OK_OPTION;
    }

    /**
     * Presents the user with an error-message dialog for the given
     * {@link Exception}
     *
     * @param ex {@link Exception} to show the user as an error.
     *
     ***********************************************************************
     */
    public default void informUser(Exception ex)
    {
        informUser(ex.toString(), JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Presents the user with a message dialog with a given info-message.
     *
     * @param msg String containing message for the user.
     *
     ***********************************************************************
     */
    public default void informUser(final String msg)
    {
        informUser(msg, JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Presents the user with a message dialog with a given message using
     * the given messageType.
     *
     * @param msg String containing message for the user.
     *
     * @param messageType The type of message to be displayed:
     *      ERROR_MESSAGE, INFORMATION_MESSAGE, WARNING_MESSAGE,
     *      QUESTION_MESSAGE, or PLAIN_MESSAGE from {@link JOptionPane}.
     *
     ***********************************************************************
     */
    public default void informUser(final String msg, int messageType)
    {
        String title = null;
        switch (messageType)
        {
        case JOptionPane.ERROR_MESSAGE:
            title = "Error";
            break;
        case JOptionPane.WARNING_MESSAGE:
            title = "Warning";
            break;
        default:
            title = "Message";
            break;
        }
        // When the string is passed as the message object, it cannot be
        // selected from.  Therefore, it is converted to a Component that
        // can be selected from.
        //
        //javax.swing.JLabel msgObj = new JLabel(msg);
        javax.swing.JTextArea msgObj = new javax.swing.JTextArea(msg);
        msgObj.setEditable(false);
        msgObj.setOpaque(false);

        //Internal does not work from the event thread
        //JOptionPane.showInternalMessageDialog(this, msgObj, title, messageType);
        JOptionPane.showMessageDialog(
            getThis(), msgObj, title, messageType, NULL_ICON);
    }
}
