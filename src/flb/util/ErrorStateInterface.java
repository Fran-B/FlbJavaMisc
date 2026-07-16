/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author FLB
 * @since 20260712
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
package flb.util;

/**
 * This interface is useful where an object contains methods that may
 * produce errors that one does not want to handle by exception.  The
 * concept is that each action may cause the state of the object to be in an
 * "error state".  This interface allows using logic to deal with that error.
 *
 * @see ErrorCollector
 *
 ***************************************************************************
 */
public interface ErrorStateInterface
{
    /**
     * Used by methods that do not want to operate if an error currently
     * exists.
     *
     * @throws IllegalStateException When {@link #isInErrorState} returns
     *      true.
     *
     ***********************************************************************
     */
    public default void assertNoError() throws IllegalStateException
    {
        if (isInErrorState())
        {
            throw new IllegalStateException(
                "Unable to proceed due to prior error; " + getErrorMsg());
        }
    } /* assertNoError */

    /**
     * Clears the current error if one exists.
     *
     ***********************************************************************
     */
    public void clearError();

    /**
     * Gets the current error if one exists.
     *
     * @return {@link String} containing the current error.
     *      Null where there is none.
     *
     ***********************************************************************
     */
    public String getErrorMsg();

    /**
     * Determines if this has an error to be handled.
     *
     * @return True when an error currently exists; false when not.
     *
     ***********************************************************************
     */
    public boolean isInErrorState();

    /**
     * Sets the current error message.
     *
     * @param msg {@link String} containing the message for the error.
     *
     ***********************************************************************
     */
    public void setError(String msg);

    /**
     * Obtains any error that currently exists, clears it and then returns
     * said error.
     *
     * @return {@link String} containing the error that existed when this
     *      was called.  Null where there was none.
     *
     ***********************************************************************
     */
    public default String getAndClearError()
    {
        String result = getErrorMsg();
        clearError();
        return result;
    } /* getAndClearError */

    /**
     * Sets the current error message to the gven exception string.
     *
     * @param ex {@link Exception} representing the error to set.
     *
     ***********************************************************************
     */
    public default void setError(Exception ex)
    {
        setError(ex.toString());
    } /* setError */
}
