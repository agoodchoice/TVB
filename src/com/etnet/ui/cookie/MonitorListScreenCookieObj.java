package com.etnet.ui.cookie;

import java.util.Vector;

import com.etnet.client.StaticConst;

public class MonitorListScreenCookieObj {
    /* Warrant base filter */
    private int baseWarType;
    private int baseWarPerMoneyness;
    private int baseWarPerOutQty;
    private int baseWarAvailableTrDay;
    private Vector<Integer> baseWarIssuers = new Vector<Integer>();

    /* Warrant advanced filter */
    private int advancedWarType;
    private int advancedWarMoneyness;
    private Vector<Integer> advancedWarIssuers = new Vector<Integer>();
    private String advancedWarPerMoneynessFrom;
    private String advancedWarPerMoneynessTo;
    private String advancedWarAvailableTrDayFrom;
    private String advancedWarAvailableTrDayTo;
    private String advancedWarPerOutQtyFrom;
    private String advancedWarPerOutQtyTo;
    private String advancedWarPerIVFrom;
    private String advancedWarPerIVTo;
    private String advancedWarPerPremFrom;
    private String advancedWarPerPremTo;
    private String advancedWarOutQtyFrom;
    private String advancedWarOutQtyTo;

    /* CBBC base filter */
    private int baseCbbcType;
    private int baseCbbcPerChgToCp;
    private int baseCbbcPerOutQty;
    private int baseCbbcAvailableTrDay;
    private Vector<Integer> baseCbbcIssuers = new Vector<Integer>();

    /* CBBC advanced filter */
    private int advancedCbbcType;
    private Vector<Integer> advancedCbbcIssuers = new Vector<Integer>();
    private String advancedCbbcPerChgToCpFrom;
    private String advancedCbbcPerChgToCpTo;
    private String advancedCbbcAvailableTrDayFrom;
    private String advancedCbbcAvailableTrDayTo;
    private String advancedCbbcPerOutQtyFrom;
    private String advancedCbbcPerOutQtyTo;
    private String advancedCbbcPerPremFrom;
    private String advancedCbbcPerPremTo;
    private String advancedCbbcOutQtyFrom;
    private String advancedCbbcOutQtyTo;

    private final String mainSplitStr = "|";
    private final String spiltStr01 = "&";
    private final String spiltStr02 = "~";
    private final String leftStr01 = "[";
    private final String rightStr01 = "]";
    private final String leftStr02 = "(";
    private final String rightStr02 = ")";

    public void readCookie() {
        String str = CookieManager.getValue(StaticConst.COOKIE_WAR_CBBC_MONITOR);
        if ((str != null) && (!str.trim().equals(""))) {
            this.parseCookieStr(str);
        } else {
            this.resetCookie();
            this.writeCookie();
        }
        // System.out.println("cookieObj as follow: \n" + this);
    }

    public void writeCookie() {
        CookieManager.setValue(StaticConst.COOKIE_WAR_CBBC_MONITOR, this.buildCookieStr());
    }

    public void parseCookieStr(String str) {
        if ((str != null) && (!str.trim().equals(""))) {
            String[] values = str.split("\\" + mainSplitStr);
            if (values.length == 4) {
                this.parseBaseWarFilterCookie(values[0]);
                this.parseAdvancedWarFilterCookie(values[1]);
                this.parseBaseCbbcFilterCookie(values[2]);
                this.parseAdvancedCbbcFilterCookie(values[3]);

                return;
            }
        }
        System.out.println("[" + this.getClass().getSimpleName() + "] parseCookieStr() failed, str = " + str);
    }

    public String buildCookieStr() {
        String warBaseFilterCookieStr = this.buildBaseWarFilterCookieStr();
        String warAdvancedFilterCookieStr = this.buildAdvancedWarFilterCookieStr();
        String cbbcBaseFilterCookieStr = this.buildBaseCbbcFilterCookieStr();
        String cbbcAdvancedFilterCookieStr = this.buildAdvancedCbbcFilterCookieStr();
        String monitorListScreenCookieStr = null;

        if ((warBaseFilterCookieStr == null) || (warBaseFilterCookieStr.trim().equals(""))) {
            warBaseFilterCookieStr = " ";
        }
        if ((warAdvancedFilterCookieStr == null) || (warAdvancedFilterCookieStr.trim().equals(""))) {
            warAdvancedFilterCookieStr = " ";
        }
        if ((cbbcBaseFilterCookieStr == null) || (cbbcBaseFilterCookieStr.trim().equals(""))) {
            cbbcBaseFilterCookieStr = " ";
        }
        if ((cbbcAdvancedFilterCookieStr == null) || (cbbcAdvancedFilterCookieStr.trim().equals(""))) {
            cbbcAdvancedFilterCookieStr = " ";
        }

        monitorListScreenCookieStr = warBaseFilterCookieStr + mainSplitStr + warAdvancedFilterCookieStr + mainSplitStr
                + cbbcBaseFilterCookieStr + mainSplitStr + cbbcAdvancedFilterCookieStr;
        return monitorListScreenCookieStr;
    }

    private void parseBaseWarFilterCookie(String str) {
        if ((str != null) && (!str.trim().equals(""))) {
            String[] values = str.split(spiltStr01);
            if (values.length == 5) {
                this.setBaseWarType(parseStrToInt(values[0]));
                this.parseIssuer(values[1], true, true);
                this.setBaseWarPerMoneyness(parseStrToInt(values[2]));
                this.setBaseWarPerOutQty(parseStrToInt(values[3]));
                this.setBaseWarAvailableTrDay(parseStrToInt(values[4]));
                return;
            }
        }
        System.out.println("[" + this.getClass().getSimpleName() + "] parseBaseWarFilterCookie() failed, str = " + str);
    }

    private void parseIssuer(String str, boolean isWar, boolean isBaseFilter) {
        Vector<Integer> issuersVector = isWar ? (isBaseFilter ? baseWarIssuers : advancedWarIssuers)
                : (isBaseFilter ? baseCbbcIssuers : advancedCbbcIssuers);
        issuersVector.clear();
        if ((str != null) && (!str.trim().equals(""))) {
            if ((str.startsWith(leftStr01)) && (str.endsWith(rightStr01))) {
                str = str.substring(1, str.length() - 1);
                String[] values = str.split(spiltStr02);
                if (values.length > 0) {
                    for (String s : values) {
                        if ((s != null) && (!s.trim().equals(""))) {
                            issuersVector.add(Integer.valueOf(s));
                        }
                    }
                }
                return;
            }
        }
        System.out.println("[" + this.getClass().getSimpleName() + "] parseIssuer() failed, str = " + str);
    }

    private String buildBaseWarFilterCookieStr() {
        String result = null;
        result = this.getBaseWarType() + spiltStr01 + this.buildIssuer(true, true) + spiltStr01
                + this.getBaseWarPerMoneyness() + spiltStr01 + this.getBaseWarPerOutQty() + spiltStr01
                + this.getBaseWarAvailableTrDay();
        return result;
    }

    private String buildIssuer(boolean isWar, boolean isBaseFilter) {
        Vector<Integer> issuersVector = isWar ? (isBaseFilter ? baseWarIssuers : advancedWarIssuers)
                : (isBaseFilter ? baseCbbcIssuers : advancedCbbcIssuers);
        String issuers = "";
        for (int i = 0; i < issuersVector.size(); i++) {
            if (i == (issuersVector.size() - 1)) {
                issuers = issuers + issuersVector.get(i).toString();
            } else {
                issuers = issuers + issuersVector.get(i).toString() + spiltStr02;
            }
        }
        issuers = leftStr01 + issuers + rightStr01;
        return issuers;
    }

    private void parseAdvancedWarFilterCookie(String str) {
        if ((str != null) && (!str.trim().equals(""))) {
            String[] values = str.split(spiltStr01);
            if (values.length == 9) {
                this.setAdvancedWarType(parseStrToInt(values[0]));
                this.setAdvancedWarMoneyness(parseStrToInt(values[1]));
                this.parseIssuer(values[2], true, false);

                String[] pair = this.parseFromToStrPair(values[3]);
                if (pair != null) {
                    this.advancedWarPerMoneynessFrom = pair[0];
                    this.advancedWarPerMoneynessTo = pair[1];
                }

                pair = this.parseFromToStrPair(values[4]);
                if (pair != null) {
                    this.advancedWarAvailableTrDayFrom = pair[0];
                    this.advancedWarAvailableTrDayTo = pair[1];
                }

                pair = this.parseFromToStrPair(values[5]);
                if (pair != null) {
                    this.advancedWarPerOutQtyFrom = pair[0];
                    this.advancedWarPerOutQtyTo = pair[1];
                }

                pair = this.parseFromToStrPair(values[6]);
                if (pair != null) {
                    this.advancedWarPerIVFrom = pair[0];
                    this.advancedWarPerIVTo = pair[1];
                }

                pair = this.parseFromToStrPair(values[7]);
                if (pair != null) {
                    this.advancedWarPerPremFrom = pair[0];
                    this.advancedWarPerPremTo = pair[1];
                }

                pair = this.parseFromToStrPair(values[8]);
                if (pair != null) {
                    this.advancedWarOutQtyFrom = pair[0];
                    this.advancedWarOutQtyTo = pair[1];
                }

                return;
            }
        }
        System.out.println("[" + this.getClass().getSimpleName() + "] parseAdvancedWarFilterCookie() failed, str = "
                + str);
    }

    private String buildAdvancedWarFilterCookieStr() {
        String result = null;
        result = this.getAdvancedWarType() + spiltStr01 + this.getAdvancedWarMoneyness() + spiltStr01
                + this.buildIssuer(true, false) + spiltStr01
                + this.buildFromToStrPair(this.getAdvancedWarPerMoneynessFrom(), getAdvancedWarPerMoneynessTo())
                + spiltStr01
                + this.buildFromToStrPair(this.getAdvancedWarAvailableTrDayFrom(), getAdvancedWarAvailableTrDayTo())
                + spiltStr01 + this.buildFromToStrPair(this.getAdvancedWarPerOutQtyFrom(), getAdvancedWarPerOutQtyTo())
                + spiltStr01 + this.buildFromToStrPair(this.getAdvancedWarPerIVFrom(), getAdvancedWarPerIVTo())
                + spiltStr01 + this.buildFromToStrPair(this.getAdvancedWarPerPremFrom(), getAdvancedWarPerPremTo())
                + spiltStr01 + this.buildFromToStrPair(this.getAdvancedWarOutQtyFrom(), getAdvancedWarOutQtyTo());
        return result;
    }

    private String[] parseFromToStrPair(String str) {
        if ((str != null) && (!str.trim().equals(""))) {
            if ((str.startsWith(leftStr02)) && (str.endsWith(rightStr02))) {
                str = str.substring(1, str.length() - 1);
                String[] values = str.split(spiltStr02);
                if (values.length == 2) {
                    return values;
                }
            }
        }

        return null;
    }

    private String buildFromToStrPair(String from, String to) {
        String result = "";
        if (from == null) {
            from = "";
        }
        if (to == null) {
            to = "";
        }

        result = from + spiltStr02 + to;
        result = leftStr02 + result + rightStr02;
        return result;
    }

    private void parseBaseCbbcFilterCookie(String str) {
        if ((str != null) && (!str.trim().equals(""))) {
            String[] values1 = str.split(spiltStr01);
            if (values1.length == 5) {
                this.setBaseCbbcType(parseStrToInt(values1[0]));
                this.parseIssuer(values1[1], false, true);
                this.setBaseCbbcPerChgToCp(parseStrToInt(values1[2]));
                this.setBaseCbbcPerOutQty(parseStrToInt(values1[3]));
                this.setBaseCbbcAvailableTrDay(parseStrToInt(values1[4]));

                return;
            }
        }
        System.out
                .println("[" + this.getClass().getSimpleName() + "] parseBaseCbbcFilterCookie() failed, str = " + str);
    }

    private String buildBaseCbbcFilterCookieStr() {
        String result = null;
        result = this.getBaseCbbcType() + spiltStr01 + this.buildIssuer(false, true) + spiltStr01
                + this.getBaseCbbcPerChgToCp() + spiltStr01 + this.getBaseCbbcPerOutQty() + spiltStr01
                + this.getBaseCbbcAvailableTrDay();
        return result;
    }

    private void parseAdvancedCbbcFilterCookie(String str) {
        if ((str != null) && (!str.trim().equals(""))) {
            String[] values = str.split(spiltStr01);
            if (values.length == 7) {
                this.setAdvancedCbbcType(parseStrToInt(values[0]));
                this.parseIssuer(values[1], false, false);

                String[] pair = this.parseFromToStrPair(values[2]);
                if (pair != null) {
                    this.advancedCbbcPerChgToCpFrom = pair[0];
                    this.advancedCbbcPerChgToCpTo = pair[1];
                }

                pair = this.parseFromToStrPair(values[3]);
                if (pair != null) {
                    this.advancedCbbcAvailableTrDayFrom = pair[0];
                    this.advancedCbbcAvailableTrDayTo = pair[1];
                }

                pair = this.parseFromToStrPair(values[4]);
                if (pair != null) {
                    this.advancedCbbcPerOutQtyFrom = pair[0];
                    this.advancedCbbcPerOutQtyTo = pair[1];
                }

                pair = this.parseFromToStrPair(values[5]);
                if (pair != null) {
                    this.advancedCbbcPerPremFrom = pair[0];
                    this.advancedCbbcPerPremTo = pair[1];
                }

                pair = this.parseFromToStrPair(values[6]);
                if (pair != null) {
                    this.advancedCbbcOutQtyFrom = pair[0];
                    this.advancedCbbcOutQtyTo = pair[1];
                }

                return;
            }
        }
        System.out.println("[" + this.getClass().getSimpleName() + "] parseAdvancedCbbcFilterCookie() failed, str = "
                + str);
    }

    private String buildAdvancedCbbcFilterCookieStr() {
        String result = null;
        result = this.getAdvancedCbbcType() + spiltStr01 + this.buildIssuer(false, false) + spiltStr01
                + this.buildFromToStrPair(this.getAdvancedCbbcPerChgToCpFrom(), getAdvancedCbbcPerChgToCpTo())
                + spiltStr01
                + this.buildFromToStrPair(this.getAdvancedCbbcAvailableTrDayFrom(), getAdvancedCbbcAvailableTrDayTo())
                + spiltStr01
                + this.buildFromToStrPair(this.getAdvancedCbbcPerOutQtyFrom(), getAdvancedCbbcPerOutQtyTo())
                + spiltStr01 + this.buildFromToStrPair(this.getAdvancedCbbcPerPremFrom(), getAdvancedCbbcPerPremTo())
                + spiltStr01 + this.buildFromToStrPair(this.getAdvancedCbbcOutQtyFrom(), getAdvancedCbbcOutQtyTo());
        return result;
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

    public void resetCookie() {
        // System.err.println("[" + this.getClass().getSimpleName() + "] reset()");

        /* warrant */
        baseWarType = 0;
        baseWarIssuers.clear();
        baseWarPerMoneyness = 0;
        baseWarPerOutQty = 0;
        baseWarAvailableTrDay = 1;

        advancedWarType = 0;
        advancedWarMoneyness = 0;

        advancedWarPerMoneynessFrom = "";
        advancedWarPerMoneynessTo = "";

        advancedWarAvailableTrDayFrom = "";
        advancedWarAvailableTrDayTo = "";

        advancedWarPerOutQtyFrom = "";
        advancedWarPerOutQtyTo = "";

        advancedWarPerIVFrom = "";
        advancedWarPerIVTo = "";

        advancedWarPerPremFrom = "";
        advancedWarPerPremTo = "";

        advancedWarOutQtyFrom = "";
        advancedWarOutQtyTo = "";

        /* CBBC */
        baseCbbcType = 0;
        baseCbbcIssuers.clear();
        baseCbbcPerChgToCp = 0;
        baseCbbcPerOutQty = 0;
        baseCbbcAvailableTrDay = 1;

        advancedCbbcType = 0;

        advancedCbbcPerChgToCpFrom = "";
        advancedCbbcPerChgToCpTo = "";

        advancedCbbcAvailableTrDayFrom = "";
        advancedCbbcAvailableTrDayTo = "";

        advancedCbbcPerOutQtyFrom = "";
        advancedCbbcPerOutQtyTo = "";

        advancedCbbcPerPremFrom = "";
        advancedCbbcPerPremTo = "";

        advancedCbbcOutQtyFrom = "";
        advancedCbbcOutQtyTo = "";
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("________________________________________________________\n");
        sb.append("baseWarType = ").append(baseWarType).append("\n");
        sb.append("baseWarIssuer = ").append(baseWarIssuers).append("\n");
        sb.append("baseWarPerMoneyness = ").append(baseWarPerMoneyness).append("\n");
        sb.append("baseWarPerOutQty = ").append(baseWarPerOutQty).append("\n");
        sb.append("baseWarAvailableTrDay = ").append(baseWarAvailableTrDay).append("\n");
        sb.append("\n");

        sb.append("advancedWarType = ").append(advancedWarType).append("\n");
        sb.append("advancedWarMoneyness = ").append(advancedWarMoneyness).append("\n");
        sb.append("advancedWarIssuers = ").append(advancedWarIssuers).append("\n");
        sb.append("advancedWarPerMoneyness = ").append(advancedWarPerMoneynessFrom).append(this.spiltStr02)
                .append(advancedWarPerMoneynessTo).append("\n");
        sb.append("advancedWarAvailableTrDay = ").append(advancedWarAvailableTrDayFrom).append(this.spiltStr02)
                .append(advancedWarAvailableTrDayTo).append("\n");
        sb.append("advancedWarPerOutQty = ").append(advancedWarPerOutQtyFrom).append(this.spiltStr02)
                .append(advancedWarPerOutQtyTo).append("\n");
        sb.append("advancedWarPerIV = ").append(advancedWarPerIVFrom).append(this.spiltStr02)
                .append(advancedWarPerIVTo).append("\n");
        sb.append("advancedWarPerPrem = ").append(advancedWarPerPremFrom).append(this.spiltStr02)
                .append(advancedWarPerPremTo).append("\n");
        sb.append("advancedWarOutQty = ").append(advancedWarOutQtyFrom).append(this.spiltStr02)
                .append(advancedWarOutQtyTo).append("\n");
        sb.append("\n");

        sb.append("baseCbbcType = ").append(baseCbbcType).append("\n");
        sb.append("baseCbbcIssuers = ").append(baseCbbcIssuers).append("\n");
        sb.append("baseCbbcPerChgToCp = ").append(baseCbbcPerChgToCp).append("\n");
        sb.append("baseCbbcPerOutQty = ").append(baseCbbcPerOutQty).append("\n");
        sb.append("baseCbbcAvailableTrDay = ").append(baseCbbcAvailableTrDay).append("\n");
        sb.append("\n");

        sb.append("advancedCbbcType = ").append(advancedCbbcType).append("\n");
        sb.append("advancedCbbcIssuers = ").append(advancedCbbcIssuers).append("\n");
        sb.append("advancedCbbcPerChgToCp = ").append(advancedCbbcPerChgToCpFrom).append(this.spiltStr02)
                .append(advancedCbbcPerChgToCpTo).append("\n");
        sb.append("advancedCbbcAvailableTrDay = ").append(advancedCbbcAvailableTrDayFrom).append(this.spiltStr02)
                .append(advancedCbbcAvailableTrDayTo).append("\n");
        sb.append("advancedCbbcPerOutQty = ").append(advancedCbbcPerOutQtyFrom).append(this.spiltStr02)
                .append(advancedCbbcPerOutQtyTo).append("\n");
        sb.append("advancedCbbcPerPrem = ").append(advancedCbbcPerPremFrom).append(this.spiltStr02)
                .append(advancedCbbcPerPremTo).append("\n");
        sb.append("advancedCbbcOutQty = ").append(advancedCbbcOutQtyFrom).append(this.spiltStr02)
                .append(advancedCbbcOutQtyTo).append("\n");
        sb.append("________________________________________________________\n");

        return sb.toString();
    }

    public int getBaseWarType() {
        return baseWarType;
    }

    public void setBaseWarType(int baseWarType) {
        this.baseWarType = baseWarType;
    }

    public int getBaseWarPerMoneyness() {
        return baseWarPerMoneyness;
    }

    public void setBaseWarPerMoneyness(int baseWarPerMoneyness) {
        this.baseWarPerMoneyness = baseWarPerMoneyness;
    }

    public int getBaseWarPerOutQty() {
        return baseWarPerOutQty;
    }

    public void setBaseWarPerOutQty(int baseWarPerOutQty) {
        this.baseWarPerOutQty = baseWarPerOutQty;
    }

    public int getBaseWarAvailableTrDay() {
        return baseWarAvailableTrDay;
    }

    public void setBaseWarAvailableTrDay(int baseWarAvailableTrDay) {
        this.baseWarAvailableTrDay = baseWarAvailableTrDay;
    }

    public Vector<Integer> getBaseWarIssuers() {
        return baseWarIssuers;
    }

    public void setBaseWarIssuers(Vector<Integer> baseWarIssuers) {
        this.baseWarIssuers = baseWarIssuers;
    }

    public int getAdvancedWarType() {
        return advancedWarType;
    }

    public void setAdvancedWarType(int advancedWarType) {
        this.advancedWarType = advancedWarType;
    }

    public int getAdvancedWarMoneyness() {
        return advancedWarMoneyness;
    }

    public void setAdvancedWarMoneyness(int advancedWarMoneyness) {
        this.advancedWarMoneyness = advancedWarMoneyness;
    }

    public Vector<Integer> getAdvancedWarIssuers() {
        return advancedWarIssuers;
    }

    public void setAdvancedWarIssuers(Vector<Integer> advancedWarIssuers) {
        this.advancedWarIssuers = advancedWarIssuers;
    }

    public String getAdvancedWarPerMoneynessFrom() {
        return advancedWarPerMoneynessFrom;
    }

    public void setAdvancedWarPerMoneynessFrom(String advancedWarPerMoneynessFrom) {
        this.advancedWarPerMoneynessFrom = advancedWarPerMoneynessFrom;
    }

    public String getAdvancedWarPerMoneynessTo() {
        return advancedWarPerMoneynessTo;
    }

    public void setAdvancedWarPerMoneynessTo(String advancedWarPerMoneynessTo) {
        this.advancedWarPerMoneynessTo = advancedWarPerMoneynessTo;
    }

    public String getAdvancedWarAvailableTrDayFrom() {
        return advancedWarAvailableTrDayFrom;
    }

    public void setAdvancedWarAvailableTrDayFrom(String advancedWarAvailableTrDayFrom) {
        this.advancedWarAvailableTrDayFrom = advancedWarAvailableTrDayFrom;
    }

    public String getAdvancedWarAvailableTrDayTo() {
        return advancedWarAvailableTrDayTo;
    }

    public void setAdvancedWarAvailableTrDayTo(String advancedWarAvailableTrDayTo) {
        this.advancedWarAvailableTrDayTo = advancedWarAvailableTrDayTo;
    }

    public String getAdvancedWarPerOutQtyFrom() {
        return advancedWarPerOutQtyFrom;
    }

    public void setAdvancedWarPerOutQtyFrom(String advancedWarPerOutQtyFrom) {
        this.advancedWarPerOutQtyFrom = advancedWarPerOutQtyFrom;
    }

    public String getAdvancedWarPerOutQtyTo() {
        return advancedWarPerOutQtyTo;
    }

    public void setAdvancedWarPerOutQtyTo(String advancedWarPerOutQtyTo) {
        this.advancedWarPerOutQtyTo = advancedWarPerOutQtyTo;
    }

    public String getAdvancedWarPerIVFrom() {
        return advancedWarPerIVFrom;
    }

    public void setAdvancedWarPerIVFrom(String advancedWarPerIVFrom) {
        this.advancedWarPerIVFrom = advancedWarPerIVFrom;
    }

    public String getAdvancedWarPerIVTo() {
        return advancedWarPerIVTo;
    }

    public void setAdvancedWarPerIVTo(String advancedWarPerIVTo) {
        this.advancedWarPerIVTo = advancedWarPerIVTo;
    }

    public String getAdvancedWarPerPremFrom() {
        return advancedWarPerPremFrom;
    }

    public void setAdvancedWarPerPremFrom(String advancedWarPerPremFrom) {
        this.advancedWarPerPremFrom = advancedWarPerPremFrom;
    }

    public String getAdvancedWarPerPremTo() {
        return advancedWarPerPremTo;
    }

    public void setAdvancedWarPerPremTo(String advancedWarPerPremTo) {
        this.advancedWarPerPremTo = advancedWarPerPremTo;
    }

    public String getAdvancedWarOutQtyFrom() {
        return advancedWarOutQtyFrom;
    }

    public void setAdvancedWarOutQtyFrom(String advancedWarOutQtyFrom) {
        this.advancedWarOutQtyFrom = advancedWarOutQtyFrom;
    }

    public String getAdvancedWarOutQtyTo() {
        return advancedWarOutQtyTo;
    }

    public void setAdvancedWarOutQtyTo(String advancedWarOutQtyTo) {
        this.advancedWarOutQtyTo = advancedWarOutQtyTo;
    }

    public int getBaseCbbcType() {
        return baseCbbcType;
    }

    public void setBaseCbbcType(int baseCbbcType) {
        this.baseCbbcType = baseCbbcType;
    }

    public int getBaseCbbcPerChgToCp() {
        return baseCbbcPerChgToCp;
    }

    public void setBaseCbbcPerChgToCp(int baseCbbcPerChgToCp) {
        this.baseCbbcPerChgToCp = baseCbbcPerChgToCp;
    }

    public int getBaseCbbcPerOutQty() {
        return baseCbbcPerOutQty;
    }

    public void setBaseCbbcPerOutQty(int baseCbbcPerOutQty) {
        this.baseCbbcPerOutQty = baseCbbcPerOutQty;
    }

    public int getBaseCbbcAvailableTrDay() {
        return baseCbbcAvailableTrDay;
    }

    public void setBaseCbbcAvailableTrDay(int baseCbbcAvailableTrDay) {
        this.baseCbbcAvailableTrDay = baseCbbcAvailableTrDay;
    }

    public Vector<Integer> getBaseCbbcIssuers() {
        return baseCbbcIssuers;
    }

    public void setBaseCbbcIssuers(Vector<Integer> baseCbbcIssuers) {
        this.baseCbbcIssuers = baseCbbcIssuers;
    }

    public int getAdvancedCbbcType() {
        return advancedCbbcType;
    }

    public void setAdvancedCbbcType(int advancedCbbcType) {
        this.advancedCbbcType = advancedCbbcType;
    }

    public Vector<Integer> getAdvancedCbbcIssuers() {
        return advancedCbbcIssuers;
    }

    public void setAdvancedCbbcIssuers(Vector<Integer> advancedCbbcIssuers) {
        this.advancedCbbcIssuers = advancedCbbcIssuers;
    }

    public String getAdvancedCbbcPerChgToCpFrom() {
        return advancedCbbcPerChgToCpFrom;
    }

    public void setAdvancedCbbcPerChgToCpFrom(String advancedCbbcPerChgToCpFrom) {
        this.advancedCbbcPerChgToCpFrom = advancedCbbcPerChgToCpFrom;
    }

    public String getAdvancedCbbcPerChgToCpTo() {
        return advancedCbbcPerChgToCpTo;
    }

    public void setAdvancedCbbcPerChgToCpTo(String advancedCbbcPerChgToCpTo) {
        this.advancedCbbcPerChgToCpTo = advancedCbbcPerChgToCpTo;
    }

    public String getAdvancedCbbcAvailableTrDayFrom() {
        return advancedCbbcAvailableTrDayFrom;
    }

    public void setAdvancedCbbcAvailableTrDayFrom(String advancedCbbcAvailableTrDayFrom) {
        this.advancedCbbcAvailableTrDayFrom = advancedCbbcAvailableTrDayFrom;
    }

    public String getAdvancedCbbcAvailableTrDayTo() {
        return advancedCbbcAvailableTrDayTo;
    }

    public void setAdvancedCbbcAvailableTrDayTo(String advancedCbbcAvailableTrDayTo) {
        this.advancedCbbcAvailableTrDayTo = advancedCbbcAvailableTrDayTo;
    }

    public String getAdvancedCbbcPerOutQtyFrom() {
        return advancedCbbcPerOutQtyFrom;
    }

    public void setAdvancedCbbcPerOutQtyFrom(String advancedCbbcPerOutQtyFrom) {
        this.advancedCbbcPerOutQtyFrom = advancedCbbcPerOutQtyFrom;
    }

    public String getAdvancedCbbcPerOutQtyTo() {
        return advancedCbbcPerOutQtyTo;
    }

    public void setAdvancedCbbcPerOutQtyTo(String advancedCbbcPerOutQtyTo) {
        this.advancedCbbcPerOutQtyTo = advancedCbbcPerOutQtyTo;
    }

    public String getAdvancedCbbcPerPremFrom() {
        return advancedCbbcPerPremFrom;
    }

    public void setAdvancedCbbcPerPremFrom(String advancedCbbcPerPremFrom) {
        this.advancedCbbcPerPremFrom = advancedCbbcPerPremFrom;
    }

    public String getAdvancedCbbcPerPremTo() {
        return advancedCbbcPerPremTo;
    }

    public void setAdvancedCbbcPerPremTo(String advancedCbbcPerPremTo) {
        this.advancedCbbcPerPremTo = advancedCbbcPerPremTo;
    }

    public String getAdvancedCbbcOutQtyFrom() {
        return advancedCbbcOutQtyFrom;
    }

    public void setAdvancedCbbcOutQtyFrom(String advancedCbbcOutQtyFrom) {
        this.advancedCbbcOutQtyFrom = advancedCbbcOutQtyFrom;
    }

    public String getAdvancedCbbcOutQtyTo() {
        return advancedCbbcOutQtyTo;
    }

    public void setAdvancedCbbcOutQtyTo(String advancedCbbcOutQtyTo) {
        this.advancedCbbcOutQtyTo = advancedCbbcOutQtyTo;
    }
}
