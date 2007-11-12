package br.ufmg.dees.insane.ui.rich.mesh.controller;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.draw.ArcDraw;
import br.ufmg.dees.insane.draw.AreaGPDraw;
import br.ufmg.dees.insane.draw.CircleDraw;
import br.ufmg.dees.insane.draw.CubicCurveDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.QuadCurveDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * The elements composer for the mesh model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 03/10/2007
 * @version 01/11/2007
 */

//  ****************************************************************************

public class ElementsComposer implements Composable{
	
	private IView view;
	private MeshPrepModel meshPrepModel;
	private ArrayList<Draw> facesDrawList;
	private ArrayList<Draw> closedFacesDrawList;
	private ArrayList<Draw> openedFacesDrawList;
    private ArrayList<Draw> curveDrawList;
	private boolean isOn = true;
	private EdgeVisualizable edgeViewState;
	private FaceVisualizable faceViewState;
	public static final String ELEMENTS_COMPOSER = "ELEMENTS_COMPOSER";
	
//	****************************************************************************	
	
    /** The default constructor. */
	public ElementsComposer() {}
	
//	****************************************************************************
	
	/** This constructor receives the view and the femModel. */ 
	public ElementsComposer(IView view, MeshPrepModel mdl)
	{
		this.view = view;
		this.meshPrepModel = mdl;
        this.edgeViewState = ((PrepViewState)view.getViewState()).getEdgeVisualizable();
        this.faceViewState = ((PrepViewState)view.getViewState()).getFaceVisualizable();
	}
	
//	****************************************************************************
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#compose()
	 */
	public void compose() 
	{
		facesDrawList       = new ArrayList<Draw>();
		closedFacesDrawList = new ArrayList<Draw>();
		openedFacesDrawList = new ArrayList<Draw>();
		
		PlanarSubdivision plnSub = meshPrepModel.getDataStructure().getPlanarSubdivision();

		ListIterator<Face> itr_face = plnSub.getFaceList().listIterator();
		while (itr_face.hasNext())
		{
			Face face = itr_face.next();

			if(!this.faceViewState.getInvisibleList().contains(face))
			{
				ArrayList<GeneralPath> facePaths = new ArrayList<GeneralPath>();
				facePaths = FaceTools.getFacePaths(view, face);

				ArrayList<Polygon> facePolygons = new ArrayList<Polygon>();
				facePolygons = FaceTools.getFacePolygons(view, face, meshPrepModel);
				
				AreaGPDraw faceDraw = new AreaGPDraw(facePolygons, facePaths, face);
				facesDrawList.add(faceDraw);
				
				String elemType = (String)face.getValue("ELEMTYPE");
				
				if (elemType == "CLOSED")
					{ closedFacesDrawList.add(faceDraw); }
				else
					{ openedFacesDrawList.add(faceDraw); }
			}
		}
		
	  	if (!meshPrepModel.getTempCurveList().isEmpty()); { this.composeOldCurves(); }
	}
	
//	****************************************************************************

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#draw(java.awt.Graphics2D)
	 */
	public void draw(Graphics2D g) 
	{
		this.drawClosedFaces(g);
		this.drawOpeneddFaces(g);
		
  	  	if (!meshPrepModel.getTempCurveList().isEmpty()); { this.drawOldCurves(g); }
	}	
	
//	****************************************************************************
	
	/** Draws the closed faces. */
	private void drawClosedFaces(Graphics2D g)
	{
		Face face;

		ListIterator<Draw> fcs = closedFacesDrawList.listIterator();
		while(fcs.hasNext())
		{
			AreaGPDraw areaDraw = (AreaGPDraw)fcs.next();
			face = (Face)areaDraw.getRepresents();

			areaDraw.setFaceColor(faceViewState.getColor());
			areaDraw.setFillColor(faceViewState.getColor());
			areaDraw.setLineWidth(edgeViewState.getWidth());

			if(faceViewState.getFillType() == "NONE")
			{
				areaDraw.setFillType((byte)1);
				areaDraw.setLineWidth(3.0f);
			}
			if(faceViewState.getFillType() == "TRANSPARENT")
			{
				areaDraw.setFillType((byte)2);
				areaDraw.setIntensity(faceViewState.getIntensity());
			}
			if(faceViewState.getFillType() == "OPAQUE")
			{
				areaDraw.setFillType((byte)3);
			}

			areaDraw.draw(g);

			if (this.faceViewState.isLabelOn())
			{
				g.setColor(this.faceViewState.getLabelColor());
				StringDraw label = new StringDraw();
				label.setString(face.getId());
				label.setFontSize(faceViewState.getLabelSize());
				Point pc = FaceTools.getCenterFace(view, face, meshPrepModel);
				label.setCentre(pc);
                label.setLocation(pc);
				Draw drawLbl = label;
				drawLbl.draw(g);
			}
		}
	}
	
//	****************************************************************************
	
	/** Draws the opened faces. */
	private void drawOpeneddFaces(Graphics2D g)
	{
		Face face;

		ListIterator<Draw> fcs = openedFacesDrawList.listIterator();
		while(fcs.hasNext())
		{
			AreaGPDraw areaDraw = (AreaGPDraw)fcs.next();
			face = (Face)areaDraw.getRepresents();

			areaDraw.setFaceColor(faceViewState.getColor());
			areaDraw.setFillColor(faceViewState.getColor());
			areaDraw.setLineWidth(edgeViewState.getWidth());
			areaDraw.draw(g);

			if (this.faceViewState.isLabelOn())
			{
				g.setColor(this.faceViewState.getLabelColor());
				StringDraw label = new StringDraw();
				label.setString(face.getId());
				label.setFontSize(faceViewState.getLabelSize());
				Point pc = FaceTools.getCenterFace(view, face, meshPrepModel);
				label.setCentre(pc);
                //label.setLocation(new Point(pc.x, pc.y+13));
				label.setLocation(pc);
				Draw drawLbl = label;
				drawLbl.draw(g);
			}
		}
	}
	
	
//  ****************************************************************************
	
	 /** Composes only the original curves that were in the edges before
  * the divided command. */
	private void composeOldCurves()
	{
		curveDrawList 	= new ArrayList<Draw>();
		Curve shapeCurve;

		ListIterator<Curve> itr = meshPrepModel.getTempCurveList().listIterator();
		while (itr.hasNext())
		{
			shapeCurve = itr.next();

			if (shapeCurve instanceof QuadraticCurve) 
			{ 
				QuadraticCurve quadCurve = (QuadraticCurve)shapeCurve;
				Point p1 = InquiryView.getPointTransformed(this.view,quadCurve.getPIni());
				Point pCrtl1 = InquiryView.getPointTransformed(this.view,quadCurve.getControlPoint());
				Point p2 = InquiryView.getPointTransformed(this.view,quadCurve.getPEnd());
				curveDrawList.add(new QuadCurveDraw(p1, pCrtl1, p2, shapeCurve));
			}
			else if (shapeCurve instanceof CubicCurve)
			{
				CubicCurve cubicCurve = (CubicCurve)shapeCurve;
				Point p1 = InquiryView.getPointTransformed(this.view,cubicCurve.getPIni());
				Point pCrtl1 = InquiryView.getPointTransformed(this.view,cubicCurve.getControlPoint1());
				Point pCrtl2 = InquiryView.getPointTransformed(this.view,cubicCurve.getControlPoint2());
				Point p2 = InquiryView.getPointTransformed(this.view,cubicCurve.getPEnd());
				curveDrawList.add(new CubicCurveDraw(p1, pCrtl1, pCrtl2, p2, shapeCurve));
			}
			else if (shapeCurve instanceof Circle)
			{
				Circle circleCurve = (Circle)shapeCurve;
				int np = circleCurve.getAuxiliarPoints().length;
				Point[] auxPoints = new Point[np];
				for (int i=0; i<np; i++)
				{
					IPoint3d pCir = circleCurve.getAuxiliarPoints()[i];
					Point p = InquiryView.getPointTransformed(this.view,pCir);
					auxPoints[i] = p;
				}
				Point p0 = InquiryView.getPointTransformed(this.view, circleCurve.getCenter());
				Point p1 = InquiryView.getPointTransformed(this.view, circleCurve.getPStart());
				curveDrawList.add(new CircleDraw(p0, p1, auxPoints, shapeCurve));
			}
			else if (shapeCurve instanceof Arc)
			{
				Arc arcCurve = (Arc)shapeCurve;
				int np = arcCurve.getAuxiliarPoints().length;
				Point[] auxPoints = new Point[np];
				for (int i=0; i<np; i++)
				{
					IPoint3d pCir = arcCurve.getAuxiliarPoints()[i];
					Point p = InquiryView.getPointTransformed(this.view,pCir);
					auxPoints[i] = p;
				}
				Point pc  = InquiryView.getPointTransformed(this.view, arcCurve.getCenter());
				Point p1  = InquiryView.getPointTransformed(this.view, arcCurve.getStart());
				Point p2  = InquiryView.getPointTransformed(this.view, arcCurve.getEnd());
				curveDrawList.add(new ArcDraw(pc, p1, p2, auxPoints, shapeCurve));
			} 
		}
	}    
	
//  ****************************************************************************
    
    /** Draw the old curves. */
    private void drawOldCurves(Graphics2D g) 
    {

	 	//Draw the QuadCurves
        ListIterator<Draw> itr = curveDrawList.listIterator();
        while(itr.hasNext())
        {
        	Draw curveDraw = itr.next();
        	Color color = Color.LIGHT_GRAY;
        	float width = 0.70f;
        	
        	if (curveDraw instanceof QuadCurveDraw)
        	{ 
        		QuadCurveDraw cdr = (QuadCurveDraw)curveDraw;
            	cdr.setColor(color);
            	cdr.setWidth(width);
            	cdr.draw(g);
        	}
        	else if (curveDraw instanceof CubicCurveDraw)
        	{ 
        		CubicCurveDraw cdr = (CubicCurveDraw)curveDraw;
            	cdr.setColor(color);
            	cdr.setWidth(width);
            	cdr.draw(g);
        	}	
        	else if (curveDraw instanceof CircleDraw)
        	{ 
        		CircleDraw cdr = (CircleDraw)curveDraw;
            	cdr.setColor(color);
            	cdr.setWidth(width);
            	cdr.draw(g);
        	}	
        	else if (curveDraw instanceof ArcDraw)
        	{ 
        		ArcDraw cdr = (ArcDraw)curveDraw;
            	cdr.setColor(color);
            	cdr.setWidth(width);
            	cdr.draw(g);
        	}	
        } 
    }  		
	

//	****************************************************************************
	
	/** */
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#select(java.awt.Point, java.util.ArrayList)
	 */
	public void select(Point p) 
	{
        ArrayList<Object> selections = this.view.getController().getSelection();
        Draw draw;
        int index;
        
        if (edgeViewState.isSelectable())
        {
            ListIterator<Draw> fcs = openedFacesDrawList.listIterator();
            while(fcs.hasNext())
            {
                draw = fcs.next();
                if (draw.contains(p))
                {
                    if (draw.isSelected())
                    {
                        draw.setSelected(false);
                        index = selections.indexOf(draw.getRepresents());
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
        } // selection open faces

        
        if (faceViewState.isSelectable())
        {
            ListIterator<Draw> fcs = closedFacesDrawList.listIterator();
            while(fcs.hasNext())
            {
                draw = fcs.next();
                if (draw.contains(p))
                {
                    if (draw.isSelected())
                    {
                        draw.setSelected(false);
                        index = selections.indexOf(draw.getRepresents());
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
        } // selection closed faces
	}

//	****************************************************************************
		
	/** */
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#selectAll(java.util.ArrayList)
	 */
	public void selectAll() 
	{ 
        ArrayList<Object> selections = this.view.getController().getSelection();
        Draw draw;

        ListIterator<Draw> ofcs = openedFacesDrawList.listIterator();
        while(ofcs.hasNext())
        {
        	draw = ofcs.next();
            draw.setSelected(true);
            selections.add(draw.getRepresents());
        }
        
        ListIterator<Draw> cfcs = closedFacesDrawList.listIterator();
        while(cfcs.hasNext())
        {
        	draw = cfcs.next();
            draw.setSelected(true);
            selections.add(draw.getRepresents());
        }
	}
	
	public void selectAllOpendedFaces() 
	{ 
        ArrayList<Object> selections = this.view.getController().getSelection();
        Draw draw;

        ListIterator<Draw> ofcs = openedFacesDrawList.listIterator();
        while(ofcs.hasNext())
        {
        	draw = ofcs.next();
            draw.setSelected(true);
            selections.add(draw.getRepresents());
        }
	}		
	
	public void selectAllClosedFaces() 
	{ 
        ArrayList<Object> selections = this.view.getController().getSelection();
        Draw draw;

        ListIterator<Draw> cfcs = closedFacesDrawList.listIterator();
        while(cfcs.hasNext())
        {
        	draw = cfcs.next();
            draw.setSelected(true);
            selections.add(draw.getRepresents());
        }
	}	

//	****************************************************************************	

	@Override
	public void unSelectAll() 
	{
		ArrayList<Object> selections = this.view.getController().getSelection();
	    Draw draw;

        ListIterator<Draw> ofcs = openedFacesDrawList.listIterator();
        while(ofcs.hasNext()) {
            draw = ofcs.next();
            draw.setSelected(false);
        }
        
        ListIterator<Draw> cfcs = closedFacesDrawList.listIterator();
        while(cfcs.hasNext()) {
            draw = cfcs.next();
            draw.setSelected(false);
        }

        selections.clear();
	}	

//	****************************************************************************
		
	/** */
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#isOn()
	 */
	public boolean isOn() 
	{
		return isOn;
	}

//	****************************************************************************
		
	/** */
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#setIsOn(boolean)
	 */
	public void setIsOn(boolean isOn)
	{
		this.isOn = isOn;
	}

//	****************************************************************************
		
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#getLabel()
	 */
	public String getLabel() 
	{
		return ElementsComposer.ELEMENTS_COMPOSER;
	}
	
//	****************************************************************************
	
	/** */
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#contains(java.awt.geom.Point2D)
	 */
	public boolean contains(Point2D p2d)
	{
		return false;
	}	
	
//	****************************************************************************	

	@Override
	public boolean contains(IPoint3d p3d) 
	{
		return false;
	}

//	****************************************************************************	
	
	/**
	 * @return the facesDrawList
	 */
	public ArrayList<Draw> getFacesDrawList() {
		return facesDrawList;
	}

	/**
	 * @return the closedFacesDrawList
	 */
	public ArrayList<Draw> getClosedFacesDrawList() {
		return closedFacesDrawList;
	}

	/**
	 * @return the openFacesDrawList
	 */
	public ArrayList<Draw> getOpenFacesDrawList() {
		return openedFacesDrawList;
	}	

//  ****************************************************************************
}