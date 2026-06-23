/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250314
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

/**
 * Accumulator for text lines that do not exceed a maximum length.
 *
 * This allows "words" to be added to a line of text in a manner that will
 * automatically start a new line when adding said "word" will cause the line
 * to exceed the allowed maximum length.
 *
 ***************************************************************************
 */
public class MaxLenLineAccumulator
{
    private final int mMaxWidth;
    private final LinkedList<String> mAccumList = new LinkedList<>();
    private final StringBuilder mLineInProg;

    /**
     * Constructor for class MaxLenLineAccumulator
     *
     * @param maxWidth Maximum number of characters allowed on a line.
     *
     ***********************************************************************
     */
    public MaxLenLineAccumulator(int maxWidth)
    {
        mMaxWidth = maxWidth;
        mLineInProg = new StringBuilder(mMaxWidth);
    } /* MaxLenLineAccumulator */

    /**
     * Obtains the list of currently accumulated lines.
     * <p>
     * Note that this will flush() this accumulator before returning so it
     * may not be useful for obtaining partial results.
     * </p>
     * @return The list of currently accumulated lines.
     *
     ***********************************************************************
     */
    public List<String> getLines()
    {
        flush();
        /*System.out.println("gL:");
        for (String thisLine : mAccumList)
        {
            System.out.println("    '" + thisLine + "'");
        }//*/
        return mAccumList;
    } /* getLines */

    /**
     * Determines the current length of the line being built.
     *
     * @return The current length of the line being built.
     *
     ***********************************************************************
     */
    public int lineLen()
    {
        return mLineInProg.length();
    } /* lineLen */

    /**
     * Determines if the current line being built is empty.
     *
     * @return True if the current line being built is empty, false otherwise.
     *
     ***********************************************************************
     */
    public boolean isLineEmpty()
    {
        return (0 == mLineInProg.length());
    } /* isLineEmpty */

    /**
     * Determines if the current line being built is empty or all spaces.
     *
     * @return True if the current line being built is empty, or only contains
     *      spaces, false otherwise.
     *
     ***********************************************************************
     */
    public boolean isLineBlank()
    {
        return (mLineInProg.toString().trim().isEmpty());
    }/* isLineBlank */

    /**
     * Unconditionally appends a given string to the current line in progress.
     * This may cause the current line to overflow the maximum length.  it is
     * most often used apply indentation to an empty line.
     *
     * @param str String to append to the current line.
     *
     ***********************************************************************
     */
    public void append(String str)
    {
        mLineInProg.append(str);
    } /* append */

    /**
     * Adds the current line in progress to the accumulated line, if it is not
     * blank, and empties the current line in progress.
     *
     ***********************************************************************
     */
    public void flush()
    {
        /*
        System.out.print(
            "f(" + mLineInProg.toString() + ")"
            + Integer.toString(mAccumList.size())
            );//*/
        if (!isLineEmpty())
        {
            if (!isLineBlank())
            {
                //System.out.print("!");
                mAccumList.add(mLineInProg.toString());
            }
            mLineInProg.setLength(0);
        }
    } /* flush */

    /**
     * Adds a given string to the accumulated content flushing the current
     * line first if necessary.
     * <p>
     *
     * When the word fits, along with a space delimiter, it is added to the
     * current line in progress, preceeded by a space.  Otherwise, the current
     * line is flushed and the word is then added.
     *
     * </p><p>
     *
     * Note that the given "word" is not checked to determine if it is longer
     * than the allowed line length.  It will therefore end up being the sole
     * content an extra-long when it is longer that the maximum allowed line
     * length.
     *
     * </p>
     * @param word String to add.
     *
     ***********************************************************************
     */
    public void addWord(String word)
    {
        int newLen = lineLen() + word.length() + 1;

        /*
        System.out.print(
            "aW(" + word + ",(" + Integer.toString(newLen)
            + ">" + Integer.toString(mMaxWidth)
            + ")");
        //*/
        if (newLen > mMaxWidth)
        {
            flush();
        }
        else if (!isLineEmpty())
        {
            append(" ");
        }
        append(word);
        //System.out.println("; '" + mLineInProg.toString() + "'");
    } /* addWord */

}
