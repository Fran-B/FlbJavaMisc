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

import flb.util.Formatting;

/**
 * {@link ProgressStringSetterRangePosition} implementation that displays a
 * "percent complete" value.
 *
 *
 *
 ***************************************************************************
 */
public class ProgressStringSetterPercent
    extends ProgressStringSetterRangePosition
{
    /**
     * Default constructor for class ProgressStringSetterPercent
     *
     ***********************************************************************
     */
    public ProgressStringSetterPercent()
    {
        // nothing needed here
    } /* ProgressStringSetterPercent */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    protected String genString(int range, int pos)
    {
        double pct = 100.0 * ((double)pos / (double)range);
        int wantDecCnt = 0;
        int intVal = 0;

        if (1000 <= range)
        {
            // truncate at 2 decimal places
            wantDecCnt = 2;
        }
        else if (100 < range)
        {
            // truncate at 1 decimal place
            wantDecCnt = 1;
        }
        StringBuilder buff = new StringBuilder();
        
        buff.append(Formatting.formatDbl(pct, wantDecCnt));
        buff.append('%');
        /*
        System.out.println("Pssp: pct=" + Double.toString(pct));
        //*/

        return buff.toString();
    } /* genString */
}
