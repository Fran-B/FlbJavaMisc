/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250416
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

import java.util.List;

/**
 * Encoding step interface that must be implemented, by an "encoding step", to
 * supply information required by an {@link EncStepByteInsert} encoding step
 * to insert bytes into the encoded information.
 *
 * <p>
 *
 * This interface must be implemented by any encoding step that needs to
 * insert bytes into the encoded data for use by its decoding process.  It
 * is up to the {@link AbstractEncMgr} implementation to add a properly
 * instantiated {@link EncStepByteInsert} step into its encoding script at
 * some point after the step that implements this interface.  Note that the
 * two interdependant steps need not be immediately sequenial.  Thus the
 * locations of the inserted bytes is further obscurred by not knowing where
 * any needed insertion steps are executed within the overall process.
 *
 * </p>
 ***************************************************************************
 */
public interface ByteInsertInfoSource
{
    /**
     * Determines if the inserted byte count also needs to be inserted.
     *
     * @return True if the inserted byte count also needs to be inserted.
     *
     ***********************************************************************
     */
    public boolean isCountInsertNeeded();

    /**
     * Determines the number of bytes that the associated
     * 
     * {@link EncStepByteInsert} must insert/extract.
     *
     * <p>
     *
     * When {@link #isCountInsertNeeded} returns false, the decode process
     * needs this to determine the number of bytes to extract from the byte
     * list being decoded.  The encode process will also call this and
     * validate it against the length of the list returned by the
     *
     * {@link getBytesToInsert} method.
     *
     * </p>
     * @return The number of bytes being inserted or extracted.
     *
     * @throws EncTransformException when the implementation logic detects
     *      something wrong.
     *
     ***********************************************************************
     */
    public int getByteInsertionCount()
        throws EncTransformException;

    /**
     * Used by encode process to obtain the bytes to insert.
     *
     * @return List of bytes to insert.
     *
     * @throws EncTransformException when list length does not match the
     *      value returned by the {@link #getByteInsertionCount} method.
     *
     ***********************************************************************
     */
    public List<Byte> getBytesToInsert()
        throws EncTransformException;

    /**
     * Sets the number of bytes inserted during a decode process.
     *
     * This method is only called when {@link #isCountInsertNeeded} returns
     * true.  It is guaranteed to be called before the
     * 
     * {@link #setExtractedBytes} method is called.  This allows the
     * associated encoding step to determine how to spread the extracted
     * bytes within its member data.
     *
     * @param val Integer number of bytes being extracted by decode process.
     *
     * @throws EncTransformException when something seems wrong.
     *
     ***********************************************************************
     */
    public void setByteInsertionCount(int val) throws EncTransformException;

    /**
     * Sets the values of the inserted bytes extracted during the decode
     * process.
     *
     * @param byteList List of bytes that were obtained.
     *
     * @throws EncTransformException when something seems wrong.
     *
     ***********************************************************************
     */
    public void setExtractedBytes(List<Byte> byteList)
        throws EncTransformException;
}
