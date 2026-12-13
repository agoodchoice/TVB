package com.etnet.newsscreen;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;

import javax.swing.ButtonGroup;
import javax.swing.ComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.etnet.client.IQController;
import com.etnet.client.StaticConst;
import com.etnet.storage.iqstorage.NewsStorage;
import com.etnet.ui.ResManager;

/**
 * @classname : SearchBarPanel.java
 * @author : chris
 * @version :
 * @data : 2010-6-21
 */
public class SearchBarPanel extends JPanel {

    JLabel keyWordJl;
    JTextField keyWordJf;
    JLabel keyWordExJl;
    JLabel searchJl;
    // Chi content search
    JPanel searchP;
    JCheckBox allJcb;
    JCheckBox chiJcb;
    JCheckBox resultJcb;
    JCheckBox researchJcb;
    JCheckBox econJcb;
    JCheckBox comnewsJcb;
    JCheckBox warrJcb;
    JCheckBox etfJcb;
    JCheckBox forexJcb;
    JCheckBox ipoJcb;
    JCheckBox rumourJcb;
    // Eng content search
    JPanel enSearchP;
    JCheckBox enAllJcb;
    JCheckBox enChiJcb;
    JCheckBox enBlockJcb;
    JCheckBox enResultJcb;
    JCheckBox enResearchJcb;
    JCheckBox enComNewsJcb;
    JCheckBox enMacroJcb;
    JCheckBox enIPOJcb;
    JCheckBox enETFJcb;
    JCheckBox enWarrJcb;
    JCheckBox enForexJcb;

    JLabel searchTimeJl;
    JComboBox startJcb;
    static JLabel startJl;
    JLabel toJl;
    JComboBox endJcb;
    static JLabel endJl;
    // ImageIcon calIcon = new ImageIcon(getClass().getClassLoader().getResource("resource/images/news/calendar.gif"));
    ImageIcon calIcon = ResManager.getIcon(StaticConst.ICON_CALENDAR);

    JLabel contentJl;
    ButtonGroup buttonGroup;
    JRadioButton engJrb;
    JRadioButton chiJrb;

    JButton searchJb;
    JButton resetJb;

    Calender startCalender;
    Calender endCalender;

    NewsScreen parent;
    double autoResizeRatio = IQController.monitorRatio;

    public SearchBarPanel(NewsScreen parent) {
        this.parent = parent;
        init();
    }

    public void init() {
        initUI();
        setColor();
        setFont();
        setText();
    }

    public void initUI() {
        this.setLayout(null);
        keyWordJl = new JLabel();
        keyWordJf = new JTextField();
        keyWordExJl = new JLabel();
        searchJl = new JLabel();
        searchP = new JPanel();
        allJcb = new JCheckBox();
        chiJcb = new JCheckBox();
        resultJcb = new JCheckBox();
        researchJcb = new JCheckBox();
        econJcb = new JCheckBox();
        comnewsJcb = new JCheckBox();
        warrJcb = new JCheckBox();
        etfJcb = new JCheckBox();
        forexJcb = new JCheckBox();
        ipoJcb = new JCheckBox();
        rumourJcb = new JCheckBox();

        enSearchP = new JPanel();
        enAllJcb = new JCheckBox();
        enChiJcb = new JCheckBox();
        enBlockJcb = new JCheckBox();
        enResultJcb = new JCheckBox();
        enResearchJcb = new JCheckBox();
        enComNewsJcb = new JCheckBox();
        enMacroJcb = new JCheckBox();
        enIPOJcb = new JCheckBox();
        enETFJcb = new JCheckBox();
        enWarrJcb = new JCheckBox();
        enForexJcb = new JCheckBox();

        searchTimeJl = new JLabel();
        startJcb = new JComboBox();
        toJl = new JLabel();
        endJcb = new JComboBox();
        startJl = new JLabel(calIcon);
        endJl = new JLabel(calIcon);
        calIcon. setImage(calIcon.getImage()
                .getScaledInstance(Math.max((int) (calIcon.getIconWidth() * autoResizeRatio), 1),
                                   Math.max((int) (calIcon.getIconHeight() * autoResizeRatio), 1),
                                   Image.SCALE_DEFAULT));

        startCalender = new Calender(this, true);
        endCalender = new Calender(this, false);

        startCalender.setLastYear();
        startCalender.setInitDay(Math.min(startCalender.getDay(), startCalender.getMaxDay()));
        startCalender.setDefaultDate();
        endCalender.setMonth(endCalender.getMonth());
        endCalender.setDefaultDate();

//         startCalender.setBounds(240 - 200, 120, 200, 200);
//         endCalender.setBounds(390 - 200, 120, 200, 200);
        startCalender.setSize(new Dimension((int)(200*autoResizeRatio), (int)(202*autoResizeRatio)));
        endCalender.setSize(new Dimension((int)(200*autoResizeRatio), (int)(202*autoResizeRatio)));
        startCalender.inactive();
        endCalender.inactive();
        startCalender.setLocation((int)((240 - 2 - startCalender.getWidth())), (int)((95 - 5)));
        
        
        endCalender.setLocation((int)((390 - endCalender.getWidth() - 2)), (int)((95 - 5)));

        
        
        // }

        contentJl = new JLabel();
        buttonGroup = new ButtonGroup();
        chiJrb = new JRadioButton();
        engJrb = new JRadioButton();
        searchJb = new JButton();
        resetJb = new JButton();
        resetJb.setMargin(new Insets(0, 0, 0, 0));
        searchJb.setMargin(new Insets(0, 0, 0, 0));

        contentJl.setBounds((int)(15*autoResizeRatio), (int)(5*autoResizeRatio), (int)(85*autoResizeRatio), (int)(20*autoResizeRatio));
        chiJrb.setBounds((int)((120 - 15)*autoResizeRatio),(int)(5*autoResizeRatio), (int)(60*autoResizeRatio), (int)(20*autoResizeRatio));
        engJrb.setBounds((int)((175 - 15+5)*autoResizeRatio), (int)(5*autoResizeRatio), (int)(60*autoResizeRatio),(int)(20*autoResizeRatio));
        keyWordJl.setBounds((int)((15 + 280 - 15)*autoResizeRatio), (int)(5*autoResizeRatio), (int)(85*autoResizeRatio), (int)(20*autoResizeRatio));
        keyWordJf.setBounds((int)((110 + 280 - 15)*autoResizeRatio), (int)(5*autoResizeRatio), (int)(120*autoResizeRatio), (int)(20*autoResizeRatio));
        keyWordExJl.setBounds((int)((240+280 - 15)*autoResizeRatio), (int)(5*autoResizeRatio), (int)(320*autoResizeRatio), (int)(20*autoResizeRatio));
        searchJl.setBounds((int)((15)*autoResizeRatio), (int)(30*autoResizeRatio), (int)(90*autoResizeRatio), (int)(20*autoResizeRatio));
        searchP.setBounds((int)((120 - 15)*autoResizeRatio), (int)(30*autoResizeRatio), (int)(650*autoResizeRatio), (int)(40*autoResizeRatio));
        searchP.setLayout(new GridLayout(2, 7));
        enSearchP.setBounds((int)((120 - 15)*autoResizeRatio), (int)(30*autoResizeRatio), (int)(690*autoResizeRatio), (int)(40*autoResizeRatio));
        enSearchP.setLayout(new GridLayout(2, 7));
        searchTimeJl.setBounds((int)(( 15)*autoResizeRatio), (int)(75*autoResizeRatio), (int)(85*autoResizeRatio), (int)(20*autoResizeRatio));
        startJcb.setBounds((int)((120 - 15)*autoResizeRatio), (int)(75*autoResizeRatio), (int)(100*autoResizeRatio), (int)(20*autoResizeRatio));
        startJl.setBounds((int)((222 - 15)*autoResizeRatio), (int)(76*autoResizeRatio), (int)(18*autoResizeRatio), (int)(17*autoResizeRatio));
        toJl.setBounds((int)((245 - 15)*autoResizeRatio), (int)(77*autoResizeRatio), (int)(20*autoResizeRatio), (int)(20*autoResizeRatio));
        toJl.setHorizontalAlignment(SwingConstants.RIGHT);
        endJcb.setBounds((int)((270 - 15)*autoResizeRatio), (int)(75*autoResizeRatio), (int)(100*autoResizeRatio), (int)(20*autoResizeRatio));
        endJl.setBounds((int)((372 - 15)*autoResizeRatio), (int)(76*autoResizeRatio), (int)(18*autoResizeRatio), (int)(17*autoResizeRatio));
        searchJb.setBounds((int)((650 - 15)*autoResizeRatio), (int)(75*autoResizeRatio), (int)(45*autoResizeRatio), (int)(20*autoResizeRatio));
        resetJb.setBounds((int)((705 - 15)*autoResizeRatio), (int)(75*autoResizeRatio), (int)(45*autoResizeRatio), (int)(20*autoResizeRatio));
        
//        contentJl.setBounds(15, 5, 85, 20);
//        chiJrb.setBounds(120 - 15, 5, 60, 20);
//        engJrb.setBounds(175 - 15, 5, 60, 20);
//        keyWordJl.setBounds(15 + 280 - 15, 5, 85, 20);
//        keyWordJf.setBounds(110 + 280 - 15, 5, 120, 20);
//        keyWordExJl.setBounds(240 + 280 - 15, 5, 320, 20);
//        searchJl.setBounds(15, 30, 90, 20);
//        searchP.setBounds(120 - 15, 30, 650, 40);
//        searchP.setLayout(new GridLayout(2, 7));
//        enSearchP.setBounds(120 - 15, 30, 690, 40);
//        enSearchP.setLayout(new GridLayout(2, 7));
//        searchTimeJl.setBounds(15, 75, 85, 20);
//        startJcb.setBounds(120 - 15, 75, 100, 20);
//        startJl.setBounds(222 - 15, 76, 18, 17);
//        toJl.setBounds(245 - 15, 77, 20, 20);
//        toJl.setHorizontalAlignment(SwingConstants.RIGHT);
//        endJcb.setBounds(270 - 15, 75, 100, 20);
//        endJl.setBounds(372 - 15, 76, 18, 17);
//        searchJb.setBounds(650 - 15, 75, 45, 20);
//        resetJb.setBounds(705 - 15, 75, 45, 20);
        
        this.add(keyWordJl);
        this.add(keyWordJf);
        // this.add(keyWordExJl);
        this.add(searchJl);

        this.add(searchP);
        searchP.add(allJcb);
        searchP.add(chiJcb);
        searchP.add(resultJcb);
        searchP.add(researchJcb);
        searchP.add(econJcb);
        searchP.add(comnewsJcb);
        searchP.add(warrJcb);
        searchP.add(etfJcb);
        searchP.add(forexJcb);
        searchP.add(ipoJcb);
        searchP.add(rumourJcb);

        this.add(enSearchP);
        enSearchP.add(enAllJcb);
        enSearchP.add(enChiJcb);
        enSearchP.add(enBlockJcb);
        enSearchP.add(enResultJcb);
        enSearchP.add(enResearchJcb);
        enSearchP.add(enComNewsJcb);
        enSearchP.add(enMacroJcb);
        enSearchP.add(enIPOJcb);
        // enSearchP.add(enETFJcb);
        enSearchP.add(enWarrJcb);
        enSearchP.add(enForexJcb);

        this.add(searchTimeJl);
        this.add(startJcb);
        this.add(toJl);
        this.add(endJcb);
        this.add(startJl);
        this.add(endJl);
        this.add(contentJl);
        this.add(chiJrb);
        this.add(engJrb);
        this.add(searchJb);
        this.add(resetJb);

        allJcb.addItemListener(parent);
        chiJcb.addItemListener(parent);
        resultJcb.addItemListener(parent);
        researchJcb.addItemListener(parent);
        econJcb.addItemListener(parent);
        comnewsJcb.addItemListener(parent);
        warrJcb.addItemListener(parent);
        etfJcb.addItemListener(parent);
        forexJcb.addItemListener(parent);
        ipoJcb.addItemListener(parent);
        rumourJcb.addItemListener(parent);

        allJcb.setName(NewsStorage.ALL_ETN);
        chiJcb.setName(NewsStorage.CHINA_NEWS);
        resultJcb.setName(NewsStorage.RESULT_AN);
        researchJcb.setName(NewsStorage.RESEARCH_RE);
        econJcb.setName(NewsStorage.MACRO_ECON);
        comnewsJcb.setName(NewsStorage.COMPANY_NEWS);
        warrJcb.setName(NewsStorage.WARRANT_CBBC);
        etfJcb.setName(NewsStorage.ETF_SEARCH);
        forexJcb.setName(NewsStorage.FOREX_METALS);
        ipoJcb.setName(NewsStorage.IPO);
        rumourJcb.setName(NewsStorage.RUMOUR);

        enAllJcb.addItemListener(parent);
        enChiJcb.addItemListener(parent);
        enBlockJcb.addItemListener(parent);
        enResultJcb.addItemListener(parent);
        enResearchJcb.addItemListener(parent);
        enComNewsJcb.addItemListener(parent);
        enMacroJcb.addItemListener(parent);
        enIPOJcb.addItemListener(parent);
        enETFJcb.addItemListener(parent);
        enWarrJcb.addItemListener(parent);
        enForexJcb.addItemListener(parent);

        enAllJcb.setName(NewsStorage.ALL_ETE);
        enChiJcb.setName(NewsStorage.CHINA_NEWS);
        enBlockJcb.setName(NewsStorage.BLOCK_TRADE);
        enResultJcb.setName(NewsStorage.RESULT_AN);
        enResearchJcb.setName(NewsStorage.RESEARCH_RE);
        enComNewsJcb.setName(NewsStorage.COMPANY_NEWS);
        enMacroJcb.setName(NewsStorage.MACRO_ECON);
        enIPOJcb.setName(NewsStorage.IPO);
        enETFJcb.setName(NewsStorage.ETF_SEARCH);
        enWarrJcb.setName(NewsStorage.WARRANT_CBBC);
        enForexJcb.setName(NewsStorage.FOREX_METALS);

        keyWordJf.addActionListener(parent);
        keyWordJf.setActionCommand(NewsScreen.COMMAND_SEARCH);
        searchJb.addActionListener(parent);
        searchJb.setActionCommand(NewsScreen.COMMAND_SEARCH);
        resetJb.addActionListener(parent);
        resetJb.setActionCommand(NewsScreen.COMMAND_RESET);

        startJl.addMouseListener(parent);
        startJl.setName(NewsScreen.COMMAND_START_CALENDER);
        endJl.addMouseListener(parent);
        endJl.setName(NewsScreen.COMMAND_END_CALENDER);
        startJcb.setEditable(true);
        endJcb.setEditable(true);
        startJcb.getEditor().addActionListener(parent);
        ((JTextField) startJcb.getEditor().getEditorComponent()).setActionCommand(NewsScreen.COMMAND_SEARCH);
        startJcb.addItem(startCalender.getDate());
        startJcb.setSelectedItem(startCalender.getDate());
        endJcb.getEditor().addActionListener(parent);
        ((JTextField) endJcb.getEditor().getEditorComponent()).setActionCommand(NewsScreen.COMMAND_SEARCH);
        endJcb.addItem(endCalender.getDate());
        endJcb.setSelectedItem(endCalender.getDate());
        parent.getStartTimeList().add(startCalender.getDate());
        parent.getEndTimeList().add(endCalender.getDate());
        buttonGroup.add(chiJrb);
        buttonGroup.add(engJrb);
        buttonGroup.setSelected(chiJrb.getModel(), true);
        setCategoryVisable(true);
        chiJrb.addItemListener(parent);
        chiJrb.setActionCommand(NewsScreen.COMMAND_CHI_SEARCH);
        engJrb.addItemListener(parent);
        engJrb.setActionCommand(NewsScreen.COMMAND_ENG_SEARCH);
    }

    public void setDate(boolean isStart, String date) {
        if (isStart) {
            if (!containsDate(startJcb.getModel(), date))
                startJcb.addItem(date);
            startJcb.setSelectedItem(date);
        } else {
            if (!containsDate(endJcb.getModel(), date))
                endJcb.addItem(date);
            endJcb.setSelectedItem(date);
        }
    }

    public boolean containsDate(ComboBoxModel model, String date) {
        boolean contains = false;
        int size = model.getSize();
        for (int i = 0; i < size; i++) {
            if (model.getElementAt(i).equals(date)) {
                return true;
            }
        }
        return false;
    }

    public void setColor() {
        this.setBackground(ResManager.getColor("NewsBarBGColor"));
        searchP.setBackground(ResManager.getColor("NewsBarBGColor"));
        enSearchP.setBackground(ResManager.getColor("NewsBarBGColor"));
        keyWordJl.setForeground(ResManager.getColor("NewsScreen.Text"));
        keyWordExJl.setForeground(ResManager.getColor("ContentNReadyColor"));
        searchJl.setForeground(ResManager.getColor("NewsScreen.Text"));
        searchTimeJl.setForeground(ResManager.getColor("NewsScreen.Text"));
        toJl.setForeground(ResManager.getColor("NewsScreen.Text"));
        keyWordJf.setBackground(Color.WHITE);

        allJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        chiJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        resultJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        researchJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        econJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        comnewsJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        warrJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        etfJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        forexJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        ipoJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        rumourJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        chiJrb.setBackground(ResManager.getColor("NewsBarBGColor"));
        engJrb.setBackground(ResManager.getColor("NewsBarBGColor"));
        searchJb.setBackground(ResManager.getColor("NewsBarBGColor"));
        resetJb.setBackground(ResManager.getColor("NewsBarBGColor"));

        enAllJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        enChiJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        enBlockJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        enResultJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        enResearchJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        enComNewsJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        enMacroJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        enIPOJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        enETFJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        enWarrJcb.setBackground(ResManager.getColor("NewsBarBGColor"));
        enForexJcb.setBackground(ResManager.getColor("NewsBarBGColor"));

        startJcb.setBackground(Color.WHITE);
        endJcb.setBackground(Color.WHITE);

        allJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        chiJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        resultJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        researchJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        econJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        comnewsJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        warrJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        etfJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        forexJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        ipoJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        rumourJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        enAllJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        enChiJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        enBlockJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        enResultJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        enResearchJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        enComNewsJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        enMacroJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        enIPOJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        enETFJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        enWarrJcb.setForeground(ResManager.getColor("NewsScreen.Text"));
        enForexJcb.setForeground(ResManager.getColor("NewsScreen.Text"));

        contentJl.setForeground(ResManager.getColor("NewsScreen.Text"));
        chiJrb.setForeground(ResManager.getColor("NewsScreen.Text"));
        engJrb.setForeground(ResManager.getColor("NewsScreen.Text"));
        searchJb.setForeground(ResManager.getColor("NewsScreen.Text"));
        resetJb.setForeground(ResManager.getColor("NewsScreen.Text"));

    }

    public void setFont() {
        keyWordJl.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
        keyWordExJl.setFont(ResManager.getFont("TooptipFont",autoResizeRatio));
        searchJl.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
        searchTimeJl.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
        toJl.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));



        allJcb.setFont(ResManager.getFont("CodeKeywordFont",ResManager.TC,autoResizeRatio));
        
        chiJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.TC,autoResizeRatio));
      
        resultJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.TC,autoResizeRatio));
        
        researchJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.TC,autoResizeRatio));
      
        econJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.TC,autoResizeRatio));
        
        comnewsJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.TC,autoResizeRatio));
      
        warrJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.TC,autoResizeRatio));
       
        etfJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.TC,autoResizeRatio));
       
        forexJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.TC,autoResizeRatio));
        
        ipoJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.TC,autoResizeRatio));
       
        rumourJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.TC,autoResizeRatio));
        
        enAllJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.ENG,autoResizeRatio));
       
        enChiJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.ENG,autoResizeRatio));
     
        enBlockJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.ENG,autoResizeRatio));
       
        enResultJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.ENG,autoResizeRatio));
      
        enResearchJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.ENG,autoResizeRatio));
        
        enComNewsJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.ENG,autoResizeRatio));
      
        enMacroJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.ENG,autoResizeRatio));
       
        enIPOJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.ENG,autoResizeRatio));
        
        enETFJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.ENG,autoResizeRatio));
       
        enWarrJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.ENG,autoResizeRatio));
       
        enForexJcb.setFont(ResManager.getFont("CodeKeywordFont", ResManager.ENG,autoResizeRatio));
        

        contentJl.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
        chiJrb.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
        engJrb.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
        searchJb.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
        resetJb.setFont(ResManager.getFont("CodeKeywordFont",autoResizeRatio));
    }

    public void setText() {
        keyWordJl.setText(ResManager.getText("NewsScreen.CodeAndKey"));
        keyWordExJl.setText(ResManager.getText("NewsScreen.KeyWordToolTips"));
        searchJl.setText(ResManager.getText("NewsScreen.SearchCategory"));
        searchTimeJl.setText(ResManager.getText("NewsScreen.SearchTime"));
        toJl.setText(ResManager.getText("NewsScreen.To"));

        // resultJcb.setText(ResManager.getText("NewsScreen.ResultAnn"));
        // researchJcb.setText(ResManager.getText("NewsScreen.ResearchRep"));
        // econJcb.setText(ResManager.getText("NewsScreen.MacroEconomy"));
        // comnewsJcb.setText(ResManager.getText("NewsScreen.CompanyNews"));
        // warrJcb.setText(ResManager.getText("NewsScreen.Warr"));
        // etfJcb.setText(ResManager.getText("NewsScreen.ETF"));
        // forexJcb.setText(ResManager.getText("NewsScreen.Forex"));
        // ipoJcb.setText(ResManager.getText("NewsScreen.IPO"));
        // rumourJcb.setText(ResManager.getText("NewsScreen.Rumours"));
        // searchJb.setText(ResManager.getText("NewsScreen.Search"));
        // resetJb.setText(ResManager.getText("NewsScreen.Reset"));
        allJcb.setText(ResManager.getText("NewsScreen.All", ResManager.TC));
        chiJcb.setText(ResManager.getText("NewsScreen.ChinaNews", ResManager.TC));
        resultJcb.setText(NewsStorage.RESULT_AN);
        researchJcb.setText(NewsStorage.RESEARCH_RE);
        econJcb.setText(NewsStorage.MACRO_ECON);
        comnewsJcb.setText(NewsStorage.COMPANY_NEWS);
        warrJcb.setText(NewsStorage.WARRANT_NEWS);
        etfJcb.setText(NewsStorage.ETF_SEARCH);
        forexJcb.setText(NewsStorage.FOREX_METALS);
        ipoJcb.setText(NewsStorage.IPO);
        rumourJcb.setText(NewsStorage.RUMOUR);

        enAllJcb.setText(ResManager.getText("NewsScreen.All", ResManager.ENG));
        enChiJcb.setText(ResManager.getText("NewsScreen.ChinaNews", ResManager.ENG));
        enBlockJcb.setText(NewsStorage.EN_BLOCK_TRADE);
        enResultJcb.setText(NewsStorage.EN_RESULT_AN);
        enResearchJcb.setText(NewsStorage.EN_RESEARCH_RE);
        enComNewsJcb.setText(NewsStorage.EN_COMPANY_NEWS);
        enMacroJcb.setText(NewsStorage.EN_MACRO_ECON);
        enIPOJcb.setText(NewsStorage.EN_IPO);
        enETFJcb.setText(NewsStorage.EN_ETF);
        enWarrJcb.setText(NewsStorage.EN_WARRANT_CBBC);
        enForexJcb.setText(NewsStorage.EN_FOREX_METALS);

        contentJl.setText(ResManager.getText("NewsScreen.Content"));
        chiJrb.setText(ResManager.getText("NewsScreen.Chi_Content"));
        engJrb.setText(ResManager.getText("NewsScreen.Eng_Content"));
        searchJb.setText(ResManager.getText("NewsScreen.Search"));
        resetJb.setText(ResManager.getText("NewsScreen.Reset"));
    }

    public void addAllSelect() {
        addAllChiSelect();
        addAllEngSelect();
    }

    public void addAllChiSelect() {
        // allJcb.setSelected(true);
        if (!chiJcb.isSelected())
            chiJcb.setSelected(true);
        if (!resultJcb.isSelected())
            resultJcb.setSelected(true);
        if (!researchJcb.isSelected())
            researchJcb.setSelected(true);
        if (!econJcb.isSelected())
            econJcb.setSelected(true);
        if (!comnewsJcb.isSelected())
            comnewsJcb.setSelected(true);
        if (!warrJcb.isSelected())
            warrJcb.setSelected(true);
        if (!etfJcb.isSelected())
            etfJcb.setSelected(true);
        if (!forexJcb.isSelected())
            forexJcb.setSelected(true);
        if (!ipoJcb.isSelected())
            ipoJcb.setSelected(true);
        if (!rumourJcb.isSelected())
            rumourJcb.setSelected(true);
    }

    public void addAllEngSelect() {
        if (!enChiJcb.isSelected())
            enChiJcb.setSelected(true);
        if (!enBlockJcb.isSelected())
            enBlockJcb.setSelected(true);
        if (!enResultJcb.isSelected())
            enResultJcb.setSelected(true);
        if (!enResearchJcb.isSelected())
            enResearchJcb.setSelected(true);
        if (!enComNewsJcb.isSelected())
            enComNewsJcb.setSelected(true);
        if (!enMacroJcb.isSelected())
            enMacroJcb.setSelected(true);
        if (!enIPOJcb.isSelected())
            enIPOJcb.setSelected(true);
        if (!enETFJcb.isSelected())
            enETFJcb.setSelected(true);
        if (!enWarrJcb.isSelected())
            enWarrJcb.setSelected(true);
        if (!enForexJcb.isSelected())
            enForexJcb.setSelected(true);

    }

    // When all is selected, all the jcombobox will be removed including all.
    public void removeAllSelect() {
        removeAllChiSelect();
        removeAllEngSelect();
    }

    public void removeAllChiSelect() {
        // allJcb.setSelected(false);
        if (allJcb.isSelected())
            allJcb.setSelected(false);
        if (chiJcb.isSelected())
            chiJcb.setSelected(false);
        if (resultJcb.isSelected())
            resultJcb.setSelected(false);
        if (researchJcb.isSelected())
            researchJcb.setSelected(false);
        if (econJcb.isSelected())
            econJcb.setSelected(false);
        if (comnewsJcb.isSelected())
            comnewsJcb.setSelected(false);
        if (warrJcb.isSelected())
            warrJcb.setSelected(false);
        if (etfJcb.isSelected())
            etfJcb.setSelected(false);
        if (forexJcb.isSelected())
            forexJcb.setSelected(false);
        if (ipoJcb.isSelected())
            ipoJcb.setSelected(false);
        if (rumourJcb.isSelected())
            rumourJcb.setSelected(false);
    }

    public void removeAllEngSelect() {
        if (enAllJcb.isSelected())
            enAllJcb.setSelected(false);
        if (enChiJcb.isSelected())
            enChiJcb.setSelected(false);
        if (enBlockJcb.isSelected())
            enBlockJcb.setSelected(false);
        if (enResultJcb.isSelected())
            enResultJcb.setSelected(false);
        if (enResearchJcb.isSelected())
            enResearchJcb.setSelected(false);
        if (enComNewsJcb.isSelected())
            enComNewsJcb.setSelected(false);
        if (enMacroJcb.isSelected())
            enMacroJcb.setSelected(false);
        if (enIPOJcb.isSelected())
            enIPOJcb.setSelected(false);
        if (enETFJcb.isSelected())
            enETFJcb.setSelected(false);
        if (enWarrJcb.isSelected())
            enWarrJcb.setSelected(false);
        if (enForexJcb.isSelected())
            enForexJcb.setSelected(false);

    }

    // Just remove the allJcombobox
    public void removeAllFun() {
        removeAllChiFun();
        removeAllEngFun();
    }

    public void removeAllChiFun() {
        if (allJcb.isSelected()) {
            allJcb.setSelected(false);
        }
    }

    public void removeAllEngFun() {
        if (enAllJcb.isSelected()) {
            enAllJcb.setSelected(false);
        }
    }

    public void setCategoryVisable(boolean searchChi) {
        if (searchChi) {
            this.searchP.setVisible(true);
            this.enSearchP.setVisible(false);
        } else {
            this.enSearchP.setVisible(true);
            this.searchP.setVisible(false);
        }

    }
}
