package com.etnet.storage.struct.newsstruct;

/**
 * The info is the interface between NewsScreen and NewsStorage.
 * 
 * @classname : NewsFilterInfo.java
 * @author : chris
 * @version :
 * @data : 2010-7-6
 */
public class NewsFilterInfo {

    private CodeStruct codeStruct;// relateCode
    private String keyword;// keyword
    private String target;// The info is keyword or filter
    private String type;// type
    private String lang;// language
    private String newsID;// the default selected news

    public CodeStruct getCodeStruct() {
        return codeStruct;
    }

    public void setCodeStruct(CodeStruct codeStruct) {
        this.codeStruct = codeStruct;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(keyword);
        if (target != null) {
            sb.append("  [" + target + "] " + " " + type);
        }
        return sb.toString();
    }

    public String toCookieString() {
        StringBuilder sb = new StringBuilder();
        if (codeStruct == null) {
            sb.append("null");
        } else {
            sb.append(codeStruct.toAllCode());
        }
        sb.append("|");
        sb.append(keyword);
        sb.append("|");
        sb.append(target);
        sb.append("|");
        sb.append(type);
        sb.append("|");
        sb.append(lang);
        return sb.toString();
    }

    public String getNewsID() {
        return newsID;
    }

    public void setNewsID(String newsID) {
        this.newsID = newsID;
    }

}
