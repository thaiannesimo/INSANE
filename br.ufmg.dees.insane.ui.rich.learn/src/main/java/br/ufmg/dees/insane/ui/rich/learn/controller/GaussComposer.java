package br.ufmg.dees.insane.ui.rich.learn.controller;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.DegenerationVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;

//********************************************************************************************************

public class GaussComposer implements Composable {

	private Assembler assembler;
	private IView view;
	private ArrayList<Draw> gaussMarks  = new ArrayList<Draw>();
	private DegenerationVisualizable degenerationVisualizable;
	public static final String GAUSS_COMPOSER = "GAUSS_COMPOSER";

//	********************************************************************************************************

	public GaussComposer(){
	}

//	********************************************************************************************************

	public GaussComposer(IView view, Assembler assembler){
		this.view = view;
		this.assembler = assembler;
		this.degenerationVisualizable = view.getViewState().getDegenerationVisualizable();
	}

//	********************************************************************************************************	

	public void compose() {
		gaussMarks = new ArrayList<Draw>();
		Iterator<Element> elms = ((FemModel) assembler.getModel()).getElementsList().iterator();
		while(elms.hasNext()){
			Element el = elms.next();
			IVector coordsVector = el.getCartesianNodalCoordsVector(); 
			Iterator<Degeneration> ipts = el.getDegenerations().iterator();
			while(ipts.hasNext()){
				Degeneration ip = ipts.next();
				double[] nc = ip.getRepresentation().getNaturalcoords().toDouble();
				IVector shape = el.getShape().getShapeFunction(nc, el.getCartesianNodalCoordsMatrix());
				IMatrix N = el.getAnalysisModel().getGeometricOperator(shape);
				IVector ipCoords = N.mul(coordsVector);
				IPoint3d po = new IPoint3d(ipCoords.toDoubleArray());

				MarkDraw draw = new MarkDraw();
				if(view.getController().getSelection().contains(ip)) {
					draw.setSelected(true);
				}
				draw.setLocation(transform(po));
				draw.setRepresents(ip);
				draw.setLabel(ip.getLabel());

				gaussMarks.add(draw);
			}
		}	
	}

//	********************************************************************************************************

	private Point transform(IPoint3d p3d){
		IMatrix m = view.getViewState().getGeoTransform().getMatrix();
		IMatrix pt = new IMatrix(1,4);
		pt.setElement(0,0,p3d.getX());
		pt.setElement(0,1,p3d.getY());
		pt.setElement(0,2,p3d.getZ());
		pt.setElement(0,3,1);
		pt.mul(m);
		double x = pt.getElement(0,0);
		double y = pt.getElement(0,1);
		//double z = pt.getElement(0,2);
		return this.view.getDrawingArea().getViewPoint(new Point2D.Double(x,y));
	}

//	********************************************************************************************************

	public void draw(Graphics2D g) {
		ListIterator<Draw> pts = gaussMarks.listIterator();
		while(pts.hasNext()) {
			MarkDraw pd = (MarkDraw) pts.next();

			pd.setSize(new Dimension(degenerationVisualizable.getMarkSize(),degenerationVisualizable.getMarkSize()));
			pd.setMarkColor(degenerationVisualizable.getColor());
			pd.setType(degenerationVisualizable.getMarkType());
			pd.setLabelOn(degenerationVisualizable.isLabelOn());
			pd.setLabelPlace(degenerationVisualizable.getLabelPlace());
			pd.setLabelSize(degenerationVisualizable.getLabelSize());
			pd.setLabelStyle(degenerationVisualizable.getLabelStyle());
			pd.setLabelFont(degenerationVisualizable.getLabelFontType());
			pd.setLabelColor(degenerationVisualizable.getLabelColor());

			pd.draw(g);
		}
	}

//	********************************************************************************************************

	public boolean contains(Point2D arg0) {
		// TODO Auto-generated method stub
		return false;
	}

//	********************************************************************************************************

	public void select(Point p) {
		if (degenerationVisualizable.isSelectable()) {
			ListIterator<Draw> gaussDrawIt = gaussMarks.listIterator();
			while(gaussDrawIt.hasNext()) {
				Draw draw = gaussDrawIt.next();
				if (draw.contains(p)) {
					if(view.getController().getSelection().contains(draw.getRepresents())) {
						view.getController().getSelection().remove(draw.getRepresents());
						draw.setSelected(false);
					} else {
						view.getController().getSelection().add(draw.getRepresents());
						draw.setSelected(true);
					}
				}
			}
		}// selection gauss
	}

//	********************************************************************************************************

	public void selectAll() {
		ListIterator<Draw> pts = gaussMarks.listIterator();
		while(pts.hasNext()) {
			Draw draw = pts.next();
			draw.setSelected(true);
			view.getController().getSelection().add(draw.getRepresents());
		}
	}

//	********************************************************************************************************

	public String getLabel() {
		return GaussComposer.GAUSS_COMPOSER;
	}

//	********************************************************************************************************

	@Override
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void unSelectAll() {
		ListIterator<Draw> pts = gaussMarks.listIterator();
		while(pts.hasNext()) {
			Draw draw = pts.next();
			draw.setSelected(false);
			view.getController().getSelection().remove(draw.getRepresents());
		}
	}

	@Override
	public Visualizable getVisualizable() {
		return degenerationVisualizable;
	}

	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.degenerationVisualizable = (DegenerationVisualizable) visualizable;
	}

//	********************************************************************************************************
}
