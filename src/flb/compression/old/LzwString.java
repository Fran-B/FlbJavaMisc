/**
 *
 * Copyright (C) 2024 Francis L. Belliveau
 *
 * @since 20241129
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
// 
//
package flb.compression.old;

import java.util.HashMap;
import java.util.Map;

/**
 * LZW compression methods for strings.
 *
 *
 ***************************************************************************
 */
public class LzwString {

    /**
     * Default constructor.
     *
     ***********************************************************************
     */
    public LzwString() {
        // nothing needed here
    }

    /**
     * Method to compress a {@link String}.
     *
     * @param input {@link String} to compress.
     *
     * @return {@link String} containing the compressed result.
     *
     ***********************************************************************
     */
    public static String compress(String input) {
        int dictSize = 256;
        Map<String, Integer> dictionary = new HashMap<>();
        for (int i = 0; i < 256; i++) {
            dictionary.put("" + (char) i, i);
        }

        String current = "";
        StringBuilder output = new StringBuilder();
        for (char c : input.toCharArray()) {
            String next = current + c;
            if (dictionary.containsKey(next)) {
                current = next;
            } else {
                output.append(dictionary.get(current));
                dictionary.put(next, dictSize++);
                current = "" + c;
            }
        }

        if (!current.isEmpty()) {
            output.append(dictionary.get(current));
        }
        return output.toString();
    }

    /**
     * Method to decompress a compressed {@link String}.
     *
     * @param compressed {@link String} containing compress info to
     *      decompress.
     *
     * @return {@link String} containing decompressed result.
     *
     ***********************************************************************
     */
    public static String decompress(String compressed) {
        int dictSize = 256;
        Map<Integer, String> dictionary = new HashMap<>();
        for (int i = 0; i < 256; i++) {
            dictionary.put(i, "" + (char) i);
        }

        StringBuilder output = new StringBuilder();
        String prev = "";
        for (String code : compressed.split(",")) {
            int codeInt = Integer.parseInt(code);
            String entry = dictionary.get(codeInt);
            if (entry == null) {
                entry = prev + prev.charAt(0);
            }
            output.append(entry);
            if (!prev.isEmpty()) {
                dictionary.put(dictSize++, prev + entry.charAt(0));
            }
            prev = entry;
        }
        return output.toString();
    }

    /**
     * Main method allowing this object to be called as an application,
     *
     * @param args Argument array passed to the application.
     *
     ***********************************************************************
     */
    public static void main(String[] args) {
        String text = "TOBEORNOTTOBEORTOBEORNOT";
        String compressed = compress(text);
        String decompressed = decompress(compressed);

        System.out.println("Original: " + text);
        System.out.println("Compressed: " + compressed);
        System.out.println("Decompressed: " + decompressed);
    }
}
