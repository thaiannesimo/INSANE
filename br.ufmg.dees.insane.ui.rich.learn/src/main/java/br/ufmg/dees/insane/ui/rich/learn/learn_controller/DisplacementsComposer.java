package br.ufmg.dees.insane.ui.rich.learn.learn_controller;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;

public class DisplacementsComposer implements Composable {

	//private Assembler assembler;
	//private IView view;
	//private ArrayList<Draw> gaussMarks  = new ArrayList<Draw>();
	//private GeometricTransformation geoTransform;
	private boolean isOn = true;
	public static final String DISPLACEMENTS_COMPOSER = "DISPLACEMENTS_COMPOSER";
	

	public DisplacementsComposer(){
		
	}
	
	public DisplacementsComposer(IView view, Assembler assembler){
		//this.view = view;
		//this.assembler = assembler;
		//this.geoTransform = (((LearnViewState)this.view.getViewState()).getGeoTransformViewState()).getGeoTransform();
	}
	
	public void compose() {
//		Point2D po;
//		Point p;
//        ListIterator elms = assembler.getModel().getElementsList().listIterator();
//        Element elm;
//		while (elms.hasNext()) {
//			elm = (Element)elms.next();
//		    Element pelm = (ParametricElement)elm;
//		    ListIterator ElmGaussPts = assembler.getModel().getIntegrationOrdersList().listIterator();
//			//ListIterator ElmGaussPts = pelm.getIntegrationPointsList().listIterator();
//			while (ElmGaussPts.hasNext()){
//				IntegrationPoint ip = (IntegrationPoint)ElmGaussPts.next();
//				//IMatrix N = pelm.mountN(ip);
//				//IVector coords = pelm.mountCoords();
//				IVector coords = pelm.getCartesianNodalCoordsVector();
//				//IVector coord = N.mul(coords);
//			    //po = new Point2D.Double(coord.getElement(0),coord.getElement(1));
//			    //p = view.getDrawingArea().getViewPoint(po);
//			    //gaussMarks.add(new GaussPointDraw(p, ip, pelm));
//				gaussMarks.add(new GaussPointDraw());
//			}
//		}
	}
	
	public void draw(Graphics2D arg0) {
		// TODO Auto-generated method stub

	}

	public boolean contains(Point2D arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	public void select(Point arg0, ArrayList<Object> arg1) {
		// TODO Auto-generated method stub

	}
	
	@SuppressWarnings("static-access")
	public String getLabel() {
		return this.DISPLACEMENTS_COMPOSER;
	}

	public boolean isOn() {
		return isOn;
	}

	

	public void setIsOn(boolean isOn){
		this.isOn = isOn;
	}

}
