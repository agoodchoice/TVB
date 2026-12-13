package com.etnet.ui.futures.options.bean;

import java.text.DecimalFormat;

/**
 * <p>
 * Title: Internet Quotation (IQ)
 * </p>
 * <p>
 * Description: IQ is an applet that run on IE browser.<BR>
 * <p>
 * Copyright: Copyright (c) 2002
 * </p>
 * <p>
 * Company: ETNet Ltd.
 * </p>
 * 
 * @author Systems Team
 * @since Jun 2004
 */

public class OptionsCalculator {

    /*
     * Calculation Column Index 0: Total Volume 1: Prv Volume 2: Prv OI
     */
    private static final String[] calIndexes = new String[3];

    public OptionsCalculator() {
        calIndexes[0] = "Vol";
        calIndexes[1] = "Prv OI";
        calIndexes[2] = "Prv Vol";
    }

    /*
     * public static long calculateMonthTotal(Options opt, int calIdx, char putcall) { long totalVol = 0; Map
     * optionsRecMap = opt.getOptionsRecordMap(); if (optionsRecMap != null && !optionsRecMap.isEmpty()) { Set keySet =
     * optionsRecMap.keySet(); for (Iterator j = keySet.iterator(); j.hasNext(); ) { Object key = j.next();
     * OptionsRecord r = (OptionsRecord)optionsRecMap.get(key); switch (calIdx) { case 0: if (putcall == 'C') { if
     * (r.getCallTotalVolume() > 0) { // total call vol // IQLogWriter.error("calculate Strike: " +
     * key+" call vol: "+r.getCallTotalVolume()); totalVol += r.getCallTotalVolume(); } // store in options object when
     * loop to last element if (!j.hasNext()) opt.setCallVolTotal(totalVol); } else { if (r.getPutTotalVolume() > 0) {
     * // total put vol // IQLogWriter.error("Strike: " + key+" put vol: "+r.getPutTotalVolume()); totalVol +=
     * r.getPutTotalVolume(); } // store in options object when loop to last element if (!j.hasNext())
     * opt.setPutVolTotal(totalVol); } break; case 1: if (putcall == 'C') { if (r.getCallPrevVolume() > 0) { // call prv
     * vol // IQLogWriter.error("Strike: " + key+" call prv vol: "+r.getCallPrevVolume()); totalVol +=
     * r.getCallPrevVolume(); } // store in options object when loop to last element if (!j.hasNext())
     * opt.setCallPrevVolTotal(totalVol); } else { if (r.getPutPrevVolume() > 0) { // put prv vol //
     * IQLogWriter.error("Strike: " + key+" put prv vol: "+r.getPutPrevVolume()); totalVol += r.getPutPrevVolume(); } //
     * store in options object when loop to last element if (!j.hasNext()) opt.setPutPrevVolTotal(totalVol); } break;
     * case 2: if (putcall == 'C') { if (r.getCallPrevOI() > 0) { // call prv OI // IQLogWriter.error("Strike: " +
     * key+" call prv OI: "+r.getCallPrevOI()); totalVol += r.getCallPrevOI(); } // store in options object when loop to
     * last element if (!j.hasNext()) opt.setCallPrevOITotal(totalVol); } else { if (r.getPutPrevOI() > 0) { // put prv
     * OI // IQLogWriter.error("Strike: " + key+" put prv OI: "+r.getPutPrevOI()); totalVol += r.getPutPrevOI(); } //
     * store in options object when loop to last element if (!j.hasNext()) opt.setPutPrevOITotal(totalVol); } break;
     * default: totalVol = 0; } } } return totalVol; }
     */
    /*
     * public static long calculateGrandTotal(Options opt, int calIdx, char putcall) { long total = 0; switch (calIdx) {
     * case 0: // total volume if (putcall == 'C') { total = opt.getCallVolTotal();
     * //IQLogWriter.error("GRAND TOTAL mth: "+opt.getMonth()+" call vol: "+total); } else { total =
     * opt.getPutVolTotal(); //IQLogWriter.error("mth: "+opt.getMonth()+" put vol: "+total); } break; case 1: // total
     * prev OI if (putcall == 'C') { total = opt.getCallPrevOITotal();
     * //IQLogWriter.error("mth: "+opt.getMonth()+" call prv OI: "+total); } else { total = opt.getPutPrevOITotal();
     * //IQLogWriter.error("mth: "+opt.getMonth()+" put prv OI: "+total); } break; case 2: // total prev Vol if (putcall
     * == 'C') { total = opt.getCallPrevVolTotal(); //IQLogWriter.error("mth: "+opt.getMonth()+" call prv vol: "+total);
     * } else { total = opt.getPutPrevVolTotal(); //IQLogWriter.error("mth: "+opt.getMonth()+" call prv vol: "+total); }
     * break; default: total = 0; } return total; } public static long[] calculateAllGrandTotal(Options opt) { long[]
     * totals = new long[calIndexes.length*2]; for (int i = 0; i < calIndexes.length; i++) { totals[i] =
     * calculateMonthTotal(opt, i, 'C'); totals[i+calIndexes.length] = calculateMonthTotal(opt, i, 'P'); } return
     * totals; }
     */

    /**
     * calculate month total long[0] = Call Total Vol value long[1] = Call Prv Vol value long[2] = Call Prv OI value
     * long[3] = Put Total Vol value long[4] = Put PRv Vol value long[5] = Put Prv OI value
     */
    /*
     * public static long[] calculateAllMonthTotal(Options opt) { long[] totals = new long[calIndexes.length*2]; for
     * (int i = 0; i < calIndexes.length; i++) { totals[i] = calculateMonthTotal(opt, i, 'C');
     * totals[i+calIndexes.length] = calculateMonthTotal(opt, i, 'P'); } return totals; }
     */

    public static String[] getCalIdx() {
        return calIndexes;
    }

    public static int getNoOfCalIdx() {
        return calIndexes.length;
    }

    public static float calculateLast1PriceChange(float last1, float last2) {
        float diff = 0;
        if (!(Float.isNaN(last1) && Float.isNaN(last2))) {
            diff = last1 - last2;
        }
        return diff;
    }

    public static float calculateNorminalPriceChange(float norminal, float prevClose) {
        float diff = 0;
        if (!(Float.isNaN(norminal) && Float.isNaN(prevClose))) {
            diff = norminal - prevClose;
        }
        return diff;
    }

    public static double calculateND(double x) {
        /**
         * @todo If x<0, ND(x) = 1-ND(-x); If x>=0, K= 1/(1 + 0.33267 * x) npix = 1 / sqrt(2*pi) * exp(- x*x/2) ND(x) =
         *       1 �V K*( 0.4361836 + K*( -0.1201676 + 0.9372980*K))*npix
         */
        if (x < 0.0)
            return (1 - calculateND(-1.0 * x));
        final double K = 1 / (1 + 0.33267 * x);
        final double npix = (1.0 / Math.sqrt(2.0 * Math.PI)) * Math.exp(-1 * x * x / 2.0);
        double nd = (double) 1 - K * (0.4361836 + K * (-0.1201676 + 0.9372980 * K)) * npix;
        return nd;
    }

    public static double calculateD1(double futurePrice, double strike, double maturity, double x) {
        double d1 = 0;
        if (strike > 0 && futurePrice > 0) {
            d1 = (Math.log(futurePrice / strike) + (x * x * maturity / 2.0)) / (x * Math.sqrt(maturity));
        }
        return d1;
    }

    public static double calculateD2(double maturity, double x, double d1) {
        double d2 = 0;
        d2 = d1 - (x * Math.sqrt(maturity));
        return d2;
    }

    public static double calculateCallV(double futurePrice, float strike, double riskFree, double maturity, double x) {
        /**
         * @todo CallV(x) = futurePrice * ND(d1) - strike * ND(d2) * e (-riskFree * maturity)
         */
        double d1, d2, callV;
        d1 = calculateD1(futurePrice, strike, maturity, x);
        d2 = calculateD2(maturity, x, d1);
        callV = (futurePrice * calculateND(d1) - strike * calculateND(d2)) * Math.exp(-1 * riskFree * maturity);
        return callV;
    }

    public static double calculatePutV(double futurePrice, float strike, double riskFree, double maturity, double x) {
        /**
         * @todo PutV(x) = strike * ND(-d2) - futurePrice * ND(-d1) * e (-riskFree * maturity)
         */
        double d1, d2, putV;
        d1 = calculateD1(futurePrice, strike, maturity, x);
        d2 = calculateD2(maturity, x, d1);
        putV = (strike * calculateND(-1 * d2) - futurePrice * calculateND(-1 * d1))
                * Math.exp(-1 * riskFree * maturity);
        // putV = strike * calculateND(-1*d2) - futurePrice * calculateND(-1*d1) * Math.exp(-1 *riskFree *maturity);
        return putV;
    }

    public static double calculateIV(float strike, char putcall, float bidPrice, float askPrice, double futurePrice,
            double expiryDay, double riskFree) {
        // IQLogWriter.error("strike "+strike+" putcall "+ putcall+" bidPrice "+ bidPrice+" askPrice "+ askPrice
        // +" futurePrice "+ futurePrice+" expiryDay "+ expiryDay+ " riskFree "+riskFree);
        double x, mb, d1, d2, IV, lowerValue, upperValue, middleValue, maturity, price;
        // double lowerBound = 0.01;
        // double upperBound = 0.99;
        double lowerBound = 0.005;
        double upperBound = 1.2;
        double precision = 0.00001;
        maturity = (expiryDay + 1) / 365.0;
        riskFree = riskFree / 10000.0;
        x = 0.0;
        mb = 0.0;
        d1 = 0.0;
        d2 = 0.0;
        IV = 0.0;
        price = 0.0;
        upperValue = 0.0;
        lowerValue = 0.0;
        middleValue = 0.0;
        // get price
        if (Float.isNaN(bidPrice) && Float.isNaN(askPrice))
            return 0;
        else if ((bidPrice == 0) && (askPrice == 0))
            return 0;
        else if (Float.isNaN(bidPrice)) {
            price = askPrice / 2.0;
        } else if (Float.isNaN(askPrice)) {
            price = bidPrice / 2.0;
        } else {
            price = (bidPrice + askPrice) / 2.0;
        }

        if (putcall == 'C') {
            lowerValue = calculateCallV(futurePrice, strike, riskFree, maturity, lowerBound);
            upperValue = calculateCallV(futurePrice, strike, riskFree, maturity, upperBound);
            if (lowerValue == price)
                IV = lowerBound;
            else if (upperValue == price)
                IV = upperBound;
            else {
                while ((upperBound - lowerBound) >= precision / 10.0) {

                    mb = (upperBound + lowerBound) / 2.0;
                    // IQLogWriter.error("upper:"+upperBound+" lower:"+lowerBound+" mb = " + mb);
                    middleValue = calculateCallV(futurePrice, strike, riskFree, maturity, mb);
                    if (middleValue == price) {
                        IV = mb;
                        break;
                    } else if (middleValue > price) {
                        upperBound = mb;
                        upperValue = middleValue;
                    } else {
                        lowerBound = mb;
                        lowerValue = middleValue;
                    }
                }
                if (IV == 0.0)
                    IV = mb;
            }
        } else if (putcall == 'P') {
            lowerValue = calculatePutV(futurePrice, strike, riskFree, maturity, lowerBound);
            upperValue = calculatePutV(futurePrice, strike, riskFree, maturity, upperBound);
            if (lowerValue == price)
                IV = lowerBound;
            else if (upperValue == price)
                IV = upperBound;
            else {
                while ((upperBound - lowerBound) > precision / 2.0) {
                    mb = (upperBound + lowerBound) / 2.0;
                    middleValue = calculatePutV(futurePrice, strike, riskFree, maturity, mb);
                    if (middleValue == price) {
                        IV = mb;
                        break;
                    } else if (middleValue > price) {
                        upperBound = mb;
                        upperValue = middleValue;
                    } else {
                        lowerBound = mb;
                        lowerValue = middleValue;
                    }
                    // IV = mb;
                }
                if (IV == 0.0)
                    IV = mb;
            }
        }

        // if (IV > 0.006 && IV < 1.194)
        // IQLogWriter.error("Cal IV:"+IV);
        return IV;
    }

    public static double calculateDelta(float strike, char putcall, float futurePrice, float expiryDay, double IV) {
        double d1 = 0;
        double delta = 0;
        double maturity = (expiryDay + 1) / 365.0;
        if (futurePrice > 0 && strike > 0 && IV > 0) {
            d1 = calculateD1(futurePrice, strike, maturity, IV);
            delta = calculateND(d1);
            if (putcall == 'P')
                delta = delta - 1;
        }
        return delta;
    }

    public static double calculateTV(float strike, char putcall, float bidPrice, float askPrice, float futurePrice) {
        double a, intrinsic, TV;
        a = 0;
        intrinsic = 0;
        TV = 0;

        if (Float.isNaN(bidPrice) || Float.isNaN(askPrice))
            return 0;

        if (putcall == 'C') {
            a = futurePrice - strike;
        } else if (putcall == 'P') {
            a = strike - futurePrice;
        }

        if (a > 0) {
            // intrinsic value = A, else = 0
            intrinsic = a;
        }

        if (bidPrice > 0 && askPrice > 0) {
            TV = (bidPrice + askPrice) / 2.0 - intrinsic;
            if (TV < 0)
                TV = 0;
        }
        return TV;
    }

    public static double calculatePercentTV(float strike, float bidPrice, float askPrice, double TV) {
        double percentTV = 100;
        double actualPrice = (bidPrice + askPrice) / 2.0;
        if (TV <= 0.000001)
            return 0;

        if (actualPrice > 0) {
            percentTV = (TV * 100.0) / actualPrice;
        }

        return percentTV;
    }

    private static DecimalFormat df = new DecimalFormat("0.000");

    public static String formatIV(double IV) {
        String strIV = "";
        if (IV > 0.006 && IV < 1.194) {
            IV = IV * 100.0; // multiply by 100
            strIV = df.format(IV);
        }
        return strIV;
    }

    public static void main(String[] args) {
        // double iv= OptionsCalculator.calculateIV(23800.0f,'C', 1273.0f, 0, 24795.0, 24.0, 26);
        // 16600.0
        // 0.0
        // 1.0
        // 24760.0
        // 21.0
        // 26
        double iv = OptionsCalculator.calculateIV(16600.0f, 'P', 0, 1.0f, 24760.0, 21.0, 26);
        // System.out.println(iv);

        double Delta = OptionsCalculator.calculateDelta(23800.0f, 'C', 24795.0f, 24.0f, iv);
        // System.out.println(Delta);
    }
}