/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260614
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

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSeparator;

//import flb.gui.ItemSelectComboPanel;
import flb.gui.LabeledHorizComponents;
import flb.gui.UiGlobals;

/**
 * GUI panel containing controls for selection of print page orientation.
 *
 * This provides print-control choices that one might also want to store as
 * document preferences.  The panel provides user control for selecting the
 * {@link PageOrientationEnum} print attribute.
 *
 ***************************************************************************
 */
public class PageOrientationPanel extends JPanel
    implements PrintPrefsUI, UiGlobals
{
    private JCheckBox mIsReversed = new JCheckBox("Reversed");
    private JRadioButton mPortraitButton = new JRadioButton("Portrait");
    private JRadioButton mLandscapeButton = new JRadioButton("Landscape");
    private final ButtonGroup mButtonGroup = new ButtonGroup();
    private boolean mIsPortrait = true;

    /**
     * Default constructor for class PageOrientationPanel
     *
     * Creates a panel with default selections.
     *
     ***********************************************************************
     */
    public PageOrientationPanel()
    {
        setBorder(BorderFactory.createTitledBorder("Orientation"));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        this.add(
            new LabeledHorizComponents(
                null, mPortraitButton, mLandscapeButton));
        this.add(mIsReversed);

        mIsReversed.setAlignmentX(javax.swing.SwingConstants.LEFT);

        mButtonGroup.add(mPortraitButton);
        mButtonGroup.add(mLandscapeButton);

        mPortraitButton.addActionListener(
            new ActionListener()
            {
                public void actionPerformed(ActionEvent e)
                {
                    mIsPortrait = true;
                }
            });

        mLandscapeButton.addActionListener(
            new ActionListener()
            {
                public void actionPerformed(ActionEvent e)
                {
                    mIsPortrait = false;
                }
            });
        mIsReversed.setToolTipText(
            "Causes printer to reverse the imaging direction");

        setDefaults();

    } /* PageOrientationPanel */

    /**
     * Gets the selected orientation.
     *
     * @return {@link PageOrientationEnum} representing the current selections
     *
     ***********************************************************************
     */
    public PageOrientationEnum getOrientation()
    {
        return (isReversedSelected()
                ? (mIsPortrait
                   ? PageOrientationEnum.ReversePortrait
                   : PageOrientationEnum.ReverseLandscape)
                : (mIsPortrait
                   ? PageOrientationEnum.Portrait
                   : PageOrientationEnum.Landscape)
                );
    }

    /**
     * Determines if portrait is selected.
     *
     * @return True if portrait is selected, false if landscape.
     *
     ***********************************************************************
     */
    public boolean isPortraitSelected()
    {
        return mIsPortrait;
    }

    /**
     * Determines if "reversed" is selected.
     *
     * @return True if "reversed" is selected, false otherwise.
     *
     ***********************************************************************
     */
    public boolean isReversedSelected()
    {
        return mIsReversed.isSelected();
    }

    /**
     * Sets all selections to default values.
     *
     ***********************************************************************
     */
    public void setDefaults()
    {
        setOrientation(PageOrientationEnum.Portrait);

    } /* setDefaults */

    /**
     * Sets enumerated orientation value.
     *
     * @param val {@link PageOrientationEnum} value to set as the current
     *      selection.
     *
     ***********************************************************************
     */
    public void setOrientation(PageOrientationEnum val)
    {
        switch (val)
        {
        case null:
            // ignore
            break;
        case PageOrientationEnum.ReversePortrait:
            setPortraitSelected(true);
            setReversed(true);
            break;
        case PageOrientationEnum.ReverseLandscape:
            setPortraitSelected(false);
            setReversed(true);
            break;
        case  PageOrientationEnum.Portrait:
            setPortraitSelected(true);
            setReversed(false);
            break;
        case PageOrientationEnum.Landscape:
            setPortraitSelected(false);
            setReversed(false);
            break;
        default:
            throw new RuntimeException("Unknown page orientation: " + val);
        }
    }

    /**
     * Sets base orientation to portrait or not.
     *
     * @param isSelected Set true to choose portrait, false for labndscape.
     *
     ***********************************************************************
     */
    public void setPortraitSelected(boolean isSelected)
    {
        if (isSelected)
        {
            mPortraitButton.setSelected(true);
        }
        else
        {
            mLandscapeButton.setSelected(true);
        }
        mIsPortrait = isSelected;
    }

    /**
     * Sets the is-reversed parameter.
     *
     * @param isSelected Set true for "reversed" printing, false for "normal".
     *
     ***********************************************************************
     */
    public void setReversed(boolean isSelected)
    {
        mIsReversed.setSelected(isSelected);
    }

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public void updateFrom(PrintPrefsMgr mgr)
    {
        setOrientation(mgr.getOrientation());

    } /* updateFrom */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public void updateInto(PrintPrefsMgr mgr)
    {
        mgr.setOrientation(getOrientation());

    } /* updateInto */
}
