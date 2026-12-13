package com.etnet.utilities;

import java.util.ArrayList;
import java.util.List;

/**
 * @classname : JsonReader.java
 * @author : chris
 * @version :
 * @data : 2010-6-1
 */
public class JsonReader {

    public static List<String> readJson(String jsString) {
        List<String> readList = new ArrayList<String>();
        String[] strings = jsString.split("\\$");
        StringBuilder comp = new StringBuilder();
        for (int i = 0; i < strings.length; i++) {
            String string = strings[i];
            if (string.endsWith("}")) {
                comp.append(string);
                readList.add(comp.toString());
                comp = new StringBuilder();
            } else {
                comp.append(string);
                comp.append("$");
            }

        }

        return readList;
    }
}
