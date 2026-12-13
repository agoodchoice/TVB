package com.etnet.utilities;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

/**
 * It's for parsing the CSV data.
 * 
 * @classname : CSVParse.java
 * @author : Chris
 * @version :
 * @date : 2009-11-8
 */
public class CSVParse {
    private static Vector<String> vContent = null;

    static String newLineStr;

    /**
     * @param parentStr
     * @param parameter
     * @return
     */
    public static int containsNumber(String parentStr, String parameter) {
        int containNumber = 0;
        if (parentStr == null || parentStr.equals("")) {
            return 0;
        }
        if (parameter == null || parameter.equals("")) {
            return 0;
        }
        for (int i = 0; i < parentStr.length(); i++) {
            i = parentStr.indexOf(parameter, i);
            if (i > -1) {
                i = i + parameter.length();
                i--;
                containNumber = containNumber + 1;
            } else {
                break;
            }
        }
        return containNumber;
    }

    public static void main(String[] args) {
        getFileContentMap("industry-stk.csv", "\t");
    }

    public static List<Map> getFileContentList(String filePath) {
        String line = null;
        List<Map> mapList = new ArrayList<Map>();
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(CSVParse.class.getClassLoader()
                    .getResourceAsStream("config/" + filePath)));
            Map<String, String> map = new HashMap<String, String>();
            Map<String, List<String>> map1 = new HashMap<String, List<String>>();

            for (int i = 0; (line = br.readLine()) != null; i++) {
                String strings[] = line.split("\t");
                map.put(strings[1].trim(), strings[0]);
                List<String> list = null;
                if ((list = map1.get(strings[0])) == null) {
                    list = new ArrayList<String>();
                    map1.put(strings[0], list);
                }
                list.add(strings[1]);
            }
            mapList.add(map);
            mapList.add(map1);
            br.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mapList;
    }

    public static Map<String, String[]> getFileContentMap(String filePath, String target) {
        String line = null;
        Map<String, String[]> map = new HashMap<String, String[]>();
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(CSVParse.class.getClassLoader()
                    .getResourceAsStream("config/" + filePath), "UTF-8"));
            for (int i = 0; (line = br.readLine()) != null; i++) {
                String strings[] = line.split(target);
                String[] list = new String[strings.length - 1];
                System.arraycopy(strings, 1, list, 0, strings.length - 1);
                map.put(strings[0].trim(), list);
            }
            br.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }

    public static Vector<String> getLineContentVector(String s) throws IOException, Exception {
        newLineStr = s;
        if (readCSVNextRecord() != null) {
            return vContent;
        }
        return null;
    }

    /**
     * @param p_String
     * @return
     */
    public static boolean isQuoteAdjacent(String p_String) {
        boolean ret = false;
        String temp = p_String;
        temp = temp.replace("\"\"", "");
        if (temp.indexOf("\"") == -1) {
            ret = true;
        }
        return ret;
    }

    /**
     * @param p_String
     * @return
     */
    public static boolean isQuoteContained(String p_String) {
        boolean ret = false;
        if (p_String == null || p_String.equals("")) {
            return false;
        }
        if (p_String.indexOf("\"") > -1) {
            ret = true;
        }
        return ret;
    }

    /**
     * @param lineStr
     * @return
     */
    public static String[] readAtomString(String lineStr) {
        String atomString = "";
        String orgString = "";
        String[] ret = new String[2];
        boolean isAtom = false;
        String[] commaStr = lineStr.split(",");
        while (!isAtom) {
            if (commaStr.length < 1) {
                lineStr = "";
                isAtom = true;
                break;
            }
            for (String str : commaStr) {
                if (!atomString.equals("")) {
                    atomString = atomString + ",";
                }
                atomString = atomString + str;
                orgString = atomString;
                if (!isQuoteContained(atomString)) {
                    isAtom = true;
                    break;
                } else {
                    if (!atomString.startsWith("\"")) {
                        isAtom = true;
                        break;
                    } else if (atomString.startsWith("\"")) {
                        if (containsNumber(atomString, "\"") % 2 == 0) {

                            String temp = atomString;
                            if (temp.endsWith("\"")) {
                                temp = temp.replace("\"\"", "");
                                if (temp.equals("")) {

                                    atomString = "";
                                    isAtom = true;
                                    break;
                                } else {
                                    temp = temp.substring(1, temp.lastIndexOf("\""));
                                    if (temp.indexOf("\"") > -1) {

                                        temp = atomString;
                                        temp = temp.substring(1);
                                        temp = temp.substring(0, temp.indexOf("\""))
                                                + temp.substring(temp.indexOf("\"") + 1);
                                        atomString = temp;
                                        isAtom = true;
                                        break;
                                    } else {
                                        temp = atomString;
                                        temp = temp.substring(1, temp.lastIndexOf("\""));
                                        temp = temp.replace("\"\"", "\"");
                                        atomString = temp;
                                        isAtom = true;
                                        break;
                                    }
                                }
                            } else {
                                temp = temp.substring(1, temp.indexOf('\"', 1))
                                        + temp.substring(temp.indexOf('\"', 1) + 1);
                                atomString = temp;
                                isAtom = true;
                                break;
                            }
                        } else {
                            if (!atomString.equals("\"")) {
                                String tempAtomStr = atomString.substring(1);
                                if (!isQuoteAdjacent(tempAtomStr)) {
                                    tempAtomStr = atomString.substring(1);
                                    int tempQutoIndex = tempAtomStr.indexOf("\"");
                                    tempAtomStr = tempAtomStr.substring(0, tempQutoIndex)
                                            + tempAtomStr.substring(tempQutoIndex + 1);
                                    atomString = tempAtomStr;
                                    isAtom = true;
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }
        if (lineStr.length() > orgString.length()) {
            lineStr = lineStr.substring(orgString.length());
        } else {
            lineStr = "";
        }
        if (lineStr.startsWith(",")) {
            if (lineStr.length() > 1) {
                lineStr = lineStr.substring(1);
            } else {
                lineStr = "";
            }
        }
        ret[0] = atomString;
        ret[1] = lineStr;
        return ret;
    }

    /**
     * @return
     * @throws Exception
     */
    public static Vector readCSVNextRecord() {
        if (vContent == null) {
            vContent = new Vector<String>();
        }
        vContent.removeAllElements();
        String logicLineStr = "";
        StringBuilder strb = new StringBuilder();
        boolean isLogicLine = false;
        try {
            while (!isLogicLine) {
                if (newLineStr == null) {
                    strb = null;
                    vContent = null;
                    isLogicLine = true;
                    break;
                }
                if (newLineStr.startsWith("#")) {
                    continue;
                }
                if (newLineStr.endsWith(",")) {
                    newLineStr = newLineStr + " ";
                }
                if (!strb.toString().equals("")) {
                    strb.append("\r\n");
                }
                strb.append(newLineStr);
                String oldLineStr = strb.toString();
                if (oldLineStr.indexOf(",") == -1) {
                    if (containsNumber(oldLineStr, "\"") % 2 == 0) {
                        isLogicLine = true;
                        break;
                    } else {
                        if (oldLineStr.startsWith("\"")) {
                            if (oldLineStr.equals("\"")) {
                                continue;
                            } else {
                                String tempOldStr = oldLineStr.substring(1);
                                if (isQuoteAdjacent(tempOldStr)) {
                                    continue;
                                } else {
                                    isLogicLine = true;
                                    break;
                                }
                            }
                        }
                    }
                } else {
                    String tempOldLineStr = oldLineStr.replace("\"\"", "");
                    int lastQuoteIndex = tempOldLineStr.lastIndexOf("\"");
                    if (lastQuoteIndex == 0) {
                        continue;
                    } else if (lastQuoteIndex == -1) {
                        isLogicLine = true;
                        break;
                    } else {
                        tempOldLineStr = tempOldLineStr.replace("\",\"", "");
                        lastQuoteIndex = tempOldLineStr.lastIndexOf("\"");
                        if (lastQuoteIndex == 0) {
                            continue;
                        }
                        if (tempOldLineStr.charAt(lastQuoteIndex - 1) == ',') {
                            continue;
                        } else {
                            isLogicLine = true;
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) {

        }
        if (strb == null) {
            return null;
        }
        logicLineStr = strb.toString();
        if (logicLineStr != null) {
            while (!logicLineStr.equals("")) {
                String[] ret = readAtomString(logicLineStr);
                String atomString = ret[0];
                logicLineStr = ret[1];
                // for testing
                if (atomString == null || atomString.equals("") || atomString.equals(" ")) {

                }

                vContent.add(atomString);
            }
        }
        return vContent;
    }

    /**
     * @return vContent
     */
    public Vector<String> getVContent() {
        return CSVParse.vContent;
    }

}
