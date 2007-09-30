/*
 * INSANE - Interactive Structural Analysis Environment
 * 
 * Copyright (C) 2003-2005 Universidade Federal de Minas Gerais Escola de Engenharia Departamento de
 * Engenharia de Estruturas
 * 
 * Author's email : insane@dees.ufmg.br Author's website : http://www.dees.ufmg.br/insane
 * 
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA
 * 02111-1307, USA.
 */
package br.ufmg.dees.insane.draw;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Stroke;
import java.util.ArrayList;
import java.util.Vector;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * @author Samuel Silva Penna
 *
 */
public class ElementDraw extends Draw{

    private Polygon shape;
    private ArrayList<IPoint3d> points;
    private boolean isBoundaryOn = true;
    private boolean isFillOn = false;
    public static final byte NONE = 1;
    public static final byte TRANSPARENT = 2;
    public static final byte OPAQUE = 3;
    private byte fillType = 2;
    private float intensity = 0.5f;
    private Float lineWidth = 1.5f;
    private Color faceColor = Color.YELLOW;
    private Color fillColor = Color.RED;

    public ElementDraw(ArrayList<IPoint3d> points, IView view, Object represents){
        this.points = points;
        this.setView(view);
        this.setRepresents(represents);
    }

    public boolean equals(Object obj){
        return false;
    }

    public Vector<Object> getShapes(){
        return null;
    }

    public double getAngle(){
        double theta = 0.0;
        return theta;
    }

    /**
     * Draws in a given Graphics.
     * 
     * @see java.awt.Graphics
     */
    public void draw(Graphics2D g2){
        shape = new Polygon();

        shape = new Polygon();
        for(int j = 0;j < points.size();j++){
            Point p = this.transform(points.get(j));
            shape.addPoint(p.x, p.y);
        }

        switch(this.fillType){
            case NONE: {
                break;
            }
            case TRANSPARENT: {
                Color color = this.fillColor;
                float red = (color.getRed() / 255f);
                float green = (color.getGreen() / 255f);
                float blue = (color.getBlue() / 255f);
                Color trans = new Color(red, green, blue, intensity);
                g2.setPaint(trans);
                g2.setStroke(new BasicStroke(0.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.fill(shape);
                break;
            }
            case OPAQUE: {
                Color color = this.fillColor;
                g2.setPaint(color);
                g2.fill(shape);
                break;
            }
        }
        LineDraw line = new LineDraw();
        if(isBoundaryOn){
            g2.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(faceColor);
            for(int i = 0;i < this.points.size();i++){
                if(i != this.points.size() - 1){
                    line = new LineDraw(points.get(i), points.get(i + 1), this.getView(), null);
                }else if(i == this.points.size() - 1){
                    line = new LineDraw(points.get(i), points.get(0), this.getView(), null);
                }
                line.draw(g2);
            }
        }
        Stroke currentStroke = g2.getStroke();

        if(isSelected()){
            selectedDraw(g2);
        }
        g2.setStroke(currentStroke);
    }

    private void selectedDraw(Graphics2D g2){
        shape = new Polygon();
        for(int j = 0;j < points.size();j++){
            Point p = this.transform(points.get(j));
            shape.addPoint(p.x, p.y);
        }
        Color trans = new Color(0.0f, 1.0f, 1.0f, 0.5f);
        g2.setPaint(trans);
        g2.fill(shape);
        g2.draw(shape);

        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(0.0f, 1.0f, 1.0f));
        LineDraw line = new LineDraw();
        if(isBoundaryOn){
            g2.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(0.0f, 1.0f, 1.0f));
            for(int i = 0;i < this.points.size();i++){
                if(i != this.points.size() - 1){
                    line = new LineDraw(points.get(i), points.get(i + 1), this.getView(), null);
                }else if(i == this.points.size() - 1){
                    line = new LineDraw(points.get(i), points.get(0), this.getView(), null);
                }
                line.draw(g2);
            }
        }

    }

    /**
     * Returns the draw bounds in device units.
     * 
     * @return the draw bounds
     */
    public Rectangle getBounds(){
        return shape.getBounds();
    }

    public boolean contains(Point p){
        return pointInPolygon(p);
     }
    
    /**
     * Stolen from http://wwwisg.cs.uni-magdeburg.de/graphik/algdat/dateien/winter/
     */
    private boolean pointInPolygon(Point p) {
    	int number = 0;
    	int i = shape.npoints - 1;	// "previously" Index
    	int j;						// "actual" Index

    	for(j=0; j < shape.npoints; j++) {
    		if(Steigungs(p.x, p.y, shape.xpoints[i], shape.ypoints[i],
    				shape.xpoints[j], shape.ypoints[j]))
    			++number;

    		i = j;
    	}

    	return (number % 2) == 1;	// liegt drin wenn ungerade Anzahl von Schnitten 
    }
     
    /**
     * Stolen from http://wwwisg.cs.uni-magdeburg.de/graphik/algdat/dateien/winter/
     */
    private boolean Steigungs(int x, int y, int xa, int ya, int xe, int ye) {
    	double schnitt_x;
    	xa -= x; ya -= y;
    	xe -= x; ye -= y;

    	if ((ye>0 && ya<=0) || (ye<=0 && ya>0)) {
    		schnitt_x = (xe * ya - xa * ye) / (double)(ya - ye);
    		return schnitt_x > 0;
    	}

    	return false;
    }

    public Color getFaceColor(){
        return faceColor;
    }

    public void setFaceColor(Color faceColor){
        this.faceColor = faceColor;
    }

    public Color getFillColor(){
        return fillColor;
    }

    public void setFillColor(Color fillColor){
        this.fillColor = fillColor;
    }

    public byte getFillType(){
        return fillType;
    }

    public void setFillType(byte fillType){
        this.fillType = fillType;
    }

    public float getIntensity(){
        return intensity;
    }

    public void setIntensity(float intensity){
        this.intensity = intensity;
    }

    public boolean isFillOn(){
        return isFillOn;
    }

    public void setFillOn(boolean isFill){
        this.isFillOn = isFill;
    }

    public Float getLineWidth(){
        return lineWidth;
    }

    public void setLineWidth(Float lineWidth){
        this.lineWidth = lineWidth;
    }

    public synchronized ArrayList<IPoint3d> getPoints(){
        return points;
    }

    public synchronized void setPoints(ArrayList<IPoint3d> points){
        this.points.clear();
        this.points = points;
    }

    public boolean isBoundaryOn(){
        return isBoundaryOn;
    }

    public void setBoundaryOn(boolean isBoundaryOn){
        this.isBoundaryOn = isBoundaryOn;
    }

}// End Of This Class
