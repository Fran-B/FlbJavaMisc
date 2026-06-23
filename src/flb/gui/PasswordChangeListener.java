/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260226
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

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;

/**
 * Interface for objects that "listen" to password changes during user edits.
 *
 * This interface is needed in order to implement a "password strength"
 * indicator that tracks password edits.  It provides default
 * implementations for all methods required by the {@link DocumentListener}
 * interface that it extends, as well as an intermediate methods for
 * processing the provided {@link DocumentEvent} instances.  Thus actual
 * implementations need only suply a {@link #processPassword} method.
 *
 ***************************************************************************
 */
public interface PasswordChangeListener extends DocumentListener
{
    /**
     * Method called to process a password string that is likely different
     * than the one processed previously.
     *
     * @param pwd {@link String} containing the password to process.
     *
     ***********************************************************************
     */
    void processPassword(String pwd);

    /**
     * Worker method, called by all default {@link DocumentListener}
     * methods, for processing the {@link DocumentEvent} instances.
     *
     * @param ev {@link DocumentEvent} containing the change information.
     *
     ***********************************************************************
     */
    default void updateStatus(DocumentEvent ev)
    {
        try
        {
            Document doc = ev.getDocument();
            String pwd = doc.getText(0, doc.getLength());
            processPassword(pwd);
        }
        catch (Exception ex)
        {
            ex.printStackTrace();
        }
    }

    // //////////////////// DocumentListener methods //////////////////// //

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    default public void insertUpdate(DocumentEvent ev)
    {
        updateStatus(ev);
    }

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    default public void removeUpdate(DocumentEvent ev)
    {
        updateStatus(ev);
    }

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    default public void changedUpdate(DocumentEvent ev)
    {
        updateStatus(ev);
    }
}
