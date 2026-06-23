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

//import java.awt.event.ItemEvent;
//import java.awt.event.ItemListener;

import javax.swing.BorderFactory;
//import javax.swing.Box;
//import javax.swing.BoxLayout;
//import javax.swing.JComboBox;
//import javax.swing.JLabel;
//import javax.swing.JPanel;

import flb.gui.ItemSelectComboPanel;
import flb.gui.UiGlobals;

/**
 * Panel providing for user selection of printer dialog type.
 *
 *
 ***************************************************************************
 */
public class PrinterDialogTypeSelectPanel
    extends ItemSelectComboPanel<PrinterDialogTypeEnum>
{
    /**
     * Default constructor for class PrinterDialogTypeSelectPanel
     *
     * Creates panel without border and no dialog type selected.
     *
     ***********************************************************************
     */
    public PrinterDialogTypeSelectPanel()
    {
        this(null, false);
    } /* PrinterDialogTypeSelectPanel */

    /**
     * Constructor for class PrinterDialogTypeSelectPanel
     *
     * @param defaultType {@link PrinterDialogTypeEnum} member to set as
     *      initial (default) selection; may be null.
     *
     * @param addBorder Set true to have a border painter around the panel;
     *      false for no border.
     *
     ***********************************************************************
     */
    public PrinterDialogTypeSelectPanel(
        PrinterDialogTypeEnum defaultType, boolean addBorder)
    {
        super("Print Dialog Type:", PrinterDialogTypeEnum.values());
        
        if (addBorder)
        {
            this.setBorder(BorderFactory.createTitledBorder(""));
        }

        if (null != defaultType)
        {
            setValue(defaultType);
        }
    } /* PrinterDialogTypeSelectPanel */

    /**
     * Gets the currently selected value.
     *
     * @return The currently selected {@link PrinterDialogTypeEnum}; null
     *      when none selected.
     *
     ***********************************************************************
     */
    public PrinterDialogTypeEnum getSelectedType()
    {
        //return (PrinterDialogTypeEnum)mCombo.getSelectedItem();
        return this.getValue();
    } /* getSelectedType */
}
