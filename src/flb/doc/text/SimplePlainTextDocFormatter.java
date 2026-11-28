/**
 * Copyright (C) 2025 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20250525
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
package flb.doc.text;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
//import java.util.ListIterator;

//import flb.doc.AbstractTableFormatter;
import flb.util.Formatting;
import flb.util.RectDimInt;

/**
 *  Object for formatting a simple plain-text document.
 * <p>
 *
 * This supports a simple document type that basically contains only pages
 * and paragraphs.  So the document is simply a "list of pages", and a page
 * is simply a "list of paragraphs".
 *
 * </p><p>
 *
 * However, a paragraph supports both an "indent" and a "first prefix" where
 * the "first prefix" includes the indentation space used for the remaining
 * lines within the paragraph.  Therefore, both "bulletted" and "numbered"
 * "list paragraphs" can be supported by properly specifying "first prefix".
 *
 * </p>
 ***************************************************************************
 */
public class SimplePlainTextDocFormatter
    //extends AbstractTableFormatter
//implements PlainTextFormatter
{

    private final List<List<SimpleParagraph>> mPages = new LinkedList<>();
    private List<SimpleParagraph> mCurPage = null;

    /**
     * Container for a paragraph within a document page.
     *
     * Strings provided are expected to not contain any beginning whitespace
     * or newlines.  Newlines will automatically be placed between supplied
     * strings in the text content.
     *
     ***********************************************************************
     */
    public static class SimpleParagraph
    {
        private final String mFirstPrefix;
        private final String mIndentPrefix;
        private final List<String> mContentLines = new LinkedList<>();

        /**
         * Constructor for class SimpleParagraph creates an empty paragraph
         * with given prefixes.
         *
         * @param indentPfx String to use as an indentation prefix for each
         *      line in the paragraph.
         * @param firstPfx String to use as indentation-plus-marker prefix
         *      for the first line in the paragraph.  The indentPfx will be
         *      used for the first line when this is null.
         *
         *******************************************************************
         */
        protected SimpleParagraph(String indentPfx, String firstPfx)
        {
            mFirstPrefix = firstPfx;
            mIndentPrefix = indentPfx;
            /*
            StringBuilder buff = new StringBuilder();

            buff.append("  new SimplePara('");
            buff.append(mIndentPrefix);
            buff.append("', ");
            if (null == mFirstPrefix)
            {
                buff.append("null");
            }
            else
            {
                buff.append("'");
                buff.append(mFirstPrefix);
                buff.append("'");
            }
            buff.append(")");

            System.out.println(buff.toString());
            if (null == mIndentPrefix)
            {
                System.out.println("  -- null indentPfx trace:");
                Thread.dumpStack();
                System.out.println("  -- end trace --");
                System.exit(1);
            }
            //*/

        } /* SimpleParagraph */

        /**
         * Constructor for class SimpleParagraph
         *
         * @param text String containing the text of the paragraph.
         * @param indentPfx String to use as an indentation prefix for each
         *      line in the paragraph.
         * @param firstPfx String to use as indentation-plus-marker prefix
         *      for the first line in the paragraph.  The indentPfx will be
         *      used for the first line when this is null.
         *
         *******************************************************************
         */
        public SimpleParagraph(String text, String indentPfx, String firstPfx)
        {
            this(indentPfx, firstPfx);
            addLine(text);
            /*
            System.out.println("  end new SimplePara(string)");
            //*/

        } /* SimpleParagraph */

        /**
         * Constructor for class SimpleParagraph
         *
         * @param lines List of strings containing the text of the paragraph.
         * @param indentPfx String to use as an indentation prefix for each
         *      line in the paragraph.
         * @param firstPfx String to use as indentation-plus-marker prefix
         *      for the first line in the paragraph.  The indentPfx will be
         *      used for the first line when this is null.
         *
         *******************************************************************
         */
        public SimpleParagraph(
            Collection<String> lines, String indentPfx, String firstPfx)
        {
            this(indentPfx, firstPfx);
            addLines(lines);
            /*
            System.out.println("  end new SimplePara(collection)");
            //*/

        } /* SimpleParagraph */

        /**
         * Adds a line of text to this paragraph.
         *
         * @param text {@link String} conraining the line of text to add.
         *
         *******************************************************************
         */
        public void addLine(String text)
        {
            mContentLines.add(text);
            /*
            System.out.println("    SimplePara.add(" + text + ")");
            //*/

        } /* addLine */

        /**
         * Adds a number of lines to this paragraph.
         *
         * @param lines {@link Collection} of strings representing the
         *      individual lines to add.
         *
         *******************************************************************
         */
        public void addLines(Collection<String> lines)
        {
            mContentLines.addAll(lines);
            /*
            System.out.println("    SimplePara.add(*)...");
            for (String thisLine : lines)
            {
                //System.out.println("      '" + thisLine + "'");
            }
            System.out.println("    ...SimplePara.add()");
            //*/

        } /* addLines */

        /**
         * Formats this paragraph within a given width.
         *
         * @param paraWidth Maximum number of characters allowed on a
         *      formatted line.
         *
         * @return {@link List} of {@link String} instances represented the
         *      formatted lines for the paragraph.
         *
         *******************************************************************
         */
        public List<String> format(int paraWidth)
        {
            List<String> result = new LinkedList<>();
            int maxIndent = mIndentPrefix.length();
            boolean isFirstLonger = false;

            if (null != mFirstPrefix)
            {
                if (mFirstPrefix.length() > maxIndent)
                {
                    isFirstLonger = true;
                    maxIndent = mFirstPrefix.length();
                }
            }

            if (maxIndent >= paraWidth)
            {
                throw new RuntimeException(
                    "paraWidth " + Integer.toString(paraWidth)
                    + ", is less than required indent with "
                    + Integer.toString(maxIndent)
                    + " for paragraph containing '"
                    + mContentLines.get(0)
                    + "'");
            }
            /*
            System.out.println(
                "SP.format: "
                + Integer.toString(mContentLines.size())
                + " lines.");
            //*/
            /*
             * The are problems with the following logic when the indents
             * are not the same length.  That will be ignored for now.
             */
            final int textWidth = paraWidth - maxIndent;
            ParagraphFormatter paraFormatter =
                new ParagraphFormatter(textWidth);

            boolean isFirst = (null != mFirstPrefix);
            String pfx = isFirst ? mFirstPrefix : mIndentPrefix;

            for (String thisLine : mContentLines)
            {
                List<String> curLines =
                    paraFormatter.formatParagraph(thisLine);
                if (isFirst)
                {
                    result.add(pfx + curLines.get(0));
                    pfx = mIndentPrefix;
                    paraFormatter.setMaxWidth(paraWidth - pfx.length());
                    result.addAll(
                        PlainTextFormatter.prefixEach(
                            curLines.subList(1, curLines.size()), pfx));
                }
                else
                {
                    result.addAll(
                        PlainTextFormatter.prefixEach(curLines, pfx));
                }
            }
            /*
            String adjStr = "";
            if (!mContentLines.isEmpty())
            {
                if (mContentLines.get(0).isEmpty())
                {
                    adjStr = " empty";
                }
            }
            System.out.println(
                "SP.format: "
                + Integer.toString(mContentLines.size())
                + adjStr
                + " lines returning "
                + Integer.toString(result.size())
                + " lines.");
            //*/
            return result;
        } /* format */

    } /* class SimpleParagraph */

    /**
     * Default constructor for class SimplePlainTextDocFormatter
     *
     * Creates an empty document.
     *
     ***********************************************************************
     */
    public SimplePlainTextDocFormatter()
    {
        // nothing needed here.
    } /* SimplePlainTextDocFormatter */

    /**
     * Gets the number of currently defined separate pages.
     *
     * @return The number of currently defined separate pages.
     *
     ***********************************************************************
     */
    public int getPageCount()
    {
        return mPages.size();
    } /* getPageCount */

    private static class FormattedPageAccum
    {
        private final List<FormattedDocPage> mPages = new LinkedList<>();
        private final int mMaxPageHeight;
        private FormattedDocPage mCurPage = null;

        public FormattedPageAccum(int maxPageHeight)
        {
            mMaxPageHeight = maxPageHeight;
        }
        public List<FormattedDocPage> getFormattedPages()
        {
            return mPages;
        }
        public void addPara(List<String> lines, boolean keepTogether)
        {
            if (null == mCurPage)
            {
                startNewPage();
            }
            final int pageRem = mMaxPageHeight - mCurPage.size();
            final int paraSize = lines.size();

            if (pageRem >= paraSize)
            {
                // para fits on page
                mCurPage.addAll(lines);
            }
            else // para overflows page
            {
                if (mCurPage.isEmpty())
                {
                    addSplitPara(lines, pageRem);
                }
                else if (keepTogether || (pageRem < 2))
                {
                    startNewPage();
                    // must worry about para longer than page
                    addPara(lines, keepTogether);
                }
                else
                {
                    addSplitPara(lines, pageRem);
                }
            }
        } /* addPara */

        private void startNewPage()
        {
            mCurPage = new FormattedDocPage(mMaxPageHeight);
            mPages.add(mCurPage);

        } /* startNewPage */

        private void addSplitPara(List<String> lines, int firstCount)
        {
            mCurPage.addAll(lines.subList(0, firstCount));
            startNewPage();
            addPara(lines.subList(firstCount, lines.size()), false);

        } /* addSplitPara */

    } /* class PageAccum */

    /**
     * Obtains the plain-text document representation for a given set of
     * page dimensions.
     * <p>
     *
     * It is entirely possible that the content on one or more of the
     * defined pages will not fit inside the given dimensions.  Therefore,
     * this may return more pages of information than what
     *
     * {@link #getPageCount} returns.
     *
     * </p>
     * @param pageDims Rectangular space of the pag that the table should
     *      occupy.
     *
     * @return {@link List} of {@link FormattedDocPage} instances
     *      representing the formatted document content.
     *
     ***********************************************************************
     */
    public List<FormattedDocPage> getFormattedDocPages(
        RectDimInt pageDims)
    {
        final FormattedPageAccum pageAccum =
            new FormattedPageAccum(pageDims.getHeight());
        final int pageWidth = pageDims.getWidth();

        for (List<SimpleParagraph> thisDefinedPage : mPages)
        {
            for (SimpleParagraph thisPara : thisDefinedPage)
            {
                pageAccum.addPara(thisPara.format(pageWidth), false);

            } // end for each paragraph
        } // end for each defined page
        return pageAccum.getFormattedPages();

    } /* getFormattedDocPages */

    /**
     * Terminates any current page in progress.
     *
     * Safe to call at any time.  Calling this does not create a new page so
     * calling this multiple times will not create any empty pages.  An
     * empty page will only be created by a sequence similar to:
     *
     * <ul>
     *  <li>{@link #endPage}()</li>
     *  <li>{@link #addContent(String)} passing an empty string argument.</li>
     *  <li>{@link #endPage}()</li>
     * </ul>
     ***********************************************************************
     */
    public void endPage()
    {
        mCurPage = null;
    } /* endPage */

    /**
     * Calls {@link #addPotentialListParagraph} for each string in a
     * collection.
     *
     * This means that each string will be considered to be a paragraph that
     * is potentially a member of a list with the appropriate "first prefix"
     * already in place.  Providing an empty collection will cause no change
     * to this document.
     *
     * @param content {@link Collection} of strings to use as content to add.
     *
     ***********************************************************************
     */
    public void addContent(Collection<String> content)
    {
        /*
        System.out.println(
            "SPTDF.addContent(collection["
            + Integer.toString(content.size())
            + "])...");
        //*/
        for (String thisLine : content)
        {
            addPotentialListParagraph(thisLine);
        }
        /*
        System.out.println(
            "...SPTDF.addContent(collection) done");
        //*/
    } /* addContent */

    /**
     * The given string will be split on newlines and each "line" will
     * be considered to be a paragraph that is potentially a member of a list
     * with the appropriate "first prefix" already in place.
     *
     * <p><b>Note</b> that adding empty content adds an empty line.</p>
     *
     * @param content String to use as content to add to the current page.
     *
     * @throws NullPointerException When {@code content} is null.
     *
     ***********************************************************************
     */
    public void addContent(String content) throws NullPointerException
    {
        /*
        System.out.println("SPTDF.addContent('" + content + "')...");
        //*/
        if (content.isEmpty())
        {
            addEmptyParagraph();
        }
        else
        {
            for (String thisLine : content.split("\n"))
            {
                addPotentialListParagraph(thisLine);
            }
        }
        /*
        System.out.println(
            "...SPTDF.addContent(string) done");
        //*/
    } /* addContent */

    /**
     * The given string will be split on newlines and considered to be a
     * paragraph with the desired "indent prefix" already in place on the
     * first line.  Whitespace will then be trimmed from all split strings
     * and the determined "indent prefix" will then be used for all strings
     * in the paragraph.
     *
     * <p>
     *
     * Lines can be grouped together with different indents by using
     * separate calls to this method.  Passing this method an empty string
     * will create an empty paragraph/line in the document output.
     *
     * </p>
     *
     * @param text {@link String} containing content to add.
     *
     ***********************************************************************
     */
    public void addParagraph(String text)
    {
        /*
        System.out.println("SPTDF.addParagraph('" + text + "')...");
        //*/
        if (text.isEmpty())
        {
            addEmptyParagraph();
        }
        else
        {
            String lines[] = text.split("\n");
            String indentPfx = getIndent(lines[0]);
            SimpleParagraph para =
                new SimpleParagraph(lines[0].trim(), indentPfx, null);

            for (int i = 1; i < lines.length; ++i)
            {
                para.addLine(lines[i].trim());
            }
            addParagraph(para);
        }
        /*
        System.out.println("...SPTDF.addParagraph(string) done");
        //*/
    } /* addParagraph */

    /**
     * The given string will be split on newlines and considered to be a
     * paragraph that is potentially a member of a list with the appropriate
     * "first prefix" already in place.
     *
     * <p>
     *
     * All whitespace at the start of the string will be considered the
     * start of the paragraph indent prefix.  Then the string will be split
     * on newlines and each resulting string will be trimmed.
     *
     * </p><p>
     *
     * Then the first string will be split on spaces and the first string in
     * the result will be inspected to determine if it is a "list member
     * prefix".  If it is found to be a "list member prefix", appropriate
     * firstPrefix and indentPrefix strings will be created and the "list
     * member prefix" will be removed from the first string.  Then the
     * paragraph will be created and added to the document.
     *
     * </p>
     * @param text {@link String} containing content to add.
     *
     ***********************************************************************
     */
    public void addPotentialListParagraph(String text)
    {
        /*
        System.out.println("SPTDF.addPLP('" + text + "')");
        //*/
        if (text.isEmpty())
        {
            addEmptyParagraph();
        }
        else
        {
            String lines[] = text.split("\n");
            String indent = getIndent(lines[0]);
            String listMarker = getListMarker(lines[0].trim());
            String indentPfx = indent;
            String firstPfx = null;

            if (!listMarker.isEmpty())
            {
                indentPfx =
                    indent
                    + Formatting.fill(' ', listMarker.length());
                firstPfx = indent + listMarker;
            }
            /*
            System.out.println(
                "  ...addPLP: lm.isE="
                + Boolean.toString(listMarker.isEmpty())
                + ", indent='" + indent
                + "', iP='" + indentPfx
                + "', fP='" + firstPfx
                + "'"
                );
            //*/

            SimpleParagraph para =
                new SimpleParagraph(
                    lines[0].substring(indentPfx.length()),
                    indentPfx,
                    firstPfx);

            for (int i = 1; i < lines.length; ++i)
            {
                para.addLine(lines[i].trim());
            }
            addParagraph(para);
        }
    } /* addPotentialListParagraph */

    /**
     * Adds an empty paragraph, represented as a blank line, to this
     * document.
     *
     ***********************************************************************
     */
    public void addEmptyParagraph()
    {
        //System.out.println("  ** adding empty para **");
        addParagraph(new SimpleParagraph("", "", null));
    } /* addEmptyParagraph */

    /**
     * Adds the given pre-defined paragraph object to the current page;
     * creating a new page if one does not currently exist.
     *
     * @param para {@link SimpleParagraph} to add to this document.
     *
     ***********************************************************************
     */
    public void addParagraph(SimpleParagraph para)
    {
        if (null == mCurPage)
        {
            mCurPage = new LinkedList<>();
            mPages.add(mCurPage);
        }
        mCurPage.add(para);

    } /* addParagraph */

    /*
            String indent = getIndent(lines[0]);
            String listMarker = getListMarker(lines[0]);
    */
    /**
     * Obtains the "indent string" used to prefix a given text string.
     *
     * @param text {@link String} to obtain the "prefix" from.
     *
     * @return {@link String} containing the indent prefix.
     *
     ***********************************************************************
     */
    protected static String getIndent(String text)
    {
        String result = "";
        String line = text.trim();

        if (!line.isEmpty() && !line.equals(text))
        {
            int indentLen = 0;
            for (int i = 0;
                 (i < text.length()) && (' ' == text.charAt(i));
                 ++i)
            {
                ++indentLen;
            }
            result = Formatting.fill(' ', indentLen);
            //*
            if (null == result)
            {
                System.out.println(
                    "**** NULL indent created for length "
                    + Integer.toString(indentLen));
            }
            //*/
        }
        return result;
    } /* getIndent */

    /**
     * Determines if the given line begins with optional spaces followed by
     * a List-Item-Marker, and returns said marker with indent.  Returns
     * empty string when text does not look like it starts with a marker.
     * The returned marker includes the spaces used for its indentation.
     *
     * <p>
     *
     * The given text is first trimmed and then split on whitespace to
     * obtain the first full "token" on the line.  That is then checked
     * to determine if it is a List-Item-Marker.  If it is, the original
     * leading whitespace is prefixed to it to obtain the result.
     *
     * <br/>
     * See {@link #isListMarker} for how the List-Item-Marker is identified.
     *
     * </p>
     *
     * @param text String to obtain marker from.
     *
     * @return String containing indent and marker.  Empty string when no
     *      marker is found.
     *
     ***********************************************************************
     */
    public static String getListMarker(String text)
    {
        String result = "";
        String line = text.trim();
        String tokens[] = line.split("[ \t\n]+");

        if (0 < tokens.length)
        {
            //System.out.println("gLM(" + line + ") t[0]='" + tokens[0] + "'");

            if (isListMarker(tokens[0]))
            {
                StringBuilder buff = new StringBuilder(tokens[0]);
                line = line.substring(buff.length());
                int i = 0;
                while (line.charAt(i) == ' ')
                {
                    buff.append(" ");
                    ++i;
                }
                result = buff.toString();
            }
        }
        return result;
    } /* getListMarker */

    /**
     * Determines if the given token-string represents a List-Item Marker.
     * <p>
     *
     * A simple bulleted list will normally begin with a single "bullet
     * character", like an asterisk '*' or a dash '-', followed by one
     * or more spaces.  Multiple, characters are also sometimes used.
     *
     * </p><p>
     *
     * A numbered list will normally contain a sequence of decimal digits,
     * or letters, as a list marker.  However, a word or number at the start
     * of a wrapped line will also match that pattern, so this method
     * requires that said sequence be followed by a dot '.' or colon ':'
     * to distinguish it.  That may also match a wrapped line segment, but
     * it is less likely.
     *
     * </p><p>
     *
     * Alternatively, the numbered-list could also be marked by a "bracketed
     * identifier", such as (1) or (a).  This is much less likely to occur
     * at the start of a wrapped-line so it is less likely to cause
     * problems.
     *
     * </p><p>
     *
     * Therefore, this method accepts one of the following patterns:
     * </p>
     * <ul>
     *  <li>
     *      One or more of "~!@#$%^&amp;*:^gt;.?o" as a bullet.
     *      Yes, the lower-case letter 'o' is allowed here.
     *      However, no other letters are allowed a bullets here.
     *  </li>
     *  <li>
     *      One, or more, decimal digits followed by exactly one of ")&gt;.:"
     *      to match a decimal numbered list.
     *  </li>
     *  <li>
     *      One of "([{&lt;.:", followed by a sequence of letters and/or
     *      digits, followed by one of ")]}&gt;.:" to match the first
     *      character.
     *      This allows for a specialized numbered list.
     *  </li>
     * </ul>
     *
     * @param token String to check.
     *
     * @return True if the given token represents a List-Item_Marker,
     *      false otherwise.
     *
     ***********************************************************************
     */
    public static boolean isListMarker(String token)
    {
        boolean result = false;

        //System.out.print("isLM(" + token + ") ");

        if (token.matches("^[~!@#$%^&*:>.?o]+$"))
        {
            // simple bullet
            result = true;
            //System.out.print("match bullet ");
        }
        else if (token.matches("^[0-9]+[)>.:]$"))
        {
            // Simple number followed by delimeter
            result = true;
            //System.out.print("match numList ");
        }
        else if (token.matches("^[(\\[{<.:][a-zA-Z0-9]+[)\\]}>.:]$"))
        {
            // First and last characters must match each other
            char firstChar = token.charAt(0);
            char lastChar = token.charAt(token.length() - 1);

            switch (firstChar)
            {
            case '(':
                result = (lastChar == ')');
                break;
            case '[':
                result = (lastChar == ']');
                break;
            case '{':
                result = (lastChar == '}');
                break;
            case '<':
                result = (lastChar == '>');
                break;
            case '.':
            case ':':
            default:
                result = (lastChar == firstChar);
                break;
            }
            /*
            if (result)
            {
                System.out.print("match alpha-numList ");
            } //*/
        }
        //System.out.println("-> " + Boolean.toString(result));
        return result;
    }
}
