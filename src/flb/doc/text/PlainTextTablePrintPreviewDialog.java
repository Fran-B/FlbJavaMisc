/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250326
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
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;

import flb.print.PrinterDialog;

/**
 * Dialog to preview a {@link PlainTextTablePrintDoc}.
 *
 *
 ***************************************************************************
 */
public class PlainTextTablePrintPreviewDialog extends JDialog
{
    private final PlainTextTablePrintDoc mTablePrintDoc;
    private final PrinterDialog mPrintDialog;
    /** Text area where data is displayed. */
    private final JTextArea mTextPanel = new JTextArea(5,30);

    /**
     * Constructor for class PlainTextTablePrintPreviewDialog
     *
     * @param tablePrintDoc {@link PlainTextTablePrintDoc} to preview.
     * @param printDialog {@link PrinterDialog} requesting the preview.
     *
     ***********************************************************************
     */
    public PlainTextTablePrintPreviewDialog(
        PlainTextTablePrintDoc tablePrintDoc, PrinterDialog printDialog)
    {
        super(printDialog, true);  // initialize as modal

        mTablePrintDoc = tablePrintDoc;
        mPrintDialog = printDialog;

        BorderLayout theLayout = new BorderLayout();

        this.getContentPane().setLayout(theLayout);

        this.add(createNorthPanel(),  BorderLayout.NORTH);
        this.add(createSouthPanel(),  BorderLayout.SOUTH);
        this.add(createCenterPanel(), BorderLayout.CENTER);

        this.validate();
        this.pack();

    } /* PlainTextTablePrintPreviewDialog */

    /** {@inheritDoc} */
    @Override
    public void setVisible(boolean makeVisible)
    {
        System.out.println("PTTPPD.setVis " + (makeVisible ? "(T)" : "(F)"));
        if (makeVisible)
        {
            populateTextDisplay();
        }
        super.setVisible(makeVisible);
    } /* setVisible */

    private final JCheckBox mWidthFirstChkBox =
        new JCheckBox("Print Width First", true);
    private final JCheckBox mRepeatHeadingsChkBox =
        new JCheckBox("Repeat Headings", true);
    private final int H_SPACE = 2;
    private final int V_SPACE = 2;

    private Box createNorthPanel()
    {
        Box result = Box.createVerticalBox();
        mWidthFirstChkBox.setSelected(mTablePrintDoc.isWidthFirst());

        mWidthFirstChkBox.addActionListener(
            new ActionListener()
            {
                public void actionPerformed(ActionEvent e)
                {
                    boolean isWidthFirst = mWidthFirstChkBox.isSelected();
                    System.out.println("PWF=" + Boolean.toString(isWidthFirst));
                    mTablePrintDoc.setWidthFirst(isWidthFirst);
                }
            });

        mRepeatHeadingsChkBox.setSelected(mTablePrintDoc.isRepeatHeadings());

        mRepeatHeadingsChkBox.addActionListener(
            new ActionListener()
            {
                public void actionPerformed(ActionEvent e)
                {
                    boolean isRepeatHeadings = mRepeatHeadingsChkBox.isSelected();
                    System.out.println("RH=" + Boolean.toString(isRepeatHeadings));
                    mTablePrintDoc.setRepeatHeadings(isRepeatHeadings);
                }
            });

        //result.add(Box.createVerticalStrut(V_SPACE));
        result.add(mWidthFirstChkBox);
        result.add(Box.createVerticalStrut(V_SPACE));
        result.add(mRepeatHeadingsChkBox);

        return result;

    } /* createNorthPanel */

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

    private JPanel createCenterPanel()
    {
        JPanel result = new JPanel();

        //Dimension dim = new Dimension(640, 480);
        Dimension dim = new Dimension(320, 240);
        result.setPreferredSize(dim);

        Font origTextFont = mTextPanel.getFont();
        int fontSize = origTextFont.getSize();
        if (11 < fontSize)
        {
            //System.out.println("Orig font size = " + Integer.toString(fontSize));
            fontSize = 11;
        }
        mTextPanel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, fontSize));
        //mTextPanel.setMinimumSize(dim);
        //mTextPanel.setPreferredSize(dim);

        JScrollPane scrollPane = new JScrollPane(mTextPanel);
        scrollPane.setHorizontalScrollBarPolicy(
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        result.add(scrollPane);

        return result;
    } /* createCenterPanel */

    private void populateTextDisplay()
    {
        System.out.println("PTTPPD.popTD-bgn...");
        mTextPanel.setText(mTablePrintDoc.getPreviewText(mPrintDialog));
        System.out.println("...PTTPPD.popTD-end");
    } /* populateTextDisplay */
}
