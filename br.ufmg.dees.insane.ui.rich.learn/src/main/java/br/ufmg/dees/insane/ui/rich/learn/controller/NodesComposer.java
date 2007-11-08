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
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

//********************************************************************************************************

public class NodesComposer implements Composable{

	private Assembler assembler;
	private IView view;
	private ArrayList<Draw> nodes  = new ArrayList<Draw>();
	private boolean isOn = true;
	private VertexVisualizable vertexVisualizable;
	public static final String NODES_COMPOSER = "NODES_COMPOSER";

//	********************************************************************************************************	

	public NodesComposer(){
	}

//	********************************************************************************************************

	public NodesComposer(IView view, Assembler assembler){
		this.view = view;
		this.assembler = assembler;
		this.vertexVisualizable = view.getViewState().getVertexVisualizable();
	}

//	********************************************************************************************************

	public void compose() {
		nodes = new ArrayList<Draw>();
		Iterator<Node> it = assembler.getModel().getNodesList().iterator();
		while(it.hasNext()){
			Node node = it.next();

			MarkDraw draw = new MarkDraw();
			if(view.getController().getSelection().contains(node)) {
				draw.setSelected(true);
			}
			draw.setRepresents(node);
			draw.setLocation(transform(node.getPoint()));
			draw.setLabel(node.getLabel());

			nodes.add(draw);	
		}
	}

//	********************************************************************************************************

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

	public void draw(Graphics2D g) {
		ListIterator<Draw> pts = nodes.listIterator();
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

//	********************************************************************************************************

	public void select(Point p) {
		if (vertexVisualizable.isSelectable()) {
			ListIterator<Draw> nodesDrawIt = nodes.listIterator();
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
		}// selection nodes
	}

//	********************************************************************************************************

	public void selectAll() {
		ListIterator<Draw> pts = nodes.listIterator();
		while(pts.hasNext()) {
			Draw draw = pts.next();
			draw.setSelected(true);
			view.getController().getSelection().add(draw.getRepresents());
		}
	}

//	********************************************************************************************************

	public boolean contains(Point2D p2d){
		Point p = view.getDrawingArea().getViewPoint(p2d);

		ListIterator<Draw> pts = nodes.listIterator();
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
		return NodesComposer.NODES_COMPOSER;
	}

	@Override
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void unSelectAll() {
		ListIterator<Draw> pts = nodes.listIterator();
		while(pts.hasNext()) {
			Draw draw = pts.next();
			draw.setSelected(false);
			view.getController().getSelection().remove(draw.getRepresents());
		}
	}


//	********************************************************************************************************
}
