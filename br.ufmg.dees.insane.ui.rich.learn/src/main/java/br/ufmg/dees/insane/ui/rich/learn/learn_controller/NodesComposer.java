package br.ufmg.dees.insane.ui.rich.learn.learn_controller;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnViewState;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

//********************************************************************************************************

public class NodesComposer implements Composable{

    private Assembler assembler;
    private IView view;
    private ArrayList<Draw> nodes  = new ArrayList<Draw>();
    private boolean isOn = true;
    public static final String NODES_COMPOSER = "NODES_COMPOSER";

//  ********************************************************************************************************	

    public NodesComposer(){

    }

//  ********************************************************************************************************

    public NodesComposer(IView view, Assembler assembler){
	this.view = view;
	this.assembler = assembler;
    }

//  ********************************************************************************************************

    public void compose() {
	nodes = new ArrayList<Draw>();
	Node node;
	Iterator<Node> it = assembler.getModel().getNodesList().iterator();
	while(it.hasNext()){
	    node = it.next();

	    MarkDraw draw = new MarkDraw();
	    draw.setRepresents(node);
	    draw.setLocation(transform(node.getPoint()));
	    draw.setSize((((LearnViewState)this.view.getViewState())).getNodesViewState().getNodeSize());
	    draw.setMarkColor((((LearnViewState)this.view.getViewState())).getNodesViewState().getMarkColor());
	    draw.setType((((LearnViewState)this.view.getViewState())).getNodesViewState().getMarkType());
	    draw.setLabelOn((((LearnViewState)this.view.getViewState())).getNodesViewState().isLabelOn());
	    draw.setLabelPlace((((LearnViewState)this.view.getViewState())).getNodesViewState().getLabelPlace());
	    draw.setLabelSize((((LearnViewState)this.view.getViewState())).getNodesViewState().getLabelSize());
	    draw.setLabelStyle((((LearnViewState)this.view.getViewState())).getNodesViewState().getLabelStyle());
	    draw.setLabelFont((((LearnViewState)this.view.getViewState())).getNodesViewState().getLabelFont());
	    draw.setLabelColor((((LearnViewState)this.view.getViewState())).getNodesViewState().getLabelColor());
	    draw.setLabel(node.getLabel());

	    nodes.add(draw);	
	}
    }

//  ********************************************************************************************************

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

//  ********************************************************************************************************

    public void draw(Graphics2D g) {
    	ListIterator<Draw> pts = nodes.listIterator();
    	while(pts.hasNext()) {
    		Draw pd = pts.next();
    		pd.draw(g);
    	}
    }

//  ********************************************************************************************************

    public void select(Point p) {
    	ArrayList<Object> selections = this.view.getController().getSelection();
    	ListIterator<Draw> pts = nodes.listIterator();
    	while(pts.hasNext()) {
    		Draw draw = pts.next();
    		if (draw.contains(p)) { 
    			if (draw.isSelected()) {
    				draw.setSelected(false);
    				int index = selections.indexOf(draw.getRepresents());
    				selections.remove(index);
    				return;
    			} else {
    				draw.setSelected(true);
    				selections.add(draw.getRepresents());
    				return;
    			}
    		}
    	}
    }

//  ********************************************************************************************************

    public void selectAll() {
    	ArrayList<Object> selections = this.view.getController().getSelection();
    	Draw draw;

    	ListIterator<Draw> pts = nodes.listIterator();
    	while(pts.hasNext()) 
    	{
    		draw = pts.next();
    		draw.setSelected(true);
    		selections.add(draw.getRepresents());
    	}
    }

//  ********************************************************************************************************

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

//  ********************************************************************************************************

    public Assembler getAssembler() {
	return assembler;
    }

//  ********************************************************************************************************

    public void setAssembler(Assembler assembler) {
	this.assembler = assembler;
    }

//  ********************************************************************************************************

    public IView getView() {
	return view;
    }

//  ********************************************************************************************************

    public void setView(IView view) {
	this.view = view;
    }

//  ********************************************************************************************************

    public boolean isOn() {
	return isOn;
    }

//  ********************************************************************************************************

    public void setIsOn(boolean isOn){
	this.isOn = isOn;
    }

//  ********************************************************************************************************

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
		ArrayList<Object> selections = this.view.getController().getSelection();
    	Draw draw;

    	ListIterator<Draw> pts = nodes.listIterator();
    	while(pts.hasNext()) 
    	{
    		draw = pts.next();
    		draw.setSelected(false);
    		selections.remove(draw.getRepresents());
    	}
	}


//  ********************************************************************************************************
}
