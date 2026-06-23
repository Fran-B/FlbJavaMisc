/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20251220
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
package flb.print;

import java.util.Objects;

import javax.print.attribute.Attribute;
import javax.print.attribute.AttributeSet;
import javax.print.attribute.DocAttributeSet;
//import javax.print.attribute.PrintJobAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
//import javax.print.attribute.PrintServiceAttributeSet;

import javax.print.attribute.HashDocAttributeSet;
//import javax.print.attribute.HashPrintJobAttributeSet;
import javax.print.attribute.HashPrintRequestAttributeSet;
//import javax.print.attribute.HashPrintServiceAttributeSet;

import javax.print.attribute.standard.Chromaticity;
import javax.print.attribute.standard.NumberUp;
import javax.print.attribute.standard.SheetCollate;


import flb.data.GenericDataContainer;

/**
 * Manager for print preferences.
 *
 * This manages the storage and retrieval of the preferences defined by the
 * {@link PrintPrefsEnum}.  It also provides methods for obtaining the
 * different javax.print.attribute sets needed for printing.
 *
 *
 ***************************************************************************
 */
public class PrintPrefsMgr
{
    /** Container holding preference data */
    protected final GenericDataContainer mPrefsContainer;

    private static PrintPrefAccessorEnum<PrintSidesEnum> mDoubleSidedAccess =
        new PrintPrefAccessorEnum<>(
            PrintPrefsEnum.DoubleSided, PrintSidesEnum.values());

    private static PrintPrefAccessorEnum<PageOrientationEnum>
        mOrientationAccess =
            new PrintPrefAccessorEnum<>(
                PrintPrefsEnum.Orientation, PageOrientationEnum.values());

    //private static PrintPrefAccessorPagesPerSheet mPagesPerSheetAccess =
    //    new PrintPrefAccessorPagesPerSheet();
    private static PrintPrefAccessorInt<NumberUp> mPagesPerSheetAccess =
        new PrintPrefAccessorInt<>(PrintPrefsEnum.PagesPerSheet)
        {
            @Override
            protected NumberUp createAttribute(int val)
            {
                return new NumberUp(val);
            }
        };

    private static PrintPrefAccessorEnum<PaperSizeEnum> mPaperSizeAccess =
        new PrintPrefAccessorEnum<>(
            PrintPrefsEnum.PaperSize, PaperSizeEnum.values());

    private static PrintPrefAccessorEnum<PaperSourceEnum> mPaperSourceAccess =
        new PrintPrefAccessorEnum<>(
            PrintPrefsEnum.PaperSource, PaperSourceEnum.values());

    private static PrintPrefAccessorEnum<PresentationDirectionEnum>
        mPresentationDirectionAccess =
            new PrintPrefAccessorEnum<>(
                PrintPrefsEnum.PresentationDirection,
                PresentationDirectionEnum.values());

    private static PrintPrefAccessorEnum<PrintQualityEnum>
        mPrintQualityAccess =
            new PrintPrefAccessorEnum<>(
                PrintPrefsEnum.PrintQuality, PrintQualityEnum.values());

    private static PrintPrefAccessorBoolEnum<SheetCollate>
        mCollateSheetsAccess =
        new PrintPrefAccessorBoolEnum<>(
            PrintPrefsEnum.CollateSheets,
            SheetCollate.COLLATED,
            SheetCollate.UNCOLLATED);

    private static PrintPrefAccessorBoolEnum<Chromaticity> mUseColorAccess =
        new PrintPrefAccessorBoolEnum<>(
            PrintPrefsEnum.UseColor,
            Chromaticity.COLOR,
            Chromaticity.MONOCHROME);

    /*
    private static PrintPrefAccessorEnum<~Enum> m~Access =
        new PrintPrefAccessorEnum<>(PrintPrefsEnum.~, ~Enum.values());

    private static final Map
        <PrintPrefsEnum, GenericDataAccessor & PrintPrefAccessor>
        mPrefsAccessMap = genAccessorMap();
    */
    /**
     * Default constructor for class PrintPrefsMgr
     *
     * Creates an empty manager with new "container".
     *
     ***********************************************************************
     */
    public PrintPrefsMgr()
    {
        this(new GenericDataContainer());
    } /* PrintPrefsMgr */

    /**
     * Constructor for class PrintPrefsMgr
     *
     * @param prefsContainer {@link GenericDataContainer} where preferences
     *      being managed are stored.
     *
     * @throws NullPointerException When prefsContainer is null.
     *
     ***********************************************************************
     */
    public PrintPrefsMgr(GenericDataContainer prefsContainer)
        throws NullPointerException
    {
        mPrefsContainer =
            Objects.requireNonNull(
                prefsContainer, "'prefsContainer' must not be null.");
    } /* PrintPrefsMgr */

    /**
     * Obtains the container whose content is being managed.
     *
     * @return {@link GenericDataContainer} whose content is being managed.
     *
     ***********************************************************************
     */
    private GenericDataContainer getContainer()
    {
        return mPrefsContainer;
    } /* getContainer */

    /**
     * Creates a new {@link DocAttributeSet} and populates it with all "set"
     * preferences allowed in said set.
     *
     * @return New {@link DocAttributeSet} containing all allowed
     *      preferences held by the container being managed.
     *
     ***********************************************************************
     */
    public DocAttributeSet getDocAttributeSet()
    {
        HashDocAttributeSet result = new HashDocAttributeSet();

        for (PrintPrefsEnum thisEnum : PrintPrefsEnum.values())
        {
            if (!thisEnum.isPrintOnly())
            {
                addAttribute(thisEnum, result);
            }
        }
        return result;
    } /* getDocAttributeSet */

    /**
     * Creates a new {@link PrintRequestAttributeSet} and populates it with
     * all "set" preferences allowed in said set.
     *
     * @return New {@link PrintRequestAttributeSet} containing all allowed
     *      preferences held by the container being managed.
     *
     * @throws RuntimeException When container contains an unexpected number
     *      of values.
     *
     ***********************************************************************
     */
    public PrintRequestAttributeSet getPrintRequestAttributeSet()
    {
        HashPrintRequestAttributeSet result =
            new HashPrintRequestAttributeSet();

        for (PrintPrefsEnum thisEnum : PrintPrefsEnum.values())
        {
            addAttribute(thisEnum, result);
        }
        return result;
    } /* getPrintRequestAttributeSet */

    private void addAttribute(PrintPrefsEnum enumKey, AttributeSet attSet)
    {
        Attribute thisAtt = null;

        switch (enumKey)
        {
        case PrintPrefsEnum.CollateSheets:
            thisAtt = mCollateSheetsAccess.getAttribute(mPrefsContainer);
            break;
        case PrintPrefsEnum.DoubleSided:
            thisAtt = mDoubleSidedAccess.getAttribute(mPrefsContainer);
            break;
        case PrintPrefsEnum.Orientation:
            thisAtt = mOrientationAccess.getAttribute(mPrefsContainer);
            break;
        case PrintPrefsEnum.PagesPerSheet:
            thisAtt = mPagesPerSheetAccess.getAttribute(mPrefsContainer);
            break;
        case PrintPrefsEnum.PaperSize:
            thisAtt = mPaperSizeAccess.getAttribute(mPrefsContainer);
            break;
        case PrintPrefsEnum.PaperSource:
            thisAtt = mPaperSourceAccess.getAttribute(mPrefsContainer);
            break;
        case PrintPrefsEnum.PresentationDirection:
            thisAtt = mPresentationDirectionAccess.getAttribute(mPrefsContainer);
            break;
        case PrintPrefsEnum.PrintQuality:
            thisAtt = mPrintQualityAccess.getAttribute(mPrefsContainer);
            break;
        case PrintPrefsEnum.UseColor:
            thisAtt = mUseColorAccess.getAttribute(mPrefsContainer);
            break;
        default:
            System.out.println(
                "Unimplemented PrintPref value attribute '"
                + enumKey.name()
                + "'");
            break;
        }
        if (null != thisAtt)
        {
            attSet.add(thisAtt);
        }
    } /* addAttribute */

    /**
     * Determines if sheets of multiple copies should be collated.
     *
     * @return True if sheets of multiple copies should be collated, 
     *      false if not
     *      or null when property is  not set.
     *
     ***********************************************************************
     */
    public Boolean isCollateSheets()
    {
        Boolean result = null;
        if (mCollateSheetsAccess.isValueSet(mPrefsContainer))
        {
            result = mCollateSheetsAccess.isTrue(mPrefsContainer);
        }
        return result;
    } /* isCollateSheets */

    /**
     * Sets the CollateSheets property.
     *
     * @param useColor Set true to collate sheets of multipls copies, false
     *      to not collate them.
     *
     ***********************************************************************
     */
    public void setCollateSheets(boolean useColor)
    {
        mCollateSheetsAccess.setBoolValue(useColor, mPrefsContainer);
    } /* setCollateSheets */

    /**
     * Gets the DoubleSided value
     *
     * @return {@link PrintSidesEnum} member of the DoubleSided property
     *      or null when property is  not set.
     *
     ***********************************************************************
     */
    public PrintSidesEnum getDoubleSided()
    {
        PrintSidesEnum result = null;
        if (mDoubleSidedAccess.isValueSet(mPrefsContainer))
        {
            result = mDoubleSidedAccess.getEnumValue(mPrefsContainer);
        }
        return result;
    } /* getDoubleSided */

    /**
     * Sets the DoubleSided property.
     *
     * @param newVal New {@link PrintSidesEnum} value to set.
     *
     ***********************************************************************
     */
    public void setDoubleSided(PrintSidesEnum newVal)
    {
        mDoubleSidedAccess.setEnumValue(newVal, mPrefsContainer);
    } /* setDoubleSided */

    /**
     * Gets the Orientation value
     *
     * @return {@link PageOrientationEnum} member of the Orientation property
     *      or null when property is  not set.
     *
     ***********************************************************************
     */
    public PageOrientationEnum getOrientation()
    {
        PageOrientationEnum result = null;
        if (mOrientationAccess.isValueSet(mPrefsContainer))
        {
            result = mOrientationAccess.getEnumValue(mPrefsContainer);
        }
        return result;
    } /* getOrientation */

    /**
     * Sets the Orientation property.
     *
     * @param newVal New {@link PageOrientationEnum} value to set.
     *
     ***********************************************************************
     */
    public void setOrientation(PageOrientationEnum newVal)
    {
        mOrientationAccess.setEnumValue(newVal, mPrefsContainer);
    } /* setOrientation */

    /**
     * Gets the PagesPerSheet value
     *
     * @return Integer value set for the PagerPerSheet property
     *      or null when property is  not set.
     *
     ***********************************************************************
     */
    public Integer getPagesPerSheet()
    {
        Integer result = null;
        if (mPagesPerSheetAccess.isValueSet(mPrefsContainer))
        {
            result = mPagesPerSheetAccess.getIntValue(mPrefsContainer);
        }
        return result;
    } /* getPagesPerSheet */

    /**
     * Sets the PagesPerSheet property.
     *
     * @param newVal New {@link Integer} value to set.
     *
     ***********************************************************************
     */
    public void setPagesPerSheet(Integer newVal)
    {
        mPagesPerSheetAccess.setIntValue(newVal, mPrefsContainer);
    } /* setPagesPerSheet */

    /**
     * Gets the PaperSize value
     *
     * @return {@link PaperSizeEnum} member of the PaperSize property
     *      or null when property is  not set.
     *
     ***********************************************************************
     */
    public PaperSizeEnum getPaperSize()
    {
        PaperSizeEnum result = null;
        if (mPaperSizeAccess.isValueSet(mPrefsContainer))
        {
            result = mPaperSizeAccess.getEnumValue(mPrefsContainer);
        }
        return result;
    } /* getPaperSize */

    /**
     * Sets the PaperSize property.
     *
     * @param newVal New {@link PaperSizeEnum} value to set.
     *
     ***********************************************************************
     */
    public void setPaperSize(PaperSizeEnum newVal)
    {
        mPaperSizeAccess.setEnumValue(newVal, mPrefsContainer);
    } /* setPaperSize */

    /**
     * Gets the PaperSource value
     *
     * @return {@link PaperSourceEnum} member of the PaperSource property
     *      or null when property is  not set.
     *
     ***********************************************************************
     */
    public PaperSourceEnum getPaperSource()
    {
        PaperSourceEnum result = null;
        if (mPaperSourceAccess.isValueSet(mPrefsContainer))
        {
            result = mPaperSourceAccess.getEnumValue(mPrefsContainer);
        }
        return result;
    } /* getPaperSource */

    /**
     * Sets the PaperSource property.
     *
     * @param newVal New {@link PaperSourceEnum} value to set.
     *
     ***********************************************************************
     */
    public void setPaperSource(PaperSourceEnum newVal)
    {
        mPaperSourceAccess.setEnumValue(newVal, mPrefsContainer);
    } /* setPaperSource */

    /**
     * Gets the PresentationDirection value
     *
     * @return {@link PresentationDirectionEnum} member of the PresentationDirection property
     *      or null when property is  not set.
     *
     ***********************************************************************
     */
    public PresentationDirectionEnum getPresentationDirection()
    {
        PresentationDirectionEnum result = null;
        if (mPresentationDirectionAccess.isValueSet(mPrefsContainer))
        {
            result = mPresentationDirectionAccess.getEnumValue(mPrefsContainer);
        }
        return result;
    } /* getPresentationDirection */

    /**
     * Sets the PresentationDirection property.
     *
     * @param newVal New {@link PresentationDirectionEnum} value to set.
     *
     ***********************************************************************
     */
    public void setPresentationDirection(PresentationDirectionEnum newVal)
    {
        mPresentationDirectionAccess.setEnumValue(newVal, mPrefsContainer);
    } /* setPresentationDirection */

    /**
     * Gets the PrintQuality value
     *
     * @return {@link PrintQualityEnum} member of the PrintQuality property
     *      or null when property is  not set.
     *
     ***********************************************************************
     */
    public PrintQualityEnum getPrintQuality()
    {
        PrintQualityEnum result = null;
        if (mPrintQualityAccess.isValueSet(mPrefsContainer))
        {
            result = mPrintQualityAccess.getEnumValue(mPrefsContainer);
        }
        return result;
    } /* getPrintQuality */

    /**
     * Sets the PrintQuality property.
     *
     * @param newVal New {@link PrintQualityEnum} value to set.
     *
     ***********************************************************************
     */
    public void setPrintQuality(PrintQualityEnum newVal)
    {
        mPrintQualityAccess.setEnumValue(newVal, mPrefsContainer);
    } /* setPrintQuality */

    /**
     * Determines if color should be used.
     *
     * @return True if color should be used, false for monochrome
     *      or null when property is  not set.
     *
     ***********************************************************************
     */
    public Boolean isUseColor()
    {
        Boolean result = null;
        if (mUseColorAccess.isValueSet(mPrefsContainer))
        {
            result = mUseColorAccess.isTrue(mPrefsContainer);
        }
        return result;
    } /* isUseColor */

    /**
     * Sets the UseColor property.
     *
     * @param useColor Set true to use-color, false for use-monochrome.
     *
     ***********************************************************************
     */
    public void setUseColor(boolean useColor)
    {
        mUseColorAccess.setBoolValue(useColor, mPrefsContainer);
    } /* setUseColor */

    /* Not working
    private static Map
        <PrintPrefsEnum,
        GenericDataAccessor & PrintPrefAccessor>
        genAccessorMap()
    {
        Map<PrintPrefsEnum, GenericDataAccessor & PrintPrefAccessor>
            result = new TreeMap<>();
        GenericDataAccessor implements PrintPrefAccessor thisAccessor = null;

        for (PrintPrefsEnum thisPref : PrintPrefsEnum.values())
        {
            switch (thisPref)
            {
            case PrintPrefsEnum.DoubleSided:
                thisAccessor =
                    new PrintPrefAccessorEnum<>(
                        thisPref, PrintSidesEnum.values());
                break;
            case PrintPrefsEnum.Orientation:
            case PrintPrefsEnum.PagesPerSheet:
            case PrintPrefsEnum.PaperSize:
            case PrintPrefsEnum.PaperSource:
            case PrintPrefsEnum.PresentationDirection:
            case PrintPrefsEnum.PrintQuality:
            case PrintPrefsEnum.SheetCollate:
            case PrintPrefsEnum.UseColor:
            default:
                throw new RuntimeError(
                    "Print Accessor for '"
                    + thisPref.name()
                    + "' not yet implemented.");
                break;
            }
        }
        return result;
    } /* genAccessorMap */
}
