/**
 * 2010-May-19 Created by Rocky This class including the following formula of TI 0. SAR 1. SMA 2. Will 3. Sri 4.
 */
package com.etnet.ti;

import java.util.ArrayList;
import java.util.List;

// 1. OBV
// 2. SAR
// 3. MACD
// 4. SMA
// 5.

public class MultiCalculator {

    public static final double C_ZERO = 0.001;

    public static boolean dEqual(double d1, double d2) {
        boolean equalFlag = true;
        if (d1 - d2 > C_ZERO || d1 - d2 < -C_ZERO) {
            equalFlag = false;
        }

        return equalFlag;
    }

    private static double max(double d1, double d2) {

        double dMaxOne = d1;

        if (dMaxOne - d2 < C_ZERO) {
            dMaxOne = d2;
        }

        return dMaxOne;
    }

    private static double max(double d1, double d2, double d3) {

        double dMaxOne = d1;

        if (dMaxOne - d2 < C_ZERO) {
            dMaxOne = d2;
        }

        if (dMaxOne - d3 < C_ZERO) {
            dMaxOne = d3;
        }

        return dMaxOne;
    }

    private static double min(double d1, double d2) {

        double dMinOne = d1;

        if (dMinOne - d2 > C_ZERO) {
            dMinOne = d2;
        }

        return dMinOne;
    }

    private static double min(double d1, double d2, double d3) {
        double dMinOne = d1;

        if (dMinOne - d2 > C_ZERO) {
            dMinOne = d2;
        }

        if (dMinOne - d3 > C_ZERO) {
            dMinOne = d3;
        }

        return dMinOne;
    }

    /**
     * @param fMax
     *            : the max of speed up.
     * @param fMin
     *            : the min of speed up.
     * @param highList
     *            : the list that contains high price
     * @param lowList
     *            : the list that contains low price
     * @param sarList
     *            : the list that will contain TI value of SAR
     * @param listLen
     *            : the the length of list that should be calculated for SAR TI
     */
    public static void calculateSAR(double fMax, double fMin, List<Double> highList, List<Double> lowList,// The two
            // important
            // parameter for
            // SAR
            List<Double> sarList, int listLen) {
        double[][] stockData = new double[listLen][2];
        double[] sar = new double[listLen];

        for (int i = 0; i < listLen; i++) {
            stockData[i][0] = highList.get(i);
            stockData[i][1] = lowList.get(i);
        }

        calculateSAR(fMax, fMin, stockData, sar, listLen);

        for (int i = 0; i < listLen; i++) {

            sarList.add(i, sar[i]);
        }

    }

    public static boolean calculateVol(List<Long> volList, List<Double> volumeList, List<Double> avgList,
            boolean bShowSma, int day, int smaDay) {

        int size = volList.size();
        if (size <= 0)
            return false;

        for (int i = volumeList.size(); i < size; i++) {
            volumeList.add(i, Double.parseDouble(volList.get(i).toString()));
        }

        // calculate SMA
        int lStartPt = 0;
        if (bShowSma) {
            Double[] volumeList1 = new Double[size];
            Double[] avgList1 = new Double[size];
            for (int i = 0; i < size; i++) {
                volumeList1[i] = volumeList.get(i);
            }
            lStartPt = -1;
            for (int i = 0; i < size; i++) {
                if (volumeList1[i] != null) {
                    lStartPt = i;
                    break;
                }
            }

            if (lStartPt != -1) {
                if (!CalcSMA(volumeList1, avgList1, size, lStartPt, smaDay)) {
                    // return false;
                } // end if
            }
            for (int i = 0; i < size; i++) {
                avgList.add(avgList1[i]);
            }
        }
        return true;

    }

    public static boolean calculateRsi(List<Double> cList, ArrayList<Double> rsiList, ArrayList<Double> smaList,
            boolean bShowSma, int day, int smaDay) {
        int size = cList.size();
        if (size < day + 1)
            return false;
        Double[] rsiList1 = new Double[size];
        Double[] smaList1 = new Double[size];
        double dTotal = 0.0;
        int lRSIDataPos;
        double lLastClose = 0.0, lTodayClose = 0.0;
        double dPos = 0.0;
        double dNeg = 0.0;
        // calculdate the first data only, expected to enter the for loop once,
        // but if the denominator is equal to zero, loop again until find the first valid result for RSI
        int lStartPt = 0;
        int lEndPt = size - day;
        int i = 0;
        for (i = lStartPt; i < lEndPt; i++) {
            if (cList.get(i) == null) {
                return false;
            }
            lLastClose = cList.get(i);

            for (int j = 1; j <= day; j++) {
                if (cList.get(i + j) == null) {
                    return false;
                }
                lTodayClose = cList.get(i + j);
                if (lTodayClose >= lLastClose)
                    dPos += lTodayClose - lLastClose;
                else
                    dNeg += lLastClose - lTodayClose;
                lLastClose = lTodayClose;
            } // end for

            if (dNeg != 0) // denominator cannot be zero
                break; // calculdate the first data only
        } // end for
        if (i >= size - day) {
            return false;
        }
        lRSIDataPos = i + day;

        dPos /= (day);
        dNeg /= (day);
        rsiList1[lRSIDataPos] = 100 - (100 / (1 + (dPos / dNeg))); // since after the for loop,
        lStartPt = lRSIDataPos + 1;
        lEndPt = size - 1;
        // calculate RSI from 2nd day
        for (lRSIDataPos = lStartPt; lRSIDataPos <= lEndPt; lRSIDataPos++) {
            // get the oldest days's value of last RSI range
            if (cList.get(lRSIDataPos) == null) {
                return false;
            }
            lTodayClose = cList.get(lRSIDataPos);

            dPos *= (day - 1);
            dNeg *= (day - 1);

            // subtract the last range different
            if (lTodayClose >= lLastClose)
                dPos += lTodayClose - lLastClose;
            else
                dNeg += lLastClose - lTodayClose;

            dPos /= (double) day;
            dNeg /= (double) day;

            if (dPos != 0 && dNeg != 0)
                rsiList1[lRSIDataPos] = 100 - (100 / (1 + (dPos / dNeg)));
            else
                rsiList1[lRSIDataPos] = 0.0;

            lLastClose = lTodayClose;
        } // end for

        // calculate SMA
        if (bShowSma) {
            lStartPt = -1;
            for (i = 0; i < size; i++) {
                if (rsiList1[i] != null) {
                    lStartPt = i;
                    break;
                }
            }

            if (lStartPt != -1) {
                if (!CalcSMA(rsiList1, smaList1, size, lStartPt, smaDay)) {
                    // return false;
                } // end if
            }
        }
        for (i = 0; i < size; i++) {
            rsiList.add(rsiList1[i]);
            smaList.add(smaList1[i]);
        }
        return true;
    }

    public static boolean calculateObv(List<Double> cList, List<Double> hList, List<Double> lList, List<Long> vList,
            ArrayList<Double> obvList, boolean bWc) {
        int size = cList.size();
        size = Math.min(hList.size(), size);
        size = Math.min(lList.size(), size);
        size = Math.min(vList.size(), size);
        if (size <= 1)
            return false;
        Double[] obvList1 = null;
        int lStartPt = 0;
        int lEndPt = 0;
        boolean bUpdate = false;
        int j = 1;
        if (obvList.size() > size || obvList.size() <= 1) {
            obvList.clear();
            obvList1 = new Double[size];
            lStartPt = 1;
            lEndPt = size - 1;
            obvList1[0] = 0.0;
        } else if (obvList.size() == size) {
            obvList1 = new Double[2];
            obvList1[0] = obvList.get(obvList.size() - 2);
            lStartPt = size - 1;
            lEndPt = size - 1;
            bUpdate = true;
        } else {
            obvList1 = new Double[size - obvList.size() + 1];
            if (obvList.size() == 0)
                obvList1[0] = 0.0;
            else
                obvList1[0] = obvList.get(obvList.size() - 1);
            lStartPt = obvList.size();
            lEndPt = size - 1;
        }
        double dTodayVol;
        double dPrevCls;
        double dTodayCls;
        double dDiff;
        for (int i = lStartPt; i <= lEndPt; i++) {
            if (cList.get(i) == null || hList.get(i) == null || lList.get(i) == null || vList.get(i) == null) {
                return false;
            }
            if (cList.get(i - 1) == null || hList.get(i - 1) == null || lList.get(i - 1) == null
                    || vList.get(i - 1) == null) {
                return false;
            }
            dTodayVol = vList.get(i);
            if (!bWc) {
                dPrevCls = cList.get(i - 1);
                dTodayCls = cList.get(i);
            } else {
                dPrevCls = hList.get(i - 1) * 10000 + lList.get(i - 1) * 10000 + cList.get(i - 1) * 10000 * 2;
                dTodayCls = hList.get(i) * 10000 + lList.get(i) * 10000 + cList.get(i) * 10000 * 2;

                // dPrevCls = (hList.get(i - 1) + lList.get(i - 1) + cList.get(i - 1)+cList.get(i - 1));
                // dTodayCls = (hList.get(i) + lList.get(i) + cList.get(i) + cList.get(i));

            }

            dDiff = dTodayCls - dPrevCls;
            // System.out.println("Order:"+i+"PrevCls:"+dPrevCls+"\t TodayCls:"+dTodayCls+"\t Diff:"+dDiff);
            if (dDiff > 0.0) {
                obvList1[j] = obvList1[j - 1] + dTodayVol;
            } else if (dDiff < 0.0) {
                obvList1[j] = obvList1[j - 1] - dTodayVol;
            } else { // equal zero
                obvList1[j] = obvList1[j - 1];
            }
            j++;

        } // end for
        obvList1[0] = null;
        if (bUpdate)
            obvList.set(obvList.size() - 1, obvList1[obvList1.length - 1]);
        else {
            if (obvList.size() <= 0)
                obvList.add(0.0);
            for (int i = 1; i < obvList1.length; i++) {
                obvList.add(obvList1[i]);
            }
        }
        return true;
    }

    public static boolean calculateMA(List<Double> cList, ArrayList<Double> pLine1, ArrayList<Double> pLine2,
            ArrayList<Double> pLine3, ArrayList<Double> pLine4, ArrayList<Double> pLine5, int iDay1, int iDay2,
            int iDay3, int iDay4, int iDay5, int type, boolean bSma1, boolean bSma2, boolean bSma3, boolean bSma4,
            boolean bSma5) {
        int size = cList.size();
        if (size <= 0)
            return false;
        Double[] cList1 = new Double[size];
        Double[] pLine1_1 = new Double[size];
        Double[] pLine2_1 = new Double[size];
        Double[] pLine3_1 = new Double[size];
        Double[] pLine4_1 = new Double[size];
        Double[] pLine5_1 = new Double[size];
        for (int i = 0; i < size; i++) {
            cList1[i] = cList.get(i);
        }
        boolean bLine1 = true;
        boolean bLine2 = true;
        boolean bLine3 = true;
        boolean bLine4 = true;
        boolean bLine5 = true;
        if (type == 0)// sma
        {
            if (bSma1) {
                if (!CalcSMA(cList1, pLine1_1, size, 0, iDay1))
                    bLine1 = false;
            }
            if (bSma2) {
                if (!CalcSMA(cList1, pLine2_1, size, 0, iDay2))
                    bLine2 = false;
            }
            if (bSma3) {
                if (!CalcSMA(cList1, pLine3_1, size, 0, iDay3))
                    bLine3 = false;
            }
            if (bSma4) {
                if (!CalcSMA(cList1, pLine4_1, size, 0, iDay4))
                    bLine4 = false;
            }
            if (bSma5) {
                if (!CalcSMA(cList1, pLine5_1, size, 0, iDay5))
                    bLine5 = false;
            }
        } else if (type == 1)// ema
        {
            if (bSma1) {
                if (!CalcEMA(cList1, pLine1_1, size, 0, iDay1))
                    bLine1 = false;
            }
            if (bSma2) {
                if (!CalcEMA(cList1, pLine2_1, size, 0, iDay2))
                    bLine2 = false;
            }
            if (bSma3) {
                if (!CalcEMA(cList1, pLine3_1, size, 0, iDay3))
                    bLine3 = false;
            }
            if (bSma4) {
                if (!CalcEMA(cList1, pLine4_1, size, 0, iDay4))
                    bLine4 = false;
            }
            if (bSma5) {
                if (!CalcEMA(cList1, pLine5_1, size, 0, iDay5))
                    bLine5 = false;
            }
        } else
        // wma
        {
            if (bSma1) {
                if (!CalcWMA(cList1, pLine1_1, size, 0, iDay1))
                    bLine1 = false;
            }
            if (bSma2) {
                if (!CalcWMA(cList1, pLine2_1, size, 0, iDay2))
                    bLine2 = false;
            }
            if (bSma3) {
                if (!CalcWMA(cList1, pLine3_1, size, 0, iDay3))
                    bLine3 = false;
            }
            if (bSma4) {
                if (!CalcWMA(cList1, pLine4_1, size, 0, iDay4))
                    bLine4 = false;
            }
            if (bSma5) {
                if (!CalcWMA(cList1, pLine5_1, size, 0, iDay5))
                    bLine5 = false;
            }
        }
        for (int i = 0; i < size; i++) {
            if (bSma1)
                pLine1.add(pLine1_1[i]);
            if (bSma2)
                pLine2.add(pLine2_1[i]);
            if (bSma3)
                pLine3.add(pLine3_1[i]);
            if (bSma4)
                pLine4.add(pLine4_1[i]);
            if (bSma5)
                pLine5.add(pLine5_1[i]);
        }
        if (!bLine1 && !bLine2 && !bLine3 && !bLine4 && !bLine5)
            return false;
        return true;
    }

    public static void calculateRoc(List<Double> cList, ArrayList<Double> closeList, ArrayList<Double> zeroList,
            int iDayInterval) {
        int size = cList.size();
        if (size <= 0)
            return;
        if (size <= iDayInterval)
            return;
        if (closeList.size() > size || closeList.size() != zeroList.size()) {
            closeList.clear();
            zeroList.clear();
        } else if (closeList.size() == size) {
            double pDataToday = cList.get(size - 1);
            double pDataLast = cList.get(size - 1 - iDayInterval);
            double pResult = pDataToday / pDataLast * 100 - 100;
            closeList.set(size - 1, pResult);
            zeroList.set(size - 1, 0.0);
            return;
        }
        Double[] d = new Double[size - closeList.size()];
        int j = size - closeList.size() - 1;
        for (int i = size - 1; i > iDayInterval - 1 && i > closeList.size() - 1; i--) {
            double pDataToday = cList.get(i);
            double pDataLast = cList.get(i - iDayInterval);
            double pResult = pDataToday / pDataLast * 100 - 100;
            d[j] = pResult;
            j--;
            // closeList.add(i, pResult);
        }

        for (Double e : d) {
            closeList.add(e);
            zeroList.add(0.0);
        }
    }

    public static boolean calculateMacd(List<Double> cList, ArrayList<Double> pMacd1List, ArrayList<Double> pMacd2List,
            ArrayList<Double> pDiffList, ArrayList<Double> pZeroList, int iMacd1, int iMacd2, int iDiff) {
        int size = cList.size();
        if (size <= 0)
            return false;
        Double[] cList1 = new Double[size];
        for (int i = 0; i < size; i++) {
            cList1[i] = cList.get(i);
        }
        Double[] pMacd1List1 = new Double[size];
        Double[] pMacd2List1 = new Double[size];
        Double[] pDiffList1 = new Double[size];
        Double[] pTemp1 = new Double[size];
        Double[] pTemp2 = new Double[size];

        if (!CalcEMA(cList1, pTemp1, size, 0, iMacd1)) {
            return false;
        } // end if
        if (!CalcEMA(cList1, pTemp2, size, 0, iMacd2)) {
            return false;
        } // end if
        // calc MACD 1

        for (int i = 1; i < size; i++) {
            pMacd1List1[i] = pTemp1[i] - pTemp2[i];
        } // end for

        // calc MACD 2, // actually it is the signal line, not MACD, andrew

        int lStartPt = 1;
        int lEndPt = size - 1;
        if (lStartPt <= lEndPt) {
            if (!CalcEMA(pMacd1List1, pMacd2List1, size, lStartPt, iDiff)) { // 1 is the starting point
                return false;
            } // end if
        }

        // calc DIFF
        lStartPt = 2;
        lEndPt = size - 1;
        for (int i = lStartPt; i <= lEndPt; i++) {
            pDiffList1[i] = pMacd1List1[i] - pMacd2List1[i];
        } // end for
        for (int i = 0; i < size; i++) {
            pMacd1List.add(pMacd1List1[i]);
            pMacd2List.add(pMacd2List1[i]);
            pDiffList.add(pDiffList1[i]);
            pZeroList.add(0.0);
        }
        return true;
    }

    public static boolean calculateEnv(List<Double> cList, ArrayList<Double> pUpperList,
            ArrayList<Double> pMiddileList, ArrayList<Double> pLowerList, int iEma, double iEnv) {
        int size = cList.size();
        if (size <= 0)
            return false;
        Double[] pUpperList1 = new Double[size];
        Double[] pMiddileList1 = new Double[size];
        Double[] pLowerList1 = new Double[size];
        Double[] cList1 = new Double[size];
        for (int i = 0; i < size; i++) {
            cList1[i] = cList.get(i);
        }
        int lStartPt = 0;
        if (!CalcEMA(cList1, pMiddileList1, size, lStartPt, iEma)) {
            return false;
        } // end if
        lStartPt = -1;
        for (int i = 0; i < size; i++) {
            if (pMiddileList1[i] != null) {
                lStartPt = i;
                break;
            }
        }
        int lEndPt;
        if (lStartPt != -1) {
            lEndPt = size - 1;
            double fratio = iEnv / 100.0;
            for (int i = lStartPt; i <= lEndPt; i++) {
                pUpperList1[i] = pMiddileList1[i] * (1 + fratio);
                pLowerList1[i] = pMiddileList1[i] * (1 - fratio);
            }// end for
        }// end if
        for (int i = 0; i < size; i++) {
            pUpperList.add(pUpperList1[i]);
            pMiddileList.add(pMiddileList1[i]);
            pLowerList.add(pLowerList1[i]);
        }
        return true;
    }

    public static boolean calculateDmi(List<Double> cList, List<Double> hList, List<Double> lList,
            ArrayList<Double> pPosDI14List, ArrayList<Double> pNegDI14List, ArrayList<Double> pADXList,
            ArrayList<Double> pADXRList, int iDMIDay) {

        int size = cList.size();
        if (size <= 0 || size < iDMIDay)
            return false;

        Double[] pPosDI14List1 = new Double[size];
        Double[] pNegDI14List1 = new Double[size];
        Double[] pADXList1 = new Double[size];
        Double[] pADXRList1 = new Double[size];

        Double[] TR1 = new Double[size]; // max of (Today Hi - Today Low),(Today HI - Prev Cl),(Prev Cl - Today Low)
        Double[] PosDM1 = new Double[size]; // max of (Today Hi - Prev Hi),(0)
        Double[] NegDM1 = new Double[size]; // max of (Prev Low - Today Low),(0)

        Double[] TR14 = new Double[size]; // sum of TR1 (last 14 days) // use 14 as example, i.e. m_sDMIDay=14
        Double[] PosDM14 = new Double[size]; // sum of PosDM1 (last 14 days)
        Double[] NegDM14 = new Double[size]; // sum of NegDM1 (last 14 days)

        Double[] DIDiff = new Double[size]; // absolute value of (PosDI14 - NegDI14)
        Double[] DISum = new Double[size]; // (PosDI14 + NegDI14)
        Double[] DX = new Double[size]; // DIDiff / DISum * 100

        for (int i = 0; i < size; i++) {
            TR14[i] = null;
            PosDM14[i] = null;
            NegDM14[i] = null;
            DIDiff[i] = null;
            DISum[i] = null;
            DX[i] = null;
        }

        for (int i = 1; i < size; i++) {
            TR1[i] = FindMax((hList.get(i) - lList.get(i)), (hList.get(i) - cList.get(i - 1)),
                             (cList.get(i - 1) - lList.get(i)));

            PosDM1[i] = FindMax((hList.get(i) - hList.get(i - 1)), 0);
            NegDM1[i] = FindMax((lList.get(i - 1) - lList.get(i)), 0);
            // System.err.println(i+" PosDM1:"+PosDM1[i]+" NegDM1:"+NegDM1[i]);
        }
        for (int i = iDMIDay; i < size; i++) {
            // for TR14, +DM14, -DM14
            // summation of last m_sDMIDay days (default 14 days)
            TR14[i] = TR1[i];
            PosDM14[i] = PosDM1[i];
            NegDM14[i] = NegDM1[i];
            for (int j = 1; j < iDMIDay; j++) {
                TR14[i] += TR1[i - j];
                PosDM14[i] += PosDM1[i - j];
                NegDM14[i] += NegDM1[i - j];
            }// end for
            // System.err.println(i+" PosDM14:"+PosDM14[i]+"  NegDM14:"+NegDM14[i]);
            // for +DI14, -DI14
            if (TR14[i] == null || TR14[i] == 0.0) { // handle the denominator equal to zero, special case
                if (pPosDI14List1[i - 1] != null && pNegDI14List1[i - 1] != null) {
                    pPosDI14List1[i] = pPosDI14List1[i - 1];
                    pNegDI14List1[i] = pNegDI14List1[i - 1];
                }
            } else {
                pPosDI14List1[i] = (PosDM14[i] / TR14[i] * 100) / 1.0;
                pNegDI14List1[i] = (NegDM14[i] / TR14[i] * 100) / 1.0;

            }// end else
            // DIDiff, DISum, DX
            if (pPosDI14List1[i] != null && pNegDI14List1[i] != null) {
                DIDiff[i] = Math.abs(pPosDI14List1[i] - pNegDI14List1[i]);
                DISum[i] = pPosDI14List1[i] + pNegDI14List1[i];
                if (DISum[i] != null && DISum[i] != 0.0) {
                    DX[i] = (DIDiff[i] / DISum[i] * 100) / 1.0;
                } else {
                    if (DX[i - 1] != null) {
                        DX[i] = DX[i - 1];
                    }
                }
                // System.err.println(i+" TR14:"+TR14[i]+"  DX:"+DX[i]+"PosDM14:"+PosDM14[i]+"NegDM14:"+NegDM14[i]);
                // end else
            }// endif
        }
        // finding m_pADX
        // m_pADX // mean of DX for last m_sDMIDay days // use 14 as example, i.e. m_sDMIDay=14
        int lStartPt = -1;
        for (int i = 0; i < size; i++) {
            if (DX[i] != null) {
                lStartPt = i;
                break;
            }
        }
        if (lStartPt != -1) {
            lStartPt = lStartPt + iDMIDay - 1;
            for (int i = lStartPt; i < size; i++) {
                pADXList1[i] = DX[i];
                for (int j = 1; j < iDMIDay; j++) {
                    pADXList1[i] += DX[i - j];
                }
                pADXList1[i] = (pADXList1[i] / iDMIDay) / 1.0;
            }// end for
        }// end if
        // finding m_pADXR
        // m_pADXR // mean of ADX of today and the m_sDMIDay day before
        lStartPt = -1;
        for (int i = 0; i < size; i++) {
            if (pADXList1[i] != null) {
                lStartPt = i;
                break;
            }
        }

        if (lStartPt != -1) {
            lStartPt = lStartPt + iDMIDay - 1;
            for (int i = lStartPt; i < size; i++) {
                pADXRList1[i] = (pADXList1[i] + pADXList1[i - iDMIDay + 1]) / 2.0;

            }// end for
        }// endif

        for (int i = 0; i < size; i++) {
            pPosDI14List.add(pPosDI14List1[i]);
            pNegDI14List.add(pNegDI14List1[i]);
            pADXList.add(pADXList1[i]);
            pADXRList.add(pADXRList1[i]);
        }
        return true;
    }

    public static double FindMax(double value1, double value2) {
        if (value1 > value2)
            return value1;
        else
            return value2;
    }

    public static double FindMax(double value1, double value2, double value3) {
        if (value1 >= value2 && value1 >= value3) {
            return value1;
        } else if (value2 >= value3 && value2 >= value1) {
            return value2;
        } else {
            return value3;
        }
    }

    public static boolean calculateStoSlow(List<Double> cList, List<Double> hList, List<Double> lList,
            ArrayList<Double> stclist, ArrayList<Double> emalist, ArrayList<Double> emalist1, int iKDay, int iDDay) {
        int size = cList.size();
        Double[] srcemalist = new Double[size];
        Double[] srcemalist1 = new Double[size];

        if (calculateSto(cList, hList, lList, stclist, emalist, iKDay, iDDay)) {
            // find the start pos
            int lStartPt = -1;
            for (int i = 0; i < size; i++) {
                if (emalist.get(i) != null) {
                    lStartPt = i;
                    break;
                }
            }// end for

            // calc m_pEMAData2
            if (lStartPt != -1) {
                for (int i = 0; i < emalist.size(); i++) {
                    srcemalist[i] = emalist.get(i);
                }
                if (!CalcEMA(srcemalist, srcemalist1, size, lStartPt, iDDay)) {
                    return false;
                } // end if
            } else
                return false;
        } else {
            return false;
        }
        for (Double e : srcemalist1) {
            emalist1.add(e);
        }
        return true;
    }

    public static boolean calculateSto(List<Double> cList, List<Double> hList, List<Double> lList,
            ArrayList<Double> stclist, ArrayList<Double> emalist, int iKDay, int iDDay) {
        int size = cList.size();
        if (size <= 0)
            return false;
        Double[] stclist1 = new Double[size];
        Double[] emalist1 = new Double[size];
        double dHighest = 0.0;
        double dLowest = 0.0;
        int lWMADataPos = iKDay - 1;
        int j = 0;
        for (int i = 0; i <= size - iKDay; i++) {
            for (j = 0; j < iKDay; j++) {
                if (cList.get(i + j) == null)
                    return false;
                // find the highest and lowest values
                if (j == 0) {
                    dHighest = hList.get(i + j);
                    dLowest = lList.get(i + j);
                } else {
                    if (hList.get(i + j) > dHighest)
                        dHighest = hList.get(i + j);
                    if (dLowest > lList.get(i + j))
                        dLowest = lList.get(i + j);
                }
            }
            // assign value to the array
            if (dHighest == dLowest || cList.get(i + j - 1) < dLowest)
                stclist1[lWMADataPos] = 0.0;
            else
                stclist1[lWMADataPos] = (double) (cList.get(i + j - 1) - dLowest) * 100 / (dHighest - dLowest);
            if (stclist1[lWMADataPos] > 100)
                stclist1[lWMADataPos] = 100.0;
            if (stclist1[lWMADataPos] < 0)
                stclist1[lWMADataPos] = 0.0;

            ++lWMADataPos;
        }
        int lStartPt = -1;
        for (int i = 0; i < size; i++) {
            if (stclist1[i] != null) {
                lStartPt = i;
                break;
            }
        }
        if (lStartPt != -1) {
            if (!CalcEMA(stclist1, emalist1, size, lStartPt, iDDay)) {
                return false;
            } // end if
        }
        for (int i = 0; i < size; i++) {
            stclist.add(stclist1[i]);
            emalist.add(emalist1[i]);
        }
        return true;
    }

    public static boolean CalcWMA(Double[] inputlist, Double[] outputlist, int size, int lStartPos, int iDay) {
        // check if enough day to calc WMA
        if (size < iDay)
            return false;

        // check valid start point
        if (lStartPos < 0)
            return false;

        // check if enough valid data
        if (size - lStartPos < iDay)
            return false;

        // calculate the dividend
        int lDividend = 0;
        for (int sCoeff = 1; sCoeff <= iDay; sCoeff++) {
            lDividend += sCoeff;
        } // end for

        double dTotal = 0.0;
        int sDayDiff = iDay - 1;
        int j;
        int i = 0;
        int lWMADataPos = lStartPos + iDay - 1;

        int lEndPoint = size - sDayDiff - 1;
        // calculate the WMA
        for (i = lStartPos; i <= lEndPoint; i++) {
            dTotal = 0.0;
            for (j = 0; j < iDay; j++) {
                if (inputlist[i + j] == null) {
                    return false;
                } // end if
                // add the new value
                dTotal += (j + 1) * (inputlist[i + j]);
            } // end for

            // assign value to the array
            outputlist[lWMADataPos] = (dTotal / lDividend) / 1.0;
            ++lWMADataPos;
        } // end for
        return true;
    }

    public static boolean CalcSMA(Double[] inputlist, Double[] outputlist, int size, int lStartPt, int iDay) {
        // check if enough day to calc SMA
        if (size < iDay)
            return false;

        // check valid start point
        if (lStartPt < 0)
            return false;

        // check if enough valid data
        if (size - lStartPt < iDay)
            return false;
        double dTotal = 0.0;

        int lSMADataPos = lStartPt + iDay - 1;
        // calculate first day SMA
        for (int i = lStartPt; i < iDay + lStartPt; i++) {
            if (inputlist[i] == null) {
                return false;
            } // end if
            // System.err.println("i="+i+"\tSma Close:"+inputlist[i]);
            dTotal += inputlist[i];
        } // end for
        outputlist[lSMADataPos] = (dTotal / iDay) / 1.0;

        ++lSMADataPos;

        // calculate SMA from 2nd day
        int sDayDiff = iDay - 1;
        for (int i = lStartPt + 1; (size - 1 - i) >= sDayDiff; i++) {
            // get the oldest days's value of last MA range
            if (inputlist[i - 1] == null) {
                return false;
            } // end if
            // subtract the oldest value
            dTotal -= inputlist[i - 1];

            // get the newest day's value of present MA range

            if (inputlist[i + sDayDiff] == null) {
                return false;
            } // end if
            // add the newest value
            dTotal += inputlist[i + sDayDiff];

            outputlist[lSMADataPos] = (dTotal / iDay) / 1.0;
            ++lSMADataPos;
        } // end for
        return true;
    }

    public static boolean CalcEMA(Double[] stclist1, Double[] emalist1, int size, int lStartPt, int iDDay) {
        // check valid input and output data array
        if (stclist1.length <= 0 || emalist1.length <= 0)
            return false;

        // check if enough day to calc EMA
        if (size <= 0)
            return false;

        // check valid start point
        if (lStartPt < 0)
            return false;

        // check if enough valid data
        if (size - lStartPt <= 0)
            return false;

        // set invalid flag for the invalid data

        // start calculation
        double dTodayEMA = 0.0;
        double dSmoothingConst = (2.0 / (iDDay + 1)) / 1.0;

        // assign value to the array
        emalist1[lStartPt] = stclist1[lStartPt];

        // /////////////////////////////
        // TRACE("%ld,%.3lf\n",pTIOutDataArray[lStartPos].lDate,pTIOutDataArray[lStartPos].dTIValue);
        // /////////////////////////////

        double dPrevDayEMA = emalist1[lStartPt]; // prev. day EMA

        int i = 0;
        for (i = lStartPt + 1; i < size; i++) {
            // Calculate the EMA value
            dTodayEMA = (stclist1[i] - dPrevDayEMA) * dSmoothingConst + dPrevDayEMA;
            dPrevDayEMA = dTodayEMA;

            // assign value to the array
            emalist1[i] = dTodayEMA;
        } // end for

        return true;
    }

    public static boolean calculateMom(List<Double> cList, ArrayList<Double> closeList, ArrayList<Double> zeroList,
            int iDayInterval) {

        int size = cList.size();
        if (size <= 0)
            return false;
        if (size <= iDayInterval)
            return false;
        if (closeList.size() > size || closeList.size() != zeroList.size()) {
            closeList.clear();
            zeroList.clear();
        } else if (closeList.size() == size) {
            double pDataToday = cList.get(size - 1);
            double pDataLast = cList.get(size - 1 - iDayInterval);
            double pResult = pDataToday / pDataLast * 100;
            closeList.set(size - 1, pResult);
            zeroList.set(size - 1, 100.0);
        }

        Double[] d = new Double[size - closeList.size()];
        int j = size - closeList.size() - 1;
        for (int i = size - 1; i > iDayInterval - 1 && i > closeList.size() - 1; i--) {
            double pDataToday = cList.get(i);
            double pDataLast = cList.get(i - iDayInterval);
            double pResult = pDataToday / pDataLast * 100;
            d[j] = pResult;
            j--;
        }

        for (Double e : d) {
            closeList.add(e);
            zeroList.add(100.0);
        }
        return true;
    }

    private static void calculateSAR(double fMax, double fMin, double stockData[][], double sar[], int arrLen) {
        // int iSize = stockData.length;
        final int HL = 0; // High price
        final int LL = 1; // Low price

        if (arrLen < 2) {
            return;
        }

        double dSarToday = 0.0d;
        double dSarYesterday = 0.0d;
        double dAf = fMin;
        double dEpToday = 0.0d;
        double dEpYesterday = 0.0d;

        int iOffset = 0;

        int iAspect = 0; // the sar of tend of change

        double data4Today[] = stockData[iOffset];
        double data4Yesterday[] = null;// stockData[iOffset - 1];
        double data4DayBefYesterday[] = null;

        // Step 0: Ignore the first data with the same high price.

        while (iAspect == 0 && ++iOffset < arrLen - 2) {
            data4Yesterday = data4Today;
            data4Today = stockData[iOffset];

            if (data4Today[HL] - data4Yesterday[HL] > C_ZERO) {
                iAspect = 1;
            } else if (data4Today[HL] - data4Yesterday[HL] < -C_ZERO) {
                iAspect = -1;
            } else {
                iAspect = 0;
            }

        }// end of while

        if (iOffset == arrLen - 2) {
            return;
        }

        if (data4Yesterday == null)
            return;
        // Step1: calculate the first the SAR with the first two data.
        double dMaxHigh = max(data4Today[HL], data4Yesterday[HL]);
        double dMinLow = min(data4Today[LL], data4Yesterday[LL]);
        if (iAspect > 0) // (go up)
        {
            // Step 1.1 choose the less one for dSarToday from Low price
            dSarYesterday = dSarToday = dMinLow;

            // step 1.2 choose the grater one for dPeToday from High price
            dEpYesterday = dEpToday = dMaxHigh;
        } else if (iAspect < 0) // (go down)
        {
            // Step 1.1 choose the less one for dSarToday from High price
            dSarYesterday = dSarToday = dMaxHigh;

            // step 1.2 choose the grater one for dPeToday from Low price
            dEpYesterday = dEpToday = dMinLow;
        } else {
            dSarYesterday = dSarToday = dMaxHigh;
            dEpYesterday = dEpToday = dMinLow;
            // return; //this case will be addrssed later.
        }

        // Step 1.3 put the Sar value into Array
        sar[iOffset] = dSarToday; // This is the first value for SAR

        // step2: computer the next sar basen on the first sar.

        while (++iOffset < arrLen) {
            data4DayBefYesterday = data4Yesterday;
            data4Yesterday = data4Today;
            data4Today = stockData[iOffset];

            // According to yesterday's data to calculate the Today's SAR
            dSarToday = dSarYesterday + dAf * (dEpYesterday - dSarYesterday);

            if (iAspect < 0) // (go down yesterday)
            {
                if (dSarToday < data4Today[HL]) // (go up today) (This is a turnpoint)
                {
                    dAf = fMin;
                    dSarToday = dEpYesterday;
                    dEpToday = data4Today[HL];
                    iAspect = -iAspect;
                } else {
                    if (data4Yesterday == null || data4DayBefYesterday == null)
                        return;
                    dSarToday = max(dSarToday, data4Yesterday[HL], data4DayBefYesterday[HL]);// ,ZERO);
                    dEpToday = min(dEpYesterday, data4Today[LL]);// ,ZERO);

                    if (!dEqual(dEpToday, dEpYesterday))// ,ZERO))
                    {
                        // dAf += fMin;// fMin =0.02
                        dAf += 0.02;
                    }
                    if (dAf > fMax) {
                        dAf = fMax;
                    }

                }
            } else
            // iAspect >=0 (Went up yesterday)
            {
                if (dSarToday > data4Today[LL]) // (goes down today) (This is a turnpoint)
                {
                    dAf = fMin;
                    dSarToday = dEpYesterday;
                    dEpToday = data4Today[LL];
                    iAspect = -iAspect;
                } else
                // //(goes up today)
                {
                    dSarToday = min(dSarToday, data4Yesterday[LL], data4DayBefYesterday[LL]);// ,ZERO);
                    dEpToday = max(dEpYesterday, data4Today[HL]);// ,ZERO);

                    if (!dEqual(dEpToday, dEpYesterday))// ,ZERO))
                    {
                        // dAf += fMin;// fMin =0.02
                        dAf += 0.02;
                    }
                    if (dAf > fMax) {
                        dAf = fMax;
                    }
                }
            }// end of if(iAspect)

            sar[iOffset] = dSarToday;
            dSarYesterday = dSarToday;
            dEpYesterday = dEpToday;
        }// End of While

        // Adjust it according to my own understanding. Maybe it is wrong.
        int ZeroIndex = 0;
        while (dEqual(sar[ZeroIndex], 0.00d)) {
            ZeroIndex++;
        }

        for (int i = 0; i < ZeroIndex; i++) {
            sar[i] = sar[ZeroIndex];
        }
        // Ending of adjust
    }

    public static List<Double> getSMADataList(List<Double> closeDataList, int day) {
        List<Double> smaDataList = new ArrayList<Double>();
        int clslen = closeDataList.size();
        if (day > 1) {
            if (clslen >= day - 1) {
                double sum = 0;
                for (int i = 0; i < day - 1; i++) {
                    sum += closeDataList.get(i);
                }

                for (int i = day - 1; i < clslen; i++) {
                    sum += closeDataList.get(i);
                    smaDataList.add(sum / day); // VIP
                    sum -= closeDataList.get(i - (day - 1));
                }
            }
            // return smaDataList;
        }

        if (smaDataList.size() > 0) {
            return smaDataList;
        } else {
            return null;
        }
    }

    /**
     * @param fMax
     *            : the max of speed up.
     * @param fMin
     *            : the min of speed up.
     * @param highList
     *            : the list that contains high price
     * @param lowList
     *            : the list that contains low price
     * @param sarList
     *            : the list that will contain TI value of SAR
     * @param listLen
     *            : the the length of list that should be calculated for SAR TI public static void calculateSAR(float
     *            fMax, float fMin, List <Double> highList, List<Double> lowList,//The two important parameter for SAR
     *            List<Double> sarList, int listLen) {
     */
    public static boolean calculateWilliam(List<Double> highList, List<Double> lowList, List<Double> clsList,
            List<Double> willList, List<Double> smaList, int n_diff, int smaDay, boolean bShowSma) {
        int size = clsList.size();
        if (size <= 0)
            return false;
        Double[] willList1 = new Double[size];
        Double[] smaList1 = new Double[size];
        for (int i = n_diff; i < highList.size() + 1; i++) {
            List highTempList = highList.subList(i - n_diff, i);
            List lowTempList = lowList.subList(i - n_diff, i);

            double maxHigh = getMaxPrice(highTempList);
            double minLow = getMinPrice(lowTempList);

            double close = clsList.get(i - 1);
            double willPrice = getWilla(maxHigh, minLow, close);
            // willianDataList.add(willPrice);
            willList.add(willPrice);
            willList1[i - 1] = willPrice;
        }
        // calculate SMA
        if (bShowSma) {
            int lStartPt = -1;
            for (int i = 0; i < size; i++) {
                if (willList1[i] != null) {
                    lStartPt = i;
                    break;
                }
            }

            if (lStartPt != -1) {
                if (!CalcSMA(willList1, smaList1, size, lStartPt, smaDay)) {
                    return false;
                } // end if
            }
        }
        for (int i = 0; i < size; i++) {
            smaList.add(smaList1[i]);
        }
        return true;
    }

    private static double getWilla(double high, double low, double close) {
        double willPrices = (high - close) / (high - low) * (-100.00d);
        return willPrices;
    }

    private static Double getMaxPrice(List dataPrices) {
        double price = (Double) dataPrices.get(0);
        for (int i = 1; i < dataPrices.size(); i++) {
            double tempPrices = (Double) dataPrices.get(i);
            if (price < tempPrices) {
                price = tempPrices;
            }
        }
        return price;
    }

    private static Double getMinPrice(List dataPrices) {
        double price = (Double) dataPrices.get(0);
        for (int i = 1; i < dataPrices.size(); i++) {
            double tempPrices = (Double) dataPrices.get(i);
            if (price > tempPrices) {
                price = tempPrices;
            }
        }
        return price;
    }

    /**
     * @param closeDataList
     * @param openPrice
     *            : the first element of openDataList
     * @param day
     * @return
     */
    public static ArrayList<Double> calculateRSI(List<Double> closeDataList, ArrayList<Double> pSma, double openPrice,
            int day) {
        int size = closeDataList.size() + 1;
        Double[] cList1 = new Double[size];
        Double[] pSma1 = new Double[size];
        for (int i = 0; i < closeDataList.size(); i++) {
            cList1[i] = closeDataList.get(i);
        }

        if (!CalcSMA(cList1, pSma1, size, 0, 5)) {
            for (Double e : pSma1) {
                pSma.add(e);
            }
        }

        double[] rsiUpData = new double[size];
        double[] rsiDnData = new double[size];

        // 取得RSI 计算公式的Postive和Negative得值
        calcUpDnValue(rsiUpData, rsiDnData, closeDataList, openPrice);

        int i;
        int rsiTimeSpan = day; // 14
        int iFirstValid = rsiTimeSpan;

        double fUpSum, fDnSum;
        double fMidVal = 50.0f;
        double fZero = 0.00001f;
        ArrayList<Double> rsiDatalist = new ArrayList<Double>();

        if (iFirstValid < size) {
            for (i = 0; i < iFirstValid; i++) {
                rsiDatalist.add(fMidVal);
            }
            i = iFirstValid;
            fUpSum = getSum(rsiUpData, i - rsiTimeSpan + 1, i);
            fDnSum = getSum(rsiDnData, i - rsiTimeSpan + 1, i);
            // System.out.println("[new ChartRSI ::] fUpSum["+i+"]  =" + fUpSum+"  and  fDnSum["+i+"] =" + fDnSum);
            if (Math.abs(fUpSum + fDnSum) < fZero) // Both are ZERO
            {
                rsiDatalist.set(i, fMidVal);
            } else {
                double rsi = fMidVal + (fUpSum - fDnSum) / (fUpSum + fDnSum) * 50.0f;
                rsiDatalist.add(rsi);
            }
            // System.out.println("[new ChartRSI ::] RSIData[" +i +"] =" + rsiDatalist.get(i));
            for (i = iFirstValid + 1; i < size; i++) {
                fUpSum = rsiUpData[i] + fUpSum / (rsiTimeSpan) * (rsiTimeSpan - 1);
                fDnSum = rsiDnData[i] + fDnSum / (rsiTimeSpan) * (rsiTimeSpan - 1);
                // System.out.println("[new ChartRSI ::] fUpSum["+i+"]  =" + fUpSum+"  and  fDnSum["+i+"] =" + fDnSum);
                if (Math.abs(fUpSum + fDnSum) < fZero) // Both are ZERO
                {
                    rsiDatalist.add(fMidVal);
                } else {
                    double rsi = fMidVal + (fUpSum - fDnSum) / (fUpSum + fDnSum) * 50.0f;
                    rsiDatalist.add(rsi);
                }
                // System.out.println("[new ChartRSI ::] RSIData[" +i +"] =" + rsiDatalist.get(i));
            }
            // System.out.println("[new ChartRSI ::] RSIData =\n" + rsiDatalist.toString());
            return rsiDatalist;
        }
        return null;
    }

    private static double getSum(double[] dArray, int iStart, int iEnd) {
        double dResult = 0;
        int iTrueStart = Math.min(iStart, iEnd);
        int iTrueEnd = Math.max(iStart, iEnd);

        if (iTrueStart >= dArray.length || iTrueEnd < 0) {
            return 0;
        } else {
            iTrueStart = Math.max(iTrueStart, 0);
            iTrueEnd = Math.min(iTrueEnd, dArray.length - 1);
            for (int i = iTrueStart; i <= iTrueEnd; i++) {
                dResult += dArray[i];
            }
        }
        return dResult;
    }

    private static void calcUpDnValue(double[] rsiUpData, double[] rsiDnData, List<Double> closeDataList,
            double openPrice) {
        double fDiff = 0;
        double fZero = 0.00001f;
        int size = closeDataList.size() + 1;

        rsiUpData[0] = 0;
        rsiDnData[0] = 0;

        double[] closePrices = listToArray(closeDataList);

        // risUpdata[0],rsiDnData[0] i 只取不到0，故需另外赋值
        // getClosePrice(double[] closePrices, int iDate, double openPrice) {
        for (int i = 1; i < size; i++) {
            fDiff = getClosePrice(closePrices, i + 1, openPrice) - getClosePrice(closePrices, i, openPrice);
            // fDiff = closeDataList.get(i) - closeDataList.get(i - 1);
            // System.out.println("=====>> fDiff=" + fDiff);
            if (fDiff > fZero) {
                rsiUpData[i] = fDiff;
                rsiDnData[i] = 0;
            } else if (fDiff < -fZero) {
                rsiUpData[i] = 0;
                rsiDnData[i] = -fDiff;
            } else {
                rsiUpData[i] = 0;
                rsiDnData[i] = 0;
            }
        }
    }

    private static double[] listToArray(List<Double> arrayList) {
        if (arrayList != null) {
            double array[] = new double[arrayList.size()];
            for (int i = 0; i < arrayList.size(); i++) {
                array[i] = arrayList.get(i);
            }
            return array;
        }
        return null;
    }

    private static double getClosePrice(double[] closePrices, int iDate, double openPrice) {
        double price = 0.0f;
        if (closePrices == null || closePrices.length < iDate) {
            return 0.0f;
        }
        if (iDate <= 0) {
            return openPrice;
        }
        price = closePrices[iDate - 1];
        return price;
    }

    public static boolean calculateBB(List<Double> highArray, List<Double> lowerArray, List<Double> closeArray,
            int bollDays, double noStdDev, List<Double> lowerDataList, List<Double> upperDataList,
            List<Double> pcbList, List<Double> pcbLandList, List<Double> middleDataList) {
        int lNoOfData = closeArray.size();
        if (lNoOfData < bollDays)
            return false;
        lNoOfData = Math.min(lNoOfData, highArray.size());
        lNoOfData = Math.min(lNoOfData, lowerArray.size());

        Double[] p_WeightedCl = new Double[lNoOfData];
        Double[] dp_StdDev = new Double[lNoOfData];// Standard Deviation
        Double[] middleDataList1 = new Double[lNoOfData];
        Double[] lowerDataList1 = new Double[lNoOfData];
        Double[] upperDataList1 = new Double[lNoOfData];
        Double[] pcbList1 = new Double[lNoOfData];
        Double[] pcbLandList1 = new Double[lNoOfData];
        int lStartPt = 0;
        int lEndPt = lNoOfData - 1;
        for (int i = lStartPt; i <= lEndPt; i++) {
            if (highArray.get(i) == null || closeArray.get(i) == null || lowerArray.get(i) == null) {
                return false;
            }
            long lClose = (long) (closeArray.get(i) * 100000);
            long lHigh = (long) (highArray.get(i) * 100000);
            long lLow = (long) (lowerArray.get(i) * 100000);
            p_WeightedCl[i] = (((lHigh + lLow + lClose * 2) / 4.0)) / 100000.0;

        }

        double dSumOfSquareOfWCl = 0.0;
        double dSumOfWCl = 0.0;

        lStartPt = bollDays - 1; // first StdDev
        for (int i = 0; i < bollDays; i++) {
            dSumOfSquareOfWCl += Math.pow(p_WeightedCl[i], 2);
            dSumOfWCl += p_WeightedCl[i];
        }
        dp_StdDev[lStartPt] = Math
                .pow(((dSumOfSquareOfWCl * bollDays - Math.pow(dSumOfWCl, 2)) / Math.pow(bollDays, 2)), 0.5);

        lStartPt = bollDays; // second StdDev and so on
        lEndPt = lNoOfData - 1;
        for (int i = lStartPt; i <= lEndPt; i++) {
            dSumOfSquareOfWCl -= Math.pow(p_WeightedCl[i - bollDays], 2);
            dSumOfSquareOfWCl += Math.pow(p_WeightedCl[i], 2);

            dSumOfWCl -= p_WeightedCl[i - bollDays];
            dSumOfWCl += p_WeightedCl[i];

            dp_StdDev[i] = Math.pow(((dSumOfSquareOfWCl * bollDays - Math.pow(dSumOfWCl, 2)) / Math.pow(bollDays, 2)),
                                    0.5);
        }
        // finding Middle Band
        lStartPt = 0;
        if (!CalcSMA(p_WeightedCl, middleDataList1, lNoOfData, lStartPt, bollDays)) {
            return false;
        } // end if
        // finding UpperBand, LowerBand
        lStartPt = -1;
        for (int i = 0; i < lNoOfData; i++) {
            if (middleDataList1[i] != null) {
                lStartPt = i;
                break;
            }
        }
        if (lStartPt != -1) {
            lEndPt = lNoOfData - 1;
            for (int i = lStartPt; i <= lEndPt; i++) {
                upperDataList1[i] = middleDataList1[i] + noStdDev * dp_StdDev[i];
                lowerDataList1[i] = middleDataList1[i] - noStdDev * dp_StdDev[i];
            }// end for
        }// end if
        // finding %B, %Band
        double dDenominator = 0.0;
        lStartPt = -1;
        for (int i = 0; i < lNoOfData; i++) {
            if (middleDataList1[i] != null) {
                lStartPt = i;
                break;
            }
        }
        if (lStartPt != -1) {
            lEndPt = lNoOfData - 1;
            for (int i = lStartPt; i <= lEndPt; i++) {
                if (closeArray.get(i) == null) {
                    return false;
                }

                dDenominator = upperDataList1[i] - lowerDataList1[i];
                if (0 != dDenominator) {
                    pcbList1[i] = (closeArray.get(i) - lowerDataList1[i]) * 100 / dDenominator;
                } else {
                    pcbList1[i] = null;
                }

                if (0 != middleDataList1[i] && 0 != dDenominator) {
                    pcbLandList1[i] = dDenominator * 100 / middleDataList1[i];
                } else {
                    pcbLandList1[i] = null;
                }

            }// end for
        }// end if
        for (int i = 0; i < lNoOfData; i++) {
            lowerDataList.add(lowerDataList1[i]);
            upperDataList.add(upperDataList1[i]);
            middleDataList.add(middleDataList1[i]);
            pcbList.add(pcbList1[i]);
            pcbLandList.add(pcbLandList1[i]);
        }
        return true;
    }

    public static void calculateBBoll(List<Double> highArray, List<Double> lowerArray, List<Double> closeArray,
            int bollDays, double noStdDev, List<Double> lowerDataList, List<Double> upperDataList,
            List<Double> middleDataList) {
        double _WC[] = new double[closeArray.size()];
        int minLen = Math.min(closeArray.size(), _WC.length);
        minLen = Math.min(minLen, highArray.size());
        minLen = Math.min(minLen, lowerArray.size());

        for (int i = 0; i < minLen; i++) {
            long lClose = (long) (closeArray.get(i) * 200000);
            long lHigh = (long) (highArray.get(i) * 100000);
            long lLow = (long) (lowerArray.get(i) * 100000);
            // long lTemp = (lClose + lHigh + lLow) / 4;
            _WC[i] = (((lClose + lHigh + lLow) / 4.0)) / 100000.0;
        }

        double alphaForBoll = noStdDev;// tiBBData.getNoStdDev();
        int day = bollDays;// tiBBData.getBollDays();

        double[] bollData = getStockPowerAvg(_WC, alphaForBoll, day);

        double[] smaData = getStockAvg(_WC, day);

        double[] bollDiff = getBollDiff(bollData, smaData, day);
        double[] upperBollData = new double[bollDiff.length];
        double[] lowerBollData = new double[bollDiff.length];

        // ArrayList<Double> lowerDataList = new ArrayList<Double>();
        // ArrayList<Double> upperDataList = new ArrayList<Double>();
        // ArrayList<Double> middleDataList = new ArrayList<Double>();

        for (int i = day - 1; i < bollDiff.length; i++) {
            upperBollData[i] = smaData[i] + alphaForBoll * bollDiff[i];
            lowerBollData[i] = smaData[i] - alphaForBoll * bollDiff[i];

            upperDataList.add(upperBollData[i]);
            lowerDataList.add(lowerBollData[i]);
            middleDataList.add(smaData[i]);
        }

    }

    private static double[] getStockPowerAvg(double[] array, double iPow, int n) {

        double[] avg = new double[array.length];

        if (n > 1) {
            if (array.length >= n - 1) {
                double sum = 0;

                for (int i = 0; i < n - 1; i++) {
                    sum += Math.pow(array[i], iPow) / n;
                }
                for (int i = n - 1; i < array.length; i++) {
                    sum += Math.pow(array[i], iPow) / n;

                    /*
                     * double sum = 0d; for (int j = i - n + 1; j <= i; j++) { sum += (Math.pow(array[j], iPow)) / n; }
                     */
                    avg[i] = sum;
                    sum -= Math.pow(array[i - n + 1], iPow) / n;
                }
            }
        }
        return avg;
    }

    private static double[] getStockAvg(double[] array, int n) {
        double[] avg = new double[array.length];
        if (n > 1) {
            if (array.length >= n - 1) {
                double sum = 0;

                for (int i = 0; i < n - 1; i++) {
                    sum += array[i];
                }
                for (int i = n - 1; i < array.length; i++) {
                    sum += array[i];
                    avg[i] = sum / n;
                    sum -= array[i - n + 1];
                }
            }
        }
        return avg;
    }

    private static double[] getBollDiff(double[] arrBoll, double[] arrMA, int n) {
        double[] avg = new double[arrBoll.length];
        double dCloseDiff = 0;
        if (arrBoll.length >= n) {
            for (int i = n - 1; i < arrBoll.length; i++) {
                dCloseDiff = arrBoll[i] - Math.pow(arrMA[i], 2);
                avg[i] = Math.sqrt(dCloseDiff);
            }
        }
        return avg;
    }
}
