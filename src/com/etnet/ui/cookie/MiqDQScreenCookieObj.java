package com.etnet.ui.cookie;

import com.etnet.client.StaticConst;

public class MiqDQScreenCookieObj {
    private final String mainSplitStr = "|";
    private String topCode;
    private String bottomCode;
    private int tab;

    public void resetCookie() {
        // System.err.println("[" + this.getClass().getSimpleName() + "] reset()");
        this.setTab(0);
        this.setTopCode("1");
        this.setBottomCode("5");
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("________________________________________________________\n");
        sb.append("tab = ").append(this.getTab()).append("\n");
        sb.append("topCode = ").append(this.getTopCode()).append("\n");
        sb.append("bottomCode = ").append(this.getBottomCode()).append("\n");
        sb.append("________________________________________________________\n");

        return sb.toString();
    }

    public void readCookie() {
        String str = CookieManager.getValue(StaticConst.COOKIE_MIQ_DQ);
        if ((str != null) && (!str.trim().equals(""))) {
            this.parseCookieStr(str);
        } else {
            this.resetCookie();
            this.writeCookie();
        }
        // System.out.println("cookieObj as follow: \n" + this);
    }

    public void writeCookie() {
        CookieManager.setValue(StaticConst.COOKIE_MIQ_DQ, this.buildCookieStr());
    }

    public void parseCookieStr(String str) {
        if ((str != null) && (!str.trim().equals(""))) {
            String[] values = str.split("\\" + mainSplitStr);
            if (values.length == 3) {
                this.setTab(this.parseStrToInt(values[0]));
                this.setTopCode(values[1]);
                this.setBottomCode(values[2]);
                return;
            }
        }
        // System.out.println("[" + this.getClass().getSimpleName() + "] parseCookieStr() failed, str = " + str);
    }

    public String buildCookieStr() {
        String cookieStr = "";

        String str = "";

        str = this.getTab() + "";
        if ((str == null) || (str.trim().equals(""))) {
            str = " ";
        }
        cookieStr = cookieStr + str;

        str = this.getTopCode();
        if ((str == null) || (str.trim().equals(""))) {
            str = " ";
        }
        cookieStr = cookieStr + mainSplitStr + str;

        str = this.getBottomCode();
        if ((str == null) || (str.trim().equals(""))) {
            str = " ";
        }
        cookieStr = cookieStr + mainSplitStr + str;

        return cookieStr;
    }

    public String getTopCode() {
        return topCode;
    }

    public void setTopCode(String topCode) {
        this.topCode = topCode;
        this.writeCookie();
    }

    public String getBottomCode() {
        return bottomCode;
    }

    public void setBottomCode(String bottomCode) {
        this.bottomCode = bottomCode;
        this.writeCookie();
    }

    public int getTab() {
        return tab;
    }

    public void setTab(int tab) {
        this.tab = tab;
        this.writeCookie();
    }

    private int parseStrToInt(String str) {
        int result = 0;
        if (str != null) {
            try {
                result = Integer.parseInt(str);
            } catch (NumberFormatException e) {
                // e.printStackTrace();
                System.err.println("[" + this.getClass().getSimpleName() + "] parseStrToInt() err, str = " + str);
            }
        }
        return result;
    }
}
