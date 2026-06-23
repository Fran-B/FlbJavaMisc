/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251217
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

import java.awt.Window;
/* OBSOLETE ***
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JDialog;
*** */

//import flb.gui.CancelOkayControlPanel;
import flb.gui.InputDialog;
//import flb.gui.UiGlobals;

/**
 * Dialog to use for selecting the "type" of print dialog to present to the
 * used for interfacing with a printer.
 *
 * Java supplies two types of dialog: COMMON and NATIVE.  This dialog
 * supports both of those plus CUSTOM.  These possibilities are controlled
 * by the menbers of {@link PrinterDialogTypeEnum}.
 *
 ***************************************************************************
 */
public class PrinterDialogTypeSelectDialog
    extends InputDialog<PrinterDialogTypeEnum, PrinterDialogTypeSelectPanel>
{
    /*
    private final PrinterDialogTypeSelectPanel mPrintTypeSelect =
        new PrinterDialogTypeSelectPanel();
    */
    /**
     * Default constructor for class PrinterDialogTypeSelectDialog
     *
     * @param owner {@link Window} to set as owner of this dialog.
     *
     ***********************************************************************
     */
    public PrinterDialogTypeSelectDialog(Window owner)
    {
        super(owner, new PrinterDialogTypeSelectPanel(),
              "Choose Dialog Type", true);

    } /* PrinterDialogTypeSelectDialog */

    /* OBSOLETE ***
    /**
     * Determines if the last call to {@link #setVisible} was cancelled.
     *
     * @return True when the last call was cancelled, false when okay.
     *
     ***********************************************************************
     * /
    public boolean isCancelled()
    {
        return mButtonPanel.isCancelled();
    } *** */

    /**
     * Gets the currently selected value.
     *
     * @return The currently selected {@link PrinterDialogTypeEnum}; null
     *      when none selected or previous request was cancelled.
     *
     ***********************************************************************
     */
    public PrinterDialogTypeEnum requestUserSelection()
    {
        return this.requestUserInput(null);
    } /* requestUserSelection */

    /**
     * {@inheritDoc}
     ***********************************************************************
     * /
    @Override
    public void setVisible(boolean b)
    {
        if (b)
        {
            mButtonPanel.initializeState();
        }
        // pass action request to parent for actual implementation.
        super.setVisible(b);
    } /* setVisible */
    
}
