/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250331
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
package flb.doc.text;

//import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

/**
 * Container for a section of a rendered plain-text table row.
 * <br/>Helper class for {@link TableFormatter}.
 * <p>
 *
 * Table rows are divided into sections that fit within the max-width
 * allocated for the table within the rendered document.  This is a
 * container for such a section of a row.
 *
 * </p>
 ***************************************************************************
 */
public class RowSection
{
    /** Lines of text for this section of the row. */
    private final List<String> mLines = new LinkedList<>();
    private final char mColDelimChar;
    private final Character mSectBeginChar;
    private final Character mSectEndChar;
    private boolean mIsFinished = false;

    /* *
     * Default constructor for class RowSection
     *
     * Creates an empty section.
     *
     ***********************************************************************
     * /
    public RowSection()
    {
        // nothing needed here
    } /* RowSection */

    /**
     * Full value constructor for class RowSection
     *
     * Creates an empty section.
     *
     * @param colDelimChar Character to use between columns.
     * @param sectBeginChar Character to start each line with.
     *      Use null for none.
     * @param sectEndChar Character to end each line with.
     *      Use null for none.
     *
     ***********************************************************************
     */
    public RowSection(
        char colDelimChar, Character sectBeginChar, Character sectEndChar)
    {
        mColDelimChar = colDelimChar;
        mSectBeginChar = sectBeginChar;
        mSectEndChar = sectEndChar;
    } /* RowSection */

    /**
     * Prefixes the line with the section-begin-char and adds it to
     * the current list of lines.
     *
     * @param line String to add as an additional row-line in this section.
     * @throws RuntimeException When {@link #setFinished} has previously
     *      been called.
     *
     ***********************************************************************
     */
    public void addLine(String line)
    {
        assertNotFinished("add line");
        if (null != mSectBeginChar)
        {
            mLines.add(mSectBeginChar + line);
        }
        else
        {
            mLines.add(line);
        }
    } /* addLine */

    /**
     * Prefixes the given lines with the column-delim-char and appends them to
     * the current list of lines.
     *
     * @param colLines List of strings to add as an additional column.
     * @throws RuntimeException When {@link #setFinished} has previously
     *      been called.
     *
     ***********************************************************************
     */
    public void addColumn(List<String> colLines)
    {
        assertNotFinished("add column");
        if (mLines.isEmpty())
        {
            for (String thisColLine : colLines)
            {
                if (null != mSectBeginChar)
                {
                    mLines.add(mSectBeginChar + thisColLine);
                }
                else
                {
                    mLines.add(thisColLine);
                }
            }
        }
        else if (colLines.size() != mLines.size())
        {
            /*
            System.out.println(
                " rowH=" + Integer.toString(mLines.size())
                + ", colH=" + Integer.toString(colLines.size()));
            //*/
            throw new RuntimeException(
                "Row height mismatch when adding column content.");
        }
        else
        {
            ListIterator<String> itt = mLines.listIterator();
            for (String thisColLine : colLines)
            {
                String rowLine = itt.next();
                itt.set(rowLine + mColDelimChar + thisColLine);
            }
        }
    } /* addColumn */

    /**
     * Appends the section-end-char to each line in this section and changes
     * the {@link #isFinished} state to true thus preventing further
     * modifications.
     ***********************************************************************
     */
    public void setFinished()
    {
        if (!mIsFinished)
        {
            mIsFinished = true;
            if (null != mSectEndChar)
            {
                ListIterator<String> itt = mLines.listIterator();
                while (itt.hasNext())
                {
                    String rowLine = itt.next();
                    itt.set(rowLine + mSectEndChar);
                }
            }
        }
    }

    /**
     * Determines if this section can still be modified.
     *
     * @return True if this section can still be modified, false if not.
     *
     ***********************************************************************
     */
    public boolean isFinished()
    {
        return mIsFinished;
    }

    /**
     * Obtains the number of lines that this section contains.
     *
     * @return The number of lines that this section contains.
     *
     ***********************************************************************
     */
    public int getHeight()
    {
        return mLines.size();
    }

    /**
     * Obtains the lines currently held by this section.
     *
     * @return The lines currently held by this section.
     *
     ***********************************************************************
     */
    public List<String> getLines()
    {
        return mLines;
    }

    /**
     * Checks the {@link #isFinished} state and throws a RuntimeException
     * then true.
     *
     * @param callId Identity of the method called to modify this section.
     *
     ***********************************************************************
     */
    private void assertNotFinished(String callId)
    {
        if (mIsFinished)
        {
            throw new RuntimeException(
                "Attempt to " + callId + " to finished row-section");
        }
    }
}
