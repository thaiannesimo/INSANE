package br.ufmg.dees.insane.ui.rich.learn.controller;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.learn.view.LearnViewState;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

//********************************************************************************************************

public class PointsComposer implements Composable{

	private Assembler assembler;
	private IView view;
	private ArrayList<Draw> points  = new ArrayList<Draw>();
	private boolean isOn = true;
	public static final String POINTS_COMPOSER = "POINTS_COMPOSER";
	private VertexVisualizable vertexVisualizable;

//	********************************************************************************************************	

	public PointsComposer(){
	}

//	********************************************************************************************************

	public PointsComposer(IView view, Assembler assembler){
		this.view = view;
		this.assembler = assembler;
		this.vertexVisualizable = ((LearnViewState)view.getViewState()).getPointVisualizable();
	}

//	********************************************************************************************************

	public void compose() {
		points = new ArrayList<Draw>();
		ListIterator<Vertex> it = ((LearnController)view.getController()).getPoints().listIterator();
		while(it.hasNext()){
			Vertex point = it.next();
			
			MarkDraw draw = new MarkDraw();
			if(view.getController().getSelection().contains(point)) {
				draw.setSelected(true);
			}
			draw.setLocation(transform(point.getCoords()));
		    draw.setLabel(point.getId());
		    draw.setRepresents(point);

			points.add(draw);	
		}
	}

	public void draw(Graphics2D g) {
		ListIterator<Draw> pts = points.listIterator();
		while(pts.hasNext()) {
			MarkDraw pd = (MarkDraw) pts.next();
			
			pd.setSize(new Dimension(vertexVisualizable.getMarkSize(),vertexVisualizable.getMarkSize()));
			pd.setMarkColor(vertexVisualizable.getColor());
			pd.setType(vertexVisualizable.getMarkType());
			pd.setLabelOn(vertexVisualizable.isLabelOn());
			pd.setLabelPlace(vertexVisualizable.getLabelPlace());
			pd.setLabelSize(vertexVisualizable.getLabelSize());
		    pd.setLabelStyle(vertexVisualizable.getLabelStyle());
		    pd.setLabelFont(vertexVisualizable.getLabelFontType());
		    pd.setLabelColor(vertexVisualizable.getLabelColor());
		    
			pd.draw(g);
		}

	}
	
	private Point transform(IPoint3d p3d){
		IMatrix m = view.getViewState().getGeoTransform().getMatrix();
		IMatrix pt = new IMatrix(1,4);
		pt.setElement(0,0,p3d.x);
		pt.setElement(0,1,p3d.y);
		pt.setElement(0,2,p3d.z);
		pt.setElement(0,3,1);
		pt.mul(m);
		double x = pt.getElement(0,0);
		double y = pt.getElement(0,1);
		//double z = pt.getElement(0,2);
		
		return this.view.getDrawingArea().getViewPoint(new Point2D.Double(x,y));
	}

//	********************************************************************************************************

	public void select(Point p) {
		if (vertexVisualizable.isSelectable()) {
			ListIterator<Draw> nodesDrawIt = points.listIterator();
			while(nodesDrawIt.hasNext()) {
				Draw draw = nodesDrawIt.next();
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
		}// selection points
	}

//	********************************************************************************************************

	public void selectAll() {
		ListIterator<Draw> pts = points.listIterator();
		while(pts.hasNext()) {
			Draw draw = pts.next();
			draw.setSelected(true);
			view.getController().getSelection().add(draw.getRepresents());
		}
	}

//	********************************************************************************************************

	public boolean contains(Point2D p2d){
		Point p = view.getDrawingArea().getViewPoint(p2d);

		ListIterator<Draw> pts = points.listIterator();
		while(pts.hasNext()) {
			Draw draw = pts.next();
			if (draw.contains(p))
			{
				return true;
			}
		}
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
		return PointsComposer.POINTS_COMPOSER;
	}

	@Override
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void unSelectAll() {
		ListIterator<Draw> pts = points.listIterator();
		while(pts.hasNext()) {
			Draw draw = pts.next();
			draw.setSelected(false);
			view.getController().getSelection().remove(draw.getRepresents());
		}
	}


//	********************************************************************************************************
}
