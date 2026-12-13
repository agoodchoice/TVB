package com.etnet.ui.cookie;

import java.util.HashMap;
import java.util.Map;

import com.etnet.client.StaticConst;
import com.etnet.ui.miq.medmultiquote.MiqMQScreen;

public class MiqMQScreenCookieObj {
    private final String mainSplitStr = "|";
    private final int TOTAL = 4;
    private Map<Integer, String> codeMap = new HashMap<Integer, String>();

    public void resetCookie() {
        // System.err.println("[" + this.getClass().getSimpleName() + "] reset()");
        codeMap.clear();
        codeMap.put(MiqMQScreen.LEFT_TOP, "1");
        codeMap.put(MiqMQScreen.RIGHT_TOP, "5");
        codeMap.put(MiqMQScreen.LEFT_BOTTOM, "941");
        codeMap.put(MiqMQScreen.RIGHT_BOTTOM, "939");
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("________________________________________________________\n");
        sb.append("leftTopCode = ").append(codeMap.get(MiqMQScreen.LEFT_TOP)).append("\n");
        sb.append("rightTopCode = ").append(codeMap.get(MiqMQScreen.RIGHT_TOP)).append("\n");
        sb.append("leftBottomCode = ").append(codeMap.get(MiqMQScreen.LEFT_BOTTOM)).append("\n");
        sb.append("rightBottomCode = ").append(codeMap.get(MiqMQScreen.RIGHT_BOTTOM)).append("\n");
        sb.append("________________________________________________________\n");

        return sb.toString();
    }

    public void readCookie() {
        String str = CookieManager.getValue(StaticConst.COOKIE_MIQ_MQ);
        if ((str != null) && (!str.trim().equals(""))) {
            this.parseCookieStr(str);
        } else {
            this.resetCookie();
            this.writeCookie();
        }
        // System.out.println("cookieObj as follow: \n" + this);
    }

    public void writeCookie() {
        CookieManager.setValue(StaticConst.COOKIE_MIQ_MQ, this.buildCookieStr());
    }

    public void parseCookieStr(String str) {
        if ((str != null) && (!str.trim().equals(""))) {
            String[] codes = str.split("\\" + mainSplitStr);
            if (codes.length == TOTAL) {
                codeMap.put(MiqMQScreen.LEFT_TOP, codes[0]);
                codeMap.put(MiqMQScreen.RIGHT_TOP, codes[1]);
                codeMap.put(MiqMQScreen.LEFT_BOTTOM, codes[2]);
                codeMap.put(MiqMQScreen.RIGHT_BOTTOM, codes[3]);
                return;
            }
        }
        // System.out.println("[" + this.getClass().getSimpleName() + "] parseCookieStr() failed, str = " + str);
    }

    public String buildCookieStr() {
        String cookieStr = "";

        String code = "";

        code = codeMap.get(MiqMQScreen.LEFT_TOP);
        if ((code == null) || (code.trim().equals(""))) {
            code = " ";
        }
        cookieStr = cookieStr + code;

        code = codeMap.get(MiqMQScreen.RIGHT_TOP);
        if ((code == null) || (code.trim().equals(""))) {
            code = " ";
        }
        cookieStr = cookieStr + mainSplitStr + code;

        code = codeMap.get(MiqMQScreen.LEFT_BOTTOM);
        if ((code == null) || (code.trim().equals(""))) {
            code = " ";
        }
        cookieStr = cookieStr + mainSplitStr + code;
        code = codeMap.get(MiqMQScreen.RIGHT_BOTTOM);

        if ((code == null) || (code.trim().equals(""))) {
            code = " ";
        }
        cookieStr = cookieStr + mainSplitStr + code;

        cookieStr.replace("\\" + mainSplitStr, "");
        return cookieStr;
    }

    public void setCode(int viewPortPosition, String code) {
        codeMap.put(viewPortPosition, code);
        this.writeCookie();
    }

    public String getCode(int viewPortPosition) {
        return codeMap.get(viewPortPosition);
    }
}
