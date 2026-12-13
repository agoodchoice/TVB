package com.etnet.xml.datastruct;

public class ProductCodeName {
    public static final int TRADITIONAL_CHINESE = 0;
    public static final int SIMPLIFIED_CHINESE = 1;
    public static final int ENGLISH = 2;
    public String code = "";
    public String name = "";
    public String engName = "";
    public String simChiName = "";
    public String traChiName = "";
    public String shortEngName = "";
    public String shortSimChiName = "";
    public String shortTraChiName = "";

    public ProductCodeName() {
    }

    public String getShortName(int language) {
        switch (language) {
        case TRADITIONAL_CHINESE:
            return shortTraChiName;
        case SIMPLIFIED_CHINESE:
            return shortSimChiName;
        case ENGLISH:
            return shortEngName;
        }
        return "";
    }

    public String getName(int language) {
        switch (language) {
        case TRADITIONAL_CHINESE:
            return traChiName;
        case SIMPLIFIED_CHINESE:
            return simChiName;
        case ENGLISH:
            return engName;
        }
        return "";
    }
}
