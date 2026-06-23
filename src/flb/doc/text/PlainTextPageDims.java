/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250312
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
package flb.doc.text;

import flb.util.RectDimInt;

/**
 * Enumeration of page dimensions for plain text documents.
 * <p>
 *
 * It seems that there is no good algorithm for determining the nmumber of
 * characters that fit on a page.  Original standards would indicate that
 * the fixed-width layout is ten characters-per-inch and six lines-per-inch.
 * That clearly works out correct for a {@code 8.5x11} page when discounted
 * half an inch for margines.  However, the {@link PlainTextPageDimsTestDoc}
 * shows {@code 11x8.5} fits {@code 106}, rather than {@code 105},
 * characters in the {@code 11}-inch direction.  Switching to LEDGER showed
 * {@code 107} characters fit in the {@code 11}-inch direction.
 *
 * </p><p>
 *
 * It is entirely possible that margins are different in the "feed"
 * direction, as opposed to the direction of the carriage-width, but the
 * LEDGER experiment refutes that also.  The only answer is to allow for a
 * per-printer configuration.  That is being left for future development.
 * What is built in here is what could be proven on one printer with the
 * paper available.  The alternate constructor should only be used as an
 * approximation for testing to provide a proof.
 *
 * </p><p>
 *
 * Note that not all printers are the same. It turns out that the printer
 * used for initial testing required that "B" size paper be specified rather
 * than LEDGER or TABLOID.  Therefore, each available printer may require a
 * different configuration.  The thought would be to specify a "default
 * printer" configuration as well as one for each individual printer.  That
 * configuration can also provide the ability to specify the types of paper
 * supported by the printer.
 *
 * </p><p>
 * <b><u>Configuration Idea</u>:</b></p>
 * <ul>
 *  <li>list PrinterNames { &lt;space-separated printer names&gt; }</li>
 * </ul>
 * Suggested per-printer configuration information:<br/>
 * <ul>
 *  <li>list SupportedPaper { &lt;{@link flb.print.PaperSizeEnum} member names&gt; }</li>
 *  <li>
 *      list PaperNames { &lt;Quoted strings containing name pairs&gt; }
 *      <ul>
 *          <li>{@link flb.print.PaperSizeEnum} followed by space</li>
 *          <li>Name to show the user</li>
 *      </ul>
 *      Supported paper sizes without alternate names would use the ones
 *      specified at compile-time.
 *  </li>
 *  <li>
 *      list TextPaperDims { &lt;Quoted strings containing&gt; }
 *      <ul>
 *          <li>{@link flb.print.PaperSizeEnum} followed by space</li>
 *          <li>Orientation identifier: Portrait or Landscape</li>
 *          <li>
 *              (width,height) as integer character counts.<br/>
 *              This can be easily implemented by adding a static
 *              valueOf(String) method to the {@link RectDimInt} class to
 *              provide the value-parsing conversion from string.
 *          </li>
 *      </ul>
 *      Thus Portrait and/or Landscape directions can be specified without
 *      ambiguity.
 *  </li>
 *  <!--li>
 *      list SupportedPaper { &lt;{@link flb.print.PaperSizeEnum} member names&gt; }
 *  </li-->
 * 
 * </ul>
 *
 ***************************************************************************
 */
public enum PlainTextPageDims
{
    /* ---- North American Sizes ---- */
    /** North American Letter page dimensions */
    LETTER(  new RectDimInt( 80, 63), new RectDimInt(106, 48), "8 1/2 x 11"),
    /** North American Legal page dimensions */
    LEGAL( new RectDimInt( 80, 80), new RectDimInt(135, 48), "8 1/2 X 14"),
    /** North American Ledger page dimensions */
    LEDGER(new RectDimInt(107, 99), new RectDimInt(166, 64), "11 x 17"),
    /** North American Tabloid/Ledger page dimensions */
    //TABLOID(LEDGER),
    TABLOID(new RectDimInt(107, 99), new RectDimInt(166, 64), "11 x 17"),
    /* other sizes * /
    TABLOID_EXTRA(new RectDimInt(, ), new RectDimInt(, ), "12 x 18"),
    P(new RectDimInt(, ), new RectDimInt(, ), " x "),
    // */
    /** North American 8x10 inch page dimensions */
    P8x10(new RectDimInt( 75, 57), new RectDimInt( 95, 37), "8 x 10"),
    /** North American 7x9 inch page dimensions */
    P7X9(new RectDimInt(  65, 52), new RectDimInt( 85, 40), "7 x 9"),
    /** North American 5x7 inch page dimensions */
    P5X7(new RectDimInt(  45, 40), new RectDimInt( 65, 29), "5 x 7"),

    /* ---- ANSI sizes ---- */
    /** ANSI A page dimensions */
    //A(8.5, 11, DimUnits.inches),
    A(  new RectDimInt( 80, 63), new RectDimInt(106, 48), "8 1/2 x 11"),
    /** ANSI B page dimensions */
    //B( 11, 17, DimUnits.inches),
    B(new RectDimInt(107, 99), new RectDimInt(166, 64), "11 x 17"),
    /** ANSI C page dimensions */
    C( 17, 22, DimUnits.inches),
    /** ANSI D page dimensions */
    D( 22, 34, DimUnits.inches),
    /** ANSI E page dimensions */
    E( 34, 44, DimUnits.inches),

    /* ---- ISO sizes ---- */
    //A0(new RectDimInt(0, 0), new RectDimInt(0, 0), "841 x 1189"),
    //A1(new RectDimInt(0, 0), new RectDimInt(0, 0), "594 x 841"),
    //A2(new RectDimInt(0, 0), new RectDimInt(0, 0), "420 x 594"),
    //A3(new RectDimInt(0, 0), new RectDimInt(0, 0), "297 x 420"),
    //A4(new RectDimInt( 80, 68), new RectDimInt(113, 50), "210 × 297"),
    //A5(new RectDimInt(0, 0), new RectDimInt(0, 0), "148 × 210"),
    //A6(new RectDimInt(0, 0), new RectDimInt(0, 0), "105 × 148"),
    //A7(new RectDimInt(0, 0), new RectDimInt(0, 0),  "74 × 105"),
    //A8(new RectDimInt(0, 0), new RectDimInt(0, 0),  "52 × 74"),
    //A9(new RectDimInt(0, 0), new RectDimInt(0, 0),  "37 × 52"),
    //A10(new RectDimInt(0, 0), new RectDimInt(0, 0), "26 × 37"),

    /** ISO A0 page dimensions */
    A0(841,1189, DimUnits.mm),
    /** ISO A1 page dimensions */
    A1(594, 841, DimUnits.mm),
    /** ISO A2 page dimensions */
    A2(420, 594, DimUnits.mm),
    /** ISO A3 page dimensions */
    A3(297, 420, DimUnits.mm),
    /** ISO A4 page dimensions */
    A4(210, 297, DimUnits.mm),
    /** ISO A5 page dimensions */
    A5(148, 210, DimUnits.mm),
    /** ISO A6 page dimensions */
    A6(105, 148, DimUnits.mm),
    /** ISO A7 page dimensions */
    A7( 74, 105, DimUnits.mm),
    /** ISO A8 page dimensions */
    A8( 52,  74, DimUnits.mm),
    /** ISO A9 page dimensions */
    A9( 37,  52, DimUnits.mm),
    /** ISO A10 page dimensions */
    A10(26,  37, DimUnits.mm),

    //B0(new RectDimInt(0, 0), new RectDimInt(0, 0), "1000 × 1414"),
    //B1(new RectDimInt(0, 0), new RectDimInt(0, 0),  "707 × 1000"),
    //B2(new RectDimInt(0, 0), new RectDimInt(0, 0),  "500 × 707"),
    //B3(new RectDimInt(0, 0), new RectDimInt(0, 0),  "353 × 500"),
    //B4(new RectDimInt(0, 0), new RectDimInt(0, 0),  "250 × 353"),
    //B5(new RectDimInt(0, 0), new RectDimInt(0, 0),  "176 × 250"),
    //B6(new RectDimInt(0, 0), new RectDimInt(0, 0),  "125 × 176"),
    //B7(new RectDimInt(0, 0), new RectDimInt(0, 0),   "88 × 125"),
    //B8(new RectDimInt(0, 0), new RectDimInt(0, 0),   "62 × 88"),
    //B9(new RectDimInt(0, 0), new RectDimInt(0, 0),   "44 × 62"),
    //B10(new RectDimInt(0, 0), new RectDimInt(0, 0),  "31 × 44"),

    /** ISO B0 page dimensions */
    B0(1000,1414, DimUnits.mm),
    /** ISO B1 page dimensions */
    B1( 707, 100, DimUnits.mm),
    /** ISO B2 page dimensions */
    B2( 500, 707, DimUnits.mm),
    /** ISO B3 page dimensions */
    B3( 353, 500, DimUnits.mm),
    /** ISO B4 page dimensions */
    B4( 250, 353, DimUnits.mm),
    /** ISO B5 page dimensions */
    B5( 176, 250, DimUnits.mm),
    /** ISO B6 page dimensions */
    B6( 125, 176, DimUnits.mm),
    /** ISO B7 page dimensions */
    B7(  88, 125, DimUnits.mm),
    /** ISO B8 page dimensions */
    B8(  62,  88, DimUnits.mm),
    /** ISO B9 page dimensions */
    B9(  44,  62, DimUnits.mm),
    /** ISO B10 page dimensions */
    B10( 31,  44, DimUnits.mm),

    //C0(new RectDimInt(0, 0), new RectDimInt(0, 0), "917 × 1297"),
    //C1(new RectDimInt(0, 0), new RectDimInt(0, 0), "648 × 917"),
    //C2(new RectDimInt(0, 0), new RectDimInt(0, 0), "458 × 648"),
    //C3(new RectDimInt(0, 0), new RectDimInt(0, 0), "324 × 458"),
    //C4(new RectDimInt(0, 0), new RectDimInt(0, 0), "229 × 324"),
    //C5(new RectDimInt(0, 0), new RectDimInt(0, 0), "162 × 229"),
    //C6(new RectDimInt(0, 0), new RectDimInt(0, 0), "114 × 162"),
    //C7(new RectDimInt(0, 0), new RectDimInt(0, 0),  "81 × 114"),
    //C8(new RectDimInt(0, 0), new RectDimInt(0, 0),  "57 × 81"),
    //C9(new RectDimInt(0, 0), new RectDimInt(0, 0),  "40 × 57"),
    //C10(new RectDimInt(0, 0), new RectDimInt(0, 0), "28 × 40")

    /** ISO C0 page dimensions */
    C0(917,1297, DimUnits.mm),
    /** ISO C1 page dimensions */
    C1(648, 917, DimUnits.mm),
    /** ISO C2 page dimensions */
    C2(458, 648, DimUnits.mm),
    /** ISO C3 page dimensions */
    C3(324, 458, DimUnits.mm),
    /** ISO C4 page dimensions */
    C4(229, 324, DimUnits.mm),
    /** ISO C5 page dimensions */
    C5(162, 229, DimUnits.mm),
    /** ISO C6 page dimensions */
    C6(114, 162, DimUnits.mm),
    /** ISO C7 page dimensions */
    C7( 81, 114, DimUnits.mm),
    /** ISO C8 page dimensions */
    C8( 57,  81, DimUnits.mm),
    /** ISO C9 page dimensions */
    C9( 40,  57, DimUnits.mm),
    /** ISO C10 page dimensions */
    C10(28,  40, DimUnits.mm)
    ;
    
    private static final double WIDTH_CPI = 10.1;
    private static final double HEIGHT_LPI = 6;
    //private static final double WIDTH_MARGIN_IN = 0.375;
    //private static final double HEIGHT_MARGIN_IN = 0.375;
    private static final double WIDTH_MARGIN_IN = 0.5;
    private static final double HEIGHT_MARGIN_IN = 0.5;
    private final RectDimInt mPortraitDims;
    private final RectDimInt mLandscapeDims;
    private final String mDescription;

    private enum DimUnits
    {
        inches, mm
    };

    private final double MM_PER_INCH = 25.4;

    /**
     * Constructor for class PlainTextPageDims
     *
     * @param portraitDims Dimensions for this pag in portrait.
     * @param landscapeDims Dimensions for this pag in landscape.
     * @param description String describing the dimensions to user.
     *
     ***********************************************************************
     */
    private PlainTextPageDims(
        RectDimInt portraitDims, RectDimInt landscapeDims, String description)
    {
        mPortraitDims = portraitDims;
        mLandscapeDims = landscapeDims;
        mDescription = description;
    } /* PlainTextPageDims */

    /**
     * Constructor for class PlainTextPageDims based on dimensions.
     *
     * This only provides a close approximation that should only be used
     * when testing reality.
     *
     * @param portraitDims Dimensions for this pag in portrait.
     * @param landscapeDims Dimensions for this pag in landscape.
     * @param description String describing the dimensions to user.
     *
     ***********************************************************************
     */
    private PlainTextPageDims(double width, double height, DimUnits units)
    {
        mPortraitDims = createPortraitDims(width, height, units);
        mLandscapeDims = createLandscapeDims(width, height, units);
        mDescription = "";
    } /* PlainTextPageDims */

    private PlainTextPageDims(PlainTextPageDims other)
    {
        this(other.mPortraitDims, other.mLandscapeDims, other.mDescription);
    } /* PlainTextPageDims */

    /**
     * Gets the description string for this page.
     *
     * @return The description string for this page.
     *
     ***********************************************************************
     */
    public final String getDescription()
    {
        return mDescription;
    }

    /**
     * Gets the Landscape dimensions, maximum characters, for this page.
     *
     * @return The Landscape dimensions, maximum characters, for this page.
     *
     ***********************************************************************
     */
    public final RectDimInt getLandscapeDims()
    {
        return mLandscapeDims;
    }

    /**
     * Gets the Portrait dimensions, maximum characters, for this page.
     *
     * @return The Portrait dimensions, maximum characters, for this page.
     *
     ***********************************************************************
     */
    public final RectDimInt getPortraitDims()
    {
        return mPortraitDims;
    }

    /**
     * Gets the dimensions, maximum characters, for this page given an
     * orientation selection.
     *
     * @param isLandscape Set true to get Landscape dimensions, false
     *      for Portrait.
     *
     * @return The dimensions, maximum characters, for this page in
     *      the selected orientation.
     *
     ***********************************************************************
     */
    public final RectDimInt getDims(boolean isLandscape)
    {
        RectDimInt result;

        if (isLandscape)
        {
            result = mLandscapeDims;
        }
        else
        {
            result = mPortraitDims;
        }
        return result;
    }

    private double mmToIn(double val)
    {
        return val / MM_PER_INCH;
    }

    private int createPageDimChars(
        double length, double margin, double cpUnit)
    {
        //int result = (int)(0.5 + ((length - margin) * cpUnit));
        int result = (int)( ((length - margin) * cpUnit));
        /*
        System.out.println(
            "cPDC: ((" + Double.toString(length)
            + "- "   + Double.toString(margin)
            + ") * " + Integer.toString(cpUnit)
            + ") = " + Double.toString((length - margin) * cpUnit));
            //+ " -> " + Integer.toString(result)
            //);
        //*/
        return result;
    } /* createPageDimChars */

    private RectDimInt createPortraitDims(
        double width, double height, DimUnits units)
    {
        double widthIn =
            ((DimUnits.inches == units) ? width : mmToIn(width));
        double heightIn =
            ((DimUnits.inches == units) ? height : mmToIn(height));
        RectDimInt result =
            new RectDimInt(
                createPageDimChars(widthIn, WIDTH_MARGIN_IN, WIDTH_CPI),
                createPageDimChars(heightIn, HEIGHT_MARGIN_IN, HEIGHT_LPI)
            );
        return result;
    } /* createPortraitDims */

    private RectDimInt createLandscapeDims(
        double width, double height, DimUnits units)
    {
        double widthIn =
            ((DimUnits.inches == units) ? width : mmToIn(width));
        double heightIn =
            ((DimUnits.inches == units) ? height : mmToIn(height));
        RectDimInt result =
            new RectDimInt(
                createPageDimChars(heightIn, HEIGHT_MARGIN_IN, WIDTH_CPI),
                createPageDimChars(widthIn, WIDTH_MARGIN_IN, HEIGHT_LPI)
            );
        return result;
    } /* createLandscapeDims */
}
