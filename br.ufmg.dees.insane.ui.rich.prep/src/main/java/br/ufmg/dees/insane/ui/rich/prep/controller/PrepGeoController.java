/*
 * > /*
 >  * INSANE - Interactive Structural Analysis Environment
 >  *
 >  * Copyright (C) 2003-2004
 >  * Universidade Federal de Minas Gerais
 >  * Escola de Engenharia
 >  * Departamento de Engenharia de Estruturas
 >  *
 >  * Author's email :     insane@dees.ufmg.br
 >  * Author's Website :   http://www.dees.ufmg.br/insane
 >  *
 >  * This program is free software; you can redistribute it and/or
 >  * modify it under the terms of the GNU General Public License
 >  * as published by the Free Software Foundation; either version 2
 >  * of the License, or any later version.
 >  *
 >  * This program is distributed in the hope that it will be useful,
 >  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 >  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 >  * GNU General Public License for more details.
 >  *
 >  * You should have received a copy of the GNU General Public License
 >  * along with this program; if not, write to the Free Software
 >  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
 > 1307, USA.
 *
 */
package br.ufmg.dees.insane.ui.rich.prep.controller;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;

import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.draw.AreaDraw;
import br.ufmg.dees.insane.draw.AxisDrawPerspective;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.HoleDraw;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.GeoPrepModel;
import br.ufmg.dees.insane.model.prep.HalfEdgePrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.GeometricTransformation;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerKEV;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerKF;
import br.ufmg.dees.insane.ui.rich.prep.view.command.eulerOperators.OpEulerKVFS;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * The geometric controller for the half-edge model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since february 2007
 * @version 11/06/2007
 */

public class PrepGeoController implements Controller {
    private IView view;
    private GeoPrepModel model;
    private ArrayList<Draw> pointsDrawList;
    private ArrayList<Draw> linesDrawList;
    private ArrayList<Draw> facesDrawList;
    private ArrayList<Draw> holesDrawList;
    private ArrayList<Object> selections;
    private PrepViewState state;
    private GeometricTransformation geoTransform;
	private Vertex baricenter; 
    
    
//  ****************************************************************************
    
    /**
     * The constructor method xyplot_controller, inicializes IView 
     * @param vs a IView
     * @see XYPlotInterface
     */
    public PrepGeoController(IView vs) 
    {
        this.view = vs;
        this.pointsDrawList  = new ArrayList<Draw>();
        this.linesDrawList = new ArrayList<Draw>();
        this.facesDrawList = new ArrayList<Draw>();
        this.holesDrawList = new ArrayList<Draw>();
        this.selections  = new ArrayList<Object>();
        this.state = (PrepViewState)this.view.getViewState();
        this.geoTransform = this.state.getGeoTransformViewState().getGeoTransform();
    }
   
//  ****************************************************************************
    
    /** Draw objects. */
    public void draw(Graphics2D g) {
    	
    	Draw drawObj;
    	Draw drawLbl;
        StringDraw label;
        Object obj;
        IPoint3d p3d;
    	
    	DrawingArea da = this.view.getDrawingArea();
    	
    	da.setBackground(this.view.getViewState().bgcolor);
    	da.setGridColor(this.view.getViewState().gridColor);
    	
    	
    	//----------------------------------------------------------------------
    	// Draw the Axis
    	g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
   	 	drawObj = new AxisDrawPerspective();
   	 	drawObj.setAngle(0);
   	 	((AxisDrawPerspective)drawObj).setLabel1("X");
   	 	((AxisDrawPerspective)drawObj).setLabel2("Y");
   	 	((AxisDrawPerspective)drawObj).setLabel3("Z");
   	 	drawObj.setLocation(new Point(25,((PrepView)this.view).getDrawingArea().getHeight()-25));
	 	drawObj.draw(g);
	 	
    	//----------------------------------------------------------------------
    	// Draw the Axis3D
//    	g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
//   	 	drawObj = new AxisDraw3D();
//   	 	
//        p3d = baricenter.getCoords();
//        Point p = InquiryView.getPointTransformed(view, p3d);
//   	 	drawObj.setLocation(p);
//	 	drawObj.draw(g);
	 	
	 	//----------------------------------------------------------------------
		//Drawing the faces
	 	Face face;
	 	AreaDraw areaDraw;
        ListIterator fcs = facesDrawList.listIterator();
        while(fcs.hasNext())
        {
        	areaDraw = (AreaDraw)fcs.next();
            obj = (Object)areaDraw.getRepresents();
            face = (Face)obj;
            areaDraw.setFaceColor(state.getEdgeViewState().getLineColor());
            areaDraw.setFillColor(state.getFaceViewState().getFillColor());
            areaDraw.setLineWidth(0.0f);

			if(state.getFaceViewState().getFillType().equals("None"))
			{
				areaDraw.setFillType((byte)1);
				areaDraw.setLineWidth(state.getEdgeViewState().getLineWindth());
				areaDraw.setFaceColor(state.getFaceViewState().getLabelColor());
			}
			if(state.getFaceViewState().getFillType().equals("Transparent"))
			{
				areaDraw.setFillType((byte)2);
				areaDraw.setIntensity(state.getFaceViewState().getIntensity());
			}
			if(state.getFaceViewState().getFillType().equals("Opaque"))
			{
				areaDraw.setFillType((byte)3);
			}
			
			areaDraw.draw(g);

			if (this.state.getFaceViewState().isLabelOn())
			{
				g.setColor(this.state.getFaceViewState().getLabelColor());
				label = new StringDraw();
				label.setString(face.getId());
				label.setFontSize(state.getFaceViewState().getTextSize());
				Point cen = FaceTools.getCenterFace(model, view, face);
				label.setCentre(cen);
				label.setLocation(new Point(cen.x, cen.y));
				drawLbl = (Draw)label;
				drawLbl.draw(g);
			}
		}
        
	 	//----------------------------------------------------------------------
		//Drawing the holes
        HoleDraw drawHole;
        ListIterator hls = holesDrawList.listIterator();
        while(hls.hasNext())
        {
        	drawHole = (HoleDraw)hls.next();
        	drawHole.draw(g);
        }
	 	
        
	 	//----------------------------------------------------------------------
	 	//Draw the Lines
	 	Edge edge;
        LineDraw drawLine;
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        ListIterator lns = linesDrawList.listIterator();
        while(lns.hasNext())
        {
        	drawLine = (LineDraw)lns.next();
            obj = (Object)drawLine.getRepresents();
            edge = (Edge)obj;
            g.setColor(this.state.getEdgeViewState().getLineColor());
            drawLine.draw(g);
            if (this.state.getEdgeViewState().isLabelOn())
            {
            	g.setColor(this.state.getEdgeViewState().getLabelColor());
            	label = new StringDraw();
            	label.setString(edge.getId());
            	label.setFontSize(state.getEdgeViewState().getTextSize());
            	Point p1 = InquiryView.getPointTransformed(this.view,edge.getVStart().getCoords());
            	Point p2 = InquiryView.getPointTransformed(this.view,edge.getVEnd().getCoords());
            	Point cen = new Point( ((p2.x + p1.x)/ 2), ((p2.y + p1.y)/ 2) );
            	label.setCentre(cen);
            	label.setLocation(new Point(cen.x+10, cen.y-5));
            	drawLbl = (Draw)label;
            	drawLbl.draw(g);
            }
        }

        
	 	//----------------------------------------------------------------------
	 	// Draw the Points
		NumberFormat nf; 
		nf = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(2);
		nf.setMinimumFractionDigits(2);
		
        MarkDraw markVertex = null;
        Vertex vert;
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        ListIterator pts = pointsDrawList.listIterator();
        while(pts.hasNext())
        {
        	markVertex = (MarkDraw)pts.next();
            obj = (Object)markVertex.getRepresents();
            vert = (Vertex)obj;
            g.setColor(this.state.getVertexViewState().getMarkColor());
            markVertex.draw(g);
            if (this.state.getVertexViewState().isLabelOn())
            {
            	g.setColor(this.state.getVertexViewState().getLabelColor());
            	label = new StringDraw();
            	if (this.state.getVertexViewState().isCoordsOn())
            	{
            		p3d = vert.getCoords();
            		label.setString(vert.getId() + " (" + nf.format(p3d.x) 
            				+ "," + nf.format(p3d.y)  + "," + nf.format(p3d.z) + ")");
            	}
            	else
            	{
            		label.setString(vert.getId());
            	}
            	label.setFontSize(state.getVertexViewState().getTextSize());
            	label.setCentre(markVertex.getLocation());
            	label.setLocation(new Point(markVertex.getLocation().x+7, markVertex.getLocation().y-7));
            	drawLbl = (Draw)label;
            	drawLbl.draw(g);
            }
        }
        
       
    } // end Draw

//  ****************************************************************************
    
    /** Adds objects in the half-edge model and in a list of drawings */
    public void add(Object obj)
    {

//    	DrawingArea da = this.view.getDrawingArea();
//    	Point p, p1, p2;
//   
//    	// add the vertex
//        if (obj instanceof Vertex)
//        {
//        	Vertex vert = (Vertex)obj;
//            p = da.getViewPoint(vert.getCoords().x,vert.getCoords().y);
//            //model.getDataStructure().addVertexInPSList(vert);
//            int size =  this.state.getVertexViewState().getMarkType();
//            byte type = this.state.getVertexViewState().getMarkType();
//            pointsDrawList.add(new MarkDraw (p,"",size,(byte)1,type,vert));
//        }
//        
//        // add the edge
//		if (obj instanceof Edge)
//		{
//			Edge edge = (Edge)obj;
//	        p1 = da.getViewPoint(edge.getVStart().getCoords().x, edge.getVStart().getCoords().y);
//	        p2 = da.getViewPoint(edge.getVEnd().getCoords().x, edge.getVEnd().getCoords().y);
//			//model.getDataStructure().addEdgeInPSList(edge);
//			linesDrawList.add(new LineDraw(p1, p2, edge));
//		}
//		
//		// add the face
//		if (obj instanceof Face)
//		{
//			Face face = (Face)obj;
//			ArrayList<Polygon> facePolygons = new ArrayList<Polygon>();
//			facePolygons = FaceTools.getFacePolygons(model, view, face);
//            //model.getDataStructure().addFaceInPSList(face);
//            facesDrawList.add(new AreaDraw(facePolygons,face));
//		}
//		
//		PlanarSubdivision plnSub = model.getDataStructure().getPlanarSubdivision();
//		baricenter = new Vertex();
//    	baricenter = ComputationalGeometry.barycentre((LinkedList<Vertex>)plnSub.getVertexList());		
		
    }// end Add
    
  
//  ****************************************************************************
    
    /** Makes drawing objects from model. */
    public void compose()
    {
      PlanarSubdivision plnSub = model.getDataStructure().getPlanarSubdivision();
      
      //------------------------------------------------------------------------
      // Vertices
      pointsDrawList = new ArrayList<Draw>(); 
      Vertex vert;
      Point p;
      
      ListIterator itr_vert = plnSub.getVertexList().listIterator();
      while (itr_vert.hasNext())
      {
    	  vert = (Vertex)itr_vert.next();
    	  if(!this.state.getVertexViewState().getInvisibleList().contains(vert))
    	  {
    		  p = InquiryView.getPointTransformed(this.view,vert.getCoords());
              int size =  this.state.getVertexViewState().getMarkSize();
              byte type = this.state.getVertexViewState().getMarkType();
        	  pointsDrawList.add(new MarkDraw (p,"",size,(byte)1,type,vert));
    	  }
      }
      
      
      //------------------------------------------------------------------------
      // Edges
      linesDrawList = new ArrayList<Draw>();
      Edge edge;
	  Point p1, p2;
	  ListIterator itr_edge = plnSub.getEdgeList().listIterator();
	  while (itr_edge.hasNext())
	  {
		  edge = (Edge)itr_edge.next();
		  if(!this.state.getEdgeViewState().getInvisibleList().contains(edge))
		  {
			  p1 = InquiryView.getPointTransformed(this.view,edge.getVStart().getCoords());
			  p2 = InquiryView.getPointTransformed(this.view,edge.getVEnd().getCoords());
			  linesDrawList.add(new LineDraw(p1, p2, edge));
		  }
	  }
	  
	  
      //------------------------------------------------------------------------
	  // Faces
      facesDrawList = new ArrayList<Draw>();
      holesDrawList = new ArrayList<Draw>();
      
      Face face;
      ListIterator itr_face = plnSub.getFaceList().listIterator();
      while (itr_face.hasNext())
      {
    	  face = (Face)itr_face.next();
    	  
    	  if(!this.state.getFaceViewState().getInvisibleList().contains(face))
		  {
        	  ArrayList<Polygon> facePolygons = new ArrayList<Polygon>();
        	  facePolygons = FaceTools.getFacePolygons(model, view, face);
        	  facesDrawList.add(new AreaDraw(facePolygons,face));
        	 
        	  for (int i=1; i<facePolygons.size(); i++)
        	  {
        		  HoleDraw hole = new HoleDraw(face, facePolygons.get(i), i);
        		  holesDrawList.add(hole);
        	  }
		  }
      }
      
      baricenter = new Vertex();
      baricenter = ComputationalGeometry.barycentre((LinkedList<Vertex>)plnSub.getVertexList());
      IPoint3d p3d = baricenter.getCoords();
      this.baricenter.setCoords(InquiryView.getPoint3dTransformed(view, p3d));  
      
    }// end Compose

//  ****************************************************************************
    
    /** Sets the model and calculates its baricenter. */
    public void setModel(GeoPrepModel mdl)
    {
        this.model = mdl;
		PlanarSubdivision plnSub = model.getDataStructure().getPlanarSubdivision();
		baricenter = new Vertex();
    	baricenter = ComputationalGeometry.barycentre((LinkedList<Vertex>)plnSub.getVertexList());
    }
    
//  ****************************************************************************
    
    /** Return the model. */
    public GeoPrepModel getModel()
    {
        return this.model;	
    }
    
//  ****************************************************************************
    
    /** Renumerate all faces, edges and vertex of the Planar Subdivision. */
    public void renumElements()
    {
    	HalfEdgePrepModel mdlDataStructure = (HalfEdgePrepModel)model.getDataStructure();
    	int cont;
    	
    	
    	// Renumerate Vertex
    	Vertex v;
    	cont = 1;
    	ListIterator itrV = mdlDataStructure.getPlanarSubdivision().getVertexList().listIterator();
    	while (itrV.hasNext())
    	{
    		v = (Vertex)itrV.next();
    		v.setId("" + cont);
    		cont++;
    	}
    		
    	
    	// Renumerate Edges
    	Edge edge;
    	cont = 1;
    	ListIterator itrE = mdlDataStructure.getPlanarSubdivision().getEdgeList().listIterator();
    	while (itrE.hasNext())
    	{
    		edge = (Edge)itrE.next();
    		edge.setId("" + cont);
			edge.getLeftHalfEdge().setId("he" + cont + "L");
			edge.getRightHalfEdge().setId("he" + cont + "R");
    		cont++;
    	}
    	
    	// Renumerate Faces
    	Face face;
    	cont = 1;
    	ListIterator itrF = mdlDataStructure.getPlanarSubdivision().getFaceList().listIterator();
    	while (itrF.hasNext())
    	{
    		face = (Face)itrF.next();
    		face.setIndex("F" + cont);
    		cont++;
    	}    	
    }    
    
//  ****************************************************************************
    
    /** Renumerate all faces, edges and vertex of the Planar Subdivision. */
    public void renumerate(Object obj)
    {
    	HalfEdgePrepModel mdlDataStructure = (HalfEdgePrepModel)model.getDataStructure();
    	int cont;
    	
    	
    	// Renumerate Vertex
    	if (obj instanceof Vertex)
    	{
    		Vertex v;
    		cont = 1;
    		ListIterator itrV = mdlDataStructure.getPlanarSubdivision().getVertexList().listIterator();
    		while (itrV.hasNext())
    		{
    			v = (Vertex)itrV.next();
    			v.setId("" + cont);
    			cont++;
    		}
    	}
    		
    	
    	// Renumerate Edges
    	if (obj instanceof Edge)
    	{
    		Edge edge;
    		cont = 1;
    		ListIterator itrE = mdlDataStructure.getPlanarSubdivision().getEdgeList().listIterator();
    		while (itrE.hasNext())
    		{
    			edge = (Edge)itrE.next();
    			edge.setId("" + cont);
    			edge.getLeftHalfEdge().setId("he" + cont + "L");
    			edge.getRightHalfEdge().setId("he" + cont + "R");
    			cont++;
    		}
    	}
    	
    	// Renumerate Face
    	if (obj instanceof Face)
    	{
    		Face face;
    		cont = 1;
    		ListIterator itrF = mdlDataStructure.getPlanarSubdivision().getFaceList().listIterator();
    		while (itrF.hasNext())
    		{
    			face = (Face)itrF.next();
    			face.setIndex("F" + cont);
    			cont++;
    		}
    	}    	

    }
    
//  ****************************************************************************  
    
    /** Remove an especified object. */
    public void remove(Object obj)
    {
        HalfEdgePrepModel mdlDataStructure = (HalfEdgePrepModel)model.getDataStructure();

    	if (obj instanceof Vertex)
    	{
    		OpEulerKVFS Op1 = new OpEulerKVFS(mdlDataStructure);
        	Op1.removeVertex((Vertex)obj);
        	
    	}  
    	
    	if (obj instanceof Edge)
    	{
    		OpEulerKEV  Op2 = new OpEulerKEV(mdlDataStructure); 
        	Op2.removeEdge((Edge)obj);
    	}
    	
    	if (obj instanceof Face)
    	{
    		OpEulerKF  Op3 = new OpEulerKF(mdlDataStructure); 
        	Op3.removeFace((Face)obj);
    	}
    	
    	this.renumerate(obj);
    	this.compose();

    }
    
//  ****************************************************************************
    
    /** Remove all draw elements. */
    public void removeAll()
    {
    	pointsDrawList.clear();
    	linesDrawList.clear();
    	facesDrawList.clear();
    }    

//  ****************************************************************************
    
    /** Remove the objects that was selected. */
    public List removeSelection()
    {
        ArrayList<ArrayList> sel = new ArrayList<ArrayList>();
        HalfEdgePrepModel mdlDataStructure = (HalfEdgePrepModel)model.getDataStructure();
        OpEulerKVFS opKVFS = new OpEulerKVFS(mdlDataStructure);
        OpEulerKEV  opKEV= new OpEulerKEV(mdlDataStructure);
        OpEulerKF   opKF = new OpEulerKF(mdlDataStructure);
        Object obj = null;
                
        MarkDraw pd;
        LineDraw ld;
        AreaDraw fd;
        int index;
        
        ListIterator itr = pointsDrawList.listIterator();
        while(itr.hasNext())
        {
            pd = (MarkDraw)itr.next();
            if (pd.isSelected())
            {
            	Vertex vert = (Vertex)pd.getRepresents();
				index = selections.indexOf(pd.getRepresents());
				selections.remove(index);
				opKVFS.removeVertex(vert);
				sel.add(opKVFS.getObjectsRemoved());
                obj = vert;
            }
        }     
        
		ListIterator lns = linesDrawList.listIterator();
		while(lns.hasNext())
		{
			ld = (LineDraw)lns.next();
			if (ld.isSelected())
			{
				Edge edge = (Edge)ld.getRepresents();
				index = selections.indexOf(ld.getRepresents());
				selections.remove(index);
				opKEV.removeEdge(edge);
				sel.add(opKEV.getObjectsRemoved());
				obj = edge;
			}
		}
		
		ListIterator fcs = facesDrawList.listIterator();
		while(fcs.hasNext())
		{
			fd = (AreaDraw)fcs.next();
			if (fd.isSelected())
			{
				Face face = (Face)fd.getRepresents();
				index = selections.indexOf(fd.getRepresents());
				selections.remove(index);
				opKF.removeFace(face);
				ArrayList<Face> faceList = new ArrayList<Face>();
				faceList.add(face);
				sel.add(faceList);
				obj = face;
			}
		} 		

		this.renumerate(obj);
		this.compose();
		return sel;
    }
    
//  ****************************************************************************
    
    /** Verify if the model already contains an object. */
    public boolean contains(Object obj)
    {
    	if (obj instanceof Vertex)
    	{
    		return this.contains((Vertex)obj);
    	}
    	if (obj instanceof Edge)
    	{
    		return this.contains((Edge)obj);
    	}
    	if (obj instanceof Face)
    	{
    		return this.contains((Face)obj);
    	}
    	return false;
    }
    
    
//  ****************************************************************************
    
    /** Verify if the model already contains one point 2d. */
    public boolean contains(Point2D p2d)
    {
        Point p = view.getDrawingArea().getViewPoint(p2d);
        Draw draw;
		
        ListIterator pts = pointsDrawList.listIterator();
        while(pts.hasNext()) {
            draw = (Draw)pts.next();
            if (draw.contains(p))
            {
                return true;
            }
        }
        
        ListIterator lns = linesDrawList.listIterator();
        while(lns.hasNext()) {
            draw = (Draw)lns.next();
            if (draw.contains(p))
            {
                return true;
            }
        }
        
        ListIterator fcs = facesDrawList.listIterator();
        while(fcs.hasNext()) {
            draw = (Draw)fcs.next();
            if (draw.contains(p))
            {
                return true;
            }
        }        
        
		return false;
    }
        
//  ****************************************************************************
    
    /** Verify if the model already contains one point 3d. */
    public boolean contains(IPoint3d p3d)
    { 	
    	IPoint3d p;
        PlanarSubdivision plnSub = model.getDataStructure().getPlanarSubdivision();
        ListIterator itr = plnSub.getVertexList().listIterator();
        while(itr.hasNext())
        {
            p = ((Vertex)itr.next()).getCoords();
            if ((p.x == p3d.x) & (p.y == p3d.y) & (p.z == p3d.z))
            {
            	return true;
            }
        }
        return false;
    }
    
    
//  ****************************************************************************
    
//    /** Verify if the model already contains a vertex. */
//    public boolean contains(Vertex v)
//    { 	
//    	Vertex vert;
//        PlanarSubdivision plnSub = model.getDataStructure().getPlanarSubdivision();
//        ListIterator itr = plnSub.getVertexList().listIterator();
//        while(itr.hasNext())
//        {
//            vert = (Vertex)itr.next();
//            if (v.equals(vert))
//            {
//            	return true;
//            }
//        }
//        return false;
//    }
//    
////  ****************************************************************************
//    
//    /** Verify if the model already contains one edge. */
//    public boolean contains(Edge newEdge)
//    {
//    	Edge edge;
//        IPoint3d p1n, p2n, p1e, p2e;
//        PlanarSubdivision plnSub = model.getDataStructure().getPlanarSubdivision();
//        ListIterator itr = plnSub.getEdgeList().listIterator();
//        while(itr.hasNext())
//        {
//            edge = (Edge)itr.next();
//            p1e = edge.getVStart().getCoords();
//            p2e = edge.getVEnd().getCoords();            
//            
//            p1n = newEdge.getVStart().getCoords();
//            p2n = newEdge.getVEnd().getCoords();
//            
//            if ( ((p1n == p1e) & (p2n == p2e)) || ((p1n == p2e) & (p2n == p1e)) )
//            {	
//            	return true;
//            }
//        }
//        return false;    	
//    	
//    }     
//    
////  ****************************************************************************
//    
//    /** Verify if the model already contains one edge. */
//    public boolean contains(Face newFace)
//    {
//    	int cont;
//    	Face face;
//    	HalfEdge he;
//    	List<HalfEdge> halfEdgesNewFace = new LinkedList<HalfEdge>();
//    	halfEdgesNewFace = newFace.getLoopList().get(0).getHalfEdgeList();
//    	
//        PlanarSubdivision plnSub = model.getDataStructure().getPlanarSubdivision();
//    	
//        List<HalfEdge> halfEdgesFace;
//        ListIterator itr = plnSub.getFaceList().listIterator();
//        while(itr.hasNext())
//        {
//        	face = (Face)itr.next();
//        	halfEdgesFace = new LinkedList<HalfEdge>();
//        	halfEdgesFace = model.getDataStructure().getFaceHalfEdges(face);
//        	cont = 0;
//        	for (int i=0; i<halfEdgesNewFace.size(); i++)
//        	{        	
//        		he = halfEdgesNewFace.get(i);
//            	if (halfEdgesFace.contains(he)) { cont++; }
//        	}
//        	if (cont == halfEdgesNewFace.size()) { return true; }
//        }
//        return false;
//    }
   
//  ****************************************************************************
    
   /** Without code: this method implements the Interface Controller */
    public Point pick(Point p)
    {
        return null;
    }
    
//  ****************************************************************************
    
    /** 
     * The method check if the draw is selected
     * @return true if there is any selected draw in the list.
     * @return false if there is no selected draw in the list.
     */
    public boolean isSelected()
    {
		Draw draw;

		ListIterator pts = pointsDrawList.listIterator();
		while(pts.hasNext()) {
			draw = (Draw)pts.next();
			if (draw.isSelected()) {
				return true;
			}
		}
		
		ListIterator lns = linesDrawList.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
			if (draw.isSelected()) {
				return true;
			}
		}
		
		
		ListIterator fcs = facesDrawList.listIterator();
		while(fcs.hasNext()) {
			draw = (Draw)fcs.next();
			if (draw.isSelected()) {
				return true;
			}
		}		
		
		return false;
    }    
    
//  **************************************************************************** 
    
    /** Select the draw objects in the drawing area. */
    public void select(Point p)
    {
        Draw draw;
        int index;

        ListIterator pts = pointsDrawList.listIterator();
        while(pts.hasNext()) 
        {
            draw = (Draw)pts.next();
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
        

		ListIterator lns = linesDrawList.listIterator();
		while(lns.hasNext())
		{
			draw = (Draw)lns.next();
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
		
		
		ListIterator fcs = facesDrawList.listIterator();
		while(fcs.hasNext())
		{
			draw = (Draw)fcs.next();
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
		
		HoleDraw drawHole;
		ListIterator hls = holesDrawList.listIterator();
		while(hls.hasNext())
		{
			drawHole = (HoleDraw)hls.next();
			if (drawHole.contains(p))
			{
				if (drawHole.isSelected())
				{
					drawHole.setSelected(false);
					index = selections.indexOf(drawHole);
					selections.remove(index);
					return;
				}
				else
				{
					drawHole.setSelected(true);
					selections.add(drawHole);
					return;
				}
			}
		}		
		
    }
    
//  ****************************************************************************
       
    /** All objects are selected. */
    public void selectAll()
    {
    	Draw draw;
    	ListIterator pts = pointsDrawList.listIterator();
		while(pts.hasNext())
		{
			draw = (Draw)pts.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}  
		
		ListIterator lns = linesDrawList.listIterator();
		while(lns.hasNext())
		{
			draw = (Draw)lns.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
		ListIterator fcs = facesDrawList.listIterator();
		while(fcs.hasNext())
		{
			draw = (Draw)fcs.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}		
    }
    
//  ****************************************************************************
    
    /** Select only all edges. */
    public void selectAllEdges()
    {
    	Draw draw;
		ListIterator lns = linesDrawList.listIterator();
		while(lns.hasNext())
		{
			draw = (Draw)lns.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
    } 
    
//  ****************************************************************************
    
    /** Select only all vertex. */
    public void selectAllVertex()
    {
    	Draw draw;
    	ListIterator pts = pointsDrawList.listIterator();
		while(pts.hasNext())
		{
			draw = (Draw)pts.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}  
    } 
    
//  ****************************************************************************
    
    /** Select only all faces. */
    public void selectAllFaces()
    {
    	Draw draw;
    	ListIterator fcs = facesDrawList.listIterator();
		while(fcs.hasNext())
		{
			draw = (Draw)fcs.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}  
    }        

//  ****************************************************************************
    
    /** Remove the selection marks */
    public void unSelectAll()
    {
    	Draw draw;
    	ListIterator pts = pointsDrawList.listIterator();
		while(pts.hasNext())
		{
			draw = (Draw)pts.next();
			draw.setSelected(false);
		} 
		
		ListIterator lns = linesDrawList.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
			draw.setSelected(false);
		}
		
		ListIterator fcs = facesDrawList.listIterator();
		while(fcs.hasNext()) {
			draw = (Draw)fcs.next();
			draw.setSelected(false);
		}
		
		ListIterator hls = holesDrawList.listIterator();
		while(hls.hasNext()) {
			draw = (Draw)hls.next();
			draw.setSelected(false);
		}
		
		selections.clear();
    }

//  ****************************************************************************
    
    /** Return the selection list. */
    public ArrayList<Object> getSelection()
    {
    	return selections;
    }
    
    
//  ****************************************************************************
    
    /** Return the areaDraw of a face. */
    public AreaDraw getAreaDraw(Face face)
    {
    	AreaDraw drawObj;
    	ListIterator fcs = this.facesDrawList.listIterator();
    	while(fcs.hasNext())
    	{
    		drawObj = (AreaDraw)fcs.next();
    		if (drawObj.getRepresents().equals(face))
    		{
    			return drawObj;
    		}
    	}
		return null;
    }
    
   
//  ****************************************************************************
    
    /** Return the represents of an draw object. */
    public Object getRepresents(Point pView)
    {
		Draw drawObj;

		// Points
		ListIterator pts = pointsDrawList.listIterator();
		while(pts.hasNext())
		{
			drawObj = (Draw)pts.next();
			if (drawObj.contains(pView))
			{
				drawObj.setSelected(true);
				return drawObj.getRepresents();
			}
		}
		
		
		// Lines
		ListIterator lns = this.linesDrawList.listIterator();
		while(lns.hasNext())
		{
			drawObj = (Draw)lns.next();
			if (drawObj.contains(pView))
			{
				drawObj.setSelected(true);
				return drawObj.getRepresents();
			}
		}
		
		// Faces
		ListIterator fcs = this.facesDrawList.listIterator();
		while(fcs.hasNext())
		{
			drawObj = (Draw)fcs.next();
			if (drawObj.contains(pView))
			{
				drawObj.setSelected(true);
				return drawObj.getRepresents();
			}
		}
		
		return null;

    }
    
//  ****************************************************************************
    
    /** Return the current geometric transform. */
    public GeometricTransformation getCurrentTransform()
    {
    	return this.geoTransform;
    }
    
//  ****************************************************************************
    
    /** Without code: this method implements the Interface Controller */
    public Object get(Point2D po)
    {
    	return null;
    }
    
//  ****************************************************************************
    
    /** Return the facesDrawList. */
    public ArrayList<Draw> getFacesDrawList()
    {
    	return this.facesDrawList;
    }  
    
//  ****************************************************************************
    
    /** Return the holesDrawList. */
    public ArrayList<Draw> getHolesDrawList()
    {
    	return this.holesDrawList;
    }    
    
//  ****************************************************************************
    
    /** Return the linesDrawList. */
    public ArrayList<Draw> getLinesDrawList()
    {
    	return this.linesDrawList;
    }
    
//  ****************************************************************************
    
    /** Return the pointsDrawList. */
    public ArrayList<Draw> getPointsDrawList()
    {
    	return this.pointsDrawList;
    }    
	
//	**************************************************************************** 
	
	/** 
	 * The method find the max and minimum to x and y coordinates of the draw's points
	 * @return limits the draw's limits
	 */
	public Rectangle2D.Double findMinMax()
	{
		PlanarSubdivision plnSub = model.getDataStructure().getPlanarSubdivision();
		List vertices = plnSub.getVertexList();
		IMatrix m = new IMatrix(4,4);
		m = geoTransform.getMatrix();
		IMatrix pt = new IMatrix(1,4);
		
		double xMin = 0.0;
		double yMin = 0.0;
		double xMax = 0.0;
		double yMax = 0.0;
		
		for(int i=0;i<vertices.size();i++){
			pt.setElement(0,0,((IPoint3d)((Vertex)vertices.get(i)).getCoords()).x);
			pt.setElement(0,1,((IPoint3d)((Vertex)vertices.get(i)).getCoords()).y);
			pt.setElement(0,2,((IPoint3d)((Vertex)vertices.get(i)).getCoords()).z);
			pt.setElement(0,3,1);
			pt.mul(m);
			
			if(pt.getElement(0,0)<= xMin)
				xMin = pt.getElement(0,0);
			if(pt.getElement(0,1)<= yMin)
				yMin = pt.getElement(0,1);
			if(pt.getElement(0,0) >= xMax)
				xMax = pt.getElement(0,0);
			if(pt.getElement(0,1)>= yMax)
				yMax = pt.getElement(0,1);
		}
		
		yMin -= 0.5;
		yMax += 0.5;
		xMin -= 0.5;
		xMax += 0.5;
		
		Rectangle2D.Double limits = new Rectangle2D.Double(xMin, yMin, xMax, yMax);
		return limits;
	}    
    
//  ****************************************************************************
	  
	// Samuel
	public void fit2()
	{
		// Calculating bounds
		if(view.getViewState().isDistort())
		{
			Rectangle2D.Double limits = findMinMax();
			limits.x = limits.x - 0.5*limits.width;
			limits.y = limits.y - 0.15*limits.height;
			limits.width =  1.5*limits.width;
			limits.height = 1.15*limits.height;
			((PrepView)this.view).getDrawingArea().setZoom(limits);
		}
		else if(!view.getViewState().isDistort())
		{
			Rectangle2D.Double limits = findMinMax();
			Rectangle2D.Double limAt = view.getViewState().getLimits();
			limits.x = limits.x - 0.5*(limAt.width) ;
			limits.y = limits.y - 0.35*(limits.height) ;
			limits.width =  1.35*limits.width;
			limits.height = 1.35*limits.height;
			((PrepView)this.view).getDrawingArea().setZoom(limits);	
		}
	}   
		
//  ****************************************************************************    
    
	/** Extends all the drawings in the drawing area. */
    public void fit()
    {
        //Calculating bounds
        if (pointsDrawList.size() >= 2){
            Point leftUp = new Point();
            Point rightDown = new Point();
            MarkDraw po;
            
            ListIterator pts = pointsDrawList.listIterator();
            po = (MarkDraw)pts.next();
            leftUp.x = po.getLocation().x;
            leftUp.y = po.getLocation().y;
            rightDown.x = po.getLocation().x;
            rightDown.y = po.getLocation().y;
            
            while (pts.hasNext()){
                po = (MarkDraw)pts.next();
                
                if (po.getLocation().x < leftUp.x){
                    leftUp.x = po.getLocation().x;
                }
                if (po.getLocation().x > rightDown.x){
                    rightDown.x = po.getLocation().x;
                }
                if (po.getLocation().y < leftUp.y){
                    leftUp.y = po.getLocation().y;
                }
                if (po.getLocation().y > rightDown.y){
                    rightDown.y = po.getLocation().y;
                }
            }
            
            //Adding some border
            DrawingArea da = view.getDrawingArea();
            
            leftUp.x = leftUp.x - 15;
            leftUp.y = leftUp.y - 15;
            rightDown.x = rightDown.x + 15;
            rightDown.y = rightDown.y + 15;
            
            Point2D p1 = da.getWorldPoint(leftUp);
            Point2D p2 = da.getWorldPoint(rightDown);
            Rectangle2D r = new Rectangle2D.Double(p1.getX(), p2.getY(), p2.getX(), p1.getY());

            da.setZoom(r);
        }
    }
    
//	****************************************************************************	
	
	/** Return the variable baricenter. */
	public Vertex getBaricenter() 
	{				
    	return baricenter;
	}

//  ****************************************************************************
}// end of this class
