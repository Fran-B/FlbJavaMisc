/**
 *
 * Copyright (C) 2024 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20240120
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
package flb.ascii;

import java.util.ArrayList;
import java.util.Set;

/**
 * Class to contain a list of ASCII Characters.
 *
 * This class extends an ArrayList of Characters with constructors
 * that populate the list with a sequential set of ASCII characters.
 *
 ***************************************************************************
 */
public class AsciiCharList extends ArrayList<Character>
{
    /** ASCII NULL character */
    public static final char CHAR_NULL = '\u0000';
    /** ASCII Delete character */
    public static final char CHAR_DELETE = '\u007f';
    /** First ASCII character that is not a control character (space) */
    public static final char FIRST_NON_CTL_CHAR = ' ';
    /** Last printable ASCII character */
    public static final char LAST_PRINT_CHAR = '\u007e';
    /** First character in the ASCII character set. */
    public static final char FIRST_CHAR = CHAR_NULL;
    /** Last character in the ASCII character set. */
    public static final char LAST_CHAR = CHAR_DELETE;

    /**
     * Default constructor for class AsciiCharList.
     *
     * Creates a list containing all of the ASCII characters.
     *
     ***********************************************************************
     */
    public AsciiCharList()
    {
        this(FIRST_CHAR, LAST_CHAR);
    } /* AsciiCharList */

    /**
     * Sequencial constructor for class AsciiCharList.
     *
     * Creates a list containing a given sequential subset of the
     * ASCII characters.
     *
     * <p>
     *
     * The resulting list will contain all characters from "first" to
     * "last" inclusive.  However, if (first == last) the list will
     * contain only a single character.
     *
     * </p>
     * @param first First character to place in the list.
     * @param last Last character to place in the list.
     *
     ***********************************************************************
     */
    public AsciiCharList(char first, char last)
    {
        this(first, last, 0);

    } /* AsciiCharList */

    /**
     * Sequential constructor for class AsciiCharList with extra room.
     *
     * Creates a list containing a given sequentiel subset of the
     * ASCII characters with pre-allocated room for more.
     *
     * <p>
     *
     * The resulting list will contain all characters from "first" to
     * "last" inclusive.  However, if (first == last) the list will
     * contain only a single character.
     *
     * </p>
     * @param first First character to place in the list.
     * @param last Last character to place in the list.
     * @param extraCount Number of extra members to allocate room for.
     *
     ***********************************************************************
     */
    public AsciiCharList(char first, char last, int extraCount)
    {
        super((last + 1 + extraCount) - first);

        if (first == last)
        {
            this.add(first);
        }
        else
        {
            for (char ch = first; last >= ch; ++ch)
            {
                this.add(ch);
            }
        }
    } /* AsciiCharList */

    /**
     * Sequential constructor for class AsciiCharList with extra content.
     *
     * Creates a list containing a given sequentiel subset of the
     * ASCII characters with the content of a given string added.
     *
     * <p>
     *
     * The resulting list will contain all characters from "first" to
     * "last" inclusive, plus all the characters in the given string.
     * Keep im mind that if (first == last) the list will contain only
     * a single character.
     *
     * </p>
     * @param first First character to place in the list.
     * @param last Last character to place in the list.
     * @param extraChars String containing additional characters to add.
     *
     ***********************************************************************
     */
    public AsciiCharList(char first, char last, String extraChars)
    {
        this(first, last, extraChars.length());
        this.addAll(extraChars);
    } /* AsciiCharList */

    /**
     * Sequential constructor for class AsciiCharList with extra content.
     *
     * Creates a list containing a given sequentiel subset of the
     * ASCII characters with the content of a given string added.
     *
     * <p>
     *
     * The resulting list will contain all characters from "first" to
     * "last" inclusive, plus all the characters in the given string.
     * Keep im mind that if (first == last) the list will contain only
     * a single character.
     *
     * </p>
     * @param first First character to place in the list.
     * @param last Last character to place in the list.
     * @param extraChars Set containing additional characters to add.
     *
     ***********************************************************************
     */
    public AsciiCharList(char first, char last, Set<Character> extraChars)
    {
        this(first, last, extraChars.size());
        this.addAll(extraChars);
    } /* AsciiCharList */

    /**
     * Adds all the characters in the given string to this list.
     *
     * @param str String whose characters are to be added.
     * @return True if this list got modified, false if not (str is empty).
     *
     ***********************************************************************
     */
    public boolean addAll(String str)
    {
        boolean result = (0 != str.length());

        for (char ch : str.toCharArray())
        {
            this.add(ch);
        }
        return result;
    } /* addAll */
}
