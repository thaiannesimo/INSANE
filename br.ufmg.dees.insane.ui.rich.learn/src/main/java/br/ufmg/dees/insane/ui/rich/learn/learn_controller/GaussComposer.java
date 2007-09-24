package br.ufmg.dees.insane.ui.rich.learn.learn_controller;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.GeometricTransformation;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.TESTE_GaussPointDraw;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnViewState;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;

//********************************************************************************************************

public class GaussComposer implements Composable {

	private Assembler assembler;
	private IView view;
	private ArrayList<Draw> gaussMarks  = new ArrayList<Draw>();
	private GeometricTransformation geoTransform;
	private boolean isOn = true;
	public static final String GAUSS_COMPOSER = "GAUSS_COMPOSER";
	
//********************************************************************************************************
	
	public GaussComposer(){
		
	}
	
//********************************************************************************************************
	
	public GaussComposer(IView view, Assembler assembler){
		this.view = view;
		this.assembler = assembler;
		this.geoTransform = (((LearnViewState)this.view.getViewState())).getGeoTransform();
	}
	
//********************************************************************************************************	
	
	public void compose() {
		gaussMarks = new ArrayList<Draw>();
		ArrayList<Element> elmList = ((FemModel) assembler.getModel()).getElementsList();
		Iterator<Element> elms = elmList.iterator();
		while(elms.hasNext()){
			Element el = elms.next();
			IVector coordsVector = el.getCartesianNodalCoordsVector(); 
			Iterator<Degeneration> ipts = el.getDegenerations().iterator();
			while(ipts.hasNext()){
				Degeneration ip = ipts.next();
				double[] nc = ip.getRepresentation().getNaturalcoords().toDouble();
				IVector shape = el.getShape().getShapeFunction(nc, el.getCartesianNodalCoordsMatrix());
				IMatrix N = el.getAnalysisModel().getGeometricOperator(shape);
				IVector ipCoords = N.mul(coordsVector);
				IPoint3d po = new IPoint3d(ipCoords.toDoubleArray());
				
				TESTE_GaussPointDraw draw = new TESTE_GaussPointDraw(po, ip, el, view, geoTransform );
//				draw.setGaussColor((((LearnViewState)this.view.getViewState())).getGaussViewState().getGaussColor());
//				draw.setLabel(ip.getLabel());
//				draw.setSize((((LearnViewState)this.view.getViewState())).getGaussViewState().getGaussSize());
//				draw.setLabelOn((((LearnViewState)this.view.getViewState())).getGaussViewState().isLabelOn());
//				draw.setLabelPlace((((LearnViewState)this.view.getViewState())).getGaussViewState().getLabelPlace());
//				draw.setLabelSize((((LearnViewState)this.view.getViewState())).getGaussViewState().getLabelSize());
//				draw.setLabelStyle((((LearnViewState)this.view.getViewState())).getGaussViewState().getLabelStyle());
//				draw.setLabelFont((((LearnViewState)this.view.getViewState())).getGaussViewState().getLabelFont());
//				draw.setLabelColor((((LearnViewState)this.view.getViewState())).getGaussViewState().getLabelColor());
				
			    gaussMarks.add(draw);
			}
		}	
	}
	
//********************************************************************************************************
	
//	private Point transform (IPoint3d p3d) {
//		IMatrix m = geoTransform.getMatrix();
//		IMatrix pt = new IMatrix(1,4);
//		pt.setElement(0,0,p3d.x);
//		pt.setElement(0,1,p3d.y);
//		pt.setElement(0,2,p3d.z);
//		pt.setElement(0,3,1);
//		pt.mul(m);
//		double x = pt.getElement(0,0);
//		double y = pt.getElement(0,1);
//		//double z = pt.getElement(0,2);
//		return this.view.getDrawingArea().getViewPoint(new Point2D.Double(x,y));
//	}
	
//********************************************************************************************************
	
	public void draw(Graphics2D g) {
		g.setColor(Color.WHITE);
		ListIterator<Draw> pts = gaussMarks.listIterator();
		while(pts.hasNext()) {
			Draw pd = pts.next();
			pd.setScale(((LearnViewState)view.getViewState()).nodeSize);
			pd.draw(g);
		}
	}

//********************************************************************************************************
	
	public boolean contains(Point2D arg0) {
		// TODO Auto-generated method stub
		return false;
	}

//********************************************************************************************************
	
	public void select(Point p,ArrayList<Object> selections) {
        ListIterator<Draw> gpts = gaussMarks.listIterator();
        while(gpts.hasNext()) 
        {
        	Draw draw = gpts.next();
            if (draw.contains(p))
            { 
                if (draw.isSelected())
                {
                    draw.setSelected(false);
                    int index = selections.indexOf(draw);
                    selections.remove(index);
                    return;
                }
                else
                {
                    draw.setSelected(true);
                    selections.add(draw);
                    return;
                }
            }
        }
	}
	
//********************************************************************************************************
	
	public void selectAll(ArrayList<Object> selections) {
		Draw draw;

        ListIterator<Draw> pts = gaussMarks.listIterator();
        while(pts.hasNext()) 
        {
        	draw = pts.next();
			draw.setSelected(true);
			selections.add(draw);
        }
	}
	
//********************************************************************************************************
	
	public String getLabel() {
		return GaussComposer.GAUSS_COMPOSER;
	}

//********************************************************************************************************
	
	public boolean isOn() {
		return isOn;
	}

//********************************************************************************************************

	public void setIsOn(boolean isOn){
		this.isOn = isOn;
	}

	@Override
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

//********************************************************************************************************
}
