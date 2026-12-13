package com.etnet.ui.broker.brokermonitor.bean;

import com.etnet.storage.struct.brokermonitorstruct.CodeInfo;
import com.etnet.ui.translog.Util;

public class DetailInfo {
    int spread;

    public int getSpread() {
        return spread;
    }

    public void setSpread(int spread) {
        this.spread = spread;
    }

    String code;
    String name;
    int count;

    String showCode;

    public String getName() {
        if (name == null)
            name = "";
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public void update(CodeInfo codeInfo) {
        this.code = codeInfo.getCode();
        if (code != null)
            this.showCode = Util.formatCode(code);
        this.count = this.count + codeInfo.getCount();
        if (this.name == null && code != null) {
            // this.name = Util.getSecName(code);
            this.name = Util.getSecName(code, true);
        }
    }

    public String getShowCode() {
        return showCode;
    }

    public void setShowCode(String showCode) {
        this.showCode = showCode;
    }
}
