/**
 * Copyright (C) 2026 Francis L. Belliveau
 *
 * @author Francis L. Belliveau
 * @since 20260917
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
package flb.tests;

//import flb.seq.LinearCongruantialGen;

/**
 * Enumeration of available {@link flb.seq.LinearCongruentialGen} (LCG) types.
 *
 ***************************************************************************
 */
public enum LcgTypeEnum
{
    /** LCG type is {@link flb.seq.LinearCongruentialGen} */
    Normal,
    /** LCG type is {@link flb.seq.LinCongGenMinDist} */
    MinDist,
    /** LCG type is {@link flb.seq.LinCongGenSubRanged} */
    SubRanged
    ;
    /**
     * Default constructor for class LcgTypeEnum; no parameters needed.
     *
     ***********************************************************************
     */
    LcgTypeEnum()
    {
        // nothing needed here
    } /* LcgTypeEnum */
}
