/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250329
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
package flb.doc;


/**
 * Container for information regarding table cell content.
 * <p>
 *
 * This includes the "content string" and "number of columns spanned" as
 * well as the minimum number of lines in the content.  No checking of the
 * "columns spanned" value is done so implementations are free to use zero
 * and/or negative values as they see fit.  When the content string contains
 * newline characters, these are expected to be honored.  Therefore, a
 * "minimum line count" is also provided.
 *
 * </p><p>
 *
 * This implementation does not restrict the value used for the number of
 * spanned columns.  It is up to the implementation to decide what to do when
 * that value is less than one or causes a row to contain more columns than
 * defined by the header(s).
 *
 * </p>
 ***************************************************************************
 */
public class TableCellContentInfo implements Cloneable
{
    /** String of content for the cell */
    private final String mContent;
    /** Number of columns this cell spans */
    private int mColSpan;
    /** Minimum number of lines this cell must occupy */
    private final int mMinLineCount;
    /** Empty cell occupying a single column */
    public static final TableCellContentInfo BLANK_CELL =
        new TableCellContentInfo("", 1);

    /**
     * Constructor for TableCellContentInfo that spans a single column.
     *
     * @param content String containing the content for the cell.
     *
     ***********************************************************************
     */
    public TableCellContentInfo(String content)
    {
        this(content, 1);
    } /* TableCellContentInfo */

    /**
     * Full definition constructor for TableCellContentInfo.
     *
     * @param content String containing the content for the cell.
     * @param colSpan Number of columns this cell spans.
     *
     ***********************************************************************
     */
    public TableCellContentInfo(String content, int colSpan)
    {
        mColSpan = colSpan;
        mContent = content;
        String lines[] = mContent.split("\n");
        mMinLineCount = lines.length;

    } /* TableCellContentInfo */

    /**
     * Copy constructor for TableCellContentInfo.
     *
     * @param other {@link TableCellContentInfo} instance to copy from.
     *
     ***********************************************************************
     */
    public TableCellContentInfo(TableCellContentInfo other)
    {
        this(other.mContent, other.mColSpan);

    } /* TableCellContentInfo */

    /**
     * Creates a copy of this instance.
     *
     ***********************************************************************
     */
    @Override
    public TableCellContentInfo clone()
    {
        return new TableCellContentInfo(this.mContent, this.mColSpan);

    } /* clone */

     /**
      * Gets the content for the cell.
      *
      * @return The content for the cell.
      *
      ***********************************************************************
      */
     public final String getContent()
     {
         return mContent;
     }

     /**
      * Gets the minimum number of lines this cell must contain.  A cell
      * must contain more than one line only when it contains newline
      * characters.
      *
      * @return The minimum number of lines this cell must contain.
      *
      ***********************************************************************
      */
     public int getMinLineCount()
     {
         return mMinLineCount;
     }

     /**
      * Gets the number of columns this cell spans.
      *
      * @return The number of columns this cell spans.
      *
      ***********************************************************************
      */
     public int getColSpan()
     {
         return mColSpan;
     }

     /**
      * Sets the number of columns this cell spans.
      *
      * @param val The number of columns this cell spans.
      *
      ***********************************************************************
      */
     public void setColSpan(int val)
     {
         mColSpan = val;
     }

     /**
      * Checks if the column span is not greated than zero and sets it to
      * one if it is.
      *
      * This is useful to implementations that have no use for zero or
      * negative column spans and provides the ability to conditionally
      * repair any that need it.
      *
      ***********************************************************************
      */
     public void ensurePositiveColSpan()
     {
         if (0 >= mColSpan)
         {
             mColSpan = 1;
         }
     }
}
