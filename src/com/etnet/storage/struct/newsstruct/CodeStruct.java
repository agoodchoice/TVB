package com.etnet.storage.struct.newsstruct;

import java.util.ArrayList;
import java.util.List;

/**
 * The struct is used for RelatedNewsPanel changing to NewsScreen
 * 
 * @classname : CodeStruct.java
 * @author : chris
 * @version :
 * @data : 2010-11-8
 */
public class CodeStruct {

    private String code;
    private String underlying;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getUnderlying() {
        return underlying;
    }

    public void setUnderlying(String underlying) {
        this.underlying = underlying;
    }

    public String toCode() {
        return code;
    }

    public String toAllCode() {
        String allCode = "";
        if (code != null) {
            allCode += code;
        }
        if (underlying != null) {
            allCode = allCode + "$" + underlying;
        }
        return allCode;
    }

    public List<String> toList() {
        List<String> list = new ArrayList<String>();
        if (code != null) {
            list.add(code);
        }
        if (underlying != null) {
            list.add(underlying);
        }
        return list;
    }

    public CodeStruct clone() {
        CodeStruct codeStruct = new CodeStruct();
        codeStruct.setCode(code);
        codeStruct.setUnderlying(underlying);
        return codeStruct;
    }

}
