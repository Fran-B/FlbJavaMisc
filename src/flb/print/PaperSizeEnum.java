/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250323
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

import javax.print.attribute.standard.MediaSize;
import javax.print.attribute.standard.MediaSizeName;
//import flb.util.RectDimInt;
import flb.data.StringRepresentedEnum;

/**
 * Enumeration of potential printer paper sizes.
 *
 * The expectation is that this will contain a full set of "names" for paper
 * sizes that a printer may use.  They provide a direct mapping to the
 * standard javax.print {@link MediaSizeName} attribute.
 *
 * <p>
 *
 * Using common names allows document implementations to use the
 * {@link #name()}
 *
 * method to convert these into similar enumerations that provide specific
 * information needed for various types of document rendering mechanisms.
 *
 * </p>
 ***************************************************************************
 */
public enum PaperSizeEnum
    implements StringRepresentedEnum, PrintAttributeProducer
{
    /* ---- North American Sizes ---- */
    /** North American Letter page dimensions */
    LETTER(    "8.5 x 11", "216 x 279", MediaSizeName.NA_LETTER),
    /** North American Legal page dimensions */
    LEGAL(     "8.5 X 14", "216 x 356", MediaSizeName.NA_LEGAL),
    /** North American Ledger page dimensions */
    LEDGER(    "11 x 17",  "279 x 432", MediaSizeName.LEDGER),
    /** North American Tabloid/Ledger page dimensions */
    TABLOID(   "11 x 17",  "279 x 432", MediaSizeName.TABLOID),
    //TABLOID_EXTRA("12 x 18", "305 x 457", MediaSizeName.),
    //POSTCARD("3.94 x 5.83",  "100 x 148", MediaSizeName.), //~A6

    /** North American Executive page dimensions */
    EXECUTIVE( "7.25 x 10.5", "184 x 267", MediaSizeName.EXECUTIVE),
    /** North American Folio page dimensions */
    FOLIO(     "8.5 x 13",    "216 x 330", MediaSizeName.FOLIO),
    /** North American Quarto page dimensions */
    QUARTO(    "9.5 x 12",    "241 x 305", MediaSizeName.QUARTO),
    /** North American 8x10 inch page dimensions */
    P8x10(     "8 x 10",      "203 x 254", MediaSizeName.NA_8X10, "8x10"),
    /** North American 5x7 inch page dimensions */
    P5X7(      "5 x 7",       "127 x 178", MediaSizeName.NA_5X7, "5x7"),
    //P4x6(      "4 x 6",       "102 x 152", MediaSizeName., "4x6"),
    //P(       " x ", " x ", "", , MediaSizeName.),

    /** North American number 9 envelope dimensions */
    ENVELOPE_9( "3.875 x 8.875", "98 x 225", MediaSizeName.NA_NUMBER_9_ENVELOPE,  "#9_ENVELOPE"),
    /** North American number 10 envelope dimensions */
    ENVELOPE_10("4.125 x 9.5",  "105 x 216", MediaSizeName.NA_NUMBER_10_ENVELOPE, "#10_ENVELOPE"),
    /** North American number 11 envelope dimensions */
    ENVELOPE_11("4.5 x 10.375", "114 x 264", MediaSizeName.NA_NUMBER_11_ENVELOPE, "#11_ENVELOPE"),
    /** North American number 12 envelope dimensions */
    ENVELOPE_12("4.75 x 10.75", "121 x 273", MediaSizeName.NA_NUMBER_12_ENVELOPE, "#12_ENVELOPE"),
    /** North American number 14 envelope dimensions */
    ENVELOPE_14("5 x 11.25",    "127 x 292", MediaSizeName.NA_NUMBER_14_ENVELOPE, "#14_ENVELOPE"),

    //PERSONAL_ENVELOPE( " x ", " x ", MediaSizeName.NA_PERSONAL_ENVELOPE),
    /** North American Monarch envelope dimensions */
    MONARCH_ENVELOPE("3.875 x 7.5", "98 x 191", MediaSizeName.MONARCH_ENVELOPE),
    /** North American 10x13 inch envelope dimensions */
    ENVELOPE_10X13(  "10 x 13",    "254 x 330", MediaSizeName.NA_10X13_ENVELOPE),
    /** North American 10x14 inch envelope dimensions */
    ENVELOPE_10X14(  "10 x 14",    "254 x 356", MediaSizeName.NA_10X14_ENVELOPE),
    /** North American 10x15 inch envelope dimensions */
    ENVELOPE_10X15(  "10 x 15",    "254 x 381", MediaSizeName.NA_10X15_ENVELOPE),
    /** North American 9x11 inch envelope dimensions */
    ENVELOPE_9X11(    "9 x 11",    "229 x 279", MediaSizeName.NA_9X11_ENVELOPE),
    /** North American 9x12 inch envelope dimensions */
    ENVELOPE_9X12(    "9 x 12",    "229 x 305", MediaSizeName.NA_9X12_ENVELOPE),
    /** North American 6x9 inch envelope dimensions */
    ENVELOPE_6X9(     "6 x 9",     "152 x 229", MediaSizeName.NA_6X9_ENVELOPE),
    /** North American 7x9 inch envelope dimensions */
    ENVELOPE_7X9(     "7 x 9",     "178 x 229", MediaSizeName.NA_7X9_ENVELOPE),

    /* ---- ANSI sizes ---- */
    /** ANSI A page dimensions */
    A(      "8.5 x 11", "216 x 279",  MediaSizeName.A),
    /** ANSI B page dimensions */
    B(       "11 x 17", "279 x 432",  MediaSizeName.B),
    /** ANSI C page dimensions */
    C(       "17 x 22", "432 x 559",  MediaSizeName.C),
    /** ANSI D page dimensions */
    D(       "22 x 34", "559 x 864",  MediaSizeName.D),
    /** ANSI E page dimensions */
    E(       "34 x 44", "864 x 1118", MediaSizeName.E),

    /* ---- ISO sizes ---- */
    /** ISO A0 page dimensions */
    A0("33.1 × 46.8", "841 x 1189", MediaSizeName.ISO_A0),
    /** ISO A1 page dimensions */
    A1("23.4 × 33.1", "594 x 841",  MediaSizeName.ISO_A1),
    /** ISO A2 page dimensions */
    A2("16.5 × 23.4", "420 x 594",  MediaSizeName.ISO_A2),
    /** ISO A3 page dimensions */
    A3("11.7 × 16.5", "297 x 420",  MediaSizeName.ISO_A3),
    /** ISO A4 page dimensions */
    A4("8.3 × 11.7 ", "210 × 297",  MediaSizeName.ISO_A4),
    /** ISO A5 page dimensions */
    A5("5.8 × 8.3  ", "148 × 210",  MediaSizeName.ISO_A5),
    /** ISO A6 page dimensions */
    A6("4.1 × 5.8  ", "105 × 148",  MediaSizeName.ISO_A6),
    /** ISO A7 page dimensions */
    A7("2.9 × 4.1  ",  "74 × 105",  MediaSizeName.ISO_A7),
    /** ISO A8 page dimensions */
    A8("2.0 × 2.9  ",  "52 × 74",   MediaSizeName.ISO_A8),
    /** ISO A9 page dimensions */
    A9("1.5 × 2.0  ",  "37 × 52",   MediaSizeName.ISO_A9),
    /** ISO A10 page dimensions */
    A10("1.0 × 1.5 ",  "26 × 37",   MediaSizeName.ISO_A10),

    /** ISO B0 page dimensions */
    B0("39.4 × 55.7", "1000 × 1414", MediaSizeName.ISO_B0),
    /** ISO B1 page dimensions */
    B1("27.8 × 39.4",  "707 × 1000", MediaSizeName.ISO_B1),
    /** ISO B2 page dimensions */
    B2("19.7 × 27.8",  "500 × 707",  MediaSizeName.ISO_B2),
    /** ISO B3 page dimensions */
    B3("13.9 × 19.7",  "353 × 500",  MediaSizeName.ISO_B3),
    /** ISO B4 page dimensions */
    B4("9.8 × 13.9 ",  "250 × 353",  MediaSizeName.ISO_B4),
    /** ISO B5 page dimensions */
    B5("6.9 × 9.8  ",  "176 × 250",  MediaSizeName.ISO_B5),
    /** ISO B6 page dimensions */
    B6("4.9 × 6.9  ",  "125 × 176",  MediaSizeName.ISO_B6),
    /** ISO B7 page dimensions */
    B7("3.5 × 4.9  ",   "88 × 125",  MediaSizeName.ISO_B7),
    /** ISO B8 page dimensions */
    B8("2.4 × 3.5  ",   "62 × 88",   MediaSizeName.ISO_B8),
    /** ISO B9 page dimensions */
    B9("1.7 × 2.4  ",   "44 × 62",   MediaSizeName.ISO_B9),
    /** ISO B10 page dimensions */
    B10("1.2 × 1.7 ",   "31 × 44",   MediaSizeName.ISO_B10),

    /** ISO C0 page dimensions */
    C0("36.1 × 51.1", "917 × 1297", MediaSizeName.ISO_C0),
    /** ISO C1 page dimensions */
    C1("25.5 × 36.1", "648 × 917",  MediaSizeName.ISO_C1),
    /** ISO C2 page dimensions */
    C2("18.0 × 25.5", "458 × 648",  MediaSizeName.ISO_C2),
    /** ISO C3 page dimensions */
    C3("12.8 × 18.0", "324 × 458",  MediaSizeName.ISO_C3),
    /** ISO C4 page dimensions */
    C4("9.0 × 12.8 ", "229 × 324",  MediaSizeName.ISO_C4),
    /** ISO C5 page dimensions */
    C5("6.4 × 9.0  ", "162 × 229",  MediaSizeName.ISO_C5),
    /** ISO C6 page dimensions */
    C6("4.5 × 6.4  ", "114 × 162",  MediaSizeName.ISO_C6),
    /*
    C7("3.2 × 4.5  ",  "81 × 114",  MediaSizeName.ISO_C7),
    C8("2.2 × 3.2  ",  "57 × 81",   MediaSizeName.ISO_C8),
    C9("1.6 × 2.2  ",  "40 × 57",   MediaSizeName.ISO_C9),
    C10("1.1 × 1.6 ",  "28 × 40",   MediaSizeName.ISO_C10)
    //*/
    ;

    private final String mDimsInches;
    private final String mDimsMetric;
    private final String mName;
    private final MediaSizeName mSizeName;
    private static boolean mDefaultUseMetricDims = false;

    /**
     * Constructor for class PaperSizeEnum
     *
     * @param usDims String identifying paper dimension in inches.
     * @param metricDims String identifying paper dimension in mm.
     * @param paperSize {@link MediaSizeName} that identifies the paper to
     *      printer.
     *
     ***********************************************************************
     */
    PaperSizeEnum(
        String usDims, String metricDims, MediaSizeName paperSize)
    {
        this(usDims, metricDims, paperSize, "");

    } /* PaperSizeEnum */

    /**
     * Constructor for class PaperSizeEnum with special name.
     *
     * @param usDims String identifying paper dimension in inches.
     * @param metricDims String identifying paper dimension in mm.
     * @param paperSize {@link MediaSizeName} that identifies the paper to
     *      printer.
     * @param name String naming the paper size; this allows it to
     *      start with a number.
     *
     ***********************************************************************
     */
    PaperSizeEnum(
        String usDims, String metricDims, MediaSizeName paperSize, String name)
    {
        mDimsInches = usDims + " inches";
        mDimsMetric = metricDims + " mm";
        mName = (name.isEmpty() ? this.name() : name);
        mSizeName = paperSize;
    } /* PaperSizeEnum */

    /**
     * Gets the customized name for this enumeration.  This is different
     * from the {@link #name} method in that this returns a name that a user
     * is more likely to understand.  The returned string may start with a
     * character that is not legal for an enumeration name.
     *
     * @return String containing the custom name for this paper size.
     *
     ***********************************************************************
     */
    public String getName()
    {
        return mName;
    } /* getName */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public MediaSizeName getPrintAttribute()
    {
        return mSizeName;
    } /* getPrintAttribute */

    /**
     * Gets the dimensions of this page size in the requested units.
     *
     * @param useMetric Set true to get metrix dimensions, false for inches
     *
     * @return String containing the page dimensions.
     *
     ***********************************************************************
     */
    public String getDimensions(boolean useMetric)
    {
        return (useMetric ? mDimsMetric : mDimsInches);
    } /* getDimensions */

    /**
     * Gets a description for this page size using inches.
     * Calls {@link getDescription(boolean)} passing it false.
     *
     * @return String containing the description for this page size.
     *
     ***********************************************************************
     */
    public String getDescription()
    {
        return getDescription(mDefaultUseMetricDims);
    } /* getDescription */

    /**
     * Gets a description for this page size using inches.
     * This returns (getName() + " " + getDimensions(useMetric))
     *
     * @param useMetric Set true to use metric dimensions, false to use
     *      inches.
     *
     * @return String containing the description for this page size.
     *
     ***********************************************************************
     */
    public String getDescription(boolean useMetric)
    {
        StringBuilder buff = new StringBuilder();
        buff.append(mName);
        buff.append(" ");
        buff.append(getDimensions(useMetric));

        return buff.toString();
    } /* getDescription */

    /**
     * {@inheritDoc}
     ***********************************************************************
     */
    @Override
    public String getRepresentationString()
    {
        return this.name();
    } /* getRepresentationString */

    /**
     * Sets the default dimensions to use in descriptions.
     *
     * @param useMetric Set true to use metric dimensions, false to use
     *      inches.
     *
     * @return Previous default value.
     *
     ***********************************************************************
     */
    public static boolean setUseMetricDefault(boolean useMetric)
    {
        boolean result = mDefaultUseMetricDims;
        mDefaultUseMetricDims = useMetric;
        return result;
    }

    /**
     * {@inheritDoc}
     *
     * Simply returns the result returned by {@link #getDescription()}
     */
    @Override
    public String toString()
    {
        return getDescription();
    } /* toString */
}
