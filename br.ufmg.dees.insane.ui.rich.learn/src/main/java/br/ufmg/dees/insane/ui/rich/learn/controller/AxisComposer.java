package br.ufmg.dees.insane.ui.rich.learn.controller;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.AxisVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.AxisDrawLocal;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.util.IPoint3d;

//********************************************************************************************************

public class AxisComposer implements Composable{

	private IView view;
	private AxisVisualizable axisVisualizable;
	private ArrayList<Draw> axis  = new ArrayList<Draw>();
	public static final String AXIS_COMPOSER = "AXIS_COMPOSER";

//	********************************************************************************************************	

	public AxisComposer(){
	}

//	********************************************************************************************************

	public AxisComposer(IView view){
		this.view = view;
		this.axisVisualizable = view.getViewState().getAxisVisualizable();
	}

//	********************************************************************************************************

	public void compose() {
		axis = new ArrayList<Draw>();
		double x, y, z;

        if (view.getViewState().getAxisAtBaricenter())
        {
            x = view.getController().getBarycenter().getCoords().getX();
            y = view.getController().getBarycenter().getCoords().getY();
            z = view.getController().getBarycenter().getCoords().getZ();
        }
        else
        {
            x = view.getViewState().getAxisXPosition();
            y = view.getViewState().getAxisYPosition();
            z = view.getViewState().getAxisZPosition();
        }

        IPoint3d pt = new IPoint3d(x, y, z);
        
        AxisDrawLocal axisDraw = new AxisDrawLocal(pt,this.view,pt);
        axis.add(axisDraw);
	}

	public void draw(Graphics2D g) {
		ListIterator<Draw> pts = axis.listIterator();
		while(pts.hasNext()) {
			AxisDrawLocal ed = (AxisDrawLocal) pts.next();
			ed.setScale(view.getViewState().getAxisMarkSize());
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

	public IView getView() {
		return view;
	}

//	********************************************************************************************************

	public void setView(IView view) {
		this.view = view;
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

	@Override
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return axisVisualizable;
	}

	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.axisVisualizable = (AxisVisualizable) visualizable;		
	}



//	********************************************************************************************************
}
