/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250504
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
package flb.enc;

/**
 * Interface for a object that can supply a CRC pattern of given size.
 *
 * The use of this interface solves a problem of which pattern should be
 * used by {@link EncStepCheckVals} instance during the decode process.
 *
 ***************************************************************************
 */
public interface CrcPatternSupplier
{
    /**
     * Gets the CRC generator pattern to use for the size given as a number
     * of bytes.
     *
     * @param crcByteCount Number of CRC bytes the pattern must generate.
     *
     * @return Pattern to use during CRC generation.
     *
     * @throws EncTransformException when the given crcByteCount is invalid.
     *
     ***********************************************************************
     */
    public int getCrcPattern(int crcByteCount)
        throws EncTransformException;

}
