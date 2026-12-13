/**
 * 
 */
package com.etnet.ui.chart.drawtools;

import java.awt.BasicStroke;
import java.awt.Stroke;

/**
 * @author Shine
 */
public class StrokeManager {

    public static final String GridLine = "gridline";
    public static final String DottedLine1 = "dottedLine 1";
    public static final String DottedLine2 = "dottedLine 2";
    public static final String DottedLine3 = "dottedLine 3";
    public static final String DottedLine4 = "dottedLine 4";
    public static final String DottedLine5 = "dottedLine 5";

    public static final String ChartBorder = "chartBorder";

    private static float[][] dashArray = { null, { 10.0f, 10.0f  }, { 3.0f, 1.0f, 3.0f, 1.0f, 3.0f, 1.0f },
            { 3.0f, 3.0f, 3.0f, 3.0f, 3.0f, 3.0f }, { 6.0f, 1.0f, 2.0f, 1.0f, 6.0f, 1.0f },
            { 6.0f, 1.0f, 2.0f, 1.0f, 2.0f, 1.0f }

    };
    
    protected StrokeManager() {
    }

    private static Stroke[] strokes = new Stroke[6];

    public static Stroke[] getAvailableStyleStroke(float width) {
        for (int i = 0; i < strokes.length; i++) {
            strokes[i] = getUtilLineStyleStroke(i, width);
        }
        return strokes;
    }

    public static Stroke[] getAvailableWidthStroke(int type) {
        for (int i = 0; i < strokes.length; i++) {
            strokes[i] = getUtilLineWidthStroke(type, i + 1);
        }
        return strokes;
    }

    // 线的类型
    
    public static Stroke getUtilLineStyleStroke(int type, float width) {
        Stroke lineStroke = null;
        switch (type) {
        case 0:
            lineStroke = new BasicStroke(width);
            break;
        case 1:
            float[] dash1 = dashArray[1];
            lineStroke = new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash1, 0.0f);
            break;
        case 2:
            float[] dash2 = dashArray[2];
            lineStroke = new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash2, 0.0f);
            break;
        case 3:
            float[] dash3 = dashArray[3];
            lineStroke = new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash3, 0.0f);
            break;
        case 4:
            float[] dash4 = dashArray[4];
            lineStroke = new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash4, 0.0f);
            break;
        case 5:
            float[] dash5 = dashArray[5];
            lineStroke = new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash5, 0.0f);
            break;
        }
        return lineStroke;
    }

    public static int getLineTypeIndex(BasicStroke lineStroke) {
        float[] linedash = lineStroke.getDashArray();


        int returnVal = 0;
        if (linedash == dashArray[0]) {
            returnVal = 0;
            return returnVal;
        }

        for (int i = 1; i < dashArray.length; i++) {

            if (dashArray[i].length == linedash.length) {
                int j = 0;
                for (j = 0; j < dashArray[i].length; j++) {
                    if (dashArray[i][j] != linedash[j]) {
                        break;
                    }
                }

                if (j >= dashArray[i].length) {
                    returnVal = i;
                    break;
                }

            }
        }

        return returnVal;
    }

    // 线的宽度
    public static Stroke getUtilLineWidthStroke(int type, float width) {
        BasicStroke lineStroke = null;
        switch (type) {
        case 0:
            lineStroke = new BasicStroke(width);
            break;
        case 1:
            //float[] dash1 = { 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f };
//        	float[] dash1 = { 10.0f, 10.0f };
//            lineStroke = new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash1, 0.0f);
            float[] dash1 = dashArray[1];
            lineStroke = new BasicStroke(width, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER, 10.0f, dash1, 0.0f);
            break;
        case 2:
            float[] dash2 = dashArray[2];
            lineStroke = new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash2, 0.0f);
            break;
        case 3:
            float[] dash3 = dashArray[3];
            lineStroke = new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash3, 0.0f);
            break;
        case 4:
            //float[] dash4 = { 6.0f, 1.0f, 2.0f, 1.0f, 6.0f, 1.0f };
            float[] dash4 = dashArray[4];
            lineStroke = new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash4, 0.0f);
            break;
        case 5:
            //float[] dash5 = { 6.0f, 1.0f, 2.0f, 1.0f, 2.0f, 1.0f };
            float[] dash5 = dashArray[5];
            lineStroke = new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash5, 0.0f);
            break;
        }
        return lineStroke;
    }

    /**
     * @param type
     * @param width
     * @return
     */
    public static Stroke getTiStyleStroke(int type, int width) {
        if (type < 0) {
            type = 0;
        }

        if (type > strokes.length) {
            type = 6;
        }

        if (width < 0) {
            width = 0;
        }

        if (width > 6) {
            width = 6;
        }
        return getUtilLineWidthStroke(type, width);
    }

    public static Stroke highlightAnnotationStroke(float width) {
        float[] dash1 = { 3.0f, 1.0f, 3.0f, 1.0f, 3.0f, 1.0f };
        BasicStroke lineStroke = new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, dash1,
                0.0f);
        return lineStroke;
    }
}
