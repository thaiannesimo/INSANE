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
import br.ufmg.dees.insane.draw.PointDraw;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.GeometricTransformation;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnViewState;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

//********************************************************************************************************

public class NodesComposer implements Composable{
	
	private Assembler assembler;
	private IView view;
	private ArrayList<Draw> nodes  = new ArrayList<Draw>();
	private GeometricTransformation geoTransform;
	private boolean isOn = true;
	public static final String NODES_COMPOSER = "NODES_COMPOSER";
	
//********************************************************************************************************	
	
	public NodesComposer(){
		
	}
	
//********************************************************************************************************
	
	public NodesComposer(IView view, Assembler assembler){
		this.view = view;
		this.assembler = assembler;
		this.geoTransform = (((LearnViewState)this.view.getViewState()).getGeoTransformViewState()).getGeoTransform();
	}
	
//********************************************************************************************************
	
	public void compose() {
		nodes = new ArrayList<Draw>();
		Node node;
		Iterator it = assembler.getModel().getNodesList().iterator();
		while(it.hasNext()){
			node = (Node)it.next();
			nodes.add(new PointDraw(transform(node.getPoint()), node));	
		}
	}
	
//********************************************************************************************************
	
	private Point transform(IPoint3d p3d){
		IMatrix m = geoTransform.getMatrix();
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
	
//********************************************************************************************************

	public void draw(Graphics2D g) {
		g.setColor(((LearnViewState)view.getViewState()).pointColor);
		ListIterator pts = nodes.listIterator();
		while(pts.hasNext()) {
			PointDraw pd = (PointDraw)pts.next();
			pd.setScale(((LearnViewState)view.getViewState()).nodeSize);
			pd.draw(g);
		}
		
	}

//********************************************************************************************************
	
	public void select(Point p,ArrayList<Object> selections) {
        ListIterator pts = nodes.listIterator();
        while(pts.hasNext()) 
        {
        	Draw draw = (Draw)pts.next();
            if (draw.contains(p))
            { 
                if (draw.isSelected())
                {
                    draw.setSelected(false);
                    int index = selections.indexOf(draw.getRepresents());
                    selections.remove(index);
                    return;
                }
                else
                {
                    draw.setSelected(true);
                    selections.add(draw.getRepresents());
                    return;
                }
            }
        }
	}

//********************************************************************************************************
		
	public void selectAll(ArrayList<Object> selections) {
		Draw draw;

        ListIterator pts = nodes.listIterator();
        while(pts.hasNext()) 
        {
        	draw = (Draw)pts.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
        }
	}

//********************************************************************************************************
		
	public boolean contains(Point2D p2d){
		
		Point p = view.getDrawingArea().getViewPoint(p2d);
		
		ListIterator pts = nodes.listIterator();
		while(pts.hasNext()) {
			Draw draw = (Draw)pts.next();
	        if (draw.contains(p))
	        {
	        	return true;
	        }
	    }
		return false;
	}

//********************************************************************************************************
		
	public Assembler getAssembler() {
		return assembler;
	}

//********************************************************************************************************
		
	public void setAssembler(Assembler assembler) {
		this.assembler = assembler;
	}

//********************************************************************************************************
		
	public IView getView() {
		return view;
	}

//********************************************************************************************************
		
	public void setView(IView view) {
		this.view = view;
	}

//********************************************************************************************************
		
	public boolean isOn() {
		return isOn;
	}

//********************************************************************************************************
		
	public void setIsOn(boolean isOn){
		this.isOn = isOn;
	}

//********************************************************************************************************
		
	@SuppressWarnings("static-access")
	public String getLabel() {
		return this.NODES_COMPOSER;
	}


//********************************************************************************************************
}
