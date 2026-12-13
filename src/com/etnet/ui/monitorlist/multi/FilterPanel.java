package com.etnet.ui.monitorlist.multi;

import info.clearthought.layout.TableLayout;
import info.clearthought.layout.TableLayoutConstants;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.Icon;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.client.StaticConst;
import com.etnet.ui.ResManager;
import com.etnet.ui.componets.IQButton;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.mutiquote.IQViewPort;
import com.etnet.ui.mutiquote.MutiQuoteScreen;

public class FilterPanel extends JPanel {
    private JPanel filterPanel;
    private IQLabel displayAllBtn;
    private IQLabel displayStarBtn;
    private IQLabel currSelectedBtn = displayAllBtn;
    private IQLabel splitLabel;

    private static final int DISPLAY_ALL = 0;
    private static final int DISPLAY_STAR = 1;
    private int currDisplayType = DISPLAY_ALL;

    private Icon starOnIcon = ResManager.getIcon(StaticConst.ICON_STAR_ON);
    private Color normalFgColor;
    private Color highlightFgColor;
    private Font normalBtnFont;
    private Font highlightBtnFont;

    private int viewType = IQViewPort.QUARTER_VIEW_PORT;
    private boolean isDisplayStar = false;
    private boolean isWarrant = true;
    private ContentPanel contentPanel;
    private UnderlyingInfoPanel underlyingInfoPanel;
    private ViewLinkListener viewLinkListener = new ViewLinkListener();

    public FilterPanel(ContentPanel contentPanel, UnderlyingInfoPanel underlyingInfoPanel, boolean isWarrant,
            int viewType) {
        this.underlyingInfoPanel = underlyingInfoPanel;
        this.contentPanel = contentPanel;
        this.isWarrant = isWarrant;
        this.viewType = viewType;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
    }

    public FilterPanel(ContentPanel contentPanel, UnderlyingInfoPanel underlyingInfoPanel, boolean isWarrant) {
        this(contentPanel, underlyingInfoPanel, true, IQViewPort.QUARTER_VIEW_PORT);
    }

    public FilterPanel(ContentPanel contentPanel, UnderlyingInfoPanel underlyingInfoPanel) {
        this(contentPanel, underlyingInfoPanel, true);
    }

    private void createGUI() {
        displayAllBtn = new IQLabel();
        displayStarBtn = new IQLabel();
        displayAllBtn.setHorizontalAlignment(SwingConstants.RIGHT);
        displayStarBtn.setIcon(starOnIcon);
        displayStarBtn.setHorizontalTextPosition(IQButton.LEFT);
        currSelectedBtn = displayAllBtn;
        displayAllBtn.addMouseListener(viewLinkListener);
        displayStarBtn.addMouseListener(viewLinkListener);
        splitLabel = new IQLabel("|");
        splitLabel.setHorizontalAlignment(SwingConstants.CENTER);

        filterPanel = new JPanel(new TableLayout(
                new double[][] { { 0.42, 15, TableLayout.FILL }, { TableLayout.FILL } }));
        filterPanel.add(displayAllBtn, "0, 0");
        filterPanel.add(splitLabel, "1, 0");
        filterPanel.add(displayStarBtn, "2, 0");

        // this.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.LOWERED));

        // final double BW = MutiQuoteScreen.getViewPortSize(viewType).getWidth();
        // double[][] size = { { 285 / BW, 5, 160 / BW, TableLayout.FILL }, { TableLayoutConstants.FILL } };
        //
        // this.setLayout(new TableLayout(size));
        // this.add(underlyingInfoPanel, "0, 0");
        // this.add(filterPanel, "2, 0");

        final double BW = MutiQuoteScreen.getViewPortSize(viewType).getWidth();
        double[][] size = { { 285 / BW, 5, TableLayout.FILL, 160 / BW }, { TableLayoutConstants.FILL } };

        this.setLayout(new TableLayout(size));
        this.add(underlyingInfoPanel, "0, 0");
        this.add(filterPanel, "3, 0");
    }

    public void setDisplayAll() {
        if (currSelectedBtn != displayAllBtn) {
            currSelectedBtn.setBaseFont(normalBtnFont);
            currSelectedBtn.setForeground(normalFgColor);
            displayAllBtn.setBaseFont(highlightBtnFont);
            displayAllBtn.setForeground(highlightFgColor);
            displayAllBtn.revalidate();
            currSelectedBtn = displayAllBtn;

            isDisplayStar = false;
            contentPanel.setStarMode(isDisplayStar);
        }
    }

    public void setColor() {
        underlyingInfoPanel.setColor();

        Color bgColor = ResManager.getColor("MonitorListScreen.QuickFilterSearchBgColor");
        Color noLinkTextColor = ResManager.getColor("MonitorListScreen.NoLinkTextColor");
        normalFgColor = ResManager.getColor("MonitorListScreen.LinkWithoutSearchColor");
        highlightFgColor = noLinkTextColor;

        this.setBackground(bgColor);
        filterPanel.setBackground(bgColor);

        splitLabel.setForeground(noLinkTextColor);
        displayAllBtn.setForeground(normalFgColor);
        displayStarBtn.setForeground(normalFgColor);
        if (currSelectedBtn != null) {
            currSelectedBtn.setForeground(highlightFgColor);
        }

        this.setIcon();
    }

    private void setIcon() {
        starOnIcon = ResManager.getIcon(StaticConst.ICON_STAR_ON);
        displayStarBtn.setIcon(starOnIcon);
    }

    public void setFont() {
        underlyingInfoPanel.setFont();

        normalBtnFont = ResManager.getFont("FilterNameFont");
        highlightBtnFont = ResManager.getFont("FilterNameHighlightFont");

        displayAllBtn.setBaseFont(normalBtnFont);
        displayStarBtn.setBaseFont(normalBtnFont);
        splitLabel.setBaseFont(highlightBtnFont);
        if (currSelectedBtn != null) {
            currSelectedBtn.setBaseFont(highlightBtnFont);
        }
    }

    public void setText() {
        underlyingInfoPanel.setText();
        displayAllBtn.setText(ResManager.getText("MonitorListScreen.DisplayAllTxt"));
        displayStarBtn.setText(ResManager.getText("MonitorListScreen.DisplayStarTxt"));
    }

    public boolean isWarrant() {
        return isWarrant;
    }

    public void setWarrant(boolean isWarrant) {
        this.isWarrant = isWarrant;
    }

    public ContentPanel getContentPanel() {
        return contentPanel;
    }

    public void setContentPanel(ContentPanel contentPanel) {
        this.contentPanel = contentPanel;
    }

    class ViewLinkListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            Object obj = e.getSource();
            if (obj instanceof IQLabel) {
                IQLabel lb = (IQLabel) obj;
                if ((lb == displayAllBtn) && (currSelectedBtn != displayAllBtn)) {
                    // currSelectedBtn.setBaseFont(normalBtnFont);
                    // currSelectedBtn.setForeground(normalFgColor);
                    // displayAllBtn.setBaseFont(highlightBtnFont);
                    // displayAllBtn.setForeground(highlightFgColor);
                    // displayAllBtn.revalidate();
                    // currSelectedBtn = lb;
                    //
                    // isDisplayStar = false;
                    // contentPanel.setStarMode(isDisplayStar);
                    // contentPanel.sendSortRequest();

                    currDisplayType = DISPLAY_ALL;
                    changeDisplayType(currDisplayType);
                } else if ((lb == displayStarBtn) && (currSelectedBtn != displayStarBtn)) {
                    // currSelectedBtn.setBaseFont(normalBtnFont);
                    // currSelectedBtn.setForeground(normalFgColor);
                    // displayStarBtn.setBaseFont(highlightBtnFont);
                    // displayStarBtn.setForeground(highlightFgColor);
                    // displayStarBtn.revalidate();
                    // currSelectedBtn = lb;
                    //
                    // contentPanel.setCodeListTimerStatus(false);
                    // isDisplayStar = true;
                    // contentPanel.setStarMode(isDisplayStar);

                    currDisplayType = DISPLAY_STAR;
                    changeDisplayType(currDisplayType);
                }
            }
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            Object obj = e.getSource();
            if (obj instanceof IQLabel) {
                IQLabel lb = (IQLabel) obj;
                if (lb != currSelectedBtn) {
                    lb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {
            Object obj = e.getSource();
            if (obj instanceof IQLabel) {
                IQLabel lb = (IQLabel) obj;
                lb.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
            }
        }
    }

    private void changeDisplayType(int displayType) {
        switch (displayType) {
        case DISPLAY_ALL: {
            currSelectedBtn.setBaseFont(normalBtnFont);
            currSelectedBtn.setForeground(normalFgColor);
            displayAllBtn.setBaseFont(highlightBtnFont);
            displayAllBtn.setForeground(highlightFgColor);
            displayAllBtn.revalidate();
            currSelectedBtn = displayAllBtn;

            isDisplayStar = false;
            contentPanel.setStarMode(isDisplayStar);
            contentPanel.sendSortRequest();
            break;
        }

        case DISPLAY_STAR: {
            currSelectedBtn.setBaseFont(normalBtnFont);
            currSelectedBtn.setForeground(normalFgColor);
            displayStarBtn.setBaseFont(highlightBtnFont);
            displayStarBtn.setForeground(highlightFgColor);
            displayStarBtn.revalidate();
            currSelectedBtn = displayStarBtn;

            contentPanel.setCodeListTimerStatus(false);
            isDisplayStar = true;
            contentPanel.setStarMode(isDisplayStar);
            break;
        }

        default:
            break;
        }
    }

    public void switchDisplayType() {
        currDisplayType = (currDisplayType + 1) % 2;
        this.changeDisplayType(currDisplayType);
    }
}
