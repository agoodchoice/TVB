package com.etnet.ui.util;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;

import javax.swing.RepaintManager;

public class PrintUtilities implements Printable {
    private Component componentToBePrinted;

    public static void printComponent(final Component c) {
        // Thread t = new Thread(new Runnable() {
        // public void run() {
        new PrintUtilities(c).print();
        // }
        // });
        // t.start();
    }

    public PrintUtilities(Component componentToBePrinted) {
        this.componentToBePrinted = componentToBePrinted;
    }

    public void print() {
        PrinterJob printJob = PrinterJob.getPrinterJob();
        PageFormat pageFormat = printJob.defaultPage();

        pageFormat.setOrientation(PageFormat.LANDSCAPE);
        Paper p = new Paper();
        p.setSize(590, 840);
        p.setImageableArea(10, 10, 580, 820);
        pageFormat.setPaper(p);
        //	       
        printJob.setPrintable(this, pageFormat);

        if (printJob.printDialog())
            try {
                // System.out.println("Calling PrintJob.print()");
                printJob.print();
                // System.out.println("End PrintJob.print()");
            } catch (PrinterException pe) {
                System.out.println("Error printing: " + pe);
            }
    }

    public int print(Graphics g, PageFormat pf, int pageIndex) {
        int response = NO_SUCH_PAGE;

        Graphics2D g2 = (Graphics2D) g;

        // for faster printing, turn off double buffering
        // disableDoubleBuffering(componentToBePrinted);

        Dimension d = componentToBePrinted.getSize();
        // get size of document
        double panelWidth = d.width;
        // width in pixels
        double panelHeight = d.height;
        // height in pixels
        double pageHeight = pf.getImageableHeight();
        // height of printer page
        double pageWidth = pf.getImageableWidth();
        // width of printer page
        double widthScale = pageWidth / panelWidth;
        double heightScale = pageHeight / panelHeight;
        double scale = Math.min(widthScale, heightScale);

        // int totalNumPages = (int) Math.ceil(scale * panelHeight / pageHeight);

        // make sure not print empty pages
        if (pageIndex >= 1) {
            response = NO_SUCH_PAGE;

        } else {
            // shift Graphic to line up with beginning of print-imageable region
            g2.translate(pf.getImageableX(), pf.getImageableY());

            // shift Graphic to line up with beginning of next page to print
            g2.translate(0f, -pageIndex * pageHeight);

            // scale the page so the width fits...
            g2.scale(scale, scale);

            componentToBePrinted.paint(g2);
            // repaint the page for printing
            // enableDoubleBuffering(componentToBePrinted);

            response = Printable.PAGE_EXISTS;

        }
        return response;
    }

    public static void disableDoubleBuffering(Component c) {
        RepaintManager currentManager = RepaintManager.currentManager(c);
        currentManager.setDoubleBufferingEnabled(false);
    }

    public static void enableDoubleBuffering(Component c) {
        RepaintManager currentManager = RepaintManager.currentManager(c);
        currentManager.setDoubleBufferingEnabled(true);
    }
}
