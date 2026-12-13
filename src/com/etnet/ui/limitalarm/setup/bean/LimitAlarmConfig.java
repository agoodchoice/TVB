package com.etnet.ui.limitalarm.setup.bean;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class LimitAlarmConfig {

    private List<CodeConfig> configList = new ArrayList<CodeConfig>();
    private boolean isPopup = true;
    private boolean isSound = true;
    private static DecimalFormat codeFormat = new DecimalFormat("00000");

    public List<CodeConfig> getConfigList() {
        return configList;
    }

    public void setConfigList(List<CodeConfig> config) {
        this.configList = config;
    }

    public boolean isPopup() {
        return isPopup;
    }

    public void setPopup(boolean isPopup) {
        this.isPopup = isPopup;
    }

    public boolean isSound() {
        return isSound;
    }

    public void setSound(boolean isSound) {
        this.isSound = isSound;
    }

    public static class CodeConfig {
        private int order;
        private String code;
        private Double bid;
        private Double ask;
        private Double change;
        private Double percentChange;
        private Long volume;
        private Long quantityLast;
        private Double change2CallPrice;
        private Long turnover;
        private String time;
        private Double minLast;
        private Double maxLast;

        public int getOrder() {
            return this.order;
        }

        public void setOrder(int order) {
            this.order = order;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public Double getBid() {
            return bid;
        }

        public void setBid(Double bid) {
            this.bid = bid;
        }

        public Double getAsk() {
            return ask;
        }

        public void setAsk(Double ask) {
            this.ask = ask;
        }

        public Double getChange() {
            return change;
        }

        public void setChange(Double change) {
            this.change = change;
        }

        public Double getPercentChange() {
            return percentChange;
        }

        public void setPercentChange(Double percentChange) {
            this.percentChange = percentChange;
        }

        public Long getVolume() {
            return volume;
        }

        public void setVolume(Long string) {
            this.volume = string;
        }

        public Long getQuantityLast() {
            return quantityLast;
        }

        public void setQuantityLast(Long quantityLast) {
            this.quantityLast = quantityLast;
        }

        public Double getChange2CallPrice() {
            return change2CallPrice;
        }

        public void setChange2CallPrice(Double change2CallPrice) {
            // System.out.println("set change2CallPrice : " + change2CallPrice);
            // if(change2CallPrice!= null && change2CallPrice == 9999999.999){
            // System.out.println("asdfasdfasdfasdf");
            // }
            this.change2CallPrice = change2CallPrice;
        }

        public Long getTurnover() {
            return turnover;
        }

        public void setTurnover(Long turnover) {
            this.turnover = turnover;
        }

        public String toString() {
            return "order=" + order + ",code=" + code + ",bid=" + bid + ",ask =" + ask + ",change =" + change
                    + ",perchange= " + percentChange + ",volume=" + volume + ",Turnover=" + turnover + ",maxLast="
                    + maxLast + ",minLast=" + minLast + ",quantilyLast=" + quantityLast + ",change2CallPrice="
                    + change2CallPrice + ",Time=" + time;
        }

        public String getTime() {
            return time;
        }

        public void setTime(String time) {
            this.time = time;
        }

        public Double getMaxLast() {
            return maxLast;
        }

        public void setMaxLast(Double maxLast) {
            this.maxLast = maxLast;
        }

        public Double getMinLast() {
            return minLast;
        }

        public void setMinLast(Double minLast) {
            this.minLast = minLast;
        }

        public void clearDataByChangeCode() {
            bid = null;
            ask = null;
            change = null;
            percentChange = null;
            volume = null;
            quantityLast = null;
            change2CallPrice = null;
            turnover = null;
            time = null;
            // indexFutDisplayCode = null;
            minLast = null;
            maxLast = null;
        }
    }
}
