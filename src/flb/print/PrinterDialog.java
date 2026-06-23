/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250321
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
package flb.print;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Window;
import java.util.Collection;
import java.util.Locale;

import javax.print.Doc;
import javax.print.DocPrintJob;
import javax.print.DocFlavor;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.attribute.Attribute;
import javax.print.attribute.AttributeSet;
import javax.print.attribute.EnumSyntax;
import javax.print.attribute.IntegerSyntax;
import javax.print.attribute.TextSyntax;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.Copies;
import javax.print.attribute.standard.JobName;
//import javax.print.attribute.standard.MediaSizeName;
//import javax.print.attribute.standard.NumberUp;
//import javax.print.attribute.standard.OrientationRequested;
//import javax.print.attribute.standard.Sides;


import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
//import javax.swing.ButtonGroup;
import javax.swing.JButton;
//import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
//import javax.swing.JRadioButton;
import javax.swing.JSeparator;

//import flb.doc.PrintDocument;
import flb.gui.DataReviewDialog;
//import flb.gui.LabeledHorizComponents;
import flb.gui.UiGlobals;

/**
 * Dialog for printing a document.
 *
 * The layout of the dialog, top to bottom, is as follows:
 *
 * <ul>
 *   <li><b>North:</b> Printer selection combo box.</li>
 *   <li>
 *     <b>Center:</b>
 *     <ul>
 *       <li>Copies combo box.</li>
 *       <!--li>{@link PagesSelectPanel}</li-->
 *       <!--li>{@link PrintPaperControlPanel}</li>
 *       <li>{@link PrintMediaAndQualityPanel}</li>
 *       <li>{@link PrintLayoutPanel}</li-->
 *       <!--li>{@link PaperHandlingPanel}</li-->
 *       <li>{@link PrintPrefsControlPanel}</li>
 *     </ul>
 *   </li>
 *   <li><b>South:</b> Preview, Cancel and Print buttons.</li>
 * </ul>
 *
 ***************************************************************************
 */
public class PrinterDialog extends JDialog implements UiGlobals
{
    /* * Horizontal space between components */
    //private static final int H_SPACE = 2;
    /* * Vertical space between components */
    //private static final int V_SPACE = 2;
    
    private final JComboBox<PrintService> mPrinterSelectCombo =
        new JComboBox<>();
    private final JComboBox<Integer> mCopyCountCombo = new JComboBox<>();
    //private final PagesSelectPanel mPagesChoice = new PagesSelectPanel();
    //private final PaperHandlingPanel mPaperHandling = new PaperHandlingPanel();
    private final PrintPrefsControlPanel mPrefsControlPanel =
        new PrintPrefsControlPanel();

    private boolean mIsCancelled = false;
    private PrintDocument mDocument = null;
    private String mJobName = null;
    private PrintService[] mPrintServices = null;
    private final Window mOwner;

    /**
     * Constructor for class PrinterDialog
     *
     * @param owner {@link Window} to set as owner of this dialog.
     * @param supportedPaper Collection of {@link PaperSizeEnum} identifying
     *      paper sizes to be supported.  Use null for all.
     *
     ***********************************************************************
     */
    public PrinterDialog(
        Window owner, Collection<PaperSizeEnum> supportedPaper)
    {
        super(owner, DEFAULT_MODALITY_TYPE);  // initialize as modal
        mOwner = owner;

        BorderLayout theLayout = new BorderLayout();

        this.getContentPane().setLayout(theLayout);

        mPrefsControlPanel.populatePaperSizes(supportedPaper);

        this.add(createNorthPanel(), BorderLayout.NORTH);
        this.add(createSouthPanel(),  BorderLayout.SOUTH);
        //this.add(createEastPanel(),  BorderLayout.EAST);
        this.add(createCenterPanel(),  BorderLayout.CENTER);

        this.validate();
        this.pack();

    } /* PrinterDialog */

    private Box createNorthPanel()
    {
        Box result = Box.createHorizontalBox();

        result.add(Box.createHorizontalStrut(H_SPACE));
        result.add(new JLabel("Printer:"));
        result.add(Box.createHorizontalGlue());
        result.add(mPrinterSelectCombo);
        result.add(Box.createHorizontalGlue());

        return result;
        
    } /* createNorthPanel */

    private Box createSouthPanel()
    {
        Box result = Box.createHorizontalBox();
        JButton previewBtn = new JButton("Preview");
        JButton printBtn = new JButton("Print");
        JButton cancelBtn = new JButton("Cancel");

        result.add(Box.createHorizontalGlue());
        result.add(previewBtn);
        result.add(Box.createHorizontalStrut(H_SPACE));
        result.add(Box.createHorizontalGlue());
        result.add(Box.createHorizontalStrut(H_SPACE));
        result.add(cancelBtn);
        result.add(Box.createHorizontalStrut(H_SPACE));
        result.add(Box.createHorizontalGlue());
        result.add(Box.createHorizontalStrut(H_SPACE));
        result.add(printBtn);
        result.add(Box.createHorizontalGlue());

        cancelBtn.addActionListener(
            new ActionListener()
            {
                public void actionPerformed(ActionEvent e)
                {
                    cancelPrint();
                }
            });

        printBtn.addActionListener(
            new ActionListener()
            {
                public void actionPerformed(ActionEvent e)
                {
                    doPrint();
                }
            });

        previewBtn.addActionListener(
            new ActionListener()
            {
                public void actionPerformed(ActionEvent e)
                {
                    previewDoc();
                }
            });

        return result;
        
    } /* createSouthPanel */

    private Box createHorizBox(String label, JComponent component)
    {
        Box result = Box.createHorizontalBox();

        result.add(Box.createHorizontalStrut(H_SPACE));
        result.add(new JLabel(label));
        result.add(Box.createHorizontalGlue());
        result.add(component);
        result.add(Box.createHorizontalGlue());

        return result;
    }

    private JPanel createCenterPanel()
    {
        JPanel result = new JPanel();
        result.setLayout(new BoxLayout(result, BoxLayout.Y_AXIS));

        result.add(Box.createVerticalStrut(V_SPACE));
        result.add(createHorizBox("Copies", mCopyCountCombo));
        result.add(new JSeparator());

        //private PagesSelectPanel mPagesChoice = new PagesSelectPanel();
        // Print in Color (Y/N)

        result.add(mPrefsControlPanel);

        for (int i = 1; i < 10; ++i)
        {
            mCopyCountCombo.addItem(i);
        }
        mCopyCountCombo.setSelectedIndex(0);


        return result;

    } /* createCenterPanel */

    /**
     * Populates the Printer Selection Combo box.
     *
     ***********************************************************************
     */
    private void populatePrinterSelectCombo()
    {
        mPrinterSelectCombo.removeAllItems();

        //JComboBox<String> mPrinterSelectCombo = new JComboBox<>();
        for (PrintService thisSvc : mPrintServices)
        {
            mPrinterSelectCombo.addItem(thisSvc);//.getName());
        }
        mPrinterSelectCombo.setSelectedIndex(0);

    } /* populatePrinterSelectCombo */

    /**
     * Presents the user with a message dialog with a given message.
     *
     * @param msg String containing message for the user.
     *
     ***********************************************************************
     */
    public void informUser(final String msg)
    {
        JOptionPane.showMessageDialog(this, msg);
    }

    /**
     * Presents the user with this dialog to schedule the print job.
     *
     * @param doc PrintDocument to be printed.
     * @param jobName String containing name for the print job.
     *
     ***********************************************************************
     */
    public void promptPrint(PrintDocument doc, String jobName)
    {
        mDocument = doc;
        mJobName = jobName;
        DocFlavor docFlavor = mDocument.getFlavor();
        // att = mDocument.getPrintAttributes();
        // for (att) { set att defaults }
        mPrintServices =
            PrintServiceLookup.lookupPrintServices(docFlavor, null);
        populatePrinterSelectCombo();
        if (0 == mPrintServices.length)
        {
            informUser("No print services found.");
        }
        else
        {
            mIsCancelled = false;
            this.setVisible(true);
        }
        mDocument = null;
        mJobName = null;
        mPrintServices = null;
        
    } /* promptPrint */

    /**
     * Cancels the print request and closes the dialog.
     *
     ***********************************************************************
     */
    public void cancelPrint()
    {
        mIsCancelled = true;
        this.setVisible(false);
    } /* cancelPrint */

    /**
     * Shows a "document preview" dialog.
     *
     ***********************************************************************
     */
    private void previewDoc()
    {
        mDocument.showPreview(this);
    } /* previewDoc */

    /**
     * Performs the task of scheduling the print job and closing the dialog.
     *
     ***********************************************************************
     */
    public void doPrint()
    {
        boolean debugAttributes = false;
        boolean isSuccess = false;
        Doc theDoc = mDocument.getPrintDoc(this);
        int serviceIndex = mPrinterSelectCombo.getSelectedIndex();

        if (0 > serviceIndex)
        {
            informUser("No printer selected");
        }
        else
        {
            PrintService printService = mPrintServices[serviceIndex];
            PrintRequestAttributeSet printAttributes =
                getPrintAttributeSet();

            if (null != printAttributes)
            {
                DocPrintJob job = printService.createPrintJob();
                if (null == job)
                {
                    informUser("Print job creation failure.");
                }
                else
                {
                    //* debug:
                    StringBuilder dbgBuff = new StringBuilder();
                    final String indent1 = "    ";
                    final String indent2 = indent1 + indent1;
                    if (debugAttributes)
                    {
                        dbgBuff.append("Pre-job:\n");
                        dbgBuff.append(indent1 + "Doc-Attributes:\n");
                        dbgBuff.append(
                            getAttributeSetDump(
                                theDoc.getAttributes(), indent2));
                        dbgBuff.append(indent1 + "Print-Attributes:\n");
                        dbgBuff.append(
                            getAttributeSetDump(
                                printAttributes, indent2));
                        dbgBuff.append(indent1 + "Job-Attributes:\n");
                        dbgBuff.append(
                            getAttributeSetDump(
                                job.getAttributes(), indent2));
                    } //*/
                    // JobName must be added after obtaining service
                    if (null != mJobName)
                    {
                        printAttributes.add(new JobName(mJobName, Locale.US));
                    }
                    try
                    {
                        job.print(theDoc, printAttributes);

                        //* debug:
                        if (debugAttributes)
                        {
                            dbgBuff.append("Post-job:\n");
                            dbgBuff.append(indent1 + "Doc-Attributes:\n");
                            dbgBuff.append(
                                getAttributeSetDump(
                                    theDoc.getAttributes(), indent2));
                            dbgBuff.append(indent1 + "Print-Attributes:\n");
                            dbgBuff.append(
                                getAttributeSetDump(
                                    printAttributes, indent2));
                            dbgBuff.append(indent1 + "Job-Attributes:\n");
                            dbgBuff.append(
                                getAttributeSetDump(
                                    job.getAttributes(), indent2));
                        } //*/
                        isSuccess = true;
                    }
                    catch (Exception ex)
                    {
                        informUser(ex.getLocalizedMessage());
                    }
                    //* debug:
                    if (debugAttributes)
                    {
                        DataReviewDialog dbgDlg = 
                            new DataReviewDialog(mOwner);
                        dbgDlg.show(
                            dbgBuff.toString(), "Print Attribute Debug");
                    } //*/
                    if (isSuccess)
                    {
                        //informUser("Print job successfully started.");
                        this.setVisible(false);
                    }
                }
            } // end if have paperSize
        } // end if have print service
    } /* doPrint */

    /**
     * Obtains the {@link PrintRequestAttributeSet} as defined by current
     * user selections.
     *
     * When no paper size has been selected, user is informed and null is
     * returned.
     *
     * @return the {@link PrintRequestAttributeSet} defined by current user
     *      selections; null when user selection is inadequate.
     *
     ***********************************************************************
     */
    public PrintRequestAttributeSet getPrintAttributeSet()
    {
        PrintRequestAttributeSet result = null;
        PrintPrefsMgr prefsMgr = getPrintPrefs();

        if (null != prefsMgr)
        {
            result = prefsMgr.getPrintRequestAttributeSet();

            result.add(
                new Copies((Integer)mCopyCountCombo.getSelectedItem()));
            /*
             * Pages selection requires: javax.print.attribute.standard.PageRanges
             *    All: PageRanges(1, Integer.MAX_VALUE);
             *    Range from: PageRanges(first, last);
             *    Select: PageRanges(String)
             *        Where string is comma-separated list of "ranges"
             *          Each entry may either be a single number,
             *          or a first-last, dash-sparated, pair.
             */
            // JobName must be added after obtaining service
            if (null != mJobName)
            {
                result.add(new JobName(mJobName, Locale.US));
            }
        } // end if have paperSize

        return result;

    } /* getPrintAttributeSet */

    /**
     * Obtains the {@link PrintPrefsMgr} with preferences defined by current
     * user selections.
     *
     * When no paper size has been selected, user is informed and null is
     * returned.
     *
     * @return the {@link PrintRequestAttributeSet} defined by current user
     *      selections; null when user selection is inadequate.
     *
     ***********************************************************************
     */
    public PrintPrefsMgr getPrintPrefs()
    {
        PrintPrefsMgr result = null;
        PaperSizeEnum paperSize = mPrefsControlPanel.getPaperSelection();

        if (null == paperSize)
        {
            informUser("Paper size not selected.");
        }
        else
        {
            result = new PrintPrefsMgr();

            mPrefsControlPanel.updateInto(result);

        } // end if have paperSize

        return result;

    } /* getPrintPrefs */

    /**
     * Gets a string containing the currently selected print attributes.
     * Returned string will end with a newline.
     *
     * @param pfx String to prefix each line of dump with.
     *
     * @return String containing the currently selected print attributes.
     *
     ***********************************************************************
     */
    public String getAttributeSetDump(String pfx)
    {
        return getAttributeSetDump(getPrintAttributeSet(), pfx);
    } /* getAttributeSetDump */

    /**
     * Gets a string containing the currently selected print attributes.
     * Returned string will end with a newline.
     *
     * @param attSet  to obtain dump from.
     * @param pfx String to prefix each line of dump with.
     *
     * @return String containing the print attributes dump.
     *
     ***********************************************************************
     */
    public static String getAttributeSetDump(AttributeSet attSet, String pfx)
    {
        StringBuilder result = new StringBuilder();

        if (null == attSet)
        {
            result.append(pfx);
            result.append("Attribute set is null.\n");
        }
        else if (attSet.isEmpty())
        {
            result.append(pfx);
            result.append("Attribute set is empty.\n");
        }
        else
        {
            for (Attribute thisAtt : attSet.toArray())
            {
                result.append(getAttributeDescDump(thisAtt, pfx));
            }
        }
        return result.toString();
    } /* getAttributeSetDump */

    /**
     * Gets a string containing a "descriptive dump" of a print attribute.
     * Returned string will end with a newline.
     *
     * @param theAtt {@link Attribute} to dump.
     * @param pfx String to prefix each line of dump with.
     *
     * @return Milti-line string describing the attribute.
     *
     ***********************************************************************
     */
    public static String getAttributeDescDump(Attribute theAtt, String pfx)
    {
        StringBuilder result = new StringBuilder();
        String indent = pfx + "    ";

        result.append(pfx);
        result.append(theAtt.getName());
        result.append(": ");
        result.append(theAtt.getCategory().toGenericString());
        result.append("\n");

        result.append(indent);
        result.append("toStr='");
        result.append(theAtt.toString());
        result.append("'\n");

        if (theAtt instanceof TextSyntax)
        {
            result.append(indent);
            result.append("value='");
            result.append(((TextSyntax)theAtt).getValue());
            result.append("'\n");
        }
        else if ((theAtt instanceof EnumSyntax)
                 || (theAtt instanceof IntegerSyntax))
        {
            Integer intVal =
                ((theAtt instanceof IntegerSyntax)
                 ? ((IntegerSyntax)theAtt).getValue()
                 : ((EnumSyntax)theAtt).getValue());
            result.append(indent);
            result.append("value=");
            result.append(intVal.toString());
            result.append("\n");
        }
        return result.toString();
    } /* getAttributeDescDump */
}
