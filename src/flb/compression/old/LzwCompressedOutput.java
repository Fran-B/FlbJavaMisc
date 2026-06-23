/**
 *
 * Copyright (C) 2026 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20260129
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
package flb.compression.old;

import flb.util.SmallIntPacker;

/**
 * Specialized bit-packing output handler for use by the LZW compression
 * process.
 *
 * <p>
 *
 * During LZW compression, there is a desire to vary the number of output
 * bits per value as the need arises.  Delaying this until need requires
 * that each value be checked to know when a size increase is needed.  This
 * class incorporates that check into the {@link add} method so that the
 * compression method can easily add output in multiple locations.
 *
 * </p><p>
 *
 * This class also takes control of the {@link LzwSizeIncAccum} instance
 * since that may be needed multiple times when a code it output.  The final
 * need to for the output stream to know when to return to "minimal bit
 * output" in order to stay synchronized with remainder of the algorithm.
 * Therefore, this adds a {@link #reset} method that also resets the
 * 
 * {@link LzwSizeIncAccum} thus reducing the burden on the compression
 * algorithm.
 *
 * </p>
 ***************************************************************************
 */
public class LzwCompressedOutput extends SmallIntPacker
{
    private final LzwSizeIncAccum mSizeIncAccum;
    private final boolean DBG_PACK = false;

    /**
     * Constructor for class LzwCompressedOutput
     *
     * @param sizeIncAccum {@link LzwSizeIncAccum} to use during compression.
     *
     ***********************************************************************
     */
    public LzwCompressedOutput(LzwSizeIncAccum sizeIncAccum)
    {
        super(sizeIncAccum.getInitCodeBitCount());
        mSizeIncAccum = sizeIncAccum;
        if (DBG_PACK)
        {
            System.out.println(
                "\nPack starting at "
                + Integer.toString(mSizeIncAccum.getInitCodeBitCount()));
        }
    } /* LzwCompressedOutput */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public void add(int value)
    {
        boolean dbgAccum = false;

        while (mSizeIncAccum.isStepRequiredForCode(value))
        {
            if (DBG_PACK)
            {
                System.out.println(
                    "    pack.+("
                    + Integer.toHexString(mSizeIncAccum.getStepCode())
                    + "); size="
                    + Integer.toString(mSizeIncAccum.getCodeBitCount())
                    + "++");
            }
            //dbgAccum = true;
            setDebugEnabled(dbgAccum);
            super.add(mSizeIncAccum.getStepCode());
            incrementSigBitCount();
        }
        if (DBG_PACK)
        {
            System.out.println(
                "  pack.add("
                + Integer.toHexString(value)
                + "); size = "
                + Integer.toString(mSizeIncAccum.getCodeBitCount()));
        }
        super.add(value);
        setDebugEnabled(dbgAccum);
    } /* add */

    /**
     * Increments the Significant-Bit-Count for both the "accumulator" and
     * "packer".
     *
     ***********************************************************************
     */
    protected void incrementSigBitCount()
    {
        mSizeIncAccum.increment();
        this.setSigBitCount(mSizeIncAccum.getCodeBitCount());
    }

    /**
     * Resets the {@link LzwSizeIncAccum} and {@link SmallIntPacker} back
     * to the initial number of significant output bits.
     *
     ***********************************************************************
     */
    public void reset()
    {
        // place reset signal in output
        while (!mSizeIncAccum.isAtMaxStepCode())
        {
            super.add(mSizeIncAccum.getStepCode());
            incrementSigBitCount();
        }
        super.add(mSizeIncAccum.getStepCode());

        mSizeIncAccum.reset();
        this.setSigBitCount(mSizeIncAccum.getCodeBitCount());
        if (DBG_PACK)
        {
            System.out.println(
                "pack.reset("
                + Integer.toString(mSizeIncAccum.getCodeBitCount())
                + ")");
        }

    } /* reset */
}
