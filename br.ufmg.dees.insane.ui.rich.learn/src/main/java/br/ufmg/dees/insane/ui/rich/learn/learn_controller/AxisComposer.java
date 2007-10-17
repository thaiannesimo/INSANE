package br.ufmg.dees.insane.ui.rich.learn.learn_controller;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.draw.AxisDrawLocal;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnViewState;
import br.ufmg.dees.insane.util.IPoint3d;

//********************************************************************************************************

public class AxisComposer implements Composable{

	private Assembler assembler;
	private IView view;
	private ArrayList<Draw> axis  = new ArrayList<Draw>();
	private boolean isOn = true;
	public static final String AXIS_COMPOSER = "AXIS_COMPOSER";
	private LearnViewState viewState;

//	********************************************************************************************************	

	public AxisComposer(){
	}

//	********************************************************************************************************

	public AxisComposer(IView view, Assembler assembler){
		this.view = view;
		this.assembler = assembler;
		this.viewState = (LearnViewState)view.getViewState();
	}

//	********************************************************************************************************

	public void compose() {
		axis = new ArrayList<Draw>();
		double x, y, z;

        if (viewState.getAxisAtBaricenter())
        {
            x = view.getController().getBarycenter().getCoords().x;
            y = view.getController().getBarycenter().getCoords().y;
            z = view.getController().getBarycenter().getCoords().z;
        }
        else
        {
            x = viewState.getAxisXPosition();
            y = viewState.getAxisYPosition();
            z = viewState.getAxisZPosition();
        }

        IPoint3d pt = new IPoint3d(x, y, z);
        
        AxisDrawLocal axisDraw = new AxisDrawLocal(pt,this.view,pt);
        axis.add(axisDraw);
	}

	public void draw(Graphics2D g) {
		ListIterator<Draw> pts = axis.listIterator();
		while(pts.hasNext()) {
			AxisDrawLocal ed = (AxisDrawLocal) pts.next();
			ed.setScale(viewState.getAxisMarkSize());
			ed.draw(g);
		}

	}
	
//	********************************************************************************************************

	public void select(Point p) {
	}

//	********************************************************************************************************

	public void selectAll() {
	}

//	********************************************************************************************************

	public boolean contains(Point2D p2d){
		return false;
	}

//	********************************************************************************************************

	public Assembler getAssembler() {
		return assembler;
	}

//	********************************************************************************************************

	public void setAssembler(Assembler assembler) {
		this.assembler = assembler;
	}

//	********************************************************************************************************

	public IView getView() {
		return view;
	}

//	********************************************************************************************************

	public void setView(IView view) {
		this.view = view;
	}

//	********************************************************************************************************

	public boolean isOn() {
		return isOn;
	}

//	********************************************************************************************************

	public void setIsOn(boolean isOn){
		this.isOn = isOn;
	}

//	********************************************************************************************************

	public String getLabel() {
		return AxisComposer.AXIS_COMPOSER;
	}

	public boolean contains(IPoint3d arg0) {
		return false;
	}

	public void unSelectAll() {
	}


//	********************************************************************************************************
}
