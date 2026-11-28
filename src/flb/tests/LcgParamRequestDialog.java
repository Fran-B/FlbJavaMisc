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

import java.awt.Window;
import java.util.Arrays;
import java.util.function.Predicate;
import java.util.List;
import java.util.Objects;

import javax.swing.JOptionPane;

import flb.gui.MultiStringFieldContentPanel;
import flb.gui.MultiStringFieldDialog;
import flb.seq.LinCongGenMinDist;
import flb.seq.LinearCongruentialGen;
import flb.seq.LinCongGenSubRanged;
import flb.seq.SequenceBoundable;

/**
 * Dialog for obtaining Linear Cogruential Generator parameter values.
 *
 * This panel supports parameters for instantiating a
 *
 * {@link LinearCongruentialGen} or one of its child classes.
 *
 ***************************************************************************
 */
public class LcgParamRequestDialog extends MultiStringFieldDialog
{
    private static final List<String> FIELD_LABELS =
        enumToStringList(LcgParamIdEnum.values());

    private LcgTypeEnum mLcgType = LcgTypeEnum.Normal;

    /**
     * Minimal constructor for class LcgParamRequestDialog that creates a
     * modal dialog to parameterize a "Normal" generator.
     *
     * @param owner Window that owns the dialog.
     *
     ***********************************************************************
     */
    public LcgParamRequestDialog(Window owner)
    {
        this(owner, LcgTypeEnum.Normal, true);

    } /* LcgParamRequestDialog */

    /**
     * Constructor for class LcgParamRequestDialog
     *
     * @param owner Window that owns the dialog.
     * @param lcgType {@link LcgTypeEnum} to obtain parameters for.
     *      Set null for "Normal" default.
     * @param modal Set true if dialog should be modal.
     *
     ***********************************************************************
     */
    public LcgParamRequestDialog(
        Window owner,
        LcgTypeEnum lcgType,
        boolean modal)
    {
        super(owner, modal, FIELD_LABELS, (t)->isInputValid(t));
        mLcgType = Objects.requireNonNullElse(lcgType, LcgTypeEnum.Normal);

        for (LcgParamIdEnum thisParam : LcgParamIdEnum.values())
        {
            mContentPanel.setVal(
                thisParam.ordinal(), thisParam.getDefaultValueString());
        }
    } /* LcgParamRequestDialog */

    /**
     * Gets the {@link LinearCongruentialGen} of requested type when
     * valid data is available.
     *
     * This should not be called unless {@link isSaveNeeded} returns true.
     * Also, problems may occur if {@link setLcgType} is used to change the
     * "type" after {@link setVisible} returns. Either way, this will check
     * that all parameters are valid before attempting to use them, and
     * return null when one is not valid.  This validity check will also
     * inform the user what is wrong so there will be no need for that if
     * this returns null.
     *
     * @return {@link LinearCongruentialGen} of requested type when
     *      valid data is available; null when something is not valid.
     *
     ***********************************************************************
     */
    //public LinearCongruentialGen getLcg()
    public SequenceBoundable<Integer> getLcg()
    {
        //LinearCongruentialGen result = null;
        SequenceBoundable<Integer> result = null;
        if (isInputValid(this))
        {
            switch (mLcgType)
            {
            case LcgTypeEnum.Normal:
                result =
                    new LinearCongruentialGen(
                        getP1(), getP2(), getRange(), getX0(), getOffset());
                break;
            case LcgTypeEnum.MinDist:
                result =
                    new LinCongGenMinDist(
                        getP1(), getP2(), getRange(), getX0(), getOffset(),
                        getMinDist());
                break;
            case LcgTypeEnum.SubRanged:
                result =
                    new LinCongGenSubRanged(
                        getP1(), getP2(), getRange(), getX0(),
                        getSubRange(), getOffset());
                break;
            default:
                JOptionPane.showMessageDialog(
                    this,
                    "Missing implementation to create '"
                        + mLcgType.toString()
                        + "' LCG",
                    "Implementation Error",
                    JOptionPane.ERROR_MESSAGE);
                break;
            }
        }
        return result;
    } /* getLcg */

    /**
     * Gets the type of LCG this dialog is configured to obtain.
     *
     * @return {@link LcgTypeEnum} this dialog is configured to obtain.
     *
     ***********************************************************************
     */
    public LcgTypeEnum getLcgType()
    {
        return mLcgType;

    } /* getLcgType */

    public void setLcgType(LcgTypeEnum lcgType)
    {
        mLcgType =
            Objects.requireNonNull(lcgType, "'lcgType' must not be null.");

    } /* setLcgType */

    private int getIntVal(LcgParamIdEnum paramId)
    {
        String valStr = mContentPanel.getVal(paramId.ordinal());
        return (Integer.valueOf(valStr));
    } /* getIntVal */

    private int getMinDist()
    {
        return getIntVal(LcgParamIdEnum.MinDist);
    } /* getMinDist */

    private int getOffset()
    {
        return getIntVal(LcgParamIdEnum.Offset);
    } /* getOffset */

    private int getP1()
    {
        return getIntVal(LcgParamIdEnum.P1);
    } /* getP1 */

    private int getP2()
    {
        return getIntVal(LcgParamIdEnum.P2);
    } /* getP2 */

    public int getRange()
    {
        return getIntVal(LcgParamIdEnum.Range);
    } /* getRange */

    private int getSubRange()
    {
        return getIntVal(LcgParamIdEnum.SubRange);
    } /* getSubRange */

    private int getX0()
    {
        return getIntVal(LcgParamIdEnum.X0);
    } /* getX0 */

    /* *** template ***
    private int get~()
    {
        return getIntVal(LcgParamIdEnum.~);
    } /* get~ */

    private static boolean isInputValid(MultiStringFieldDialog dlg)
    {
        StringBuilder buff = new StringBuilder();
        MultiStringFieldContentPanel contentPanel = dlg.getContentPanel();
        LcgTypeEnum lcgType = ((LcgParamRequestDialog)dlg).getLcgType();

        for (LcgParamIdEnum thisParam : LcgParamIdEnum.values())
        {
            String valStr = contentPanel.getVal(thisParam.ordinal());

            if (thisParam.isNeededFor(lcgType))
            {
                if ((null == valStr) || (valStr.trim().isEmpty()))
                {
                    // no value supplied
                    buff.append(thisParam.toString());
                    buff.append(" requires a value be supplied.\n");
                }
                else
                {
                    try
                    {
                        Integer intVal = Integer.valueOf(valStr);
                        String reason = thisParam.getInvalidReason(intVal);

                        if (null != reason)
                        {
                            buff.append(thisParam.toString());
                            buff.append(" value is invalid: ");
                            buff.append(reason);
                            buff.append("\n");
                        }
                    }
                    catch (Exception ex)
                    {
                        buff.append(thisParam.toString());
                        buff.append(" value processing exception; ");
                        buff.append(ex.toString());
                    }
                }
            } // end if is needed
        }
        if (!buff.isEmpty())
        {
            JOptionPane.showMessageDialog(dlg, buff.toString());
        }
        return buff.isEmpty();
    } /* isInputValid */

    @SafeVarargs
    private static <T> List<String> enumToStringList(T... vals)
    {
        String[] strings = new String[vals.length];
        for (int i = 0; vals.length > i; ++i)
        {
            strings[i] = vals[i].toString();
        }
        return Arrays.asList(strings);
    }
}
