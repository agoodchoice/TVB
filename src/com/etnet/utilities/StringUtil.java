package com.etnet.utilities;

import java.util.ArrayList;
import java.util.List;

/**
 * @classname : CSVTEST.java
 * @author : chris
 * @version :
 * @data : 2010-4-1
 */

public class StringUtil {

    /**
     * build array(String) with csv format
     * 
     * @param param
     * @return
     * @throws Exception
     *             CSV Format error
     */
    public static String[] buildCsvArray(String param) throws Exception {
        long t1 = System.currentTimeMillis();
        List<String> list = new ArrayList<String>();
        int len = param.length();
        char comma = ',';
        char quot = '"';
        boolean csvMode = false; // start and end with double quotation

        // abc, ,, "n/a, n/a", "", "abc"
        int i = 0;
        while (i < len) {
            char key = param.charAt(i);
            if (len > 0 && quot == key) {
                csvMode = true;
                i++;
            } else {
                csvMode = false;
            }
            if (i < len) {
                if (csvMode)
                    i = processingCSV(list, param, i);
                else
                    i = processingWord(list, param, i);
            }
        }
        // add text if last char is comma, example: "a,b," -> "a", "b", ""
        if (comma == param.charAt(len - 1))
            list.add("");
        String[] text = list.toArray(new String[0]);
        return text;

    }

    /**
     * process the space between work and work, and return next work start index
     * 
     * @param param
     *            csv string "abc,    def"
     * @param i
     *            the previous word end index, sample: 4
     * @return the next work start index, samele: 8
     */
    private static int processClose(String param, int i) {
        int len = param.length();
        if (i >= len)
            return i;
        char c = param.charAt(i);
        while (' ' == c && i < len - 1) {
            i++;
            c = param.charAt(i);
        }
        return i;
    }

    /**
     * generate word in csv mode, and add into list
     * 
     * @param list
     * @param param
     *            csv string
     * @param i
     *            work start index
     * @return end of this work's index
     */
    private static int processingCSV(List<String> list, String param, int i) {
        StringBuffer sb = new StringBuffer("");
        int len = param.length();
        if (i + 1 >= len) {
            list.add(sb.toString());
            return i;
        }
        char c = param.charAt(i);
        char cc = param.charAt(i + 1);
        char comma = ',';
        char quot = '"';
        while (c != quot || cc != comma) {
            if (c == quot && cc == quot)
                i++;
            sb.append(c);
            c = param.charAt(++i);
            if (i + 1 >= len)
                break;
            cc = param.charAt(i + 1);
        }
        list.add(sb.toString());
        i = processClose(param, i + 2);
        return i;
    }

    /**
     * generate word in non-csv mode, and add into list
     * 
     * @param list
     * @param param
     *            string
     * @param i
     *            start of this work's index
     * @return end of this work's index
     */
    private static int processingWord(List<String> list, String param, int i) {
        StringBuffer sb = new StringBuffer("");
        int len = param.length();
        if (i >= len) {
            list.add(sb.toString());
            return i;
        }
        char comma = ',';
        for (; i < len; i++) {
            char c = param.charAt(i);
            if (c != comma)
                sb.append(c);
            else
                break;
        }
        list.add(sb.toString());
        i = processClose(param, ++i);
        return i;
    }

    public static String getOnlyNumerics(String str) {

        if (str == null) {
            return null;
        }

        StringBuffer strBuff = new StringBuffer();
        char c;

        for (int i = 0; i < str.length(); i++) {
            c = str.charAt(i);

            if (Character.isDigit(c)) {
                strBuff.append(c);
            }
        }
        return strBuff.toString();
    }

    public static void main(String[] args) {
        //
        // buildCsvArray("");
    }

}
