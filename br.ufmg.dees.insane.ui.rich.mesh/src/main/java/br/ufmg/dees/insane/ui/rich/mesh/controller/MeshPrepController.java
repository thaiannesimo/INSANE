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
package br.ufmg.dees.insane.ui.rich.mesh.controller;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.GeometricTransformation;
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
import br.ufmg.dees.insane.draw.NodalLoadDraw;
import br.ufmg.dees.insane.draw.QuadCurveDraw;
import br.ufmg.dees.insane.draw.RestraintsDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerKEV;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerKF;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerKVFS;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.mesh.view.MeshView;
import br.ufmg.dees.insane.ui.rich.mesh.view.MeshViewState;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/**
 * The mesh controller for the model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since february 2007
 * @version 13/09/2007
 */

public class MeshPrepController implements Controller {
    private IView view;
    private MeshPrepModel meshModel;
    private ArrayList<Composable> composers;
    private ArrayList<Draw> ctrlptDrawList;
    private ArrayList<Draw> pointsDrawList;
    private ArrayList<Draw> linesDrawList;
    private ArrayList<Draw> facesDrawList;
    private ArrayList<Draw> holesDrawList;
    private ArrayList<Draw> quadsDrawList;
    private ArrayList<Draw> cubicsDrawList;
    private ArrayList<Draw> circleDrawList;
    private ArrayList<Draw> arcDrawList;
    private ArrayList<Draw> curveDrawList;
    private ArrayList<Draw> elemDrawList;
    private ArrayList<Draw> nodeDrawList;
    private ArrayList<Draw> restraintsDrawList;
    private ArrayList<Draw> nodalLoadsDrawList;
    private ArrayList<Object> selections;
    private MeshViewState state;
    private GeometricTransformation geoTransform;
	private Vertex barycenter; 
	

   
//  ****************************************************************************
    
    /** The default constructor. */
    public MeshPrepController(IView vs) 
    {
        this.view = vs;
        this.composers = new ArrayList<Composable>();
        this.ctrlptDrawList = new ArrayList<Draw>();
        this.pointsDrawList  = new ArrayList<Draw>();
        this.linesDrawList = new ArrayList<Draw>();
        this.facesDrawList = new ArrayList<Draw>();
        this.holesDrawList = new ArrayList<Draw>();
        this.quadsDrawList = new ArrayList<Draw>();
        this.cubicsDrawList = new ArrayList<Draw>();
        this.circleDrawList = new ArrayList<Draw>();
        this.arcDrawList = new ArrayList<Draw>();
        this.curveDrawList = new ArrayList<Draw>();
        this.elemDrawList = new ArrayList<Draw>();
        this.nodeDrawList = new ArrayList<Draw>();
        this.restraintsDrawList = new ArrayList<Draw>();
        this.selections  = new ArrayList<Object>();
        this.barycenter = new Vertex("", new IPoint3d(0,0,0));
        this.state = (MeshViewState)this.view.getViewState();
        this.geoTransform = this.state.getGeoTransform();
    }
    
//  ****************************************************************************
    
    /** Draw objects. */
    public void draw(Graphics2D g) 
    {
    	//----------------------------------------------------------------------
    	// Draw the Axis
    	Draw drawObj;
    	g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
   	 	drawObj = new AxisDrawPerspective();
   	 	drawObj.setAngle(0);
   	 	((AxisDrawPerspective)drawObj).setLabel1("X");
   	 	((AxisDrawPerspective)drawObj).setLabel2("Y");
   	 	((AxisDrawPerspective)drawObj).setLabel3("Z");
   	 	drawObj.setLocation(new Point(25,((MeshView)this.view).getDrawingArea().getHeight()-25));
	 	drawObj.draw(g);
	 	
	 	//----------------------------------------------------------------------
    	// Draw the model elements.
	 	if (this.meshModel.getFemModel() != null)
	 		{ drawFemModel(g); }
	 	else 
	 		{ drawMeshModel(g); }
    	
    	//----------------------------------------------------------------------
    	// Draw the Axis3D at barycenter
        if (state.getAxisVisible())
        {
    		double x, y, z;
        	double inc = state.getAxisMarkSize();
        	
        	if (state.getAxisAtBaricenter())
        	{
        		x = this.barycenter.getCoords().x;
        		y = this.barycenter.getCoords().y;
        		z = this.barycenter.getCoords().z;
        	}
        	else
        	{
        		x = state.getAxisXPosition();
        		y = state.getAxisYPosition();
        		z = state.getAxisZPosition();
        	}

        	IPoint3d p1, p2, p3, cen;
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
    }

//  ****************************************************************************
    
    /** Draw objects to MeshModel. */
    private void drawMeshModel(Graphics2D g) 
    {
    	Draw drawLbl;
        StringDraw label;
        Object obj;
        IPoint3d p3d;
        
    	DrawingArea da = this.view.getDrawingArea();
    	da.setBackground(this.view.getViewState().bgcolor);
    	da.setGridColor(this.view.getViewState().gridColor);


	 	//----------------------------------------------------------------------
		//Drawing the faces
    	g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	 	Face face;
	 	AreaGPDraw areaDraw;
        ListIterator<Draw> fcs = facesDrawList.listIterator();
        while(fcs.hasNext())
        {
        	areaDraw = (AreaGPDraw)fcs.next();
            obj = areaDraw.getRepresents();
            face = (Face)obj;
            areaDraw.setFaceColor(state.getEdgeViewState().getLineColor());
            areaDraw.setFillColor(state.getFaceViewState().getFillColor());
            areaDraw.setLineWidth(0.0f);

			if(state.getFaceViewState().getFillType() == 0)
			{
				areaDraw.setFillType((byte)1);
				areaDraw.setLineWidth(state.getEdgeViewState().getLineWindth());
				areaDraw.setFaceColor(state.getFaceViewState().getLabelColor());
			}
			if(state.getFaceViewState().getFillType() == 1)
			{
				areaDraw.setFillType((byte)2);
				areaDraw.setIntensity(state.getFaceViewState().getIntensity());
			}
			if(state.getFaceViewState().getFillType() == 2)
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
				drawLbl = label;
				drawLbl.draw(g);
			}
		}
        
	 	//----------------------------------------------------------------------
		//Drawing the holes
    	g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        HoleGPDraw drawHole;
        ListIterator<Draw> hls = holesDrawList.listIterator();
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
        ListIterator<Draw> lns = linesDrawList.listIterator();
        while(lns.hasNext())
        {
        	drawLine = (LineDraw)lns.next();
            obj = drawLine.getRepresents();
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
            	drawLbl = label;
            	drawLbl.draw(g);
            }
        }
                
	 	//----------------------------------------------------------------------
	 	//Draw the QuadCurves
    	g.setStroke(new BasicStroke(0.90f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	 	QuadCurveDraw drawQuad;
        ListIterator<Draw> qds = quadsDrawList.listIterator();
        while(qds.hasNext())
        {
        	drawQuad = (QuadCurveDraw)qds.next();
            obj = drawQuad.getRepresents();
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
            	drawLbl = label;
            	drawLbl.draw(g);
            }
        } 
        
        
	 	//----------------------------------------------------------------------
	 	//Draw the CubicCurves
    	g.setStroke(new BasicStroke(0.90f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	 	CubicCurveDraw drawCubic;
        ListIterator<Draw> cbs = cubicsDrawList.listIterator();
        while(cbs.hasNext())
        {
        	drawCubic = (CubicCurveDraw)cbs.next();
            obj = drawCubic.getRepresents();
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
            	drawLbl = label;
            	drawLbl.draw(g);
            }
        }
                   
        
	 	//----------------------------------------------------------------------
	 	//Draw the Circles
    	g.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	 	CircleDraw drawCircle;
        ListIterator<Draw> cir = circleDrawList.listIterator();
        while(cir.hasNext())
        {
        	drawCircle = (CircleDraw)cir.next();
            obj = drawCircle.getRepresents();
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
            	drawLbl = label;
            	drawLbl.draw(g);
            }
        }   
        
	 	//----------------------------------------------------------------------
	 	//Draw the Arcs
    	g.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	 	ArcDraw drawArc;
        ListIterator<Draw> arc = arcDrawList.listIterator();
        while(arc.hasNext())
        {
        	drawArc = (ArcDraw)arc.next();
            obj = drawArc.getRepresents();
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
            	drawLbl = label;
            	drawLbl.draw(g);
            }
        }         
        
        
	 	//----------------------------------------------------------------------
	 	// Draw the Points
    	g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		NumberFormat nf; 
		nf = NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(2);
		nf.setMinimumFractionDigits(2);
		
        MarkDraw markVertex = null;
        Vertex vert; 
        ListIterator<Draw> pts = pointsDrawList.listIterator();
        while(pts.hasNext())
        {
        	markVertex = (MarkDraw)pts.next();
            obj = markVertex.getRepresents();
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
            	drawLbl = label;
            	drawLbl.draw(g);
            }
        }
        
        // Draw the control points
        if (this.state.getVertexViewState().isCtrlPttOn())
        {
        	g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        	ListIterator<Draw> ctr = ctrlptDrawList.listIterator();
        	while(ctr.hasNext())
        	{
        		MarkDraw markCtrl = (MarkDraw)ctr.next();
        		g.setColor(this.state.getVertexViewState().getCtrlColor());
        		markCtrl.draw(g);
        	}
        }
        
  	  	if (!this.getMeshModel().getTempCurveList().isEmpty()); 
        { this.drawOldCurves(g); }

    } // end Draw
    
//  ****************************************************************************
    
    /** Draw the olf curves. */
    private void drawOldCurves(Graphics2D g) 
    {
        g.setColor(Color.LIGHT_GRAY);
    	g.setStroke(new BasicStroke(0.60f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
	 	//Draw the QuadCurves
        ListIterator<Draw> itr = curveDrawList.listIterator();
        while(itr.hasNext())
        {
        	Draw curveDraw = itr.next();
        	
        	if (curveDraw instanceof QuadCurveDraw)
        		{ ((QuadCurveDraw)curveDraw).draw(g); }
        	else if (curveDraw instanceof CubicCurveDraw)
        		{ ((CubicCurveDraw)curveDraw).draw(g); }
        	else if (curveDraw instanceof CircleDraw)
    			{ ((CircleDraw)curveDraw).draw(g); }
        	else if (curveDraw instanceof ArcDraw)
    			{ ((ArcDraw)curveDraw).draw(g); }
        } 
    }
    
//  ****************************************************************************
    
    /** Draw objects to FemModel. */
    private void drawFemModel(Graphics2D g) 
    {
    	Draw drawLbl;
        StringDraw label;
        Object obj;
        IPoint3d p3d;
        
	 	//----------------------------------------------------------------------
	 	//Draw the Frame Elements
    	g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	 	Element elem;
        LineDraw drawLine;
        ListIterator<Draw> lns = linesDrawList.listIterator();
        while(lns.hasNext())
        {
        	drawLine = (LineDraw)lns.next();
            obj = drawLine.getRepresents();
            elem = (Element)obj;
            g.setColor(this.state.getEdgeViewState().getLineColor());
            drawLine.draw(g);
            if (this.state.getEdgeViewState().isLabelOn())
            {
            	g.setColor(this.state.getEdgeViewState().getLabelColor());
            	label = new StringDraw();
            	label.setString(elem.getLabel());
            	label.setFontSize(state.getEdgeViewState().getTextSize());
            	Point pv1 = InquiryView.getPointTransformed(this.view,elem.getNode(0).getPoint());
            	Point pv2 = InquiryView.getPointTransformed(this.view,elem.getNode(1).getPoint());
            	Point pc = new Point( ((pv2.x + pv1.x)/ 2), ((pv2.y + pv1.y)/ 2) );
            	label.setCentre(pc);
            	label.setLocation(new Point(pc.x+10, pc.y-5));
            	drawLbl = label;
            	drawLbl.draw(g);
            }
        }

	 	//----------------------------------------------------------------------
	 	// Draw the Nodes
    	g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		NumberFormat nf; 
		nf = NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(2);
		nf.setMinimumFractionDigits(2);
		
        MarkDraw markVertex = null;
        Node no; 
        ListIterator<Draw> pts = pointsDrawList.listIterator();
        while(pts.hasNext())
        {
        	markVertex = (MarkDraw)pts.next();
            obj = markVertex.getRepresents();
            no = (Node)obj;
            g.setColor(this.state.getVertexViewState().getMarkColor());
            markVertex.draw(g);
            if (this.state.getVertexViewState().isLabelOn())
            {
            	g.setColor(this.state.getVertexViewState().getLabelColor());
            	label = new StringDraw();
            	if (this.state.getVertexViewState().isCoordsOn())
            	{
            		p3d = no.getPoint();
            		label.setString(no.getLabel() + " (" + nf.format(p3d.x) 
            				+ "," + nf.format(p3d.y)  + "," + nf.format(p3d.z) + ")");
            	}
            	else
            	{
            		label.setString(no.getLabel());
            	}
            	label.setFontSize(state.getVertexViewState().getTextSize());
            	label.setCentre(markVertex.getLocation());
            	label.setLocation(new Point(markVertex.getLocation().x+7, markVertex.getLocation().y-7));
            	drawLbl = label;
            	drawLbl.draw(g);
            }
        }
        
	 	//----------------------------------------------------------------------
	 	// Draw the Restraints
        Draw restraintsDraw;
		g.setColor(Color.GREEN);
		g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		ListIterator<Draw> rts = restraintsDrawList.listIterator();
		while(rts.hasNext()) 
		{
			restraintsDraw = rts.next();
			restraintsDraw.draw(g);
		}
		
		
	 	//----------------------------------------------------------------------
	 	// Draw the Nodal Loads
        Draw draw;
        g.setColor(Color.BLUE);
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        ListIterator<Draw> sts = nodalLoadsDrawList.listIterator();
        while(sts.hasNext()){
            draw = (Draw)sts.next();
            draw.setScale(1);
            draw.draw(g);
        }
    }    

//  ****************************************************************************
    
    /** Adds objects in the half-edge model and in a list of drawings */
    public void add(Object obj) {}
 
    
//  ****************************************************************************
    
    /** Makes drawing objects to model. */
    public void compose()
    {
    	this.removeAll();
    	
	 	if (this.meshModel.getFemModel() != null)
 			{ composeFemModel(); }
	 	else 
 			{ composeMeshModel(); }

        barycenter = new Vertex();
        barycenter = this.computeBarycenter();
        IPoint3d p3d = barycenter.getCoords();
        this.barycenter.setCoords(InquiryView.getPoint3dTransformed(view, p3d));  
    }
    
    
//  ****************************************************************************
    
    /** Makes drawing objects to the MeshModel. */
    private void composeMeshModel()
    {
      PlanarSubdivision plnSub = meshModel.getDataStructure().getPlanarSubdivision();
      Vertex vert;
      
      //------------------------------------------------------------------------
      // Vertices
      pointsDrawList = new ArrayList<Draw>(); 
      ListIterator<Vertex> itr_vert = plnSub.getVertexList().listIterator();
      while (itr_vert.hasNext())
      {
    	  vert = itr_vert.next();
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
	  
	  ListIterator<Edge> itr_edge = plnSub.getEdgeList().listIterator();
	  while (itr_edge.hasNext())
	  {
		  edge = itr_edge.next();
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
				  
	              int size =  this.state.getVertexViewState().getMarkSize();
	              byte type = this.state.getVertexViewState().getCtrlType();
	   	          ctrlptDrawList.add(new MarkDraw (p0,"",size,(byte)1,type,circleCurve.getCenter()));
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
				  
	              int size =  this.state.getVertexViewState().getMarkSize();
	              byte type = this.state.getVertexViewState().getCtrlType();
	   	          ctrlptDrawList.add(new MarkDraw (pc,"",size,(byte)1,type,arcCurve.getCenter()));	
			  }
			  else
			  {
				  linesDrawList.add(new LineDraw(p1, p2, edge));  
			  }  
		  }
	  }
	  
	  //------------------------------------------------------------------------
	  if (!this.getMeshModel().getTempCurveList().isEmpty()); 
	  	{ this.composeOldCurves(); }
	  
	  	
      //------------------------------------------------------------------------
	  // Faces 
      facesDrawList = new ArrayList<Draw>();
      holesDrawList = new ArrayList<Draw>();
      
      Face face;
      ListIterator<Face> itr_face = plnSub.getFaceList().listIterator();
      while (itr_face.hasNext())
      {
    	  face = itr_face.next();
    	  
    	  if(!this.state.getFaceViewState().getInvisibleList().contains(face))
		  {
			  ArrayList<GeneralPath> facePaths = new ArrayList<GeneralPath>();
			  facePaths = FaceTools.getFacePaths((MeshView)view, face);

			  ArrayList<Polygon> facePolygons = new ArrayList<Polygon>();
			  facePolygons = FaceTools.getFacePolygons((MeshView)view, face);

			  facesDrawList.add(new AreaGPDraw(facePolygons, facePaths, face));

			  for (int i=1; i<facePaths.size(); i++)
			  {
				  HoleGPDraw hole = new HoleGPDraw(face, facePaths.get(i), i);
				  holesDrawList.add(hole);
			  }  
		  }
      }
    }
    
//  ****************************************************************************
    
    /** Composes only the original curves that were in the edges before
     * the divided command. */
    private void composeOldCurves()
    {
//        quadsDrawList   = new ArrayList<Draw>();
//        cubicsDrawList  = new ArrayList<Draw>();
//        circleDrawList  = new ArrayList<Draw>();
//        arcDrawList     = new ArrayList<Draw>();
        curveDrawList = new ArrayList<Draw>();
        Curve shapeCurve;
  	  
  	  ListIterator<Curve> itr = this.getMeshModel().getTempCurveList().listIterator();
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
    
    /** Makes drawing objects to the FemModel. */
    private void composeFemModel()
    { 
		// Nodes
    	 this. composeFemNodes();

        // Frame elements
        this.composeFemFrameElem();
        
        // Restraints
        this.composeFemRestraints();
        
        // Nodal Loads
        this.composeFemNodalLoads();
    }

//  ****************************************************************************
    
    /** Sets the MeshModel and calculates its barycenter. */
    public void setMeshModel(PrepModel mdl)
    {
    	this.meshModel = (MeshPrepModel)mdl;
		barycenter = new Vertex();
    	barycenter = this.computeBarycenter();
    }
 
//  ****************************************************************************
    
    /** Returns the MeshModel. */
    public MeshPrepModel getMeshModel()
    {
        return this.meshModel;	
    }

//  ****************************************************************************
    
    /** Renumerate all faces, edges and vertex of the Planar Subdivision. */
    public void renumElements()
    {
    	HalfEdgeDataStructure mdlDataStructure = (HalfEdgeDataStructure)meshModel.getDataStructure();
    	int cont;
    	
    	
    	// Renumerate Vertex
    	Vertex v;
    	cont = 1;
    	ListIterator<Vertex> itrV = mdlDataStructure.getPlanarSubdivision().getVertexList().listIterator();
    	while (itrV.hasNext())
    	{
    		v = itrV.next();
    		v.setId("" + cont);
    		cont++;
    	}
    		
    	
    	// Renumerate Edges
    	Edge edge;
    	cont = 1;
    	ListIterator<Edge> itrE = mdlDataStructure.getPlanarSubdivision().getEdgeList().listIterator();
    	while (itrE.hasNext())
    	{
    		edge = itrE.next();
    		edge.setId("" + cont);
			edge.getLeftHalfEdge().setId("he" + cont + "L");
			edge.getRightHalfEdge().setId("he" + cont + "R");
    		cont++;
    	}
    	
    	// Renumerate Faces
    	Face face;
    	cont = 1;
    	ListIterator<Face> itrF = mdlDataStructure.getPlanarSubdivision().getFaceList().listIterator();
    	while (itrF.hasNext())
    	{
    		face = itrF.next();
    		face.setIndex("F" + cont);
    		cont++;
    	}    	
    }    
    
//  ****************************************************************************
    
    /** Renumerate all faces, edges and vertex of the Planar Subdivision. */
    public void renumerate(Object obj)
    {
    	HalfEdgeDataStructure mdlDataStructure = meshModel.getDataStructure();
    	int cont;
    	
    	
    	// Renumerate Vertex
    	if (obj instanceof Vertex)
    	{
    		Vertex v;
    		cont = 1;
    		ListIterator<Vertex> itrV = mdlDataStructure.getPlanarSubdivision().getVertexList().listIterator();
    		while (itrV.hasNext())
    		{
    			v = itrV.next();
    			v.setId("" + cont);
    			cont++;
    		}
    	}
    		
    	
    	// Renumerate Edges
    	if (obj instanceof Edge)
    	{
    		Edge edge;
    		cont = 1;
    		ListIterator<Edge> itrE = mdlDataStructure.getPlanarSubdivision().getEdgeList().listIterator();
    		while (itrE.hasNext())
    		{
    			edge = itrE.next();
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
    		ListIterator<Face> itrF = mdlDataStructure.getPlanarSubdivision().getFaceList().listIterator();
    		while (itrF.hasNext())
    		{
    			face = itrF.next();
    			face.setIndex("F" + cont);
    			cont++;
    		}
    	}    	
    }
    
//  ****************************************************************************  
    
    /** Remove an especified object. */
    public void remove(Object obj)
    {
        HalfEdgeDataStructure mdlDataStructure = meshModel.getDataStructure();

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
    	nodeDrawList.clear();
    	restraintsDrawList.clear();
    	elemDrawList.clear();
    }    

//  ****************************************************************************
    
    /** Remove the objects that was selected. */
    public List<ArrayList<Object>> removeSelection()
    {
		return null;
    }
        

//  ****************************************************************************
    
    /** Verify if the model already contains one point 2d. */
    public boolean contains(Point2D p2d)
    { 
		return false;
    }
        
//  ****************************************************************************
    
    /** Verify if the model already contains one point 3d. */
    public boolean contains(IPoint3d p3d)
    { 	
    	IPoint3d pt;
        PlanarSubdivision plnSub = meshModel.getDataStructure().getPlanarSubdivision();
        ListIterator<Vertex> itr = plnSub.getVertexList().listIterator();
        while(itr.hasNext())
        {
            pt = (itr.next()).getCoords();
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

		ListIterator<Draw> it_pts = pointsDrawList.listIterator();
		while(it_pts.hasNext()) {
			draw = it_pts.next();
			if (draw.isSelected()) {
				return true;
			}
		}
		
		ListIterator<Draw> it_ctr = ctrlptDrawList.listIterator();
		while(it_ctr.hasNext()) {
			draw = it_ctr.next();
			if (draw.isSelected()) {
				return true;
			}
		}
		
		ListIterator<Draw> it_lns = linesDrawList.listIterator();
		while(it_lns.hasNext()) {
			draw = it_lns.next();
			if (draw.isSelected()) {
				return true;
			}
		}
		
		ListIterator<Draw> it_qds = this.quadsDrawList.listIterator();
		while(it_qds.hasNext()) {
			draw = it_qds.next();
			if (draw.isSelected()) {
				return true;
			}
		}
		
		ListIterator<Draw> it_cbs = this.cubicsDrawList.listIterator();
		while(it_cbs.hasNext()) {
			draw = it_cbs.next();
			if (draw.isSelected()) {
				return true;
			}
		}	
		
		ListIterator<Draw> it_cir = this.circleDrawList.listIterator();
		while(it_cir.hasNext()) {
			draw = it_cir.next();
			if (draw.isSelected()) {
				return true;
			}
		}
		
		ListIterator<Draw> it_arc = this.arcDrawList.listIterator();
		while(it_arc.hasNext()) {
			draw = it_arc.next();
			if (draw.isSelected()) {
				return true;
			}
		}
		
		
		ListIterator<Draw> it_fcs = facesDrawList.listIterator();
		while(it_fcs.hasNext()) {
			draw = it_fcs.next();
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
        	ListIterator<Draw> pts = pointsDrawList.listIterator();
        	while(pts.hasNext()) 
        	{
        		draw = pts.next();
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
        
        if (state.getEdgeViewState().isSelectable())
        {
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
        }// selection edges
		
        
        
        if (state.getFaceViewState().isSelectable())
        {
        	ListIterator<Draw> fcs = facesDrawList.listIterator();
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
        }// selection faces
        
    	HoleGPDraw drawHole;
    	ListIterator<Draw> hls = holesDrawList.listIterator();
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
    	ListIterator<Draw> it_pts = pointsDrawList.listIterator();
		while(it_pts.hasNext())
		{
			draw = it_pts.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		} 

		ListIterator<Draw> it_lns = linesDrawList.listIterator();
		while(it_lns.hasNext())
		{
			draw = it_lns.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
		
		ListIterator<Draw> it_qds = quadsDrawList.listIterator();
		while(it_qds.hasNext())
		{
			draw = it_qds.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
		
		ListIterator<Draw> it_cbs = cubicsDrawList.listIterator();
		while(it_cbs.hasNext())
		{
			draw = it_cbs.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
		ListIterator<Draw> it_cir = circleDrawList.listIterator();
		while(it_cir.hasNext())
		{
			draw = it_cir.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
		ListIterator<Draw> it_arc = arcDrawList.listIterator();
		while(it_arc.hasNext())
		{
			draw = it_arc.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}		
		
		
		ListIterator<Draw> it_fcs = facesDrawList.listIterator();
		while(it_fcs.hasNext())
		{
			draw = it_fcs.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
    }
    
//  ****************************************************************************
    
    /** Select only all edges. */
    public void selectAllEdges()
    {
    	Draw draw;
		ListIterator<Draw> lns = linesDrawList.listIterator();
		while(lns.hasNext())
		{
			draw = lns.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
		ListIterator<Draw> it_qds = quadsDrawList.listIterator();
		while(it_qds.hasNext())
		{
			draw = it_qds.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
		
		ListIterator<Draw> it_cbs = cubicsDrawList.listIterator();
		while(it_cbs.hasNext())
		{
			draw = it_cbs.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
		ListIterator<Draw> it_cir = circleDrawList.listIterator();
		while(it_cir.hasNext())
		{
			draw = it_cir.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}
		
		ListIterator<Draw> it_arc = arcDrawList.listIterator();
		while(it_arc.hasNext())
		{
			draw = it_arc.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}		
    } 
    
//  ****************************************************************************
    
    /** Select only all vertex. */
    public void selectAllVertex()
    {
    	Draw draw;
    	ListIterator<Draw> pts = pointsDrawList.listIterator();
		while(pts.hasNext())
		{
			draw = pts.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}  
    } 
    
//  ****************************************************************************
    
    /** Select only all faces. */
    public void selectAllFaces()
    {
    	Draw draw;
    	ListIterator<Draw> fcs = facesDrawList.listIterator();
		while(fcs.hasNext())
		{
			draw = fcs.next();
			draw.setSelected(true);
			selections.add(draw.getRepresents());
		}  
    }                
    
//  ****************************************************************************
    
    /** Remove the selection marks */
    public void unSelectAll()
    {
    	Draw draw;
    	ListIterator<Draw> pts = pointsDrawList.listIterator();
		while(pts.hasNext())
		{
			draw = pts.next();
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
		
		
		ListIterator<Draw> fcs = facesDrawList.listIterator();
		while(fcs.hasNext()) {
			draw = fcs.next();
			draw.setSelected(false);
		}
		
		ListIterator<Draw> hls = holesDrawList.listIterator();
		while(hls.hasNext()) {
			draw = hls.next();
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
    
    /** Return the represents of an draw object. */
    public Object getRepresents(Point pView)
    {
		Draw drawObj;

		// Points
		ListIterator<Draw> pts = pointsDrawList.listIterator();
		while(pts.hasNext())
		{
			drawObj = pts.next();
			if (drawObj.contains(pView))
			{
				drawObj.setSelected(true);
				return drawObj.getRepresents();
			}
		}
		
		
		// Lines
		ListIterator<Draw> lns = this.linesDrawList.listIterator();
		while(lns.hasNext())
		{
			drawObj = lns.next();
			if (drawObj.contains(pView))
			{
				drawObj.setSelected(true);
				return drawObj.getRepresents();
			}
		}
		
		// Faces
		ListIterator<Draw> fcs = this.facesDrawList.listIterator();
		while(fcs.hasNext())
		{
			drawObj = fcs.next();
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
    
    /** Return the arcDrawList. */
    public ArrayList<Draw> getArcDrawList()
    {
    	return this.arcDrawList;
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
            
            ListIterator<Draw> pts = pointsDrawList.listIterator();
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
    
	/** Sets an ArrayList of Composable.
	 * @param composers
	 */
	public void setComposers(ArrayList<Composable> composers) 
	{
		this.composers = composers;
	}   
	
//	****************************************************************************
	
	/** Adds a composer to de composers list.
	 * @param c
	 */
	public void addComposer(Composable c)
	{
		this.composers.add(c);
	}
		
//	****************************************************************************
	
	/** Return the composers list. */
	public ArrayList<Composable> getComposers() 
	{
		return composers;
	}
	
//	****************************************************************************
	
	/** Clear the composer list. */
	public void clearComposers() 
	{
		this.composers.clear();
	}	
    
//	****************************************************************************	
		
	/** Return the barycenter variable . */
	public Vertex getBarycenter() 
	{
		return barycenter;
	}
	
	/** Compute the model barycenter from the vertex list. */
	public Vertex computeBarycenter() 
	{
		PlanarSubdivision plnSub = meshModel.getDataStructure().getPlanarSubdivision();
		this.barycenter = ComputationalGeometry.barycentre((LinkedList<Vertex>)plnSub.getVertexList());
		return this.barycenter;
	}

	/** Sets the barycenter variable. */
	public void setBarycenter(Vertex barycenter) 
	{
		this.barycenter = barycenter;
	}
	
//  ****************************************************************************
	
	/** Composes the nodal Loads. */
    private void composeFemNodalLoads()
    {
        nodalLoadsDrawList = new ArrayList<Draw>();
       
        FemModel femModel = this.meshModel.getFemModel();
        
        ListIterator<Node> itr_node = femModel.getNodesList().listIterator();
		while(itr_node.hasNext())
		{
			Node node = itr_node.next();
			DoublePointValues dpv = (DoublePointValues)node.getNodeValues(Node.DUAL_VARIABLE);
			if( dpv != null)
			{
	            boolean nLFx = false;
	            boolean nLFy = false;
	            boolean nLFz = false;
	            boolean nLMx = false;
	            boolean nLMy = false;
	            boolean nLMz = false;

                if(dpv.getDoublePointValue(0) != 0.0) { nLFx = true; }
                if(dpv.getDoublePointValue(1) != 0.0) { nLFy = true; }
                if(dpv.getDoublePointValue(2) != 0.0) { nLFz = true; }
                if(dpv.getDoublePointValue(3) != 0.0) { nLMx = true; }
                if(dpv.getDoublePointValue(4) != 0.0) { nLMy = true; }
                if(dpv.getDoublePointValue(5) != 0.0) { nLMz = true; }
                
                IPoint3d p3d = node.getPoint();

                if(nLFx)
                {
                	Draw draw = new NodalLoadDraw.FX(p3d, this.view, this.geoTransform);
                	draw.setRepresents(node);
                	if(dpv.getDoublePointValue(0) > 0)
                		{ draw.setAngle(0); }
                	else
                		{ draw.setAngle(Math.PI); }
                	nodalLoadsDrawList.add(draw);
                }
                if(nLFy)
                {
                	Draw draw = new NodalLoadDraw.FY(p3d, this.view, this.geoTransform);
                	draw.setRepresents(node);
                	if(dpv.getDoublePointValue(1) > 0)
                		{ draw.setAngle(0); }
                	else
                		{ draw.setAngle(Math.PI); }
                	nodalLoadsDrawList.add(draw);
                }
                if(nLFz)
                {
                	Draw draw = new NodalLoadDraw.FZ(p3d, this.view, this.geoTransform);
                	draw.setRepresents(node);
                	if(dpv.getDoublePointValue(2) > 0)
                		{ draw.setAngle(0); }
                	else
                		{ draw.setAngle(Math.PI); }
                	nodalLoadsDrawList.add(draw);
                }
                if(nLMx)
                {
                	Draw draw = new NodalLoadDraw.MX(p3d, this.view, this.geoTransform);
                	draw.setRepresents(node);
                	if(dpv.getDoublePointValue(3) > 0)
                		{ draw.setAngle(0); }
                	else
                		{ draw.setAngle(Math.PI); }
                	nodalLoadsDrawList.add(draw);
                }
                if(nLMy)
                {
                	Draw draw = new NodalLoadDraw.MY(p3d, this.view, this.geoTransform);
                	draw.setRepresents(node);
                	if(dpv.getDoublePointValue(4) > 0)
                		{ draw.setAngle(0); }
                	else
                		{ draw.setAngle(Math.PI); }
                	nodalLoadsDrawList.add(draw);
                }
                if(nLMz)
                {
                	Draw draw = new NodalLoadDraw.MZ(p3d, this.view, this.geoTransform);
                	draw.setRepresents(node);
                	if(dpv.getDoublePointValue(5) > 0)
                		{ draw.setAngle(0); }
                	else
                		{ draw.setAngle(Math.PI); }
                	nodalLoadsDrawList.add(draw);
                }
			} // if
        }// While
    }
        
       
//  ****************************************************************************    
	
    /** Composes the nodes. */
    private void  composeFemNodes()
    { 
        pointsDrawList = new ArrayList<Draw>(); 
        
    	FemModel femModel = this.meshModel.getFemModel();
        ListIterator<Node> itr_vert = femModel.getNodesList().listIterator();
        while (itr_vert.hasNext())
        {
        	Node node = itr_vert.next();
        	if(!this.state.getNodeViewState().getInvisibleList().contains(node))
        	{
        		Point p = InquiryView.getPointTransformed(this.view,node.getPoint());
        		int size =  this.state.getNodeViewState().getMarkSize();
        		byte type = this.state.getNodeViewState().getMarkType();
        		pointsDrawList.add(new MarkDraw (p,"",size,(byte)1,type,node));
        	}
        }
    }
    
//  ****************************************************************************    
	
    /** Composes the Framed elements. */
    private void composeFemFrameElem()
    {        
    	linesDrawList = new ArrayList<Draw>();

    	FemModel femModel = this.meshModel.getFemModel();
        ListIterator<Element> itr_edge = femModel.getElementsList().listIterator();
        while (itr_edge.hasNext())
        {
        	Element elem = itr_edge.next();
        	if(!this.state.getElementViewState().getInvisibleList().contains(elem))
        	{
        		Point p1 = InquiryView.getPointTransformed(this.view,elem.getNode(0).getPoint());
        		Point p2 = InquiryView.getPointTransformed(this.view,elem.getNode(1).getPoint());
        		linesDrawList.add(new LineDraw(p1, p2, elem));  
        	}
        }  
    }
    
//  ****************************************************************************    
	
    /** Composes the nodal restraints. */
    private void composeFemRestraints()
    {
        restraintsDrawList = new ArrayList<Draw>();
        
		Draw draw;
        FemModel femModel = this.meshModel.getFemModel();
        ListIterator<Node> itr_node = femModel.getNodesList().listIterator();
		while(itr_node.hasNext())
		{
			Node node = itr_node.next();
			PointValues pv = node.getNodeValues(Node.RESTRAINTS);
			if(pv!=null)
			{
				PointValues labels = node.getNodeValues(Node.DOF_LABELS);
				
				for(int j=0;j<labels.getSize();j++)
				{
					IPoint3d p3d = node.getPoint();
					
					if(labels.getStringPointValue(j).equals("Dx") && pv.getBooleanPointValue(j))
					{
						draw = new RestraintsDraw.DX(p3d,this.view,this.geoTransform);
						draw.setRepresents(node);
						restraintsDrawList.add(draw);
					}
					if(labels.getStringPointValue(j).equals("Dy") && pv.getBooleanPointValue(j))
					{
						draw = new RestraintsDraw.DY(p3d,this.view,this.geoTransform);
						draw.setRepresents(node);
						restraintsDrawList.add(draw);
					}
					if(labels.getStringPointValue(j).equals("Dz") && pv.getBooleanPointValue(j))
					{
						draw = new RestraintsDraw.DZ(p3d,this.view,this.geoTransform);
						draw.setRepresents(node);
						restraintsDrawList.add(draw);
					}
					if(labels.getStringPointValue(j).equals("Rx") && pv.getBooleanPointValue(j))
					{
						draw = new RestraintsDraw.RX(p3d,this.view,this.geoTransform);
						draw.setRepresents(node);
						restraintsDrawList.add(draw);
					}
					if(labels.getStringPointValue(j).equals("Ry") && pv.getBooleanPointValue(j))
					{
						draw = new RestraintsDraw.RY(p3d,this.view,this.geoTransform);
						draw.setRepresents(node);
						restraintsDrawList.add(draw);
					}
					if(labels.getStringPointValue(j).equals("Rz") && pv.getBooleanPointValue(j))
					{
						draw = new RestraintsDraw.RZ(p3d,this.view,this.geoTransform);
						draw.setRepresents(node);
						restraintsDrawList.add(draw);
					}
				}
			}// if
		}// while
    }  
    
//  ****************************************************************************
}// end of this class


