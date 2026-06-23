/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251221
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
 * Generic data access object for a single {@link GenericDataValueDbl}
 *
 * This does not support a list because it is possible for a list to contain
 * different types of generic values and there has yet to be a need for such
 * a boolean accessor.  It is entirely possible for this implementation to
 * be expanded in order to support a list of bollean values, but that has
 * been left for the future.
 *
 ***************************************************************************
 */
public class GenericDataAccessorDbl extends GenericDataAccessor
{
    private final boolean mBeStrict;

    /**
     * Basic constructor for class GenericDataAccessorDbl
     *
     * @param keyStr String to use as key for accessing data value.
     *
     * @param beStrict Set true to use "strict" data value conversion,
     *      false otherwise.
     *
     * @see GenericDataValue for details regarding the concept of
     *      "strict" data value conversion.
     *
     ***********************************************************************
     */
    public GenericDataAccessorDbl(String keyStr, boolean beStrict)
    {
        super(keyStr, false);
        mBeStrict = beStrict;

    } /* GenericDataAccessorDbl */

    /**
     * Constructor for class GenericDataAccessorDbl using enum key.
     *
     * @param key {@link StringRepresentedEnum} whose representation
     *      string should be used as the data key.
     *
     * @param beStrict Set true to use "strict" data value conversion,
     *      false otherwise.
     *
     * @see GenericDataValue for details regarding the concept of
     *      "strict" data value conversion.
     *
     ***********************************************************************
     */
    public GenericDataAccessorDbl(StringRepresentedEnum key, boolean beStrict)
    {
        this(key.getRepresentationString(), beStrict);
    } /* GenericDataAccessorDbl */

    /**
     * Gets the {@link GenericDataValue} stored in the given container
     * and returns the result of its {@link GenericDataValue#getDbl} method.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     * @return The double that the value stored in the given container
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
    public double getDblValue(GenericDataContainer container)
        throws RuntimeException, NullPointerException
    {
        return getGenericValue(container).getDbl(mBeStrict);
    } /* getDblValue */

    /**
     * Sets the double value stored in the given container.
     *
     * @param dblVal Double value to set.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     ***********************************************************************
     */
    public void setDblValue(
        double dblVal, GenericDataContainer container)
    {
        this.setValue(new GenericDataValueDbl(dblVal), container);
    } /* setDblValue */
}
