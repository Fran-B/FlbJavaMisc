/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251018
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
package flb.progressBars;

/**
 * {@link ProgressStringSetterRangePosition} implementation that displays a
 * count-down to zero.
 *
 ***************************************************************************
 */
public class ProgressStringSetterRemainder
    extends ProgressStringSetterRangePosition
{
    private final String mSuffix;

    /**
     * Default constructor for class ProgressStringSetterRemainder that only
     * displays the count-down amount.
     *
     ***********************************************************************
     */
    public ProgressStringSetterRemainder()
    {
        this("");
    } /* ProgressStringSetterRemainder */

    /**
     * Constructor for class ProgressStringSetterRemainder that provides a
     * "suffix" to append after the count-down amount.
     *
     * <p>
     *
     * Note that no space is automatically placed between the value and the
     * suffix so one must be included when appropriate.
     *
     * </p>
     * @param suffix String to append to the remaining amount; may be null.
     *
     ***********************************************************************
     */
    public ProgressStringSetterRemainder(String suffix)
    {
        mSuffix = ((null == suffix) ? "" : suffix);

    } /* ProgressStringSetterRemainder */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    protected String genString(int range, int pos)
    {
        StringBuilder buff = new StringBuilder();

        buff.append(Integer.toString(range - pos));
        buff.append(mSuffix);

        return buff.toString();
    } /* genString */
}
