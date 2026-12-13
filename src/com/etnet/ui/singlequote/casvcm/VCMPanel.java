package com.etnet.ui.singlequote.casvcm;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.UnResizableTableLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.JTableHeader;


import com.etnet.storage.struct.fieldstruct.VcmTriggePeriodStruct;
import com.etnet.storage.struct.fieldstruct.VcmTriggeStruct;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.RefreshableObj;
import com.etnet.ui.comm.Screen;

import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;
import com.etnet.ui.componets.Refreshable;
import com.etnet.ui.componets.ResizeTable;
import com.etnet.ui.singlequote.SingleQuoteScreen;
import com.etnet.ui.translog.Util;

public class VCMPanel extends IQPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    protected IQLabel headerTitleLabel;
    protected JPanel headerPanel;
    private RefreshableObj refreshObj;

    private JPanel replacePanel;
    
    protected IQTable vcmTable = new IQTable();
    //private VcmDataAccess dataAccess = new VcmDataAccess();
    // protected VcmTriggeStruct queue = null;
    protected List<VcmTriggePeriodStruct> vcmList = null;
    private VCM_TableModel tableModel;
    private VCM_TableRowRenderer renderer;
    private VCM_TableHeadRenderer headRenderer;
    private JTableHeader th;
    protected IQScrollPane scrollPane = new IQScrollPane();
    double autoResizeRatio = 1; //IQController.monitorRatio;
    
    public VCMPanel(Screen screen) {
        this.screen = screen;
        initComponents();
        this.mappingFieldToComponent();
        this.createGUI();
    }

    private void initComponents() {
        headerTitleLabel = new IQLabel();
        headerTitleLabel.setHorizontalTextPosition(IQLabel.LEFT);
        headerPanel = new JPanel();
        
//        amComponents = new ComponentInitializer();
//        pmComponents = new ComponentInitializer();

        refreshObj = new RefreshableObj() {
            @Override
            public void refresh(String fieldID, Object value) {
                if (value != null && value instanceof VcmTriggeStruct) {
                    VcmTriggeStruct struct = (VcmTriggeStruct) value;
                    
                    vcmList = struct.getRecords();
                    tableModel.setDataAccess(vcmList);
                    renderer.setDataAccess(vcmList);

                    tableModel.fireTableDataChanged();
//                    VcmTriggePeriodStruct moringStruct = struct.getMoringIndicator();
//                    VcmTriggePeriodStruct afternoonStruct = struct.getAfternoonIndicator();
//                    amComponents.refreshValue(moringStruct);
//                    pmComponents.refreshValue(afternoonStruct);
                }
            }
        };
    }

    protected void createGUI() {
    	boolean isMiq = false;
    	
        if(this.screen instanceof SingleQuoteScreen) {
        	isMiq = false;
        }else {
        	isMiq = true;
        }
        
    	tableModel = new VCM_TableModel(isMiq);
        renderer = new VCM_TableRowRenderer(isMiq);
        // headRenderer = new VcmHeaderTableRenderer();
        headRenderer = new com.etnet.ui.singlequote.casvcm.VCM_TableHeadRenderer(isMiq);

        // double[][] size = { { UnResizableTableLayout.FILL }, { UnResizableTableLayout.FILL } };
        // this.setLayout(new UnResizableTableLayout(size));
        renderer.setDataAccess(this.vcmList);
        tableModel.setDataAccess(this.vcmList);
        // headRenderer.setDataAccess(dataAccess);
        
        scrollPane.getViewport().add(vcmTable);
        vcmTable.setModel(tableModel);
        //        sortTable.setRowHeight(22);
        
        vcmTable.setDefaultRenderer(Object.class, renderer);
        vcmTable.setRowSelectionAllowed(false);
        vcmTable.setShowGrid(false);
        vcmTable.setIntercellSpacing(new Dimension(0, 0));

        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, new JLabel());
        // vcmTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        
        th = vcmTable.getTableHeader();
        th.setResizingAllowed(false);
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(headRenderer);
        
        setTableColumnWidth();
        //this.add(scrollPane, "0,0");
        
//        this.add(amPanel, "0,1");
//        this.add(pmPanel, "0,2");
        
        
        JPanel headerPanel = createHeader();
        this.setLayout(new TableLayout(new double[][] { { TableLayout.FILL }, { 0.1, TableLayout.FILL } }));
        this.add(headerPanel, "0,0");
        this.add(scrollPane, "0,1");
        
        this.setColor();
        this.setText();
        this.setFont();
    }

    protected void setTableColumnWidth() {

    	vcmTable.setRatio(TableLayout.ratio);
    	
    	vcmTable.setBaseRowHeight(19);
    	
    	vcmTable.setBaseHeaderHeight(22);
    	vcmTable.setShowGrid(false);
    	vcmTable.setIntercellSpacing(new Dimension(0, 0));
    	vcmTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
    	vcmTable.setRowSelectionAllowed(false);
    	


    	Util.setColumnWidth(vcmTable, new int[] {152, 81, 172});

    }
    
    public void doLayout(JPanel replacePanel) {
    // 	if(true) return;
    	
        if (replacePanel != null) {
        	
//        	this.remove(scrollPane);
//            this.add(replacePanel, "0,1");
//            this.replacePanel = replacePanel;
            this.removeAll();
            this.add(headerPanel, "0,0");
            this.add(replacePanel, "0,1");
            
        } else {
        	

            
            this.removeAll();
            this.add(headerPanel, "0,0");
            this.add(scrollPane, "0,1"); 
        }
        	
        this.revalidate();
        this.repaint();
    }

    protected JPanel createHeader() {
        headerPanel.setLayout(new TableLayout(new double[][] { { 3, TableLayout.FILL }, { TableLayout.FILL } }));
        headerPanel.add(headerTitleLabel, "1,0");
        return headerPanel;
    }

    @Override
    public void mappingFieldToComponent() {
        if (fieldToComponentMap == null) {
            fieldToComponentMap = new HashMap<String, Refreshable>();
        }
        fieldToComponentMap.put(ResManager.getFieldID("D_VcmTrigger"), this.refreshObj);
        fieldVector.addAll(fieldToComponentMap.keySet());
    }

    protected JPanel createAMOrPMPanel(ComponentInitializer components) {
        int gap = 3;
        components.titelPanel.setLayout(new TableLayout(new double[][] { { gap, TableLayout.FILL },
                { TableLayout.FILL } }));
        components.titelPanel.add(components.titleLabel, "1,0");
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        double rowRatio = 1d / 6;
        panel.setLayout(new TableLayout(new double[][] { { gap, 0.3, 0.2, TableLayout.FILL, gap },
                { rowRatio, rowRatio, rowRatio, rowRatio, rowRatio, TableLayout.FILL } }));
        panel.add(components.titelPanel, "0,0,4,0");
        panel.add(components.beginTimeNameLabel, "1,1");
        panel.add(components.beginTimeValueLabel, "2,1");
        panel.add(components.endTimeNameLabel, "1,2");
        panel.add(components.endTimeValueLabel, "2,2");
        panel.add(components.referPriceNameLabel, "1,3");
        panel.add(components.referPriceValueLabel, "2,3");
        panel.add(components.priceUpperNameLabel, "1,4");
        panel.add(components.priceUpperValueLabel, "2,4");
        panel.add(components.priceLowerNameLabel, "1,5");
        panel.add(components.priceLowerValueLabel, "2,5");
        return panel;
    }

    @Override
    public void clearData() {

    	
    	if(this.vcmList != null) {
    		this.vcmList.clear();
    	}
    	

    	this.tableModel.fireTableDataChanged();
    	
    }

    public void regFieldsToScreen(boolean bSubmit, Screen screen) {
        screen.regFields(this.screen.getCode(), this.getFieldIDs(), this, bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        screen.unRegFields(this.screen.getCode(), this.getFieldIDs(), this, bSubmit);
        
    }

    public void active() {
        regFieldsToScreen(true, this.screen);
        setText();
    }

    public void inactive() {
	    this.clearData();
        unRegFieldsToScreen(true);
    }

    public void reconnect() {
        this.inactive();
        this.active();
    }

    public void setFont() {
        Font nameFont = ResManager.getFont("FieldNameFont");
        Font valueFont = ResManager.getFont("FieldValueFont");
        setFont(ResManager.getFont("TitleBarSmallFont"), nameFont, valueFont);
    }

    protected void setFont(Font titleFont, Font nameFont, Font valueFont) {
//        this.amComponents.setFont(nameFont, valueFont, titleFont);
//        this.pmComponents.setFont(nameFont, valueFont, titleFont);
        this.headerTitleLabel.setBaseFont(titleFont);
    }

    public void setColor() {
        Color nameFgColor = ResManager.getColor("ColNameColor");
        Color valueFgColor = ResManager.getColor("ColNameColor");
        Color titleFgColor = ResManager.getColor("TitleTextColor");
        Color titleBgColor = ResManager.getColor("FururesScreen.Header_BG");
//        this.amComponents.setColor(nameFgColor, valueFgColor, nameFgColor, titleBgColor);
//        this.pmComponents.setColor(nameFgColor, valueFgColor, nameFgColor, titleBgColor);
        this.headerTitleLabel.setForeground(titleFgColor);
        
        headerTitleLabel.setIcon(ResManager.getIcon("FutureIconTip"));
        
        this.headerPanel.setBackground(ResManager.getColor("TitleBarBGColor"));
//        pmComponents.titelPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ResManager
//                .getColor("CASVCMTabSplitLineColor")));
        
        
        this.setNameLabeBackground(ResManager.getColor("CaptionBGColor"));
        
        
        
        Color bg = ResManager.getColor("BackgroundColour");
        this.setBackground(bg);
        
        this.setTableColor();
        
       
        
    }
    
    public void setTableColor(){
        Color bg = ResManager.getColor("BackgroundColour");
        this.setBackground(bg);
        
        renderer.setColor();
        headRenderer.setColor();
        
        scrollPane.getViewport().setBackground(bg);
        vcmTable.getTableHeader().setBackground(ResManager.getColor("BackgroundColour"));
    	this.setOpaque(true);
        this.setBackground(bg);
        
        this.vcmTable.setOpaque(true);
        this.vcmTable.setBackground(bg);
        
        scrollPane.setOpaque(true);
        scrollPane.getViewport().setOpaque(true);
        
        scrollPane.setBackground(bg);
        scrollPane.getViewport().setBackground(bg);
        tableModel.fireTableStructureChanged();
        tableModel.fireTableRowsUpdated(-1, -1);
    }
    
    public void setNameLabeBackground(Color color) {
//        this.amComponents.setNameLabeBackground(color);
//        this.pmComponents.setNameLabeBackground(color);
    }

    public void setText() {
//        this.amComponents.setText();
//        this.pmComponents.setText();
        this.headerTitleLabel.setText(ResManager.getText("SingleQuoteScreen.VCMTitleText"));
        this.headerTitleLabel.setToolTipText(ResManager.getText("QuoteVCMToolTips"));
        
        tableModel.setText();
        this.setTableColumnWidth();
        tableModel.fireTableDataChanged();
        tableModel.fireTableRowsUpdated(-1, -1);
        
        renderer.setFont();
        headRenderer.setFont();
        setTableColumnWidth();
//        this.amComponents.titleLabel.setText(" " + ResManager.getText("SingleQuoteScreen.VCMAMText"));
//        this.pmComponents.titleLabel.setText(" " + ResManager.getText("SingleQuoteScreen.VCMPMText"));
    }

    protected class ComponentInitializer {

        public IQLabel titleLabel;
        public IQLabel beginTimeNameLabel;
        public IQLabel beginTimeValueLabel;
        public IQLabel endTimeNameLabel;
        public IQLabel endTimeValueLabel;
        public IQLabel referPriceNameLabel;
        public IQLabel referPriceValueLabel;
        public IQLabel priceUpperNameLabel;
        public IQLabel priceUpperValueLabel;
        public IQLabel priceLowerNameLabel;
        public IQLabel priceLowerValueLabel;
        public JPanel titelPanel;

        public ComponentInitializer() {
            init();
        }

        public void refreshValue(VcmTriggePeriodStruct struct) {
            this.beginTimeValueLabel.setText(struct.getStartTime());
            this.endTimeValueLabel.setText(struct.getEndTime());
            this.referPriceValueLabel.setText(struct.getRefPrice());
            this.priceUpperValueLabel.setText(struct.getUpperPrice());
            this.priceLowerValueLabel.setText(struct.getLowPrice());
        }

        private void init() {
            titelPanel = new JPanel();
            titleLabel = new IQLabel();
            beginTimeNameLabel = new IQLabel();
            beginTimeValueLabel = new IQLabel();
            endTimeNameLabel = new IQLabel();
            endTimeValueLabel = new IQLabel();
            referPriceNameLabel = new IQLabel();
            referPriceValueLabel = new IQLabel();
            priceUpperNameLabel = new IQLabel();
            priceUpperValueLabel = new IQLabel();
            priceLowerNameLabel = new IQLabel();
            priceLowerValueLabel = new IQLabel();

            this.beginTimeValueLabel.setHorizontalAlignment(IQLabel.RIGHT);
            this.endTimeValueLabel.setHorizontalAlignment(IQLabel.RIGHT);
            this.referPriceValueLabel.setHorizontalAlignment(IQLabel.RIGHT);
            this.priceUpperValueLabel.setHorizontalAlignment(IQLabel.RIGHT);
            this.priceLowerValueLabel.setHorizontalAlignment(IQLabel.RIGHT);
        }

        public void setNameLabeBackground(Color color) {
            this.beginTimeNameLabel.setOpaque(true);
            this.endTimeNameLabel.setOpaque(true);
            this.referPriceNameLabel.setOpaque(true);
            this.priceUpperNameLabel.setOpaque(true);
            this.priceLowerNameLabel.setOpaque(true);
            this.beginTimeNameLabel.setBackground(color);
            this.endTimeNameLabel.setBackground(color);
            this.referPriceNameLabel.setBackground(color);
            this.priceUpperNameLabel.setBackground(color);
            this.priceLowerNameLabel.setBackground(color);
        }

        public void clearValue() {
            this.beginTimeValueLabel.setText("");
            this.endTimeValueLabel.setText("");
            this.referPriceValueLabel.setText("");
            this.priceUpperValueLabel.setText("");
            this.priceLowerValueLabel.setText("");
        }

        public void setText() {
            this.beginTimeNameLabel.setText(ResManager.getText("SingleQuoteScreen.VCMBeginTime"));
            this.endTimeNameLabel.setText(ResManager.getText("SingleQuoteScreen.VCMEndTime"));
            this.referPriceNameLabel.setText(ResManager.getText("SingleQuoteScreen.VCMReferingPrice"));
            this.priceUpperNameLabel.setText(ResManager.getText("SingleQuoteScreen.VCMPriceUpper"));
            this.priceLowerNameLabel.setText(ResManager.getText("SingleQuoteScreen.VCMPriceLower"));
        }

        public void setTextMiq() {
            this.beginTimeNameLabel.setText(ResManager.getText("SingleQuoteScreen.VCMBeginTime"));
            this.endTimeNameLabel.setText(ResManager.getText("SingleQuoteScreen.VCMEndTime"));
            this.referPriceNameLabel.setText(ResManager.getText("MedSingleQuoteScreen.CASVCMReferPrice"));
            this.priceUpperNameLabel.setText(ResManager.getText("MedSingleQuoteScreen.CASVCMUpperLimit"));
            this.priceLowerNameLabel.setText(ResManager.getText("MedSingleQuoteScreen.CASVCMLowerLimit"));
        }

        public void setColor(Color nameFgColor, Color valueFgColor, Color titleFgColor, Color titleBgColor) {
            this.titleLabel.setForeground(titleFgColor);
            this.titelPanel.setBackground(titleBgColor);

            this.beginTimeNameLabel.setForeground(nameFgColor);
            this.endTimeNameLabel.setForeground(nameFgColor);
            this.referPriceNameLabel.setForeground(nameFgColor);
            this.priceUpperNameLabel.setForeground(nameFgColor);
            this.priceLowerNameLabel.setForeground(nameFgColor);

            this.beginTimeValueLabel.setForeground(valueFgColor);
            this.endTimeValueLabel.setForeground(valueFgColor);
            this.referPriceValueLabel.setForeground(valueFgColor);
            this.priceUpperValueLabel.setForeground(valueFgColor);
            this.priceLowerValueLabel.setForeground(valueFgColor);
        }

        public void setFont(Font nameFont, Font valueFont, Font titleFont) {
            this.titleLabel.setBaseFont(titleFont);

            this.beginTimeNameLabel.setBaseFont(nameFont);
            this.endTimeNameLabel.setBaseFont(nameFont);
            this.referPriceNameLabel.setBaseFont(nameFont);
            this.priceUpperNameLabel.setBaseFont(nameFont);
            this.priceLowerNameLabel.setBaseFont(nameFont);

            this.beginTimeValueLabel.setBaseFont(valueFont);
            this.endTimeValueLabel.setBaseFont(valueFont);
            this.referPriceValueLabel.setBaseFont(valueFont);
            this.priceUpperValueLabel.setBaseFont(valueFont);
            this.priceLowerValueLabel.setBaseFont(valueFont);
        }
    }

}
