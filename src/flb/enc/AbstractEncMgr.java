/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250210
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

//import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Object to manage the encoding and decoding encrypted file content.
 * <p>
 *
 * Password controlled documents need to be encrypted in some manner based
 * on a user-provided password. Implementations of this class are expected
 * convert a document string into its encrypted form, and decrypt that form
 * back into the original string.
 *
 * </p><p>
 *
 * There is a further possibility that different "schemes" may require
 * identification.  Therefore, an additional ID is provided for, in case it
 * is needed.
 *
 * </p><p>
 *
 * There is a further complication when using {@link flb.enc.AsciiSub} in
 * that the list of control characters in use by the document must be known
 * in order to properly configure the instance of that class.  Therefore,
 * those characters are also required as an argument to the {@link #encrypt}
 * method.   It is up to the implementation to decide if that argument is
 * used or not.
 *
 * </p><p>
 *
 * There is a further problem that encryption steps can add up to a lot of
 * processing.  That can make it necessary to provide the user with an
 * indication of "progress" during the execution of both the
 *
 * {@link #encrypt} and {@link #decrypt} methods.
 *
 * </p>
 ***************************************************************************
 */
public abstract class AbstractEncMgr //implements StepMgr
{
    /**
     * Implementation identifier.
     */
    private final int mImplementationID;
    /**
     * Implementation identifier associated with decrypted file content.
     */
    protected int mFileImplementationID;

    /**
     * Constructor for class AbstractEncMgr
     *
     * @param id Integer identifier for the "scheme" that this manager
     *      implements.
     *
     ***********************************************************************
     */
    protected AbstractEncMgr(int id)
    {
        mImplementationID = id;
        mFileImplementationID = id;
    } /* AbstractEncMgr */

    /**
     * Decrypts file content using the given password.
     *
     * @param fileContent List of bytes read from an encrypted file.
     * @param pwd String containing the password to use to decrypt the file.
     * @return String containing the decrypted content.
     * @throws EncTransformException when the file fails decryption.
     *
     ***********************************************************************
     */
    public abstract String decrypt(List<Byte> fileContent, final String pwd)
        throws EncTransformException;

    /**
     * Encrypts document content using the given password.
     * <p>
     *
     * When an application improves its encryption scheme over time, it may
     * be required that the original encryption scheme be used when saving
     * an unmodified document in a different file.  Therefore, this method
     * accepts arguments that allow it to determine if either the document
     * or password have been changed in order to allow it to reuse the
     * original scheme when that is expected by the implementation.
     *
     * </p>
     * @param docStr String containing the document to encrypt.
     *
     * @param usedCtlChars Set containing all ASCII control
     *      characters that might be used in the docStr.
     *
     * @param isModified Set true if the document was modified after loading.
     * @param pwd String containing the password to use to encrypt the file.
     * @return List of bytes representing the encrypted document.
     * @throws EncTransformException if the encryption fails.
     *
     ***********************************************************************
     */
    public abstract List<Byte> encrypt(
        String docStr,
        Set<Character> usedCtlChars,
        boolean isModified,
        final String pwd)
        throws EncTransformException;
}
