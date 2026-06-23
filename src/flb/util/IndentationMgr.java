/**
 *
 * Copyright (C) 2023 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20231231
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
package flb.util;

/**
 * Object to manage indentation levels for output.
 *
 *
 ***************************************************************************
 */
public class IndentationMgr
{
    /** Default indentation string '{@value}' */
    public static final String DEFAULT_INDENT_STR = "    ";
    private final String mIndentStr;
    private String mIndent = "";

    /**
     * Default constructor for class IndentationMgr
     *
     * Initializes manager with the default indent string.
     *
     ***********************************************************************
     */
    public IndentationMgr()
    {
        this(DEFAULT_INDENT_STR);
    } /* IndentationMgr */

    /**
     * Constructor for class IndentationMgr
     *
     * @param indentStr String to add for each indentation level.
     *
     ***********************************************************************
     */
    public IndentationMgr(final String indentStr)
    {
        this(indentStr, "");
    } /* IndentationMgr */

    /**
     * Constructor for class IndentationMgr with initial indent
     *
     * @param indentStr String to add for each indentation level.
     * @param initIndent String containint the initial indentation text.
     *
     ***********************************************************************
     */
    public IndentationMgr(final String indentStr, final String initIndent)
    {
        mIndentStr = indentStr;
        mIndent = initIndent;
    } /* IndentationMgr */

    /**
     * Gets the string to use as the current indentation prefix.
     *
     * @return String to use as the current indentation prefix.
     *
     ***********************************************************************
     */
    public final String getIndentPfx()
    {
        return mIndent;
    }

    /**
     * Pushes the current indentation level.
     *
     ***********************************************************************
     */
    public void push()
    {
        mIndent += mIndentStr;
    } /* push */

    /**
     * Pops the current indentation one level.
     *
     ***********************************************************************
     */
    public void pop()
    {
        if (!mIndent.isEmpty())
        {
            mIndent = mIndent.substring(mIndentStr.length());
        }
    } /* pop */

    /**
     * Pops the current indentation a given number of levels.
     *
     * @param count Number of levels to "pop".
     *
     ***********************************************************************
     */
    public void popLevels(int count)
    {
        for (int i = 0; (i < count) && (!mIndent.isEmpty()); ++i)
        {
            pop();
        }
    } /* popLevels */

    /**
     * Pops all intentation currently pushed.
     *
     ***********************************************************************
     */
    public void clear()
    {
        mIndent = "";
    } /* clear */
}
