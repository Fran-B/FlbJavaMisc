/**
 *
 * Copyright (C) 2025 Francis L. Belliveau 
 *
 * @author Francis L. Belliveau
 * @since 20250610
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
package flb.tests;

import java.util.Arrays;
import flb.util.XmlAttribute;
import flb.util.XmlBuilder;

/**
 * HTML document to test color rendering.
 * <p>
 *
 * HTML originally supported only 16 named colors, but that was later
 * expanded to 140 color names.  However, the JTextPane HTML renderer does
 * not support all of them.  This class provides the ability to generate an
 * HTML document for displaying all those colors along with some useful
 * combinations.
 *
 * </p><p>
 *
 * The enumeration used identifies the original 16 colors that are mostly
 * supported and also if they are dark enough to require a light forground
 * color rather than black.
 *
 * </p>
 ***************************************************************************
 */
public class HtmlColorTestDoc
{
    private static enum HtmlColors
    {
        Aqua(  true, false)
        ,Black( true, true)
        ,Blue(  true, true)
        ,Fushia(true, false)
        ,Gray(  true, false)
        ,Green( true, true)
        ,Lime(  true, false)
        ,Maroon(true, true)
        ,Navy(  true, true)
        ,Olive( true, true)
        ,Purple(true, true)
        ,Red(   true, true)
        ,Silver(true, false)
        ,Teal(  true, true)
        ,White(  true, false)
        ,Yellow(true, false)

        ,AliceBlue      (false, false)
        ,AntiqueWhite   (false, false)
        ,Aquamarine     (false, false)
        ,Azure          (false, false)
        ,Beige          (false, false)
        ,Bisque         (false, false)
        ,BlanchedAlmond (false, false)
        ,BlueViolet     (false, true)
        ,Brown          (false, true)
        ,BurlyWood      (false, false)
        ,CadetBlue      (false, true)
        ,Chartreuse     (false, false)
        ,Chocolate      (false, true)
        ,Coral          (false, false)
        ,CornflowerBlue (false, true)
        ,Cornsilk       (false, false)
        ,Crimson        (false, true)
        ,Cyan           (false, false)
        ,DarkBlue       (false, true)
        ,DarkCyan       (false, true)
        ,DarkGoldenRod  (false, true)
        ,DarkGray       (false, false)
        ,DarkGrey       (false, false)
        ,DarkGreen      (false, true)
        ,DarkKhaki      (false, false)
        ,DarkMagenta    (false, true)
        ,DarkOliveGreen (false, true)
        ,DarkOrange     (false, false)
        ,DarkOrchid     (false, true)
        ,DarkRed        (false, true)
        ,DarkSalmon     (false, false)
        ,DarkSeaGreen   (false, false)
        ,DarkSlateBlue  (false, true)
        ,DarkSlateGray  (false, true)
        ,DarkSlateGrey  (false, true)
        ,DarkTurquoise  (false, true)
        ,DarkViolet     (false, true)
        ,DeepPink       (false, true)
        ,DeepSkyBlue    (false, true)
        ,DimGray        (false, true)
        ,DimGrey        (false, true)
        ,DodgerBlue     (false, true)
        ,FireBrick      (false, true)
        ,FloralWhite    (false, false)
        ,ForestGreen    (false, true)
        ,Gainsboro      (false, false)
        ,GhostWhite     (false, false)
        ,Gold           (false, false)
        ,GoldenRod      (false, false)
        ,Grey           (false, true)
        ,GreenYellow    (false, false)
        ,HoneyDew       (false, false)
        ,HotPink        (false, false)
        ,IndianRed      (false, true)
        ,Indigo         (false, true)
        ,Ivory          (false, false)
        ,Khaki          (false, false)
        ,Lavender       (false, false)
        ,LavenderBlush  (false, false)
        ,LawnGreen      (false, false)
        ,LemonChiffon   (false, false)
        ,LightBlue      (false, false)
        ,LightCoral     (false, false)
        ,LightCyan      (false, false)
        ,LightGoldenRodYellow(false, false)
        ,LightGray      (false, false)
        ,LightGrey      (false, false)
        ,LightGreen     (false, false)
        ,LightPink      (false, false)
        ,LightSalmon    (false, false)
        ,LightSeaGreen  (false, true)
        ,LightSkyBlue   (false, false)
        ,LightSlateGray (false, true)
        ,LightSlateGrey (false, true)
        ,LightSteelBlue (false, false)
        ,LightYellow    (false, false)
        ,LimeGreen      (false, true)
        ,Linen          (false, false)
        ,Magenta        (false, true)
        ,MediumAquaMarine(false, false)
        ,MediumBlue     (false, true)
        ,MediumOrchid   (false, true)
        ,MediumPurple   (false, true)
        ,MediumSeaGreen (false, true)
        ,MediumSlateBlue(false, true)
        ,MediumSpringGreen(false, false)
        ,MediumTurquoise(false, false)
        ,MediumVioletRed(false, true)
        ,MidnightBlue   (false, true)
        ,MintCream      (false, false)
        ,MistyRose      (false, false)
        ,Moccasin       (false, false)
        ,NavajoWhite    (false, false)
        ,OldLace        (false, false)
        ,OliveDrab      (false, true)
        ,Orange         (false, false)
        ,OrangeRed      (false, true)
        ,Orchid         (false, false)
        ,PaleGoldenRod  (false, false)
        ,PaleGreen      (false, false)
        ,PaleTurquoise  (false, false)
        ,PaleVioletRed  (false, true)
        ,PapayaWhip     (false, false)
        ,PeachPuff      (false, false)
        ,Peru           (false, true)
        ,Pink           (false, false)
        ,Plum           (false, false)
        ,PowderBlue     (false, false)
        ,RebeccaPurple  (false, true)
        ,RosyBrown      (false, false)
        ,RoyalBlue      (false, true)
        ,SaddleBrown    (false, true)
        ,Salmon         (false, false)
        ,SandyBrown     (false, false)
        ,SeaGreen       (false, true)
        ,SeaShell       (false, false)
        ,Sienna         (false, true)
        ,SkyBlue        (false, false)
        ,SlateBlue      (false, true)
        ,SlateGray      (false, true)
        ,SlateGrey      (false, true)
        ,Snow           (false, false)
        ,SpringGreen    (false, false)
        ,SteelBlue      (false, true)
        ,Tan            (false, false)
        ,Thistle        (false, false)
        ,Tomato         (false, true)
        ,Turquoise      (false, false)
        ,Violet         (false, false)
        ,Wheat          (false, false)
        ,WhiteSmoke     (false, false)
        ,YellowGreen    (false, false)
        ;
        private final boolean mIsOrig;
        private final boolean mIsDark;
        
        HtmlColors(boolean isOrig, boolean isDark)
        {
            mIsOrig = isOrig;
            mIsDark = isDark;
        }
        public boolean isOrig()
        {
            return mIsOrig;
        }
        public boolean isDark()
        {
            return mIsDark;
        }
    }; /* enum HtmlColors

    /* *
     * Default constructor for class HtmlColorTestDoc
     *
     * [Details]
     *
     ***********************************************************************
     * /
    public HtmlColorTestDoc()
    {
        
    } /* HtmlColorTestDoc */

    public static XmlBuilder getColorTable(
        boolean origOnly, String initIndent)
    {
        XmlBuilder result = new XmlBuilder(initIndent);
        final int maxColCnt = 4;
        int colNum = 0;

        result.pushOpenElement("table");

        for (HtmlColors thisColor : HtmlColors.values())
        {
            if (thisColor.isOrig() || !origOnly)
            {
                if (0 == colNum)
                {
                    // start new row
                    result.pushOpenElement("tr");
                }
                addColorDataTableCell(result, thisColor);

                ++colNum;
                if (maxColCnt <= colNum)
                {
                    // end row
                    result.popCurrentElement(); // tr
                    colNum = 0;
                }
            }
        }
        if (0 < colNum)
        {
            result.popCurrentElement(); // tr
        }
        result.popCurrentElement(); // table

        return result;
    } /* getColorTable */

    public static XmlBuilder getOverlayTable(String initIndent)
    {
        XmlBuilder result = new XmlBuilder(initIndent);

        return result;
    } /* getOverlayTable */

    public static XmlAttribute getColorStyle(HtmlColors bkgColor)
    {
        return getColorStyle(bkgColor, bkgColor.isDark() ? "White" : "Black");
    }

    public static XmlAttribute getColorStyle(
        HtmlColors bkgColor, String fgColorStr)
    {
        StringBuilder buff = new StringBuilder();
        buff.append("background-color: ");
        buff.append(bkgColor.name());
        buff.append("; text-color: ");
        buff.append(fgColorStr);
        buff.append(";");
        return new XmlAttribute("style", buff.toString());
    }
    
    public static void addColorDataTableCell(
        XmlBuilder builder, HtmlColors bkgColor)
    {
        addColorDataTableCell(
            builder, bkgColor.name(), getColorStyle(bkgColor));
    } /* addColorDataTableCell */
    
    public static void addColorDataTableCell(
        XmlBuilder builder,
        String text,
        XmlAttribute style)
    {
        builder.addWholeElement("td", text, Arrays.asList(style));
    } /* addColorDataTableCell */
}
