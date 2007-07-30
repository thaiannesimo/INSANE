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
import br.ufmg.dees.insane.draw.NodalAttributesDraw;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.GeometricTransformation;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnViewState;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.PointValues;

//********************************************************************************************************

public class EquationsComposer implements Composable{

	private Assembler assembler;
	private IView view;
	private ArrayList<Draw> equationsDraw  = new ArrayList<Draw>();
	private GeometricTransformation geoTransform;
	private boolean isOn = true;
	public static final String EQUATIONS_COMPOSER = "EQUATIONS_COMPOSER";
	
//********************************************************************************************************
	
	public EquationsComposer(){
		
	}
	
//********************************************************************************************************
	
	public EquationsComposer(IView view, Assembler assembler){
		this.view = view;
		this.assembler = assembler; 
		this.geoTransform = (((LearnViewState)this.view.getViewState()).getGeoTransformViewState()).getGeoTransform();
	}
	
//********************************************************************************************************
	
	public void compose() {
		equationsDraw = new ArrayList<Draw>();
		
		ArrayList<Node> nodes = ((LearnController) view.getController()).getNodesSelection();
		
		if (nodes.size() < 1){
			return;
		}
		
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
			System.out.println("pv size = "+pv.getSize());
			if(pv!=null){
			
				PointValues labels = node.getNodeValues(Node.DOF_LABELS);
				
				for(int j=0;j<labels.getSize();j++){
					//adding supports and springs
					if(labels.getStringPointValue(j).equals("Dx")){
						if(pv.getIntPointValue(j) > 0){
							drawDX(node, delta, pv.getIntPointValue(j));
						}
					}
					if(labels.getStringPointValue(j).equals("Dy")){
						if (pv.getIntPointValue(j) > 0){
							drawDY(node, delta, pv.getIntPointValue(j));
						}
					}
					if(labels.getStringPointValue(j).equals("Dz")){
						if(pv.getIntPointValue(j) > 0){
							drawDZ(node, delta, pv.getIntPointValue(j));
						}
					}
					if(labels.getStringPointValue(j).equals("Rx")){
						if(pv.getIntPointValue(j) > 0){
							drawRX(node, delta, pv.getIntPointValue(j));
						}
					}
					if(labels.getStringPointValue(j).equals("Ry")){
						if(pv.getIntPointValue(j) > 0){
							drawRY(node, delta, pv.getIntPointValue(j));
						}
					}
					if(labels.getStringPointValue(j).equals("Rz")){
						if(pv.getIntPointValue(j) > 0){
							drawRZ(node, delta, pv.getIntPointValue(j));
						}
					}
				}
			}//end loop vertices
		}
	}

//********************************************************************************************************
	
	//Equations	DX
	public void drawDX(Node node, double delta, int neq) {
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
			pd[i] = transform(paux);
		}
		
		Draw draw = new NodalAttributesDraw.X(pd,""+neq);
		draw.setRepresents(node);
		equationsDraw.add(draw);
	}
	
//********************************************************************************************************
	
	//Equations	DY
	public void drawDY(Node node, double delta, int neq) {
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
			pd[i] = transform(paux);
		}
		Draw draw = new NodalAttributesDraw.Y(pd,""+neq);
		draw.setRepresents(node);
		equationsDraw.add(draw);
	}
	
//********************************************************************************************************
	
	//Equations	DZ
	public void drawDZ(Node node, double delta, int neq) {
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
			pd[i] = transform(paux);
		}
		Draw draw = new NodalAttributesDraw.Z(pd,""+neq);
		draw.setRepresents(node);
		equationsDraw.add(draw);
	}
	
//********************************************************************************************************
	
	//Equations	RX
	public void drawRX(Node node, double delta, int neq) {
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
			pd[i] = transform(paux);
		}
		Draw draw = new NodalAttributesDraw.MX(pd,""+neq);
		draw.setRepresents(node);
		equationsDraw.add(draw);
	}
	
//********************************************************************************************************
	
	//Equations	RY
	public void drawRY(Node node, double delta, int neq) {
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
			pd[i] = transform(paux);
		}
		Draw draw = new NodalAttributesDraw.MY(pd,""+neq);
		draw.setRepresents(node);
		equationsDraw.add(draw);
	}
	
//********************************************************************************************************
	
	//Equations	RZ
	public void drawRZ(Node node, double delta, int neq) {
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
			pd[i] = transform(paux);
		}
		Draw draw = new NodalAttributesDraw.MZ(pd,""+neq);
		draw.setRepresents(node);
		equationsDraw.add(draw);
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
		ListIterator sts = equationsDraw.listIterator();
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
		return this.EQUATIONS_COMPOSER;
	}
	
//********************************************************************************************************
}
