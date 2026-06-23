/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250403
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
package flb.doc.text;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
//import javax.swing.JTextArea;
import javax.swing.JTextPane;
//import javax.swing.ScrollPaneConstants;

import flb.gui.UiGlobals;
import flb.print.PrinterDialog;

/**
 * Dialog to preview a {@link PlainTextStringPrintDoc}.
 *
 ***************************************************************************
 */
public class PlainTextStringPrintPreviewDialog
    extends JDialog
    implements UiGlobals
{
    //private final int H_SPACE = 2;
    //private final int V_SPACE = 2;

    private final PlainTextStringPrintDoc mPrintDoc;
    private final PrinterDialog mPrintDialog;
    /** Text area where data is displayed. */
    private final JTextPane mTextPanel = new JTextPane();
    //private final JTextArea mTextPanel = new JTextArea();
    private final JScrollPane mScrollPane = new JScrollPane(mTextPanel);

    /**
     * Constructor for class PlainTextStringPrintPreviewDialog
     *
     * @param printDoc {@link PlainTextStringPrintDoc} to preview.
     * @param printDialog {@link PrinterDialog} requesting the preview.
     *
     ***********************************************************************
     */
    public PlainTextStringPrintPreviewDialog(
        PlainTextStringPrintDoc printDoc, PrinterDialog printDialog)
    {
        super(printDialog, true);  // initialize as modal

        mPrintDoc = printDoc;
        mPrintDialog = printDialog;

        BorderLayout theLayout = new BorderLayout();

        this.getContentPane().setLayout(theLayout);

        JComponent docPanel = mPrintDoc.getPreviewDocControls(mPrintDialog);

        if (null != docPanel)
        {
            this.add(docPanel,  BorderLayout.NORTH);
        }
        this.add(createSouthPanel(),  BorderLayout.SOUTH);
        this.add(createCenterPanel(), BorderLayout.CENTER);

        this.validate();
        this.pack();

    } /* PlainTextStringPrintPreviewDialog */

    /** {@inheritDoc} */
    @Override
    public void setVisible(boolean makeVisible)
    {
        //System.out.println("PTSPPD.setVis " + (makeVisible ? "(T)" : "(F)"));
        if (makeVisible)
        {
            populateTextDisplay();
        }
        super.setVisible(makeVisible);
    } /* setVisible */

    private Box createSouthPanel()
    {
        Box result = Box.createHorizontalBox();
        JButton printBtn = new JButton("Print");
        JButton closeBtn = new JButton("Close");

        result.add(Box.createHorizontalGlue());
        result.add(closeBtn);
        result.add(Box.createHorizontalStrut(H_SPACE));
        result.add(Box.createHorizontalGlue());
        result.add(Box.createHorizontalStrut(H_SPACE));
        result.add(printBtn);
        result.add(Box.createHorizontalGlue());

        closeBtn.addActionListener(
            new ActionListener()
            {
                public void actionPerformed(ActionEvent e)
                {
                    setVisible(false);
                }
            });

        printBtn.addActionListener(
            new ActionListener()
            {
                public void actionPerformed(ActionEvent e)
                {
                    mPrintDialog.doPrint();
                    setVisible(false);
                }
            });

        return result;

    } /* createSouthPanel */

    private JScrollPane createCenterPanel()
    {
        //Dimension dim = new Dimension(STD_DLG_COMPONENT_PREF_DIM);

        /* *** For Plain-Text JTextArea
        Font origTextFont = mTextPanel.getFont();
        int fontSize = origTextFont.getSize();
        if (11 < fontSize)
        {
            //System.out.println("Orig font size = " + Integer.toString(fontSize));
            fontSize = 11;
        }
        mTextPanel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, fontSize));
        // *** end Plain-Text */

        //* *** For HML JTextPane
        mTextPanel.setContentType("text/html");
        // *** */

        mTextPanel.setEditable(false);
        mScrollPane.setPreferredSize(
            new Dimension(STD_DLG_COMPONENT_PREF_DIM));
        return mScrollPane;
    } /* createCenterPanel */

    /**
     * Refreshes the text display.  Should be called when a preference is
     * changed.
     *
     ***********************************************************************
     */
    public void refreshPreviewText()
    {
        populateTextDisplay();
    } /* refreshPreviewText */

    private void populateTextDisplay()
    {
        /*
        System.out.println("PTTPPD.popTD-bgn...");
        Dimension dims = mScrollPane.getPreferredSize();
        System.out.println("...PTTPPD spPS=" + dims.toString());
        dims = mTextPanel.getPreferredSize();
        System.out.println("...PTTPPD taPS=" + dims.toString());
        //*/
        String theText = mPrintDoc.getPreviewText(mPrintDialog);
        if (null != theText)
        {
            mTextPanel.setText(theText);
            /*
            System.out.println("<--- Begin preview text content:");
            System.out.println(theText);
            System.out.println("--- End preview text content --->");
            //*/
        }
        else
        {
            mTextPanel.setText("Preview text not available.");
        }
        //mTextPanel.revalidate();
        //mScrollPane.revalidate();
        //this.validate();
        mTextPanel.setCaretPosition(0);
        //setScrollMin(mScrollPane.getHorizontalScrollBar());
        //setScrollMax(mScrollPane.getVerticalScrollBar());
        /*
        dims = mScrollPane.getPreferredSize();
        System.out.println("...PTTPPD spPS=" + dims.toString());
        dims = mTextPanel.getPreferredSize();
        System.out.println("...PTTPPD taPS=" + dims.toString());
        System.out.println("...PTTPPD.popTD-end");
        //*/
    } /* populateTextDisplay */

    private void setScrollMax(JScrollBar scrollBar)
    {
        scrollBar.setValue(scrollBar.getMaximum());
    } /* setScrollMin */

    private void setScrollMin(JScrollBar scrollBar)
    {
        scrollBar.setValue(scrollBar.getMinimum());
    } /* setScrollMin */
}
