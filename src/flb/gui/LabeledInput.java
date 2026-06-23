/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260403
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
package flb.gui;

/**
 * Interface for a GUI component used to obtain a user input.
 *
 * @param <T> Type of object being input by the user.
 *
 ***************************************************************************
 */
public interface LabeledInput<T>
{
    /**
     * Gets the current value input.
     * 
     * This may return null when no input has yet to be provided.
     *
     * @return Currently available input value or null when there is none.
     *
     ***********************************************************************
     */
    public T getValue();

    /**
     * Method provided to externally set the current value as a default
     * before requesting user input.
     *
     * The default implementation throws an exception to alert implementation
     * that this should not be called.
     *
     * @param newValue Value to set as the current input value.
     *
     * @throws UnsupportedOperationException when not implemented.
     *
     ***********************************************************************
     */
    public default void setValue(T newValue)
        throws UnsupportedOperationException
    {
        throw new UnsupportedOperationException(
            "setValue not supported by this implementation");
    } /* setValue */

    /**
     * Method provided to externally modify the label due to a context change.
     *
     * The default implementation throws an exception to alert implementation
     * that this should not be called.
     *
     * @param text String to replace the current label text with.
     *
     * @throws UnsupportedOperationException when not implemented.
     *
     ***********************************************************************
     */
    public default void relabel(String text)
        throws UnsupportedOperationException
    {
        throw new UnsupportedOperationException(
            "relabel not supported by this implementation");
    } /* relabel */

    /**
     * Method provided to set the tool-tip associated with the input value
     *
     * The default implementation throws an exception to alert implementation
     * that this should not be called.
     *
     * @param text String containing the text to use as a tool-tip.
     *
     * @throws UnsupportedOperationException when not implemented.
     *
     ***********************************************************************
     */
    public default void setValueToolTip(String text)
        throws UnsupportedOperationException
    {
        throw new UnsupportedOperationException(
            "setValueToolTip not supported by this implementation");
    } /* setValueToolTip */
}
