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

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Vector;

import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IValue;

/**
 * @author Penna, Samuel
 * @since October 2007
 */
public class ElementLoadDraw extends Draw{

    protected Color loadColor = Color.red;
    protected IValue value;
    private ArrayList<Draw> drawList = new ArrayList<Draw>();
    protected double[] angles = {0,0,0};


    public ElementLoadDraw(IValue value, IView view){
	this.value = value;
	this.setView(view);
	this.setRepresents(value);
    }

    public void draw(Graphics2D g){

	String key = value.getLabel();
	double[] minMax = this.computeScaleFactor();

	if(key.equals("Dx")){
	    for(int i=0;i<value.getPoints().size();i++){
		IPoint3d pnt = value.getPoints().get(i);
		NodalLoadDraw draw = new NodalLoadDraw.FX(pnt,this.getView(),pnt);
		draw.setAngles(this.angles);
		if(Math.abs(value.getValues().get(i))>0.0000000001){
		    draw.setScale(Math.abs(value.getValues().get(i))/minMax[1]);
		    draw.h = 10;
		    draw.o = 15;
		    drawList.add(draw);
		    if(value.getValues().get(i) > 0){
			draw.setAngle(0);
		    }else if(value.getValues().get(i) < 0){
			draw.setAngle(Math.PI);
		    }
		    draw.draw(g);
		}else{
		    MarkDraw pds = new MarkDraw(this.transform(pnt),"",3,(byte)1,(byte)9);
		    pds.setMarkColor(((NodalLoadDraw)draw).getLoadColor());
		    pds.draw(g);
		}
	    }
	}
	if(key.equals("Dy")){
	    for(int i=0;i<value.getPoints().size();i++){
		IPoint3d pnt = value.getPoints().get(i);
		NodalLoadDraw draw = new NodalLoadDraw.FY(pnt,this.getView(),pnt);
		draw.setAngles(this.angles);
		if(Math.abs(value.getValues().get(i))>0.0000000001){
		    draw.setScale(Math.abs(value.getValues().get(i))/minMax[1]);
		    draw.h = 10;
		    draw.o = 15;
		    drawList.add(draw);
		    if(value.getValues().get(i) > 0){
			draw.setAngle(0);
		    }else if(value.getValues().get(i) < 0){
			draw.setAngle(Math.PI);
		    }
		    draw.draw(g);
		}else{
		    MarkDraw pds = new MarkDraw(this.transform(pnt),"",3,(byte)1,(byte)9);
		    pds.setMarkColor(((NodalLoadDraw)draw).getLoadColor());
		    pds.draw(g);
		}
	    }
	}
	if(key.equals("Dz")){
	    for(int i=0;i<value.getPoints().size();i++){
		IPoint3d pnt = value.getPoints().get(i);
		NodalLoadDraw draw = new NodalLoadDraw.FZ(pnt,this.getView(),pnt);
		draw.setAngles(this.angles);
		if(Math.abs(value.getValues().get(i))>0.0000000001){
		    draw.h = 10;
		    draw.o = 15;
		    draw.setScale(Math.abs(value.getValues().get(i))/minMax[1]);
		    drawList.add(draw);
		    if(value.getValues().get(i) > 0){
			draw.setAngle(0);
		    }else if(value.getValues().get(i) < 0){
			draw.setAngle(Math.PI);
		    }
		    draw.draw(g);
		}else{
		    MarkDraw pds = new MarkDraw(this.transform(pnt),"",3,(byte)1,(byte)9);
		    pds.setMarkColor(((NodalLoadDraw)draw).getLoadColor());
		    pds.draw(g);
		}
	    }
	}
	if(key.equals("Mx")){
	    for(int i=0;i<value.getPoints().size();i++){
		IPoint3d pnt = value.getPoints().get(i);
		NodalLoadDraw draw = new NodalLoadDraw.MX(pnt,this.getView(),pnt);
		draw.setAngles(this.angles);
		if(Math.abs(value.getValues().get(i))>0.0000000001){
		    draw.h = 10;
		    draw.o = 15;
		    draw.setScale(Math.abs(value.getValues().get(i))/minMax[1]);
		    drawList.add(draw);
		    if(value.getValues().get(i) > 0){
			draw.setAngle(0);
		    }else if(value.getValues().get(i) < 0){
			draw.setAngle(Math.PI);
		    }
		    draw.draw(g);
		}else{
		    MarkDraw pds = new MarkDraw(this.transform(pnt),"",3,(byte)1,(byte)9);
		    pds.setMarkColor(((NodalLoadDraw)draw).getLoadColor());
		    pds.draw(g);
		}
	    }
	}
	if(key.equals("My")){
	    for(int i=0;i<value.getPoints().size();i++){
		IPoint3d pnt = value.getPoints().get(i);
		NodalLoadDraw draw = new NodalLoadDraw.MY(pnt,this.getView(),pnt);
		draw.setAngles(this.angles);
		if(Math.abs(value.getValues().get(i))>0.0000000001){
		    draw.h = 10;
		    draw.o = 15;
		    draw.setScale(Math.abs(value.getValues().get(i))/minMax[1]);
		    drawList.add(draw);
		    if(value.getValues().get(i) > 0){
			draw.setAngle(0);
		    }else if(value.getValues().get(i) < 0){
			draw.setAngle(Math.PI);
		    }
		    draw.draw(g);
		}else{
		    MarkDraw pds = new MarkDraw(this.transform(pnt),"",3,(byte)1,(byte)9);
		    pds.setMarkColor(((NodalLoadDraw)draw).getLoadColor());
		    pds.draw(g);
		}
	    }
	}
	if(key.equals("Mz")){
	    for(int i=0;i<value.getPoints().size();i++){
		IPoint3d pnt = value.getPoints().get(i);
		NodalLoadDraw draw = new NodalLoadDraw.MZ(pnt,this.getView(),pnt);
		draw.setAngles(this.angles);
		if(Math.abs(value.getValues().get(i))>0.0000000001){
		    draw.h = 10;
		    draw.o = 15;
		    draw.setScale(Math.abs(value.getValues().get(i))/minMax[1]);
		    drawList.add(draw);
		    if(value.getValues().get(i) > 0){
			draw.setAngle(0);
		    }else if(value.getValues().get(i) < 0){
			draw.setAngle(Math.PI);
		    }
		    draw.draw(g);
		}else{
		    MarkDraw pds = new MarkDraw(this.transform(pnt),"",3,(byte)1,(byte)9);
		    pds.setMarkColor(((NodalLoadDraw)draw).getLoadColor());
		    pds.draw(g);
		}
	    }
	}

    }

    private double[] computeScaleFactor(){
	double min = Math.abs(value.getValues().get(0));
	double max = Math.abs(value.getValues().get(0));
	for(int i = 0;i < this.value.getValues().size();i++){
	    double comp = this.value.getValues().get(i);
	    if(Math.abs(comp) <= Math.abs(min)){
		min = Math.abs(comp);
	    }
	    if(Math.abs(comp) >= Math.abs(max)){
		max = Math.abs(comp);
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

    public double[] getAngles() {
	return angles;
    }

    public void setAngles(double[] angles) {
	this.angles = angles;
    }

    public static class PontualLoadDraw extends ElementLoadDraw{

	public PontualLoadDraw(IValue value, IView view) {
	    super(value, view);
	}

	public void draw(Graphics2D g){
	    String key = value.getLabel();

	    if(key.equals("Dx")){
		IPoint3d pnt = ((IValue.PontualValue)this.value).getPoint();
		NodalLoadDraw draw = new NodalLoadDraw.FX(pnt,this.getView(),pnt);
		draw.setAngles(this.angles);
		draw.draw(g);
	    }
	}
    }


}// end of the ElementLoadDraw class
