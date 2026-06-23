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
 * Abstraction for a step in an encoding process.
 * <p>
 *
 * Using a variety of "steps" to define a process allows an
 *
 * {@link AbstractEncMgr} implementation to create a more randomized process.
 * Looking at the requirements of that class one should note that:
 *
 * </p>
 * <ul>
 *   <li>
 *     The {@link AbstractEncMgr#encrypt} process takes a String as input
 *     and returns a List of Byte instances.
 *   </li>
 *   <li>
 *     Whereas the reverse {@link AbstractEncMgr#decrypt} process takes a
 *     List of Byte instances as input and returns a String.
 *   </li>
 * </ul>
 * <p>
 *
 * Since one process is the reverse of the other, the list of "script steps"
 * will need to be executed in either order and the first step in the
 * "forward" direction will need to implement an interface identical to that
 * of those {@link AbstractEncMgr} methods identified above. All other step
 * types need simply implement an interface that both accepts and returns a
 * List of Byte instances.
 *
 * </p><p>
 *
 * What this means is that all step types must implement two different
 * encrypt and decrypt methods, two of which will unconditionally throw an
 *
 * {@link UnsupportedOperationException}. Thus it is possible to create a
 * step that can be used in any location within a process by implementing
 * both method pairs.
 *
 * </p><p>
 *
 * The requirement to implement both "first/last step" and "not first/last
 * step" method pairs is eliminated by the creation of an additional layer
 * of abstract classes:<br/>
 *
 * &nbsp;&nbsp;{@link AbstractEncFirstStep} and {@link AbstractEncNextStep}
 *
 * <br/>These provide default implementations for the unneeded methods that
 * throw the exception.  Thus, each implementation need only implement the
 * two that are required by extending the appropriate mid-level abstract
 * class.
 *
 * </p>
 ***************************************************************************
 */
public abstract class AbstractEncStep
{
    private final boolean mIsFirst;

    /**
     * Constructor for class AbstractEncStep sets the {#link #isFirst} state.
     *
     * @param isFirst Set true to indicate that the "As First/Last" methods
     *      are implemented, false to indicate that only the "As Not
     *      First/Last" methods are implemented.
     *
     ***********************************************************************
     */
    protected AbstractEncStep(boolean isFirst)
    {
        mIsFirst = isFirst;
    } /* AbstractEncStep */

    /**
     * Determines if this instance represents a "first step" or not.
     *
     * @return True when this can be used as a "first step", false when it
     *      cannot.
     *
     ***********************************************************************
     */
    public boolean isFirst()
    {
        return mIsFirst;
    }

    /**
     * Called during encryption when this is the first step in the
     * encryption process.
     *
     * @param input String containing the information being encrypted.
     * @return List containing bytes resulting from this step.
     *
     * @throws EncTransformException when a transformation problem occurs.
     * @throws UnsupportedOperationException when not implemented.
     *
     ***********************************************************************
     */
    public abstract List<Byte> encAsFirst(String input)
        throws UnsupportedOperationException, EncTransformException;

    /**
     * Called last during decryption when this is the first step in the
     * encryption process.
     *
     * @param input List of bytes being decrypted.
     * @return String containing the decrypted result.
     *
     * @throws EncTransformException when a transformation problem occurs.
     * @throws UnsupportedOperationException when not implemented.
     *
     ***********************************************************************
     */
    public abstract String decAsLast(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException;

    /**
     * Called during encryption when this is not the first step in the
     * encryption process.
     *
     * @param input List of bytes to be transformed during this step.
     * @return List containing bytes resulting from this step.
     *
     * @throws EncTransformException when a transformation problem occurs.
     * @throws UnsupportedOperationException when not implemented.
     *
     ***********************************************************************
     */
    public abstract List<Byte> encAsNotFirst(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException;

    /**
     * Called during decryption when this is not the first step in the
     * encryption process.
     *
     * @param input List of bytes to be transformed during this step.
     * @return List containing bytes resulting from this step.
     *
     * @throws EncTransformException when a transformation problem occurs.
     * @throws UnsupportedOperationException when not implemented.
     *
     ***********************************************************************
     */
    public abstract List<Byte> decAsNotLast(List<Byte> input)
        throws UnsupportedOperationException, EncTransformException;
}
