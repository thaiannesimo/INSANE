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
import br.ufmg.dees.insane.draw.ElementDraw;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnViewState;
import br.ufmg.dees.insane.util.IPoint3d;

//********************************************************************************************************

public class ElementsComposer implements Composable{

    private Assembler assembler;
    private IView view;
    private ArrayList<Draw> elements  = new ArrayList<Draw>();
    private boolean isOn = true;
    public static final String ELEMENTS_COMPOSER = "ELEMENTS_COMPOSER";

//  ********************************************************************************************************	

    public ElementsComposer(){

    }

//  ********************************************************************************************************	

    public ElementsComposer(IView view, Assembler assembler){
        this.view = view;
        this.assembler = assembler; 
    }

//  ********************************************************************************************************	

    public void compose() {
        elements = new ArrayList<Draw>();

        Element element;
        Iterator<Element> it = assembler.getModel().getElementsList().iterator();
        while(it.hasNext()){
            element = it.next();
            Iterator<ElementNode> incid = element.getIncidence().iterator();
            ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();

            while(incid.hasNext()){
                Node node = incid.next();
                points.add(node.getPoint());
            }

            ElementDraw draw = new ElementDraw(points,this.view ,element);
            draw.setBoundaryOn((((LearnViewState)this.view.getViewState())).getFaceViewState().isBoundaryOn());
            draw.setFillOn((((LearnViewState)this.view.getViewState())).getFaceViewState().isFillOn());
            draw.setFillType((((LearnViewState)this.view.getViewState())).getFaceViewState().getFillType());
            draw.setIntensity((((LearnViewState)this.view.getViewState())).getFaceViewState().getIntensity());
            // draw.setLineWidth((((LearnViewState)this.view.getViewState())).getFaceViewState().getLineWidth());
            // draw.setFaceColor((((LearnViewState)this.view.getViewState())).getFaceViewState().getFaceColor());
            draw.setFillColor((((LearnViewState)this.view.getViewState())).getFaceViewState().getFillColor());

            elements.add(draw);
        }

    }

//  ********************************************************************************************************	

//  private Point transform(IPoint3d p3d){
//  IMatrix m = geoTransform.getMatrix();
//  IMatrix pt = new IMatrix(1,4);
//  pt.setElement(0,0,p3d.x);
//  pt.setElement(0,1,p3d.y);
//  pt.setElement(0,2,p3d.z);
//  pt.setElement(0,3,1);
//  pt.mul(m);
//  double x = pt.getElement(0,0);
//  double y = pt.getElement(0,1);
//  //double z = pt.getElement(0,2);
//  return this.view.getDrawingArea().getViewPoint(new Point2D.Double(x,y));
//  }

//  ********************************************************************************************************	

    public void draw(Graphics2D g) {
        ListIterator<Draw> elms = elements.listIterator();
        while(elms.hasNext()) {
            Draw ed = elms.next();
            ed.draw(g);
        }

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

    public void select(Point p) {
    	ArrayList<Object> selections = this.view.getController().getSelection();
    	ListIterator<Draw> elms = elements.listIterator();
    	while(elms.hasNext()) {
    		Draw draw = elms.next();
    		if (draw.contains(p)) { 
                    if (draw.isSelected()) {
                        draw.setSelected(false);
                        int index = selections.indexOf(draw.getRepresents());
                        selections.remove(index);
                    } else {
                        draw.setSelected(true);
                        selections.add(draw.getRepresents());
                    }
			}
    	}
    }

//  ********************************************************************************************************

    public void selectAll() {
        ArrayList<Object> selections = this.view.getController().getSelection();
        Draw draw;

        ListIterator<Draw> pts = elements.listIterator();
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

        ListIterator<Draw> pts = elements.listIterator();
        while(pts.hasNext()) {
        	ElementDraw draw = (ElementDraw) pts.next();
            if (draw.contains(p))
            {
                return true;
            }
        }
        return false;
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
        return ElementsComposer.ELEMENTS_COMPOSER;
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

        ListIterator<Draw> pts = elements.listIterator();
        while(pts.hasNext()) 
        {
            draw = pts.next();
            draw.setSelected(false);
            selections.remove(draw.getRepresents());
        }
	}




//  ********************************************************************************************************
}
