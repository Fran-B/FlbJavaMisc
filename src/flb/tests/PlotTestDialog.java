/**
 *
 * Copyright (C) 2024 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20240224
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
package flb.tests;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Point;

import javax.swing.JDialog;
import javax.swing.JFrame;

/**
 * Dialog for testing PlotPanel.
 *
 *
 ***************************************************************************
 */
public class PlotTestDialog extends JDialog
{
    private final PlotTestPanel mPlotPanel = new PlotTestPanel();

    /**
     * Constructor for class PlotTestDialog
     *
     * @param owner JFrame to set as owner of this dialog.
     * @param modal Set true to make the dialog modal.
     *
     ***********************************************************************
     */
    public PlotTestDialog(JFrame owner, boolean modal)
    {
        super(owner, modal);
        this.getContentPane().add(mPlotPanel);

    } /* PlotTestDialog */

    /**
     * Sets the plot action and shows the dialog.
     *
     * @param action PlotTestAction to take.
     * @param color Color to use when painting.
     * @param pos Point identifying the upper left cornet of object to paint.
     * @param dim Dimension for the shape to be painted.
     *
     ***********************************************************************
     */
    public void show(
        PlotTestActionEnum action, Color color, Point pos, Dimension dim)
    {
        mPlotPanel.setAction(action, color, pos, dim);
        this.validate();
        this.setVisible(true);
        Dimension thisSize = this.getSize();
        System.out.println(
            "Dialog size: "
            + Double.toString(thisSize.getWidth())
            + ", "
            + Double.toString(thisSize.getHeight())
                           );
        thisSize = mPlotPanel.getPreferredSize();
        System.out.println(
            "Panel Psize: "
            + Double.toString(thisSize.getWidth())
            + ", "
            + Double.toString(thisSize.getHeight())
                           );

    } /* setAction */
}
