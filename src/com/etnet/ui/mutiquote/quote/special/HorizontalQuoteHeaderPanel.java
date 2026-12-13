package com.etnet.ui.mutiquote.quote.special;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.inputable.bean.HisStack;
import com.etnet.ui.mutiquote.IQViewPortControlBar;
import com.etnet.ui.mutiquote.MutiQuoteScreen;
import com.etnet.ui.singlequote.HeaderPanel;
import com.etnet.ui.util.KeyIgnorDocument;

public class HorizontalQuoteHeaderPanel extends HeaderPanel {
	private IQViewPortControlBar controlBar;
    @Override
    protected void createGUI() {
        super.createGUI();
        final double BW = 890D;
        // double[][] size = { { 5, 60 / BW, 10, 350 / BW, 5, TableLayoutConstants.FILL, (180 + 44) / BW, 5, (144 - 44)
        // / BW }, { 5 / 40D, TableLayoutConstants.FILL, 8 / 40D } };
        double[][] size = {
                { 5, 68 / BW, 10, 380 / BW, 5, TableLayoutConstants.FILL, (180 + 44) / BW, 5,
                        MutiQuoteScreen.getControllBarWidth() }, { 5 / 40D, TableLayoutConstants.FILL, 8 / 40D } };
        final TableLayout tableLayout = new TableLayout(size);
        this.removeAll();
        this.setLayout(tableLayout);
        this.add(textCombobox, "1, 1");
        this.add(secChiEngNameLabel, "3, 1");
        this.add(infoPanel, "5, 1");
        this.add(industryInfoPanel, "6, 1");
        this.add(warCBBCEventInfoPanel, "6,1");
        // if(controlBar != null)
        // {
        // this.add(controlBar, "8, 1");
        // }

        if (controlBar != null) {
            //controlBar.setBackground(Color.RED);
            this.add(controlBar, "8, 1"); // old is 4
        } else {
        	//tableLayout.setColumn(8, MutiQuoteScreen.CONTROLL_BAR_WIDTH_BASE * TableLayout.ratio);
        	 this.add(MutiQuoteScreen.dummyControlBar, "8, 1"); // old is 4
        	// MutiQuoteScreen.dummyControlBar.setVisible(true);
        }
        
        
//        this.addComponentListener(new java.awt.event.ComponentAdapter() {
//            public void componentResized(java.awt.event.ComponentEvent evt) {
//            	   if (HorizontalQuoteHeaderPanel.this.controlBar == null) {
//            		   tableLayout.setColumn(8, MutiQuoteScreen.CONTROLL_BAR_WIDTH_BASE * TableLayout.ratio);            		   
//            	   }
//            }
//        });

        
        this.getTextField().setDocument(new KeyIgnorDocument(ResManager.getIgnorKeys(IQClient.MUTI_QUOTE_ID)));
        Document doc = textField.getDocument();
        doc.addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
            }

            public void insertUpdate(DocumentEvent e) {
                if (!"".equals(textField.getText()) && textField.getText() != null) {
                    if (isNum(textField.getText()))
                        return;
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                }
            }

            public void removeUpdate(DocumentEvent e) {
                if (!"".equals(textField.getText()) && textField.getText() != null) {
                    if (isNum(textField.getText()))
                        return;
                    cdSearchJPanel.query(textField.getText().toUpperCase(), screen.getCode());
                }
            }
        });
    }

    

    public HorizontalQuoteHeaderPanel(Screen screen, IQViewPortControlBar controlBar) {
        this.screen = screen;
        this.controlBar = controlBar;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    public void setFont() {
        super.setFont();
    }

    public HisStack getHisStock() {
        return hisStack;
    }
}
