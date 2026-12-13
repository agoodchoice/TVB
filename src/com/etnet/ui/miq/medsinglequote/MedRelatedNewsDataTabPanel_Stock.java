package com.etnet.ui.miq.medsinglequote;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Dimension;

import javax.swing.JPanel;
import javax.swing.JScrollPane;

import com.etnet.storage.struct.DataStruct;
import com.etnet.storage.struct.newsstruct.NewsInfoList;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.comm.TabPanel;
import com.etnet.ui.componets.IQBrokerQueue;
import com.etnet.ui.componets.IQScrollContentPanel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.singlequote.BrokerQueuePanel;
import com.etnet.ui.singlequote.DataReminderPanel;

public class MedRelatedNewsDataTabPanel_Stock extends TabPanel {
    private BrokerQueuePanel brokerCodePanel;
    private DataReminderPanel dataReminderPanel;
    private MedAssitantDataPanel_Stk medAssitantDataPanel_Stk;
    private MedRelatedNewsPanel relatedNewsPanel;
    private IQScrollPane scrollPane;
    private JPanel bottomPanel;

    public void regFieldsToScreen(boolean bSubmit) {
        brokerCodePanel.regFieldsToScreen(bSubmit);
        medAssitantDataPanel_Stk.regFieldsToScreen(bSubmit);
        dataReminderPanel.regFieldsToScreen(bSubmit);
        relatedNewsPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        brokerCodePanel.unRegFieldsToScreen(bSubmit);
        medAssitantDataPanel_Stk.unRegFieldsToScreen(bSubmit);
        dataReminderPanel.unRegFieldsToScreen(bSubmit);
        relatedNewsPanel.unRegFieldsToScreen(bSubmit);
    }

    public MedRelatedNewsDataTabPanel_Stock(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        brokerCodePanel = new BrokerQueuePanel(IQBrokerQueue.BROKER_CODE, screen);
        medAssitantDataPanel_Stk = new MedAssitantDataPanel_Stk(screen);
        dataReminderPanel = new DataReminderPanel(screen);
        dataReminderPanel.setParentPanel(this);
        relatedNewsPanel = new MedRelatedNewsPanel(screen);
        
        bottomPanel = new IQPanel() {
            @Override
            public void mappingFieldToComponent() {
            	
            }
            
            @Override
            public void clearData() {
                // TODO Auto-generated method stub

            }
            
            
            public double w = 235;
            public double h = 40;

            @Override
            public Dimension getPreferredSize() {
                return new Dimension((int) (w * TableLayout.miqXRatio), (int) (h * TableLayout.miqYRatio));
            }

            public void setPreferredSize(Dimension preferredSize) {
            	if(preferredSize.width != 0){
            		this.w = preferredSize.width;
            	}
            	
            	if(preferredSize.height != 0){
            		this.h = preferredSize.height;
            	}
            	
            }
            
            public void setPreferredSize(double w, double h) {
            	if(w != 0) {
            		this.w = w;
            	}
            	
            	if( h != 0) {
            		this.h = h;
            	}
            }

        };
        
        
        scrollPane = new IQScrollPane(bottomPanel);


        final double BH = 290;
        double[][] layoutSize = new double[][] { { TableLayout.FILL },
                { 155 / BH, 1, 40 / BH, 40 / BH, TableLayout.FILL } };
                
        this.setLayout(new TableLayout(layoutSize));
        this.add(brokerCodePanel, "0, 0");
        
        
       // this.add(scrollPane, "0, 2,0, 3");
        
//        this.add(medAssitantDataPanel_Stk, "0, 2");//
//        this.add(dataReminderPanel, "0, 3");
        
        this.add(scrollPane, "0, 2,0, 3");
        
        this.add(relatedNewsPanel, "0, 4");
        
//        System.err.println("---width =" +  this.getPreferredSize().getWidth());
//        System.err.println("---Height =" +  this.getPreferredSize().getHeight());
        
        double height = 27;
        changeHeight(height);
        
    }
    
    public void changeHeight(double height) {

    	//height = 40;
    	double aboveHeight = 40;
    	double BW = 265D ;  // I will calculate it carefully. //double width = 265D; confirmed.
    	double BH = height+ aboveHeight;
    	//BW = scrollPane.getPreferredSize().getWidth();

    	BW = 0;
    	this.bottomPanel.setPreferredSize(new Dimension((int)BW, (int)BH));

    	scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    	scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    	
    	scrollPane.getVerticalScrollBar().setValue(0);   
    	
    	double width = 17/2;
    	
    	scrollPane.getVerticalScrollBar().setPreferredSize(
    		      new Dimension((int)width, Integer.MAX_VALUE));
    	
        double[][] layoutSize = new double[][] { { TableLayoutConstants.FILL },
                { aboveHeight / BH, TableLayoutConstants.FILL } };	

        bottomPanel.removeAll();       
        bottomPanel.setLayout(new TableLayout(layoutSize));
        
        bottomPanel.add(this.medAssitantDataPanel_Stk, "0, 0");
        bottomPanel.add(this.dataReminderPanel, "0, 1");
		
        bottomPanel.invalidate();
        scrollPane.invalidate();
        scrollPane.revalidate();
        scrollPane.repaint();
    }
	
    public void active() {
        if (!isActive()) {
            regFieldsToScreen(true);
            relatedNewsPanel.active();
            medAssitantDataPanel_Stk.active();
            this.setActive(true);
        }
    }

    public void inactive() {
        if (isActive()) {
            unRegFieldsToScreen(true);
            relatedNewsPanel.inactive();
            this.clearData();
            this.setActive(false);
        }
    }

    public void update(DataStruct obj) {
        if ((obj != null) && (obj instanceof NewsInfoList)) {
            relatedNewsPanel.update(obj);
        }
    }

    public void changeSecCode() {
        double height = 27;
        changeHeight(height);
        this.dataReminderPanel.clearData();
        relatedNewsPanel.changeSecCode(screen.getCode());
        medAssitantDataPanel_Stk.clearData();
        medAssitantDataPanel_Stk.changeSecCode(screen.getCode());
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("GridLineColor"));
        brokerCodePanel.setColor();
        medAssitantDataPanel_Stk.setColor();
        dataReminderPanel.setColor();
        dataReminderPanel.setBackground(ResManager.getColor("GridLineColor"));
        this.scrollPane.getViewport().setBackground(ResManager.getColor("GridLineColor"));
        relatedNewsPanel.setColor();
    }

    public void setFont() {
        brokerCodePanel.setFont();
        medAssitantDataPanel_Stk.setFont();
        dataReminderPanel.setFont();
        relatedNewsPanel.setFont();
    }

    public void setText() {
        brokerCodePanel.setText();
        medAssitantDataPanel_Stk.setText();
        dataReminderPanel.setText();
        relatedNewsPanel.setText();
    }
}
