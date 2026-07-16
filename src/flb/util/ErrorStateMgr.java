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
 * This manages an error-state for an object that does not wish to operate
 * using exceptions.
 *
 * Users of such objects can call a method that might create an error to be
 * handled without fear of exception.  The "state" can then be queried if an
 * error exists and handle itas desired.
 *
 ***************************************************************************
 */
public class ErrorStateMgr implements ErrorStateInterface
{
    private String mErrorMsg = null;

    /**
     * Default constructor for class ErrorStateMgr
     *
     * Creates a new manager with a clear error statte.
     *
     ***********************************************************************
     */
    public ErrorStateMgr()
    {
        // nothing needed here
    }

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void clearError()
    {
        mErrorMsg = null;
    } /* clearError */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public String getErrorMsg()
    {
        return mErrorMsg;
    } /* getErrorMsg */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public boolean isInErrorState()
    {
        return (null != mErrorMsg);
    } /* isInErrorState */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void setError(String msg)
    {
        mErrorMsg = msg;
    } /* setError */
}
