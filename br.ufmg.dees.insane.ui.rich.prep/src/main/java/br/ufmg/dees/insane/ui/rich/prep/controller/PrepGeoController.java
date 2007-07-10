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
import java.awt.geom.GeneralPath;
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
import br.ufmg.dees.insane.draw.ArcDraw;
import br.ufmg.dees.insane.draw.AreaGPDraw;
import br.ufmg.dees.insane.draw.AxisDraw3D;
import br.ufmg.dees.insane.draw.AxisDrawPerspective;
import br.ufmg.dees.insane.draw.CircleDraw;
import br.ufmg.dees.insane.draw.CubicCurveDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.HoleGPDraw;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.draw.QuadCurveDraw;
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
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * The geometric controller for the half-edge model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since february 2007
 * @version 11/06/2007
 */

public class PrepGeoController implements Controller {
    private IView view;
    private GeoPrepModel model;
    private ArrayList<Draw> ctrlptDrawList;
    private ArrayList<Draw> pointsDrawList;
    private ArrayList<Draw> linesDrawList;
    private ArrayList<Draw> facesDrawList;
    private ArrayList<Draw> holesDrawList;
    private ArrayList<Draw> quadsDrawList;
    private ArrayList<Draw> cubicsDrawList;
    private ArrayList<Draw> circleDrawList;
    private ArrayList<Draw> arcDrawList;
    private ArrayList<Object> selections;
    private PrepViewState state;
    private GeometricTransformation geoTransform;
	private Vertex baricenter; 
	private IPoint3d lastPoint3d;

    
    
//  ****************************************************************************
    
    /**
     * The constructor method xyplot_controller, inicializes IView 
     * @param vs a IView
     * @see XYPlotInterface
     */
    public PrepGeoController(IView vs) 
    {
        this.view = vs;
        this.ctrlptDrawList = new ArrayList<Draw>();
        this.pointsDrawList  = new ArrayList<Draw>();
        this.linesDrawList = new ArrayList<Draw>();
        this.facesDrawList = new ArrayList<Draw>();
        this.holesDrawList = new ArrayList<Draw>();
        this.quadsDrawList = new ArrayList<Draw>();
        this.cubicsDrawList = new ArrayList<Draw>();
        this.circleDrawList = new ArrayList<Draw>();
        this.arcDrawList = new ArrayList<Draw>();
        this.selections  = new ArrayList<Object>();
        this.baricenter = new Vertex("", new IPoint3d(0,0,0));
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
        IPoint3d p3d, p1, p2, p3, cen;
        @SuppressWarnings("unused")
        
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
		//Drawing the faces
    	g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	 	Face face;
	 	AreaGPDraw areaDraw;
        ListIterator fcs = facesDrawList.listIterator();
        while(fcs.hasNext())
        {
        	areaDraw = (AreaGPDraw)fcs.next();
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
				Point pc = FaceTools.getCenterFace(view, face);
				label.setCentre(pc);
				label.setLocation(new Point(pc.x, pc.y));
				drawLbl = (Draw)label;
				drawLbl.draw(g);
			}
		}
        
	 	//----------------------------------------------------------------------
		//Drawing the holes
    	g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        HoleGPDraw drawHole;
        ListIterator hls = holesDrawList.listIterator();
        while(hls.hasNext())
        {
        	drawHole = (HoleGPDraw)hls.next();
        	drawHole.draw(g);
        }
	 	
        
	 	//----------------------------------------------------------------------
	 	//Draw the Lines
    	g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	 	Edge edge;
        LineDraw drawLine;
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
            	Point pv1 = InquiryView.getPointTransformed(this.view,edge.getVStart().getCoords());
            	Point pv2 = InquiryView.getPointTransformed(this.view,edge.getVEnd().getCoords());
            	Point pc = new Point( ((pv2.x + pv1.x)/ 2), ((pv2.y + pv1.y)/ 2) );
            	label.setCentre(pc);
            	label.setLocation(new Point(pc.x+10, pc.y-5));
            	drawLbl = (Draw)label;
            	drawLbl.draw(g);
            }
        }
        
	 	//----------------------------------------------------------------------
	 	//Draw the QuadCurves
    	g.setStroke(new BasicStroke(0.90f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	 	QuadCurveDraw drawQuad;
        ListIterator qds = quadsDrawList.listIterator();
        while(qds.hasNext())
        {
        	drawQuad = (QuadCurveDraw)qds.next();
            obj = (Object)drawQuad.getRepresents();
            edge = (Edge)obj;
            g.setColor(this.state.getEdgeViewState().getLineColor());
            drawQuad.draw(g);
            if (this.state.getEdgeViewState().isLabelOn())
            {
            	g.setColor(this.state.getEdgeViewState().getLabelColor());
            	label = new StringDraw();
            	label.setString(edge.getId());
            	label.setFontSize(state.getEdgeViewState().getTextSize());
            	Point pv1 = InquiryView.getPointTransformed(this.view,edge.getVStart().getCoords());
            	Point pv2 = InquiryView.getPointTransformed(this.view,edge.getVEnd().getCoords());
            	Point pctrl = InquiryView.getPointTransformed(this.view,((QuadraticCurve)edge.getShapeCurve()).getControlPoint());
            	Point p12 = new Point( ((pv2.x + pv1.x)/ 2), ((pv2.y + pv1.y)/ 2) );
            	Point pc = new Point( ((p12.x + pctrl.x)/ 2), ((p12.y + pctrl.y)/ 2) );
            	label.setCentre(pc);
            	label.setLocation(new Point(pc.x+10, pc.y-5));
            	drawLbl = (Draw)label;
            	drawLbl.draw(g);
            }
        } 
        
        
	 	//----------------------------------------------------------------------
	 	//Draw the CubicCurves
    	g.setStroke(new BasicStroke(0.90f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	 	CubicCurveDraw drawCubic;
        ListIterator cbs = cubicsDrawList.listIterator();
        while(cbs.hasNext())
        {
        	drawCubic = (CubicCurveDraw)cbs.next();
            obj = (Object)drawCubic.getRepresents();
            edge = (Edge)obj;
            g.setColor(this.state.getEdgeViewState().getLineColor());
            drawCubic.draw(g);
            if (this.state.getEdgeViewState().isLabelOn())
            {
            	g.setColor(this.state.getEdgeViewState().getLabelColor());
            	label = new StringDraw();
            	label.setString(edge.getId());
            	label.setFontSize(state.getEdgeViewState().getTextSize());
            	Point pctrl1 = InquiryView.getPointTransformed(this.view,((CubicCurve)edge.getShapeCurve()).getControlPoint1());
            	Point pctrl2 = InquiryView.getPointTransformed(this.view,((CubicCurve)edge.getShapeCurve()).getControlPoint2());
            	Point pc = new Point( ((pctrl2.x + pctrl1.x)/ 2), ((pctrl2.y + pctrl1.y)/ 2) );
            	label.setCentre(pc);
            	label.setLocation(new Point(pc.x+10, pc.y-5));
            	drawLbl = (Draw)label;
            	drawLbl.draw(g);
            }
        }
                   
        
	 	//----------------------------------------------------------------------
	 	//Draw the Circles
    	g.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	 	CircleDraw drawCircle;
        ListIterator cir = circleDrawList.listIterator();
        while(cir.hasNext())
        {
        	drawCircle = (CircleDraw)cir.next();
            obj = (Object)drawCircle.getRepresents();
            edge = (Edge)obj;
            g.setColor(this.state.getEdgeViewState().getLineColor());
            drawCircle.draw(g);
            if (this.state.getEdgeViewState().isLabelOn())
            {
            	g.setColor(this.state.getEdgeViewState().getLabelColor());
            	label = new StringDraw();
            	label.setString(edge.getId());
            	label.setFontSize(state.getEdgeViewState().getTextSize());
            	Point pc = InquiryView.getPointTransformed(this.view,((Circle)edge.getShapeCurve()).getCenter());
            	label.setCentre(pc);
            	label.setLocation(new Point(pc.x+10, pc.y-5));
            	drawLbl = (Draw)label;
            	drawLbl.draw(g);
            }
        }   
        
        
	 	//----------------------------------------------------------------------
	 	//Draw the Arcs
    	g.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	 	ArcDraw drawArc;
        ListIterator arc = arcDrawList.listIterator();
        while(arc.hasNext())
        {
        	drawArc = (ArcDraw)arc.next();
            obj = (Object)drawArc.getRepresents();
            edge = (Edge)obj;
            g.setColor(this.state.getEdgeViewState().getLineColor());
            drawArc.draw(g);
            if (this.state.getEdgeViewState().isLabelOn())
            {
            	g.setColor(this.state.getEdgeViewState().getLabelColor());
            	label = new StringDraw();
            	label.setString(edge.getId());
            	label.setFontSize(state.getEdgeViewState().getTextSize());
            	Point pc = InquiryView.getPointTransformed(this.view,((Arc)edge.getShapeCurve()).getCenter());
            	label.setCentre(pc);
            	label.setLocation(new Point(pc.x+10, pc.y-5));
            	drawLbl = (Draw)label;
            	drawLbl.draw(g);
            }
        }         
        
        
	 	//----------------------------------------------------------------------
	 	// Draw the Points
    	g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		NumberFormat nf; 
		nf = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(2);
		nf.setMinimumFractionDigits(2);
		
        MarkDraw markVertex = null;
        Vertex vert; 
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
        
        // Draw the control points
        if (this.state.getVertexViewState().isCtrlPttOn())
        {
        	g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        	ListIterator ctr = ctrlptDrawList.listIterator();
        	while(ctr.hasNext())
        	{
        		MarkDraw markCtrl = (MarkDraw)ctr.next();
        		g.setColor(this.state.getVertexViewState().getCtrlColor());
        		markCtrl.draw(g);
        	}
        }
        
        
    	//----------------------------------------------------------------------
    	// Draw the Axis3D at baricenter
        if (state.getAxisVisible())
        {
    		double x, y, z;
        	double inc = state.getAxisMarkSize();
        	
        	if (state.getAxisAtBaricenter())
        	{
        		x = this.baricenter.getCoords().x;
        		y = this.baricenter.getCoords().y;
        		z = this.baricenter.getCoords().z;
        	}
        	else
        	{
        		x = state.getAxisXPosition();
        		y = state.getAxisYPosition();
        		z = state.getAxisZPosition();
        	}

        	cen = new IPoint3d(x, y, z);
        	p1  = new IPoint3d(x + inc, y, z);
        	p2  = new IPoint3d(x, y + inc, z);
        	p3  = new IPoint3d(x, y, z + inc);

        	Point pc =   InquiryView.getPointTransformed(view, cen);
        	Point pv1 = InquiryView.getPointTransformed(view, p1);
        	Point pv2 = InquiryView.getPointTransformed(view, p2);
        	Point pv3 = InquiryView.getPointTransformed(view, p3);

        	AxisDraw3D drawAxis = new AxisDraw3D(pc, pv1, pv2, pv3);
        	drawAxis.setPenWidth(2.0f);
        	drawAxis.draw(g);
        }
        
       
    } // end Draw

//  ****************************************************************************
    
    /** Adds objects in the half-edge model and in a list of drawings */
    public void add(Object obj)
    {
    }// end Add
    
  
//  ****************************************************************************
    
    /** Makes drawing objects from model. */
    public void compose()
    {
      PlanarSubdivision plnSub = model.getDataStructure().getPlanarSubdivision();
      Vertex vert;
      
      //------------------------------------------------------------------------
      // Vertices
      pointsDrawList = new ArrayList<Draw>(); 
      ListIterator itr_vert = plnSub.getVertexList().listIterator();
      while (itr_vert.hasNext())
      {
    	  vert = (Vertex)itr_vert.next();
    	  if(!this.state.getVertexViewState().getInvisibleList().contains(vert))
    	  {
    		  Point p = InquiryView.getPointTransformed(this.view,vert.getCoords());
              int size =  this.state.getVertexViewState().getMarkSize();
              byte type = this.state.getVertexViewState().getMarkType();
        	  pointsDrawList.add(new MarkDraw (p,"",size,(byte)1,type,vert));
    	  }
      }
      
      
      //------------------------------------------------------------------------
      // Edges
      linesDrawList   = new ArrayList<Draw>();
      quadsDrawList   = new ArrayList<Draw>();
      cubicsDrawList  = new ArrayList<Draw>();
      circleDrawList  = new ArrayList<Draw>();
      arcDrawList     = new ArrayList<Draw>();
      ctrlptDrawList  = new ArrayList<Draw>();
      Edge edge;
	  
	  ListIterator itr_edge = plnSub.getEdgeList().listIterator();
	  while (itr_edge.hasNext())
	  {
		  edge = (Edge)itr_edge.next();
		  if(!this.state.getEdgeViewState().getInvisibleList().contains(edge))
		  {
			  Point p1 = InquiryView.getPointTransformed(this.view,edge.getVStart().getCoords());
			  Point p2 = InquiryView.getPointTransformed(this.view,edge.getVEnd().getCoords());
			  
			  Curve shapeCurve = edge.getShapeCurve();
			  
			  if (shapeCurve instanceof QuadraticCurve) 
			  { 
				  QuadraticCurve quadCurve = (QuadraticCurve)shapeCurve;
				  Point pCrtl1 = InquiryView.getPointTransformed(this.view,quadCurve.getControlPoint());
				  quadsDrawList.add(new QuadCurveDraw(p1, pCrtl1, p2, edge));
				  
	              int size =  this.state.getVertexViewState().getMarkSize();
	              byte type = this.state.getVertexViewState().getCtrlType();
	   	          ctrlptDrawList.add(new MarkDraw (pCrtl1,"",size,(byte)1,type,quadCurve.getControlPoint()));
				  
			  }
			  else if (shapeCurve instanceof CubicCurve)
			  {
				  CubicCurve cubicCurve = (CubicCurve)shapeCurve;
				  Point pCrtl1 = InquiryView.getPointTransformed(this.view,cubicCurve.getControlPoint1());
				  Point pCrtl2 = InquiryView.getPointTransformed(this.view,cubicCurve.getControlPoint2());
				  cubicsDrawList.add(new CubicCurveDraw(p1, pCrtl1, pCrtl2, p2, edge));
				  
	              int size =  this.state.getVertexViewState().getMarkSize();
	              byte type = this.state.getVertexViewState().getCtrlType();
	   	          ctrlptDrawList.add(new MarkDraw (pCrtl1,"",size,(byte)1,type,cubicCurve.getControlPoint1()));
	   	          ctrlptDrawList.add(new MarkDraw (pCrtl2,"",size,(byte)1,type,cubicCurve.getControlPoint2()));
			  }
			  else if (shapeCurve instanceof Circle)
			  {
				  Circle circleCurve = (Circle)shapeCurve;
				  Point p0 = InquiryView.getPointTransformed(this.view, circleCurve.getCenter());
				  circleDrawList.add(new CircleDraw(p0, p1, edge));
				  
	              int size =  this.state.getVertexViewState().getMarkSize();
	              byte type = this.state.getVertexViewState().getCtrlType();
	   	          ctrlptDrawList.add(new MarkDraw (p0,"",size,(byte)1,type,circleCurve.getCenter()));
			  }
			  else if (shapeCurve instanceof Arc)
			  {
				  Arc arcCurve = (Arc)shapeCurve;
				  Point pc  = InquiryView.getPointTransformed(this.view, arcCurve.getCenter());
				  //double[] angles = ArcTools.getArcAngles(arcCurve.getCenter(), edge.getVStart().getCoords(), edge.getVEnd().getCoords(), arcCurve.getAuxiliarPoint());
				  //arcDrawList.add(new ArcDraw(pc, p1, p2, angles[0], angles[1], edge));
				  arcDrawList.add(new ArcDraw(pc, p1, p2, edge));
				  
	              int size =  this.state.getVertexViewState().getMarkSize();
	              byte type = this.state.getVertexViewState().getCtrlType();
	   	          ctrlptDrawList.add(new MarkDraw (pc,"",size,(byte)1,type,arcCurve.getCenter()));
	   	          //ctrlptDrawList.add(new MarkDraw (pax,"",size,(byte)1,type,arcCurve.getAxis()));
			  }
			  else
			  {
				  linesDrawList.add(new LineDraw(p1, p2, edge));  
			  }  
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
    		  // caso geral de faces que possuem mais de uma half-edge
    		  if (model.getDataStructure().getFaceHalfEdges(face).size() > 1)
    		  {
    			  ArrayList<GeneralPath> facePaths = new ArrayList<GeneralPath>();
    			  facePaths = FaceTools.getFacePaths((PrepView)view, face);

    			  ArrayList<Polygon> facePolygons = new ArrayList<Polygon>();
    			  facePolygons = FaceTools.getFacePolygons((PrepView)view, face);

    			  facesDrawList.add(new AreaGPDraw(facePolygons, facePaths, face));

    			  for (int i=1; i<facePaths.size(); i++)
    			  {
    				  HoleGPDraw hole = new HoleGPDraw(face, facePaths.get(i), i);
    				  holesDrawList.add(hole);
    			  }
    		  }
    		  else
    		  {
    			  // caso de face circular que possui apenas uma half-edge.
    			  edge = model.getDataStructure().getFaceEdges(face).get(0);
    			  ArrayList<GeneralPath> facePaths = new ArrayList<GeneralPath>();
    			  facePaths = FaceTools.getFaceCircularPath(edge, (PrepView)view);
    			  
    			  ArrayList<Polygon> facePolygons = new ArrayList<Polygon>();
    			  facePolygons = FaceTools.getFaceCircularPolygon(edge, (PrepView)view);
    			  
    			  facesDrawList.add(new AreaGPDraw(facePolygons, facePaths, face));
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
    	ctrlptDrawList.clear();
    	linesDrawList.clear();
    	quadsDrawList.clear();
    	cubicsDrawList.clear();
    	circleDrawList.clear();
    	arcDrawList.clear();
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
        int index;
        
        
        ListIterator it_pt = pointsDrawList.listIterator();
        while(it_pt.hasNext())
        {
        	MarkDraw pd = (MarkDraw)it_pt.next();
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
        
               
		ListIterator it_lns = linesDrawList.listIterator();
		while(it_lns.hasNext())
		{
			LineDraw ld = (LineDraw)it_lns.next();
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
		
		
		ListIterator it_qds = quadsDrawList.listIterator();
		while(it_qds.hasNext())
		{
			QuadCurveDraw qd = (QuadCurveDraw)it_qds.next();
			if (qd.isSelected())
			{
				Edge edge = (Edge)qd.getRepresents();
				index = selections.indexOf(qd.getRepresents());
				selections.remove(index);
				opKEV.removeEdge(edge);
				sel.add(opKEV.getObjectsRemoved());
				obj = edge;
			}
		}
		
		
		ListIterator it_cbs = cubicsDrawList.listIterator();
		while(it_cbs.hasNext())
		{
			CubicCurveDraw cb = (CubicCurveDraw)it_cbs.next();
			if (cb.isSelected())
			{
				Edge edge = (Edge)cb.getRepresents();
				index = selections.indexOf(cb.getRepresents());
				selections.remove(index);
				opKEV.removeEdge(edge);
				sel.add(opKEV.getObjectsRemoved());
				obj = edge;
			}
		}
		
		
		ListIterator it_cir = circleDrawList.listIterator();
		while(it_cir.hasNext())
		{
			CircleDraw cd = (CircleDraw)it_cir.next();
			if (cd.isSelected())
			{
				Edge edge = (Edge)cd.getRepresents();
				index = selections.indexOf(cd.getRepresents());
				selections.remove(index);
				opKEV.removeEdge(edge);
				sel.add(opKEV.getObjectsRemoved());
				obj = edge;
			}
		}	
		
		
		ListIterator it_arc = arcDrawList.listIterator();
		while(it_arc.hasNext())
		{
			ArcDraw ard = (ArcDraw)it_arc.next();
			if (ard.isSelected())
			{
				Edge edge = (Edge)ard.getRepresents();
				index = selections.indexOf(ard.getRepresents());
				selections.remove(index);
				opKEV.removeEdge(edge);
				sel.add(opKEV.getObjectsRemoved());
				obj = edge;
			}
		}		
		
		
		ListIterator it_fcs = facesDrawList.listIterator();
		while(it_fcs.hasNext())
		{
			AreaGPDraw fd = (AreaGPDraw)it_fcs.next();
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
	
	public boolean containsControl(IPoint3d p3d) 
	{
		IPoint3d pt;
		Draw draw;
		ListIterator pts = ctrlptDrawList.listIterator();
		while(pts.hasNext()) 
		{
			draw = (Draw)pts.next();
			pt = ((IPoint3d)draw.getRepresents());
			if ((pt.x == p3d.x) & (pt.y == p3d.y) & (pt.z == p3d.z))
			{
				lastPoint3d = pt;
				return true;
			}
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
    
    /** Verify if the model already contains a vertex with the 3d point. */
    public Vertex searchVertex(IPoint3d p3d)
    { 	
    	IPoint3d pt;
        PlanarSubdivision plnSub = model.getDataStructure().getPlanarSubdivision();
        ListIterator itr = plnSub.getVertexList().listIterator();
        while(itr.hasNext())
        {
        	Vertex v = (Vertex)itr.next();
            pt = v.getCoords();
            if ((pt.x == p3d.x) & (pt.y == p3d.y) & (pt.z == p3d.z))
            {
            	return v;
            }
        }
        
        return null;
    }    
        
//  ****************************************************************************
    
    /** Verify if the model already contains one point 3d. */
    public boolean contains(IPoint3d p3d)
    { 	
    	IPoint3d pt;
        PlanarSubdivision plnSub = model.getDataStructure().getPlanarSubdivision();
        ListIterator itr = plnSub.getVertexList().listIterator();
        while(itr.hasNext())
        {
            pt = ((Vertex)itr.next()).getCoords();
            if ((pt.x == p3d.x) & (pt.y == p3d.y) & (pt.z == p3d.z))
            {
            	return true;
            }
        }
        
        return false;
    }
    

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

		ListIterator it_pts = pointsDrawList.listIterator();
		while(it_pts.hasNext()) {
			draw = (Draw)it_pts.next();
			if (draw.isSelected()) {
				return true;
			}
		}
		
		ListIterator it_ctr = ctrlptDrawList.listIterator();
		while(it_ctr.hasNext()) {
			draw = (Draw)it_ctr.next();
			if (draw.isSelected()) {
				return true;
			}
		}
		
		ListIterator it_lns = linesDrawList.listIterator();
		while(it_lns.hasNext()) {
			draw = (Draw)it_lns.next();
			if (draw.isSelected()) {
				return true;
			}
		}
		
		ListIterator it_qds = this.quadsDrawList.listIterator();
		while(it_qds.hasNext()) {
			draw = (Draw)it_qds.next();
			if (draw.isSelected()) {
				return true;
			}
		}
		
		ListIterator it_cbs = this.cubicsDrawList.listIterator();
		while(it_cbs.hasNext()) {
			draw = (Draw)it_cbs.next();
			if (draw.isSelected()) {
				return true;
			}
		}	
		
		ListIterator it_cir = this.circleDrawList.listIterator();
		while(it_cir.hasNext()) {
			draw = (Draw)it_cir.next();
			if (draw.isSelected()) {
				return true;
			}
		}
		
		ListIterator it_arc = this.arcDrawList.listIterator();
		while(it_arc.hasNext()) {
			draw = (Draw)it_arc.next();
			if (draw.isSelected()) {
				return true;
			}
		}
		
		
		ListIterator it_fcs = facesDrawList.listIterator();
		while(it_fcs.hasNext()) {
			draw = (Draw)it_fcs.next();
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

        if (state.getVertexViewState().isSelectable())
        {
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
        }// selection vertex 
        
        
//        ListIterator ctr = ctrlptDrawList.listIterator();
//        while(ctr.hasNext()) 
//        {
//            draw = (Draw)ctr.next();
//            if (draw.contains(p))
//            { 
//                if (draw.isSelected())
//                {
//                    draw.setSelected(false);
//                    index = selections.indexOf(draw.getRepresents());
//                    selections.remove(index);
//                    return;
//                }
//                else
//                {
//                    draw.setSelected(true);
//                    selections.add(draw.getRepresents());
//                    return;
//                }
//            }
//        }       
        
        
        if (state.getEdgeViewState().isSelectable())
        {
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
		
        	ListIterator qds = quadsDrawList.listIterator();
        	while(qds.hasNext())
        	{
        		draw = (Draw)qds.next();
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
        	
        	
        	ListIterator cbs = cubicsDrawList.listIterator();
        	while(cbs.hasNext())
        	{
        		draw = (Draw)cbs.next();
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
        	
        	
        	
        	ListIterator cir = circleDrawList.listIterator();
        	while(cir.hasNext())
        	{
        		draw = (Draw)cir.next();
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
        	
        	
        	ListIterator arc = arcDrawList.listIterator();
        	while(arc.hasNext())
        	{
        		draw = (Draw)arc.next();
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
        }// selection edges
		
        
        
        if (state.getFaceViewState().isSelectable())
        {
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
        }// selection faces
        
    	HoleGPDraw drawHole;
    	ListIterator hls = holesDrawList.listIterator();
    	while(hls.hasNext())
    	{
    		drawHole = (HoleGPDraw)hls.next();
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
    	ListIterator it_pts = pointsDrawList.listIterator();
		while(it_pts.hasNext())
		{
			draw = (Draw)it_pts.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		} 
		
		
//    	ListIterator it_ctr = ctrlptDrawList.listIterator();
//		while(it_ctr.hasNext())
//		{
//			draw = (Draw)it_ctr.next();
//			draw.setSelected(true);
//			selections.add(draw.getRepresents());
//		}
		
		
		ListIterator it_lns = linesDrawList.listIterator();
		while(it_lns.hasNext())
		{
			draw = (Draw)it_lns.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
		
		ListIterator it_qds = quadsDrawList.listIterator();
		while(it_qds.hasNext())
		{
			draw = (Draw)it_qds.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
		
		ListIterator it_cbs = cubicsDrawList.listIterator();
		while(it_cbs.hasNext())
		{
			draw = (Draw)it_cbs.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
		ListIterator it_cir = circleDrawList.listIterator();
		while(it_cir.hasNext())
		{
			draw = (Draw)it_cir.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
		ListIterator it_arc = arcDrawList.listIterator();
		while(it_arc.hasNext())
		{
			draw = (Draw)it_arc.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}		
		
		
		ListIterator it_fcs = facesDrawList.listIterator();
		while(it_fcs.hasNext())
		{
			draw = (Draw)it_fcs.next();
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
		
		ListIterator it_qds = quadsDrawList.listIterator();
		while(it_qds.hasNext())
		{
			draw = (Draw)it_qds.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
		
		ListIterator it_cbs = cubicsDrawList.listIterator();
		while(it_cbs.hasNext())
		{
			draw = (Draw)it_cbs.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
		ListIterator it_cir = circleDrawList.listIterator();
		while(it_cir.hasNext())
		{
			draw = (Draw)it_cir.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
		ListIterator it_arc = arcDrawList.listIterator();
		while(it_arc.hasNext())
		{
			draw = (Draw)it_arc.next();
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
		
		
//    	ListIterator ctr = ctrlptDrawList.listIterator();
//		while(ctr.hasNext())
//		{
//			draw = (Draw)ctr.next();
//			draw.setSelected(false);
//		}
		
		
		ListIterator lns = linesDrawList.listIterator();
		while(lns.hasNext()) {
			draw = (Draw)lns.next();
			draw.setSelected(false);
		}
		
		
		ListIterator qds = quadsDrawList.listIterator();
		while(qds.hasNext()) {
			draw = (Draw)qds.next();
			draw.setSelected(false);
		}
		
		
		ListIterator cbs = cubicsDrawList.listIterator();
		while(cbs.hasNext()) {
			draw = (Draw)cbs.next();
			draw.setSelected(false);
		}
		
		
		ListIterator cir = circleDrawList.listIterator();
		while(cir.hasNext()) {
			draw = (Draw)cir.next();
			draw.setSelected(false);
		}
		
		
		ListIterator it_arc = arcDrawList.listIterator();
		while(it_arc.hasNext())
		{
			draw = (Draw)it_arc.next();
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
    public AreaGPDraw getAreaDraw(Face face)
    {
    	AreaGPDraw drawObj;
    	ListIterator fcs = this.facesDrawList.listIterator();
    	while(fcs.hasNext())
    	{
    		drawObj = (AreaGPDraw)fcs.next();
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
    
    /** Return the quadsDrawList. */
    public ArrayList<Draw> getQuadsDrawList()
    {
    	return this.quadsDrawList;
    } 
    
//  ****************************************************************************
    
    /** Return the cubicsDrawList. */
    public ArrayList<Draw> getCubicsDrawList()
    {
    	return this.cubicsDrawList;
    }
    
//  ****************************************************************************
    
    /** Return the circleDrawList. */
    public ArrayList<Draw> getCircleDrawList()
    {
    	return this.circleDrawList;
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

//	****************************************************************************
	
	/**
	 * @return the lastCtrlPoint
	 */
	public IPoint3d getLastPoint3d() {
		return lastPoint3d;
	}

//  ****************************************************************************
}// end of this class
