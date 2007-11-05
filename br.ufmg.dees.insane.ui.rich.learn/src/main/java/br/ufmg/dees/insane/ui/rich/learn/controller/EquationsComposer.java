package br.ufmg.dees.insane.ui.rich.learn.controller;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.NodalLoadDraw;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.view.LearnViewState;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.PointValues;

//********************************************************************************************************

public class EquationsComposer implements Composable{

	private Assembler assembler;
	private IView view;
	private ArrayList<Draw> equationsDraw  = new ArrayList<Draw>();
	private boolean isOn = true;
	public static final String EQUATIONS_COMPOSER = "EQUATIONS_COMPOSER";
	private NodalLoadVisualizable nodalLoadVisualizable;

//	********************************************************************************************************

	public EquationsComposer(){
	}

//	********************************************************************************************************

	public EquationsComposer(IView view, Assembler assembler){
		this.view = view;
		this.assembler = assembler; 
		this.nodalLoadVisualizable = ((LearnViewState)view.getViewState()).getEquationsVisualizable();
	}

//	********************************************************************************************************

	public void compose() {
		equationsDraw = new ArrayList<Draw>();
		ArrayList<Node> nodes = ((LearnController) view.getController()).getNodesSelection();

		if (nodes.size() < 1){
			return;
		}

		Iterator<Node> it = nodes.iterator();
		while(it.hasNext()){
			Node node = it.next();
			PointValues pv = node.getNodeValues(Node.EQUATIONS);

			if(pv!=null){

				PointValues labels = node.getNodeValues(Node.DOF_LABELS);
				for(int j=0;j<labels.getSize();j++){
					//Equations	DX
					if(labels.getStringPointValue(j).equals("Dx")){
						if(pv.getIntPointValue(j) > 0){
							NodalLoadDraw draw = new NodalLoadDraw.FX(node.getPoint(), this.view, node);
							draw.setRepresents(node);
							draw.setAngle(0);
							draw.setLabel(""+pv.getIntPointValue(j));
							draw.setLoadColor(nodalLoadVisualizable.getColorRX());
							equationsDraw.add(draw);
						}
					}
					//Equations	DY
					if(labels.getStringPointValue(j).equals("Dy")){
						if (pv.getIntPointValue(j) > 0){
							NodalLoadDraw draw = new NodalLoadDraw.FY(node.getPoint(), this.view, node);
							draw.setRepresents(node);
							draw.setAngle(0);
							draw.setLabel(""+pv.getIntPointValue(j));
							draw.setLoadColor(nodalLoadVisualizable.getColorRY());
							equationsDraw.add(draw);
						}
					}
					//Equations	DZ
					if(labels.getStringPointValue(j).equals("Dz")){
						if(pv.getIntPointValue(j) > 0){
							NodalLoadDraw draw = new NodalLoadDraw.FZ(node.getPoint(), this.view, node);
							draw.setRepresents(node);
							draw.setAngle(0);
							draw.setLabel(""+pv.getIntPointValue(j));
							draw.setLoadColor(nodalLoadVisualizable.getColorRZ());
							equationsDraw.add(draw);
						}
					}
					//Equations	RX
					if(labels.getStringPointValue(j).equals("Rx")){
						if(pv.getIntPointValue(j) > 0){
							NodalLoadDraw draw = new NodalLoadDraw.MX(node.getPoint(), this.view, node);
							draw.setRepresents(node);
							draw.setAngle(0);
							draw.setLabel(""+pv.getIntPointValue(j));
							draw.setLoadColor(nodalLoadVisualizable.getColorMX());
							equationsDraw.add(draw);
						}
					}
					//Equations	RY
					if(labels.getStringPointValue(j).equals("Ry")){
						if(pv.getIntPointValue(j) > 0){
							NodalLoadDraw draw = new NodalLoadDraw.MY(node.getPoint(), this.view, node);
							draw.setRepresents(node);
							draw.setAngle(0);
							draw.setLabel(""+pv.getIntPointValue(j));
							draw.setLoadColor(nodalLoadVisualizable.getColorMY());
							equationsDraw.add(draw);
						}
					}
					//Equations	RZ
					if(labels.getStringPointValue(j).equals("Rz")){
						if(pv.getIntPointValue(j) > 0){
							NodalLoadDraw draw = new NodalLoadDraw.MZ(node.getPoint(), this.view, node);
							draw.setRepresents(node);
							draw.setAngle(0);
							draw.setLabel(""+pv.getIntPointValue(j));
							draw.setLoadColor(nodalLoadVisualizable.getColorMZ());
							equationsDraw.add(draw);
						}
					}
				}
			}//end loop vertices
		}
	}

//	********************************************************************************************************

	public boolean contains(Point2D arg0) {
		// TODO Auto-generated method stub
		return false;
	}

//	********************************************************************************************************

	public void draw(Graphics2D g) {
		ListIterator<Draw> sts = equationsDraw.listIterator();
		while(sts.hasNext()) {
			Draw draw = sts.next();

			draw.setLabelColor(nodalLoadVisualizable.getLabelColor());
			draw.setLabelFont(nodalLoadVisualizable.getLabelFontType());
			draw.setLabelOn(nodalLoadVisualizable.isLabelOn());
			draw.setLabelPlace(nodalLoadVisualizable.getLabelPlace());
			draw.setLabelSize(nodalLoadVisualizable.getLabelSize());
			draw.setLabelStyle(nodalLoadVisualizable.getLabelStyle());

			draw.draw(g);
		}
	}

//	********************************************************************************************************

	public void select(Point arg0) {
		// TODO Auto-generated method stub

	}

//	********************************************************************************************************

	public void selectAll() {
		// TODO Auto-generated method stub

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

	public boolean isOn() {
		return isOn;
	}

//	********************************************************************************************************

	public void setIsOn(boolean isOn){
		this.isOn = isOn;
	}

//	********************************************************************************************************

	public String getLabel() {
		return EquationsComposer.EQUATIONS_COMPOSER;
	}

	@Override
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void unSelectAll() {
	}

//	********************************************************************************************************
}
