package com.etnet.ui.miq.medfutures.dualquote;

import info.clearthought.layout.TableLayout;

import java.awt.Cursor;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseEvent;

import javax.swing.JLabel;

import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.miq.medfutures.futuresquotation.MedFutureTopPanel;
import com.etnet.ui.miq.medfutures.futuresquotation.MedSingleFuturePanel;
import com.etnet.ui.mutiquote.temp.FutureScreenBuilder;
import com.etnet.ui.translog.Util;
import com.etnet.ui.util.FutureUtilities;

public class MedFutureTopPanel4DQ extends MedFutureTopPanel {

    private static final long serialVersionUID = 1L;
    private double width;
    private double height;
    private TableLayout tableLayout;

    public MedFutureTopPanel4DQ(MedSingleFuturePanel outterPanel) {
        super(outterPanel);
    }

    @Override
    public void createGUI() {
        initLayout();
        indexComboBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    int index = indexComboBox.getSelectedIndex();
                    code = indexAndStockCodeList.get(index);
                    FutureScreenBuilder.updateMutiFutMap(posViewTarget, (code + 1));

                    comboxindex = index;
                    if (isUserAction) {
                        outterPanel.changeCode();
                        setLinkIcon();
                    }
                    
                }
            }
        });

        this.future_linkage.addMouseListener(new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                FutureUtilities.linktoChart(code);
            }

            public void mouseEntered(MouseEvent e) {
                Object source = e.getSource();
                JLabel lb = (JLabel) source;
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        });

        this.setBorder(Util.createTitleBarBorder());
        indexComboBox.setMaximumRowCount(8);
    }
    
    @Override
    protected void initLayout() {
        height = MedSingleFuturePanel4DQ.height;
        width = 300d;
        double[][] size = {
                { 2 / width, 120 / width, TableLayout.FILL, 20 / width, 10 / width, 50 / width, 10 / width },
                { 1 / height, TableLayout.FILL, 1 / height } };
        tableLayout = new TableLayout(size);
        this.setLayout(tableLayout);
        this.add(tipLabel, "3,1");
        this.add(indexComboBox, "1,1");
        this.add(future_linkage, "5,1");
    }
    
    @Override
    protected void changeLayout() {
        if(!future_linkage.isVisible()){
            tableLayout.setColumn(4, 0);
            tableLayout.setColumn(5, 0);
        }else{
            tableLayout.setColumn(4, 10 / width);
            tableLayout.setColumn(5, 50 / width);
        }
    }
    
}
