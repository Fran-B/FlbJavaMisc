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

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JSeparator;

import flb.gui.ItemSelectComboPanel;
import flb.gui.UiGlobals;

/**
 * GUI panel containing controls for selection of print-media, quality, etc.
 *
 * This provides print-control choices that one might also want to store as
 * document preferences.  The panel layout, top to bottom, is as follows:
 *
 * <ul>
 *   <li>Paper Tray combo box</li>
 *   <li>Print Quality combo box</li>
 *   <li>Print in Color check-box</li>
 *   <!--li>{@link }</li-->
 * </ul>
 *
 * @see PaperSourceEnum
 * @see PrintQualityEnum
 *
 ***************************************************************************
 */
public class PrintMediaAndQualityPanel extends JPanel
    implements PrintPrefsUI, UiGlobals
{
    private final ItemSelectComboPanel<PaperSourceEnum> mFeedSelectCombo =
        new ItemSelectComboPanel<>(
            "Feed From Tray", PaperSourceEnum.values());
    //private final ItemSelectComboPanel<?> mMediaTypeCombo = new ItemSelectComboPanel<>("Media Type", ?.values());
    private final ItemSelectComboPanel<PrintQualityEnum> mQualityCombo =
        new ItemSelectComboPanel<>(
            "Print Quality", PrintQualityEnum.values());
    private final JCheckBox mIsColor = new JCheckBox("Print in Color");

    /**
     * Default constructor for class PrintMediaAndQualityPanel
     *
     * Creates a panel with default selections.
     *
     ***********************************************************************
     */
    public PrintMediaAndQualityPanel()
    {
        setBorder(BorderFactory.createTitledBorder(""));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        this.add(mFeedSelectCombo);
        this.add(new JSeparator());
        //this.add(mMediaTypeCombo);
        //this.add(new JSeparator());
        this.add(mQualityCombo);
        this.add(new JSeparator());
        this.add(mIsColor);

        mIsColor.setAlignmentX(javax.swing.SwingConstants.LEFT);

        setDefaults();

    } /* PrintMediaAndQualityPanel */

    /**
     * Gets the current "paper source" selection.
     *
     * @return {@link PaperSourceEnum} identifying the current selection.
     *
     ***********************************************************************
     */
    public PaperSourceEnum getPaperSource()
    {
        return mFeedSelectCombo.getValue();
    } /* getPaperSource */

    /**
     * Gets the current "print quality" selection.
     *
     * @return {@link PrintQualityEnum} identifying the current selection.
     *
     ***********************************************************************
     */
    public PrintQualityEnum getPrintQuality()
    {
        return mQualityCombo.getValue();
    } /* getPrintQuality */

    /**
     * Determines if color should be used for printing.
     *
     * @return True if color should be used for printing, false otherwise.
     *
     ***********************************************************************
     */
    private boolean isPrintInColor()
    {
        return mIsColor.isSelected();
    }

    /**
     * Sets all selections to default values.
     *
     ***********************************************************************
     */
    public void setDefaults()
    {
        setPaperSource(PaperSourceEnum.DEFAULT);
        //setMediaType(MediaTypeEnum.);
        setPrintQuality(PrintQualityEnum.NORMAL);
        setPrintInColor(false);
    } /* setDefaults */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public void updateFrom(PrintPrefsMgr mgr)
    {
        setPaperSource(mgr.getPaperSource());
        //setMediaType(mgr.getMediaType());
        setPrintQuality(mgr.getPrintQuality());
        Boolean isSet = mgr.isUseColor();
        if (null != isSet)
        {
            setPrintInColor(isSet);
        }
    } /* updateFrom */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public void updateInto(PrintPrefsMgr mgr)
    {
        mgr.setPaperSource(getPaperSource());
        //mgr.setMediaType(getMediaType());
        mgr.setPrintQuality(getPrintQuality());
        mgr.setUseColor(isPrintInColor());

    } /* updateInto */

    /**
     * Sets the current "print in color" selection.
     *
     * @param val Set true to use color, false for monochrome.
     *
     ***********************************************************************
     */
    public void setPrintInColor(boolean val)
    {
        mIsColor.setSelected(val);
    } /* setPrintInColor */

    /**
     * Sets the current "paper source" selection.
     *
     * @param val {@link PaperSourceEnum} identifying the new selection.
     *
     ***********************************************************************
     */
    public void setPaperSource(PaperSourceEnum val)
    {
        if (null != val)
        {
            mFeedSelectCombo.setValue(val);
        }
    } /* setPaperSource */

    /**
     * Sets the current "print quality" selection.
     *
     * @param val {@link PrintQualityEnum} identifying the new selection.
     *
     ***********************************************************************
     */
    public void setPrintQuality(PrintQualityEnum val)
    {
        if (null != val)
        {
            mQualityCombo.setValue(val);
        }
    } /* setPrintQuality */
}
