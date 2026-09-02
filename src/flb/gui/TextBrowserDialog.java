/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260813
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

//import java.awt.BorderLayout;
import java.awt.Window;
import java.io.IOException;
import java.net.URL;

import javax.swing.JDialog;



/**
 * Implements a dialog to display text that is either HTML or plain-text.
 * The dialog will support hyperlink usage and can provide for user-defined
 * bookmarks within any text document.
 *
 * <br/>Using this dialog requires multiple steps in order to simplify
 * internal construction logic.
 *
 * <ul>
 *   <li>
 *     <b>Construction:</b> Creates an empty instance of this dialog that
 *     cannot be used until it has been "setup" with text content.
 *   </li>
 *   <li>
 *
 *     <b>Setup:</b> Provides the dialog with content to display and
 *     triggers the logic to layout the dialog interface and makes it ready
 *     for use.  This step is required, but only allowed to occur once.
 *
 *     Multiple {@code setup()} methods exist to allow for various source
 *     information mechanisms and determine if hyperlinks and bookmarks will
 *     be supported.
 *
 *   </li>
 *   <li>
 *
 *     <b>{@link setVisible}</b> can then be called to paint the dialog onto
 *     the display for user interaction.
 *
 *     <br/><b>Note</b> that {@link setVisible} can be called as often as
 *     necessary in order to reuse the dialog instance with the same
 *     content and last location.
 *
 *   </li>
 * </ul>
 *
 * <h2>Example Use Case</h2>
 * <div style="margin-left: 2em;">
 *   <p>

 *     A good usage example would be to encode an application "help"
 *     document using HTML.  Let's say that file is called "help.html" and
 *     it is stored in the application jar file within a "resources"
 *     directory at the root of said jar. All files referenced by that
 *     document would then be also placed in the same jar file properly
 *     located relative to the orginal "help.html" document.  This would
 *     allow for easy use of {@link setup(URL)}.
 *
 *   </p>
 *   <h3>Obtaining URL for File in Jar</h3>
 *   <div style="margin-left: 2em;">
 *     <p>

 *       One could then use the application object's
 *       {@link Class#getClassLoader}
 *
 *       or instantiate an {@link flb.resources.ResourceLocator}, using the
 *       application's class, and use that instance to get the {@link URL}
 *       of the "resources/help.html" file.
 *
 *     </p>
 *   </div>

 * </div>
 *
 * @see TextBrowserPanel
 *
 ***************************************************************************
 */
public class TextBrowserDialog extends JDialog implements UiGlobals
{
    /** Text area where data is displayed. */
    private final TextBrowserPanel mTextPanel = new TextBrowserPanel();
    /** Flag to prevent multiple setup calls */
    private boolean mIsSetup = false;

    /**
     * Simple constructor for class TextBrowserDialog using boolean modality
     * choice.
     *
     * @param owner {@link Window} that owns the dialog.
     * @param title {@link String} defining the title for the dialog.
     * @param isModal Set true if dialog should be modal; false for not.
     *
     ***********************************************************************
     */
    public TextBrowserDialog(Window owner, String title, boolean isModal)
    {
        this(owner, title,
              (isModal
               ? DEFAULT_MODALITY_TYPE
               : java.awt.Dialog.ModalityType.MODELESS));
    } /* TextBrowserDialog */

    /**
     * Full modality-controlled constructor for class TextBrowserDialog.
     * This provides the ability to set the dialog modality to something
     * other than "default" versus "modeless".
     *
     * @param owner {@link Window} that owns the dialog.
     * @param title {@link String} defining the title for this dialog.
     * @param modalityType Specifies the {@link ModalityType} for the dialog.
     *
     ***********************************************************************
     */
    public TextBrowserDialog(
        Window owner, String title, ModalityType modalityType)
    {
        super(owner, title, modalityType);

    } /* TextBrowserDialog */

    private void setupDialog()
        throws IllegalStateException
    {
        if (mIsSetup)
        {
            throw new IllegalStateException("Dialog previously setup.");
        }
        mIsSetup = true;
        this.add(mTextPanel);
        //this.setPreferredSize(STD_DLG_COMPONENT_PREF_DIM);
        this.setPreferredSize(STD_FRAME_COMPONENT_PREF_DIM);
        this.pack();

    } /* setupDialog */

    /**
     * Sets up the display with a given {@link String} as content.
     *
     * The given string will be inspected in an attempt to automatically
     * determine if it represents an HTML document.
     *
     * @param content {@link String} containing the text to display.
     *
     ***********************************************************************
     */
    public void setup(String content)
    {
        mTextPanel.setContent(content);
        setupDialog();
    } /* setup */

    /**
     * Sets up the display with a given {@link String} as content that is
     * identified as HTML or not.
     *
     * @param content {@link String} containing the text to display.
     *
     * @param isHtml Set true to identify the content as HTML, false to
     *      consider it to be text.
     *
     ***********************************************************************
     */
    public void setup(String content, boolean isHtml)
    {
        mTextPanel.setContent(content, isHtml);
        setupDialog();
    } /* setup */

    /**
     * Sets up the display text content from file identified by {@link URL}.
     *
     * This loads the display using the given {@link URL} and allows
     * the java internals to determine the document content type.
     *
     * @param contentUrl {@link URL} identifying the file to load content
     *      from.
     *
     * @throws IOException When URL cannot be read.
     *
     ***********************************************************************
     */
    public void setup(URL contentUrl)
        throws IOException
    {
        mTextPanel.setContent(contentUrl);
        setupDialog();
    } /* setup */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setVisible(boolean b)
        throws IllegalStateException
    {
        if (!mIsSetup)
        {
            throw new IllegalStateException("Dialog not yet setup.");
        }
        super.setVisible(b);
    } /* setVisible */
}
