package com.etnet.ui.chart.tvchart;

import java.awt.Color;
import java.awt.Font;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.layout.TableLayout;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.IndexFutureUtil;

public class TVDualChartHeaderPanel extends TVBaseHeaderPanel {
    private static final long serialVersionUID = 1L;
    private IQLabel lastName;
    private IQLabel changeName;
    private IQLabel changePerName;
    private IQLabel highDayName;
    private IQLabel lowDayName;
    private IQLabel highDayValue;
    private IQLabel lowDayValue;
    private IQLabel headerLabel;

    private JPanel detailPanel;
    boolean isAhPair = false;
    public void showAhPair(boolean isAhPair) {
    	this.isAhPair = isAhPair;
    	this.setStockTypeTitle(code);
    }
    
    public TVDualChartHeaderPanel(ITVHeader headerInterface) {
    	this(headerInterface, false);
    }
	
    public TVDualChartHeaderPanel(ITVHeader headerInterface, boolean isTV3_mode) {
        super(headerInterface, isTV3_mode);
        super.setHeaderType(TVBaseHeaderPanel.DUAL_CHART);
        createGUI();
    }

    @Override
    protected void initField() {
        super.initField();
        super.addField(ResManager.getFieldID("high"));
        super.addField(ResManager.getFieldID("low"));
        
        super.addField(ResManager.getFieldID("52WkHigh"));
        super.addField(ResManager.getFieldID("52WkLow"));

    }

    private void createGUI() {
        headerLabel = new IQLabel();
        headerLabel.setOpaque(true);
        headerLabel.setHorizontalAlignment(IQLabel.CENTER);

        changeLayoutPanel
                .setLayout(new TableLayout(new double[][] { { 0.5, TableLayout.FILL }, { TableLayout.FILL } }));
        changeLayoutPanel.add(codeLabel, "0,0");
        changeLayoutPanel.add(nameLabel, "1,0");

        detailPanel = createDetailPanel();

        TableLayout mainLayout = new TableLayout(new double[][] { { 0.01, 0.16, TableLayout.FILL, 0.1, 0.02 },
                { 1.0 / 3, TableLayout.FILL } });
        this.setLayout(mainLayout);
        this.add(headerLabel, "1,0");
        this.add(this.changeLayoutPanel, "2,0");
        this.add(this.detailPanel, "0,1,4,1");
    }

    private JPanel namePanel;
    private JPanel valuePanel;
    private TableLayout layout;
    private boolean isShowHighLow = true;

    public JPanel createDetailPanel() {
        lastName = new IQLabel();
        changeName = new IQLabel();
        changePerName = new IQLabel();
        highDayName = new IQLabel();
        lowDayName = new IQLabel();
        highDayValue = new IQLabel();
        lowDayValue = new IQLabel();

        nominalLabel.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.LIGHT_GRAY));
        changeLabel.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.LIGHT_GRAY));
        changePerLabel.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.LIGHT_GRAY));
        highDayValue.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.LIGHT_GRAY));
        lowDayValue.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.LIGHT_GRAY));

        lastName.setHorizontalAlignment(IQLabel.CENTER);
        changeName.setHorizontalAlignment(IQLabel.CENTER);
        changePerName.setHorizontalAlignment(IQLabel.CENTER);
        highDayName.setHorizontalAlignment(IQLabel.CENTER);
        lowDayName.setHorizontalAlignment(IQLabel.CENTER);
        highDayValue.setHorizontalAlignment(IQLabel.CENTER);
        lowDayValue.setHorizontalAlignment(IQLabel.CENTER);

        JPanel rowPanel = new JPanel();
        TableLayout nornalTableLayout = new TableLayout(new double[][] { { TableLayout.FILL },
                { 0.5, TableLayout.FILL } });
        rowPanel.setLayout(nornalTableLayout);

        namePanel = new JPanel();
        layout = new TableLayout(new double[][] { { 0.21, 0.18, 0.19, 0.21, 0.21 }, { TableLayout.FILL } });
        namePanel.setLayout(layout);
        namePanel.add(lastName, "0,0");
        namePanel.add(changeName, "1,0");
        namePanel.add(changePerName, "2,0");
        namePanel.add(highDayName, "3,0");
        namePanel.add(lowDayName, "4,0");

        valuePanel = new JPanel();
        valuePanel.setOpaque(false);
        valuePanel.setLayout(layout);
        valuePanel.add(nominalLabel, "0,0");
        valuePanel.add(changeLabel, "1,0");
        valuePanel.add(changePerLabel, "2,0");
        valuePanel.add(highDayValue, "3,0");
        valuePanel.add(lowDayValue, "4,0");

        rowPanel.add(namePanel, "0,0");
        rowPanel.add(valuePanel, "0,1");

        return rowPanel;

    }
    public void setlayoutForHighLow(boolean isShowHighLow) {
        this.isShowHighLow = isShowHighLow;
        if (this.isShowHighLow) {
            layout.setColumn(0, 0.21);
            layout.setColumn(1, 0.18);
            layout.setColumn(2, 0.19);
            layout.setColumn(3, 0.21);
            layout.setColumn(4, TableLayout.FILL);
        } else {
            layout.setColumn(0, 0.33);
            layout.setColumn(1, 0.33);
            layout.setColumn(2, TableLayout.FILL);
            layout.setColumn(3, 0);
            layout.setColumn(4, 0);
        }
        namePanel.revalidate();
        namePanel.repaint();
        valuePanel.revalidate();
        valuePanel.repaint();
        this.revalidate();
        this.repaint();
    	
    }
    
    public void changeLayoutForHighLow() {
    	if(!DataLoadScreen.isFOREX(this.code)) {
    		this.setlayoutForHighLow(!this.isShowHighLow);
    	}
    }

    @Override
    public void requestTableData(String code, int codeType) { // only use to request data for header
        super.requestTableData(code, codeType);
        setStockTypeTitle(code);
        this.setText();
        
        setHeaderColor(this.namePanel, this.code);
    }

    private void setStockTypeTitle(String code) {
    	
    	String aShareCode = Util.getAShareCode(code);
    	boolean isAhPair = this.isAhPair; 
    	if (aShareCode != null && (aShareCode.startsWith(Util.ASHARE_SH) || aShareCode.startsWith(Util.ASHARE_SZ))) {
    		isAhPair = true;
    	}
    			
    	if (DataLoadScreen.isFOREX(code)) { // a share
            headerLabel.setText("");
        } else if (StaticDataController.isAShareCode(code) ) { // a share
            headerLabel.setText(ResManager.getText("TVBChartScreen.DualChartAShare"));  //AShare
        } else if (Util.validateCode(code) && StaticDataController.isValidSecCode(code) && isAhPair) {// HShare
            headerLabel.setText(ResManager.getText("TVBChartScreen.DualChartHShare"));
        } else if (Util.validateCode(code) && StaticDataController.isValidSecCode(code)) {// HongKong code
            headerLabel.setText(ResManager.getText("TVBChartScreen.DualChart_HK"));
        } else if (IndexFutureUtil.containDisplayCodeOrRealCode(code)) { // index and future
            String displayCode = IndexFutureUtil.realCode2DisplayCode(code);
            if (displayCode != null && displayCode.startsWith("F")) {
                headerLabel.setText(ResManager.getText("TVBChartScreen.DualChartFuture"));
            } else {
                headerLabel.setText(ResManager.getText("TVBChartScreen.DualChartIndex"));
            }
        } else {
        	headerLabel.setText("");
        }

    	this.setColor();
    }

    @Override
    public void update(QuoteStruct quoteStruct) {
    	if(DataLoadScreen.isFOREX(quoteStruct.getCode())) {
	   		 Map<String, Object> fieldValueMap = quoteStruct.getFieldValueMap();
	   		 if(fieldValueMap.get(StaticConst.DAILY_LAST2_FID) != null) {
	   			 super.update(quoteStruct);
	   			 return;
	   		 }
    	}

        super.update(quoteStruct);
        if (Util.getDisCode(quoteStruct.getCode()).equals(Util.getDisCode(super.code))) {
            Map<String, Object> fieldValueMap = quoteStruct.getFieldValueMap();
            int deci = getDecimal();
            Object temp = fieldValueMap.get(ResManager.getFieldID("high"));
            if (temp != null && !temp.toString().equals("")) {
                this.dataInfo.setHight((Double) temp);
            }

            temp = fieldValueMap.get(ResManager.getFieldID("low"));
            if (temp != null && !temp.toString().equals("")) {
                this.dataInfo.setLow((Double) temp);
            }

            temp = fieldValueMap.get(ResManager.getFieldID("52WkHigh"));
            if (temp != null && !temp.toString().equals("")) {
                this.dataInfo.setHight_52week((Double) temp);
            }

            temp = fieldValueMap.get(ResManager.getFieldID("52WkLow"));
            if (temp != null && !temp.toString().equals("")) {
                this.dataInfo.setLow_52week((Double) temp);
            }
            
            String high = Util.highAccuracyPercentFormat(dataInfo.getHight(), deci);
            String low = Util.highAccuracyPercentFormat(dataInfo.getLow(), deci);

            String high_52week = Util.highAccuracyPercentFormat(dataInfo.getHight_52week(), deci);
            String low_52week = Util.highAccuracyPercentFormat(dataInfo.getLow_52week(), deci);

            
            if(this.isTV_Mode3) {
	            if (!"".equals(high_52week)) {
	                this.highDayValue.setText(high_52week + "");
	            }
	            if (!"".equals(low_52week)) {
	                this.lowDayValue.setText(low_52week + "");
	            }
            } else {
                if (!"".equals(high)) {
                    this.highDayValue.setText(high +"");
                }
                if (!"".equals(low)) {
                    this.lowDayValue.setText(low+"");
                }
            }
            
//            setHeaderColor(this.namePanel, this.code);
//			
//            if (StaticDataController.isAShareCode(super.code)) {
//                headerLabel.setForeground(Color.RED);
//            } else {
//                headerLabel.setForeground(Color.BLUE);
//            }
            
        }
    }

    @Override
    public void clearData() {
        super.clearData();
        this.highDayValue.setText("");
        this.lowDayValue.setText("");
        this.headerLabel.setText("");
    }

    public void active(String newCode) {
		super.active();
    	this.code = newCode;
        if(DataLoadScreen.isFOREX(this.code)) { 
	        lastName.setText("");
	        changeName.setText("");
	       
	        changePerName.setText("");
	        highDayName.setText("");
	        lowDayName.setText("");
        } 
    }
    
    @Override
    public void setText() {
        super.setText();
        if (!"".equals(code)) {
            this.setStockTypeTitle(code);
        }
        
        if(DataLoadScreen.isFOREX(this.code) && false) { 
	        lastName.setText("");
	        changeName.setText("");
	       
	        changePerName.setText("");
	        highDayName.setText("");
	        lowDayName.setText("");
        } else {
	        lastName.setText(ResManager.getText("TVB_Last"));
	        changeName.setText(ResManager.getText("TVB_Change"));
	        changePerName.setText(ResManager.getText("TVB_ChangePer"));
	        
	        if(this.isTV_Mode3) {
		        highDayName.setText(ResManager.getText("TVB_52Hight"));
		        lowDayName.setText(ResManager.getText("TVB_52Low"));
	        } else {
		        highDayName.setText(ResManager.getText("TVB_Hight"));
		        lowDayName.setText(ResManager.getText("TVB_Low"));	        	
	        }
        }
    }

    @Override
    public void setColor() {
        super.setColor();
        this.setBackground(ResManager.getColor("TVB_TableRowColor"));
        detailPanel.setBackground(ResManager.getColor("TVB_TableRowColor"));
        Color headerfgColor = ResManager.getColor("TVB_HeaderFgColor");
        this.lastName.setForeground(headerfgColor);
        this.changeName.setForeground(headerfgColor);
        this.changePerName.setForeground(headerfgColor);
        this.highDayName.setForeground(headerfgColor);
        this.lowDayName.setForeground(headerfgColor);
        this.highDayValue.setForeground(headerfgColor);
        this.lowDayValue.setForeground(headerfgColor);
        setHeaderColor(this.namePanel, this.code);
        
        if (StaticDataController.isAShareCode(super.code)) {
            headerLabel.setForeground(Color.RED);
        } else {
            headerLabel.setForeground(Color.BLUE);
        }
    }

    public void setFont() {
        super.setFont();
        Font chiFont = ResManager.getFont("Dual.TVBTableHeaderFont");
        Font numFont = ResManager.getFont("Dual.TVBTableNumFont");
        this.lastName.setBaseFont(chiFont);
        this.changeName.setBaseFont(chiFont);
        this.changePerName.setBaseFont(chiFont);
        this.highDayName.setBaseFont(chiFont);
        this.lowDayName.setBaseFont(chiFont);
        this.highDayValue.setBaseFont(numFont);
        this.lowDayValue.setBaseFont(numFont);
        this.headerLabel.setBaseFont(new Font("", Font.PLAIN, 25));

        nominalLabel.setBaseFont(numFont);
        nameLabel.setBaseFont(chiFont);
        this.changeLabel.setBaseFont(numFont);
        this.changePerLabel.setBaseFont(numFont);

        this.codeLabel.setCodeTypeFont(chiFont);
        this.codeLabel.setTextFont(numFont);
    }

    @Override
    public void changeSecCode(String newCode) {
        super.changeSecCode(newCode);
        setHeaderColor(this.namePanel, this.code);
    }
    
    protected void setHeaderColor(JPanel headerPanel, String code) {
    
        if (StaticDataController.isAShareCode(code)) {
            headerPanel.setBackground(SHHeaderBgColor);
        } else {
            headerPanel.setBackground(HKHeaderBgColor);
        }
    
    }    
}
