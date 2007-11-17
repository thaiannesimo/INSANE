package br.ufmg.dees.insane.ui.rich.prep.controller;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.draw.ArcDraw;
import br.ufmg.dees.insane.draw.CircleDraw;
import br.ufmg.dees.insane.draw.CubicCurveDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.draw.QuadCurveDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.geometry.Arc;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.CubicCurve;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.QuadraticCurve;

/**
 * The edges composer for the geometric model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 03/10/2007
 * @version 08/10/2007
 */

//  ****************************************************************************

public class EdgesComposer implements Composable{
	
	private IView view;
	private PrepModel prepModel;
	private ArrayList<Draw> linesDrawList;
    private ArrayList<Draw> quadsDrawList;
    private ArrayList<Draw> cubicsDrawList;
    private ArrayList<Draw> circleDrawList;
    private ArrayList<Draw> arcDrawList;
    private ArrayList<Draw> ctrlptDrawList;
    private ArrayList<Draw> curveDrawList;
	private boolean isOn = true;
	private VertexVisualizable vertexViewState;
	private EdgeVisualizable edgeViewState;
	public static final String EDGES_COMPOSER = "EDGES_COMPOSER";
	
//	****************************************************************************	
	
    /** The default constructor. */
	public EdgesComposer() {}
	
//	****************************************************************************
	
	/** This constructor receives the view and the prepModel. */ 
	public EdgesComposer(IView view, PrepModel mdl)
	{
		this.view = view;
		this.prepModel = mdl;
        this.vertexViewState = ((PrepViewState)view.getViewState()).getVertexVisualizable();
        this.edgeViewState =   ((PrepViewState)view.getViewState()).getEdgeVisualizable();
	}
	
//	****************************************************************************
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#compose()
	 */
	public void compose() 
	{
        linesDrawList   = new ArrayList<Draw>();
        quadsDrawList   = new ArrayList<Draw>();
        cubicsDrawList  = new ArrayList<Draw>();
        circleDrawList  = new ArrayList<Draw>();
        arcDrawList     = new ArrayList<Draw>();
        ctrlptDrawList  = new ArrayList<Draw>();
        

        PlanarSubdivision plnSub = prepModel.getDataStructure().getPlanarSubdivision();
        ListIterator<Edge> itr_edge = plnSub.getEdgeList().listIterator();
        while (itr_edge.hasNext())
        {
        	Edge edge = itr_edge.next();
        	if(!this.edgeViewState.getInvisibleList().contains(edge))
        	{
        		Point p1 = InquiryView.getPointTransformed(this.view,edge.getVStart().getCoords());
        		Point p2 = InquiryView.getPointTransformed(this.view,edge.getVEnd().getCoords());

        		Curve shapeCurve = edge.getShapeCurve();

        		if (shapeCurve instanceof QuadraticCurve) 
        		{ 
        			QuadraticCurve quadCurve = (QuadraticCurve)shapeCurve;
        			Point pCrtl1 = InquiryView.getPointTransformed(this.view,quadCurve.getControlPoint());
        			quadsDrawList.add(new QuadCurveDraw(p1, pCrtl1, p2, edge));

        			int size =  this.vertexViewState.getMarkSize();
        			byte type = this.vertexViewState.getCtrlPtsType();
        			ctrlptDrawList.add(new MarkDraw (pCrtl1,"",size,(byte)1,type,quadCurve.getControlPoint()));

        		}
        		else if (shapeCurve instanceof CubicCurve)
        		{
        			CubicCurve cubicCurve = (CubicCurve)shapeCurve;
        			Point pCrtl1 = InquiryView.getPointTransformed(this.view,cubicCurve.getControlPoint1());
        			Point pCrtl2 = InquiryView.getPointTransformed(this.view,cubicCurve.getControlPoint2());
        			cubicsDrawList.add(new CubicCurveDraw(p1, pCrtl1, pCrtl2, p2, edge));

        			int size =  this.vertexViewState.getMarkSize();
        			byte type = this.vertexViewState.getCtrlPtsType();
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

        			int size =  this.vertexViewState.getMarkSize();
        			byte type = this.vertexViewState.getCtrlPtsType();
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

        			int size =  this.vertexViewState.getMarkSize();
        			byte type = this.vertexViewState.getCtrlPtsType();
        			ctrlptDrawList.add(new MarkDraw (pc,"",size,(byte)1,type,arcCurve.getCenter()));			  }
        		else
        		{
        			LineDraw lnDraw = new LineDraw(edge.getVStart().getCoords(),edge.getVEnd().getCoords(),this.view,edge);
        			lnDraw.setColor(this.edgeViewState.getColor());
        			lnDraw.setWidth(1f);
        			linesDrawList.add(lnDraw);
        		}  
        	}
        }

  	   if (!prepModel.getTempCurveList().isEmpty()); { this.composeOldCurves(); }
	}
	
//  ****************************************************************************
	
	   /** Composes only the original curves that were in the edges before
     * the divided command. */
    private void composeOldCurves()
    {
    	curveDrawList = new ArrayList<Draw>();
        Curve shapeCurve;
  	  
        ListIterator<Curve> itr = prepModel.getTempCurveList().listIterator();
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
	
//	****************************************************************************

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#draw(java.awt.Graphics2D)
	 */
	public void draw(Graphics2D g) 
	{
        Draw drawLbl;
        StringDraw label;
        Edge edge;
		
        //Draw the Lines
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        ListIterator<Draw> lns = linesDrawList.listIterator();
        while(lns.hasNext())
        {
        	LineDraw drawLine = (LineDraw)lns.next();
        	edge = (Edge)drawLine.getRepresents();

            drawLine.setLabelOn(false);
            drawLine.setColor(this.edgeViewState.getColor());
            drawLine.setWidth(this.edgeViewState.getWidth());
            drawLine.draw(g);
            
            if (this.edgeViewState.isLabelOn())
            {
                g.setColor(this.edgeViewState.getLabelColor());
                label = new StringDraw();
                label.setString(edge.getId());
                label.setFontSize(edgeViewState.getLabelSize());
                Point pv1 = InquiryView.getPointTransformed(this.view,edge.getVStart().getCoords());
                Point pv2 = InquiryView.getPointTransformed(this.view,edge.getVEnd().getCoords());
                Point pc = new Point( ((pv2.x + pv1.x)/ 2), ((pv2.y + pv1.y)/ 2) );
                label.setCentre(pc);
                label.setLocation(new Point(pc.x+10, pc.y-5));
                drawLbl = label;
                drawLbl.draw(g);
            }
        }

        
        // Draw the curves
        if ( ! this.quadsDrawList.isEmpty())  {this.drawQuadraticCurves(g); }
        if ( ! this.cubicsDrawList.isEmpty()) {this.drawCubicCurves(g); }
        if ( ! this.circleDrawList.isEmpty()) {this.drawCircleCurves(g); }
        if ( ! this.arcDrawList.isEmpty())    {this.drawArcCurves(g); }
        
        
        // Draw control points
        if ( ! this.ctrlptDrawList.isEmpty()) {this.drawControlPoint(g); }
        
        
        // Draw the curves that was divided.
  	  	if (!this.prepModel.getTempCurveList().isEmpty()); { this.drawOldCurves(g); }
	}
	
//	****************************************************************************
	
	/** Draws the edges with quadratic curves. */
	private void drawQuadraticCurves(Graphics2D g)
	{
        Draw drawLbl;
        StringDraw label;
        Edge edge;

        QuadCurveDraw drawQuad;
        ListIterator<Draw> qds = quadsDrawList.listIterator();
        while(qds.hasNext())
        {
            drawQuad = (QuadCurveDraw)qds.next();
            edge = (Edge)drawQuad.getRepresents();
            
            drawQuad.setLabelOn(false);
            drawQuad.setColor(this.edgeViewState.getColor());
            drawQuad.setWidth(this.edgeViewState.getWidth());
            drawQuad.draw(g);
            
            if (this.edgeViewState.isLabelOn())
            {
                g.setColor(this.edgeViewState.getLabelColor());
                label = new StringDraw();
                label.setString(edge.getId());
                label.setFontSize(edgeViewState.getLabelSize());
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
	}
	
//	****************************************************************************
	
	/** Draws the edges with cubic curves. */
	private void drawCubicCurves(Graphics2D g)
	{
        Draw drawLbl;
        StringDraw label;
        Edge edge;

        CubicCurveDraw drawCubic;
        ListIterator<Draw> cbs = cubicsDrawList.listIterator();
        while(cbs.hasNext())
        {
            drawCubic = (CubicCurveDraw)cbs.next();
            edge = (Edge)drawCubic.getRepresents();
            
            drawCubic.setLabelOn(false);
            drawCubic.setColor(this.edgeViewState.getColor());
            drawCubic.setWidth(this.edgeViewState.getWidth());
            drawCubic.draw(g);
            
            if (this.edgeViewState.isLabelOn())
            {
                g.setColor(this.edgeViewState.getLabelColor());
                label = new StringDraw();
                label.setString(edge.getId());
                label.setFontSize(edgeViewState.getLabelSize());
                Point pctrl1 = InquiryView.getPointTransformed(this.view,((CubicCurve)edge.getShapeCurve()).getControlPoint1());
                Point pctrl2 = InquiryView.getPointTransformed(this.view,((CubicCurve)edge.getShapeCurve()).getControlPoint2());
                Point pc = new Point( ((pctrl2.x + pctrl1.x)/ 2), ((pctrl2.y + pctrl1.y)/ 2) );
                label.setCentre(pc);
                label.setLocation(new Point(pc.x+10, pc.y-5));
                drawLbl = label;
                drawLbl.draw(g);
            }
        }
	}
	
//	****************************************************************************
	
	/** Draws the edges with circles. */
	private void drawCircleCurves(Graphics2D g)
	{
        Draw drawLbl;
        StringDraw label;
        Edge edge;

        CircleDraw drawCircle;
        ListIterator<Draw> cir = circleDrawList.listIterator();
        while(cir.hasNext())
        {
            drawCircle = (CircleDraw)cir.next();
            edge = (Edge)drawCircle.getRepresents();
            
            drawCircle.setLabelOn(false);
            drawCircle.setColor(this.edgeViewState.getColor());
            drawCircle.setWidth(this.edgeViewState.getWidth());
            drawCircle.draw(g);

            if (this.edgeViewState.isLabelOn())
            {
                g.setColor(this.edgeViewState.getLabelColor());
                label = new StringDraw();
                label.setString(edge.getId());
                label.setFontSize(edgeViewState.getLabelSize());
                Point pc = InquiryView.getPointTransformed(this.view,((Circle)edge.getShapeCurve()).getCenter());
                label.setCentre(pc);
                label.setLocation(new Point(pc.x+10, pc.y-5));
                drawLbl = label;
                drawLbl.draw(g);
            }
        }   
	}	
	
	
//	****************************************************************************
	
	/** Draws the edges with arcs. */
	private void drawArcCurves(Graphics2D g)
	{
        Draw drawLbl;
        StringDraw label;
        Edge edge;

        ArcDraw drawArc;
        ListIterator<Draw> arc = arcDrawList.listIterator();
        while(arc.hasNext())
        {
            drawArc = (ArcDraw)arc.next();
            edge = (Edge)drawArc.getRepresents();
           
            drawArc.setLabelOn(false);
            drawArc.setColor(this.edgeViewState.getColor());
            drawArc.setWidth(this.edgeViewState.getWidth());
            drawArc.draw(g);
            
            if (this.edgeViewState.isLabelOn())
            {
                g.setColor(this.edgeViewState.getLabelColor());
                label = new StringDraw();
                label.setString(edge.getId());
                label.setFontSize(edgeViewState.getLabelSize());
                Point pc = InquiryView.getPointTransformed(this.view,((Arc)edge.getShapeCurve()).getCenter());
                label.setCentre(pc);
                label.setLocation(new Point(pc.x+10, pc.y-5));
                drawLbl = label;
                drawLbl.draw(g);
            }
        }        
	}
	
//	****************************************************************************
	
	/** Draws the control points of curves. */
	private void drawControlPoint(Graphics2D g)
	{
        if (this.vertexViewState.isCtrlPtsOn())
        {
            g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            ListIterator<Draw> ctr = ctrlptDrawList.listIterator();
            while(ctr.hasNext())
            {
                MarkDraw markCtrl = (MarkDraw)ctr.next();
                markCtrl.setMarkColor(vertexViewState.getCtrlPointsColor());
                markCtrl.draw(g);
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
            
            ListIterator<Draw> oldCv = curveDrawList.listIterator();
            while(oldCv.hasNext())
            {
                draw = oldCv.next();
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
        
        ListIterator<Draw> it_cv = curveDrawList.listIterator();
        while(it_cv.hasNext())
        {
            draw = it_cv.next();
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
	    
	    ListIterator<Draw> it_cv = curveDrawList.listIterator();
	    while(it_cv.hasNext())
	    {
	    	draw = it_cv.next();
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
		return EdgesComposer.EDGES_COMPOSER;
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
	 * @return the linesDrawList
	 */
	public ArrayList<Draw> getLinesDrawList() {
		return linesDrawList;
	}

	/**
	 * @return the quadsDrawList
	 */
	public ArrayList<Draw> getQuadsDrawList() {
		return quadsDrawList;
	}

	/**
	 * @return the cubicsDrawList
	 */
	public ArrayList<Draw> getCubicsDrawList() {
		return cubicsDrawList;
	}

	/**
	 * @return the circleDrawList
	 */
	public ArrayList<Draw> getCircleDrawList() {
		return circleDrawList;
	}

	/**
	 * @return the arcDrawList
	 */
	public ArrayList<Draw> getArcDrawList() {
		return arcDrawList;
	}

	/**
	 * @return the curveDrawList
	 */
	public ArrayList<Draw> getCurveDrawList() {
		return curveDrawList;
	}
	
//  ****************************************************************************
}