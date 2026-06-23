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

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Class for creating a formatted paragraph.
 * <p>
 *
 * There are many cases where a paragraph needs to be formatted within a
 * document where further modification of each line may be needed.  The
 * content of a bullet or table cell are two examples.  This class provides
 * the basic logic for converting a string into a list of "lines of text"
 * that fit within an allowed width for a paragraph.
 *
 * </p>
 *
 *
 ***************************************************************************
 */
public class ParagraphFormatter
{
    /** Default width (80 char) when default constructor is used. */
    public static final int DEFAULT_WIDTH = 80;
    private int mMaxWidth;

    /**
     * Default constructor for class ParagraphFormatter
     *
     * Creates formatter using default width.
     *
     ***********************************************************************
     */
    public ParagraphFormatter()
    {
        this(DEFAULT_WIDTH);
    } /* ParagraphFormatter */

    /**
     * Constructor for class ParagraphFormatter
     *
     * @param maxWidth Maximum number of characters allowed on a line.
     *
     ***********************************************************************
     */
    public ParagraphFormatter(int maxWidth)
    {
        mMaxWidth = maxWidth;
    } /* ParagraphFormatter */

    /**
     * Constructor for class ParagraphFormatter
     *
     * @param maxWidth Maximum number of characters allowed on a line.
     *
     ***********************************************************************
     */
    public void setMaxWidth(int maxWidth)
    {
        mMaxWidth = maxWidth;
    } /* setMaxWidth */

    /**
     * Formats the content of a string into a list of strings that do not
     * exceed the maximum width.
     *
     * @param content String of text for the paragraph.
     * 
     * @return List of strings representing the individual lines of text.
     *
     ***********************************************************************
     */
    public List<String> formatParagraph(String content)
    {
        List<String> result = null;
        /*
        System.out.println(
            "   fP(" + Integer.toString(content.length())
            + " char)");
        //*/

        // blank paragraph requires special handling
        if (content.trim().isEmpty())
        {
            result = new LinkedList<>();
            if (content.length() < mMaxWidth)
            {
                // fits on a single line
                result.add(content);
            }
            else
            {
                // split across multiple lines
                String text = content;
                while (text.length() > mMaxWidth)
                {
                    result.add(text.substring(0, mMaxWidth));
                    text = text.substring(mMaxWidth);
                }
                if (!text.isEmpty())
                {
                    result.add(text);
                }
            }
        }
        else
        {
            MaxLenLineAccumulator accum = new MaxLenLineAccumulator(mMaxWidth);
            String words[] = content.split("\\p{Space}+");

            int paraIndex = 0;
            int wordIndex = 0;
            boolean notDone = (words.length > 0);
            /*
             * Initial simple solution replaces tabs with a single space;
             * not sure what else makes sense.  Line/page termination
             * terminates the current string.  All other control characters
             * are treated like a space.
             */
            /*
            System.out.println(
                "   ...fP: wCnt="
                + Integer.toString(words.length));
            //*/
            while (notDone)
            {
                final String thisWord = words[wordIndex];
                final int wordLen = thisWord.length();
                boolean consumedWord = false;
                /*
                int prevWI = wordIndex;
                System.out.println(
                    "   "
                    //+ Integer.toString(paraIndex)
                    + Integer.toString(content.charAt(paraIndex))
                    + ", '" + thisWord + "'");
                //*/
                if (thisWord.isEmpty() || ('\t' == content.charAt(paraIndex)))
                {
                    if (accum.isLineEmpty())
                    {
                        if ((!content.isEmpty())
                            && ('\t' == content.charAt(paraIndex)))
                        {
                            // line starting with tab begins with four spaces
                            accum.append("    ");
                        }
                    }
                    // else ignore empty word
                }
                if (thisWord.isEmpty())
                {
                    ++wordIndex;
                    notDone = (words.length > wordIndex);
                }
                else if (wordLen > mMaxWidth)
                {
                    // word is too long for line; split to fill
                    int splitIndex = 0;
                    int usedAmount = 0;

                    while (wordLen > splitIndex)
                    {
                        int nextIndex = splitIndex + mMaxWidth;
                        if (wordLen < nextIndex)
                        {
                            nextIndex = wordLen;
                        }
                        /* debug substring exception
                        System.out.println(
                            "fP: ss('" + thisWord
                            + "', " + Integer.toString(splitIndex)
                            + ", "  + Integer.toString(nextIndex)
                            + ")"
                            );
                        //*/
                        accum.addWord(
                            thisWord.substring(splitIndex, nextIndex));
                        splitIndex = nextIndex;
                    }
                    consumedWord = true;
                }
                else
                {
                    // word is not too big
                    accum.addWord(thisWord);
                    consumedWord = true;
                }
                if (consumedWord)
                {
                    ++wordIndex;
                    notDone = (words.length > wordIndex);

                    if (notDone)
                    {
                        // check word terminator
                        paraIndex =
                            content.indexOf(thisWord, paraIndex) + wordLen;
                        int chIndex = paraIndex;

                        boolean checkNext = true;
                        while (checkNext && (chIndex < content.length()))
                        {
                            char ch = content.charAt(chIndex++);

                            switch (ch)
                            {
                            case '\r':
                            case '\n':
                            case '\f':
                                // terminate this line
                                accum.flush();
                                paraIndex = chIndex;
                                checkNext = false;
                                break;
                            default:
                                checkNext = (' ' >= ch);
                                break;
                            }
                        }
                    } // end if not done
                } // end if consumed-Word
            } // end while not done
            result = accum.getLines();
        }
        return result;    
    } /* formatParagraph */
}
