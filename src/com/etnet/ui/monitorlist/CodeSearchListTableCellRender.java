package com.etnet.ui.monitorlist;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.Map;
import java.util.Vector;

import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;

import com.etnet.client.IQController;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.staticdata.StockInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.IndexFutStruct;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.compinfo.CompinfoScreen;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.futures.futuresquotation.bean.SingleFutureListInfo;
import com.etnet.ui.futures.options.bean.SingleOptionListInfo;
import com.etnet.ui.limitalarm.LimitAlarmComboBoxDecorate;
import com.etnet.ui.monitorlist.bean.CodeSearchDataAccess;
import com.etnet.ui.monitorlist.bean.WarrantListInfo;
import com.etnet.ui.singlequote.bean.SecurityInfo;

public class CodeSearchListTableCellRender extends JTextField implements TableCellRenderer {

    private int screenType;
    Color oddRowBgColor = Color.WHITE;
    Color evenRowbBgColor = new Color(238, 238, 238);
    Color textColor = Color.BLACK;
    Font font;
    Font wordsFont = ResManager.getFont("PinYinDisFont", ResManager.TC);
    Font wordEngFont = ResManager.getFont("BrokerMonitorScreen.commonText", ResManager.TC);
    Font numberFont = ResManager.getFont("BrokerMonitorScreen.commonText", ResManager.TC);
    double autoResizeRatio = IQController.monitorRatio;

    CodeSearchDataAccess dataAccess;
    Highlighter h;
    JTextField jf;

    String highlightString = "";

    public boolean infocus = false;
    public int highlightRow = 0;
    public double tableRatio = 0.0;
    private boolean initSet = true;
    // Vector PYStartIdxVec;
    // Vector SCStartIdxVecinTC;
    // Vector TCStartIdxVecinSC;

    Vector disInfoVec;
    private String filterSymbolString;
    private String allSymbolString;
    private Color highLightColor = null;
    private Screen screen;
    private Color selectedColor;

    private boolean isASharePanel = false;
    protected Map<String, StockInfo> allSecMap = null;

    public CodeSearchListTableCellRender() {
        super();
    }

    public CodeSearchDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(CodeSearchDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public CodeSearchListTableCellRender(int screenType, Screen screen) {
        super();
        this.screen = screen;
        this.screenType = screenType;
        filterSymbolString = getFilterSymbolString();
        allSymbolString = getAllSymbolString();
        setFont();
    }

    private String getAllSymbolString() {
        String[] symbol = ResManager.getIgnorKeys(new Integer(1012));
        String str = "";
        for (int i = 0; i < symbol.length; i++) {
            str = str + symbol[i];
        }
        return str;
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        // System.out.println("CodeSearchListTableCellRender row " + row);
        if (column == 0) {
            font = numberFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else if (column == 1) {
            font = wordsFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else if (column == 2) {
            font = wordEngFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else if (column == 3) {
            font = wordsFont;
            this.setHorizontalAlignment(SwingConstants.CENTER);
        } else {
            font = wordsFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            
            if (screen instanceof LimitAlarmComboBoxDecorate) {
                font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * IQController.monitorRatio));
            } else {
                if (tableRatio == 0.0)
                    font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
                else {
                    font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * tableRatio));
                    // table.setRowHeight((int) (20 * tableRatio)); ---> this line is disabled by Rocky, because of 100% CPU
                    // setWidth((int)(getWidth()*tableRatio));
                }
            }
            
            if (table.getSelectedRowCount() == 0) {
                table.setRowSelectionInterval(0, 0);
            } else if (initSet && infocus && table.getSelectedRowCount() != 0) {
                table.setRowSelectionInterval(1, 1);
                initSet = false;
            }
        }
        this.setFont(font);

        if (row % 2 == 0) {
            this.setBackground(evenRowbBgColor);
        } else
            this.setBackground(oddRowBgColor);

        // Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        if (table.isRowSelected(row)) {
            // Highlight self.
            this.setBackground(selectedColor);
            highlightRow = row;
        } else {
            if (row % 2 == 0) {

                this.setBackground(evenRowbBgColor);
            } else
                this.setBackground(oddRowBgColor);
        }

        String txt;
        if (value instanceof Integer) {
            txt = String.valueOf(((Integer) value).intValue());
        } else {
            txt = (String) value;
        }

        this.setBorder(null);
        this.setForeground(textColor);
        this.setText(txt);
        // this.setValue(value);

        Highlighter h = this.getHighlighter();

        h.removeAllHighlights();

        String text = this.getText().toUpperCase();
        if (column == 1) {
            if (disInfoVec != null && row <= disInfoVec.size() - 1) {
                if (disInfoVec.get(row) instanceof StockInfo) {
                    StockInfo info = (StockInfo) disInfoVec.get(row);
                    int begin = info.getChHighLightBeginPostion();
                    int end = info.getChHighLightEndPostion();
                    try {
                        if (info.getChSigleHighLightPostion() != null && info.getChSigleHighLightPostion().length > 0) {
                            int postion[] = info.getChSigleHighLightPostion();
                            for (int i = 0; i < postion.length; i++) {
                                h.addHighlight(postion[i], postion[i] + 1,
                                               new DefaultHighlighter.DefaultHighlightPainter(highLightColor));
                            }
                        } else if (begin != -1 && end != -1) {
                            h.addHighlight(begin, end, new DefaultHighlighter.DefaultHighlightPainter(highLightColor));
                        }
                    } catch (BadLocationException e) {
                        e.printStackTrace();
                    }

                } else if (disInfoVec.get(row) instanceof SingleFutureListInfo) {
                    SingleFutureListInfo info = (SingleFutureListInfo) disInfoVec.get(row);
                    if (info.getSecChiName() != null) {
                        String name = (String) info.getSecChiName();
                        int pyidx = name.indexOf(highlightString);
                        if (pyidx != -1) {
                            try {
                                h.addHighlight(pyidx, pyidx + highlightString.length(),
                                               new DefaultHighlighter.DefaultHighlightPainter(highLightColor));
                            } catch (BadLocationException ble) {
                            }
                        }
                    }
                    if (info.getSecChiSCName() != null) {
                        String name = (String) info.getSecChiSCName();
                        int pyidx = name.indexOf(highlightString);
                        if (pyidx != -1) {
                            try {
                                h.addHighlight(pyidx, pyidx + highlightString.length(),
                                               new DefaultHighlighter.DefaultHighlightPainter(highLightColor));
                            } catch (BadLocationException ble) {
                            }
                        }
                    }
                } else if (disInfoVec.get(row) instanceof WarrantListInfo) {
                    WarrantListInfo info = (WarrantListInfo) disInfoVec.get(row);
                    if (info.getSecChiName() != null) {
                        String name = (String) info.getSecChiName();
                        int pyidx = name.indexOf(highlightString);
                        if (pyidx != -1) {
                            try {
                                h.addHighlight(pyidx, pyidx + highlightString.length(),
                                               new DefaultHighlighter.DefaultHighlightPainter(highLightColor));
                            } catch (BadLocationException ble) {
                            }
                        }
                    }
                    if (info.getSecChiSCName() != null) {
                        String name = (String) info.getSecChiSCName();
                        int pyidx = name.indexOf(highlightString);
                        if (pyidx != -1) {
                            try {
                                h.addHighlight(pyidx, pyidx + highlightString.length(),
                                               new DefaultHighlighter.DefaultHighlightPainter(highLightColor));
                            } catch (BadLocationException ble) {
                            }
                        }
                    }
                } else if (disInfoVec.get(row) instanceof SingleOptionListInfo) {
                    SingleOptionListInfo info = (SingleOptionListInfo) disInfoVec.get(row);
                    if (info.getSecChiName() != null) {
                        String name = (String) info.getSecChiName();
                        int pyidx = name.indexOf(highlightString);
                        if (pyidx != -1) {
                            try {
                                h.addHighlight(pyidx, pyidx + highlightString.length(),
                                               new DefaultHighlighter.DefaultHighlightPainter(highLightColor));
                            } catch (BadLocationException ble) {
                            }
                        }
                    }
                    if (info.getSecChiSCName() != null) {
                        String name = (String) info.getSecChiSCName();
                        int pyidx = name.indexOf(highlightString);
                        if (pyidx != -1) {
                            try {
                                h.addHighlight(pyidx, pyidx + highlightString.length(),
                                               new DefaultHighlighter.DefaultHighlightPainter(highLightColor));
                            } catch (BadLocationException ble) {
                            }
                        }
                    }
                } else if (disInfoVec.get(row) instanceof IndexFutStruct) {
                    IndexFutStruct info = (IndexFutStruct) disInfoVec.get(row);
                    if (info.gettcName() != null) {
                        String name = (String) info.gettcName();
                        int pyidx = name.indexOf(highlightString);
                        if (pyidx != -1) {
                            try {
                                h.addHighlight(pyidx, pyidx + highlightString.length(),
                                               new DefaultHighlighter.DefaultHighlightPainter(highLightColor));
                            } catch (BadLocationException ble) {
                            }
                        }
                    }
                    if (info.getchiName() != null) {
                        String name = (String) info.getchiName();
                        int pyidx = name.indexOf(highlightString);
                        if (pyidx != -1) {
                            try {
                                h.addHighlight(pyidx, pyidx + highlightString.length(),
                                               new DefaultHighlighter.DefaultHighlightPainter(highLightColor));
                            } catch (BadLocationException ble) {
                            }
                        }
                    }
                }
            }
            advHighlight(row, highlightString, h, text);
        } else if (column == 0 || column == 2) {
            if (column == 2) {
                if (disInfoVec != null && row <= disInfoVec.size() - 1) {
                    if (disInfoVec.get(row) instanceof StockInfo) {
                        StockInfo info = (StockInfo) disInfoVec.get(row);
                        int begin = info.getEnHighLightBeginPostion();
                        int end = info.getEnHighLightEndPostion();
                        if (begin != -1 && end != -1) {
                            try {
                                h.addHighlight(begin, end, new DefaultHighlighter.DefaultHighlightPainter(
                                        highLightColor));
                            } catch (BadLocationException ble) {
                            }
                        }
                    } else {
                        setTextHighLight(text, h);
                    }
                }
            } else if (column == 0) {
                if (text.indexOf(highlightString) != -1) {
                    try {
                        h.addHighlight(text.indexOf(highlightString), text.indexOf(highlightString)
                                + highlightString.length(), new DefaultHighlighter.DefaultHighlightPainter(
                                highLightColor));
                    } catch (BadLocationException ble) {
                    }

                }
            }
        }
        return this;
    }

    public void setColor() {
        if (screen instanceof CompinfoScreen) {
            highLightColor = ResManager.getColor("CodeSearch.HighlightTextColor", ResManager.STANDARD_COLOR_STYLE);
            selectedColor = ResManager.getColor("CodeSearch.HighlightBgColor", ResManager.STANDARD_COLOR_STYLE);
            textColor = ResManager.getColor("SecurityListTextColor", ResManager.STANDARD_COLOR_STYLE);
            oddRowBgColor = ResManager.getColor("RowBGColor_1", ResManager.STANDARD_COLOR_STYLE);
            evenRowbBgColor = ResManager.getColor("RowBGColor_2", ResManager.STANDARD_COLOR_STYLE);
        } else {
            highLightColor = ResManager.getColor("CodeSearch.HighlightTextColor");
            selectedColor = ResManager.getColor("CodeSearch.HighlightBgColor");
            textColor = ResManager.getColor("SecurityListTextColor");
            oddRowBgColor = ResManager.getColor("RowBGColor_1");
            evenRowbBgColor = ResManager.getColor("RowBGColor_2");
        }
    }

    public void setFont() {
        switch (screenType) {
        case CodeSearchJPanel.SCREEN_TYPE_MED_HORI:
        case CodeSearchJPanel.SCREEN_TYPE_MED_QUARTER:
            wordsFont = ResManager.getFont("MedPinYinDisFont", ResManager.TC);
            wordEngFont = ResManager.getFont("MedBrokerMonitorScreen.commonText", ResManager.TC);
            numberFont = ResManager.getFont("MedBrokerMonitorScreen.commonText", ResManager.TC);
            break;
        case CodeSearchJPanel.SCREEN_TYPE_FULL:
        case CodeSearchJPanel.SCREEN_TYPE_MED_NORMAL:
        case CodeSearchJPanel.SCREEN_TYPE_FUTURE:
            wordsFont = ResManager.getFont("PinYinDisFont", ResManager.TC);
            wordEngFont = ResManager.getFont("BrokerMonitorScreen.commonText", ResManager.TC);
            numberFont = ResManager.getFont("BrokerMonitorScreen.commonText", ResManager.TC);
            break;
        default:
            break;
        }
        // wordsFont = ResManager.getFont("PinYinDisFont");
        // wordEngFont = ResManager.getFont("BrokerMonitorScreen.commonText");
        // numberFont = ResManager.getFont("BrokerMonitorScreen.commonText");
    }

    public void setHighLightString(String highlightString, JTable table) {
        this.highlightString = highlightString;
    }

    public void setInitSet(boolean value) {
        initSet = value;
    }

    public int getHighlightRow(int upOrDown) {
        // 0 is up , 1 is down
        if (upOrDown == 0)
            return highlightRow;
        else
            return highlightRow + 2;
    }

    public void setDispInfoVec(Vector disInfoVec) {
        if (isASharePanel) {
            allSecMap = StaticDataController.getAShareStockInfoMap();
        } else {
            allSecMap = StaticDataController.getStockInfoMap();
        }
        for (int i = 0; i < disInfoVec.size(); i++) {
            if (disInfoVec.get(i) instanceof SecurityInfo) {
                StockInfo tempStockInfo = allSecMap.get(((SecurityInfo) disInfoVec.get(i)).getCode());
                disInfoVec.remove(i);
                disInfoVec.add(i, tempStockInfo);
            }
        }
        this.disInfoVec = disInfoVec;
    }

    public void setTextHighLight(String textStr, Highlighter h) {
        int startPos = 0;
        int endPos = 0;
        String text = textStr;
        String textWithoutSpace = "";
        String symbolString = "";
        if (CodeSearchFilterAndHighLight.isStockNamewithSymbol(highlightString)) {
            textWithoutSpace = removeNotNeedSymbol(textStr);
            ;
            symbolString = filterSymbolString;
        } else {
            textWithoutSpace = removeAllSymbol(textStr);
            symbolString = allSymbolString;
        }
        if (textWithoutSpace.indexOf(highlightString) != -1) {
            char[] textArray = text.toCharArray();
            char[] filterStringArray = highlightString.toCharArray();
            int i = 0;

            for (startPos = 0; startPos < text.length(); startPos++) {
                if (textArray[startPos] == filterStringArray[i]) {
                    endPos = startPos;
                    endPos++;
                    i++;
                    while ((i < filterStringArray.length)
                            && ((textArray[endPos] == filterStringArray[i]) || (symbolString.contains(String
                                    .valueOf(textArray[endPos]))))) {
                        if (symbolString.contains(String.valueOf(textArray[endPos]))) {
                            endPos++;
                        } else if (textArray[endPos] == filterStringArray[i]) {
                            endPos++;
                            i++;
                        }
                        if (i >= filterStringArray.length) {
                            break;
                        }
                    }
                    if (i >= filterStringArray.length) {
                        break;
                    } else {
                        i = 0;
                    }
                } else {
                    i = 0;
                }

            }
            try {
                h.addHighlight(startPos, endPos, new DefaultHighlighter.DefaultHighlightPainter(highLightColor));
            } catch (BadLocationException ble) {
            }
        }
    }

    public String removeNotNeedSymbol(String text) {
        String[] symbol = ResManager.getIgnorKeys(new Integer(1010));
        for (String single : symbol) {
            text = text.replace(single, "");
        }
        return text;
    }

    public String getFilterSymbolString() {
        String[] symbol = ResManager.getIgnorKeys(new Integer(1010));
        String str = "";
        for (int i = 0; i < symbol.length; i++) {
            str = str + symbol[i];
        }
        return str;
    }

    public String removeAllSymbol(String text) {
        String[] symbol = ResManager.getIgnorKeys(new Integer(1012));
        for (String single : symbol) {
            text = text.replace(single, "");
        }
        return text;
    }

    public void setOthersHighLight(String textTC, String textSC, String highlightString, Highlighter h, String cellText) {
        char[] stringArray = highlightString.toCharArray();
        int startIdx;
        int startIdxTC;
        int startIdxSC;
        int idx[] = new int[stringArray.length];
        int idxTC[] = new int[stringArray.length];
        int idxSC[] = new int[stringArray.length];
        boolean[] isFilter = new boolean[stringArray.length];
        boolean[] isFilterTC = new boolean[stringArray.length];
        boolean[] isFilterSC = new boolean[stringArray.length];
        boolean advMatch = false;
        boolean advMatchTC = false;
        boolean advMatchSC = false;
        String subStr = null;
        String subStrTC = null;
        String subStrSC = null;
        String text = cellText;

        for (int i = 0; i < stringArray.length; i++) {
            if (i == 0) {
                if (text != null && text.indexOf(stringArray[i]) != -1) {
                    isFilter[i] = true;
                    idx[i] = text.indexOf(stringArray[i]);
                } else {
                    isFilter[i] = false;
                    idx[i] = -1;
                }
                if (textTC != null && textTC.indexOf(stringArray[i]) != -1) {
                    isFilterTC[i] = true;
                    idxTC[i] = textTC.indexOf(stringArray[i]);
                } else {
                    isFilterTC[i] = false;
                    idxTC[i] = -1;
                }
                if (textSC != null && textSC.indexOf(stringArray[i]) != -1) {
                    isFilterSC[i] = true;
                    idxSC[i] = textSC.indexOf(stringArray[i]);
                } else {
                    isFilterSC[i] = false;
                    idxSC[i] = -1;
                }

                if (text != null)
                    subStr = text.substring(text.indexOf(stringArray[i]) + 1);
                if (textTC != null)
                    subStrTC = textTC.substring(textTC.indexOf(stringArray[i]) + 1);
                if (textSC != null)
                    subStrSC = textSC.substring(textSC.indexOf(stringArray[i]) + 1);
            } else {
                if (subStr != null && subStr.indexOf(stringArray[i]) != -1) {
                    isFilter[i] = true;
                    idx[i] = subStr.indexOf(stringArray[i]) + 1 + idx[i - 1];
                } else {
                    isFilter[i] = false;
                    idx[i] = -1;
                }
                if (subStrTC != null && subStrTC.indexOf(stringArray[i]) != -1) {
                    isFilterTC[i] = true;
                    idxTC[i] = subStrTC.indexOf(stringArray[i]) + 1 + idxTC[i - 1];
                } else {
                    isFilterTC[i] = false;
                    idxTC[i] = -1;
                }
                if (subStrSC != null && subStrSC.indexOf(stringArray[i]) != -1) {
                    isFilterSC[i] = true;
                    idxSC[i] = subStrSC.indexOf(stringArray[i]) + 1 + idxSC[i - 1];
                } else {
                    isFilterSC[i] = false;
                    idxSC[i] = -1;
                }
                if (subStr != null)
                    subStr = subStr.substring(subStr.indexOf(stringArray[i]) + 1);
                if (subStrTC != null)
                    subStrTC = subStrTC.substring(subStrTC.indexOf(stringArray[i]) + 1);
                if (subStrSC != null)
                    subStrSC = subStrSC.substring(subStrSC.indexOf(stringArray[i]) + 1);
            }
        }
        for (int y = 0; y < isFilter.length; y++) {
            advMatch = isFilter[y];
            if (!advMatch)
                break;
        }
        for (int y = 0; y < isFilterTC.length; y++) {
            advMatchTC = isFilterTC[y];
            if (!advMatchTC)
                break;
        }
        for (int y = 0; y < isFilterSC.length; y++) {
            advMatchSC = isFilterSC[y];
            if (!advMatchSC)
                break;
        }
        if (advMatch) {
            for (int j = 0; j < idx.length; j++) {
                startIdx = idx[j];
                if (startIdx >= 0) {
                    try {
                        h.addHighlight(startIdx, startIdx + 1, new DefaultHighlighter.DefaultHighlightPainter(
                                highLightColor));
                    } catch (BadLocationException ble) {
                    }
                }
            }
        }
        if (advMatchTC) {
            for (int j = 0; j < idxTC.length; j++) {
                startIdxTC = idxTC[j];
                if (startIdxTC >= 0) {
                    try {
                        h.addHighlight(startIdxTC, startIdxTC + 1, new DefaultHighlighter.DefaultHighlightPainter(
                                highLightColor));
                    } catch (BadLocationException ble) {
                    }
                }
            }
        }
        if (advMatchSC) {
            for (int j = 0; j < idxSC.length; j++) {
                startIdxSC = idxSC[j];
                if (startIdxSC >= 0) {
                    try {
                        h.addHighlight(startIdxSC, startIdxSC + 1, new DefaultHighlighter.DefaultHighlightPainter(
                                highLightColor));
                    } catch (BadLocationException ble) {
                    }
                }
            }
        }
    }

    private void advHighlight(int row, String highlightString, Highlighter h, String cellText) {

        String textTC = null;
        String textSC = null;

        if (disInfoVec != null && row <= disInfoVec.size() - 1) {
            if (disInfoVec.get(row) instanceof SingleFutureListInfo) {
                SingleFutureListInfo info = (SingleFutureListInfo) disInfoVec.get(row);
                textTC = (String) info.getSecChiName();
                textSC = (String) info.getSecChiSCName();
                setOthersHighLight(textTC, textSC, highlightString, h, cellText);
            } else if (disInfoVec.get(row) instanceof WarrantListInfo) {
                WarrantListInfo info = (WarrantListInfo) disInfoVec.get(row);
                textTC = (String) info.getSecChiName();
                textSC = (String) info.getSecChiSCName();
                setOthersHighLight(textTC, textSC, highlightString, h, cellText);
            } else if (disInfoVec.get(row) instanceof SingleOptionListInfo) {
                SingleOptionListInfo info = (SingleOptionListInfo) disInfoVec.get(row);
                textTC = (String) info.getSecChiName();
                textSC = (String) info.getSecChiSCName();
                setOthersHighLight(textTC, textSC, highlightString, h, cellText);
            } else if (disInfoVec.get(row) instanceof IndexFutStruct) {
                IndexFutStruct info = (IndexFutStruct) disInfoVec.get(row);
                textTC = (String) info.gettcName();
                textSC = (String) info.getchiName();
                setOthersHighLight(textTC, textSC, highlightString, h, cellText);
            }
        }
    }

    public boolean isASharePanel() {
        return isASharePanel;
    }

    public void setASharePanel(boolean isASharePanel) {
        this.isASharePanel = isASharePanel;
    }

    public void setScreen(Screen object) {
        this.screen = object;
    }

}
