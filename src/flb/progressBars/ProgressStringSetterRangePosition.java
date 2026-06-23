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

import javax.swing.JProgressBar;

/**
 * Abstraction for {@link ProgressStringSetter} that generates the string
 * from position in a zero-based range.  This eliminated the need for
 * implementations to perform operations common to many implementations.
 *
 ***************************************************************************
 */
public abstract class ProgressStringSetterRangePosition
    implements ProgressStringSetter
{
    /**
     * Default constructor for class ProgressStringSetterRangePosition
     *
     ***********************************************************************
     */
    public ProgressStringSetterRangePosition()
    {
        // nothing needed here
    } /* ProgressStringSetterRangePosition */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    public void setProgressString(JProgressBar progBar)
    {
        final int min = progBar.getMinimum();
        final int range = progBar.getMaximum() - min;
        final int progVal = progBar.getValue();
        final int pos = progVal - min;
        final String progStr = genString(range, pos);

        //boolean gt100 = progVal > 100;

        progBar.setStringPainted(null != progStr);
        progBar.setString(progStr);
        /*
        System.out.println(
            "Pssrp isp=" + Boolean.toString(progBar.isStringPainted())
            + ", ps='" + progStr + "'");
        if (0 > --dbgCnt)
        {
            dbgCnt += 3;
            throw new RuntimeException("Temporary debug quit");
        }
        //*/
    } /* setProgressString */

    //private int dbgCnt = 5;
    /*
      | max | min | rng | pos
      |-----+-----+-----+-----
      | 105 |   5 | 100 | 0..100
      | 105 |  -5 | 110 | 0..110
      |  -5 | -105| 100 | 0..100
      | 100 | -100| 200 | 0..200
     */

    /**
     * Method that generates the "progress string" based upon position in
     * zero-based range.
     *
     * @param range Maximum value above zero that pos may contain.
     *
     * @param pos Position of progress within the given range.
     *
     * @return String to set as progress-string.  May be null or empty.
     *
     ***********************************************************************
     */
    protected abstract String genString(int range, int pos);
}
