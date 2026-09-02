/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260824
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
 ***************************************************************************
 */
package flb.util;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;


/**
 * Objects that collects lines of text while managing how said lines are
 * indented.
 *
 *
 ***************************************************************************
 */
public class StringCollector extends IndentationMgr
{
    private final LinkedList<String> mLineList = new LinkedList<>();
    private boolean mTrimBlankLines = false;

    /**
     * Default constructor for class StringCollector initializes empty
     * collection with default indentation string.
     *
     ***********************************************************************
     */
    public StringCollector()
    {
        super();
    } /* StringCollector */

    /**
     * Constructor for class StringCollector initializes empty collection
     * with a given indentation string.
     *
     * @param indentStr String to add for each indentation level.
     *
     ***********************************************************************
     */
    public StringCollector(final String indentStr)
    {
        super(indentStr);
    } /* StringCollector */

    /**
     * Constructor for class StringCollector initializes empty collection
     * with a given indentation string and initial indentation prefix.
     *
     * @param indentStr String to add for each indentation level.
     * @param initIndent String containint the initial indentation prefix.
     *
     ***********************************************************************
     */
    public StringCollector(final String indentStr, final String initIndent)
    {
        super(indentStr, initIndent);
    } /* StringCollector */

    /**
     * Appends a line to this collection with appropriate indent prefix.
     *
     * <b>Note</b> that any newlines contained within the given {@code line}
     * will be ignored. Therefore, internal newlines should be avoided to
     * ensure proper functionality.
     *
     * @param line {@link String} containing the line to add.
     *
     ***********************************************************************
     */
    public void append(String line)
    {
        if (mTrimBlankLines && line.trim().isEmpty())
        {
            mLineList.add("");
        }
        else
        {
            mLineList.add(getIndentPfx() + line);
        }
    } /* append */

    /**
     * Appends each of the given {@code lines} to this collection with
     * appropriate indent prefix.
     *
     * See details regarding {@link #append}.
     *
     * @param lines {@link Collection} of {@link String} instances
     *      representing the lines to {@link #append}.
     *
     ***********************************************************************
     */
    public void appendAll(Collection<String> lines)
    {
        for (String thisLine : lines)
        {
            append(thisLine);
        }
    } /* append */

    /**
     * Appends each of the given {@code lines} to this collection with
     * appropriate indent prefix.
     *
     * See details regarding {@link #append}.
     *
     * @param lines Array of {@link String} instances representing the lines
     *      to {@link #append}.
     *
     ***********************************************************************
     */
    public void appendAll(String... lines)
    {
        for (String thisLine : lines)
        {
            append(thisLine);
        }
    } /* append */

    /**
     * Appends each "line" in this collection, with newlines between them,
     * to a given {@link StringBuilder}.
     *
     * <b>Note</b> that a newline is not appended to the last line.
     *
     * @param dest {@link StringBuilder} to append all lines to.
     *
     ***********************************************************************
     */
    public void appendTo(StringBuilder dest)
    {
        Formatting.appendConcatenated(dest, "\n", mLineList);
    } /* appendTo */

    /**
     * Gets the list of "lines" in this collection.
     *
     * @return {@link List} of {@link String} instances representing the
     *      individual lines in this collections.
     *
     ***********************************************************************
     */
    public List<String> getCollection()
    {
        return mLineList;
    } /* getCollection */

    /**
     * Sets the configuration flag indicating if blank strings should not
     * output indentation prefixes.
     *
     * @param isEnabled Set true to avoid adding indentation for blank lines.
     *
     ***********************************************************************
     */
    public void setTrimBlanksEnabled(boolean isEnabled)
    {
        mTrimBlankLines = isEnabled;
    } /* setTrimBlanksEnabled */

    /**
     * {@inheritDoc}
     *************************************************************************
     */
    @Override
    public String toString()
    {
        StringBuilder buff = new StringBuilder();
        appendTo(buff);
        return buff.toString();
    } /* toString */

}
