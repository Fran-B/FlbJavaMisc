/**
 *
 * Copyright (C) 2024 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20240223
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
package flb.gui;

import java.awt.Graphics;
import javax.swing.JPanel;

/**
 * Panel to display a plot.
 *
 * This is an abstract class that requires the implementation of two
 * methods.  The main method to implement is the one that actually
 * "paints" the plot(s).  The other is the one to call when it is time
 * to "clear" the plot(s).
 *
 ***************************************************************************
 */
public abstract class PlotPanel extends JPanel
{
    /** Flag indicating panel needs to be cleared. */
    private boolean mIsClearNeeded = false;

    /**
     * Default constructor for class PlotPanel
     *
     *
     ***********************************************************************
     */
    public PlotPanel()
    {
        
    } /* PlotPanel */

    /**
     * Method that should be called by users/implementation before
     * modifying plot information.
     *
     * This method should never be called by the paintPlot() method.
     * It is expected to be called at the point where the
     * implementation will want the plot area cleared before painting
     * it.
     *
     * This method has been proven unnecessary when plot information is
     * only changed when the containing dialog is not visible.  However,
     * it remains for now in case it becomes useful in the future.
     *
     ***********************************************************************
     */
    public void clearPlots()
    {
        mIsClearNeeded = true;
    } /* clearPlots */

    /**
     * Method that must be implemented to clear any previously plotted
     * information from the plot area.
     *
     * Default implementation does nothing.
     *
     * @param g Graphics object to be cleared.
     *
     ***********************************************************************
     */
    protected void clearPlotArea(Graphics g)
    {
        // do nothing by default
    }

    /**
     * Method that must be implemented to actually "paint" the plot
     * information into the plot graphis space.
     *
     * This is the method that must be implemented in ordder to actually
     * paint the desried plot.
     *
     * @param g Graphics object where plots should be painted.
     *
     ***********************************************************************
     */
    protected abstract void paintPlotArea(Graphics g);

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (mIsClearNeeded){
            mIsClearNeeded = false;
            clearPlotArea(g);
        }
        paintPlotArea(g);

    } /* paintComponent */
}
