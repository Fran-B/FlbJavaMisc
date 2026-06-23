/**
 *
 * Copyright (C) 2024 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20240117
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

import java.util.ListIterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import flb.seq.Sequence;
import flb.seq.SeqCollectionOrd;

/**
 * Map for transforming characters.
 *
 * This provides for a bi-directional re-mapping of characters.
 * It has specializations that allow for defining:
 *   * Characters that are considered valid to be mapped.
 *   * Characters not allowed to be mapped to, called the Bad-Set.
 *
 * The reason for supporting a potentially empty Bad-Set, is that
 * there are times when this mapping is just one step in a series of
 * transforms that may assume certain characters will never appear in
 * the string being transformed.
 *
 * Construction is a matter of supplying a list of valid characters, a
 * LinearCongurentialGen for generating the random replacements, and a
 * potentially empty set (bad-set) of characters that cannot be used for
 * mapping.
 *
 * The concept is to define a mapping that allows for encode() and decode()
 * methods that accept a character and return a character in order to remap
 * characters during either an encoding or decoding process.  
 * 
 * The encode() method only accepts a "valid character" and is
 * guaranteed to return a character that is not in the Bad-Set.
 *
 * The decode() method accepts any character not in the Bad-Set and is
 * guaranteed to return a "valid character".
 *
 * Generally, direct character remapping has one flaw in that there
 * normally are a number of characters that are expected to appear
 * very frequently and there are a number of characters that are
 * expected to never appear.  By considering those expected to never
 * appear to be invalid, they can be used to further obscure the
 * mapping of frequently used characters by mapping some frequently
 * used characters to multiple "invalid character" replacements.
 * 
 ***************************************************************************
 */
public class CharMap
{
    /* Constanst controlling debug output */
    private static final int DBG_CM_BLD_MAPS    = 0x01;
    private static final int DBG_CM_DUMP_MAPS   = 0x02;
    private static final int DBG_CM_PUB_ENC_DEC = 0x04;
    /** Debug control variable */
    private static final int DBG_CM_SETUP =
        0
        //| DBG_CM_BLD_MAPS
        //| DBG_CM_DUMP_MAPS
        //| DBG_CM_PUB_ENC_DEC
        ;
    private Map<Character, Character> mChar2CodeMap =
        new TreeMap<Character, Character>();
    private Map<Character, Character> mCode2CharMap =
        new TreeMap<Character, Character>();
    private final Map<Character, Sequence<Character>> mOverloadsMap
        = new TreeMap<Character, Sequence<Character>>();
    private final Set<Character> mBadCharSet;
    private final Set<Character> mValidCharSet;

    /**
     * Constructor for class CharMap
     *
     * The supplied list of characters (charList) becomes the only valid
     * characters in the map.  The "Bad Set" contains characters that valid
     * characters are not allowed to be mapped to.
     * 
     * Overload lists can also be supplied to group a valid character
     * with some invalid characters that can also be used to represent
     * it.  This will then generate multiple mappings to represent the
     * same "frequently used" character.  The first character in an
     * overloadList must be a valid character from the given charList.
     * The remaining characters in said list must neither be "valid"
     * nor exist in the given "Bad Set".
     *
     * @param charList List of characters to be mapped.
     *
     * @param codeGen Sequence for Characters to use for generating
     *      mapped codings; preferebly a random sequence.
     *
     * @param badSet Set of characters that cannot be used as substitutions.
     * @param overloads List of Lists of characters that "overload" the first
     *      character in the list.
     *
     ***********************************************************************
     */
    public CharMap(
        final List<Character> charList,
        Sequence<Character> codeGen,
        final Set<Character> badSet,
        final List<List<Character>> overloads)
    {
        mBadCharSet = new TreeSet<Character>(badSet);
        mValidCharSet = new TreeSet<Character>(charList);
        ListIterator<Character> it = charList.listIterator();
        boolean dbgMaps = (0 != (DBG_CM_SETUP & DBG_CM_DUMP_MAPS));

        if (dbgMaps)
        {
            System.out.print("CM.badSet={");
            for (char thisChar : mBadCharSet)
            {
                System.out.print(" " + charRep(thisChar));
            }
            System.out.println(" }");
        }
        while(it.hasNext())
        {
            Character thisCh = it.next();
            if (mBadCharSet.contains(thisCh))
            {
                throw new RuntimeException(
                    "Bad-Char '"
                    + thisCh.toString()
                    + "' found in valid-char list.");
            }
            addEntry(thisCh, codeGen);
        }
        if (null != overloads)
        {
            for (List<Character> oc : overloads)
            {
                addOverloads(oc, codeGen);
            }
        }
        /*
          Map<Character, Character> mChar2CodeMap
          Map<Character, Character> mCode2CharMap
          Map<Character, Sequence<Character>> mOverloadsMap
        */
        if (dbgMaps)
        {
            System.out.println("Char2Code map dump:");
            for (Character keyChar : mChar2CodeMap.keySet())
            {
                System.out.println(
                    "  " + charRep(keyChar)
                    + "->" + charRep(mChar2CodeMap.get(keyChar))
                    );
            }
            System.out.println("\nCode2Char map dump:");
            for (Character keyChar : mCode2CharMap.keySet())
            {
                System.out.println(
                    "  " + charRep(keyChar)
                    + "->" + charRep(mCode2CharMap.get(keyChar))
                    );
            }
            System.out.println();
        }
    } /* CharMap */

    /**
     * Generates a new entry for a given char.
     *
     * @param ch Character to map
     * @param codeGen Sequence for Characters to use for generating
     *      mapped codings; preferebly a random sequence.
     *
     ***********************************************************************
     */
    private void addEntry(Character ch, Sequence<Character> codeGen)
    {
        addEntry(ch, ch, codeGen);
    } /* addEntry */

    /**
     * Generates a new entry for given char mappings.
     *
     * All valid characters have an entry where charToKey and
     * codeToChar are the same.  However, overloaded characters add a
     * number of entries harToKey entries for the same codeToChar.
     *
     * @param charToKey Character to key the Char2Code map with.
     * @param codeToChar Character the generated should map to.
     * @param codeGen Sequence for Characters to use for generating
     *      mapped codings; preferebly a random sequence.
     *
     ***********************************************************************
     */
    private void addEntry(
        Character charToKey,
        Character codeToChar,
        Sequence<Character> codeGen)
    {
        Character code = getNewCode(codeGen);

        if (0 != (DBG_CM_SETUP & DBG_CM_BLD_MAPS))
        {
            System.out.println(
                "CM.add: "
                + charRep(charToKey)
                + " -> "
                + charRep(code)
                + " -> "
                + charRep(codeToChar)
                );
        }
        mChar2CodeMap.put(charToKey, code);
        mCode2CharMap.put(code, codeToChar);

    } /* addEntry */

    /**
     * Converts a character to its hexadecimal string representation.  A
     * leading zero prefix will be applied when the result would normaly
     * contain a single character.  Thus the returned string is guaranteed
     * to contain at least two characters.
     *
     * @param ch Character to convert.
     *
     * @return String containing the hexadecimal representation of {@code ch}
     *
     ***********************************************************************
     */
    public static String charHex(char ch)
    {
        StringBuilder buff = new StringBuilder();
        String hexStr = Integer.toHexString(ch);
        if (2 > hexStr.length())
        {
            buff.append("0");
        }
        buff.append(hexStr);

        return buff.toString();
    }

    /**
     * Converts a character into a text representation.
     *
     * The returned "representation" will be of the form:<br/>
     *
     * <pre>{@code     "'ch'=charHex(ch)"}</pre>
     *
     * Where the quoted {@code ch} is represented by its "name" or "escape
     * sequence" when it is an expected control character.
     *
     * @param ch Character to convert.
     *
     * @return String containing a text representation of {@code ch}.
     *
     ***********************************************************************
     */
    public static String charRep(char ch)
    {
        StringBuilder buff = new StringBuilder();

        buff.append("'");
        switch (ch)
        {
        case '\u000b':
            buff.append("vt");
            break;
        case '\t':
            buff.append("\\t");
            break;
        case '\b':
            buff.append("\\b");
            break;
        case '\n':
            buff.append("\\n");
            break;
        case '\r':
            buff.append("\\r");
            break;
        case '\f':
            buff.append("\\f");
            break;
        default:
            buff.append(ch);
            break;
        }
        buff.append("'=");
        buff.append(charHex(ch));

        return buff.toString();
    }

    private Character getNewCode(Sequence<Character> codeGen)
    {
        Character code = codeGen.next();

        if (mCode2CharMap.containsKey(code) || (mBadCharSet.contains(code)))
        {
            final Character firstCode = code;

            do
            {
                code = codeGen.next();
                if (firstCode == code)
                {
                    throw new RuntimeException(
                        "Failed to find unique new char code.");
                }
            } while (mCode2CharMap.containsKey(code)
                     || (mBadCharSet.contains(code)));
        }
        if ((' ' > code) && (0 != (DBG_CM_SETUP & DBG_CM_BLD_MAPS)))
        {
            System.out.println(
                "Using Ctl-code: 0x" + charHex(code)
                );
        }
        return code;

    } /* getNewCode */

    /**
     * Generates a set of character mapping overloads
     *
     * @param overloadList List of characters that "overload" the first
     *      character in the list.
     *
     * @param codeGen Sequence for Characters to use for generating
     *      mapped codings; preferebly a random sequence.
     *
     ***********************************************************************
     */
    private void addOverloads(
        final List<Character> overloadList,
        Sequence<Character> codeGen)
    {
        ListIterator<Character> it = overloadList.listIterator();
        Character overloadCh = it.next();

        if (0 != (DBG_CM_SETUP & DBG_CM_BLD_MAPS))
        {
            System.out.println(
                "  Overloading: " + charRep(overloadCh)
                );
        }
        if (!mValidCharSet.contains(overloadCh))
        {
            throw new RuntimeException(
                "Cannot overload invalid character '"
                + overloadCh.toString()
                + "'.");
        }
        String msgPfx = 
            "Invalid attempt to overload '"
            + overloadCh.toString()
            + "' with ";

        while (it.hasNext())
        {
            Character thisChar = it.next();
            if (mBadCharSet.contains(thisChar))
            {
                throw new RuntimeException(
                    msgPfx
                    + "Bad-Char '"
                    + thisChar.toString()
                    + "'.");
            }
            else if (mChar2CodeMap.containsKey(thisChar))
            {
                if (mValidCharSet.contains(thisChar))
                {
                    throw new RuntimeException(
                        msgPfx
                        + "valid character '"
                        + overloadCh.toString()
                        + "'.");
                }
                else
                {
                    throw new RuntimeException(
                        msgPfx
                        + "previously used character '"
                        + overloadCh.toString()
                        + "'.");
                }
            }
            addEntry(thisChar, overloadCh, codeGen);
        }
        mOverloadsMap.put(
            overloadCh, new SeqCollectionOrd<Character>(overloadList));

    } /* addOverloads */

    private int mDbgCnt = 0;
    /**
     * Sets the number of Debug character transforms to report during
     * the next decode or encode call.
     *
     * @param val Value for the count.
     *
     ***********************************************************************
     */
    public void setDbgCnt(int val)
    {
        mDbgCnt = val;
        if (0 != (DBG_CM_SETUP & DBG_CM_PUB_ENC_DEC))
        {
            System.out.println(
                "CM.setDbgCnt(" + Integer.toString(val) + ")");
        }
    }

    /**
     * Decodes a given 'code' character to its unmapped character.
     *
     * @param ch Character to decode (un-map)
     * @return Character that the given character should be replaced with.
     *
     ***********************************************************************
     */
    public Character decode(char ch)
    {
        if (!mCode2CharMap.containsKey(ch))
        {
            throw new RuntimeException(
                "No decoding found for '" + Character.toString(ch) + "'.");
        }
        Character result = mCode2CharMap.get(ch);
        if (0 != (DBG_CM_SETUP & DBG_CM_PUB_ENC_DEC))
        {
            if (0 < mDbgCnt)
            {
                --mDbgCnt;
                System.out.println(
                    "  CM.dec: " + charRep(ch) + "->" + charRep(result)
                    );
            }
        }
        return result;
    } /* decode */

    /**
     * Obtains the coding character to replace a given character with.
     *
     * @param ch Character to encode.
     * @return Character to replace the given character with.
     *
     ***********************************************************************
     */
    public Character encode(char ch)
    {
        Character result = null;
        Character keyCh = ch;

        if (mOverloadsMap.containsKey(ch))
        {
            keyCh = mOverloadsMap.get(ch).next();
        }
        if (mChar2CodeMap.containsKey(keyCh))
        {
            result = mChar2CodeMap.get(keyCh);
        }
        else
        {
            StringBuilder buff = new StringBuilder();

            buff.append("No encoding found for ");
            buff.append(charRep(ch));

            if (0 != keyCh.compareTo(ch))
            {
                buff.append("->");
                buff.append(charRep(keyCh));
            }
            throw new RuntimeException(buff.toString());
        }
        if (0 != (DBG_CM_SETUP & DBG_CM_PUB_ENC_DEC))
        {
            if (0 < mDbgCnt)
            {
                --mDbgCnt;
                StringBuilder buff = new StringBuilder();

                buff.append("  CM.enc: ");
                buff.append(charRep(ch));
                buff.append("->");

                if (0 != keyCh.compareTo(ch))
                {
                    buff.append(charRep(keyCh));
                    buff.append("->");
                }
                buff.append(charRep(result));
                System.out.println(buff.toString());
            }
        }
        return result;

    } /* encode */

    /**
     * Decodes all characters in a given String to their unmapped
     *      characters.
     *
     * @param str String to decode
     * @return String with all characters decoded.
     *
     ***********************************************************************
     */
    public String decode(final String str)
    {
        StringBuilder result = new StringBuilder(str.length());

        for (char ch : str.toCharArray())
        {
            result.append(decode(ch));
        }
        return result.toString();

    } /* decode */

    /**
     * Encodes all characters in a given String with their replacement
     *      "code" characters.
     *
     * @param str String to encode (re-map)
     * @return String with all characters encoded.
     *
     ***********************************************************************
     */
    public String encode(final String str)
    {
        StringBuilder result = new StringBuilder(str.length());

        for (char ch : str.toCharArray())
        {
            result.append(encode(ch));
        }
        return result.toString();

    } /* encode */
}
