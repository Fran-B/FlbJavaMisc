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
package flb.print;

import javax.print.attribute.Attribute;
//import javax.print.attribute.AttributeSet;

import flb.data.GenericDataContainer;
//import flb.data.GenericDataValue;

/**
 * Interface for accessing a print preference in a
 * {@link GenericDataContainer}.
 *
 * All print preferences are defined as single-value data items that use
 * {@link PrintPrefsEnum} members as access keys.  The printer control
 * interfaces require sets of attributes.  This defines the interface method,
 * required of a {@link flb.data.GenericDataAccessor} implementation, in order
 * to support management of printing preferences and printing control.
 *
 ***************************************************************************
 */
public interface PrintPrefAccessor
{
    /**
     * Gets the {@link flb.data.GenericDataValue} stored in the given container,
     * converts it to the correct type, then creates the correct type of
     * {@link Attribute} and returns the result.
     *
     * Implementations are expected to check that there is a value available
     * and return null when there is not.
     *
     * @param container {@link GenericDataContainer} whose content should be
     *      accessed.
     *
     * @return The {@link Attribute} represented by the value stored in the
     *      given container; null when no value is stored.
     *
     * @throws RuntimeException When the container contains a list of
     *      values or the stored value fails the needed conversion.
     *
     ***********************************************************************
     */
    public abstract Attribute getAttribute(GenericDataContainer container);

    /*
    public static void addAttributeTo(
        AttributeSet theSet, GenericDataContainer container)
    {
        Attribute theAtt = this.getAttribute(container);
        if (null != theAtt)
        {
            theSet.add(theAtt);
        }
    } /* addAttributeTo */
    
}
