/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251213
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
package flb.data;

/**
 * Interface for an enumeration with a string representation that differs
 * from its "name".
 *
 * <p>
 *
 * There are a number of instances where an interface needs to use
 * enumerated values with string representations that differ from that
 * returned by the standard {@link Enum#name} method.  There are certainly
 * cases where a user interface would prefer to use a string representation
 * that is not valid as an enumeration member.
 *
 * 
 * </p><p>
 * 
 * This interface defines a method that allows a different string to be
 * used.  Enumerations being used where this interface is required, but find
 * the result of the {@link Enum#name} method adequate, need simply use that
 * for the implementation of said method.
 * 
 * </p><p>
 * 
 * This interface also provides a static "lookup" method for converting a
 * "string representation" into its enumeration member value.  Thus a
 * conversion from the representation string can be easily implemented.  An
 * implementation also exists that ignores case in for cases where that
 * makes sense when interfacing with a user.
 *
 * </p>
 ***************************************************************************
 */
public interface StringRepresentedEnum
{
    /**
     * Gets the String representation of this enumeration instance.
     * 
     * @return The String representation of this enumeration instance.
     *
     ***********************************************************************
     */
    public String getRepresentationString();

    /**
     * Method to "look-up" the enum member with a given representation
     * string within an array of {@link StringRepresentedEnum} instances.
     *
     * This method allows an enumeration that implements this interface, to
     * implement a similar static lookup method by passing the result of its
     * static values() method to this lookup method.
     *
     * @param <T> Type of {@link StringRepresentedEnum} values to search and
     *      return.
     *
     * @param repStr Representation-String to search for among the values.
     * @param values Array of enumeration values to search.
     *
     * @return Instance from the array or null when no matching instance 
     *      exists.
     *
     ***********************************************************************
     */
    public static <T extends StringRepresentedEnum>
        T lookupEnumValue(String repStr, T[] values)
    {
        T result = null;

        for (T thisId : values)
        {
            if (repStr.equals(thisId.getRepresentationString()))
            {
                result = thisId;
                break;
            }
        }
        return result;
    } /* lookupEnumValue */

    /**
     * Method to "look-up" the enum member with a given representation
     * string within an array of {@link StringRepresentedEnum} instances
     * while ignoring case.
     *
     * <p>
     *
     * This method allows an enumeration that implements this interface, to
     * implement a similar static lookup method by passing the result of its
     * static values() method to this lookup method.
     *
     * </p>
     *
     * @param <T> Type of {@link StringRepresentedEnum} values to search and
     *      return.
     *
     * @param repStr Representation-String to search for among the values.
     * @param values Array of enumeration values to search.
     *
     * @return Instance from the array or null when no matching instance 
     *      exists.
     *
     ***********************************************************************
     */
    public static <T extends StringRepresentedEnum>
        T lookupEnumValueIgnoreCase(String repStr, T[] values)
    {
        T result = null;

        for (T thisId : values)
        {
            if (repStr.equalsIgnoreCase(thisId.getRepresentationString()))
            {
                result = thisId;
                break;
            }
        }
        return result;
    } /* lookupEnumValueIgnoreCase */
}
