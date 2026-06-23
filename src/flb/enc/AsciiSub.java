/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250222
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
package flb.enc;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.LinkedList;
import java.util.Set;
import java.util.TreeSet;

import flb.ascii.AsciiCharList;
import flb.ascii.CompactAscii; // needed for BAD_CHAR_SET
//import flb.enc.CharMap;
import flb.seq.Sequence;
import flb.util.CharHistoEntry;
import flb.util.CharHistoEntryComparator;
import flb.util.CharHistogram;


/**
 * Object for performing substitutions for ASCII character strings.
 * <p>
 *
 * This performs subsitutions on "valid ASCII" characters as defined by the
 * {@link CompactAscii} interface.  Therefore, all ASCII characters, except
 * the first and last, are considered "valid candidates" for substitutions.
 * However, a majority of control characters are often not expected to
 * appear in strings and those are used for overloading when creating the
 * {@link CharMap} to be used.
 *
 * Since the list of "expected control characters" depends on application
 * expectations, they should be defined when this class is constructed.
 * However, a separate {@link #setUsedCtrlChars} method exists in order to
 * allow tem to be set after construction.
 *
 * </p><p>
 *
 * The {@link Sequence} for character remapping is also left to the
 * application's encoding decision, so it is another argument to be supplied
 * during construction.  It is important that the supplied sequence instance
 * not be used for other purposes within the application in order to ensure
 * that this substitution is deterministic.
 *
 * </p><p>
 *
 * The aspect of which characters are to be overloaded, if any, is actually
 * considered to be determined by this instance when encoding a string, but
 * they must be pre-defined when decoding a string.  Therefore, they are
 * not defined during construction.  However, the number of characters to
 * overload must be pre-defined by the application during construction.
 *
 * </p>
 ***************************************************************************
 */
public class AsciiSub
{
    private final TreeSet<Character> mUsedCtrlChars = new TreeSet<>();
    private final Sequence<Character> mCodeGenSeq;
    private List<Character> mOverloadedChars = null;
    private int mOverloadCount = -1;
    private boolean mSortOverloadsIncreasing = true;
    private boolean mIsOverloadCountVariable = true;
    private List<Character> mUnusedCtlChars = null;
    private CharMap mCharMap = null;

    /**
     * Constructor for class AsciiSub
     * <p>
     *
     * The number of characters to be overloaded can be set to zero to
     * prevent character overloading, or negative to allow this instance to
     * decide.
     *
     * When it comes to having overloads determined by the content of a
     * given document, there is the possibility that a number of potential
     * overload choices have equal priority.  That is the reason for the
     * sortOverloadsIncreasing parameter.  If say 'a' and 'e' turn out to
     * have equal overloading priority, then an "increasing" choice would be
     * 'a' before 'e', and decreasing would choose 'e' before 'a'.
     *
     * </p>
     *
     * @param codeGenSeq {@link Sequence} of characters defining the order
     *      that characters should be remapped; preferably random.
     *
     * @param overloadCount Number of characters to be overloaded.
     *
     * @param sortOverloadsIncreasing Set true have equivalent overloads
     *      chosen in increasing character order.
     *
     ***********************************************************************
     */
    public AsciiSub(
        Sequence<Character> codeGenSeq,
        int overloadCount,
        boolean sortOverloadsIncreasing)
    {
        //mExpCtrlChars = expectedControlChars;
        mCodeGenSeq = codeGenSeq;
        mOverloadCount = overloadCount;
        mSortOverloadsIncreasing = sortOverloadsIncreasing;
        mIsOverloadCountVariable = (0 > mOverloadCount);
        /*
        System.out.println(
            "AS(occ="
            + Integer.toString(mOverloadCount)
            + ")");
        //*/
    } /* AsciiSub */

    /**
     * Obtains the set of used control characters.
     *
     * @return Set of used control characters.
     *
     ***********************************************************************
     */
    public Set<Character> getUsedCtrlChars()
    {
        return mUsedCtrlChars;
    } /* getUsedCtrlChars */

    /**
     * Sets the set of used control characters.
     *
     * @param usedChars Set of used control characters.
     *
     ***********************************************************************
     */
    public void setUsedCtrlChars(Set<Character> usedChars)
    {
        /*
        System.out.println(
            "AS.sUCC: "
            + Integer.toString(mUsedCtrlChars.size())
            + "->"
            + Integer.toString(usedChars.size())
            );
        //*/
        mUsedCtrlChars.clear();
        mUsedCtrlChars.addAll(usedChars);
    } /* setUsedCtrlChars */

    /**
     * Determines if the overload-count is variable in that it is
     * expected to be determines during encoding.
     *
     * @return True if the overload count is variable, false when it has
     *      been set to a usable value.
     *
     ***********************************************************************
     */
    public boolean isOverloadCountVariable()
    {
        return mIsOverloadCountVariable;
    } /* isOverloadCountVariable */

    /**
     * Gets the number of overloaded characters.
     *
     * @return The number of overloaded characters.
     *
     ***********************************************************************
     */
    public int getOverloadCount()
    {
        return mOverloadCount;
    } /* getOverloadCount */

    /**
     * Sets the number of overloaded characters.
     *
     * @param cnt The number of overloaded characters to support.
     * @throws EncTransformException When character count is changed after
     *      list has been created.
     *
     ***********************************************************************
     */
    public void setOverloadCount(int cnt)
        throws EncTransformException
    {
        /*
        System.out.println(
            "AS.sOCnt("
            + Integer.toString(cnt)
            + ")"
            );
        //*/
        if ((null != mOverloadedChars)
            && (mOverloadedChars.size() != mOverloadCount)
            && !mOverloadedChars.isEmpty())
        {
            throw new EncTransformException(
                "Overloaded character count cannot change after list is set."
                );
        }
        mOverloadCount = cnt;
        mIsOverloadCountVariable = (0 > mOverloadCount);
    } /* getOverloadCount */

    /**
     * Gets the list of overloaded characters.
     *
     * @return The list of overloaded characters; may be null when none.
     *
     ***********************************************************************
     */
    public List<Character> getOverloadedChars()
    {
        return mOverloadedChars;
    } /* getOverloadedChars */

    /**
     * Sets the list of overloaded characters.
     *
     * @param charList List of characters that should be overloaded.
     * @throws EncTransformException when list length does not match the
     *      expected count.
     *
     ***********************************************************************
     */
    public void setOverloadedChars(List<Character> charList)
        throws EncTransformException
    {
        /*
        System.out.println(
            "AS.sOC("
            + Integer.toString(charList.size())
            + ")"
            );
        //*/
        if (0 <= mOverloadCount)
        {
            if (charList.size() != mOverloadCount)
            {
                throw new EncTransformException(
                    "Size of overloaded char list ("
                    + Integer.toString(charList.size())
                    + ") does not match predefined requirement of "
                    + Integer.toString(mOverloadCount));
            }
        }
        mOverloadedChars = charList;
        mOverloadCount = mOverloadedChars.size();
    } /* setOverloadedChars */

    /**
     * Encodes a given string by replacing all characters it contains with
     * the appropriate substitution.
     *
     * @param src String whose content is to be encoded.
     *
     * @return String matching the "src" content with all characters
     *      substituted.
     * @throws EncTransformException when something goes wrong.
     *
     ***********************************************************************
     */
    public String encode(String src)
        throws EncTransformException
    {
        if (null == mCharMap)
        {
            if ((0 != mOverloadCount) && (null == mOverloadedChars))
            {
                createOverloadList(src);
            }
            else
            {
                assertOverloadsDefined();
            }
            createCharMap();
        }
        mCharMap.setDbgCnt(8);
        return mCharMap.encode(src);
    } /* encode */

    /**
     * Decodes a given string by undoing the substitution of all contained
     * characters.
     *
     * @param src String containing source information to decode.
     *
     * @return String matching the "src" content with all characters
     *      substituted.
     * @throws EncTransformException when something goes wrong.
     *
     ***********************************************************************
     */
    public String decode(String src)
        throws EncTransformException
    {
        if (null == mCharMap)
        {
            assertOverloadsDefined();
            createCharMap();
        }
        mCharMap.setDbgCnt(8);
        return mCharMap.decode(src);
    } /* decode */

    private void assertOverloadsDefined()
        throws EncTransformException
    {
        if ((0 > mOverloadCount)
            || ((0 < mOverloadCount) && (null == mOverloadedChars)))
        {
            throw new EncTransformException(
                "Cannot create char map before defining overload chars");
        }
    } /* assertOverloadsDefined */

    private void createUnusedCtlCharList()
    {
        if (null == mUnusedCtlChars)
        {
            LinkedList<Character> unusedCtlChars = new LinkedList<>();

            for(char ch = '\u0001';
                AsciiCharList.FIRST_NON_CTL_CHAR > ch; ++ch)
            {
                if (!mUsedCtrlChars.contains(ch))
                {
                    unusedCtlChars.add(ch);
                }
            }
            mUnusedCtlChars = unusedCtlChars;
        }
    } /* createUnusedCtlCharList */

    private void createOverloadList(String srcDoc)
        throws EncTransformException
    {
        createUnusedCtlCharList();

        /*
         * U = unused cnt
         * u = U+1
         * p = U+2
         * P = U+3
         * C = overloadCnt
         * A = number of alternates
         * Maximum U is 31
         * 2 alternatives is adequate
         * more than 3 is excessive
         * 
         *  U | U/2 | u/2 | U/3 | u/3 | p/3 | P/3 | C |U/C,U%C| A
         * ---+-----+-----+-----+-----+-----+-----+---+-------+---
         *  0 |  0  |  0  |  0  |  0  |  0  |  1  | 0 |  -, 0 | 0
         *  1 |  0  |  1  |  0  |  0  |  1  |  1  | 1 |  1, 0 | 1
         *  2 |  1  |  1  |  0  |  1  |  1  |  1  | 1 |  2, 0 | 2
         *  3 |  1  |  2  |  1  |  1  |  1  |  2  | 2 |  1, 1 | 2,1
         *  4 |  2  |  2  |  1  |  1  |  2  |  2  | 2 |  2, 0 | 2,2
         *  5 |  2  |  3  |  1  |  2  |  2  |  2  | 2 |  2, 1 | 3,2
         *  switch from p/3 to P/3 
         *  6 |  3  |  3  |  2  |  2  |  2  |  3  | 3 |  2, 0 | 2,2,2
         *  7 |  3  |  4  |  2  |  2  |  3  |  3  | 3 |  2, 1 | 3,2,2
         *  8 |  4  |  4  |  2  |  3  |  3  |  3  | 3 |  2, 2 | 3,3,2
         *  9 |  4  |  5  |  3  |  3  |  3  |  4  | 4 |  2, 1 | 3,2,2,2
         * 10 |  5  |  5  |  3  |  3  |  4  |  4  | 4 |  2, 2 | 3,3,2,2
         * 11 |  5  |  6  |  3  |  4  |  4  |  4  | 4 |  2, 3 | 3,3,3,2
         * 12 |  6  |  6  |  4  |  4  |  4  |  5  | 5 |  2, 2 | 3,3,2,2,2
         * 13 |  6  |  7  |  4  |  4  |  5  |  5  | 5 |  2, 3 | 3,3,3,2,2
         * 14 |  7  |  7  |  4  |  5  |  5  |  5  | 5 |  2, 4 | 3,3,3,3,2
         * 15 |  7  |  8  |  5  |  5  |  5  |  6  | 6 |  2, 3 | 3,3,3,2,2,2
         * 16 |  8  |  8  |  5  |  5  |  6  |  6  | 6 |  2, 4 | 3,3,3,3,2,2
         * 17 |  8  |  9  |  5  |  6  |  6  |  6  | 6 |  2, 5 | 3,3,3,3,3,2
         * 18 |  9  |  9  |  6  |  6  |  6  |  7  | 7 |  2, 4 | 3,3,3,3,2,2
         * 19 |  9  | 10  |  6  |  6  |  7  |  7  | 7 |  2, 5 | 3,3,3,3,3,2
         * 20 | 10  | 10  |  6  |  7  |  7  |  7  | 7 |  2, 6 | 3,3,3,3,3,3
         * 21 | 10  | 11  |  7  |  7  |  7  |  8  | 8 |  2, 5 | 
         * 22 | 11  | 11  |  7  |  7  |  8  |  8  | 8 |  2, 6 | 
         * 23 | 11  | 12  |  7  |  8  |  8  |  8  | 8 |  2, 7 | 
         * 24 | 12  | 12  |  8  |  8  |  8  |  9  | 9 |  2, 6 | 
         * 25 | 12  | 13  |  8  |  8  |  9  |  9  | 9 |  2, 7 | 
         * 26 | 13  | 13  |  8  |  9  |  9  |  9  | 9 |  2, 8 | 
         * 27 | 13  | 14  |  9  |  9  |  9  | 10  |10 |  2, 7 | 
         * 28 | 14  | 14  |  9  |  9  | 10  | 10  |10 |  2, 8 | 
         * 29 | 14  | 15  |  9  | 10  | 10  | 10  |10 |  2, 9 | 
         * 30 | 15  | 15  | 10  | 10  | 10  | 11  |11 |  2, 8 | 
         * 31 | 15  | 16  | 10  | 10  | 11  | 11  |11 |  2, 9 | 
         */
        if (0 > mOverloadCount)
        {
            // need to determine overload count
            int unusedCtlCnt = mUnusedCtlChars.size();

            if (0 >= unusedCtlCnt)
            {
                // nothing to overload with
                mOverloadCount = 0;
            }
            else if (6 > unusedCtlCnt)
            {
                // try for 2 extra mappings
                mOverloadCount = (unusedCtlCnt + 2) / 3;
            }
            else
            {
                // maximum of 3 extra mappings
                mOverloadCount = (unusedCtlCnt + 3) / 3;
            }
        }
        if (0 < mOverloadCount)
        {
            CharHistogram histo = new CharHistogram(srcDoc);
            ArrayList<CharHistoEntry> histoList =
                new ArrayList<>(histo.getEntryList());
            CharHistoEntryComparator entryComp =
                new CharHistoEntryComparator(true, mSortOverloadsIncreasing);

            Collections.sort(histoList, entryComp.reversed());

            Iterator<CharHistoEntry> histoIt = histoList.iterator();

            LinkedList<Character> overloadChars = new LinkedList<>();

            for (int i = 0; (i < mOverloadCount) && histoIt.hasNext(); ++i)
            {
                overloadChars.add(histoIt.next().getChar());
            }
            mOverloadedChars = overloadChars;
        }
    } /* createOverloadList */

    private void createCharMap()
        throws EncTransformException
    {
        createUnusedCtlCharList();

        AsciiCharList allowedCharList =
            new AsciiCharList(
                AsciiCharList.FIRST_NON_CTL_CHAR,
                (char)(AsciiCharList.CHAR_DELETE - 1),
                mUsedCtrlChars);

        List<List<Character>> overloadLists = null;

        if (0 < mOverloadCount)
        {
            overloadLists =
                new ArrayList<List<Character>>(mOverloadedChars.size());
            int unusedCharCnt = mUnusedCtlChars.size();
            /*
             * Determine maxumum number of chars in each list.
             * (unusedCharCnt / mOverloadCount) is minimum of extra chars.
             * Must then add 1 for the char itself, and 1 for remainder.
             */
            int maxListSize = (unusedCharCnt / mOverloadCount) + 2;

            // start each list with character being overloaded
            for (Character ch : mOverloadedChars)
            {
                ArrayList<Character> newList = new ArrayList<>(maxListSize);
                newList.add(ch);
                overloadLists.add(newList);
            }
            // next add the additional possibilities
            int i = 0;
            for (Character ch : mUnusedCtlChars)
            {
                overloadLists.get(i).add(ch);
                ++i;
                if (i >= mOverloadCount)
                {
                    i = 0;
                }
            }
        } // end if need overloads

        mCharMap =
            new CharMap(
                allowedCharList,
                mCodeGenSeq,
                CompactAscii.BAD_CHAR_SET,
                overloadLists);

    } /* createCharMap */
}
