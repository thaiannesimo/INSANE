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
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.ElementDraw;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.IPoint3d;

//********************************************************************************************************

public class ElementsComposer implements Composable{

    private Assembler assembler;
    private IView view;
    private ArrayList<Draw> elements  = new ArrayList<Draw>();
    private boolean isOn = true;
    private FaceVisualizable faceVisualizable;
    public static final String ELEMENTS_COMPOSER = "ELEMENTS_COMPOSER";

//  ********************************************************************************************************	

    public ElementsComposer(){
    }

//  ********************************************************************************************************	

    public ElementsComposer(IView view, Assembler assembler){
        this.view = view;
        this.assembler = assembler; 
        this.faceVisualizable = view.getViewState().getFaceVisualizable();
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
            draw.setLabel(element.getLabel());
            elements.add(draw);
        }

    }

//  ********************************************************************************************************	

    public void draw(Graphics2D g) {
        ListIterator<Draw> elms = elements.listIterator();
        while(elms.hasNext()) {
        	ElementDraw ed = (ElementDraw) elms.next();
            ed.setFillColor(faceVisualizable.getColor());

			if(faceVisualizable.getFillType().equals("NONE")){
				ed.setFillType((byte)1);
			}
			if(faceVisualizable.getFillType().equals("Transparent")){
				ed.setFillType((byte)2);
				ed.setIntensity(faceVisualizable.getIntensity());
			}
			if(faceVisualizable.getFillType().equals("Opaque")){
				ed.setFillType((byte)3);
			}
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
    	 
         
         if (faceVisualizable.isSelectable())
         {
        	 ArrayList<Object> selections = this.view.getController().getSelection();
             ListIterator<Draw> lns = elements.listIterator();
             while(lns.hasNext())
             {
            	 Draw draw = lns.next();
                 if (draw.contains(p))
                 {
                     if (draw.isSelected())
                     {
                         draw.setSelected(false);
                         int index = selections.indexOf(draw.getRepresents());
                         selections.remove(index);
                     }
                     else
                     {
                         draw.setSelected(true);
                         selections.add(draw.getRepresents());
                     }
                 }
             }
         }// selection edges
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
