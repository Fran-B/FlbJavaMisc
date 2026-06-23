/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251112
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

import java.awt.Component;

import javax.swing.border.Border;
//import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Table-header cell-renderer that implements a cell border.
 *
 ***************************************************************************
 */
public class TableHeaderCellRendererBordered extends DefaultTableCellRenderer
{
    /** Default width of the cell border is {@value} */
    public static final int DEFAULT_BORDER_WIDTH = 2;
    /*
    private static Border mBorder =
        //new EmptyBorder(0, 0, 0, 0);
        //new EmptyBorder(1, 1, 1, 1);
        new LineBorder(java.awt.Color.BLACK, 2, false);
        //LineBorder.createBlackLineBorder();
    */
    private final Border mBorder;
    
    /**
     * Default constructor for class TableHeaderCellRendererBordered.
     *
     * Creates renderer with {@link #DEFAULT_BORDER_WIDTH}.
     *
     ***********************************************************************
     */
    public TableHeaderCellRendererBordered()
    {
        this(DEFAULT_BORDER_WIDTH);
    } /* TableHeaderCellRendererBordered */

    /**
     * Constructor for class TableHeaderCellRendererBordered.
     *
     * Creates renderer with given border width.
     *
     * @param borderWidth Width of border to provide.
     *
     ***********************************************************************
     */
    public TableHeaderCellRendererBordered(int borderWidth)
    {
        super();
        mBorder = new LineBorder(java.awt.Color.BLACK, borderWidth, false);
    } /* TableHeaderCellRendererBordered */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public Component getTableCellRendererComponent(
        JTable table,
        Object value,
        boolean isSelected,
        boolean hasFocus,
        int row,
        int column)
    {
        Component result =
            super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);
        setBorder(mBorder);
        return result;

    } /* getTableCellRendererComponent */
}
