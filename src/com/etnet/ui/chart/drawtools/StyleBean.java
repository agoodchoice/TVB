package com.etnet.ui.chart.drawtools;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Paint;
import java.awt.Stroke;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;

import org.jfree.io.SerialUtilities;

import com.etnet.ui.ResManager;
import com.etnet.ui.chart.tvchart.TVDynamicTabController;

public class StyleBean implements java.io.Serializable {
	public Font font = new Font("SansSerif", Font.PLAIN, 12);
	public String calssID = "CalssID";
	public Integer colorTheme = ResManager.DARK_COLOR_STYLE;
	public Integer width = 1;
	transient public Paint paint = Color.RED;
	transient public Paint bgOrFill = null;
	transient public BasicStroke stroke = new BasicStroke(1.0f);
	transient private static final String file = TVDynamicTabController.TVB_SAVE_BASE_PATH + "allAnnonation.cfg";
	
	// color Theme, Annotion class ID,  StyleBean
	transient static private HashMap<Integer, HashMap<String, StyleBean>> allDrawCfg = null;
    
	public StyleBean() {
		
	}
	
	public StyleBean(String calssID, Integer width) {
		this.calssID = calssID;
		this.width = width;
	}

	public static void clearStyle(StyleBean style) {
		  if (allDrawCfg == null) {
			  allDrawCfg = new HashMap<Integer, HashMap<String, StyleBean>>();
		  }
		  
		  HashMap<String, StyleBean> map  = allDrawCfg.get(style.colorTheme);
		  if(map == null) {
			  map = new HashMap<String, StyleBean>();
			  allDrawCfg.put(style.colorTheme, map);
		  }
		  
		  map.put(style.calssID, null);
		  StyleBean.saveAllDrawCfg();
	}

	
	public static void saveStyle(StyleBean style) {
		  if (allDrawCfg == null) {
			  allDrawCfg = new HashMap<Integer, HashMap<String, StyleBean>>();
		  }
		  
		  HashMap<String, StyleBean> map  = allDrawCfg.get(style.colorTheme);
		  if(map == null) {
			  map = new HashMap<String, StyleBean>();
			  allDrawCfg.put(style.colorTheme, map);
		  }
		  
		  map.put(style.calssID, style);
		  StyleBean.saveAllDrawCfg();
	}
	
    public static void loadAllDrawCfg() {
        if (allDrawCfg == null) {
           // String path = ChartFileUtil.getPathUnderUserDir(ChartAnnoFile.MultiChartCfgDir, "allAnnonation.cfg");
            allDrawCfg = ChartFileUtil.loadSerial(file);
        }

        if (allDrawCfg == null) {
            allDrawCfg = new HashMap<Integer, HashMap<String, StyleBean>>();
        }
    }

    public static void saveAllDrawCfg() {
       // String path = ChartFileUtil.getPathUnderUserDir(ChartAnnoFile.MultiChartCfgDir, "allAnnonation.cfg");
        ChartFileUtil.saveSerial(file, allDrawCfg);
    }

    
    public static StyleBean getDrawCfg(String annonationCalssID, Integer colorTheme) {
        if (allDrawCfg == null) {
            loadAllDrawCfg();
        }

        StyleBean retVal = null;
        // ColorType theme = ChartResourceHandler.getColor();
        HashMap<String, StyleBean> themeMap = allDrawCfg.get(colorTheme);
        
        if (themeMap != null) {
            retVal = themeMap.get(annonationCalssID);
        }

        return retVal;
    }
    
    
    private void writeObject(ObjectOutputStream stream) throws IOException {
        stream.defaultWriteObject();

        writePaint(paint, stream);
        writePaint(bgOrFill, stream);
        writeStroke(stroke, stream);
    }

    private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException {
        // super.readObject(stream);
        // stream.defaultReadObject();

        stream.defaultReadObject();
        // bgOrFill = SerialUtilities.readPaint(stream);
        // stroke = (java.awt.BasicStroke)
        // SerialUtilities.readStroke(stream);
        paint = readPaint(stream);
        bgOrFill = readPaint(stream);
        stroke = (java.awt.BasicStroke) readStroke(stream);
    }

    public static boolean isSerializable(final Class c) {
        return (Serializable.class.isAssignableFrom(c));
    }
    
    public static Paint readPaint(final ObjectInputStream stream) throws IOException, ClassNotFoundException {

        if (stream == null) {
            throw new IllegalArgumentException("Null 'stream' argument.");
        }
        Paint result = null;
        final boolean isNull = stream.readBoolean();
        if (!isNull) {
            final Class c = (Class) stream.readObject();
            if (isSerializable(c)) {
                result = (Paint) stream.readObject();
            } else if (c.equals(GradientPaint.class)) {
                final float x1 = stream.readFloat();
                final float y1 = stream.readFloat();
                final Color c1 = (Color) stream.readObject();
                final float x2 = stream.readFloat();
                final float y2 = stream.readFloat();
                final Color c2 = (Color) stream.readObject();
                final boolean isCyclic = stream.readBoolean();
                result = new GradientPaint(x1, y1, c1, x2, y2, c2, isCyclic);
            }
        }
        return result;

    }

    /**
     * Serialises a <code>Paint</code> object.
     * 
     * @param paint
     *            the paint object (<code>null</code> permitted).
     * @param stream
     *            the output stream (<code>null</code> not permitted).
     * @throws IOException
     *             if there is an I/O error.
     */
    public static void writePaint(final Paint paint, final ObjectOutputStream stream) throws IOException {

        if (stream == null) {
            throw new IllegalArgumentException("Null 'stream' argument.");
        }
        if (paint != null) {
            stream.writeBoolean(false);
            stream.writeObject(paint.getClass());
            if (paint instanceof Serializable) {
                stream.writeObject(paint);
            } else if (paint instanceof GradientPaint) {
                final GradientPaint gp = (GradientPaint) paint;
                stream.writeFloat((float) gp.getPoint1().getX());
                stream.writeFloat((float) gp.getPoint1().getY());
                stream.writeObject(gp.getColor1());
                stream.writeFloat((float) gp.getPoint2().getX());
                stream.writeFloat((float) gp.getPoint2().getY());
                stream.writeObject(gp.getColor2());
                stream.writeBoolean(gp.isCyclic());
            }
        } else {
            stream.writeBoolean(true);
        }

    }

    /**
     * Reads a <code>Stroke</code> object that has been serialised by the
     * {@link SerialUtilities#writeStroke(Stroke, ObjectOutputStream)} method.
     * 
     * @param stream
     *            the input stream (<code>null</code> not permitted).
     * @return The stroke object (possibly <code>null</code>).
     * @throws IOException
     *             if there is an I/O problem.
     * @throws ClassNotFoundException
     *             if there is a problem loading a class.
     */
    public static Stroke readStroke(final ObjectInputStream stream) throws IOException, ClassNotFoundException {

        if (stream == null) {
            throw new IllegalArgumentException("Null 'stream' argument.");
        }
        Stroke result = null;
        final boolean isNull = stream.readBoolean();
        if (!isNull) {
            final Class c = (Class) stream.readObject();
            if (c.equals(BasicStroke.class)) {
                final float width = stream.readFloat();
                final int cap = stream.readInt();
                final int join = stream.readInt();
                final float miterLimit = stream.readFloat();
                final float[] dash = (float[]) stream.readObject();
                final float dashPhase = stream.readFloat();
                result = new BasicStroke(width, cap, join, miterLimit, dash, dashPhase);
            } else {
                result = (Stroke) stream.readObject();
            }
        }
        return result;

    }

    /**
     * Serialises a <code>Stroke</code> object. This code handles the <code>BasicStroke</code> class which is the only
     * <code>Stroke</code> implementation provided by the JDK (and isn't directly <code>Serializable</code>).
     * 
     * @param stroke
     *            the stroke object (<code>null</code> permitted).
     * @param stream
     *            the output stream (<code>null</code> not permitted).
     * @throws IOException
     *             if there is an I/O error.
     */
    public static void writeStroke(final Stroke stroke, final ObjectOutputStream stream) throws IOException {

        if (stream == null) {
            throw new IllegalArgumentException("Null 'stream' argument.");
        }
        if (stroke != null) {
            stream.writeBoolean(false);
            if (stroke instanceof BasicStroke) {
                final BasicStroke s = (BasicStroke) stroke;
                stream.writeObject(BasicStroke.class);
                stream.writeFloat(s.getLineWidth());
                stream.writeInt(s.getEndCap());
                stream.writeInt(s.getLineJoin());
                stream.writeFloat(s.getMiterLimit());
                stream.writeObject(s.getDashArray());
                stream.writeFloat(s.getDashPhase());
            } else {
                stream.writeObject(stroke.getClass());
                stream.writeObject(stroke);
            }
        } else {
            stream.writeBoolean(true);
        }
    }
}
