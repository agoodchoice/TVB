/**
 *
 */
package com.etnet.ui.miq.medsinglequote;

import info.clearthought.layout.TableLayout;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Vector;

import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.etnet.storage.staticdata.StaticDataController;
import com.etnet.ui.ResManager;
import com.etnet.ui.comm.HandCursorLabelMouseListener;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.comm.Screen;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.translog.Util;

public class MedRelatedSecPanel extends IQPanel {
    private IQLabel titleName;
    private IQLabel leftMoveLabel;
    private IQLabel rightMoveLabel;;
    private JPanel relatedStockPanel;
    private IQLabel[] relatedStkCodeLbs = new IQLabel[5];
    private Vector<String> stkCodeLst = new Vector<String>();
    private HandCursorLabelMouseListener stkCodeMouseLister;
    private MouseListener moveLabelListener;
    private String currCode = null;
    private final int PAGE_SIZE = 5;

    public MedRelatedSecPanel(Screen screen) {
        this.screen = screen;
        this.createGUI();
        this.setColor();
        this.setFont();
        this.setText();
        this.mappingFieldToComponent();
    }

    @Override
    public void active() {
        if (!isActive()) {
            currCode = screen.getCode();
            if ((currCode != null) && (!currCode.trim().equals(""))) {
                this.updateRelatedStk();
            }
            this.setActive(true);
        }
    }

    @Override
    public void inactive() {
        if (isActive()) {
            this.clearData();
            this.currCode = null;
            this.setActive(false);
        }
    }

    public void changeSecCode(String newCode) {
        this.currCode = newCode;
        if (isActive()) {
            this.updateRelatedStk();
        }
    }

    private void updateRelatedStk() {
        if ((currCode != null) && (!currCode.trim().equals(""))) {
            final String[] codeArray = StaticDataController.getRelatedCode(currCode);

            if (codeArray != null) {
                List<String> newStkCodeList = new ArrayList<String>();
                for (int i = 0; i < codeArray.length; i++) {
                    if (Util.validateCode(codeArray[i])) {
                        newStkCodeList.add(Util.formatCode(codeArray[i]));
                    }
                }
                Collections.sort(newStkCodeList);
                stkCodeLst.clear();
                stkCodeLst.addAll(newStkCodeList);
            } else {
                stkCodeLst.clear();
            }

            for (int i = 0; ((i < relatedStkCodeLbs.length) && (i < stkCodeLst.size())); i++) {
                relatedStkCodeLbs[i].setText(stkCodeLst.get(i));
            }

            checkCanMove();
        }
    }

    @Override
    public void clearData() {
        for (int i = 0; i < relatedStkCodeLbs.length; i++) {
            relatedStkCodeLbs[i].setText("");
        }
        stkCodeLst.clear();
        leftMoveLabel.setVisible(false);
        rightMoveLabel.setVisible(false);
    }

    private void createGUI() {
        stkCodeMouseLister = new HandCursorLabelMouseListener(true) {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() >= 2) {
                    if (!isEmpty(e)) {
                        String code = Util.codeTrim(getText(e));
                        screen.changeSecCode(code);
                    }
                }
            }
        };

        moveLabelListener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getSource() == leftMoveLabel) {
                    scrollRelatedStk(true);
                } else if (e.getSource() == rightMoveLabel) {
                    scrollRelatedStk(false);
                }
            }
        };

        leftMoveLabel = new IQLabel(new ImageIcon(this.getClass().getClassLoader()
                .getResource("resource/images/miq/LeftMove.gif")));
        rightMoveLabel = new IQLabel(new ImageIcon(this.getClass().getClassLoader()
                .getResource("resource/images/miq/RightMove.gif")));
        leftMoveLabel.addMouseListener(moveLabelListener);
        rightMoveLabel.addMouseListener(moveLabelListener);
        relatedStockPanel = new JPanel();
        titleName = new IQLabel();

        double[] colSize = new double[PAGE_SIZE];
        for (int i = 0; i < colSize.length; i++) {
            if (i == (colSize.length - 1)) {
                colSize[i] = TableLayout.FILL;
            } else {
                colSize[i] = 1.0 / colSize.length;
            }
        }
        relatedStockPanel.setLayout(new TableLayout(new double[][] { colSize, { TableLayout.FILL } }));
        for (int i = 0; i < relatedStkCodeLbs.length; i++) {
            relatedStkCodeLbs[i] = new IQLabel("99999");
            relatedStkCodeLbs[i].setHorizontalAlignment(SwingConstants.CENTER);
            relatedStkCodeLbs[i].addMouseListener(stkCodeMouseLister);
            relatedStockPanel.add(relatedStkCodeLbs[i], i + ", 0");
        }

        final double BW = 270D;
        this.setLayout(new TableLayout(new double[][] { { 2, 55 / BW, 10 / BW, TableLayout.FILL, 10 / BW },
                { TableLayout.FILL } }));
        this.add(titleName, "1, 0");
        this.add(leftMoveLabel, "2, 0");
        this.add(relatedStockPanel, "3, 0");
        this.add(rightMoveLabel, "4, 0");
    }

    private void scrollRelatedStk(boolean isLeftMove) {
        if ((stkCodeLst == null) || (stkCodeLst.size() <= relatedStkCodeLbs.length)) {
            return;
        }

        int pos = -1;
        if (isLeftMove) {
            pos = stkCodeLst.indexOf(relatedStkCodeLbs[0].getText().trim());
            if (pos <= 0) {
                System.err.println("LeftMove pos <= 0 return");
                return;
            }
        } else {
            pos = stkCodeLst.indexOf(relatedStkCodeLbs[relatedStkCodeLbs.length - 1].getText().trim());
            if (pos >= (stkCodeLst.size() - 1)) {
                System.err.println("RightMove pos >= (stkCodeLst.size() - 1) return");
                return;
            }
        }

        pos = isLeftMove ? (pos - 5) : (pos + 1);
        // for (int i = 0; ((i < relatedStkCodeLbs.length) && (pos < stkCodeLst.size())); i++)
        for (int i = 0; i < relatedStkCodeLbs.length; i++, pos++) {
            relatedStkCodeLbs[i].setText((pos < stkCodeLst.size()) ? stkCodeLst.get(pos) : "");
        }

        this.checkCanMove();
    }

    private void checkCanMove() {
        int pos = -1;
        boolean isVisible = false;

        pos = stkCodeLst.indexOf(relatedStkCodeLbs[0].getText().trim());
        isVisible = (pos <= 0) ? false : true;
        leftMoveLabel.setVisible(isVisible);

        pos = stkCodeLst.indexOf(relatedStkCodeLbs[relatedStkCodeLbs.length - 1].getText().trim());
        isVisible = ((pos < 0) || (pos >= (stkCodeLst.size() - 1))) ? false : true;
        rightMoveLabel.setVisible(isVisible);
    }

    public void setColor() {
        Color bgColor = null;
        Color textColor = null;

        switch (screen.getScreenViewType()) {
        case MIQ_DQ: {
            bgColor = ResManager.getColor("BackgroundColour");
            textColor = ResManager.getColor("MiqDQScreen.RelatedStkFgColor");
            break;
        }

        default: {
            bgColor = ResManager.getColor("MedSingleQuoteScreen.RelatedStkBgColor");
            textColor = ResManager.getColor("MedSingleQuoteScreen.RelatedStkFgColor");
            break;
        }
        }

        this.setBackground(bgColor);
        relatedStockPanel.setBackground(bgColor);
        titleName.setForeground(textColor);
        for (int i = 0; i < relatedStkCodeLbs.length; i++) {
            relatedStkCodeLbs[i].setForeground(textColor);
        }
    }

    public void setFont() {
        Font nameFont = null;
        Font codeFont = null;

        switch (screen.getScreenViewType()) {
        case MIQ_DQ: {
            nameFont = ResManager.getFont("MiqDQ.RelatedSecNameFont");
            codeFont = ResManager.getFont("MedSingleQuoteScreen.RelatedSecCodeFont");
            break;
        }

        default: {
            nameFont = ResManager.getFont("MedSingleQuoteScreen.RelatedSecNameFont");
            codeFont = ResManager.getFont("MedSingleQuoteScreen.RelatedSecCodeFont");
            break;
        }
        }

        titleName.setBaseFont(nameFont);
        for (int i = 0; i < relatedStkCodeLbs.length; i++) {
            relatedStkCodeLbs[i].setBaseFont(codeFont);
        }
    }

    public void setText() {
        titleName.setText(ResManager.getText("MutiQuoteScreen.RelatedStkName"));
    }
}
