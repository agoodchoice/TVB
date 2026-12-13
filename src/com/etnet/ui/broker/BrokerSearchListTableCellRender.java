package com.etnet.ui.broker;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.Vector;

import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;

import com.etnet.storage.staticdata.BrokerSrchStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.broker.bean.BrokerSearchDataAccess;
import com.etnet.ui.componets.IQTable;

public class BrokerSearchListTableCellRender extends JTextField implements TableCellRenderer {
    private int screenType;
    Color oddRowBgColor = Color.WHITE;
    Color evenRowbBgColor = new Color(238, 238, 238);
    Color textColor = Color.BLACK;
    Font font;
    Font wordsFont = ResManager.getFont("PinYinDisFont", ResManager.TC);
    Font wordEngFont = ResManager.getFont("BrokerMonitorScreen.commonText", ResManager.TC);
    Font numberFont = ResManager.getFont("BrokerMonitorScreen.commonText", ResManager.TC);

    BrokerSearchDataAccess dataAccess;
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

    public BrokerSearchDataAccess getDataAccess() {
        return dataAccess;
    }

    public void setDataAccess(BrokerSearchDataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public BrokerSearchListTableCellRender(int screenType) {
        super();
        this.screenType = screenType;
        setFont();
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
            int row, int column) {
        // System.out.println("BrokerSearchListTableCellRender row " + row);
        if (column == 0) {
            font = numberFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else if (column == 1) {
            font = wordsFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        } else if (column == 2) {
            font = wordEngFont;
            this.setHorizontalAlignment(SwingConstants.LEFT);
        }

        if (table instanceof IQTable) {
            IQTable t = (IQTable) table;
            if (tableRatio == 0.0)
                font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * t.getRatio()));
            else {
                font = new Font(font.getName(), font.getStyle(), (int) (font.getSize() * tableRatio));
                table.setRowHeight((int) (20 * tableRatio));
                // setWidth((int)(getWidth()*tableRatio));
            }

            if (table.getSelectedRowCount() == 0) {
                table.setRowSelectionInterval(0, 0);
            } else if (initSet && infocus && table.getSelectedRowCount() != 0) {
                // table.setRowSelectionInterval(1, 1); //hidden by stephen
                initSet = false;
            }
        }
        this.setFont(font);

        if (row % 2 == 0) {
            this.setBackground(evenRowbBgColor);
        } else
            this.setBackground(oddRowBgColor);

        // Component component = super.getTableCellRendererComponent(table,
        // value, isSelected, hasFocus, row, column);

        if (table.isRowSelected(row)) {
            // Highlight self.
            this.setBackground(ResManager.getColor("CodeSearch.HighlightBgColor"));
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

        if (column == 0) { // hidden broker code in first column
            this.setText("");
        } else if (column == 1) {
            if (disInfoVec != null && row <= disInfoVec.size() - 1) {
                if (disInfoVec.get(row) instanceof BrokerSrchStruct) {
                    BrokerSrchStruct info = (BrokerSrchStruct) disInfoVec.get(row);
                    int begin = info.getChHighLightBeginPos();
                    int end = info.getChHighLightEndPos();
                    try {
                        if (info.getSingleChPos() != null && info.getSingleChPos().length > 0) {
                            int postion[] = info.getSingleChPos();
                            for (int i = 0; i < postion.length; i++) {
                                h.addHighlight(postion[i], postion[i] + 1,
                                               new DefaultHighlighter.DefaultHighlightPainter(ResManager
                                                       .getColor("CodeSearch.HighlightTextColor")));
                            }
                        } else if (begin != -1 && end != -1) {
                            h.addHighlight(begin, end, new DefaultHighlighter.DefaultHighlightPainter(ResManager
                                    .getColor("CodeSearch.HighlightTextColor")));
                        }
                    } catch (BadLocationException e) {
                        e.printStackTrace();
                    }

                }

            }
            // } else if (column == 0 || column == 2) {
        } else if (column == 2) {
            if (disInfoVec != null && row <= disInfoVec.size() - 1) {
                if (disInfoVec.get(row) instanceof BrokerSrchStruct) {
                    BrokerSrchStruct info = (BrokerSrchStruct) disInfoVec.get(row);
                    int begin = info.getEnHighLightBeginPos();
                    int end = info.getEnHighLightEndPos();
                    if (begin != -1 && end != -1) {
                        try {
                            h.addHighlight(begin, end, new DefaultHighlighter.DefaultHighlightPainter(ResManager
                                    .getColor("CodeSearch.HighlightTextColor")));
                        } catch (BadLocationException ble) {
                        }
                    }
                }
            }
        }

        return this;
    }

    public void setColor() {
        textColor = ResManager.getColor("SecurityListTextColor");
        oddRowBgColor = ResManager.getColor("RowBGColor_1");
        evenRowbBgColor = ResManager.getColor("RowBGColor_2");
    }

    public void setFont() {
        switch (screenType) {
        case BrokerSearchJPanel.SCREEN_TYPE_MED_HORI:
        case BrokerSearchJPanel.SCREEN_TYPE_MED_QUARTER:
            wordsFont = ResManager.getFont("MedPinYinDisFont", ResManager.TC);
            wordEngFont = ResManager.getFont("MedBrokerMonitorScreen.commonText", ResManager.TC);
            numberFont = ResManager.getFont("MedBrokerMonitorScreen.commonText", ResManager.TC);
            break;
        case BrokerSearchJPanel.SCREEN_TYPE_FULL:
        case BrokerSearchJPanel.SCREEN_TYPE_MED_NORMAL:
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

    // add
    public void setHighlightRow(int row) {
        highlightRow = row;
    }

    public void setDispInfoVec(Vector disInfoVec) {
        this.disInfoVec = disInfoVec;
    }

    private void advHighlight(int row, String highlightString, Highlighter h, String cellText) {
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
        String text = null;
        String textTC = null;
        String textSC = null;
        String subStr = null;
        String subStrTC = null;
        String subStrSC = null;

        if (row <= disInfoVec.size() - 1) {
            if (disInfoVec.get(row) instanceof BrokerSrchStruct) {
                BrokerSrchStruct info = (BrokerSrchStruct) disInfoVec.get(row);
                text = (String) cellText;
                textTC = (String) info.getTcName();
                textSC = (String) info.getScName();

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
                                ResManager.getColor("BrokerSearch.HighlightTextColor")));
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
                                ResManager.getColor("BrokerSearch.HighlightTextColor")));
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
                                ResManager.getColor("BrokerSearch.HighlightTextColor")));
                    } catch (BadLocationException ble) {
                    }
                }
            }
        }
    }
}
