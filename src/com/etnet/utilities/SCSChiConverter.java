package com.etnet.utilities;

/**
 * Utility class to convert some symbols and the Chinese word "Hang" in "Hang Seng Bank". This class is more or less the
 * same as ChiConverter except the following: - 1. The lists of oldWord & newWord contains the word "Hang" - F9DA.
 * Others are symbols need to be corrected. 2. correctChars(byte[] b) method comes from ChiAsciiConverter
 * <p>
 * Title:
 * </p>
 * <p>
 * Description:
 * </p>
 * <p>
 * Copyright: Copyright (c) 2002
 * </p>
 * <p>
 * Company:
 * </p>
 * 
 * @author unascribed
 * @version 1.0
 */

public class SCSChiConverter {
    protected static final char[] map = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E',
            'F' };

    // pass in double byte which need to correct
    protected static String[] oldWord = { "A1FE", "F9DA", "C8D4", "8C73" };

    protected static String[] newWord = { "A2AC", "ABED", "A140", "A24C" };

    protected static byte[][] oldBytes = null;

    protected static byte[][] newBytes = null;

    private static String strSupportedBig5Encoding = null;

    // convert the wrong & correct word from Hex -> byte
    static {
        oldBytes = new byte[oldWord.length][2];
        newBytes = new byte[oldWord.length][2];
        for (int i = 0; i < oldWord.length; i++) {
            oldBytes[i][0] = vToByte(oldWord[i].substring(0, 2));
            oldBytes[i][1] = vToByte(oldWord[i].substring(2, 4));
            newBytes[i][0] = vToByte(newWord[i].substring(0, 2));
            newBytes[i][1] = vToByte(newWord[i].substring(2, 4));
        }

        // To test the system support big5
        byte[] btTest = new byte[3];
        btTest[0] = (byte) 0xA1;
        btTest[1] = (byte) 0xB1;
        btTest[2] = 0;

        if (strSupportedBig5Encoding == null) {
            try {
                new String(btTest, "Big5_HKSCS");
                strSupportedBig5Encoding = "Big5_HKSCS";
            } catch (java.io.UnsupportedEncodingException ex) {
                strSupportedBig5Encoding = null;
            }
        }
        if (strSupportedBig5Encoding == null) {
            try {
                new String(btTest, "Big5");
                strSupportedBig5Encoding = "Big5";
            } catch (java.io.UnsupportedEncodingException ex) {
                strSupportedBig5Encoding = null;
            }
        }
        if (strSupportedBig5Encoding == null) {
            // IQLogWriter.error("Chi", "Your system do not support 'Big5' charset.");
            System.err.println("Your system do not support 'Big5' charset.");
        }
    }

    // convert to byte
    protected static byte vToByte(String c) {
        byte b = 0;
        for (int i = 0; i < map.length; i++) {
            if (c.charAt(0) == map[i]) {
                b = (byte) i;
                break;
            }
        }
        b = (byte) (b << 4);
        for (int i = 0; i < map.length; i++) {
            if (c.charAt(1) == map[i]) {
                b = (byte) (b | i);
                break;
            }
        }
        return b;
    }

    public static void convertCh2Eng(byte[] bText, String strLogInfo) {
        for (int k = 0; k < bText.length; k++) {
            if (bText[k] == -95/* 0xA1 */|| bText[k] == 63/* 0x3F */) {
                if (bText[k + 1] == 105/* 0x69 */) {
                    bText[k] = ' ';
                    bText[k + 1] = '[';
                    k++;
                    // break;
                } else if (bText[k + 1] == 106/* 0x6A */) {
                    bText[k] = ']';
                    bText[k + 1] = ' ';
                    k++;
                    // break;
                }
                continue;
            }

            if (bText[k] == -93/* 0xA3 */) {
                if (bText[k + 1] == 115/* 0x73 */) {
                    bText[k] = '-';
                    bText[k + 1] = ' ';
                    k++;
                    // break;
                }
                continue;
            }

            if (bText[k] == -90/* 0xA6 */) {
                if (bText[k + 1] == 115/* 0x73 */) {
                    bText[k] = '\'';
                    bText[k + 1] = ' ';
                    k++;
                    // break;
                }
                continue;
            }

            // Remove non English words
            if ((bText[k] & 0x80) == 0x80) {
                // IQLogWriter.warn("Text", "Found Non-English words in English Text: @("+k+")["
                // + Integer.toHexString(0x0FF&bText[k]) + "]");
                // IQLogWriter.info("Text", strLogInfo + ", Text: " + new String(bText));
                System.err.println("Found Non-English words in English Text: @(" + k + ")["
                        + Integer.toHexString(0x0FF & bText[k]) + "]");
                bText[k] = ' ';
            }
        }
    }

    /**
     * Adapted the version in ChiAsciiConverter.java This method also handles when the argument is null (i.e. the
     * calling class needs not check the arguement before passing it into this method).
     * 
     * @param b
     * @return
     */
    public static byte[] correctChars(byte[] b) {
        if (b == null || b.length <= 0)
            return b;

        int nUpBound = b.length - 1;
        for (int i = 0; i <= nUpBound; i++) {
            if (b[i] >= 33 && b[i] <= 127)// ascii code
            {
                continue;
            }
            if (i == nUpBound) // the last byte
            {
                b[i] = (byte) 32;
                break;
            }

            // chinese character
            if ((0x80 & b[i]) == 0x80) {
                for (int j = 0; j < oldWord.length; j++) {
                    if (oldBytes[j][0] == b[i] && oldBytes[j][1] == b[i + 1]) {
                        b[i] = newBytes[j][0];
                        b[i + 1] = newBytes[j][1];
                        break;
                    }
                }
                i++;
            }
        }

        return b;
    }

    public static String correctToChinaString(byte[] b) {
        return convertToChinaString(correctChars(b));
    }

    public static String convertToChinaString(Object o) {
        if (o == null) {
            return "";
        }

        String strLine = "";
        if (o instanceof String) {
            strLine = (String) o;
        } else if (o instanceof byte[]) {
            byte[] btLine = (byte[]) o;
            if (strSupportedBig5Encoding == null) {
                strLine = new String(btLine);
            } else {
                try {
                    strLine = new String(btLine, strSupportedBig5Encoding);
                } catch (java.io.UnsupportedEncodingException ex) {
                    strLine = "";
                }
            }
        } else {
            // IQLogWriter.error("Chi", "Error data for Chinese words.");
            System.err.println("Error data for Chinese words.");
            strLine = "";
        }
        return strLine;
    }

};
