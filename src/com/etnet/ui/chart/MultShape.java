package com.etnet.ui.chart;

import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.PathIterator;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class MultShape implements Shape {

    List<Shape> shapeList;
    public int currentIndex = -1;

    public MultShape() {
        shapeList = new ArrayList<Shape>();
    }

    public void add(Shape e) {
        shapeList.add(e);
    }

    public boolean contains(Point2D p) {
        Iterator<Shape> shapes = shapeList.iterator();
        while (shapes.hasNext()) {
            Shape shape = shapes.next();
            if (shape.contains(p)) {
                return true;
            }
        }
        return false;
    }

    public boolean contains(Rectangle2D r) {
        Iterator<Shape> shapes = shapeList.iterator();
        while (shapes.hasNext()) {
            Shape shape = shapes.next();
            if (shape.contains(r)) {
                return true;
            }
        }
        return false;
    }

    public boolean contains_bak(double x, double y) {
        Iterator<Shape> shapes = shapeList.iterator();
        while (shapes.hasNext()) {
            Shape shape = shapes.next();
            if (shape.contains(x, y)) {
                return true;
            }
        }
        return false;
    }

    public boolean contains(double x, double y) {
    	this.currentIndex = -1;
    	for(int index = 0; index < shapeList.size(); index++) {
    		Shape shape = shapeList.get(index);
            if (shape.contains(x, y)) {
            	this.currentIndex = index;
            	return true;
            }
    	}
    	return false;
    }
    public boolean contains(double x, double y, double w, double h) {
        Iterator<Shape> shapes = shapeList.iterator();
        while (shapes.hasNext()) {
            Shape shape = shapes.next();
            if (shape.contains(x, y, w, h)) {
                return true;
            }
        }
        return false;
    }

    public Rectangle getBounds() {
        Rectangle rectangel = new Rectangle();
        Iterator<Shape> shapes = shapeList.iterator();
        while (shapes.hasNext()) {
            Shape shape = shapes.next();
            Rectangle.union(rectangel, shape.getBounds(), rectangel);
        }
        return rectangel;
    }

    public Rectangle2D getBounds2D() {
        Rectangle rectangel = new Rectangle();
        Iterator<Shape> shapes = shapeList.iterator();
        while (shapes.hasNext()) {
            Shape shape = shapes.next();
            Rectangle.union(rectangel, shape.getBounds2D(), rectangel);
        }
        return rectangel;
    }

    /**
     * This method has no implement, it will return null forever.
     * 
     * @deprecated
     */
    public PathIterator getPathIterator(AffineTransform at) {
        return null;
    }

    /**
     * This method has no implement, it will return null forever.
     * 
     * @deprecated
     */
    public PathIterator getPathIterator(AffineTransform at, double flatness) {
        return null;
    }

    public boolean intersects(Rectangle2D r) {
        Iterator<Shape> shapes = shapeList.iterator();
        while (shapes.hasNext()) {
            Shape shape = shapes.next();
            if (shape.intersects(r)) {
                return true;
            }
        }
        return false;
    }

    public boolean intersects(double x, double y, double w, double h) {
        Iterator<Shape> shapes = shapeList.iterator();
        while (shapes.hasNext()) {
            Shape shape = shapes.next();
            if (shape.intersects(x, y, w, h)) {
                return true;
            }
        }
        return false;
    }

}
