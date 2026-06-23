/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251111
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
import java.awt.Dimension;

import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.TableCellRenderer;
import javax.swing.UIManager;

import flb.util.BinarySearchMinimum;
import flb.util.IntComparison;

/**
 * Table-cell-renderer that implements word-wrapping.
 *
 * 
 *
 ***************************************************************************
 */
public class TableCellRendererWordWrap
    extends JTextArea implements TableCellRenderer
{
    private static Border mNoFocusBorder =
        //new EmptyBorder(0, 0, 0, 0);
        //new EmptyBorder(1, 1, 1, 1);
        //new LineBorder(java.awt.Color.BLACK, 1, false);
        LineBorder.createBlackLineBorder();
    private final boolean mApplyBorder;

    /**
     * Default constructor for class TableCellRendererWordWrap creates
     * renderer with a border.
     *
     ***********************************************************************
     */
    public TableCellRendererWordWrap()
    {
        this(true);
    } /* TableCellRendererWordWrap */

    /**
     * Constructor for class TableCellRendererWordWrap creates
     * renderer with optional border.
     *
     * @param addBorder Set true to place a border around the cell, false to
     *      omit the border.
     *
     ***********************************************************************
     */
    public TableCellRendererWordWrap(boolean addBorder)
    {
        super();
        mApplyBorder = addBorder;

        setLineWrap(true);
        setWrapStyleWord(true);
    } /* TableCellRendererWordWrap */

    /*
     * Override the following to improve performance.  They are not needed.
     */
    @Override
    public void validate(){}
    @Override
    public void invalidate(){}
    @Override
    public void revalidate(){}
    @Override
    public void repaint(){}
    @Override
    public void repaint(long tm, int x, int y, int width, int height){}
    @Override
    public void repaint(java.awt.Rectangle r){}
    //*/
    /*
    @Override
    public void firePropertyChange(
        String propertyName, boolean oldValue, boolean newValue)
        { needed; }
    @Override
    public void firePropertyChange(
        String propertyName, Object oldValue, Object newValue)
        { needed; }
    //*/
    @Override
    public boolean isOpaque(){return true;}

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
        // Set background and foreground colors based on selection
        if (isSelected)
        {
            setBackground(table.getSelectionBackground());
            setForeground(table.getSelectionForeground());
        }
        else
        {
            setBackground(table.getBackground());
            setForeground(table.getForeground());
            setBorder(
                UIManager.getBorder("Table.focusCellHighlightBorder"));
        }
        Border b = null;
        if (hasFocus)
        {
            if (isSelected)
            {
                b = UIManager.getBorder("Table.focusSelectedCellHighlightBorder");
            }
            if (b == null)
            {
                b = UIManager.getBorder("Table.focusCellHighlightBorder");
            }
        }
        else if (mApplyBorder)
        {
            b = mNoFocusBorder;
        }
        setBorder(b);

        final int colWidth =
            table.getColumnModel().getColumn(column).getWidth();

        /* --- Debug info ---
        setText((value != null) ? value.toString() : "");

        // Calculate preferred height to accommodate wrapped text
        int origPrefHeight = this.getPreferredHeight();

        setSize(colWidth, origPrefHeight);
 
        System.out.println(
            "TCR(" + Integer.toString(row)
            + ", " + Integer.toString(column)
            + ") ph=" + Integer.toString(origPrefHeight)
            + ", rh=" + Integer.toString(table.getRowHeight(row))
            + ", nph=" + Integer.toString(getPreferredSize().height)
            );
        // --- end debug --- */

        int prefHeight = this.getPreferredHeight(value, colWidth);

        if (table.getRowHeight(row) < prefHeight)
        {
            table.setRowHeight(row, prefHeight);
        }//*/
        return this;

    } /* getTableCellRendererComponent */

    /**
     * Method for obtaining the minimum width required to render the current
     * content without exceeding the "minimum height" required to contain
     * said content using maximum width.
     *
     * This accounts for multi-line value content as well as content
     * that overflows the "maximum width".
     *
     * @return The width needed to represent the curent content at minimum
     *      height.   Zero when cell is empty.
     *
     ***********************************************************************
     */
    public int getMinHeightRequiredWidth()
    {
        return getMinHeightRequiredWidth(this.getText());
    } /* getMinHeightRequiredWidth */

    /**
     * Method for obtaining the minimum width required to render a given
     * value without exceeding the "minimum height" required to contain a
     * given value using maximum width.
     *
     * This accounts for multi-line value content as well as content
     * that overflows the "maximum width".
     *
     * @param value Object whose string value to use to base the needed
     *      width upon.
     *
     * @return The width needed to represent the value with minimum
     *      height.
     *
     ***********************************************************************
     */
    public static int getMinHeightRequiredWidth(Object value)
    {
        TableCellRendererWordWrap cr = new TableCellRendererWordWrap();
        int maxWidth = cr.getMaximumSize().width;
        final int minHeight = cr.getPreferredHeight(value, maxWidth);
        /*
        System.out.printf(
            "    TCRWW.getMHRW(%s): mH=%d, txt='%s'\n",
            value.toString(), minHeight, cr.getText());
        //*/
        IntComparison rangeComp =
            (t)->Integer.compare(minHeight, getRequiredHeight(value, t));
            //new RangeCompDbg(value + "", minHeight);
        BinarySearchMinimum binSearch = new BinarySearchMinimum(rangeComp);

        // Try to reduce starting max
        int bigEnough = 10240; // 10k should be big enough compared to 2^31
        if (0 == rangeComp.compareTo(bigEnough))
        {
            binSearch.setStartMaximum(bigEnough);
        }
        binSearch.setStartMinimum(0);

        return binSearch.findMinimum();
        
    } /* getMinHeightRequiredWidth */

    /**
     * Determines the currently preferred height.
     *
     * @return The currently preferred height of this {@link JTextArea}.
     *
     ***********************************************************************
     */
    public int getPreferredHeight()
    {
        return getPreferredSize().height;
    } /* getPreferredHeight */

    /**
     * Sets the text value and size of this instance to determine the height
     * required to display the given value.
     *
     * @param value Object whose string value to use to base the needed
     *      height upon.
     *
     * @param width Width of the area to base the needed height upon.
     *
     * @return The height needed to represent the value within the given
     *      width.
     *
     ***********************************************************************
     */
    public int getPreferredHeight(Object value, int width)
    {
        // setSize() changes preferred height for this cell; based on content
        this.setValue(value);
        this.setSize(width, this.getPreferredHeight());
        return this.getPreferredHeight();
    }

    /**
     * Method for obtaining the height required to render a value in a
     * column of given width.
     *
     * @param value Object whose string value to use to base the needed
     *      height upon.
     *
     * @param width Width of the cell to base the needed height upon.
     *
     * @return The height needed to represent the value within the given
     *      width.
     *
     ***********************************************************************
     */
    public static int getRequiredHeight(Object value, int width)
    {
        TableCellRendererWordWrap cr = new TableCellRendererWordWrap();
        return cr.getPreferredHeight(value, width);
    }

    /**
     * Method for safely setting the text value.
     *
     * @param value Object to obtain value from; may be null.
     *
     ***********************************************************************
     */
    protected void setValue(Object value)
    {
        setText((value != null) ? value.toString() : "");
    } /* setValue */

    /* *** Debug only ***
    private static class RangeCompDbg implements IntComparison
    {
        private final String mCellText;
        private final String mRepText;
        private final int mTgtHeight;
        
        public RangeCompDbg(String cellText, int tgtHeight)
        {
            mCellText = cellText;
            mRepText = mCellText.replaceAll("\n", "\\n");
            mTgtHeight = tgtHeight;
            System.out.printf("  tcrww.cmp('%s'->'%s)", mCellText, mRepText);
        }
        public int compareTo(int val)
        {
            int reqH = getRequiredHeight(mCellText, val);
            int result = Integer.compare(mTgtHeight, reqH);
            System.out.printf(
                "   tcrww.cmp('%s', %d): (%d<-%d) => %d\n",
                mRepText, mTgtHeight, reqH, val, result
                );
            return result;
        }
    }
    // *** end Debug only *** */

    /*
     ***********************************************************************
     * The following static methods were added when figuring out how to
     * make things work as desired.  Both "get" and "append" methods exist
     * to provide callers with usage options.
     ***********************************************************************
     *  removed because no longer needed /
    public static String getRequiredWidthsTestInfo()
    {
        StringBuilder buff = new StringBuilder();
        appendRequiredWidthsTestInfo(buff);
        return buff.toString();
    }
    public static void appendRequiredWidthsTestInfo(StringBuilder buff)
    {
        TableCellRendererWordWrap cr = new TableCellRendererWordWrap();
        int prefH = cr.getSize().height;

        for (int i = 0; i < 2; ++i)
        {
            appendSizes("Empty cell:", cr, buff);
            cr.setValue(".");
            appendSizes("Sgl dot:", cr, buff);
            cr.setValue("M");
            appendSizes("Sgl char:", cr, buff);
            cr.setValue("AB");
            appendSizes("Dbl char:", cr, buff);
            cr.setValue("A\nB");
            appendSizes("Dbl line:", cr, buff);

            buff.append("-- going wide --\n");
            cr.setValue("");
            cr.setSize(500, prefH);
        }
    }

    public static String getPrefHeightTestInfo()
    {
        StringBuilder buff = new StringBuilder();
        appendPrefHeightTestInfo(buff);
        return buff.toString();
    }

    public static void appendPrefHeightTestInfo(StringBuilder buff)
    {
        TableCellRendererWordWrap cr = new TableCellRendererWordWrap();

        appendPrefHeightInfo(cr, "", 0, buff);
        appendPrefHeightInfo(cr, "-", 0, buff);
        appendPrefHeightInfo(cr, "-", 9, buff);
        appendPrefHeightInfo(cr, "EE", 9, buff);
        appendPrefHeightInfo(cr, "EE", 15, buff);
        appendPrefHeightInfo(cr, "AA BB", 15, buff);
        appendPrefHeightInfo(cr, "AA BB", 18, buff);
        appendPrefHeightInfo(cr, "AA BB", 19, buff);
        appendPrefHeightInfo(cr, "AA BB", 20, buff);
        appendPrefHeightInfo(cr, "EE", 15, buff);
    }
    public static void appendPrefHeightInfo(
        TableCellRendererWordWrap cr,
        String val, int width, StringBuilder buff)
    {
        String lbl =
            "pf="
            + Integer.toString(cr.getPreferredHeight(val, width))
            + ":";
        appendSizes(lbl, cr, buff);
    }

    public static String getSizingTestInfo()
    {
        StringBuilder buff = new StringBuilder();
        appendSizingTestInfo(buff);
        return buff.toString();
    }

    public static void appendSizingTestInfo(StringBuilder buff)
    {
        JTextArea ta = new JTextArea();
        //
        // With size=(0,0), height: nsz=psz=16
        // Without LineWrap and WordWrap width nsz=psz=
        //    '':   1
        //    '-':  9
        //    'EE': 15
        //
        // Adding the "wraps" expanded them width to 101 and got stick there,
        // even when string was too long to fit.
        //
        // Changing size to (33,16) causes the psz-width=33 but height tracks
        // that required by the text content.
        //
        // Then changing size to (33,35) shows that psz-height tracks the
        // minimum needed to contain the given text.
        //
        //
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);

        appendSizes(ta, buff);
        for (int i = 0; i < 2; ++i)
        {
            ta.setText("-"); appendSizes(ta, buff);
            ta.setText("EE"); appendSizes(ta, buff);
            ta.setText("AA BB CC DD EE"); appendSizes(ta, buff);
            ta.setText("AA BB CC DD EE FF GG HH II JJ KK LL MM NN OO PP QQ");
            appendSizes(ta, buff);
            if (i < 1)
            {
                buff.append("size=33,16\n");
            }
            ta.setSize(33, 16);
            ta.setText("EE"); appendSizes(ta, buff);
        }
        ta.setText("-"); appendSizes(ta, buff);
        ta.setSize(33, 35);
        ta.setText("EE"); appendSizes(ta, buff);
        ta.setText("AA BB"); appendSizes(ta, buff);
        ta.setText("EE"); appendSizes(ta, buff);
    }
    public static void appendSizes(JTextArea ta, StringBuilder buff)
    {
        appendSizes(null, ta, buff);
    }
    public static void appendSizes(
        String label, JTextArea ta, StringBuilder buff)
    {
        if ((null == label) || label.isEmpty())
        {
            buff.append("ta content: '");
        }
        else
        {
            buff.append(label);
            buff.append("\n  content: '");
        }
        buff.append(ta.getText());
        buff.append("'\n    csz=");
        buff.append(ta.getSize().toString());
        buff.append("\n    nsz=");
        buff.append(ta.getMinimumSize().toString());
        buff.append("\n    psz=");
        buff.append(ta.getPreferredSize().toString());
        buff.append("\n    xsz=");
        buff.append(ta.getMaximumSize().toString());
        buff.append("\n    lcnt=");
        buff.append(Integer.toString(ta.getLineCount()));
        buff.append("\n");
    }
    // **************************************************************** */
}
