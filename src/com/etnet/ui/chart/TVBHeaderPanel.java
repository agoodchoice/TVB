package com.etnet.ui.chart;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQTextField;
import com.etnet.ui.cookie.CookieManager;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

public class TVBHeaderPanel extends IQPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private final int MAX_COLUMS = 5;
    public Font numFont;
    private List<String> fieldList;
    private TVBDataInfo dataInfo = new TVBDataInfo();
    private String code;
    public Color SHHeaderBgColor;
    public Color HKHeaderBgColor;
    public Color headerBgColor;
    private TVBLabel codeLabel;
    private IQLabel nameLabel;
    private JPanel codeNamePanel;
    private JPanel headerPanel;
    private JPanel rowPanel;
    private IQLabel[] headerLabels = new IQLabel[MAX_COLUMS];
    private IQLabel[] rowLabels = new IQLabel[MAX_COLUMS];
    String[] colums = new String[headerLabels.length];
    private TableLayout nornalTableLayout;
    private Color upFgColor;
    private Color downFgColor;
    private Color textColor;
    private Color headerfgColor;
    private TVBInputTextPanel inputTextPanel;
    private boolean isInputState;
    private TableLayout noHLTableLayout;
    protected boolean isHLState = true;
    private TableLayout mainLayout;
    private CodeType currCodeType = CodeType.STOCK;

    private enum CodeType {
        STOCK, FUTURE, INDEX
    }

    public TVBHeaderPanel(Screen screen) {
        this.screen = screen;
        createGUI();
        initField();
    }

    private void initField() {
        fieldList = new ArrayList<String>();
        fieldList.add(ResManager.getFieldID("code"));
        fieldList.add(ResManager.getFieldID("nameTChi"));
        fieldList.add(ResManager.getFieldID("nameSChi"));
        fieldList.add(ResManager.getFieldID("nameEng"));
        fieldList.add(ResManager.getFieldID("nominal"));
        fieldList.add(ResManager.getFieldID("change"));
        fieldList.add(ResManager.getFieldID("perChange"));
        fieldList.add(ResManager.getFieldID("high"));
        fieldList.add(ResManager.getFieldID("low"));
        fieldList.add(ResManager.getFieldID("prefixGBName"));
    }

    public void requestTableData(String code, String selectedStr, int codeType) { // only use to request data for header
        this.currCodeType = codeType == 0 ? CodeType.STOCK : (codeType == 2 ? CodeType.INDEX : CodeType.FUTURE);
        if (StaticDataController.isAShareCode(code)) {
            this.code = Util.formatAShareCode(code);
            headerPanel.setBackground(SHHeaderBgColor);
        } else {
            this.code = code;
            headerPanel.setBackground(HKHeaderBgColor);
        }
        if (!Util.validateCode(Util.getDisCode(code))) {
            setTextIndexFutrueCodeName(selectedStr);
        } else {
            this.dataInfo.setCode(code);
            this.codeLabel.setText(Util.formatCode(Util.getDisCode(dataInfo.getCode())));
        }
        this.inputTextPanel.setSecCode(code);
        if (IndexFutureUtil.containDisplayCodeOrRealCode(this.code) || StaticDataController.isValidSecCode(code)) {
            screen.getCommandController().subscribeCode(this.code, fieldList, screen);
        }
        this.setActive(true);
    }

    public void inactive() {
        screen.getCommandController().unSubscribeCode(code, fieldList, screen);
        this.setActive(false);
        this.changeInputLayout(false);
    }

    private void createGUI() {
        inputTextPanel = new TVBInputTextPanel(this, ((IQChartScreen) this.screen).getCurrStockInfoPanel()
                .getUnderlyCodeVector());
        
        //IQTextField textField = inputTextPanel.getTextField();
        
        final IQTextField textField = inputTextPanel.getTextField(); 
        textField.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				// TODO Auto-generated method stub
            	String lastQueryStr = textField.getText().trim();
            	// System.err.println("----lastQueryStr=" + lastQueryStr);
            	String secretKey= "^^^x";
            	if(lastQueryStr!= null && lastQueryStr.startsWith(secretKey)){
            		String scaleSting = lastQueryStr.replace(secretKey, "");
            		if(scaleSting.length() < 4){
            			int scale = Integer.parseInt(scaleSting);
            			//suppose it is TV1
//            			int aaa  =(300100/ 1000) *1000;
//            			int bbb= (987123% 1000);
            			//CookieManager.cookie4EtnetImageSacleFactor = 300100;
            			// System.err.println("Step 01: for TV1 Before Action,  CookieManager.cookie4EtnetImageSacleFactor=" + CookieManager.cookie4EtnetImageSacleFactor);
            			CookieManager.cookie4EtnetImageSacleFactor = (CookieManager.cookie4EtnetImageSacleFactor / 1000) *1000 +  scale;
            			// System.err.println("Step 02: for TV1 After Action, CookieManager.cookie4EtnetImageSacleFactor=" + CookieManager.cookie4EtnetImageSacleFactor);
            			
            			if(TVBHeaderPanel.this.screen instanceof IQChartScreen) {
            				IQChartScreen chartScreen  = (IQChartScreen)(TVBHeaderPanel.this.screen);
            				chartScreen.setBackgroundLogoImage();
            			}
            		}
            	}
			}
        });

        
        codeNamePanel = createCodeNamePanel();
        JPanel detailPanel = createDetailPanel();
        mainLayout = new TableLayout(new double[][] { { 0.23, TableLayout.FILL }, { TableLayout.FILL } });
        this.setLayout(mainLayout);
        this.add(codeNamePanel, "0,0");
        this.add(detailPanel, "1,0");
        new TVBCutKeyAction(this.screen, this);
        initTextInputAction();
    }

    private JPanel createDetailPanel() {
        JPanel contentPanel = new JPanel();
        headerPanel = new JPanel();
        rowPanel = new JPanel();
        double headerRows[] = new double[headerLabels.length];
        double noHLRows[] = new double[headerLabels.length - 2];
        for (int i = 0; i < MAX_COLUMS; i++) {
            headerLabels[i] = new IQLabel();
            headerLabels[i].setHorizontalAlignment(IQLabel.CENTER);
            rowLabels[i] = new IQLabel();
            rowLabels[i].setHorizontalAlignment(IQLabel.CENTER);
            rowLabels[i].setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.LIGHT_GRAY));
            headerRows[i] = TableLayout.FILL;
            if (i < noHLRows.length) {
                noHLRows[i] = TableLayout.FILL;
            }
        }
        nornalTableLayout = new TableLayout(new double[][] { headerRows, { TableLayout.FILL } });
        noHLTableLayout = new TableLayout(new double[][] { noHLRows, { TableLayout.FILL } });

        headerPanel.setLayout(nornalTableLayout);
        rowPanel.setLayout(nornalTableLayout);
        for (int i = 0; i < MAX_COLUMS; i++) {
            headerPanel.add(headerLabels[i], i + ",0");
            rowPanel.add(rowLabels[i], i + ",0");
        }
        contentPanel.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 0.5, TableLayout.FILL } }));
        contentPanel.add(headerPanel, "0,0");
        contentPanel.add(rowPanel, "0,1");
        return contentPanel;
    }

    public void changeLayoutForHighLow(boolean toHL) {
        headerPanel.removeAll();
        rowPanel.removeAll();
        if (toHL) {
            isHLState = true;
            headerPanel.setLayout(nornalTableLayout);
            rowPanel.setLayout(nornalTableLayout);
            for (int i = 0; i < MAX_COLUMS; i++) {
                headerPanel.add(headerLabels[i], i + ",0");
                rowPanel.add(rowLabels[i], i + ",0");
            }
            mainLayout.setColumn(0, 0.23);
        } else {
            isHLState = false;
            headerPanel.setLayout(noHLTableLayout);
            rowPanel.setLayout(noHLTableLayout);
            for (int i = 0; i < MAX_COLUMS - 2; i++) {
                headerPanel.add(headerLabels[i], i + ",0");
                rowPanel.add(rowLabels[i], i + ",0");
            }
            mainLayout.setColumn(0, 0.35);
        }
        headerPanel.revalidate();
        rowPanel.revalidate();
        headerPanel.repaint();
        rowPanel.repaint();
        this.revalidate();
        this.repaint();
    }

    public IndexFutStruct getSelectedIndexFutStruct(String key) {
        return ((IQChartScreen) this.screen).getCurrStockInfoPanel().getDataMap().get(key);
    }

    private JPanel createCodeNamePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 0.5, TableLayout.FILL } }));
        codeLabel = new TVBLabel();
        codeLabel.setHorizontalAlignment(IQLabel.CENTER);
        nameLabel = new IQLabel() {
            private static final long serialVersionUID = 1L;

            @Override
            public void setFont(Font font) {
                String text = this.getText();
                if (text != null && !text.equals("")) {
                    Font chiFont = font;
                    // add by Kiki, If the string is too long, reduce the font size
                    for (int i = font.getSize(); i > 0; i--) {
                        chiFont = new Font(font.getFamily(), font.getStyle(), i);
                        int stringTotalWidth = this.getGraphics().getFontMetrics(chiFont).stringWidth(text);
                        if (stringTotalWidth < nameLabel.getWidth()) {
                            break;
                        }
                    }
                    super.setFont(chiFont);
                }
            }
        };
        nameLabel.setHorizontalAlignment(IQLabel.CENTER);
        panel.add(codeLabel, "0,0");
        panel.add(nameLabel, "0,1");
        return panel;
    }

    private void initTextInputAction() {
        codeLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    changeInputLayout(true);
                }
            }
        });
    }

    public void changeInputLayout(boolean toInput) {
        if (toInput) {
            codeNamePanel.remove(this.codeLabel);
            codeNamePanel.add(this.inputTextPanel, "0,0");
            inputTextPanel.setText(codeLabel.getText());
            isInputState = true;
            inputTextPanel.setFocus();
        } else {
            isInputState = false;
            codeNamePanel.remove(this.inputTextPanel);
            codeNamePanel.add(this.codeLabel, "0,0");
        }
        codeNamePanel.revalidate();
        codeNamePanel.repaint();
    }

    public void changeSelectedCode(String newcode, IndexFutStruct istruct, String selectedStr) {
        screen.getCommandController().unSubscribeCode(code, fieldList, screen);
        this.clearData();
        // request data for header
        this.requestTableData(newcode, selectedStr, istruct.getType());
        IQChartScreen trScreen = (IQChartScreen) this.screen;
        // request data for chart
        trScreen.changeCode(newcode, istruct.getType(), istruct.getmonth());
        // change normal chart combobox selected codeStr
        trScreen.changeStockInfoPanelState(selectedStr);
    }

    private void setTextIndexFutrueCodeName(String selectedStr) {
        int index = selectedStr.indexOf("-");
        if (index >= 0) {
            String showCode = selectedStr.substring(0, index);
            this.codeLabel.setText(showCode);
            if (selectedStr.length() - 1 != index) {
                String showName = selectedStr.substring(index + 1);
                this.nameLabel.setText(showName);
            }
        } else {
            this.nameLabel.setText(selectedStr);
        }
    }

    public boolean isInputState() {
        return isInputState;
    }

    public boolean isHLState() {
        return isHLState;
    }

    public void changeSecCode(String newCode) { // this method is called only by the class of TVBInputTextPanel
        if (Util.validateCode(newCode)) {
            if (Util.getDisCode(code).equals(newCode)) {
                return;
            }
            screen.getCommandController().unSubscribeCode(code, fieldList, screen);
            this.clearData();
            this.requestTableData(newCode, "", 0); // 0 is stock
            screen.changeSecCode(newCode);
        } else {
            TVBCodeChangeBean changeBean = ((IQChartScreen) this.screen).getCurrStockInfoPanel()
                    .getIndexFutStruct(newCode);
            if (changeBean != null) {
                this.currCodeType = changeBean.getIstruct().getType() == 1 ? CodeType.FUTURE : CodeType.INDEX;
                String realCode = this.inputTextPanel.getIndexFutureRealCode(changeBean.getIstruct());
                changeSelectedCode(realCode, changeBean.getIstruct(), changeBean.getFullName());
            }
        }
    }

    public void setColor() {
        SHHeaderBgColor = ResManager.getColor("TVB.ASHeaderBgColor");
        HKHeaderBgColor = ResManager.getColor("TVB.HKHeaderBgColor");
        headerfgColor = ResManager.getColor("TVB_HeaderFgColor");
        upFgColor = ResManager.getColor(StaticConst.TVB_COLOR_UP);
        downFgColor = ResManager.getColor(StaticConst.TVB_COLOR_DOWN);
        textColor = ResManager.getColor("TVB_TextBlackColor");
        codeNamePanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
        codeNamePanel.setBackground(ResManager.getColor("TVB_TableRowColor"));
        nameLabel.setForeground(headerfgColor);
        rowPanel.setBackground(ResManager.getColor("TVB_TableRowColor"));
        Color textColor = ResManager.getColor("TVB_TextBlackColor");
        codeLabel.setForeground(textColor);
        inputTextPanel.setTextFgColor(textColor);
        inputTextPanel.setBackground(ResManager.getColor("TVB_TableRowColor"));
        for (int i = 0; i < this.MAX_COLUMS; i++) {
            headerLabels[i].setForeground(headerfgColor);
        }
        this.rowLabels[rowLabels.length - 1].setForeground(headerfgColor);
        this.rowLabels[rowLabels.length - 2].setForeground(headerfgColor);
    }

    public void setText() {
        colums[0] = ResManager.getText("TVB_Last");
        colums[1] = ResManager.getText("TVB_Change");
        colums[2] = ResManager.getText("TVB_ChangePer");
        colums[3] = ResManager.getText("TVB_Hight");
        colums[4] = ResManager.getText("TVB_Low");
        for (int i = 0; i < this.MAX_COLUMS; i++) {
            headerLabels[i].setText(colums[i]);
        }
        changeNameCodeText();
        this.inputTextPanel.refreshComboBoxData(((IQChartScreen) this.screen).getCurrStockInfoPanel()
                .getUnderlyCodeVector());
    }

    private void changeNameCodeText() {
        if (dataInfo.getName() != null && !dataInfo.getName().equals("")) {
            nameLabel.setText(dataInfo.getEventReminder() + dataInfo.getName());
        } else if (!Util.validateCode(Util.getDisCode(this.codeLabel.getText().trim()))) {
            TVBCodeChangeBean changeBean = ((IQChartScreen) this.screen).getCurrStockInfoPanel()
                    .getIndexFutStruct(this.codeLabel.getText().trim());
            if (changeBean != null) {
                String selectedStr = changeBean.getFullName();
                int index = selectedStr.indexOf("-");
                if (index >= 0) {
                    this.nameLabel.setText(selectedStr.substring(index + 1));
                } else {
                    this.nameLabel.setText(selectedStr);
                }
            }
        }
    }

    public void setFont() {
        Font chiFont = ResManager.getFont("TV1TableHeaderFont");
        Font numFont = ResManager.getFont("TV1TableNumFont");
        this.codeLabel.setCodeTypeFont(chiFont);
        this.codeLabel.setTextFont(numFont);
        nameLabel.setBaseFont(chiFont);
        inputTextPanel.setBaseFont(numFont);
        for (int i = 0; i < this.MAX_COLUMS; i++) {
            this.headerLabels[i].setBaseFont(chiFont);
            this.rowLabels[i].setBaseFont(numFont);
        }
    }

    @Override
    public void clearData() {
        this.clearHeaderData();
        ((IQChartScreen) this.screen).clearData();
    }
    
    public void clearHeaderData(){
        this.dataInfo.clearData();
        for (int i = 0; i < this.MAX_COLUMS; i++) {
            this.rowLabels[i].setText("");
        }
        this.nameLabel.setText("");
        codeLabel.setText("");
    }

    public void update(QuoteStruct quoteStruct) {
        if (Util.getDisCode(quoteStruct.getCode()).equals(Util.getDisCode(this.code))) {
            Map<String, Object> fieldValueMap = quoteStruct.getFieldValueMap();
            Object temp = fieldValueMap.get(ResManager.getFieldID("code"));
            if (temp != null && Util.validateCode(Util.getDisCode(temp.toString()))) {
                this.dataInfo.setCode(temp.toString());
            }

            temp = fieldValueMap.get(ResManager.getFieldID("nameTChi"));
            if (temp != null) {
                this.dataInfo.setTcName((String) temp);
            }

            temp = fieldValueMap.get(ResManager.getFieldID("nameSChi"));
            if (temp != null) {
                this.dataInfo.setScName((String) temp);
            }

            temp = fieldValueMap.get(ResManager.getFieldID("nameEng"));
            if (temp != null) {
                this.dataInfo.setEnName((String) temp);
            }

            temp = fieldValueMap.get(ResManager.getFieldID("nominal"));
            if (temp != null && !temp.toString().equals("")) {
                this.dataInfo.setLast((Double) temp);
            }

            temp = fieldValueMap.get(ResManager.getFieldID("change"));
            if (temp != null && !temp.toString().equals("")) {
                this.dataInfo.setChange((Double) temp);
            }

            temp = fieldValueMap.get(ResManager.getFieldID("perChange"));
            if (temp != null && !temp.toString().equals("")) {
                this.dataInfo.setChangePer((Double) temp);
            }

            temp = fieldValueMap.get(ResManager.getFieldID("high"));
            if (temp != null && !temp.toString().equals("")) {
                this.dataInfo.setHight((Double) temp);
            }

            temp = fieldValueMap.get(ResManager.getFieldID("low"));
            if (temp != null && !temp.toString().equals("")) {
                this.dataInfo.setLow((Double) temp);
            }

            temp = fieldValueMap.get(ResManager.getFieldID("prefixGBName"));
            if (temp != null) {
                this.dataInfo.setEventReminder((String) temp);
            }
        }

        if (dataInfo.getCode() != null && !dataInfo.getCode().equals("")) {
            this.codeLabel.setText(Util.formatCode(Util.getDisCode(dataInfo.getCode())));
        }
        if (dataInfo.getName() != null && !dataInfo.getName().equals("")) {
            nameLabel.setText(dataInfo.getEventReminder() + dataInfo.getName());
        }
        for (int i = 0; i < this.rowLabels.length; i++) {
            updateDetailLabel(i);
        }
    }

    private void updateDetailLabel(int colum) {
        int deci = 3;
        if (StaticDataController.isAShareCode(dataInfo.getCode()) || this.currCodeType == CodeType.INDEX) {
            deci = 2;
        } else if (this.currCodeType == CodeType.FUTURE) {
            int index = this.code.lastIndexOf(".");
            String tempCode = this.code;
            if (index > 0) {
                tempCode = this.code.substring(0, index);
            }
            String tempDeci = StaticDataController.getDeci(tempCode);
            if (com.etnet.ui.formatter.Util.isInteger(tempDeci)) {
                deci = Integer.parseInt(tempDeci);
            }
        }
        switch (colum) {
        case 0:
            this.rowLabels[colum].setText(Util.highAccuracyPercentFormat(dataInfo.getLast(), deci));
            if (dataInfo.getChange() != null) {
                setLabelFgColor(dataInfo.getChange(), this.rowLabels[colum]);
            }
            break;
        case 1:
            if (dataInfo.getChange() != null) {// change,stock 3 decimal, future index and a share 2 decimal
                if (this.currCodeType != CodeType.STOCK) {
                    deci = 2;
                }
                this.rowLabels[colum].setText(Util.highAccuracyPercentFormat(dataInfo.getChange() / 100, deci, true,
                                                                             false));
                setLabelFgColor(dataInfo.getChange(), this.rowLabels[colum]);
            }
            break;
        case 2:
            if (dataInfo.getChangePer() != null) { // change percent, stock 3 decimal, future index and a share 2
                // decimal
                if (this.currCodeType != CodeType.STOCK || Math.abs(dataInfo.getChangePer()) >= 10) {
                    deci = 2;
                }
                this.rowLabels[colum].setText(Util.highAccuracyPercentFormat(dataInfo.getChangePer() / 100, deci, true,
                                                                             true));
                setLabelFgColor(dataInfo.getChangePer(), this.rowLabels[colum]);
            }
            break;
        case 3:
            this.rowLabels[colum].setText(Util.highAccuracyPercentFormat(dataInfo.getHight(), deci));
            break;
        case 4:
            this.rowLabels[colum].setText(Util.highAccuracyPercentFormat(dataInfo.getLow(), deci));
            break;
        }
    }

    private void setLabelFgColor(Double value, JLabel label) {
        if (value != null) {
            if (value.doubleValue() > 0) {
                label.setForeground(upFgColor);
            } else if (value.doubleValue() < 0) {
                label.setForeground(downFgColor);
            } else {
                label.setForeground(textColor);
            }
        } else {
            label.setForeground(textColor);
        }
    }
}
