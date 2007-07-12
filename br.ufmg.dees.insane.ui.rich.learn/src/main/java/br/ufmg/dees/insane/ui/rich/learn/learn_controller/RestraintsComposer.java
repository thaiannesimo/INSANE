package br.ufmg.dees.insane.ui.rich.learn.learn_controller;

import java.awt.BasicStroke;
import java.awt.Color;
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
import br.ufmg.dees.insane.draw.RestraintsDraw;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.GeometricTransformation;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnViewState;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.PointValues;

public class RestraintsComposer implements Composable{

	private Assembler assembler;
	private IView view;
	private ArrayList<Draw> restraintsDraw  = new ArrayList<Draw>();
	private GeometricTransformation geoTransform;
	private boolean isOn = true;
	
	public RestraintsComposer(){
		
	}
	
	public RestraintsComposer(IView view, Assembler assembler){
		this.view = view;
		this.assembler = assembler; 
		this.geoTransform = (((LearnViewState)this.view.getViewState()).getGeoTransformViewState()).getGeoTransform();
	}
	
	public void compose() {
		restraintsDraw = new ArrayList<Draw>();
		IMatrix m = geoTransform.getMatrix();
		ArrayList nodes = this.assembler.getModel().getNodesList();
		
		//compute the delta value
		Node n = (Node)nodes.get(0);
		IPoint3d aux = n.getPoint();
		Point auxView = view.getDrawingArea().getViewPoint(aux.x,aux.y);
		Point auxView2 = new Point(auxView.x+10,auxView.y+10);
		IPoint3d aux2 = new IPoint3d(view.getDrawingArea().getWorldPoint(auxView2));
		double delta = aux2.distance(aux);
		
		Iterator it = nodes.iterator();
		while(it.hasNext()){
			Node node = (Node)it.next();
			PointValues pv = node.getNodeValues(Node.RESTRAINTS);
			if(pv!=null){
				boolean Rdx = false;
				boolean Rdy = false;
				boolean Rdz = false; 
				boolean Rrx = false;
				boolean Rry = false;
				boolean Rrz = false;
				PointValues labels = node.getNodeValues(Node.DOF_LABELS);
				
				for(int j=0;j<labels.getSize();j++){
					//adding supports and springs
					if(labels.getStringPointValue(j).equals("Dx") && pv.getBooleanPointValue(j)){
						Rdx = true;
					}
					if(labels.getStringPointValue(j).equals("Dy") && pv.getBooleanPointValue(j)){
						Rdy = true;
					}
					if(labels.getStringPointValue(j).equals("Dz") && pv.getBooleanPointValue(j)){
						Rdz = true;
					}
					if(labels.getStringPointValue(j).equals("Rx") && pv.getBooleanPointValue(j)){
						Rrx = true;
					}
					if(labels.getStringPointValue(j).equals("Ry") && pv.getBooleanPointValue(j)){
						Rry = true;
					}
					if(labels.getStringPointValue(j).equals("Rz") && pv.getBooleanPointValue(j)){
						Rrz = true;
					}
				}
				
				//Restraints DX
				if (Rdx) { 
					IPoint3d p0 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z);
					IPoint3d p1 = new IPoint3d(node.getPoint().x-delta,node.getPoint().y-delta/2,node.getPoint().z+delta/2);
					IPoint3d p2 = new IPoint3d(node.getPoint().x-delta, node.getPoint().y+delta/2,node.getPoint().z+delta/2);
					IPoint3d p3 = new IPoint3d(node.getPoint().x-delta, node.getPoint().y+delta/2,node.getPoint().z-delta/2);
					IPoint3d p4 = new IPoint3d(node.getPoint().x-delta,node.getPoint().y-delta/2,node.getPoint().z-delta/2);

					IMatrix pt = new IMatrix(1,4);
					pt.setElement(0,0,p0.x);
					pt.setElement(0,1,p0.y);
					pt.setElement(0,2,p0.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					double x = pt.getElement(0,0);
					double y = pt.getElement(0,1);
					Point pd0 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p1.x);
					pt.setElement(0,1,p1.y);
					pt.setElement(0,2,p1.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd1 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p2.x);
					pt.setElement(0,1,p2.y);
					pt.setElement(0,2,p2.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd2 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p3.x);
					pt.setElement(0,1,p3.y);
					pt.setElement(0,2,p3.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd3 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p4.x);
					pt.setElement(0,1,p4.y);
					pt.setElement(0,2,p4.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd4 = new Point(view.getDrawingArea().getViewPoint(x,y));

					Draw draw = new RestraintsDraw.X(pd0,pd1,pd2,pd3,pd4);
					draw.setRepresents(node);
					restraintsDraw.add(draw);
				}

				//Restraints DY
				if (Rdy) { 
					IPoint3d p0 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z);
					IPoint3d p1 = new IPoint3d(node.getPoint().x-delta/2,node.getPoint().y-delta,node.getPoint().z+delta/2);
					IPoint3d p2 = new IPoint3d(node.getPoint().x+delta/2, node.getPoint().y-delta,node.getPoint().z+delta/2);
					IPoint3d p3 = new IPoint3d(node.getPoint().x+delta/2, node.getPoint().y-delta,node.getPoint().z-delta/2);
					IPoint3d p4 = new IPoint3d(node.getPoint().x-delta/2,node.getPoint().y-delta,node.getPoint().z-delta/2);

					IMatrix pt = new IMatrix(1,4);
					pt.setElement(0,0,p0.x);
					pt.setElement(0,1,p0.y);
					pt.setElement(0,2,p0.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					double x = pt.getElement(0,0);
					double y = pt.getElement(0,1);
					Point pd0 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p1.x);
					pt.setElement(0,1,p1.y);
					pt.setElement(0,2,p1.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd1 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p2.x);
					pt.setElement(0,1,p2.y);
					pt.setElement(0,2,p2.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd2 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p3.x);
					pt.setElement(0,1,p3.y);
					pt.setElement(0,2,p3.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd3 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p4.x);
					pt.setElement(0,1,p4.y);
					pt.setElement(0,2,p4.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd4 = new Point(view.getDrawingArea().getViewPoint(x,y));

					Draw draw = new RestraintsDraw.Y(pd0,pd1,pd2,pd3,pd4);
					draw.setRepresents(node);
					restraintsDraw.add(draw);
				} 

				//Restraints DZ
				if (Rdz) { 
					IPoint3d p0 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z);
					IPoint3d p1 = new IPoint3d(node.getPoint().x-delta/2,node.getPoint().y-delta/2,node.getPoint().z-delta);
					IPoint3d p2 = new IPoint3d(node.getPoint().x+delta/2, node.getPoint().y-delta/2,node.getPoint().z-delta);
					IPoint3d p3 = new IPoint3d(node.getPoint().x+delta/2, node.getPoint().y+delta/2,node.getPoint().z-delta);
					IPoint3d p4 = new IPoint3d(node.getPoint().x-delta/2,node.getPoint().y+delta/2,node.getPoint().z-delta);

					IMatrix pt = new IMatrix(1,4);
					pt.setElement(0,0,p0.x);
					pt.setElement(0,1,p0.y);
					pt.setElement(0,2,p0.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					double x = pt.getElement(0,0);
					double y = pt.getElement(0,1);
					Point pd0 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p1.x);
					pt.setElement(0,1,p1.y);
					pt.setElement(0,2,p1.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd1 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p2.x);
					pt.setElement(0,1,p2.y);
					pt.setElement(0,2,p2.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd2 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p3.x);
					pt.setElement(0,1,p3.y);
					pt.setElement(0,2,p3.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd3 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p4.x);
					pt.setElement(0,1,p4.y);
					pt.setElement(0,2,p4.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd4 = new Point(view.getDrawingArea().getViewPoint(x,y));

					Draw draw = new RestraintsDraw.Z(pd0,pd1,pd2,pd3,pd4);
					draw.setRepresents(node);
					restraintsDraw.add(draw);
				}

				//Restraint RX
				if (Rrx) { 
					IPoint3d p0 = new IPoint3d(node.getPoint().x,node.getPoint().y,node.getPoint().z);
					IPoint3d p1 = new IPoint3d(node.getPoint().x,node.getPoint().y-delta/2,node.getPoint().z+delta/2);
					IPoint3d p2 = new IPoint3d(node.getPoint().x,node.getPoint().y+delta/2,node.getPoint().z+delta/2);
					IPoint3d p3 = new IPoint3d(node.getPoint().x,node.getPoint().y+delta/2,node.getPoint().z-delta/2);
					IPoint3d p4 = new IPoint3d(node.getPoint().x,node.getPoint().y-delta/2,node.getPoint().z-delta/2);
					IPoint3d p5 = new IPoint3d(node.getPoint().x,node.getPoint().y,node.getPoint().z);

					IMatrix pt = new IMatrix(1,4);
					pt.setElement(0,0,p0.x);
					pt.setElement(0,1,p0.y);
					pt.setElement(0,2,p0.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					double x = pt.getElement(0,0);
					double y = pt.getElement(0,1);
					Point pd0 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p1.x);
					pt.setElement(0,1,p1.y);
					pt.setElement(0,2,p1.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd1 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p2.x);
					pt.setElement(0,1,p2.y);
					pt.setElement(0,2,p2.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd2 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p3.x);
					pt.setElement(0,1,p3.y);
					pt.setElement(0,2,p3.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd3 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p4.x);
					pt.setElement(0,1,p4.y);
					pt.setElement(0,2,p4.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd4 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p5.x);
					pt.setElement(0,1,p5.y);
					pt.setElement(0,2,p5.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd5 = new Point(view.getDrawingArea().getViewPoint(x,y));

					Draw draw = new RestraintsDraw.RX(pd0,pd1,pd2,pd3,pd4,pd5);
					draw.setRepresents(node);
					restraintsDraw.add(draw);
				}

				//Restraint RY
				if (Rry) { 
					IPoint3d p0 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z);
					IPoint3d p1 = new IPoint3d(node.getPoint().x+delta/2,node.getPoint().y,node.getPoint().z+delta/2);
					IPoint3d p2 = new IPoint3d(node.getPoint().x-delta/2, node.getPoint().y,node.getPoint().z+delta/2);
					IPoint3d p3 = new IPoint3d(node.getPoint().x-delta/2, node.getPoint().y,node.getPoint().z-delta/2);
					IPoint3d p4 = new IPoint3d(node.getPoint().x+delta/2,node.getPoint().y,node.getPoint().z-delta/2);
					IPoint3d p5 = new IPoint3d(node.getPoint().x,node.getPoint().y,node.getPoint().z);

					IMatrix pt = new IMatrix(1,4);
					pt.setElement(0,0,p0.x);
					pt.setElement(0,1,p0.y);
					pt.setElement(0,2,p0.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					double x = pt.getElement(0,0);
					double y = pt.getElement(0,1);
					//double z = pt.getElement(0,2);
					Point pd0 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p1.x);
					pt.setElement(0,1,p1.y);
					pt.setElement(0,2,p1.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					//z = pt.getElement(0,2);
					Point pd1 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p2.x);
					pt.setElement(0,1,p2.y);
					pt.setElement(0,2,p2.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					//z = pt.getElement(0,2);
					Point pd2 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p3.x);
					pt.setElement(0,1,p3.y);
					pt.setElement(0,2,p3.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					//z = pt.getElement(0,2);
					Point pd3 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p4.x);
					pt.setElement(0,1,p4.y);
					pt.setElement(0,2,p4.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					//z = pt.getElement(0,2);
					Point pd4 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p5.x);
					pt.setElement(0,1,p5.y);
					pt.setElement(0,2,p5.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd5 = new Point(view.getDrawingArea().getViewPoint(x,y));

					Draw draw = new RestraintsDraw.RY(pd0,pd1,pd2,pd3,pd4,pd5);
					draw.setRepresents(node);
					restraintsDraw.add(draw);
				}

				//Restraint RZ
				if (Rrz) { 
					IPoint3d p0 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z);
					IPoint3d p1 = new IPoint3d(node.getPoint().x+delta/2,node.getPoint().y+delta/2,node.getPoint().z);
					IPoint3d p2 = new IPoint3d(node.getPoint().x-delta/2, node.getPoint().y+delta/2,node.getPoint().z);
					IPoint3d p3 = new IPoint3d(node.getPoint().x-delta/2, node.getPoint().y-delta/2,node.getPoint().z);
					IPoint3d p4 = new IPoint3d(node.getPoint().x+delta/2,node.getPoint().y-delta/2,node.getPoint().z);
					IPoint3d p5 = new IPoint3d(node.getPoint().x,node.getPoint().y,node.getPoint().z);

					IMatrix pt = new IMatrix(1,4);
					pt.setElement(0,0,p0.x);
					pt.setElement(0,1,p0.y);
					pt.setElement(0,2,p0.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					double x = pt.getElement(0,0);
					double y = pt.getElement(0,1);
					Point pd0 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p1.x);
					pt.setElement(0,1,p1.y);
					pt.setElement(0,2,p1.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd1 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p2.x);
					pt.setElement(0,1,p2.y);
					pt.setElement(0,2,p2.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd2 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p3.x);
					pt.setElement(0,1,p3.y);
					pt.setElement(0,2,p3.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd3 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p4.x);
					pt.setElement(0,1,p4.y);
					pt.setElement(0,2,p4.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd4 = new Point(view.getDrawingArea().getViewPoint(x,y));

					pt = new IMatrix(1,4);
					pt.setElement(0,0,p5.x);
					pt.setElement(0,1,p5.y);
					pt.setElement(0,2,p5.z);
					pt.setElement(0,3,1);
					pt.mul(m);
					x = pt.getElement(0,0);
					y = pt.getElement(0,1);
					Point pd5 = new Point(view.getDrawingArea().getViewPoint(x,y));

					Draw draw = new RestraintsDraw.RZ(pd0,pd1,pd2,pd3,pd4,pd5);
					draw.setRepresents(node);
					restraintsDraw.add(draw);

			}//end loop of vertices
			}
			
			
				
			
		}
	}

	
	
	public boolean contains(Point2D arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	public void draw(Graphics2D g) {
		//Draws supports
		Draw draw;
		g.setColor(Color.GREEN);
		g.setStroke(new BasicStroke((float)1.0, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		ListIterator sts = restraintsDraw.listIterator();
		while(sts.hasNext()) {
			draw = (Draw)sts.next();
			draw.draw(g);
		}
	}

	public void select(Point arg0, ArrayList<Object> arg1) {
		// TODO Auto-generated method stub
		
	}
	
	public Assembler getAssembler() {
		return assembler;
	}

	public void setAssembler(Assembler assembler) {
		this.assembler = assembler;
	}
	
	public boolean isOn() {
		return isOn;
	}
	
	public void setIsOn(boolean isOn){
		this.isOn = isOn;
	}

	public String getLabel() {
		return "RestraintsComposer";
	}

//***********************************************************************************************************************
}
