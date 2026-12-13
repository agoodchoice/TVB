package com.etnet.ui.ashare.singlequote.panel;

import static com.etnet.client.IQClient.CHART_ID;
import static com.etnet.client.IQClient.NEWS_ID;
import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Component;
import java.awt.LayoutManager;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Map;

import com.etnet.client.IQClient;
import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.staticdata.DataLoadScreen;
import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.HandCursorMouseListener;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.ImagePanel;
import com.etnet.ui.singlequote.HeaderPanel;

public class SHHKHeaderPanel extends HeaderPanel {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private boolean isInit;
    //private double linkButtonWidth = 103d;
    private double linkButtonWidth = 99d;   //now same as HK stock's short cut button size

    public SHHKHeaderPanel() {
        super();
    }

    public SHHKHeaderPanel(Screen screen, boolean isTransaction) {
        super(screen, isTransaction);
        initHeaderButtonAction();
        //rebuildLinkBtnPanel(-1);  // hide by stephen
        rebuildLinkBtnPanel(DataLoadScreen.SEC_TYPE_STOCK);
    }

    protected void initIndustryNameMouseAction() {
        industryName.addMouseListener(new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!isEmpty(e)) {
                    Map map = IQController.putCode(IQClient.SH_ASHARES_SECTORE_ID, secCode);
                    if (StaticDataController.isSHShareCode(secCode)) {
                        map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_SH_SHARE_SECTOR_INDUSTRY);
                    } else if (StaticDataController.isSZShareCode(secCode)) {
                        map.put(StaticConst.SCREENPARAM_OPTION, StaticConst.SCREENOPTION_SZ_SHARE_SECTOR_INDUSTRY);
                    }
                    IQController.getInstance().userPressedMenuitem(IQClient.SH_ASHARES_SECTORE_ID, map);
                }
            }
        });
    }

    private void initHeaderButtonAction() {
        MouseAdapter mouse = new HandCursorMouseListener() {
            public void mouseClicked(MouseEvent e) {
                ImagePanel clickedButton = (ImagePanel) e.getSource();
                if (clickedButton == transBtn) {
                    IQController.getInstance().userPressedMenuitem(
                                                                   IQClient.SH_ASHARES_TRANS_ID,
                                                                   IQController.putCode(IQClient.SH_ASHARES_TRANS_ID,
                                                                                        secCode));
                } else if (clickedButton == compBtn) {
                    IQController.getInstance().userPressedMenuitem(
                                                                   IQClient.SH_ASHARES_COMP_INFO_ID,
                                                                   IQController
                                                                           .putCode(IQClient.SH_ASHARES_COMP_INFO_ID,
                                                                                    secCode));
                } else if (clickedButton == chartBtn) {
                    IQController.getInstance().userPressedMenuitem(CHART_ID, IQController.putCode(CHART_ID, secCode));
                } else if (clickedButton == newsBtn) {
                    IQController.getInstance().userPressedMenuitem(NEWS_ID, IQController.putCode(NEWS_ID, secCode));
                }
            }
        };
        addActionForLinkButton(mouse);
    }

//    public void rebuildLinkBtnPanel(int secType) {
//        if (isInit) {
//            return;
//        }
//        isInit = true;
//        this.createDynamicLinkButton(secType);
//        linkBtnPanel.removeAll();
//        if ((linkBtnList != null) && (linkBtnList.size() > 0)) {
//            int size = linkBtnList.size();
//            double[] colSize = new double[size * 2];
//            for (int i = 0; i < colSize.length; i++) {
//                if (i % 2 == 0) {
//                    colSize[i] = 24 / linkButtonWidth;
//                } else {
//                    colSize[i] = 1;
//                }
//            }
//            double new_size[][] = { colSize, { 2, TableLayoutConstants.FILL, 2 } };
//            linkBtnPanel.setLayout(new TableLayout(new_size));
//            
//            for (int i = 0; i < size; i++) {
//                Component comp = (Component) (linkBtnList.get(i));
//                //linkBtnPanel.add(comp, (n - (size * 2) + (i * 2)) + ", 1");
//                linkBtnPanel.add(comp, i * 2 + ", 1");
//            }
//        }
//        linkBtnPanel.revalidate();
//        linkBtnPanel.repaint();
//    }

//    protected ArrayList<ImagePanel> createDynamicLinkButton(int secType) {
//        linkBtnList.clear();
//        linkBtnList.add(transBtn);
//        linkBtnList.add(compBtn);
//        linkBtnList.add(chartBtn);
//        linkBtnList.add(newsBtn);
//        return linkBtnList;
//    }
}
