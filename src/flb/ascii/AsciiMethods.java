/**
 *
 * Copyright (C) 2023 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20231227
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

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Utility methods for manipulating ASCII character strings.
 *
 ***************************************************************************
 */
public interface AsciiMethods
{
    /** Charset implementation for ASCII characters */
    public static final Charset ASCII_CHARSET = Charset.forName("US-ASCII");
    
    //public static final byte FULL_MASK = 0x7F; // ASCII Delete char


    /**
     * Method to convert a collection of Byte instances of ASCII characters
     * into an ASCII string.
     *
     * @param bytes Collection of Byte instances to convert.
     *
     * @return String containing the converted characters.
     *
     ***********************************************************************
     */
    public static String byteCollectionToStr(Collection<Byte> bytes)
    {
        byte[] byteArray = new byte[bytes.size()];
        int index = 0;

    
        for (Byte thisByte : bytes)
        {
            byteArray[index] = thisByte;
            ++index;
        }
        return new String(byteArray, ASCII_CHARSET);
    } /* byteCollectionToStr */

    /**
     * Method to convert an ASCII string into a list of bytes.
     *
     * @param str String to convert.
     *
     * @return List of bytes containing the character information.
     *
     ***********************************************************************
     */
    public static List<Byte> strToByteList(final String str)
    {
        List<Byte> result = new ArrayList<Byte>();
        byte[] charBytes = str.getBytes(ASCII_CHARSET);

        for (byte thisByte : charBytes)
        {
            result.add(thisByte);
        }
        return result;

    } /* strToByteList */

    /**
     * Determines if a given character is a valid ASCII character.
     *
     * @param ch Char to check.
     *
     * @return True is the given character is a valid ASCII character,
     *      false otherwise.
     *
     ***********************************************************************
     */
    public static boolean isValidAsciiChar(char ch)
    {
        boolean result = !((0 > ch) || (0x7F < ch));

        return result;

    } /* isValidAsciiChar */

    /**
     * Determines if a given character is an ASCII "control" character.
     * <p>
     *
     * ASCII control characters are non-printing characters used to control
     * devices like printers, terminals, and other hardware. They are
     * designed to give instructions to devices rather than display
     * characters.  The most used control character is the NewLine character
     * represented as '\n' in Java.
     *
     * </p>
     * @param ch Char to check.
     *
     * @return True is the given character is a valid ASCII character,
     *      false otherwise.
     *
     ***********************************************************************
     */
    public static boolean isAsciiControlChar(char ch)
    {
        boolean result = ((' ' > ch) || (0x7F == ch));

        return result;

    } /* isAsciiControlChar */

    /**
     * Determines if a given string contains only valid ASCII characters.
     *
     * @param str String to check.
     *
     * @return True is the given string contains only valid ASCII characters,
     *      false otherwise.
     *
     ***********************************************************************
     */
    public static boolean isValidAscii(String str)
    {
        boolean result = true;

        for (char ch : str.toCharArray())
        {
            if (!isValidAsciiChar(ch))
            {
                result = false;
                break;
            }
        }
        return result;

    } /* isValidAscii */

    /**
     * Obtains the first invalid ASCII character in a given string.
     *
     * @param str String to check.
     *
     * @return Character instance for first invalid ASCII character found.
     *      Null when none are found.
     *
     ***********************************************************************
     */
    public static Character getFirstInvalidAsciiChar(String str)
    {
        Character result = null;

        for (char ch : str.toCharArray())
        {
            if (!isValidAsciiChar(ch))
            {
                result = Character.valueOf(ch);
                break;
            }
        }
        return result;

    } /* isValidAscii */

    /**
     * Locates the first invalid ASCII character in a given string starting
     * with the character at a given starting location.  Safely returns
     * "not found" when startLoc is past end of string.
     *
     * @param str String to search.
     * @param startLoc Location of the first character in the string to check.
     *
     * @return Index of the first invalid character found.
     *      Negative value when one is not found.
     *
     * @throws IndexOutOfBoundsException When the startLoc argument is
     *      negative.
     *
     ***********************************************************************
     */
    public static int locateInvalidAsciiChar(String str, int startLoc)
    {
        int result = -1;

        for (int i = startLoc; i < str.length(); ++i)
        {
            if (!isValidAsciiChar(str.charAt(i)))
            {
                result = i;
                break;
            }
        }
        return result;
    } /* locateInvalidAsciiChar */

    /**
     * Locates the first ASCII control character in a given string starting
     * with the character at a given starting location.  Safely returns
     * "not found" when startLoc is past end of string.
     *
     * @param str String to search.
     * @param startLoc Location of the first character in the string to check.
     *
     * @return Index of the first invalid character found.
     *      Negative value when one is not found.
     *
     * @throws IndexOutOfBoundsException When the startLoc argument is
     *      negative.
     *
     ***********************************************************************
     */
    public static int locateAsciiControlChar(String str, int startLoc)
    {
        int result = -1;

        for (int i = startLoc; i < str.length(); ++i)
        {
            if (isAsciiControlChar(str.charAt(i)))
            {
                result = i;
                break;
            }
        }
        return result;
    } /* locateAsciiControlChar */

    /**
     * Obtains a string representation for a character.
     * <p>
     *
     * This method functions for any valid Java char value.  It exists here
     * as a convenience for when either {@link #isValidAsciiChar} or
     * {@link #isValidAscii} return false.
     *
     * </p>
     * @param ch Char to be reprersented.
     *
     * @return String describing the given char.
     *
     ***********************************************************************
     */
    public static String charRepString(char ch)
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
            if (' ' <= ch)
            {
                buff.append(ch);
            }
            break;
        }
        buff.append("'");
        for (int i = buff.length(); i < 5; ++i)
        {
            buff.append(' ');
        }
        buff.append("= 0x");

        String hexStr = Integer.toHexString(ch);
        for (int i = hexStr.length(); i < 4; ++i)
        {
            buff.append('0');
        }
        buff.append(hexStr);

        return buff.toString();
    } /* charRepString */
}
