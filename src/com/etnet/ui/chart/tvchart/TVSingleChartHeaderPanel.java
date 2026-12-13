package com.etnet.ui.chart.tvchart;

import java.awt.Color;
import java.awt.Font;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import com.etnet.client.Parameters;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.struct.QuoteStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.layout.TableLayout;
import com.etnet.ui.translog.Util;

public class TVSingleChartHeaderPanel extends TVBaseHeaderPanel {
    private static final long serialVersionUID = 1L;
    private JPanel codeNominalPanel;
    private JPanel detailPanel;
    private IQLabel lastName;
    private IQLabel changeName;
    private IQLabel changePerName;
    private IQLabel highDayName;
    private IQLabel highDayValue;
    private IQLabel lowDayName;
    private IQLabel lowDayValue;

    private JPanel namePanel;
    private TableLayout layout;
    private boolean isShowHighLow = true;
    private JPanel valuePanel;
    public TVSingleChartHeaderPanel(ITVHeader headerInterface) {
    	this(headerInterface, false);
    }
    
    public void requestTableData(String code, int codeType) {
    	super.requestTableData(code, codeType);
    	this.setText();
    }
    
    public TVSingleChartHeaderPanel(ITVHeader headerInterface, boolean isTV_Mode3) {
        super(headerInterface);
        
        this.isTV_Mode3 = isTV_Mode3;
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
        codeNominalPanel = createNominalNamePanel();
        detailPanel = createDetailPanel();
        TableLayout mainLayout = new TableLayout(new double[][] { { 0.2, TableLayout.FILL }, { TableLayout.FILL } });
        this.setLayout(mainLayout);
        this.add(codeNominalPanel, "0,0");
        this.add(detailPanel, "1,0");

    }



    private JPanel createDetailPanel() {
        lastName = new IQLabel();
        changeName = new IQLabel();
        changePerName = new IQLabel();
        highDayName = new IQLabel();
        lowDayName = new IQLabel();
        highDayValue = new IQLabel();
        lowDayValue = new IQLabel();
		if(!isTV_Mode3) {
	        nominalLabel.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.LIGHT_GRAY));
	        changeLabel.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.LIGHT_GRAY));
	        changePerLabel.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.LIGHT_GRAY));
	        highDayValue.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.LIGHT_GRAY));
	        lowDayValue.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.LIGHT_GRAY));
		} else {
        nominalLabel.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.BLACK));
        changeLabel.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.BLACK));
        changePerLabel.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.BLACK));
        highDayValue.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.BLACK));
        lowDayValue.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.BLACK));

        lastName.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.BLACK));		
        changeName.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.BLACK));	
        changePerName.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.BLACK));	
        highDayName.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.BLACK));	
        lowDayName.setBorder(BorderFactory.createMatteBorder(0, 1, 1, 0, Color.BLACK));	


		}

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
        layout = new TableLayout(new double[][] { { 0.20, 0.18, 0.20, 0.21, TableLayout.FILL }, { TableLayout.FILL } });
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
        if (isShowHighLow) {
            layout.setColumn(0, 0.2);
            layout.setColumn(1, 0.18);
            layout.setColumn(2, 0.20);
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
        // isShowHighLow = !isShowHighLow;
        this.setlayoutForHighLow(!isShowHighLow);
    }

    private JPanel createNominalNamePanel() {
        changeLayoutPanel
                .setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 0.5, TableLayout.FILL } }));
        changeLayoutPanel.add(codeLabel, "0,0");
        changeLayoutPanel.add(nameLabel, "0,1");
		if(isTV_Mode3) {
		        // nameLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
	        changeLayoutPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.BLACK));
		} else {
        	nameLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
		}
        JPanel panel = new JPanel();
        panel.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 0.5, TableLayout.FILL } }));
        panel.add(changeLayoutPanel, "0,0,0,1");
        return panel;
    }

    @Override
    public void update(QuoteStruct quoteStruct) {
    	if(DataLoadScreen.isFOREX(quoteStruct.getCode())) {
    		 Map<String, Object> fieldValueMap = quoteStruct.getFieldValueMap();
    		 if(fieldValueMap.get(StaticConst.DAILY_LAST2_FID) != null) {
    			 super.update(quoteStruct);
    			 return;
    		 }
    		 
    		 //System.err.println("-- quoteStruct.getCode()=" + quoteStruct.getCode());
    		 // return;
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
            setHeaderColor(this.namePanel, this.code);
        }
    }

    @Override
    public void clearData() {
        super.clearData();
        this.highDayValue.setText("");
        this.lowDayValue.setText("");
    }

    @Override
    public void setText() {
        super.setText();
        // System.err.println("---this.code=" + this.code);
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
		if(this.isTV_Mode3) {
			setColor_TV3();
		} else {
	        super.setColor();
	        this.setBackground(ResManager.getColor("TVB_TableRowColor"));
	        codeNominalPanel.setBackground(ResManager.getColor("TVB_TableRowColor"));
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
		}
		
    }

  public void setColor_TV3() {
        super.setColor();
        this.setOpaque(true);
        changeLayoutPanel.setOpaque(false);
        codeNominalPanel.setOpaque(false);
        
        namePanel.setOpaque(true);
        valuePanel.setOpaque(false);
        
        detailPanel.setOpaque(false);
        super.nominalLabel.setOpaque(false);

    	//Color nameBg = new Color(23,107,126);
    //	this.SHHeaderBgColor = nameBg;
        
        this.setBackground(ResManager.getColor("TVB_HeadBackground", ResManager.DARK_COLOR_STYLE) );
        //this.setBackground(Color.RED);
        this.setBackground(new Color(64,64,64));
        
        //codeNominalPanel.setBackground(ResManager.getColor("TVB_TableRowColor"));
        
        //codeNominalPanel.setBackground(ResManager.getColor("TVB_HeadBackground"));
        
//        detailPanel.setBackground(new Color(64,64,64));
//        changeLayoutPanel.setBackground(new Color(64,64,64));
//        codeNominalPanel.setBackground(new Color(64,64,64));
        
        detailPanel.setBackground(ResManager.getColor("TVB_TableRowColor", ResManager.DARK_COLOR_STYLE));
        Color headerfgColor = ResManager.getColor("TVB_HeaderFgColor", ResManager.DARK_COLOR_STYLE);
        
        headerfgColor = ResManager.getColor("TVB_HeadForeground", ResManager.DARK_COLOR_STYLE);
        
        headerfgColor = Color.white;
        
        this.lastName.setForeground(headerfgColor);
        this.changeName.setForeground(headerfgColor);
        this.changePerName.setForeground(headerfgColor);
        this.highDayName.setForeground(headerfgColor);
        this.lowDayName.setForeground(headerfgColor);
        
        this.highDayValue.setForeground(headerfgColor);
        this.lowDayValue.setForeground(headerfgColor);
        
        
        setHeaderColor(this.namePanel, this.code);
        
        super.codeLabel.setForeground(headerfgColor);
        super.nameLabel.setForeground(headerfgColor);
        super.nominalLabel.setForeground(headerfgColor);
        
		Color borderColor = ResManager.getColor("TVB_HeadBorderColor", ResManager.DARK_COLOR_STYLE);
		changeLayoutPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor));
		
        Color TVB_NameBgColor = ResManager.getColor("TVB_NameBgColor", ResManager.DARK_COLOR_STYLE);
        
        Color nameBg = new Color(23,107,126);
        namePanel.setOpaque(true);
        namePanel.setBackground(nameBg);
        super.HKHeaderBgColor = nameBg;  //new Color(23,107,126);
        
//        this.lastName.setOpaque(true);
//        this.changeName.setOpaque(true);
//        this.changePerName.setOpaque(true);
//        this.highDayName.setOpaque(true);
//        this.lowDayName.setOpaque(true);
//        
//        this.lastName.setBackground(nameBg);
//        this.changeName.setBackground(nameBg);
//        this.changePerName.setBackground(nameBg);
//        this.highDayName.setBackground(nameBg);
//        this.lowDayName.setBackground(nameBg);
        
        //namePanel.setBackground(TVB_NameBgColor);
        //lastName.setOpaque(true);
        
        //lastName.setBackground(new Color(23,107,126));
        
        
        
//        valuePanel.add(nominalLabel, "0,0");
//        valuePanel.add(changeLabel, "1,0");
//        valuePanel.add(changePerLabel, "2,0");
//        valuePanel.add(highDayValue, "3,0");
//        valuePanel.add(lowDayValue, "4,0");
  }
  
    public void setFont() {
        super.setFont();
        Font chiFont = ResManager.getFont("TVBTableHeaderFont");
        Font numFont = ResManager.getFont("TVBTableNumFont");
        this.lastName.setBaseFont(chiFont);
        this.changeName.setBaseFont(chiFont);
        this.changePerName.setBaseFont(chiFont);
        this.highDayName.setBaseFont(chiFont);
        this.lowDayName.setBaseFont(chiFont);
        this.highDayValue.setBaseFont(numFont);
        this.lowDayValue.setBaseFont(numFont);
    }

    public void active(String newCode) {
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
    public void changeSecCode(String newCode) {
        super.changeSecCode(newCode);

        setText();
        if(this.isTV_Mode3) {
        	Color nameBg = new Color(23,107,126);
        	this.SHHeaderBgColor = nameBg;
        	setHeaderColor(this.namePanel, this.code);
        } else {
        	setHeaderColor(this.namePanel, this.code);
        }
    }

}
