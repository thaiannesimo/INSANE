/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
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
 *
 */
package br.ufmg.dees.insane.ui.rich.geo.controller;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.draw.ArcDraw;
import br.ufmg.dees.insane.draw.AreaGPDraw;
import br.ufmg.dees.insane.draw.AxisDrawGlobal;
import br.ufmg.dees.insane.draw.AxisDrawLocal;
import br.ufmg.dees.insane.draw.CircleDraw;
import br.ufmg.dees.insane.draw.CubicCurveDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.draw.QuadCurveDraw;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerKE;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerKF;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerKV;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.model.prep.geo.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.geo.view.GeoView;
import br.ufmg.dees.insane.ui.rich.prep.controller.EdgesComposer;
import br.ufmg.dees.insane.ui.rich.prep.controller.FacesComposer;
import br.ufmg.dees.insane.ui.rich.prep.controller.VertexComposer;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * The geometric controller for the  model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since february 2007
 * @version 03/10/2007
 */

public class GeoPrepController extends Controller {

    private GeoPrepModel model;
    private final PrepViewState viewState;


//  ****************************************************************************

    /**
     * The constructor method xyplot_controller, initializes IView 
     * @param vs a IView
     * @see XYPlotInterface
     */
    public GeoPrepController(IView vs)  {
        this.setView(vs);
        this.setSelections(new ArrayList<Object>());
        this.setBarycenter(new Vertex("", new IPoint3d(0, 0, 0)));
        this.viewState = (PrepViewState) this.getView().getViewState();
    	viewState.initGeoVisualizables();
    }

//  ****************************************************************************
    
    @Override
    public void init() 
    {
    	this.clearComposers();

		FacesComposer facesComposer = new FacesComposer(this.getView(), this.model);
		facesComposer.getVisualizable().setIsOn(true);
		this.addComposer(facesComposer);
    	
		EdgesComposer edgesComposer = new EdgesComposer(this.getView(),this.model);
		edgesComposer.getVisualizable().setIsOn(true);
		this.addComposer(edgesComposer);
		
		VertexComposer vertexComposer = new VertexComposer(this.getView(),this.model);
		vertexComposer.getVisualizable().setIsOn(true);
		this.addComposer(vertexComposer);
    }    

//  ****************************************************************************

    /** Draw objects. */
    @Override
	public void draw(Graphics2D g) 
    {
		Composable composable;
		
		Iterator<Composable> it = this.getComposers().iterator();
		while(it.hasNext())
		{
			composable = it.next();
			if(composable.getVisualizable().isOn()) { composable.draw(g); }
		}

        //----------------------------------------------------------------------
        // Draw the Global Axis
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Draw drawObj = new AxisDrawGlobal();
        drawObj.setAngle(0);
        ((AxisDrawGlobal)drawObj).setLabel1("X");
        ((AxisDrawGlobal)drawObj).setLabel2("Y");
        ((AxisDrawGlobal)drawObj).setLabel3("Z");
        drawObj.setLocation(new Point(25,((GeoView)this.getView()).getDrawingArea().getHeight()-25));
        drawObj.draw(g);


        //----------------------------------------------------------------------
        // Draw the Local Axis
        if (viewState.getAxisVisible())
        {
            double x, y, z;

            if (viewState.getAxisAtBaricenter())
            {
                x = this.getBarycenter().getCoords().getX();
                y = this.getBarycenter().getCoords().getY();
                z = this.getBarycenter().getCoords().getZ();
            }
            else
            {
                x = viewState.getAxisXPosition();
                y = viewState.getAxisYPosition();
                z = viewState.getAxisZPosition();
            }

            IPoint3d pt = new IPoint3d(x, y, z);
            
            AxisDrawLocal axisDrawLocal = new AxisDrawLocal(pt,this.getView(),pt);
            axisDrawLocal.draw(g);
        }
    } // end Draw


//  ****************************************************************************

    /** Composes the lists of draws. */
    @Override
	public void compose()
    {
    	Iterator<Composable> it = this.getComposers().iterator();
    	while(it.hasNext())
    	{
    	    Composable composable = it.next();
    	    if(composable.getVisualizable().isOn()) { composable.compose(); }
    	}
        
        this.setBarycenter(new Vertex());
        this.setBarycenter(this.computeBarycenter());
        IPoint3d p3d = this.getBarycenter().getCoords();
        this.getBarycenter().setCoords(InquiryView.getPoint3dTransformed(this.getView(), p3d));  

    }// end Compose

    
//  ****************************************************************************

    /** Adds objects in the half-edge model and in a list of drawings */
    @Override
	public void add(Object obj) { }


//  ****************************************************************************

    /** Sets the model and calculates its baricenter. */
    public void setModel(PrepModel mdl) {
        this.model = (GeoPrepModel) mdl;
        this.setBarycenter(new Vertex());
        this.setBarycenter(this.computeBarycenter());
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
        HalfEdgeDataStructure mdlDataStructure = model.getDataStructure();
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
            face.setIndex("R" + cont);
            for (int i=0; i<face.getLoopList().size(); i++)
            {
                Loop loop = face.getLoopList().get(i);
                loop.setId("L" + i + "-R" + cont);
            }
            cont++;
        }    	
    }    

//  ****************************************************************************

    /** Renumerate all faces, edges and vertex of the Planar Subdivision. */
    public void renumerate(Object obj)
    {
        HalfEdgeDataStructure mdlDataStructure = model.getDataStructure();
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
                for (int i=0; i<face.getLoopList().size(); i++)
                {
                    Loop loop = face.getLoopList().get(i);
                    loop.setId("L" + i + "-F" + cont);
                }
                cont++;
            }
        }    	

    }

//  ****************************************************************************  

    /** Remove an especified object. */
    @Override
	public void remove(Object obj)
    {
        HalfEdgeDataStructure mdlDataStructure = model.getDataStructure();

        if (obj instanceof Vertex)
        {
            OpEulerKV Op1 = new OpEulerKV(mdlDataStructure);
            Op1.removeVertex((Vertex)obj);

        }  

        if (obj instanceof Edge)
        {
            OpEulerKE  Op2 = new OpEulerKE(mdlDataStructure); 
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
    @Override
	public void removeAll()
    {
    }    

//  ****************************************************************************

    /** Remove the objects that was selected. */
    @Override
	public List<ArrayList<Object>> removeSelection()
    {
        ArrayList<ArrayList<Object>> sel = new ArrayList<ArrayList<Object>>();

        HalfEdgeDataStructure mdlDataStructure = model.getDataStructure();
        OpEulerKV opKVFS = new OpEulerKV(mdlDataStructure);
        OpEulerKE  opKEV= new OpEulerKE(mdlDataStructure);
        OpEulerKF   opKF = new OpEulerKF(mdlDataStructure);
        Object obj = null;
        int index;

        if (!this.getPointsDraw().isEmpty())
        {
        	ListIterator<Draw> it_pt = this.getPointsDraw().listIterator();
        	while(it_pt.hasNext())
        	{
        		MarkDraw pd = (MarkDraw)it_pt.next();
        		if (pd.isSelected())
        		{
        			Vertex vert = (Vertex)pd.getRepresents();
        			index = this.getSelections().indexOf(pd.getRepresents());
        			this.getSelections().remove(index);
        			opKVFS.removeVertex(vert);
        			sel.add(opKVFS.getObjectsRemoved());
        			obj = vert;
        		}
        	} 
        }
        
        ListIterator<Draw> it_lns = this.getLinesDraw().listIterator();
        while(it_lns.hasNext())
        {
            LineDraw ld = (LineDraw)it_lns.next();
            if (ld.isSelected())
            {
                Edge edge = (Edge)ld.getRepresents();
                index = this.getSelections().indexOf(ld.getRepresents());
                this.getSelections().remove(index);
                opKEV.removeEdge(edge);
                sel.add(opKEV.getObjectsRemoved());
                obj = edge;
            }
        }


        ListIterator<Draw> it_qds = this.getQuadsDraw().listIterator();
        while(it_qds.hasNext())
        {
            QuadCurveDraw qd = (QuadCurveDraw)it_qds.next();
            if (qd.isSelected())
            {
                Edge edge = (Edge)qd.getRepresents();
                index = this.getSelections().indexOf(qd.getRepresents());
                this.getSelections().remove(index);
                opKEV.removeEdge(edge);
                sel.add(opKEV.getObjectsRemoved());
                obj = edge;
            }
        }


        ListIterator<Draw> it_cbs = this.getCubicsDraw().listIterator();
        while(it_cbs.hasNext())
        {
            CubicCurveDraw cb = (CubicCurveDraw)it_cbs.next();
            if (cb.isSelected())
            {
                Edge edge = (Edge)cb.getRepresents();
                index = this.getSelections().indexOf(cb.getRepresents());
                this.getSelections().remove(index);
                opKEV.removeEdge(edge);
                sel.add(opKEV.getObjectsRemoved());
                obj = edge;
            }
        }


        ListIterator<Draw> it_cir = this.getCircleDraw().listIterator();
        while(it_cir.hasNext())
        {
            CircleDraw cd = (CircleDraw)it_cir.next();
            if (cd.isSelected())
            {
                Edge edge = (Edge)cd.getRepresents();
                index = this.getSelections().indexOf(cd.getRepresents());
                this.getSelections().remove(index);
                opKEV.removeEdge(edge);
                sel.add(opKEV.getObjectsRemoved());
                obj = edge;
            }
        }	


        ListIterator<Draw> it_arc = this.getArcDraw().listIterator();
        while(it_arc.hasNext())
        {
            ArcDraw ard = (ArcDraw)it_arc.next();
            if (ard.isSelected())
            {
                Edge edge = (Edge)ard.getRepresents();
                index = this.getSelections().indexOf(ard.getRepresents());
                this.getSelections().remove(index);
                opKEV.removeEdge(edge);
                sel.add(opKEV.getObjectsRemoved());
                obj = edge;
            }
        }		


        ListIterator<Draw> it_fcs = this.getFacesDraw().listIterator();
        while(it_fcs.hasNext())
        {
            AreaGPDraw fd = (AreaGPDraw)it_fcs.next();
            if (fd.isSelected())
            {
                Face face = (Face)fd.getRepresents();
                index = this.getSelections().indexOf(fd.getRepresents());
                this.getSelections().remove(index);
                opKF.removeFace(face);
                sel.add(opKF.getObjectsRemoved());
                obj = face;
            }
        } 
        
        ListIterator<Draw> it_cv = this.getOldCurveDraw().listIterator();
        while(it_cv.hasNext())
        {
            Draw dr = it_cv.next();
            if (dr.isSelected())
            {
                index = this.getSelections().indexOf(dr.getRepresents());
                this.getSelections().remove(index);
                this.getModel().getTempCurveList().remove(index);
                obj = null;
            }
        }
        
	
        this.renumerate(obj);
        this.compose();
        return sel;
    }


//  ****************************************************************************

    /** Verify if the model already contains one point 2d. */
    public boolean contains(Point2D p2d)
    {
        return false;
    }


//  ****************************************************************************

    /** Verify if the model already contains one point 3d. */
    @Override
	public boolean contains(IPoint3d p3d)
    { 	
        IPoint3d pt;
        PlanarSubdivision plnSub = model.getDataStructure().getPlanarSubdivision();
        ListIterator<Vertex> itr = plnSub.getVertexList().listIterator();
        while(itr.hasNext())
        {
            pt = (itr.next()).getCoords();
            if ((pt.getX() == p3d.getX()) & (pt.getY() == p3d.getY()) & (pt.getZ() == p3d.getZ()))
            {
                return true;
            }
        }

        return false;
    }


//  ****************************************************************************

    /** Without code: this method implements the Interface Controller */
    @Override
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
    @Override
	public boolean isSelected()
    {
        Draw draw;

        ListIterator<Draw> it_pts = this.getPointsDraw().listIterator();
        while(it_pts.hasNext()) {
            draw = it_pts.next();
            if (draw.isSelected()) {
                return true;
            }
        }
       

        ListIterator<Draw> it_lns = this.getLinesDraw().listIterator();
        while(it_lns.hasNext()) {
            draw = it_lns.next();
            if (draw.isSelected()) {
                return true;
            }
        }

        ListIterator<Draw> it_qds = this.getQuadsDraw().listIterator();
        while(it_qds.hasNext()) {
            draw = it_qds.next();
            if (draw.isSelected()) {
                return true;
            }
        }

        ListIterator<Draw> it_cbs = this.getCubicsDraw().listIterator();
        while(it_cbs.hasNext()) {
            draw = it_cbs.next();
            if (draw.isSelected()) {
                return true;
            }
        }	

        ListIterator<Draw> it_cir = this.getCircleDraw().listIterator();
        while(it_cir.hasNext()) {
            draw = it_cir.next();
            if (draw.isSelected()) {
                return true;
            }
        }

        ListIterator<Draw> it_arc = this.getArcDraw().listIterator();
        while(it_arc.hasNext()) {
            draw = it_arc.next();
            if (draw.isSelected()) {
                return true;
            }
        }


        ListIterator<Draw> it_fcs = this.getFacesDraw().listIterator();
        while(it_fcs.hasNext()) {
            draw = it_fcs.next();
            if (draw.isSelected()) {
                return true;
            }
        }
        
        ListIterator<Draw> it_oldCv = this.getOldCurveDraw().listIterator();
        while(it_oldCv.hasNext()) {
            draw = it_oldCv.next();
            if (draw.isSelected()) {
                return true;
            }
        }		

        return false;
    }    
    
//  ****************************************************************************

    /** Return the represents of an draw object. */
    public Object getRepresents(Point pView)
    {
        Draw drawObj;

        // Points
        ListIterator<Draw> pts = this.getPointsDraw().listIterator();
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
        ListIterator<Draw> lns = this.getLinesDraw().listIterator();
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
        ListIterator<Draw> fcs = this.getFacesDraw().listIterator();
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

    /** Without code: this method implements the Interface Controller */
    @Override
	public Object get(Point2D po)
    {
        return null;
    }

//  ****************************************************************************

    /** Return the pointsDrawList. */
    public ArrayList<Draw> getPointsDraw()
    {
    	VertexComposer composer = (VertexComposer)this.getComposer(VertexComposer.VERTEX_COMPOSER);
        return composer.getPointsDrawList();
    } 
    
//  ****************************************************************************

    /** Return the linesDrawList. */
    public ArrayList<Draw> getLinesDraw()
    {
    	EdgesComposer composer = (EdgesComposer)this.getComposer(EdgesComposer.EDGES_COMPOSER);
        return composer.getLinesDrawList();
    }  
    
    
//  ****************************************************************************

    /** Return the linesDrawList. */
    public ArrayList<Draw> getFacesDraw()
    {
    	FacesComposer composer = (FacesComposer)this.getComposer(FacesComposer.FACES_COMPOSER);
        return composer.getFacesDrawList();
    }       
    
//  ****************************************************************************

    /** Return the quadsDrawList. */
    public ArrayList<Draw> getQuadsDraw()
    {
    	EdgesComposer composer = (EdgesComposer)this.getComposer(EdgesComposer.EDGES_COMPOSER);
        return composer.getQuadsDrawList();
    } 

//  ****************************************************************************

    /** Return the cubicsDrawList. */
    public ArrayList<Draw> getCubicsDraw()
    {
    	EdgesComposer composer = (EdgesComposer)this.getComposer(EdgesComposer.EDGES_COMPOSER);
        return composer.getCubicsDrawList();
    }

//  ****************************************************************************

    /** Return the circleDrawList. */
    public ArrayList<Draw> getCircleDraw()
    {
    	EdgesComposer composer = (EdgesComposer)this.getComposer(EdgesComposer.EDGES_COMPOSER);
        return composer.getCircleDrawList();
    }   

//  ****************************************************************************

    /** Return the arcDrawList. */
    public ArrayList<Draw> getArcDraw()
    {
    	EdgesComposer composer = (EdgesComposer)this.getComposer(EdgesComposer.EDGES_COMPOSER);
        return composer.getArcDrawList();
    } 
    
//  ****************************************************************************

    /** Return the arcDrawList. */
    public ArrayList<Draw> getOldCurveDraw()
    {
    	EdgesComposer composer = (EdgesComposer)this.getComposer(EdgesComposer.EDGES_COMPOSER);
        return composer.getCurveDrawList();
    }      
    
//  ****************************************************************************

    /** Return the holesDrawList. */
    public ArrayList<Draw> getHolesDraw()
    {
    	return null;
    }     

//  ****************************************************************************    

    /** Extends all the drawings in the drawing area. */
    @Override
	public void fit()
    {
        //Calculating bounds
        if (this.getPointsDraw().size() >= 2){
            Point leftUp = new Point();
            Point rightDown = new Point();
            MarkDraw po;

            ListIterator<Draw> pts = this.getPointsDraw().listIterator();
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
            DrawingArea da = this.getView().getDrawingArea();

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

//  ****************************************************************************	

    /** Compute the model barycenter from the vertex list. */
    @Override
	public Vertex computeBarycenter() 
    {
        PlanarSubdivision plnSub = model.getDataStructure().getPlanarSubdivision();
        this.setBarycenter(ComputationalGeometry.barycentre(plnSub.getVertexList()));
        return this.getBarycenter();
    }

//  ****************************************************************************
    
    @Override
    protected Rectangle2D.Double findMinMax()
    {
		LinkedList<Vertex> vertexList = this.getModel().getDataStructure().getPlanarSubdivision().getVertexList();
		IPoint3d pI = vertexList.get(0).getCoords();
		
		double xMin = pI.getX();
		double yMin = pI.getY();
		double xMax = pI.getX();
		double yMax = pI.getY();
		
		Iterator<Vertex> it = vertexList.iterator();
		while(it.hasNext()){
			
			Vertex temp = it.next();
			
			if(temp.getCoords().getX()>xMax){
				xMax = temp.getCoords().getX();
			}
			if(temp.getCoords().getY()>yMax){
				yMax = temp.getCoords().getY();
			}
			
			if(temp.getCoords().getX()<xMin){
				xMin = temp.getCoords().getX();
			}
			if(temp.getCoords().getY()<yMin){
				yMin = temp.getCoords().getY();
			}
		}
		
		Rectangle2D.Double r = new Rectangle2D.Double(xMin, yMin, Math.abs(xMax-xMin), Math.abs(yMax-yMin));
		
		return r;
    }
    
//  ****************************************************************************

    /** Select only all edges. */
    public void selectAllEdges()
    {
    	EdgesComposer edgesComposer = (EdgesComposer)this.getComposer(EdgesComposer.EDGES_COMPOSER);
        edgesComposer.selectAll();
    } 

//  ****************************************************************************

    /** Select only all vertex. */
    public void selectAllVertex()
    {
    	VertexComposer vertexComposer = (VertexComposer)this.getComposer(VertexComposer.VERTEX_COMPOSER);
    	vertexComposer.selectAll();
    } 

//  ****************************************************************************

    /** Select only all faces. */
    public void selectAllFaces()
    {
    	FacesComposer facesComposer = (FacesComposer)this.getComposer(FacesComposer.FACES_COMPOSER);
    	facesComposer.selectAll();
    }      

//  ****************************************************************************
}// end of this class
