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

import java.util.ArrayList;
import java.util.List;

/**
 * Manages list of password keys.
 * <p>
 *
 * Password controlled documents need to be encrypted in some manner based
 * on a user-provided password. Implementations of this class are expected
 * convert the password into a number of lists of bytes for use when
 * encrypting the document information.  Each separate list can then be used
 * by the encryption scheme as it sees fit.  Therefore, password managers
 * and encryption schemes are often implemented together to ensure that the
 * password manager can supply enough different keys to the encryption
 * scheme.
 *
 * </p><p>
 *
 * There is a further possibility that different "key-generation schemes"
 * may require identification.  Therefore, an additional version-id is
 * provided for in case it is needed.  The number of significant bits in
 * said ID must also be agreed upon between the application implementation
 * of this class, and that of the application's {@link AbstractEncMgr}
 * implementation.
 *
 * </p><p>
 *
 * <b><u>Note</u></b> that there may be other details that the "password"
 * and "encryption" managers must agree upon, but that is considered to be a
 * "private agreement" between the two implementations.
 *
 * </p>
 ***************************************************************************
 */
public abstract class AbstractPwdKeyListMgr
{
    /**
     * Implementation version identifier.
     */
    private int mVerId;
    /**
     * String containing the password.
     */
    private String mPasswordStr = null;
    /**
     * List of Key-Lists.
     *
     * Implementations usually implement a fixed array of keys so ArrayList
     * is used to manage the list of lists in order to allow implementations
     * the use of ensureCapacity().
     *
     * <b>Note</b> that implementations should only alter this list from
     * inside the {@link setupKeys} method.
     */
    protected ArrayList<List<Byte>> mKeyList = new ArrayList<List<Byte>>();

    /**
     * Constructor for class AbstractPwdKeyListMgr
     *
     * Providing a null or empty password will create an empty manager that
     * needs to have the password set.
     *
     * @param verId Version integer identifier for the "scheme" that this
     *      manager implements.
     *
     * @param pwdStr String containing the password.
     *
     * @throws EncTransformException When the supplied password is not null
     *      and something goes wrong with key encoding.
     *
     ***********************************************************************
     */
    protected AbstractPwdKeyListMgr(int verId, String pwdStr)
        throws EncTransformException
    {
        mVerId = validatedVersionId(verId);
        if (null != pwdStr)
        {
            setPwd(pwdStr);
        }
    } /* PwdKeyListMgr */

    /**
     * Determines if the password has been set.
     *
     * @return True if password has been set, false otherwise,
     *
     ***********************************************************************
     */
    public boolean isSet()
    {
        return ((null != mPasswordStr) && (!mPasswordStr.isEmpty()));
    } /* isSet */

    /**
     * Determines if a given password equals this password.
     * <p>
     *
     * This will will always return false if either this password, or the
     * given one, is null or empty.  Therefore, false will always be
     * returned when {@link #isSet()} returns false.
     *
     * </p>
     * @param pwdStr String containing the password.
     * @return True if passwords are equal, false otherwise,
     *
     ***********************************************************************
     */
    public boolean isPwdEqual(String pwdStr)
    {
        boolean result = false;

        if (isSet() && (null != pwdStr) && (!pwdStr.isEmpty()))
        {
            result = (0 == mPasswordStr.compareTo(pwdStr));
        }
        return result;
    } /* isSet */

    /**
     * Gets the password string.  Will return null when not set.
     *
     * @return Currently set password.
     *
     ***********************************************************************
     */
    public final String getPwd()
    {
        return mPasswordStr;
    } /* getPwd */

    /**
     * Gets the implementation version identifier to use.
     *
     * @return The implementation version identifier to use.
     *
     ***********************************************************************
     */
    public int getVerId()
    {
        return mVerId;
    } /* getVerId */

    /**
     * Sets the current password.
     *
     * Supplying an empty, or null, password will unset the password.
     * Therefore, a null password will not throw an exception.
     * Setting a different password will also clear the current set of keys.
     *
     * @param pwdStr String containing the password.
     *
     ***********************************************************************
     */
    public void setPwd(String pwdStr)
    {
        String newPwd = "";
        if (null != pwdStr)
        {
            newPwd = new String(pwdStr);
        }
        boolean isNewPwd = !newPwd.equals(mPasswordStr);
        mPasswordStr = newPwd;

        if (isNewPwd)
        {
            clearAllKeys();
        }
    } /* setPwd */

    /**
     * Sets the implementation version identifier to use.
     * Setting a different ID will also clear the current set of keys.
     *
     * @param newVer The implementation version identifier to use.
     *
     * @throws InvalidVersionException if {@code newVer} is not a valid value
     *
     ***********************************************************************
     */
    public void setVerId(int newVer) throws InvalidVersionException
    {
        boolean isNewVer = (mVerId != newVer);
        mVerId = validatedVersionId(newVer);
        if (isNewVer)
        {
            clearAllKeys();
        }
    } /* setVerId */

    /**
     * Determines the number of available keys.
     * <p>
     *
     * This allows encryption implementations to check of the if a given
     * Password Key List Manager is compatible with the expectations of said
     * implementation.
     *
     * </p>
     * @return The number of available keys.
     *
     * @throws EncTransformException When lack of password prevents key
     *      generation.
     *
     ***********************************************************************
     */
    public int getKeyCount() throws EncTransformException
    {
        ensureKeysExist();
        return mKeyList.size();
    } /* getKeyCount */

    /**
     * Obtains the list of "key" bytes for a given key-index.
     *
     * @param index Index into the key list for the desired key.
     *
     * @return The list of bytes that defines the indexed password key.
     *
     * @throws EncTransformException When lack of password prevents key
     *      generation.
     * @throws IndexOutOfBoundsException When no such key exists.
     *
     ***********************************************************************
     */
    public List<Byte> getKey(int index) throws EncTransformException
    {
        ensureKeysExist();
        return mKeyList.get(index);
    } /* getKey */

    /**
     * Obtains all the lists of "key" bytes.
     *
     * @return The list of lists of bytes that define the password keys.
     *
     * @throws EncTransformException When lack of password prevents key
     *      generation.
     *
     ***********************************************************************
     */
    public List<List<Byte>> getAllKeys() throws EncTransformException
    {
        ensureKeysExist();
        return mKeyList;
    } /* getAllKeys */

    /**
     * Clears all currently generated keys.
     *
     * This must be called any time either the password, or version-id
     * changes to ensure obsolete keys cannot be used.
     *
     ***********************************************************************
     */
    protected void clearAllKeys()
    {
        mKeyList.clear();
    } /* clearAllKeys */

    /**
     * Ensures that a full set of keys have been generated.
     *
     * @throws EncTransformException When lack of password prevents key
     *      generation.
     *
     ***********************************************************************
     */
    private void ensureKeysExist() throws EncTransformException
    {
        if (mKeyList.isEmpty())
        {
            if (!isSet())
            {
                throw new EncTransformException(
                    "Password needed to create keys");
            }
            boolean genFailed = true;
            try
            {
                setupKeys(mVerId);
                genFailed = false;
            }
            finally
            {
                if (genFailed)
                {
                    // clear partially generated set of keys to prevent use.
                    clearAllKeys();
                }
            }
        }
    } /* ensureKeysExist */

    /**
     * Implementation method for setting the key-list entries.
     * <p>
     *
     * This method is expected to call {@link #getPwd()} to obtain the
     * current password and convert it into the expected number of
     * encryption keys.  It should never be called when the password is
     * empty or null and will only be passed a valid version-id.
     *
     * </p>
     *
     * @param verId Identifier for the version of key generation logic to use.
     *
     * @throws EncTransformException When something goes wrong with key 
     *      encoding.
     *
     ***********************************************************************
     */
    protected abstract void setupKeys(int verId)
        throws EncTransformException;

    /**
     * Determines if a given version identifier is a valid value.
     *
     * @param newVer The implementation version identifier to check.
     *
     * @return True if {@code newVer} is valid, false if not.
     *
     ***********************************************************************
     */
    protected abstract boolean isValidVersionId(int newVer);

    /**
     * Checks that a given version identifier is a valid value returning it
     * when it is or throwing an exception when it is not.
     *
     * @param newVer The implementation version identifier to check.
     *
     * @throws InvalidVersionException if {@code newVer} is not a valid value
     *
     ***********************************************************************
     */
    private int validatedVersionId(int newVer)
        throws InvalidVersionException
    {
        if (!isValidVersionId(newVer))
        {
            throw new InvalidVersionException("Invalid version-ID");
        }
        return newVer;
    } /* validatedVersionId */
}
