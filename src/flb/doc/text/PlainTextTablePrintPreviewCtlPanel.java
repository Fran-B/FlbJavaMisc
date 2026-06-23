/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250407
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

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

//import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JTextField;

/**
 * Print-preview control panel for a "plaim text" table document.
 *
 *
 ***************************************************************************
 */
public class PlainTextTablePrintPreviewCtlPanel extends Box
{
    private final PlainTextTablePrintDoc mTablePrintDoc;
    //private final PrinterDialog mPrintDialog;

    private final JCheckBox mWidthFirstChkBox =
        new JCheckBox("Print Width First", true);
    private final JCheckBox mRepeatHeadingsChkBox =
        new JCheckBox("Repeat Headings", true);
    private final JButton mColEditBtn = new JButton("Edit Col Width");
    private final JTextField mColIndexField = new JTextField("0");
    //private final int H_SPACE = 2;
    private final int V_SPACE = 2;

    /**
     * Default constructor for class PlainTextTablePrintPreviewCtlPanel
     *
     * @param tablePrintDoc {@link PlainTextTablePrintDoc} to interact with.
     *
     ***********************************************************************
     */
    public PlainTextTablePrintPreviewCtlPanel(
        PlainTextTablePrintDoc tablePrintDoc)//, PrinterDialog printDialog)
    {
        super(BoxLayout.Y_AXIS);
        mTablePrintDoc = tablePrintDoc;
        //mPrintDialog = printDialog;

        mWidthFirstChkBox.setSelected(mTablePrintDoc.isWidthFirst());

        mWidthFirstChkBox.addActionListener(
            new ActionListener()
            {
                public void actionPerformed(ActionEvent e)
                {
                    boolean isWidthFirst = mWidthFirstChkBox.isSelected();
                    //System.out.println("PWF=" + Boolean.toString(isWidthFirst));
                    mTablePrintDoc.setWidthFirst(isWidthFirst);
                    mTablePrintDoc.refreshPreview();
                }
            });

        mRepeatHeadingsChkBox.setSelected(mTablePrintDoc.isRepeatHeadings());

        mRepeatHeadingsChkBox.addActionListener(
            new ActionListener()
            {
                public void actionPerformed(ActionEvent e)
                {
                    boolean isRepeatHeadings = mRepeatHeadingsChkBox.isSelected();
                    //System.out.println("RH=" + Boolean.toString(isRepeatHeadings));
                    mTablePrintDoc.setRepeatHeadings(isRepeatHeadings);
                    mTablePrintDoc.refreshPreview();
                }
            });

        //this.add(Box.createVerticalStrut(V_SPACE));
        //this.add(BorderFactory.createTitledBorder("Table Format Controls");
        this.add(mWidthFirstChkBox);
        this.add(Box.createVerticalStrut(V_SPACE));
        this.add(mRepeatHeadingsChkBox);

    } /* PlainTextTablePrintPreviewCtlPanel */

    private void doColWidthEdit()
    {
        String indexStr = mColIndexField.getText();
        try
        {
            if (indexStr.trim().isEmpty())
            {
                informUser("Integer column index needed");
            }
            else
            {
                int index = Integer.valueOf(indexStr);
                /*
                mColInfoEditor.show(
                    mTablePrintDoc.getFormatter().getColWidthInfo(index));
                mTablePrintDoc.refreshPreview();
                //*/
            }
        }
        catch (Exception ex)
        {
            informUser(ex.toString());
        }
    } /* doColWidthEdit */

    private void informUser(String msg)
    {
        System.out.println(msg);
    }
}
