/**
 *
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
 *
 ***************************************************************************
 */
package flb.print;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.util.Collection;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSeparator;

import flb.gui.LabeledHorizComponents;
import flb.gui.UiGlobals;

/**
 * GUI panel containing controls for paper selection, etc.
 *
 * This provides paper-control choices that one might also want to store as
 * document preferences.  The panel layout, top to bottom, is as follows:
 *
 * <ul>
 *   <li>Double-sided check-box.</li>
 *   <li>Paper Size combo box</li>
 *   <li>{@link PageOrientationPanel}</li>
 *   <!--li>{@link }</li-->
 * </ul>
 *
 * @see PrintSidesEnum
 * @see PaperSizeEnum
 *
 ***************************************************************************
 */
public class PrintPaperControlPanel extends JPanel
    implements PrintPrefsUI, UiGlobals
{
    private final JCheckBox mIsDoubleSided = new JCheckBox();
    private final JComboBox<PaperSizeEnum> mPaperSizeCombo = new JComboBox<>();
    private final PageOrientationPanel mOrientationPanel =
        new PageOrientationPanel();

    /**
     * Default constructor for class PrintPaperControlPanel
     *
     *
     ***********************************************************************
     */
    public PrintPaperControlPanel()
    {
        setBorder(BorderFactory.createTitledBorder(""));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        add(new LabeledHorizComponents("Double-sided", mIsDoubleSided));

        add(new JSeparator());
        add(new LabeledHorizComponents("Paper Size", mPaperSizeCombo));

        add(new JSeparator());
        add(mOrientationPanel);

        //add(new JSeparator());
        // Scaling

        mPaperSizeCombo.setEditable(false);
        mIsDoubleSided.setSelected(true);

    } /* PrintPaperControlPanel */

    /**
     * Determines if double-sided printing is selected.
     *
     * @return True if double-sided printing is selected, false otherwise.
     *
     ***********************************************************************
     */
    public boolean isDoubleSidedSelected()
    {
        return mIsDoubleSided.isSelected();
    } /* isDoubleSidedSelected */

    /**
     * Gets the selected paper size.
     *
     * @return The {@link PaperSizeEnum} for the selected paper, null when
     *      none is selected.
     *
     ***********************************************************************
     */
    public PaperSizeEnum getPaperSelection()
    {
        PaperSizeEnum result =
            (PaperSizeEnum)mPaperSizeCombo.getSelectedItem();

        return result;
    } /* getPaperSelection */

    /**
     * Determines if the selected orientation is portrait.
     *
     * @return True if Portrait orientation is selected, false if Landscape.
     *
     ***********************************************************************
     */
    public boolean isPortraitSelected()
    {
        return mOrientationPanel.isPortraitSelected();
    } /* isPortraitSelected */

    /**
     * Sets the double-sided printing choice.
     *
     * @param val Set true to select double-sided printing, false otherwise.
     *
     ***********************************************************************
     */
    public void setIsDoubleSidedSelected(boolean val)
    {
        mIsDoubleSided.setSelected(val);
    } /* setIsDoubleSidedSelected */

    private PrintSidesEnum getDoubleSided()
    {
        return (isDoubleSidedSelected()
                ? PrintSidesEnum.Duplex
                : PrintSidesEnum.OneSided);
    } /* getDoubleSided */

    private void setDoubleSided(PrintSidesEnum val)
    {
        switch (val)
        {
        case PrintSidesEnum.OneSided:
            setIsDoubleSidedSelected(false);
            break;
        case PrintSidesEnum.Duplex:
        case PrintSidesEnum.TwoSidedShortEdge:
            setIsDoubleSidedSelected(true);
            break;
        default:
            // ignore
            break;
        }
    } /* setDoubleSided */

    /**
     * Sets the selected paper size.
     *
     * @param selection The {@link PaperSizeEnum} for the selected paper,
     *      null when none is selected.
     *
     ***********************************************************************
     */
    public void setPaperSelection(PaperSizeEnum selection)
    {
        if (null != selection)
        {
            mPaperSizeCombo.setSelectedItem(selection);
        }
    } /* getPaperSelection */

    /**
     * Sets the Portrait, versus Landscape, printing orientation choice.
     *
     * @param val Set true to select Portrait printing, false for Landscape.
     *
     ***********************************************************************
     */
    public void setPortraitSelected(boolean val)
    {
        mOrientationPanel.setPortraitSelected(val);
    } /* isPortraitSelected */

    /**
     * Sets the list of paper sizes to be presented to the user.
     *
     * The first member of the given list will be used as the default paper
     * size.  When the given list is null, or empty, the full enumeration of
     * paper sizes will be used and the default will be set to LETTER.
     *
     * @param supportedPaper {@link Collection} of {@link PaperSizeEnum}
     *      members representing the supported sizes; may be null.
     *
     ***********************************************************************
     */
    public void populatePaperSizes(Collection<PaperSizeEnum> supportedPaper)
    {
        PaperSizeEnum defaultValue = null;

        mPaperSizeCombo.removeAllItems();

        if ((null == supportedPaper) || (supportedPaper.isEmpty()))
        {
            for (PaperSizeEnum thisPaper : PaperSizeEnum.values())
            {
                mPaperSizeCombo.addItem(thisPaper);
            }
            defaultValue = PaperSizeEnum.LETTER;
        }
        else
        {
            for (PaperSizeEnum thisPaper : supportedPaper)
            {
                if (null == defaultValue)
                {
                    // use first
                    defaultValue = thisPaper;
                }
                mPaperSizeCombo.addItem(thisPaper);
            }
        }
        mPaperSizeCombo.setSelectedItem(defaultValue);

    } /* populatePaperSizes */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public void updateFrom(PrintPrefsMgr mgr)
    {
        setPaperSelection(mgr.getPaperSize());
        setDoubleSided(mgr.getDoubleSided());
        mOrientationPanel.updateFrom(mgr);

    } /* updateFrom */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public void updateInto(PrintPrefsMgr mgr)
    {
        mgr.setPaperSize(getPaperSelection());
        mgr.setDoubleSided(getDoubleSided());
        mOrientationPanel.updateInto(mgr);

    } /* updateInto */
}
