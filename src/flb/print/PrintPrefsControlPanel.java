/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260615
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

import java.util.Collection;

//import javax.swing.BorderFactory;
//import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

/**
 * GUI panel containing controls for print preferences selection.
 *
 * This provides print-control choices that one might also want to store as
 * document preferences.  The panel layout, top to bottom, is as follows:
 *
 * <ul>
 *   <li>{@link PrintPaperControlPanel}</li>
 *   <li>{@link PrintMediaAndQualityPanel}</li>
 *   <li>{@link PrintLayoutPanel}</li>
 *   <!--li>{@link PaperHandlingPanel}</li-->
 *   <!--li>{@link }</li-->
 * </ul>
 *
 ***************************************************************************
 */
public class PrintPrefsControlPanel extends JPanel
    implements PrintPrefsUI
{
    private final PrintPaperControlPanel mPaperControlPanel =
        new PrintPaperControlPanel();
    private final PrintMediaAndQualityPanel mMediaQualityControlPanel =
        new PrintMediaAndQualityPanel();
    private final PrintLayoutPanel mLayoutPanel = new PrintLayoutPanel();
    //private final PaperHandlingPanel mPaperHandling = new PaperHandlingPanel();

    /**
     * Default constructor for class PrintPrefsControlPanel
     *
     *
     ***********************************************************************
     */
    public PrintPrefsControlPanel()
    {
        //this.setBorder(BorderFactory.createTitledBorder(""));
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        this.add(mPaperControlPanel);
        this.add(mMediaQualityControlPanel);
        this.add(mLayoutPanel);

    } /* PrintPrefsControlPanel */

    /**
     * Determines if the selected is portrait.
     *
     * @return True if Portrait orientation is selected, false if Landscape.
     *
     ***********************************************************************
     */
    public boolean isPortraitSelected()
    {
        return mPaperControlPanel.isPortraitSelected();
    } /* isPortraitSelected */

    /**
     * Gets the selected paper size.
     *
     * @return {@link PaperSizeEnum} identifying the selected paper size;
     *      null when none selected (after informing user selection is needed).
     *
     ***********************************************************************
     */
    public PaperSizeEnum getPaperSelection()
    {
        return mPaperControlPanel.getPaperSelection();
    } /* getPaperSelection */

    /**
     * Obtains the number of pages to be printed per sheet.
     *
     * @return Number of pages to print per sheet.
     ***********************************************************************
     */
    public int getPagesPerSheet()
    {
        return mLayoutPanel.getPagesPerSheet();
    } /* getPagesPerSheet */

    /**
     * Obtains the selected layout-direction for use when multiple
     * pages per sheet are being printed.
     *
     * @return The selected {@link PresentationDirectionEnum} selected;
     *      null when none is selected.
     *
     ***********************************************************************
     */
    public PresentationDirectionEnum getLayoutDirection()
    {
        return mLayoutPanel.getLayoutDirection();
    } /* getLayoutDirection */
 
    /**
     * Sets the list of paper sizes to be presented to the user by
     * calling {@link PrintPaperControlPanel#populatePaperSizes}.
     *
     * @param supportedPaper {@link Collection} of {@link PaperSizeEnum}
     *      members representing the supported sizes; may be null.
     *
     ***********************************************************************
     */
    public void populatePaperSizes(Collection<PaperSizeEnum> supportedPaper)
    {
        mPaperControlPanel.populatePaperSizes(supportedPaper);

    } /* populatePaperSizes */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public void updateFrom(PrintPrefsMgr mgr)
    {
        mPaperControlPanel.updateFrom(mgr);
        mMediaQualityControlPanel.updateFrom(mgr);
        mLayoutPanel.updateFrom(mgr);

    } /* updateFrom */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public void updateInto(PrintPrefsMgr mgr)
    {
        mPaperControlPanel.updateInto(mgr);
        mMediaQualityControlPanel.updateInto(mgr);
        mLayoutPanel.updateInto(mgr);

    } /* updateInto */
}
