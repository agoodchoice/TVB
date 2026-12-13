package com.etnet.ui.miq.mednewsbar.newsticker;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.JList;
import javax.swing.ListCellRenderer;

import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.storage.struct.newsstruct.NewsInfo;
import com.etnet.ui.ResManager;
import com.etnet.ui.chart.TableLayout;
import com.etnet.ui.comm.IQPanel;
import com.etnet.ui.componets.IQLabel;
import com.etnet.ui.miq.mednewsbar.MedNewsBarScreen;
import com.etnet.utilities.NumberFormatter;

/**
 * @classname : NewsListRender.java
 * @author : chris
 * @version :
 * @data : 2011-4-7
 */
public class MedNewsListRenderer extends IQPanel implements ListCellRenderer {

    private MedNewsBarScreen parent;
    private IQLabel jlDay;
    private IQLabel jlTime;
    private IQLabel jlHeadLine;

    private Font hlFont;

    Font timeFont = new Font("Arial", Font.PLAIN, 12);

    public MedNewsListRenderer(MedNewsBarScreen parent) {
        this.parent = parent;
        // this.setPreferredSize(new Dimension(500, 20));
        double[][] size = new double[][] { { 0.08d, 0.08d, TableLayout.FILL }, { TableLayout.FILL } };
        TableLayout layout = new TableLayout(size);
        this.setLayout(layout);
        jlDay = new IQLabel();
        jlTime = new IQLabel();
        jlHeadLine = new IQLabel();
        jlDay.setBaseFont(timeFont);
        jlTime.setBaseFont(timeFont);
        this.add(jlDay, "0, 0");
        this.add(jlTime, "1, 0");
        this.add(jlHeadLine, "2, 0");
    }

    public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected,
            boolean cellHasFocus) {

        if (value != null) {
            NewsInfo info = (NewsInfo) value;
            String date = info.getNewsDateTime();
            String disDate = NumberFormatter.formatFromYYYYMMDDHHMM(date);
            String day = disDate.substring(0, 5);
            String time = disDate.substring(11);
            String headline = info.getNewsHeadLine();
            String type = info.getNewsType();
            jlDay.setText(day);
            jlTime.setText(time);
            jlHeadLine.setText(headline);
            Color etrColor = ResManager.getColor("MedNewsTiker.ETRFGColor");
            Color etnColor = ResManager.getColor("MedNewsTiker.ETNFGColor");
            if (type.equals(NewsStorage.ETR)) {
                jlDay.setForeground(etrColor);
                jlTime.setForeground(etrColor);
                jlHeadLine.setForeground(etrColor);
            } else {
                jlDay.setForeground(etnColor);
                jlTime.setForeground(etnColor);
                jlHeadLine.setForeground(etnColor);
            }
            if (isSelected) {
                this.setBackground(ResManager.getColor("ContentBGColor"));
                // this.setForeground(selectedColor);
            } else {
                this.setBackground(Color.WHITE);
            }
            // jlHeadLine.setBaseFont(hlFont);
        }
        return this;
    }

    @Override
    public void clearData() {
        // TODO Auto-generated method stub
    }

    public void setFont() {
        hlFont = ResManager.getFont("MedNewsTikerFont");
        jlHeadLine.setBaseFont(hlFont);
    }

    public void setFont(Font font) {
        hlFont = ResManager.getFont("MedNewsTikerFont");
        int size = font.getSize();
        if (jlDay != null) {
            Font time = new Font(timeFont.getName(), timeFont.getStyle(), size);
            Font header = new Font(hlFont.getName(), hlFont.getStyle(), size);
            jlDay.setBaseFont(time);
            jlTime.setBaseFont(time);
            jlHeadLine.setBaseFont(header);
        }
    }
}
