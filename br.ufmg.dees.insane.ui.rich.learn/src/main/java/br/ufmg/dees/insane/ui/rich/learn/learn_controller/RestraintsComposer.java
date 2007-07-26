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

//********************************************************************************************************
	
public class RestraintsComposer implements Composable{

	private Assembler assembler;
	private IView view;
	private ArrayList<Draw> restraintsDraw  = new ArrayList<Draw>();
	private GeometricTransformation geoTransform;
	private boolean isOn = true;
	public static final String RESTRAINTS_COMPOSER = "RESTRAINTS_COMPOSER";

//********************************************************************************************************
			
	public RestraintsComposer(){
		
	}

//********************************************************************************************************
		
	public RestraintsComposer(IView view, Assembler assembler){
		this.view = view;
		this.assembler = assembler; 
		this.geoTransform = (((LearnViewState)this.view.getViewState()).getGeoTransformViewState()).getGeoTransform();
	}

//********************************************************************************************************
		
	public void compose() {
		restraintsDraw = new ArrayList<Draw>();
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
				
				PointValues labels = node.getNodeValues(Node.DOF_LABELS);
				
				for(int j=0;j<labels.getSize();j++){
					//adding supports and springs
					if(labels.getStringPointValue(j).equals("Dx") && pv.getBooleanPointValue(j)){
						drawDX(node, delta);
					}
					if(labels.getStringPointValue(j).equals("Dy") && pv.getBooleanPointValue(j)){
						drawDY(node, delta);
					}
					if(labels.getStringPointValue(j).equals("Dz") && pv.getBooleanPointValue(j)){
						drawDZ(node, delta);
					}
					if(labels.getStringPointValue(j).equals("Rx") && pv.getBooleanPointValue(j)){
						drawRX(node, delta);
					}
					if(labels.getStringPointValue(j).equals("Ry") && pv.getBooleanPointValue(j)){
						drawRY(node, delta);
					}
					if(labels.getStringPointValue(j).equals("Rz") && pv.getBooleanPointValue(j)){
						drawRZ(node, delta);
					}
				}
				
			}//end loop of vertices
		}
	}

//********************************************************************************************************
		
	//Restraint DX
	public void drawDX(Node node, double delta) {
		IPoint3d p0 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z);
		IPoint3d p1 = new IPoint3d(node.getPoint().x-delta,node.getPoint().y-delta/2,node.getPoint().z+delta/2);
		IPoint3d p2 = new IPoint3d(node.getPoint().x-delta, node.getPoint().y+delta/2,node.getPoint().z+delta/2);
		IPoint3d p3 = new IPoint3d(node.getPoint().x-delta, node.getPoint().y+delta/2,node.getPoint().z-delta/2);
		IPoint3d p4 = new IPoint3d(node.getPoint().x-delta,node.getPoint().y-delta/2,node.getPoint().z-delta/2);
		
		Draw draw = new RestraintsDraw.X(transform(p0),transform(p1),transform(p2),transform(p3),transform(p4));
		draw.setRepresents(node);
		restraintsDraw.add(draw);
	}

//********************************************************************************************************
		
	//Restraint DY
	public void drawDY(Node node, double delta) {
		IPoint3d p0 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z);
		IPoint3d p1 = new IPoint3d(node.getPoint().x-delta/2,node.getPoint().y-delta,node.getPoint().z+delta/2);
		IPoint3d p2 = new IPoint3d(node.getPoint().x+delta/2, node.getPoint().y-delta,node.getPoint().z+delta/2);
		IPoint3d p3 = new IPoint3d(node.getPoint().x+delta/2, node.getPoint().y-delta,node.getPoint().z-delta/2);
		IPoint3d p4 = new IPoint3d(node.getPoint().x-delta/2,node.getPoint().y-delta,node.getPoint().z-delta/2);
		
		Draw draw = new RestraintsDraw.Y(transform(p0),transform(p1),transform(p2),transform(p3),transform(p4));
		draw.setRepresents(node);
		restraintsDraw.add(draw);
	}

//********************************************************************************************************
		
	//Restraint DZ
	public void drawDZ(Node node, double delta) {
		IPoint3d p0 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z);
		IPoint3d p1 = new IPoint3d(node.getPoint().x-delta/2,node.getPoint().y-delta/2,node.getPoint().z-delta);
		IPoint3d p2 = new IPoint3d(node.getPoint().x+delta/2, node.getPoint().y-delta/2,node.getPoint().z-delta);
		IPoint3d p3 = new IPoint3d(node.getPoint().x+delta/2, node.getPoint().y+delta/2,node.getPoint().z-delta);
		IPoint3d p4 = new IPoint3d(node.getPoint().x-delta/2,node.getPoint().y+delta/2,node.getPoint().z-delta);

		Draw draw = new RestraintsDraw.Z(transform(p0),transform(p1),transform(p2),transform(p3),transform(p4));
		draw.setRepresents(node);
		restraintsDraw.add(draw);
	}

//********************************************************************************************************
		
	//Restraint RX
	public void drawRX(Node node, double delta) {
		IPoint3d p0 = new IPoint3d(node.getPoint().x,node.getPoint().y,node.getPoint().z);
		IPoint3d p1 = new IPoint3d(node.getPoint().x,node.getPoint().y-delta/2,node.getPoint().z+delta/2);
		IPoint3d p2 = new IPoint3d(node.getPoint().x,node.getPoint().y+delta/2,node.getPoint().z+delta/2);
		IPoint3d p3 = new IPoint3d(node.getPoint().x,node.getPoint().y+delta/2,node.getPoint().z-delta/2);
		IPoint3d p4 = new IPoint3d(node.getPoint().x,node.getPoint().y-delta/2,node.getPoint().z-delta/2);
		IPoint3d p5 = new IPoint3d(node.getPoint().x,node.getPoint().y,node.getPoint().z);

		Draw draw = new RestraintsDraw.RX(transform(p0),transform(p1),transform(p2),transform(p3),transform(p4),transform(p5));
		draw.setRepresents(node);
		restraintsDraw.add(draw);
	}

//********************************************************************************************************
		
	//Restraint RY
	public void drawRY(Node node, double delta) {
		IPoint3d p0 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z);
		IPoint3d p1 = new IPoint3d(node.getPoint().x+delta/2,node.getPoint().y,node.getPoint().z+delta/2);
		IPoint3d p2 = new IPoint3d(node.getPoint().x-delta/2, node.getPoint().y,node.getPoint().z+delta/2);
		IPoint3d p3 = new IPoint3d(node.getPoint().x-delta/2, node.getPoint().y,node.getPoint().z-delta/2);
		IPoint3d p4 = new IPoint3d(node.getPoint().x+delta/2,node.getPoint().y,node.getPoint().z-delta/2);
		IPoint3d p5 = new IPoint3d(node.getPoint().x,node.getPoint().y,node.getPoint().z);

		Draw draw = new RestraintsDraw.RY(transform(p0),transform(p1),transform(p2),transform(p3),transform(p4),transform(p5));
		draw.setRepresents(node);
		restraintsDraw.add(draw);
	}

//********************************************************************************************************
		
	//Restraint RZ
	public void drawRZ(Node node, double delta) {
		IPoint3d p0 = new IPoint3d(node.getPoint().x, node.getPoint().y,node.getPoint().z);
		IPoint3d p1 = new IPoint3d(node.getPoint().x+delta/2,node.getPoint().y+delta/2,node.getPoint().z);
		IPoint3d p2 = new IPoint3d(node.getPoint().x-delta/2, node.getPoint().y+delta/2,node.getPoint().z);
		IPoint3d p3 = new IPoint3d(node.getPoint().x-delta/2, node.getPoint().y-delta/2,node.getPoint().z);
		IPoint3d p4 = new IPoint3d(node.getPoint().x+delta/2,node.getPoint().y-delta/2,node.getPoint().z);
		IPoint3d p5 = new IPoint3d(node.getPoint().x,node.getPoint().y,node.getPoint().z);

		Draw draw = new RestraintsDraw.RZ(transform(p0),transform(p1),transform(p2),transform(p3),transform(p4),transform(p5));
		draw.setRepresents(node);
		restraintsDraw.add(draw);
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
		
	public boolean contains(Point2D arg0) {
		// TODO Auto-generated method stub
		return false;
	}

//********************************************************************************************************
		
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

//********************************************************************************************************
		
	public void select(Point arg0, ArrayList<Object> arg1) {
		// TODO Auto-generated method stub
		
	}

//********************************************************************************************************
		
	public void selectAll(ArrayList<Object> selections) {
		// TODO Auto-generated method stub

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
		return this.RESTRAINTS_COMPOSER;
	}

//***********************************************************************************************************************
}
