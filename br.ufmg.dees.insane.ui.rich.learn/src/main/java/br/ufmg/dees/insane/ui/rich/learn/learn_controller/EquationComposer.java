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
import br.ufmg.dees.insane.draw.NodalLoadDraw;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.GeometricTransformation;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnViewState;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.PointValues;

public class EquationComposer implements Composable{

	private Assembler assembler;
	private IView view;
	private ArrayList<Draw> equationsDraw  = new ArrayList<Draw>();
	private GeometricTransformation geoTransform;
	private boolean isOn = true;
	
	public EquationComposer(){
		
	}
	
	public EquationComposer(IView view, Assembler assembler){
		this.view = view;
		this.assembler = assembler; 
		this.geoTransform = (((LearnViewState)this.view.getViewState()).getGeoTransformViewState()).getGeoTransform();
	}
	
	public void compose() {
		equationsDraw = new ArrayList<Draw>();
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
			PointValues pv = node.getNodeValues(Node.EQUATIONS);
			if(pv!=null){
				int nLFx = 0;
				int nLFy = 0;
				int nLFz = 0;
				int nLMx = 0;
				int nLMy = 0;
				int nLMz = 0;
				PointValues labels = node.getNodeValues(Node.DOF_LABELS);
				
				for(int j=0;j<labels.getSize();j++){
					//adding supports and springs
					if(labels.getStringPointValue(j).equals("Dx")){
						nLFx = pv.getIntPointValue(j);
					}
					if(labels.getStringPointValue(j).equals("Dy")){
						nLFy =  pv.getIntPointValue(j);;
					}
					if(labels.getStringPointValue(j).equals("Dz")){
						nLFz =  pv.getIntPointValue(j);;
					}
					if(labels.getStringPointValue(j).equals("Rx")){
						nLMx =  pv.getIntPointValue(j);;
					}
					if(labels.getStringPointValue(j).equals("Ry")){
						nLMy =  pv.getIntPointValue(j);;
					}
					if(labels.getStringPointValue(j).equals("Rz")){
						nLMz =  pv.getIntPointValue(j);;
					}
				}
				
				if (nLFx>0) { 
						ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
						IPoint3d p0 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z);
						points.add(p0);
						IPoint3d p1 = new IPoint3d(node.getPoint().x-delta/3,node.getPoint().y-delta/10,node.getPoint().z);
						points.add(p1);
						IPoint3d p2 = new IPoint3d(node.getPoint().x-delta/3, node.getPoint().y+delta/10,node.getPoint().z);
						points.add(p2);
						IPoint3d p3 = new IPoint3d(node.getPoint().x-2*delta, node.getPoint().y,node.getPoint().z);
						points.add(p3);

						Point[] pd = new Point[points.size()];

						for (int i = 0; i < points.size(); i++) {
							IPoint3d paux = points.get(i);
							IMatrix pt = new IMatrix(1,4);
							pt.setElement(0,0,paux.x);
							pt.setElement(0,1,paux.y);
							pt.setElement(0,2,paux.z);
							pt.setElement(0,3,1);
							pt.mul(m);
							double x = pt.getElement(0,0);
							double y = pt.getElement(0,1);
							Point pdaux = new Point(view.getDrawingArea().getViewPoint(x,y));
							pd[i] = pdaux;
						}
						Draw draw = new NodalLoadDraw.X(pd[0],pd[1],pd[2], pd[3]);
						draw.setRepresents(node);
						equationsDraw.add(draw);

				}

				if (nLFy>0) { 
						ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
						IPoint3d p0 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z);
						points.add(p0);
						IPoint3d p1 = new IPoint3d(node.getPoint().x-delta/10,node.getPoint().y+delta/3,node.getPoint().z);
						points.add(p1);
						IPoint3d p2 = new IPoint3d(node.getPoint().x+delta/10, node.getPoint().y+delta/3,node.getPoint().z);
						points.add(p2);
						IPoint3d p3 = new IPoint3d(node.getPoint().x, node.getPoint().y+2*delta,node.getPoint().z);
						points.add(p3);

						Point[] pd = new Point[points.size()];

						for (int i = 0; i < points.size(); i++) {
							IPoint3d paux = points.get(i);
							IMatrix pt = new IMatrix(1,4);
							pt.setElement(0,0,paux.x);
							pt.setElement(0,1,paux.y);
							pt.setElement(0,2,paux.z);
							pt.setElement(0,3,1);
							pt.mul(m);
							double x = pt.getElement(0,0);
							double y = pt.getElement(0,1);
							Point pdaux = new Point(view.getDrawingArea().getViewPoint(x,y));
							pd[i] = pdaux;
						}
						Draw draw = new NodalLoadDraw.Y(pd[0],pd[1],pd[2], pd[3]);
						draw.setRepresents(node);
						equationsDraw.add(draw);

				}
				if (nLFz>0) { 
					ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
					IPoint3d p0 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z);
					points.add(p0);
					IPoint3d p1 = new IPoint3d(node.getPoint().x+delta/10,node.getPoint().y+delta/10,node.getPoint().z+delta/5);
					points.add(p1);
					IPoint3d p2 = new IPoint3d(node.getPoint().x-delta/10, node.getPoint().y-delta/10,node.getPoint().z+delta/5);
					points.add(p2);
					IPoint3d p3 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z+delta);
					points.add(p3);

					Point[] pd = new Point[points.size()];
					for (int i = 0; i < points.size(); i++) {
						IPoint3d paux = points.get(i);
						IMatrix pt = new IMatrix(1,4);
						pt.setElement(0,0,paux.x);
						pt.setElement(0,1,paux.y);
						pt.setElement(0,2,paux.z);
						pt.setElement(0,3,1);
						pt.mul(m);
						double x = pt.getElement(0,0);
						double y = pt.getElement(0,1);
						Point pdaux = new Point(view.getDrawingArea().getViewPoint(x,y));
						pd[i] = pdaux;
					}
					Draw draw = new NodalLoadDraw.Z(pd[0],pd[1],pd[2], pd[3]);
					draw.setRepresents(node);
					equationsDraw.add(draw);
				}

				if (nLMx>0) { 
					ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
					IPoint3d p0 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z);
					points.add(p0);
					IPoint3d p1 = new IPoint3d(node.getPoint().x-delta/3,node.getPoint().y-delta/10,node.getPoint().z);
					points.add(p1);
					IPoint3d p2 = new IPoint3d(node.getPoint().x-delta/3, node.getPoint().y+delta/10,node.getPoint().z);
					points.add(p2);
					IPoint3d p3 = new IPoint3d(node.getPoint().x-delta/3, node.getPoint().y,node.getPoint().z);
					points.add(p3);
					IPoint3d p4 = new IPoint3d(node.getPoint().x-2*delta/3, node.getPoint().y-delta/10,node.getPoint().z);
					points.add(p4);
					IPoint3d p5 = new IPoint3d(node.getPoint().x-2*delta/3, node.getPoint().y+delta/10,node.getPoint().z);
					points.add(p5);
					IPoint3d p6 = new IPoint3d(node.getPoint().x-delta, node.getPoint().y,node.getPoint().z);
					points.add(p6);

					Point[] pd = new Point[points.size()];

					for (int i = 0; i < points.size(); i++) {
						IPoint3d paux = points.get(i);
						IMatrix pt = new IMatrix(1,4);
						pt.setElement(0,0,paux.x);
						pt.setElement(0,1,paux.y);
						pt.setElement(0,2,paux.z);
						pt.setElement(0,3,1);
						pt.mul(m);
						double x = pt.getElement(0,0);
						double y = pt.getElement(0,1);
						Point pdaux = new Point(view.getDrawingArea().getViewPoint(x,y));
						pd[i] = pdaux;
					}
					Draw draw = new NodalLoadDraw.MX(pd);
					draw.setRepresents(node);
					equationsDraw.add(draw);
				}

				if (nLMy>0) { 
					ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
					IPoint3d p0 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z);
					points.add(p0);
					IPoint3d p1 = new IPoint3d(node.getPoint().x-delta/10,node.getPoint().y-delta/3,node.getPoint().z);
					points.add(p1);
					IPoint3d p2 = new IPoint3d(node.getPoint().x+delta/10, node.getPoint().y-delta/3,node.getPoint().z);
					points.add(p2);
					IPoint3d p3 = new IPoint3d(node.getPoint().x, node.getPoint().y-delta/3,node.getPoint().z);
					points.add(p3);
					IPoint3d p4 = new IPoint3d(node.getPoint().x-delta/10, node.getPoint().y-2*delta/3,node.getPoint().z);
					points.add(p4);
					IPoint3d p5 = new IPoint3d(node.getPoint().x+delta/10, node.getPoint().y-2*delta/3,node.getPoint().z);
					points.add(p5);
					IPoint3d p6 = new IPoint3d(node.getPoint().x, node.getPoint().y-delta,node.getPoint().z);
					points.add(p6);

					Point[] pd = new Point[points.size()];

					for (int i = 0; i < points.size(); i++) {
						IPoint3d paux = points.get(i);
						IMatrix pt = new IMatrix(1,4);
						pt.setElement(0,0,paux.x);
						pt.setElement(0,1,paux.y);
						pt.setElement(0,2,paux.z);
						pt.setElement(0,3,1);
						pt.mul(m);
						double x = pt.getElement(0,0);
						double y = pt.getElement(0,1);
						Point pdaux = new Point(view.getDrawingArea().getViewPoint(x,y));
						pd[i] = pdaux;
					}
					Draw draw = new NodalLoadDraw.MX(pd);
					draw.setRepresents(node);
					equationsDraw.add(draw);
				}

				if (nLMz>0) { 
					ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
					IPoint3d p0 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z);
					points.add(p0);
					IPoint3d p1 = new IPoint3d(node.getPoint().x-delta/10,node.getPoint().y,node.getPoint().z+delta/3);
					points.add(p1);
					IPoint3d p2 = new IPoint3d(node.getPoint().x+delta/10, node.getPoint().y,node.getPoint().z+delta/3);
					points.add(p2);
					IPoint3d p3 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z+delta/3);
					points.add(p3);
					IPoint3d p4 = new IPoint3d(node.getPoint().x-delta/10, node.getPoint().y,node.getPoint().z+2*delta/3);
					points.add(p4);
					IPoint3d p5 = new IPoint3d(node.getPoint().x+delta/10, node.getPoint().y,node.getPoint().z+2*delta/3);
					points.add(p5);
					IPoint3d p6 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z+delta);
					points.add(p6);

					Point[] pd = new Point[points.size()];

					for (int i = 0; i < points.size(); i++) {
						IPoint3d paux = points.get(i);
						IMatrix pt = new IMatrix(1,4);
						pt.setElement(0,0,paux.x);
						pt.setElement(0,1,paux.y);
						pt.setElement(0,2,paux.z);
						pt.setElement(0,3,1);
						pt.mul(m);
						double x = pt.getElement(0,0);
						double y = pt.getElement(0,1);
						Point pdaux = new Point(view.getDrawingArea().getViewPoint(x,y));
						pd[i] = pdaux;
					}
					Draw draw = new NodalLoadDraw.MX(pd);
					draw.setRepresents(node);
					equationsDraw.add(draw);
				}

			}//end loop vertices
			
				
			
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
		ListIterator sts = equationsDraw.listIterator();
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
		return "EquationComposer";
	}
	
//***********************************************************************************************************************
}
