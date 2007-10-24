/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 *
 */
package br.ufmg.dees.insane.draw;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.util.Vector;

/**
 * This class represents a draw of a circle.
 * 
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 04/07/2007
 * @version 03/10/2007
 */
public class CircleDraw extends Draw{

    private Point center;
    private Point pStart;
    private Point[] drawPoints;
    private Color color;
    private float width;	

//    /** The default constructor. */
//    public CircleDraw(){
//    }
//
//    /**
//     * This constructor receives three parameters:
//     * 
//     * @param c: the center of the circle;
//     * @param ps: the start point;
//     * @param obj: the object that this class represents.
//     */
//    public CircleDraw(Point c, Point ps, Object represents){
//        this.setLocation(c);
//        this.center = c;
//        this.pStart = ps;
//        this.setRepresents(represents);
//    }

    /**
     * This constructor receives four parameters:
     * 
     * @param c: the center of the circle;
     * @param ps: the start point;
     * @param Point[]: a array of the auxiliar points.
     * @param obj: the object that this class represents.
     */
    public CircleDraw(Point c, Point ps, Point[] auxPoints, Object represents){
        this.setLocation(c);
        this.center = c;
        this.pStart = ps;
        drawPoints = new Point[auxPoints.length];
        this.drawPoints = auxPoints;
        this.setRepresents(represents);
    }

    /** Returns the center of the circle. */
    public Point getCenter(){
        return this.center;
    }

    /** Returns the radius of the circle. */
    public Point getPStart(){
        return this.pStart;
    }

    /** Returns the drawPoints variable. */
    public Point[] getDrawPoints(){
        return this.drawPoints;
    }

    /** Returns the shape. */
    @Override
    public Vector<Object> getShapes(){
        return null;
    }

    /**
     * Draws in a given Graphics.
     * 
     * @see java.awt.Graphics
     */
    @Override
    public void draw(Graphics2D g2){
        this.drawCircle(g2);

        Color currentColor = g2.getColor();

        if(isSelected()){
            this.setColor(new Color(255, 0, 0));
            this.drawCircle(g2);
        }

        g2.setColor(currentColor);
    }

    /** Draw a circle with line segments. */
    private void drawCircle(Graphics2D g2){
        GeneralPath gPath = new GeneralPath();
        gPath.moveTo(pStart.x, pStart.y);
        gPath.lineTo(drawPoints[0].x, drawPoints[0].y);
        for(int i = 0;i < drawPoints.length;i++){
            if(i != drawPoints.length - 1){
                gPath.lineTo(drawPoints[i + 1].x, drawPoints[i + 1].y);
            }else{
                gPath.closePath();
            }
        }
        g2.setStroke(new BasicStroke(this.width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(color);
        g2.draw(gPath);
    }

//    /**
//     * Draws in a given Graphics.
//     * 
//     * @see java.awt.Graphics
//     */
//    public void draw2(Graphics2D g2){
//        double a = Math.pow(pStart.x - center.x, 2);
//        double b = Math.pow(pStart.y - center.y, 2);
//        double sum = a + b;
//        int radius = (int)Math.sqrt(sum);
//
//        int centreX = center.x;
//        int centreY = center.y;
//
//        int param = 3 - 2 * radius;
//
//        int x = 0;
//        int y = radius;
//        drawCircleOctant(g2, x, y, centreX, centreY, 1);
//        drawCircleOctant(g2, x, y, centreX, centreY, 2);
//        drawCircleOctant(g2, x, y, centreX, centreY, 4);
//        drawCircleOctant(g2, x, y, centreX, centreY, 7);
//        while(x <= y){
//            if(param < 0){
//                param += 4 * x + 6;
//                x++;
//            }else{
//                param += 4 * (x - y) + 10;
//                x++;
//                y--;
//            }
//            for(int i = 1;i < 9;i++){
//                drawCircleOctant(g2, x, y, centreX, centreY, i);
//            }
//        }
//
//        Color currentColor = g2.getColor();
//
//        if(isSelected()){
//            g2.setColor(new Color(255, 0, 0));
//            double w, h;
//            if(pStart.getX() != center.getX()){
//                w = Math.abs((pStart.getX() - this.center.getX())) * 2;
//                h = w;
//            }else{
//                h = Math.abs((pStart.getY() - this.center.getY())) * 2;
//                w = h;
//            }
//            double xo = this.center.getX() - w / 2;
//            double yo = this.center.getY() - h / 2;
//            g2.draw(new Ellipse2D.Double(xo, yo, w, h));
//        }
//
//        g2.setColor(currentColor);
//    }

//    /** Draw the circle octant. */
//    private void drawCircleOctant(Graphics2D g2, int x, int y, int centreX, int centreY, int octant){
//        switch(octant){
//            case 1: {
//                g2.drawLine(y + centreX, x + centreY, y + centreX, x + centreY);
//                break;
//            }
//            case 2: {
//                g2.drawLine(x + centreX, y + centreY, x + centreX, y + centreY);
//                break;
//            }
//            case 3: {
//                g2.drawLine(-x + centreX, y + centreY, -x + centreX, y + centreY);
//                break;
//            }
//            case 4: {
//                g2.drawLine(-y + centreX, x + centreY, -y + centreX, x + centreY);
//                break;
//            }
//            case 5: {
//                g2.drawLine(-y + centreX, -x + centreY, -y + centreX, -x + centreY);
//                break;
//            }
//            case 6: {
//                g2.drawLine(-x + centreX, -y + centreY, -x + centreX, -y + centreY);
//                break;
//            }
//            case 7: {
//                g2.drawLine(x + centreX, -y + centreY, x + centreX, -y + centreY);
//                break;
//            }
//            case 8: {
//                g2.drawLine(y + centreX, -x + centreY, y + centreX, -x + centreY);
//                break;
//            }
//        }
//    }

    /**
     * Returns the draw bounds in device units.
     * 
     * @return the draw bounds
     */
    @Override
    public Rectangle getBounds(){
        double a = Math.pow(pStart.x - center.x, 2);
        double b = Math.pow(pStart.y - center.y, 2);
        double sum = a + b;
        int w = (int)Math.sqrt(sum);
        int h = w;
        int x = this.center.x - w / 2;
        int y = this.center.y - h / 2;

        Rectangle rect = new Rectangle(x, y, w, h);

        return rect.getBounds();
    }

    /**
     * Verify if the point p is inside of the circle.
     * 
     * @return true or false
     */
    @Override
    public boolean contains(Point p){
        double w, h;

        double a = Math.pow(pStart.x - center.x, 2);
        double b = Math.pow(pStart.y - center.y, 2);
        double sum = a + b;
        w = Math.sqrt(sum);
        h = w;

        double x = this.center.getX() - w / 2;
        double y = this.center.getY() - h / 2;

        Ellipse2D shape = new Ellipse2D.Double(x, y, w, h);
        return shape.contains(p);
    }
    
//  ****************************************************************************	
    
	public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public float getWidth() {
        return width;
    }

    public void setWidth(float width) {
        this.width = width;
    }
    
//  ****************************************************************************    
}//End Of This Class
