package com.etnet.ui.chart.tis;

import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.etnet.client.IQController;
import com.etnet.ui.chart.BaseJPanel;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.chart.color.my.ColorButton;
import com.etnet.ui.chart.resource.DataModel;
import com.etnet.ui.chart.resource.SystemProperty;
import com.etnet.ui.formatter.Util;

public class MACDJPanel extends BaseJPanel {
    private static final long serialVersionUID = 1L;
    double autoResizeRatio = IQController.monitorRatio;

    public MACDJPanel() {
        initComponents();
        changeText();
        setData2Panel(SystemProperty.getDefaultModel());
    }

    private JLabel titleLabel;
    private JPanel parameterEditPane;
    private JPanel colorEditPane;
    private JLabel macd1TipLabel;
    private JLabel macd2TipLabel;
    private JLabel diffTipLabel;
    private JTextField macd1Editor;
    private JTextField macd2Editor;
    private JTextField diffEditor;
    private JLabel colorMacd1TipLabel;
    private JLabel colorMacd2TipLabel;
    private ColorButton colorMacd1Editor;
    private ColorButton colorMacd2Editor;
    private JLabel colorMacdUpTipLabel;
    private JLabel colorMacdDownTipLabel;
    private ColorButton colorMacdUpEditor;
    private ColorButton colorMacdDownEditor;

    private void initComponents() {
        titleLabel = new JLabel("title");

        parameterEditPane = createParameterSetupPane();
        colorEditPane = createColorSetupPane();

        TableLayout thisLayout = new TableLayout(new double[][] { { 25*autoResizeRatio, 370*autoResizeRatio, TableLayout.FILL },
                { 25*autoResizeRatio, 25*autoResizeRatio, 25*autoResizeRatio, 70*autoResizeRatio, 15*autoResizeRatio, 125*autoResizeRatio, TableLayout.FILL } });
        this.setLayout(thisLayout);
        this.add(titleLabel, "1, 1, LEFT, Top");
        this.add(parameterEditPane, "1, 3");
        this.add(colorEditPane, "1, 5");
    }

    private JPanel createParameterSetupPane() {
        macd1TipLabel = new JLabel();
        macd2TipLabel = new JLabel();
        diffTipLabel = new JLabel();
        macd1Editor = new JTextField();
        macd2Editor = new JTextField();
        diffEditor = new JTextField();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 150*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(macd1TipLabel, "1, 1");
        result.add(macd2TipLabel, "1, 3");
        result.add(diffTipLabel, "1, 5");
        result.add(macd1Editor, "2, 1");
        result.add(macd2Editor, "2, 3");
        result.add(diffEditor, "2, 5");
        return result;
    }

    private JPanel createColorSetupPane() {
        colorMacd1TipLabel = new JLabel();
        colorMacd2TipLabel = new JLabel();
        colorMacdUpTipLabel = new JLabel();
        colorMacdDownTipLabel = new JLabel();
        colorMacd1Editor = new ColorButton();
        colorMacd2Editor = new ColorButton();
        colorMacdUpEditor = new ColorButton();
        colorMacdDownEditor = new ColorButton();
        JPanel result = new JPanel(new TableLayout(new double[][] { { 10*autoResizeRatio, 150*autoResizeRatio, 100*autoResizeRatio, TableLayout.FILL },
                { 0, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, 5*autoResizeRatio, 20*autoResizeRatio, TableLayout.FILL } }));
        result.add(colorMacd1TipLabel, "1, 1");
        result.add(colorMacd2TipLabel, "1, 3");
        result.add(colorMacd1Editor, "2, 1");
        result.add(colorMacd2Editor, "2, 3");
        result.add(colorMacdUpTipLabel, "1, 5");
        result.add(colorMacdDownTipLabel, "1, 7");
        result.add(colorMacdUpEditor, "2, 5");
        result.add(colorMacdDownEditor, "2, 7");
        return result;
    }

    public void setData2Model(DataModel model) {
        model.setMacd1(macd1Editor.getText());
        model.setMacd2(macd2Editor.getText());
        model.setMacdDiff(diffEditor.getText());
        model.getCurrentColorConfig().setTiMACD1Color(colorMacd1Editor.getSelectedColor());
        model.getCurrentColorConfig().setTiMACD2Color(colorMacd2Editor.getSelectedColor());
        model.getCurrentColorConfig().setTiMACDAboveDiffColor(colorMacdUpEditor.getSelectedColor());
        model.getCurrentColorConfig().setTiMACDBelowDiffColor(colorMacdDownEditor.getSelectedColor());
    }

    @Override
    public void setData2Panel(DataModel model) {
        macd1Editor.setText(model.getMacd1());
        macd2Editor.setText(model.getMacd2());
        diffEditor.setText(model.getMacdDiff());
        colorMacd1Editor.setSelectedColor(model.getCurrentColorConfig().getTiMACD1Color());
        colorMacd2Editor.setSelectedColor(model.getCurrentColorConfig().getTiMACD2Color());
        colorMacdUpEditor.setSelectedColor(model.getCurrentColorConfig().getTiMACDAboveDiffColor());
        colorMacdDownEditor.setSelectedColor(model.getCurrentColorConfig().getTiMACDBelowDiffColor());
    }

    public void setFont() {
       
        Font font = SystemProperty.getSystemFont();
        Font font3 = new Font(font.getName(),Font.PLAIN,(int)(font.getSize()*autoResizeRatio));

        titleLabel.setFont(new Font(font.getName(), Font.BOLD, (int)((font.getSize() + 1)*autoResizeRatio)));

        macd1TipLabel.setFont(font3);
        macd2TipLabel.setFont(font3);
        diffTipLabel.setFont(font3);
        
        Font font2 = SystemProperty.getNumberFont();
        Font font4 = new Font(font2.getName(),Font.PLAIN,(int)(font2.getSize()*autoResizeRatio));
        macd1Editor.setFont(font4);
        macd2Editor.setFont(font4);
        diffEditor.setFont(font4);
        
        colorMacd1TipLabel.setFont(font3);
        colorMacd2TipLabel.setFont(font3);
        colorMacdUpTipLabel.setFont(font3);
        colorMacdDownTipLabel.setFont(font3);
    }

    @Override
    public void changeText() {
        titleLabel.setText(SystemProperty.getResource("MACDJPanel.titleTip"));
        macd1TipLabel.setText(SystemProperty.getResource("MACDJPanel.argSetup.macd1Tip"));
        macd2TipLabel.setText(SystemProperty.getResource("MACDJPanel.argSetup.macd2Tip"));
        diffTipLabel.setText(SystemProperty.getResource("MACDJPanel.argSetup.diffTip"));
        colorMacd1TipLabel.setText(SystemProperty.getResource("MACDJPanel.colorSetup.macd1Tip"));
        colorMacd2TipLabel.setText(SystemProperty.getResource("MACDJPanel.colorSetup.macd2Tip"));
        colorMacdUpTipLabel.setText(SystemProperty.getResource("MACDJPanel.colorSetup.macdUpTip"));
        colorMacdDownTipLabel.setText(SystemProperty.getResource("MACDJPanel.colorSetup.macdDownTip"));
        colorEditPane.setBorder(BorderFactory.createTitledBorder(SystemProperty
                .getResource("MACDJPanel.colorSetup.title")));
        setFont();
    }

    public boolean CheckData() {
        String text1 = macd1Editor.getText();
        String text2 = macd2Editor.getText();
        String text3 = diffEditor.getText();
        if (Util.isPureInteger(text1)) {
            if (text1.length() < 1 || text1.length() > 4 || text1.equals("0")) {
                Util.showMessageDialog(macd1Editor, SystemProperty.getResource("BBJPanel.CheckData1.text"));
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        macd1Editor.requestFocusInWindow();
                        macd1Editor.selectAll();
                    }
                });
                return false;
            }
        } else {
            Util.showMessageDialog(macd1Editor, SystemProperty.getResource("BBJPanel.CheckData2.text"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    macd1Editor.requestFocusInWindow();
                    macd1Editor.selectAll();
                }
            });
            return false;
        }
        if (Util.isPureInteger(text2)) {
            if (text2.length() < 1 || text2.length() > 4 || text2.equals("0")) {
                Util.showMessageDialog(macd2Editor, SystemProperty.getResource("BBJPanel.CheckData1.text"));
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        macd2Editor.requestFocusInWindow();
                        macd2Editor.selectAll();
                    }
                });
                return false;
            }
        } else {
            Util.showMessageDialog(macd2Editor, SystemProperty.getResource("BBJPanel.CheckData2.text"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    macd2Editor.requestFocusInWindow();
                    macd2Editor.selectAll();
                }
            });
            return false;
        }
        if (Util.isPureInteger(text3)) {
            if (text3.length() < 1 || text3.length() > 4 || text3.equals("0")) {
                Util.showMessageDialog(diffEditor, SystemProperty.getResource("BBJPanel.CheckData1.text"));
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        diffEditor.requestFocusInWindow();
                        diffEditor.selectAll();
                    }
                });
                return false;
            }
        } else {
            Util.showMessageDialog(diffEditor, SystemProperty.getResource("BBJPanel.CheckData2.text"));
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    diffEditor.requestFocusInWindow();
                    diffEditor.selectAll();
                }
            });
            return false;
        }

        return true;
    }

}
