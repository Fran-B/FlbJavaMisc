/**
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20250522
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
package flb.print;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.util.Arrays;
import java.util.TreeSet;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;

import flb.gui.ItemSelectComboPanel;
import flb.gui.LabeledHorizComponents;
import flb.gui.UiGlobals;

/**
 * GUI panel containing controls for print-layout selections.
 *
 * This provides layout-control choices that one might also want to store as
 * document preferences.  The panel layout, top to bottom, is as follows:
 *
 * <ul>
 *   <li>Pages per sheet combo box</li>
 *   <li>Presentation Direction combo box</li>
 *   <li>Collate-Sheets check-box</li>
 *   <!--li>{@link }</li-->
 * </ul>
 *
 * @see PresentationDirectionEnum
 *
 ***************************************************************************
 */
public class PrintLayoutPanel extends JPanel
    implements PrintPrefsUI, UiGlobals
{
    private static final TreeSet<Integer> PAGES_PER_SHEET_SET =
        new TreeSet<>(Arrays.asList(1, 2, 3, 4, 6, 9));
    private final JComboBox<Integer> mPagesPerSheet = new JComboBox<>();

    /** Panel for selecting "presentation layout direction". */
    private final ItemSelectComboPanel<PresentationDirectionEnum>
        mLayoutDirection = new ItemSelectComboPanel<>(
            "Layout Direction", PresentationDirectionEnum.values());
    private final JCheckBox mIsCollated = new JCheckBox("Collate Sheets");

    /**
     * Default constructor for class PrintLayoutPanel
     *
     *
     ***********************************************************************
     */
    public PrintLayoutPanel()
    {
        setBorder(BorderFactory.createTitledBorder(""));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        add(new LabeledHorizComponents("Pages per Sheet:", mPagesPerSheet));

        add(new JSeparator());
        //add(new LabeledHorizComponents("Layout Direction:", mLayoutDirection));
        add(mLayoutDirection);

        add(new JSeparator());
        add(mIsCollated);

        mIsCollated.setAlignmentX(javax.swing.SwingConstants.LEFT);

        for (Integer i : PAGES_PER_SHEET_SET)
        {
            mPagesPerSheet.addItem(i);
        }
        mPagesPerSheet.setEditable(false);

        setDefaults();

    } /* PrintLayoutPanel */

    /**
     * Sets all selections to compile-time default values.
     *
     ***********************************************************************
     */
    private void setDefaults()
    {
        setPagesPerSheet(1);
        setLayoutDirection(PresentationDirectionEnum.DEFAULT);
        setIsCollated(true);
    } /* setDefaults */

    /**
     * Obtains the number of pages to be printed per sheet.
     *
     * @return Number of pages to print per sheet.
     ***********************************************************************
     */
    public int getPagesPerSheet()
    {
        return (Integer)mPagesPerSheet.getSelectedItem();
    } /* getPagesPerSheet */

    /**
     * Sets the number of pages to be printed per sheet.
     * When given value is not allowed, the closest greater value is selected.
     *
     * @param val Integer number of pages to select.
     *
     ***********************************************************************
     */
    public void setPagesPerSheet(int val)
    {
        int useVal = 0;
        int lastVal = 1;

        for (Integer thisVal : PAGES_PER_SHEET_SET)
        {
            if (val <= thisVal)
            {
                useVal = thisVal;
                break;
            }
            lastVal = thisVal;
        }
        if (0 == useVal)
        {
            useVal = lastVal;
        }
        mPagesPerSheet.setSelectedItem(useVal);
    } /* getPagesPerSheet */

    /**
     * Gets the selected layout-direction.
     *
     * @return The {@link PresentationDirectionEnum} for the selected paper,
     *      null when none is selected.
     *
     ***********************************************************************
     */
    public PresentationDirectionEnum getLayoutDirection()
    {
        return mLayoutDirection.getValue();

    } /* getLayoutDirection */

    /**
     * Sets the selected layout-direction.
     *
     * @param selection The {@link PresentationDirectionEnum} to set as
     *      the current selection, null when none is selected.
     *
     ***********************************************************************
     */
    public void setLayoutDirection(PresentationDirectionEnum selection)
    {
        mLayoutDirection.setValue(selection);

    } /* getLayoutDirection */

    /**
     * Determines if "collated" is selected.
     *
     * @return True if "collated" is selected, false otherwise.
     *
     ***********************************************************************
     */
    public boolean isCollated()
    {
        return mIsCollated.isSelected();
    }

    /**
     * Sets the is-collated parameter.
     *
     * @param val Set true for "collated" printing, false for "not-collated".
     *
     ***********************************************************************
     */
    public void setIsCollated(boolean val)
    {
        mIsCollated.setSelected(val);
    }

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public void updateFrom(PrintPrefsMgr mgr)
    {
        Integer intVal = mgr.getPagesPerSheet();
        if (null != intVal)
        {
            setPagesPerSheet(intVal);
        }
        setLayoutDirection(mgr.getPresentationDirection());
        Boolean isSet = mgr.isCollateSheets();
        if (null != isSet)
        {
            setIsCollated(isSet);
        }
    } /* updateFrom */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public void updateInto(PrintPrefsMgr mgr)
    {
        mgr.setPagesPerSheet(getPagesPerSheet());
        mgr.setPresentationDirection(getLayoutDirection());
        mgr.setCollateSheets(isCollated());

    } /* updateInto */
}
