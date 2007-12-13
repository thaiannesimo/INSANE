/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */
package br.ufmg.dees.insane.ui.rich.mesh.controller;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.ArcDraw;
import br.ufmg.dees.insane.draw.AreaGPDraw;
import br.ufmg.dees.insane.draw.CircleDraw;
import br.ufmg.dees.insane.draw.CubicCurveDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.draw.QuadCurveDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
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
	private ArrayList<Draw> linesDrawList;
    private ArrayList<Draw> quadsDrawList;
    private ArrayList<Draw> cubicsDrawList;
    private ArrayList<Draw> circleDrawList;
    private ArrayList<Draw> arcDrawList;
	private ArrayList<Draw> openedFacesDrawList;
    private ArrayList<Draw> curveDrawList;
    private ArrayList<Edge> edgesList;
	private EdgeVisualizable edgeViewState;
	private FaceVisualizable faceViewState;
	public static final String ELEMENTS_COMPOSER = "ELEMENTS_COMPOSER";
	
//	****************************************************************************	
	
    /** The default constructor. */
	public ElementsComposer() {
	}
	
//	****************************************************************************
	
	/** 
	 * This constructor receives the view and the femModel.
	 * @param view
	 * @param mdl
	 */
	public ElementsComposer(IView view, MeshPrepModel mdl) {
		this.view = view;
		this.meshPrepModel = mdl;
        this.edgeViewState = ((PrepViewState) view.getViewState()).getEdgeVisualizable();
        this.faceViewState = ((PrepViewState) view.getViewState()).getFaceVisualizable();
	}
	
//	****************************************************************************
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#compose()
	 */
	public void compose() 
	{
		facesDrawList         = new ArrayList<Draw>();
		closedFacesDrawList   = new ArrayList<Draw>();
		openedFacesDrawList   = new ArrayList<Draw>();
        linesDrawList         = new ArrayList<Draw>();
        quadsDrawList         = new ArrayList<Draw>();
        cubicsDrawList        = new ArrayList<Draw>();
        circleDrawList        = new ArrayList<Draw>();
        arcDrawList           = new ArrayList<Draw>();
        edgesList             = new ArrayList<Edge>();
		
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
				faceDraw.setBoundaryOn(false);
				
				facesDrawList.add(faceDraw);

				if (meshPrepModel.getCombinedElemType().equalsIgnoreCase("PLANE"))
				{
					closedFacesDrawList.add(faceDraw);
					composeFaceBoundary(face);
				}
				else if (meshPrepModel.getCombinedElemType().equalsIgnoreCase("COMB"))
				{
					String elemType = (String)face.getValue("FACETYPE");
					if ((elemType.equalsIgnoreCase("L2")) ||
						(elemType.equalsIgnoreCase("L3")) ||
						(elemType.equalsIgnoreCase("L4")))
						{ openedFacesDrawList.add(faceDraw); }
					else
					{ 
						closedFacesDrawList.add(faceDraw); 
						composeFaceBoundary(face);
					}
				}
				else {
					{ openedFacesDrawList.add(faceDraw); }
				}
			}
		}
		
	  	if (!meshPrepModel.getTempCurveList().isEmpty()); { this.composeOldCurves(); }
	}
	
//	****************************************************************************
	
	/** Composes the boundary of each closed face. */
	private void composeFaceBoundary(Face face)
	{		
        LinkedList<HalfEdge> halfEdgesLoop = new LinkedList<HalfEdge>();
        Iterator<Loop> itr = face.getLoopList().iterator();
		
        while(itr.hasNext())
		{
			Loop loop = itr.next();
			halfEdgesLoop = (LinkedList<HalfEdge>)loop.getHalfEdgeList();
		
			for(int j=0; j<halfEdgesLoop.size(); j++)
			{
				Edge edge = halfEdgesLoop.get(j).getEdge();
				
				if (!edgesList.contains(edge))
				{
					edgesList.add(edge);
					Point p1 = InquiryView.getPointTransformed(this.view,edge.getVStart().getCoords());
					Point p2 = InquiryView.getPointTransformed(this.view,edge.getVEnd().getCoords());

					Curve shapeCurve = edge.getShapeCurve();

					if (shapeCurve instanceof QuadraticCurve) 
					{ 
						QuadraticCurve quadCurve = (QuadraticCurve)shapeCurve;
						Point pCrtl1 = InquiryView.getPointTransformed(this.view,quadCurve.getControlPoint());
						quadsDrawList.add(new QuadCurveDraw(p1, pCrtl1, p2, edge));
					}
					else if (shapeCurve instanceof CubicCurve)
					{
						CubicCurve cubicCurve = (CubicCurve)shapeCurve;
						Point pCrtl1 = InquiryView.getPointTransformed(this.view,cubicCurve.getControlPoint1());
						Point pCrtl2 = InquiryView.getPointTransformed(this.view,cubicCurve.getControlPoint2());
						cubicsDrawList.add(new CubicCurveDraw(p1, pCrtl1, pCrtl2, p2, edge));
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
						circleDrawList.add(new CircleDraw(p0, p1, auxPoints, edge));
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
						arcDrawList.add(new ArcDraw(pc, p1, p2, auxPoints, edge));			  
					}
					else
					{
						LineDraw lnDraw = new LineDraw(edge.getVStart().getCoords(),edge.getVEnd().getCoords(),this.view,edge);
						lnDraw.setColor(this.edgeViewState.getColor());
						lnDraw.setWidth(1f);
						linesDrawList.add(lnDraw);
					}
				} // end of >> if (!edgesList.contains(edge))
			} // end of >> for
		} // end of >> While
	}
	
//	****************************************************************************

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#draw(java.awt.Graphics2D)
	 */
	public void draw(Graphics2D g) 
	{
		if (meshPrepModel.getCombinedElemType().equalsIgnoreCase("PLANE"))
		{ 
			this.drawClosedFaces(g);
			this.drawFaceBondary(g); 
		}
		else if (meshPrepModel.getCombinedElemType().equalsIgnoreCase("COMB"))
		{ 
			this.drawClosedFaces(g);
			this.drawFaceBondary(g);
			this.drawOpeneddFaces(g); 
		}
		else
		{ 
			this.drawOpeneddFaces(g); 
		}

		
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
			if (faceViewState.getSelectedList().contains(face)) {
				areaDraw.setSelected(true);
			}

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
	
	/** Draws the face's boundary. */
	private void drawFaceBondary(Graphics2D g)
	{
		ListIterator<Draw> lns = linesDrawList.listIterator();
        while(lns.hasNext())
        {
        	LineDraw drawLine = (LineDraw)lns.next();
            drawLine.setColor(this.faceViewState.getColor());
            drawLine.setWidth(this.edgeViewState.getWidth());
            drawLine.draw(g);
         }
		
        QuadCurveDraw drawQuad;
        ListIterator<Draw> qds = quadsDrawList.listIterator();
        while(qds.hasNext())
        {
            drawQuad = (QuadCurveDraw)qds.next();
            drawQuad.setColor(this.faceViewState.getColor());
            drawQuad.setWidth(this.edgeViewState.getWidth());
            drawQuad.draw(g);
        } 
		
		
        CubicCurveDraw drawCubic;
        ListIterator<Draw> cbs = cubicsDrawList.listIterator();
        while(cbs.hasNext())
        {
            drawCubic = (CubicCurveDraw)cbs.next();
            drawCubic.setColor(this.faceViewState.getColor());
            drawCubic.setWidth(this.edgeViewState.getWidth());
            drawCubic.draw(g);
        }
		
        
        CircleDraw drawCircle;
        ListIterator<Draw> cir = circleDrawList.listIterator();
        while(cir.hasNext())
        {
            drawCircle = (CircleDraw)cir.next();
            drawCircle.setColor(this.faceViewState.getColor());
            drawCircle.setWidth(this.edgeViewState.getWidth());
            drawCircle.draw(g);
        } 
        
        
        ArcDraw drawArc;
        ListIterator<Draw> arc = arcDrawList.listIterator();
        while(arc.hasNext())
        {
            drawArc = (ArcDraw)arc.next();
            drawArc.setColor(this.faceViewState.getColor());
            drawArc.setWidth(this.edgeViewState.getWidth());
            drawArc.draw(g);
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

			areaDraw.setFaceColor(edgeViewState.getColor());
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
            
           
            ListIterator<Draw> lns = linesDrawList.listIterator();
            while(lns.hasNext())
            {
            	draw = lns.next();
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
            ListIterator<Draw> qds = quadsDrawList.listIterator();
            while(qds.hasNext())
            {
            	draw = qds.next();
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


            ListIterator<Draw> cbs = cubicsDrawList.listIterator();
            while(cbs.hasNext())
            {
            	draw = cbs.next();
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



            ListIterator<Draw> cir = circleDrawList.listIterator();
            while(cir.hasNext())
            {
            	draw = cir.next();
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


            ListIterator<Draw> arc = arcDrawList.listIterator();
            while(arc.hasNext())
            {
            	draw = arc.next();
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

//	****************************************************************************
	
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

//	****************************************************************************
	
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
        while (ofcs.hasNext()) {
            draw = ofcs.next();
            draw.setSelected(false);
        }
        
        ListIterator<Draw> cfcs = closedFacesDrawList.listIterator();
        while (cfcs.hasNext()) {
        	draw = cfcs.next();
	        draw.setSelected(false);
        }
        
	    ListIterator<Draw> lns = linesDrawList.listIterator();
	    while(lns.hasNext()) {
	    	draw = lns.next();
	    	draw.setSelected(false);
	    }
	    
	    ListIterator<Draw> qds = quadsDrawList.listIterator();
	    while(qds.hasNext()) {
	    	draw = qds.next();
	    	draw.setSelected(false);
	    }


	    ListIterator<Draw> cbs = cubicsDrawList.listIterator();
	    while(cbs.hasNext()) {
	    	draw = cbs.next();
	    	draw.setSelected(false);
	    }


	    ListIterator<Draw> cir = circleDrawList.listIterator();
	    while(cir.hasNext()) {
	    	draw = cir.next();
	    	draw.setSelected(false);
	    }


	    ListIterator<Draw> it_arc = arcDrawList.listIterator();
	    while(it_arc.hasNext())
	    {
	    	draw = it_arc.next();
	    	draw.setSelected(false);
	    }        

        selections.clear();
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

	@Override
	public Visualizable getVisualizable() {
		return faceViewState;
	}

	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.faceViewState = (FaceVisualizable)visualizable;
		
	}	

//  ****************************************************************************
}