/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author FLB
 * @since 20260911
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
package flb.progressBars;

import java.util.LinkedList;
import java.util.Objects;

/**
 * {@link ProgressStringGenerator} that concatenates the results from
 * multiple such generators.
 *
 * Executes each given generator with the given input arguments.  The
 * results from each that produce a non-blank string are concatenated
 * together with a given delimiter between them.  The default delimiter is a
 * single space.
 *
 * <p>
 *
 * This also suports a prefix and a suffix for the result string that are
 * treated in the same way as the provided generators.
 *
 * </p>
 ***************************************************************************
 */
public class ProgressStringGenConcat implements ProgressStringGenerator
{
    private final LinkedList<ProgressStringGenerator> mList =
        new LinkedList<>();
    private final String mDelim;
    private String mPfx = "";
    private String mSfx = "";

    /**
     * Minimal constructor for class ProgressStringGenConcat with single
     * space as delimiter.
     *
     * @param generators Array of {@link ProgressStringGenerator} instances
     *      whose results should be concatenated. Any null instances will be
     *      ignored.
     *
     ***********************************************************************
     */
    public ProgressStringGenConcat(ProgressStringGenerator... generators)
    {
        this(" ", generators);
    } /* ProgressStringGenConcat */

    /**
     * Constructor for class ProgressStringGenConcat with specified delimiter.
     *
     * @param delim String to place between generated strings as delimiter.
     *
     * @param generators Array of {@link ProgressStringGenerator} instances
     *      whose results should be concatenated. Any null instances will be
     *      ignored.
     *
     ***********************************************************************
     */
    public ProgressStringGenConcat(
        String delim, ProgressStringGenerator... generators)
    {
        mDelim = Objects.requireNonNull(delim, "'delim' must not be null");
        for (ProgressStringGenerator thisGen : generators)
        {
            if (null != thisGen)
            {
                mList.add(thisGen);
            }
        }
    } /* ProgressStringGenConcat */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public String genString(int min, int max, int prog)
    {
        StringBuilder buff = new StringBuilder();

        if (!mPfx.isEmpty())
        {
            buff.append(mPfx);
        }
        for (ProgressStringGenerator thisGen : mList)
        {
            String thisStr = thisGen.genString(min, max, prog);
            if ((null != thisStr) && (!thisStr.trim().isEmpty()))
            {
                if (!buff.isEmpty())
                {
                    buff.append(mDelim);
                }
                buff.append(thisStr);
            }
        }
        if (!mSfx.isEmpty())
        {
            if (!buff.isEmpty())
            {
                buff.append(mDelim);
            }
            buff.append(mSfx);
        }
        return buff.toString();
    } /* genString */

    /**
     * Sets the "prefix" string to show before any generated content.
     *
     * @param pfx {@link String} to use as a prefix to any generated content.
     *
     ***********************************************************************
     */
    public void setPrefix(String pfx)
    {
        mPfx = Objects.requireNonNullElse(pfx, "");
    } /* setPrefix */

    /**
     * Sets the "suffix" string to show after any generated content.
     *
     * @param sfx {@link String} to use as a suffix to any generated content.
     *
     ***********************************************************************
     */
    public void setSuffix(String sfx)
    {
        mSfx = Objects.requireNonNullElse(sfx, "");
    } /* setSuffix */
}
