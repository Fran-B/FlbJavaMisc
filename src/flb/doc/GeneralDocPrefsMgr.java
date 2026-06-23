/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250722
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
package flb.doc;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import flb.data.GenericDataContainer;
import flb.data.GenericDataValue;
//import flb.data.GenericDataValueBool;
//import flb.data.GenericDataValueDbl;
import flb.data.GenericDataValueInt;
//import flb.data.GenericDataValueString;


//import flb.data.GenericDataAccessorBool;
import flb.data.GenericDataAccessorInt;
import flb.data.GenericDataAccessorString;

import flb.print.PrintPrefsMgr;




/**
 * Abstract object for managing general document preferences.
 *
 * This class provides specialized access methods for managing "general
 * document preferences" held by a {@link GenericDataContainer}.  It
 * provides specific interface methods so that application methods need not
 * deal with {@link GeneralDocPrefsEnum} members, and more generalized
 * methods for obtaining "required" values that accept a "default value" for
 * use when said preference is not set.
 *
 * @see GeneralDocPrefsEnum
 *
 ***************************************************************************
 */
public class GeneralDocPrefsMgr extends PrintPrefsMgr
{
    private static final GenericDataAccessorString mFooterAccess =
        new GenericDataAccessorString(GeneralDocPrefsEnum.FooterFormat, true);
    private static final GenericDataAccessorString mHeaderAccess =
        new GenericDataAccessorString(GeneralDocPrefsEnum.HeaderFormat, true);
    private static final GenericDataAccessorInt mMarginsAccess =
        new GenericDataAccessorInt(GeneralDocPrefsEnum.Margins, true, true);

    /**
     * Constructor for class GeneralDocPrefsMgr
     *
     * @param container {@link GenericDataContainer} where preferences are
     *      stored.
     *
     ***********************************************************************
     */
    public GeneralDocPrefsMgr(GenericDataContainer container)
    {
        super(container);
    } /* GeneralDocPrefsMgr */

    /**
     * Footer definition getter normally used by document-specific footer
     * implementation.
     *
     * @return {@link List} of string instances representing document-specific
     *      footer definition; null when not set.
     *
     ***********************************************************************
     */
    public List<String> getFooterDef()
    {
        List<String> result = null;

        if (mFooterAccess.isValueSet(mPrefsContainer))
        {
            result = mFooterAccess.getStringList(mPrefsContainer);
        }
        return result;
    } /* getFooterDef */

    /**
     * Document implementation-specific footer definition setter.
     *
     * @param strings {@link List} of string instances representing an
     *      implementation-specific footer definition.
     *
     ***********************************************************************
     */
    public void setFooterDef(Collection<String> strings)
    {
        mFooterAccess.setStringList(strings, mPrefsContainer);
    } /* setFooterDef */

    /**
     * Document implementation-specific footer definition setter.
     *
     * @param val {@link String} instance representing an
     *      implementation-specific footer definition.
     *
     ***********************************************************************
     */
    public void setFooterDef(String val)
    {
        mFooterAccess.setStringValue(val, mPrefsContainer);
    } /* setFooterDef */

    /**
     * Header definition getter normally used by document-specific header
     * implementation.
     *
     * @return {@link List} of string instances representing document-specific
     *      header definition; null when not set.
     *
     ***********************************************************************
     */
    public List<String> getHeaderDef()
    {
        List<String> result = null;

        if (mHeaderAccess.isValueSet(mPrefsContainer))
        {
            result = mHeaderAccess.getStringList(mPrefsContainer);
        }
        return result;
    } /* getHeaderDef */

    /**
     * Document implementation-specific header definition setter.
     *
     * @param strings {@link List} of string instances representing an
     *      implementation-specific header definition.
     *
     ***********************************************************************
     */
    public void setHeaderDef(Collection<String> strings)
    {
        mHeaderAccess.setStringList(strings, mPrefsContainer);
    } /* setHeaderDef */

    /**
     * Document implementation-specific header definition setter.
     *
     * @param val {@link String} instance representing an
     *      implementation-specific header definition.
     *
     ***********************************************************************
     */
    public void setHeaderDef(String val)
    {
        mHeaderAccess.setStringValue(val, mPrefsContainer);
    } /* setHeaderDef */

    /**
     * Margins getter normally used by document-specific margins
     * implementation.
     *
     * @return {@link Map} of integer instances using
     *      {@link MarginIdEnum} as the map key; null when not set.
     *
     ***********************************************************************
     */
    public Map<MarginIdEnum, Integer> getMargins()
    {
        Map<MarginIdEnum, Integer> result = null;

        List<Integer> valList = mMarginsAccess.getIntList(mPrefsContainer);
        if (null != valList)
        {
            result = new TreeMap<>();
            int index = 0;
            int listLen = valList.size();

            for (MarginIdEnum thisKey : MarginIdEnum.values())
            {
                if (index < listLen)
                {
                    result.put(thisKey, valList.get(index));
                }
                else
                {
                    result.put(thisKey, 0);
                }
                ++index;
            }
        }
        return result;
    } /* getMargins */

    /**
     * Margins setter normally used by document-specific margins
     * implementation.
     *
     * When the {@code margins} parameter is null or empty, any
     * currently stored margins will be deleted.
     *
     * @param margins {@link Map} of integer instances using
     *      {@link MarginIdEnum} as the map key.
     *
     ***********************************************************************
     */
    public void setMargins(Map<MarginIdEnum, Integer> margins)
    {
        if ((null == margins) || margins.isEmpty())
        {
            mMarginsAccess.removeFrom(mPrefsContainer);
        }
        else
        {
            ArrayList<GenericDataValue> valList =
                new ArrayList<>(MarginIdEnum.values().length);

            for (MarginIdEnum thisKey : MarginIdEnum.values())
            {
                if (margins.containsKey(thisKey))
                {
                    valList.add(
                        new GenericDataValueInt(margins.get(thisKey)));
                }
                else
                {
                    // ensure any gaps are filled
                    valList.add(new GenericDataValueInt(0));
                }
            }
            // trim trailing zeroes
            for (int i = valList.size() - 1;
                 (i > 0) && valList.get(i).getInt(true) != 0;
                 --i)
            {
                valList.remove(i);
            }
            mMarginsAccess.setList(valList, mPrefsContainer);
        }
    } /* setMargins */

    /**
     * Obtains a boolean preference substituting a default value when
     * the identified preference is not set.
     *
     * @param keyStr String to use as the access key.
     *
     * @param defaultVal Value to return when no preference exists for the
     *      given key string.
     *
     * @return Preference value set or given defaultVal when not set.
     *
     * @throws RuntimeException when a non-boolean preference value has been
     *      set.
     *
     ***********************************************************************
     */
    public boolean getRequiredBool(String keyStr, boolean defaultVal)
    {
        boolean result = defaultVal;

        GenericDataValue val = mPrefsContainer.getSingleValue(keyStr);
        if (null != val)
        {
            result = val.getBool(true);
        }
        return result;
    } /* getRequiredBool */
}
