/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260617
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

import java.util.Collection;
import java.util.function.Function;
import java.util.List;

/**
 * Generic data access object for {@link GenericDataValue} instances
 * that performs automatic value transformations to/from {@link String}.
 *
 ***************************************************************************
 */
public class GenericDataAccessorString extends GenericDataAccessor
{
    private static final Function<String, GenericDataValue> mStrToValFunc =
        (t) -> new GenericDataValueString(t);
    private static final Function<GenericDataValue, String> mValToStrFunc =
        (t) -> t.getString();

    /**
     * Single-value constructor for class GenericDataAccessorString using
     * enum key.
     *
     * @param key {@link StringRepresentedEnum} whose representation
     *      string should be used as the data key.
     *
     ***********************************************************************
     */
    public GenericDataAccessorString(StringRepresentedEnum key)
    {
        this(key, false);
    } /* GenericDataAccessorString */

    /**
     * Constructor for class GenericDataAccessorString using enum key that
     * potentially supports a list-value.
     *
     * @param key {@link StringRepresentedEnum} whose representation
     *      string should be used as the data key.
     *
     * @param isList Set true for value that is a list, false for single
     *      value.
     *
     ***********************************************************************
     */
    public GenericDataAccessorString(
        StringRepresentedEnum key, boolean isList)
    {
        super(key, isList);
    } /* GenericDataAccessorString */

    /**
     * Single-value constructor for class GenericDataAccessorString using
     * string key.
     *
     * @param keyStr String to use as key for accessing data value.
     *
     ***********************************************************************
     */
    public GenericDataAccessorString(String keyStr)
    {
        this(keyStr, false);
    } /* GenericDataAccessorString */

    /**
     * Constructor for class GenericDataAccessorString using string key that
     * potentially supports a list-value.
     *
     * @param keyStr String to use as key for accessing data value.
     *
     * @param isList Set true for value that is a list, false for single
     *      value.
     *
     ***********************************************************************
     */
    public GenericDataAccessorString(String keyStr, boolean isList)
    {
        super(keyStr, isList);
    } /* GenericDataAccessorString */

    /**
     * Gets the {@link List} of {@link GenericDataValue} instances stored in
     * the given container and returns a {@link List} containing the result
     * the {@link GenericDataValue#getString} method called for each.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     * @return The {@link List} of strings that the values stored in the
     *      given container successfully convert to.
     *
     * @throws RuntimeException When a stored value fails the conversion.
     *
     * @throws NullPointerException When container does not have a value
     *      associated with this access key.  Use {@link isValueSet} to
     *      prevent this.
     *
     ***********************************************************************
     */
    public List<String> getStringList(GenericDataContainer container)
    {
        return GenericDataAccessor.convertFromGenericList(
            getList(container), mValToStrFunc);
    } /* getStringList */

    /**
     * Sets the {@link List} of string values stored in the given container
     * using {@link GenericDataAccessor#setList}.
     *
     * @param theList {@link Collection} of String values to set as the
     *      list value.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     ***********************************************************************
     */
    public void setStringList(
        Collection<String> theList, GenericDataContainer container)
    {
        setList(
            GenericDataAccessor.convertToGenericList(theList, mStrToValFunc),
            container);
    } /* setStringList */

    /**
     * Gets the {@link GenericDataValue} stored in the given container and
     * returns the result of its {@link GenericDataValue#getString} method.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     * @return The string that the value stored in the given container
     *      successfully converts to.
     *
     * @throws RuntimeException When the container contains a list of
     *      values or the stored value fails the conversion.
     *
     * @throws NullPointerException When container does not have a value
     *      associated with this access key.  Use {@link isValueSet} to
     *      prevent this.
     *
     ***********************************************************************
     */
    public String getStringValue(GenericDataContainer container)
        throws RuntimeException, NullPointerException
    {
        return getGenericValue(container).getString();
    } /* getStringValue */

    /**
     * Sets the string value stored in the given container using
     * {@link GenericDataAccessor#setValue}.
     *
     * @param stringVal String value to set.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     ***********************************************************************
     */
    public void setStringValue(
        String stringVal, GenericDataContainer container)
    {
        this.setValue(new GenericDataValueString(stringVal), container);
    } /* setStringValue */

}
