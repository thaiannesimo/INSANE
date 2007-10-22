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
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.Stroke;
import java.util.ArrayList;
import java.util.Vector;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.parser.parserValues.Value;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * @author Penna, Samuel
 * @since October 2007
 */
public class ElementLoadDraw extends Draw{

    protected Color loadColor = Color.red;
    protected Value value;
    private ArrayList<Draw> drawList = new ArrayList<Draw>();

    public ElementLoadDraw(Value value, IView view){
	this.value = value;
	this.setView(view);
	this.setRepresents(value);
    }

    public void draw(Graphics2D g){

	String key = value.getLabel();
	double[] minMax = this.findMinMax();

	if(key.equals("Dx")){
	    for(int i=0;i<value.getPoints().size();i++){
		IPoint3d pnt = value.getPoints().get(i);
		FXDS draw = new FXDS(pnt,this.getView());
		if(value.getValues().get(i)>0.0000000001){
		    draw.setScale(value.getValues().get(i)/minMax[1]);
		    drawList.add(draw);
		    if(Math.abs(value.getValues().get(i))>0.0000000001){
			draw.setScale(value.getValues().get(i)/minMax[1]);
			drawList.add(draw);
			if(value.getValues().get(i) > 0){
			    draw.setAngle(0);
			}else if(value.getValues().get(i) < 0){
			    draw.setAngle(Math.PI);
			}
			draw.draw(g);
		    }
		}
	    }
	}
	if(key.equals("Dy")){
	    for(int i=0;i<value.getPoints().size();i++){
		IPoint3d pnt = value.getPoints().get(i);
		FYDS draw = new FYDS(pnt,this.getView());
		if(Math.abs(value.getValues().get(i))>0.0000000001){
		    draw.setScale(value.getValues().get(i)/minMax[1]);
		    drawList.add(draw);
		    if(value.getValues().get(i) > 0){
			draw.setAngle(0);
		    }else if(value.getValues().get(i) < 0){
			draw.setAngle(Math.PI);
		    }
		    draw.draw(g);
		}
	    }
	}
	if(key.equals("Dz")){
	    for(int i=0;i<value.getPoints().size();i++){
		IPoint3d pnt = value.getPoints().get(i);
		FZDS draw = new FZDS(pnt,this.getView());
		if(Math.abs(value.getValues().get(i))>0.0000000001){
		    draw.setScale(value.getValues().get(i)/minMax[1]);
		    drawList.add(draw);
		    if(value.getValues().get(i) > 0){
			draw.setAngle(0);
		    }else if(value.getValues().get(i) < 0){
			draw.setAngle(Math.PI);
		    }
		    draw.draw(g);
		}
	    }
	}



    }

    private double[] findMinMax(){
	double min = value.getValues().get(0);
	double max = value.getValues().get(0);
	for(int i = 0;i < this.value.getValues().size();i++){
	    double comp = this.value.getValues().get(i);
	    if(comp <= min){
		min = comp;
	    }
	    if(comp >= max){
		max = comp;
	    }
	}

	double[] result = {min, max};
	return result;
    }




    @Override
    public Rectangle getBounds() {
	// TODO Auto-generated method stub
	return null;
    }

    @Override
    public Vector<Object> getShapes() {
	// TODO Auto-generated method stub
	return null;
    }

}// end of the NodalLoadDraw class


class FXDS extends Draw{
    protected Color loadColor = Color.red;
    IPoint3d vo;
    IPoint3d vf;
    double scale = 1.0;

    public FXDS(IPoint3d vo, IView view){
	this.vo = vo;
	this.setView(view);
    }

    /**
     * Draws in a given Graphics.
     * 
     * @see java.awt.Graphics
     */
    public void draw(Graphics2D g2){
	// compute the delta value
	IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
	Point auxView = this.getView().getDrawingArea().getViewPoint(aux.x, aux.y);
	Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
	IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea().getWorldPoint(auxView2));
	double delta = 3 * aux2.distance(aux);

	vf = new IPoint3d(vo.x - delta*scale, vo.y, vo.z);
	IPoint3d pw1 = new IPoint3d(vo.x, vo.y, vo.z);
	IPoint3d pw2 = new IPoint3d(vo.x - delta / 5, vo.y + delta / 20, vo.z);
	IPoint3d pw3 = new IPoint3d(vo.x - delta / 5, vo.y - delta / 20, vo.z);
	IPoint3d pw4 = new IPoint3d(vo.x - delta / 5, vo.y, vo.z + delta / 20);
	IPoint3d pw5 = new IPoint3d(vo.x - delta / 5, vo.y, vo.z - delta / 20);
	IPoint3d pw6 = new IPoint3d(vo.x - delta / 5, vo.y, vo.z);

	Point p0 = this.transform(vf);
	Point p1 = this.transform(pw1);
	Point p2 = this.transform(pw2);
	Point p3 = this.transform(pw3);
	Point p4 = this.transform(pw4);
	Point p5 = this.transform(pw5);
	Point p6 = this.transform(pw6);

	g2.rotate(this.getAngle(), p1.x, p1.y);

	int[] x1 = {p1.x, p2.x, p4.x};
	int[] y1 = {p1.y, p2.y, p4.y};
	int[] x2 = {p1.x, p4.x, p3.x};
	int[] y2 = {p1.y, p4.y, p3.y};
	int[] x3 = {p1.x, p3.x, p5.x};
	int[] y3 = {p1.y, p3.y, p5.y};
	int[] x4 = {p1.x, p5.x, p2.x};
	int[] y4 = {p1.y, p5.y, p2.y};
	int[] x5 = {p2.x, p4.x, p3.x, p5.x};
	int[] y5 = {p2.y, p4.y, p3.y, p5.y};
	Shape s1 = new Polygon(x1, y1, 3);
	Shape s2 = new Polygon(x2, y2, 3);
	Shape s3 = new Polygon(x3, y3, 3);
	Shape s4 = new Polygon(x4, y4, 3);
	Shape s5 = new Polygon(x5, y5, 4);

	Color temp = g2.getColor();
	Color green = new Color(loadColor.getRed() / 255f, loadColor.getGreen() / 255f, loadColor.getBlue() / 255f, 0.4f);
	g2.setColor(green);
	g2.fill(s1);
	g2.fill(s2);
	g2.fill(s3);
	g2.fill(s4);
	g2.fill(s5);

	g2.setColor(loadColor);

	Stroke stk = g2.getStroke();

	g2.setStroke(new BasicStroke((float)2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	g2.drawLine(p0.x, p0.y, p6.x, p6.y);

	g2.setStroke(stk);

	g2.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

	g2.drawLine(p1.x, p1.y, p2.x, p2.y);
	g2.drawLine(p1.x, p1.y, p3.x, p3.y);
	g2.drawLine(p1.x, p1.y, p4.x, p4.y);
	g2.drawLine(p1.x, p1.y, p5.x, p5.y);
	g2.drawLine(p4.x, p4.y, p2.x, p2.y);
	g2.drawLine(p2.x, p2.y, p5.x, p5.y);
	g2.drawLine(p5.x, p5.y, p3.x, p3.y);
	g2.drawLine(p3.x, p3.y, p4.x, p4.y);

	g2.setColor(temp);

	g2.rotate(-this.getAngle(), p1.x, p1.y);

	//drawLabel(g2, p0);
    }

    /**
     * Returns the draw bounds in device units.
     * 
     * @return the draw bounds
     */
    @Override
    public Rectangle getBounds(){
	return null;
    }

    @Override
    public Vector<Object> getShapes() {
	// TODO Auto-generated method stub
	return null;
    }

    public double getScale() {
	return scale;
    }

    public void setScale(double scale) {
	this.scale = scale;
    }

}// end of this class


class FYDS extends Draw{
    protected Color loadColor = Color.red;
    IPoint3d vo;
    IPoint3d vf;
    //IView view;
    double scale = 1.0;

    public FYDS(IPoint3d vo, IView view){
	this.vo = vo;
	this.setView(view);
    }

    /**
     * Draws in a given Graphics.
     * 
     * @see java.awt.Graphics
     */
    @Override
    public void draw(Graphics2D g2){
	// compute the delta value
	IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
	Point auxView = this.getView().getDrawingArea().getViewPoint(aux.x, aux.y);
	Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
	IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea().getWorldPoint(auxView2));
	double delta = 3 * aux2.distance(aux);

	IPoint3d pw0 = new IPoint3d(vo.x, vo.y - delta*scale, vo.z);
	IPoint3d pw1 = new IPoint3d(vo.x, vo.y, vo.z);
	IPoint3d pw2 = new IPoint3d(vo.x + delta / 10, vo.y - delta / 3, vo.z);
	IPoint3d pw3 = new IPoint3d(vo.x - delta / 10, vo.y - delta / 3, vo.z);
	IPoint3d pw4 = new IPoint3d(vo.x, vo.y - delta / 3, vo.z + delta / 10);
	IPoint3d pw5 = new IPoint3d(vo.x, vo.y - delta / 3, vo.z - delta / 10);
	IPoint3d pw6 = new IPoint3d(vo.x, vo.y - delta / 3, vo.z);

	Point p0 = this.transform(pw0);
	Point p1 = this.transform(pw1);
	Point p2 = this.transform(pw2);
	Point p3 = this.transform(pw3);
	Point p4 = this.transform(pw4);
	Point p5 = this.transform(pw5);
	Point p6 = this.transform(pw6);

	g2.rotate(this.getAngle(), p1.x, p1.y);

	int[] x1 = {p1.x, p2.x, p4.x};
	int[] y1 = {p1.y, p2.y, p4.y};
	int[] x2 = {p1.x, p4.x, p3.x};
	int[] y2 = {p1.y, p4.y, p3.y};
	int[] x3 = {p1.x, p3.x, p5.x};
	int[] y3 = {p1.y, p3.y, p5.y};
	int[] x4 = {p1.x, p5.x, p2.x};
	int[] y4 = {p1.y, p5.y, p2.y};
	int[] x5 = {p2.x, p4.x, p3.x, p5.x};
	int[] y5 = {p2.y, p4.y, p3.y, p5.y};
	Shape s1 = new Polygon(x1, y1, 3);
	Shape s2 = new Polygon(x2, y2, 3);
	Shape s3 = new Polygon(x3, y3, 3);
	Shape s4 = new Polygon(x4, y4, 3);
	Shape s5 = new Polygon(x5, y5, 4);

	Color temp = g2.getColor();
	Color green = new Color(loadColor.getRed() / 255f, loadColor.getGreen() / 255f, loadColor.getBlue() / 255f, 0.4f);
	g2.setColor(green);
	g2.fill(s1);
	g2.fill(s2);
	g2.fill(s3);
	g2.fill(s4);
	g2.fill(s5);

	g2.setColor(loadColor);

	Stroke stk = g2.getStroke();

	g2.setStroke(new BasicStroke((float)2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	g2.drawLine(p0.x, p0.y, p6.x, p6.y);

	g2.setStroke(stk);

	g2.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

	g2.drawLine(p1.x, p1.y, p2.x, p2.y);
	g2.drawLine(p1.x, p1.y, p3.x, p3.y);
	g2.drawLine(p1.x, p1.y, p4.x, p4.y);
	g2.drawLine(p1.x, p1.y, p5.x, p5.y);
	g2.drawLine(p4.x, p4.y, p2.x, p2.y);
	g2.drawLine(p2.x, p2.y, p5.x, p5.y);
	g2.drawLine(p5.x, p5.y, p3.x, p3.y);
	g2.drawLine(p3.x, p3.y, p4.x, p4.y);

	g2.setColor(temp);

	g2.rotate(-this.getAngle(), p1.x, p1.y);

    }
    /**
     * Returns the draw bounds in device units.
     * 
     * @return the draw bounds
     */
    @Override
    public Rectangle getBounds(){
	return null;
    }

    @Override
    public Vector<Object> getShapes() {
	// TODO Auto-generated method stub
	return null;
    }

    public double getScale() {
	return scale;
    }

    public void setScale(double scale) {
	this.scale = scale;
    }

}// end of this class





class FZDS extends Draw{
    protected Color loadColor = Color.red;
    IPoint3d vo;
    IPoint3d vf;
    double scale = 1.0;

    public FZDS(IPoint3d vo, IView view){
	this.vo = vo;
	this.setView(view);
    }

    /**
     * Draws in a given Graphics.
     * 
     * @see java.awt.Graphics
     */
    @Override
    public void draw(Graphics2D g2){
	// compute the delta value
	IPoint3d aux = new IPoint3d(0.0, 0.0, 0.0);
	Point auxView = this.getView().getDrawingArea().getViewPoint(aux.x, aux.y);
	Point auxView2 = new Point(auxView.x + 10, auxView.y + 10);
	IPoint3d aux2 = new IPoint3d(this.getView().getDrawingArea().getWorldPoint(auxView2));
	double delta = 3 * aux2.distance(aux);

	IPoint3d pw0 = new IPoint3d(vo.x, vo.y, vo.z - delta*scale);
	IPoint3d pw1 = new IPoint3d(vo.x, vo.y, vo.z);
	IPoint3d pw2 = new IPoint3d(vo.x + delta / 10, vo.y, vo.z - delta / 3);
	IPoint3d pw3 = new IPoint3d(vo.x - delta / 10, vo.y, vo.z - delta / 3);
	IPoint3d pw4 = new IPoint3d(vo.x, vo.y + delta / 10, vo.z - delta / 3);
	IPoint3d pw5 = new IPoint3d(vo.x, vo.y - delta / 10, vo.z - delta / 3);
	IPoint3d pw6 = new IPoint3d(vo.x, vo.y, vo.z - delta / 3);

	Point p0 = this.transform(pw0);
	Point p1 = this.transform(pw1);
	Point p2 = this.transform(pw2);
	Point p3 = this.transform(pw3);
	Point p4 = this.transform(pw4);
	Point p5 = this.transform(pw5);
	Point p6 = this.transform(pw6);

	g2.rotate(this.getAngle(), p1.x, p1.y);

	int[] x1 = {p1.x, p2.x, p4.x};
	int[] y1 = {p1.y, p2.y, p4.y};
	int[] x2 = {p1.x, p4.x, p3.x};
	int[] y2 = {p1.y, p4.y, p3.y};
	int[] x3 = {p1.x, p3.x, p5.x};
	int[] y3 = {p1.y, p3.y, p5.y};
	int[] x4 = {p1.x, p5.x, p2.x};
	int[] y4 = {p1.y, p5.y, p2.y};
	int[] x5 = {p2.x, p4.x, p3.x, p5.x};
	int[] y5 = {p2.y, p4.y, p3.y, p5.y};
	Shape s1 = new Polygon(x1, y1, 3);
	Shape s2 = new Polygon(x2, y2, 3);
	Shape s3 = new Polygon(x3, y3, 3);
	Shape s4 = new Polygon(x4, y4, 3);
	Shape s5 = new Polygon(x5, y5, 4);

	Color temp = g2.getColor();
	Color green = new Color(loadColor.getRed() / 255f, loadColor.getGreen() / 255f, loadColor.getBlue() / 255f, 0.4f);
	g2.setColor(green);
	g2.fill(s1);
	g2.fill(s2);
	g2.fill(s3);
	g2.fill(s4);
	g2.fill(s5);

	g2.setColor(loadColor);

	Stroke stk = g2.getStroke();

	g2.setStroke(new BasicStroke((float)2.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	g2.drawLine(p0.x, p0.y, p6.x, p6.y);

	g2.setStroke(stk);

	g2.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

	g2.drawLine(p1.x, p1.y, p2.x, p2.y);
	g2.drawLine(p1.x, p1.y, p3.x, p3.y);
	g2.drawLine(p1.x, p1.y, p4.x, p4.y);
	g2.drawLine(p1.x, p1.y, p5.x, p5.y);
	g2.drawLine(p4.x, p4.y, p2.x, p2.y);
	g2.drawLine(p2.x, p2.y, p5.x, p5.y);
	g2.drawLine(p5.x, p5.y, p3.x, p3.y);
	g2.drawLine(p3.x, p3.y, p4.x, p4.y);

	g2.setColor(temp);

	g2.rotate(-this.getAngle(), p1.x, p1.y);

	//drawLabel(g2, p0);
    }

    /**
     * Returns the draw bounds in device units.
     * 
     * @return the draw bounds
     */
    @Override
    public Rectangle getBounds(){
	return null;
    }

    @Override
    public Vector<Object> getShapes() {
	// TODO Auto-generated method stub
	return null;
    }

    public double getScale() {
	return scale;
    }

    public void setScale(double scale) {
	this.scale = scale;
    }

}// end of this class

