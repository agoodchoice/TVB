package com.etnet.ui.miq.dualquote;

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
import com.etnet.ui.componets.IQScrollContentPanel;
import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.miq.medfutures.futuresquotation.MedFutureTablePanel;
import com.etnet.ui.miq.medsinglequote.MedRelatedNewsPanel;
import com.etnet.ui.miq.medsinglequote.MedRelatedSecPanel;
import com.etnet.ui.singlequote.DataReminderPanel;

public class RelatedNewsDataTabPanel_DQH extends TabPanel {
    private MedRelatedSecPanel relatedSecPanel;
    private DataReminderPanel dataReminderPanel;
    private MedRelatedNewsPanel relatedNewsPanel;
    private JPanel bottomPanel;
    private IQScrollPane scrollPane;
    
    public void changeHeight(double height) {

    	scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    	scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    	scrollPane.getVerticalScrollBar().setValue(0);   

    	double BW = 0D;
    	double BH = height;

    	this.bottomPanel.setPreferredSize(new Dimension((int)BW, (int)BH));
    	//scrollPane.setPreferredSize(new Dimension((int)BW, (int)BH));
    	
    	double width = 17/2;
    	scrollPane.getVerticalScrollBar().setPreferredSize(
    		      new Dimension((int)width, Integer.MAX_VALUE));

        double[][] layoutSize = new double[][] { { TableLayoutConstants.FILL },
            {  TableLayoutConstants.FILL } };	

	    bottomPanel.removeAll();
	    bottomPanel.setLayout(new TableLayout(layoutSize));
	    bottomPanel.add( this.dataReminderPanel, "0, 0");

        bottomPanel.invalidate();
        
        scrollPane.invalidate();
        scrollPane.revalidate();
        scrollPane.repaint();
    }
    
    public void regFieldsToScreen(boolean bSubmit) {
        relatedNewsPanel.regFieldsToScreen(bSubmit);
        dataReminderPanel.regFieldsToScreen(bSubmit);
    }

    public void unRegFieldsToScreen(boolean bSubmit) {
        relatedNewsPanel.unRegFieldsToScreen(bSubmit);
        dataReminderPanel.unRegFieldsToScreen(bSubmit);
    }

    public RelatedNewsDataTabPanel_DQH(Screen screen) {
        super(screen);
    }

    protected void createGUI() {
        relatedSecPanel = new MedRelatedSecPanel(screen);
        
        dataReminderPanel = new DataReminderPanel(screen);
        dataReminderPanel.setParentPanel(this);
        
        relatedNewsPanel = new MedRelatedNewsPanel(screen);
//		        bottomPanel = new IQScrollContentPanel();
        
        bottomPanel = new IQPanel() {
            @Override
            public void mappingFieldToComponent() {
            	
            }
            
            @Override
            public void clearData() {
                // TODO Auto-generated method stub

            }
            
            public double w = 235 -10;
            public double h = 35 - 10;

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
        
        
        final double BH = 135;
        double[][] layoutSize = new double[][] { { TableLayout.FILL },
                { 16 / BH, 1, 35 / BH, TableLayout.FILL, 16 / BH } };
        this.setLayout(new TableLayout(layoutSize));
        this.add(relatedSecPanel, "0, 0");
        //this.add(dataReminderPanel, "0, 2");
        
        this.add(scrollPane, "0, 2");
        
        this.add(relatedNewsPanel, "0, 3");
        this.add(relatedNewsPanel.getFreeTextLabel(), "0, 4");
        
        this.changeHeight(30);
    }

    public MedRelatedSecPanel getRelatedSecPanel() {
        return relatedSecPanel;
    }

    public void active() {
        if (!isActive()) {
            regFieldsToScreen(true);
            relatedSecPanel.active();
            relatedNewsPanel.active();
            this.setActive(true);
        }
    }

    public void inactive() {
        if (isActive()) {
            unRegFieldsToScreen(true);
            relatedSecPanel.inactive();
            relatedNewsPanel.inactive();
            this.clearData();
            this.setActive(false);
        }
    }

    public void setActive(boolean isActive) {
        super.setActive(isActive);
        relatedSecPanel.setActive(isActive);
    }

    public void update(DataStruct obj) {
        if ((obj != null) && (obj instanceof NewsInfoList)) {
            relatedNewsPanel.update(obj);
        }
    }

    public void changeSecCode() {
    	
        double height = 30;
        changeHeight(height);

        
    	dataReminderPanel.clearData();
        relatedSecPanel.changeSecCode(screen.getCode());
        relatedNewsPanel.changeSecCode(screen.getCode());
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("GridLineColor"));
        relatedSecPanel.setColor();
        dataReminderPanel.setColor();
        relatedNewsPanel.setColor();
        
        dataReminderPanel.setBackground(ResManager.getColor("GridLineColor"));
        this.scrollPane.getViewport().setBackground(ResManager.getColor("GridLineColor"));

    }

    public void setFont() {
        relatedSecPanel.setFont();
        dataReminderPanel.setFont();
        relatedNewsPanel.setFont();
    }

    public void setText() {
        relatedSecPanel.setText();
        dataReminderPanel.setText();
        relatedNewsPanel.setText();
    }
}
