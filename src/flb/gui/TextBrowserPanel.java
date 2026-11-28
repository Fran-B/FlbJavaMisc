/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260811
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
import java.awt.Window;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.DefaultComboBoxModel;
import javax.swing.event.HyperlinkListener;
import javax.swing.event.HyperlinkEvent;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.text.StyledDocument;

import flb.resources.ResourceDefs;
import flb.gui.IconButtonFactory;
import flb.gui.UiGlobals;
import flb.util.DebugOutMgr;

/**
 * Implements a panel to contain text that can be HTML or plain-text and
 * can provide support for hyperlinks and browser controls.
 *
 * <p><b><u>Notes</u>:</b></p>
 * <ul>
 *   <li>
 *
 *     The HTML implementation in java used by this panel requires that a
 *     link's "href" attribute match the value of the target anchor's "name"
 *     attribute rather than its "id" attribute.
 *
 *   </li>
 *   <li>
 *
 *     HTML usage of other files, such as images or via hyperlinks, requires
 *     that the content be set using a {@link URL} rather than a
 *
 *     {@link String}.
 *   </li>
 * </ul>
 *
 * <h2>Usage</h2>
 * <div>
 *   <p>
 *     Using this panel requires post-construction steps as follows:
 *   </p>
 *   <ul>
 *     <li>
 *
 *       <b>{@link setBrowserControlsRequired}</b> can be called to force
 *       browser controls to be provided even when the provided content is
 *       not HTML.
 *
 *       <br/><b>Note</b> that calling this after {@code setContent()}
 *       will have no effect since it is only used once by
 *       {@link layoutPanel}.
 *
 *       <br/>Default value is defined by {@link DEFAULT_REQ_BROWSER_CONTROLS}.
 *     </li>
 *     <li>
 *       <b>{@link setUseFullHistory}</b> can be called to force browser
 *       controls to be provided even when the provided content is not HTML.
 *
 *       <br/><b>Note</b> that this can be called after {@code setContent()},
 *       but unless a user-control is provided, it does not make much sense
 *       to change it on the fly.
 *
 *       <br/>Default value is defined by {@link DEFAULT_USE_FULL_HISTORY}.
 *     </li>
 *     <li>
 *       <b>{@link setOwner}</b> can be called when an "owner" is not
 *       supplied during construction.
 *     </li>
 *     <li>
 *
 *       <b>{@code setContent()}</b> This step is the only step required
 *       after construction.  There are multiple methods available, all with
 *       the same name, that can be used to perform this step.<br/> This is
 *       the step that actually places text into the panel and then calls
 *       {@link layoutPanel}.
 *
 *     </li>
 *   </ul>
 * </div>
 *
 * @see TextBrowserDialog
 *
 ***************************************************************************
 */
public class TextBrowserPanel
    extends JPanel implements HyperlinkListener, UiComponent<JPanel>
{
    /** Default value for {@link setBrowserControlsRequired} is {@value} */
    public static final boolean DEFAULT_REQ_BROWSER_CONTROLS = false;
    /** Default value for {@link setUseFullHistory} is {@value} */
    public static final boolean DEFAULT_USE_FULL_HISTORY = false;

    private static final String HTML_DOC_TYPE_STR = "text/html";
    private static final String PLAIN_DOC_TYPE_STR = "text/plain";

    private final JTextPane mTextPane = new JTextPane();
    private final JScrollPane mScrollPane = new JScrollPane(mTextPane);

    private final TextBookmarkMgr mBookmarkMgr = new TextBookmarkMgr();

    private final JComboBox<TextBookmark> mBookmarkCombo =
        new JComboBox<>();

    private final JButton mAddBtn;
    private final JButton mBackBtn;
    private final JButton mFwdBtn;

    /** Used for debugging bookmark interfaces. */
    private DebugOutMgr mDebugMgr = new DebugOutMgr(false);

    private Window mOwner = null;
    private boolean mBrowserControlsRequired = DEFAULT_REQ_BROWSER_CONTROLS;
    private boolean mIsFullHistoryWanted = DEFAULT_USE_FULL_HISTORY;

    private TextDocInfo mCurDocInfo = null;

    /**
     * Default constructor for class TextBrowserPanel creates an empty panel
     * without a set "owner".
     *
     * The owner can be set later using {@link setOwner}
     *
     ***********************************************************************
     */
    public TextBrowserPanel()
    {
        super();
        IconButtonFactory btnFactory = new IconButtonFactory();
        mBackBtn =
            btnFactory.createIconButton(
                ResourceDefs.LeftArrowButtonDef.getFilePath(), "Go Back");
        mFwdBtn =
            btnFactory.createIconButton(
                ResourceDefs.RightArrowButtonDef.getFilePath(), "Go Forward");
        mAddBtn = new JButton("Add Bookmark");

        mTextPane.setOpaque(false);

        mTextPane.setEditable(false);

    } /* TextBrowserPanel */

    /**
     * Constructor for class TextBrowserPanel creates an empty panel with
     * a given owner.
     *
     * @param owner {@link Window} that this panel should consider to be its
     *      owner.  This should be the one that contains this panel.
     *
     ***********************************************************************
     */
    public TextBrowserPanel(Window owner)
    {
        this();
        setOwner(owner);
    } /* TextBrowserPanel */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public TextBrowserPanel getThis()
    {
        return this;
    } /* getThis */

    /**
     * Sets the override flag for making the "browser controls" always
     * visible versus only for HTML.
     *
     * Normally the "browser controls" are only visible when the original
     * text content is HTML.  However, the browser controls provide the user
     * with the ability to add a "bookmark" that actually functions when the
     * content is plain-text. Therefore, there is reason to make the
     * controls visible when the content is not HTML.
     *
     * <p><b><u>Notes</u>:</b></p>
     * <ul>
     *   <li>
     *     This only has an effect when called before one of the <b>{@code
     *     setContent()}</b> methods is called.  Calling it after that will
     *     cause the supplied value to be ignored.
     *   </li>
     *   <li>
     *     Setting this false will not prevent the browser controls from
     *     being made available when the content is HTML.
     *   </li>
     * </ul>
     *
     * @param isRequired Set true to have browser controls be presented to
     *      the user even when the supplied content is plain-text.
     *
     ***********************************************************************
     */
    public void setBrowserControlsRequired(boolean isRequired)
    {
        mBrowserControlsRequired = isRequired;
    } /* setBrowserControlsRequired */

    /**
     * Sets the displayed text content from a given string.
     *
     * The given string is inspected in an attempt to automatically
     * determine if it represents an HTML document.
     *
     * @param content String containing the text to display.
     *
     ***********************************************************************
     */
    public void setContent(String content)
    {
        setContent(content, detectIsHtml(content));
    } /* setContent */

    /**
     * Sets the displayed text content from a given string that is
     * identified as HTML or not.
     *
     * @param content String containing the text to display.
     *
     * @param isHtml Set true to identify the content as HTML, false to
     *      consider it to be text.
     *
     ***********************************************************************
     */
    public void setContent(String content, boolean isHtml)
    {
        if (isHtml)
        {
            mTextPane.setContentType(HTML_DOC_TYPE_STR);
        }
        else
        {
            mTextPane.setContentType(PLAIN_DOC_TYPE_STR);
        }
        mTextPane.setText(content);

        try
        {
            setupOriginalDocInfo(null);
        }
        catch (Exception ex)
        {
            // No reason for exception with null URL, so hide it.
            throw new RuntimeException(ex);
        }
    } /* setContent */

    /**
     * Sets the displayed text content from file identified by {@link URL}.
     *
     * This loads the display using the given {@link URL} and allows the java
     * internals to determine the document content type.
     *
     * @param url {@link URL} identifying the file to load content from.
     *
     * @throws IOException When URL cannot be read.
     *
     ***********************************************************************
     */
    public void setContent(URL url)
        throws IOException
    {
        pubUrl(url, "Text URL setup for ");

        mTextPane.setPage(url);

        setupOriginalDocInfo(url);
        layoutPanel();

    } /* setContent */

    private void setupOriginalDocInfo(URL url)
        throws MalformedURLException
    {
        mCurDocInfo = TextDocInfo.createInfo(mTextPane, url);

        pubCurPos("Loaded '" + mTextPane.getContentType() + "': ");

        // insert "top" bookmark (without any ref)
        mBookmarkMgr.insertBookmark(createTopBookmark(mCurDocInfo));

        if (mCurDocInfo.hasUrl())
        {
            // if url has ref, insert no-ref top bookmark
            // then insert url bookmark
            String urlRef = url.getRef();

            if (null != urlRef)
            {
                // add bookmark that contains the ref.
                mBookmarkMgr.insertBookmark(createNewBookmark(url));
            }
        }
        layoutPanel();
        updateToNewBookmark();
    } /* setupOriginalDocInfo */

    /**
     * Lays out the panel providing "browser controls" only when desired.
     *
     ***********************************************************************
     */
    protected void layoutPanel()
    {
        // Horizontal Border space
        final int HB_SPACE = 2;
        // Vertival border space
        final int VB_SPACE = 2;

        /*
        // Set margins: Top, Left, Bottom, Right (in pixels)
        textPane.setMargin(new Insets(10, 15, 10, 15));
         */
        this.setBorder(
            BorderFactory.createEmptyBorder(
            //BorderFactory.createMatteBorder(
                VB_SPACE, HB_SPACE, VB_SPACE, HB_SPACE
                //, java.awt.Color.WHITE
));

        this.setLayout(new BorderLayout());
        if (mCurDocInfo.isHtml() || mBrowserControlsRequired)
        {
            this.add(createControlPanel(), BorderLayout.NORTH);
            mTextPane.addHyperlinkListener(this);
        }
        this.add(mScrollPane, BorderLayout.CENTER);

    } /* layoutPanel */

    /**
     * Creates the control panel for the text display
     *
     * @return Component panel to use for controlling this display.
     *
     ***********************************************************************
     */
    private JComponent createControlPanel()
    {
        // Horizontal Border space
        final int HB_SPACE = 2;
        // Vertival border space
        final int VB_SPACE = 2;

        Box result = Box.createHorizontalBox();

        result.setBorder(
            BorderFactory.createEmptyBorder(
                VB_SPACE, HB_SPACE, VB_SPACE, HB_SPACE));

        result.add(Box.createHorizontalGlue());

        result.add(mBackBtn);
        result.add(Box.createHorizontalStrut(2));
        result.add(mFwdBtn);
        result.add(Box.createHorizontalGlue());
        result.add(mBookmarkCombo);
        result.add(Box.createHorizontalGlue());
        result.add(mAddBtn);

        result.add(Box.createHorizontalGlue());

        mBackBtn.addActionListener(new bookmarkButtonListener(true));
        mFwdBtn.addActionListener(new bookmarkButtonListener(false));
        mBookmarkCombo.addActionListener(new bookmarkComboListener());
        mAddBtn.addActionListener(new addBookmarkListener());

        mFwdBtn.setEnabled(false);

        return result;

    } /* createControlPanel */

    /**
     * Sets the owner of this panel so that dialogs that it produces can
     * maintain proper ownership.
     *
     * This method can only be called once with a non-null {@code owner}.
     * Once this panel's owner has been set to a non-null value, a {@link
     * RuntimeException} will be called when it is called again regardless
     * of the value of {@code owner} passed to that call.
     *
     * @param owner {@link Window} that this panel should consider to be its
     *      owner.  This should be the one that contains this panel.
     *
     * @throws RuntimeException When this has been previously called with a
     *      non-null {@code owner} value.
     *
     ***********************************************************************
     */
    public void setOwner(Window owner)
        throws RuntimeException
    {
        if (null != mOwner)
        {
            throw new RuntimeException("Owner already set.");
        }
        mOwner = owner;
    } /* setOwner */

    /**
     * Sets the flag to enable bookmark list to contain full history versus
     * only unique history.
     *
     * Complex documants may contain multiple references to the same
     * bookmark location.  This may confuse the user when looking at the
     * list of bookmarks.  Therefore, disabling full history encouraged for
     * such documents.
     *
     * @param enabled Set true to enable the list to contain full history;
     *      false to list only the unique bookmarks in order of first
     *      appearance.
     *
     ***********************************************************************
     */
    public void setUseFullHistory(boolean enabled)
    {
        mIsFullHistoryWanted = enabled;
    }

    /*
     ***********************************************************************
     * Display and control maintenance methods
     ***********************************************************************
     */
    /**
     * Updates the display to match the current bookmarked position.
     * That is the one returned by the manager's getCurPos() method.
     *
     * <p>
     *
     * This method needs to be called when the
     * {@link TextBookmarkMgr#getCurPos()}
     *
     * changes in a way that requires the display to change.  When the
     * display need not change, only {@link updateBookmarkCombo} needs
     * to be called.
     *
     ***********************************************************************
     */
    protected void updateToNewBookmark()
    {
        TextBookmark newPos = mBookmarkMgr.getCurPos();
        TextDocInfo newDocInfo = newPos.getDocInfo();
        boolean replaceDocInfo = !newDocInfo.isSameDoc(mCurDocInfo);
        int docPos = newPos.getDocPos();

        mDebugMgr.println(
            "NewPos("
            + (replaceDocInfo ? "rep" : "keep")
            + ", cp=" + Integer.toString(mTextPane.getCaretPosition())
            + "): "
            + newPos.toInfoString());

        try
        {
            if (replaceDocInfo)
            {
                if (newDocInfo.hasUrl())
                {
                    if (newPos.hasTgtUrl())
                    {
                        mDebugMgr.println("  - setDoc(bmUrl)");
                        mTextPane.setPage(newDocInfo.getUrl());
                    }
                    else
                    {
                        mDebugMgr.println("  - setDoc(docUrl)");
                        mTextPane.setPage(newDocInfo.getUrl());
                    }
                }
                else
                {
                    mDebugMgr.println("  - setDoc(doc)");
                    mTextPane.setStyledDocument(newDocInfo.getDoc());
                }
                mCurDocInfo = newDocInfo;
            }
            // not working!
            if (newPos.hasTgtUrl())
            {
                //mDebugMgr.println("  sp(url) '" + newPos.getTgtUrl() + "'");
                //mTextPane.setPage(newPos.getTgtUrl());

                //mDebugMgr.println("  s2(url) '" + newPos.getTgtUrl() + "'");
                //mTextPane.scrollToReference(newPos.getTgtUrl().toString());

                mDebugMgr.println("  s2(ref) '" + newPos.getTgtUrl() + "'");
                mTextPane.scrollToReference(newPos.getTgtUrl().getRef());
            }
            else if (newPos.hasHrefStr())
            {
                mDebugMgr.println("  s2(hrf) '" + newPos.getHrefStr() + "'");
                mTextPane.scrollToReference(newPos.getHrefStr());
            }
            // Note that a valid caretPos may exist to alter things in any case
            if (0 <= docPos)
            {
                mDebugMgr.println("  set-pos '" + docPos + "'");
                mTextPane.setCaretPosition(docPos);
            }
            mDebugMgr.println(
                "...NewPos->cp="
                + Integer.toString(mTextPane.getCaretPosition())
                );
        }
        catch (Exception ex)
        {
            informUser(ex);
        }
        updateBookmarkCombo();

    } /* updateToNewBookmark */

    /**
     * Updates the content of the Bookmarks Combo Box to match the current
     * history list.
     *
     * <p>
     *
     * This method needs to be called whenever the
     *
     * {@link TextBookmarkMgr#insertBookmark} method is called.  However,
     * this method is called by the {@link updateToNewBookmark} method, so it
     * only needs to be directly called when a bookmark is added or altered
     * in a way that does not require the text display to be updated.
     *
     ***********************************************************************
     */
    protected void updateBookmarkCombo()
    {
        List<TextBookmark> historyList =
            (mIsFullHistoryWanted
             ? mBookmarkMgr.getFullHistory()
             : mBookmarkMgr.getUniqueHistory());

        DefaultComboBoxModel<TextBookmark> newModel =
            new DefaultComboBoxModel<TextBookmark>(
                historyList.toArray(new TextBookmark[0]));

        mBookmarkCombo.setModel(newModel);

        mFwdBtn.setEnabled(mBookmarkMgr.hasForward());

    } /* updateBookmarkCombo */

    /**
     * Determines if the given content should be considered HTML.
     *
     * @param content Final String containing the content to check.
     *
     * @return True if the content should be considered HTML, false otherwise.
     *
     ***********************************************************************
     */
    private static boolean detectIsHtml(final String content)
    {
        /*
         * Valid HTML requires that the first element be "html", but either
         * upper or lower case is accepted.  That element may also contain
         * attributes, so "<html" is what should be searched for.
         *
         * That first entry may be preceeded by comment or other meta-entries.
         * However, the first non-whitespace character must be '<'.
         *
         * One might also expect that the "html" eleent must be closed, but
         * HTML is forgiving in that respect to searching for that might
         * fail.
         *
         * Even using both of those conditions, it is entirely
         * possible that on rare occassions the document will be
         * plain-text.  The potential is low so that flaw is currently
         * considered acceptable.
         */
        boolean result = false;
        String trimmedString = content.trim();

        if ((!trimmedString.isEmpty()) && ('<' == trimmedString.charAt(0)))
        {
            result = (0 <= trimmedString.toLowerCase().indexOf("<html"));
        }
        return result;
    } /* detectIsHtml */

    /*
     ***********************************************************************
     * User interaction support methods and classes
     ***********************************************************************
     */
    /* *
     * Method necessary to implement the HyperlinkListener interface.
     *
     * @param e HyperlinkEvent that occurred to request a change of view
     *      position.
     *
     ***********************************************************************
     */
    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void hyperlinkUpdate(HyperlinkEvent e)
    {
        if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED)
        {
            //Note that getInputEvent() contains modifier keys
            mDebugMgr.println(
                "HYP: url='" + e.getURL()
                + "', d='" + e.getDescription()
                + "'");
            mDebugMgr.pushIndent();
            //*
            javax.swing.text.Element srcEle = e.getSourceElement();
            mDebugMgr.println(
                "SE: name='" + srcEle.getName()
                + "', eCnt='" + srcEle.getElementCount()
                + "', '" + srcEle.getDocument()
                + "'");
            //*/

            try
            {
                TextBookmark bookmark = null;

                //String href = null;
                //URI uri = null;
                URL url = e.getURL();

                if (null == url)
                {
                    // The URL is usually null when content is from text

                    String desc = e.getDescription();

                    if (null != desc)
                    {
                        mDebugMgr.println("linkDesc='" + desc + "'");
                        if (desc.startsWith("#"))
                        {
                            bookmark = createHrefBookmark(desc.substring(1));
                        }
                        else
                        {
                            mDebugMgr.println(
                                "linkDesc='" + desc + "' not supported.");
                            informUser(
                                "Linkage to file\n  "
                                + desc
                                + "\nis not supported.");
                            //bookmark = createNewBookmark(URI.create(desc).toURL());
                            //Desktop.getDesktop().browse(e.getURL().toURI());
                        }
                    }
                    else
                    {
                        mDebugMgr.println("- Got null URL and description");
                    }
                }
                else if (url.toString().toLowerCase().startsWith("http"))
                {
                    mDebugMgr.println(
                        "ext-url='" + url.toString() + "' not supported.");
                    informUser(
                        "Linkage to external url\n  "
                        + url.toString()
                        + "\nis not supported.");
                }
                else
                {
                    pubUrl(url, " jumping to ");
                    bookmark = createNewBookmark(url);
                }
                if (null == bookmark)
                {
                    mDebugMgr.println("- Linkage produced no bookmark.");
                }
                else
                {
                    mBookmarkMgr.insertBookmark(bookmark);
                    updateToNewBookmark();
                }
            }
            /*
            catch (MalformedURLException mex)
            {
                mDebugMgr.println("MalformedURLException: " + mex.getMessage());
            }
            catch (URISyntaxException uex)
            {
                mDebugMgr.println("URISyntaxException: " + uex.getMessage());
            }
            catch (IOException ioe)
            {
                mDebugMgr.println("IOException: " + ioe.getMessage());
            } //*/
            finally
            {
                mDebugMgr.popIndent();
            }
        } // end if ACTIVATED
    } /* hyperlinkUpdate */

    /**
     * ActionListener interface implementation for Bookmark control buttons.
     *
     ***********************************************************************
     */
    private class addBookmarkListener implements ActionListener
    {
        /**
         * Constructor.
         *
         * @param isBack Set true for a go-back button action, false for
         *      go-forward.
         *
         *******************************************************************
         */
        public addBookmarkListener()
        {
            // nothing needed here OBSOLETE class
        }

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public void actionPerformed(ActionEvent e)
        {
            doAddBookmark();
        }
    } /* addBookmarkListener */

    private void doAddBookmark()
    {
        int caretPos = mTextPane.getCaretPosition();
        int scrollPos = mScrollPane.getVerticalScrollBar().getValue();
        String selection = mTextPane.getSelectedText();

        if ((0 >= caretPos) && (0 >= scrollPos))
        {
            informUser("Top of document is automatically bookmarked.");
        }
        else if ((0 >= caretPos) && (0 < scrollPos))
        {
            informUser(
                "You must first select text/location to be bookmarked.");
        }
        else
        {
            String label =
                (mCurDocInfo.hasUrl()
                 ? getBaseFilename(mCurDocInfo.getUrl()) + "-"
                 : "");
            if (null != selection)
            {
                label += selection;
            }
            TextInputDialog dlg =
                new TextInputDialog(mOwner, "Bookmark Creation", true);

            label = dlg.requestUserInput("Bookmark Name", label);
            mDebugMgr.println(
                "AddBookmark(" + label + "): cp=" + caretPos);
            if (null != label)
            {
                mBookmarkMgr.insertBookmark(
                    createCustomBookmark(caretPos, label));

                updateBookmarkCombo();
            }
        }
    } /* doAddBookmark */

    /**
     * ActionListener interface implementation for Bookmark control buttons.
     *
     ***********************************************************************
     */
    private class bookmarkButtonListener implements ActionListener
    {
        private final boolean mIsBack;

        /**
         * Constructor.
         *
         * @param isBack Set true for a go-back button action, false for
         *      go-forward.
         *
         *******************************************************************
         */
        public bookmarkButtonListener(boolean isBack)
        {
            mIsBack = isBack;
        }

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public void actionPerformed(ActionEvent e)
        {
            /* OBSOLETE Class
            mDebugMgr.println("BTN: " + (mIsBack ? "back" : "fwd"));
            mDebugMgr.pushIndent();
            if (mIsBack)
            {
                mBookmarkMgr.goBackward();
            }
            else
            {
                mBookmarkMgr.goForward();
            }
            updateToNewBookmark();
            mDebugMgr.popIndent();
            //*/
            doNextBookmark(mIsBack);
        }
    } /* bookmarkButtonListener */

    private void doNextBookmark(boolean isBack)
    {
        mDebugMgr.println("BTN: " + (isBack ? "back" : "fwd"));
        mDebugMgr.pushIndent();
        if (isBack)
        {
            mBookmarkMgr.goBackward();
        }
        else
        {
            mBookmarkMgr.goForward();
        }
        updateToNewBookmark();
        mDebugMgr.popIndent();
    } /* doNextBookmark */

    /**
     * ActionListener interface implementation for the Bookmark Combo control.
     *
     * This maintains internal state in order to avoid recursive calls
     * caused by combo-box actions that this listener causes during
     * execution.
     *
     ***********************************************************************
     */
    private class bookmarkComboListener implements ActionListener
    {
        private boolean mIsNotInAction = true;

        public bookmarkComboListener()
        {
            // nothing needed here
        }

        /**
         * {@inheritDoc}
         *******************************************************************
         */
        @Override
        public void actionPerformed(ActionEvent e)
        {
            if (mIsNotInAction) // blocks recursion
            {
                mIsNotInAction = false;
                TextBookmark thePos =
                    (TextBookmark)(mBookmarkCombo.getSelectedItem());

                mDebugMgr.println("Combo: " + thePos);
                mDebugMgr.pushIndent();

                mBookmarkMgr.insertBookmark(thePos);

                updateToNewBookmark();
                mIsNotInAction = true;
                mDebugMgr.popIndent();
            }/*
            else
            {
                mDebugMgr.println("Combo select ignored");
            }//*/
        }
    } /* bookmarkComboListener */

    /*
     ***********************************************************************
     * Internal factory support methods
     ***********************************************************************
     */
    private TextBookmark createCustomBookmark(int pos, String label)
    {
        return new TextBookmark(mCurDocInfo, pos, label, null, null);
    } /* createCustomBookmark */

    private TextBookmark createHrefBookmark(String hrefText)
    {
        return new TextBookmark(mCurDocInfo, -1, hrefText, null, hrefText);
    } /* createHrefBookmark */

    private TextBookmark createNewBookmark(URL url)
    {
        return createNewBookmark(url, -1);
    } /* createNewBookmark */

    private TextBookmark createNewBookmark(URL url, int pos)
    {
        TextBookmark result = null;
        TextDocInfo docInfo = mCurDocInfo;
        int docPos = pos;

        String label = getBaseFilename(url);
        String ref = url.getRef();
        if (null != ref)
        {
            label += "#" + ref;
        }

        if (!docInfo.isSameDoc(url))
        {
            // need new doc info
            docInfo = new TextDocInfo(url, urlDocType(url));
            if ((0 > docPos) && !docInfo.isHtml())
            {
                // Ensure doc top when not HTML
                docPos = 0;
            }
            mDebugMgr.println(
                "Warning: URL '" + url.toString()
                + "' assigned type '" + docInfo.getContentType()
                + "'");
        }
        result = new TextBookmark(docInfo, docPos, label, url, null);
        return result;

    } /* createNewBookmark */

    private static TextBookmark createTopBookmark(TextDocInfo docInfo)
        throws MalformedURLException
    {
        TextBookmark result = null;

        if (docInfo.hasUrl())
        {
            URL url = docInfo.getUrl();
            String urlRef = url.getRef();
            String label = getBaseFilename(url);

            if (null != urlRef)
            {
                url = removeRef(url);
            }
            result =
                new TextBookmark(docInfo, 0, label + "-Top", url, null);
        }
        else
        {
            result = new TextBookmark(docInfo, 0, "Top", null, null);
        }
        return result;
    } /* createTopBookmark */

    private String urlDocType(URL url)
    {
        String result = PLAIN_DOC_TYPE_STR;
        String[] split = url.getPath().split("/+");
        String last = split[split.length - 1];

        mDebugMgr.pushIndent();
        mDebugMgr.println("typeFile = '" + last + "'");
        split = last.split("[.]+");
        last = split[split.length - 1].toLowerCase();
        mDebugMgr.println(" fileExt = '" + last + "'");
        mDebugMgr.popIndent();

        if ((last.equals("htm")) || (last.equals("html")))
        {
            result = HTML_DOC_TYPE_STR;
        }
        return result;
    }
    /*
     ***********************************************************************
     * Data manipulation support and debug into methods
     ***********************************************************************
     */
    private void pubCurPos(String pfx)
    {
        StringBuilder buff = new StringBuilder();

        if (null != pfx)
        {
            buff.append(pfx);
        }
        buff.append("cp=" + mTextPane.getCaretPosition());
        buff.append(", sp=" + mScrollPane.getVerticalScrollBar().getValue());

        mDebugMgr.println(buff.toString());
    } /* setContent */

    private void pubUrl(URL url, String pfx)
    {
        StringBuilder buff = new StringBuilder();

        if (null != pfx)
        {
            buff.append(pfx);
        }
        buff.append("URL = '" + url.toString());
        /*
        String pfx = "\n" + mDebugMgr.getIndentPfx() + "    ";
        buff.append("'" + pfx + File = '" + url.getFile());
        buff.append("'" + pfx + Host = '" + url.getHost());
        buff.append("'" + pfx + Path = '" + url.getPath());
        buff.append("'" + pfx + Port = '" + url.getPort());
        buff.append("'" + pfx + Proto= '" + url.getProtocol());
        buff.append("'" + pfx + Query= '" + url.getQuery());
        buff.append("'" + pfx + Ref  = '" + url.getRef());
        buff.append("'" + pfx + UInfo= '" + url.getUserInfo());
        //buff.append("'" + pfx + ~='" + url.get~());
        //*/
        buff.append("'");
        mDebugMgr.println(buff.toString());
    } /* pubUrl */

    private static String getBaseFilename(URL url)
    {
        String[] strs = url.getPath().split("/+");
        return strs[strs.length - 1];

    } /* getBaseFilename */

    private static URL removeRef(URL url)
        throws MalformedURLException
    {
        URL result = null;
        String urlStr = url.toString();
        String urlRef = url.getRef();

        if (null != urlRef)
        {
            int refPos = urlStr.lastIndexOf(urlRef);

            if (0 > refPos)
            {
                throw new RuntimeException(
                    "Unable to determine URL reference location.");
            }
            urlStr = urlStr.substring(0, refPos);
            int strLen = urlStr.length();
            if (1 < strLen)
            {
                if ('#' == urlStr.charAt(strLen - 1))
                {
                    urlStr.substring(0, strLen - 1);
                }
                result = URI.create(urlStr).toURL();
            }
            else
            {
                throw new RuntimeException(
                    "removeRef("
                    + url.toString()
                    + ") result invalid '"
                    + urlStr
                    + "'");
            }
        }
        else
        {
            result = url;
        }
        return result;

    } /* removeRef */
}
