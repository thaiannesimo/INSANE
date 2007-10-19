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
package br.ufmg.dees.insane.ui.rich.mesh.controller;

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
import br.ufmg.dees.insane.draw.AxisDraw3D;
import br.ufmg.dees.insane.draw.AxisDrawGlobal;
import br.ufmg.dees.insane.draw.CircleDraw;
import br.ufmg.dees.insane.draw.CubicCurveDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.draw.QuadCurveDraw;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.geo.computationalGeometry.ComputationalGeometry;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerKEV;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerKF;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.OpEulerKVFS;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.MeshView;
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
 * @version 06/10/2007
 */

public class MeshPrepController extends Controller {

    private MeshPrepModel meshModel;
    private final PrepViewState viewState;

//  ****************************************************************************

    /**
     * The constructor method xyplot_controller, initializes IView 
     * @param vs a IView
     * @see XYPlotInterface
     */
    public MeshPrepController(IView vs) 
    {
        this.view = vs;
        this.selections  = new ArrayList<Object>();
        this.barycenter = new Vertex("", new IPoint3d(0,0,0));
        this.viewState = (PrepViewState)this.view.getViewState();
    	viewState.initMeshVisualizables();
    }

//  ****************************************************************************
    
    @Override
    public void init() 
    {
    	this.clearComposers();
    	
	 	if (meshModel.getFemModel() != null)
		{ 
	 		FemModel femModel = meshModel.getFemModel();

			ElementsComposer elementsComposer = new ElementsComposer(this.view,femModel);
			elementsComposer.setIsOn(true);
			this.addComposer(elementsComposer);
			
			NodesComposer nodesComposer = new NodesComposer(this.view,femModel);
			nodesComposer.setIsOn(true);
			this.addComposer(nodesComposer);
			
			RestraintsComposer restraintsComposer = new RestraintsComposer(this.view,femModel);
			restraintsComposer.setIsOn(true);
			this.addComposer(restraintsComposer);
			
			NodalLoadsComposer nodalLoadsComposer = new NodalLoadsComposer(this.view,femModel);
			nodalLoadsComposer.setIsOn(true);
			this.addComposer(nodalLoadsComposer);
	 	}
	 	else 
		{ 
			FacesComposer facesComposer = new FacesComposer(this.view,this.meshModel);
			facesComposer.setIsOn(true);
			this.addComposer(facesComposer);
			
			EdgesComposer edgesComposer = new EdgesComposer(this.view,this.meshModel);
			edgesComposer.setIsOn(true);
			this.addComposer(edgesComposer);
			
			VertexComposer vertexComposer = new VertexComposer(this.view,this.meshModel);
			vertexComposer.setIsOn(true);
			this.addComposer(vertexComposer);
		}
    	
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
    
    /** Returns the MeshModel. */
    public PrepModel getModel()
    {
        return this.meshModel;	
    }     

//  ****************************************************************************

    /** Draw objects. */
    @Override
	public void draw(Graphics2D g) 
    {
		Composable composable;
		
		Iterator<Composable> it = composers.iterator();
		while(it.hasNext())
		{
			composable = it.next();
			if(composable.isOn()) { composable.draw(g); }
		}

        //----------------------------------------------------------------------
        // Draw the Global Axis
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Draw drawObj = new AxisDrawGlobal();
        drawObj.setAngle(0);
        ((AxisDrawGlobal)drawObj).setLabel1("X");
        ((AxisDrawGlobal)drawObj).setLabel2("Y");
        ((AxisDrawGlobal)drawObj).setLabel3("Z");
        drawObj.setLocation(new Point(25,((MeshView)this.view).getDrawingArea().getHeight()-25));
        drawObj.draw(g);


        //----------------------------------------------------------------------
        // Draw the Axis3D at baricenter
        if (viewState.getAxisVisible())
        {
            double x, y, z;
            double inc = viewState.getAxisMarkSize();

            if (viewState.getAxisAtBaricenter())
            {
                x = this.barycenter.getCoords().x;
                y = this.barycenter.getCoords().y;
                z = this.barycenter.getCoords().z;
            }
            else
            {
                x = viewState.getAxisXPosition();
                y = viewState.getAxisYPosition();
                z = viewState.getAxisZPosition();
            }

            IPoint3d cen = new IPoint3d(x, y, z);
            IPoint3d p1  = new IPoint3d(x + inc, y, z);
            IPoint3d p2  = new IPoint3d(x, y + inc, z);
            IPoint3d p3  = new IPoint3d(x, y, z + inc);

            Point pc =  InquiryView.getPointTransformed(view, cen);
            Point pv1 = InquiryView.getPointTransformed(view, p1);
            Point pv2 = InquiryView.getPointTransformed(view, p2);
            Point pv3 = InquiryView.getPointTransformed(view, p3);

            AxisDraw3D drawAxis = new AxisDraw3D(pc, pv1, pv2, pv3);
            drawAxis.setPenWidth(2.0f);
            drawAxis.draw(g);
        }
    } // end Draw

//  ****************************************************************************

    /** Composes the lists of draws. */
    @Override
	public void compose()
    {
    	Iterator<Composable> it = composers.iterator();
    	while(it.hasNext())
    	{
    	    Composable composable = it.next();
    	    if(composable.isOn()) { composable.compose(); }
    	}
        
        barycenter = new Vertex();
        barycenter = this.computeBarycenter();
        IPoint3d p3d = barycenter.getCoords();
        this.barycenter.setCoords(InquiryView.getPoint3dTransformed(view, p3d));  

    }// end Compose

//  ****************************************************************************

    /** Adds objects in the half-edge model and in a list of drawings */
    @Override
	public void add(Object obj) { }

    
//  ****************************************************************************

    /** Renumerate all faces, edges and vertex of the Planar Subdivision. */
    public void renumElements()
    {
        HalfEdgeDataStructure mdlDataStructure = meshModel.getDataStructure();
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
            for (int i=0; i<face.getLoopList().size(); i++)
            {
                Loop loop = face.getLoopList().get(i);
                loop.setId("L" + i + "-F" + cont);
            }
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

        HalfEdgeDataStructure mdlDataStructure = meshModel.getDataStructure();
        OpEulerKVFS opKVFS = new OpEulerKVFS(mdlDataStructure);
        OpEulerKEV  opKEV= new OpEulerKEV(mdlDataStructure);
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
        			index = selections.indexOf(pd.getRepresents());
        			selections.remove(index);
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
                index = selections.indexOf(ld.getRepresents());
                selections.remove(index);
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
                index = selections.indexOf(qd.getRepresents());
                selections.remove(index);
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
                index = selections.indexOf(cb.getRepresents());
                selections.remove(index);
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
                index = selections.indexOf(cd.getRepresents());
                selections.remove(index);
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
                index = selections.indexOf(ard.getRepresents());
                selections.remove(index);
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
                index = selections.indexOf(fd.getRepresents());
                selections.remove(index);
                opKF.removeFace(face);
                sel.add(opKF.getObjectsRemoved());
                obj = face;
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
	 	if (meshModel.getFemModel() == null)
		{ 
	    	VertexComposer composer = (VertexComposer)this.getComposer(VertexComposer.VERTEX_COMPOSER);
	        return composer.getPointsDrawList();
		}
	 	else
	 	{
	    	NodesComposer composer = (NodesComposer)this.getComposer(NodesComposer.NODES_COMPOSER);
	        return composer.getPointsDrawList();
	 	}
    } 

//  ****************************************************************************

    /** Return the linesDrawList. */
    public ArrayList<Draw> getLinesDraw()
    {
	 	if (meshModel.getFemModel() == null)
		{ 
	    	EdgesComposer composer = (EdgesComposer)this.getComposer(EdgesComposer.EDGES_COMPOSER);
	        return composer.getLinesDrawList();
		}
	 	else
	 	{
	    	ElementsComposer composer = (ElementsComposer)this.getComposer(ElementsComposer.ELEMENTS_COMPOSER);
	        return composer.getLinesDrawList();
	 	}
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

//  ****************************************************************************	

    /** Compute the model barycenter from the vertex list. */
    @Override
	public Vertex computeBarycenter() 
    {
        PlanarSubdivision plnSub = meshModel.getDataStructure().getPlanarSubdivision();
        this.barycenter = ComputationalGeometry.barycentre(plnSub.getVertexList());
        return this.barycenter;
    }

//  ****************************************************************************
    
    @Override
    protected Rectangle2D.Double findMinMax()
    {
		LinkedList<Vertex> vertexList = meshModel.getDataStructure().getPlanarSubdivision().getVertexList();
		IPoint3d pI = vertexList.get(0).getCoords();
		
		double xMin = pI.x;
		double yMin = pI.y;
		double xMax = pI.x;
		double yMax = pI.y;
		
		Iterator<Vertex> it = vertexList.iterator();
		while(it.hasNext()){
			
			Vertex temp = it.next();
			
			if(temp.getCoords().x>xMax){
				xMax = temp.getCoords().x;
			}
			if(temp.getCoords().y>yMax){
				yMax = temp.getCoords().y;
			}
			
			if(temp.getCoords().x<xMin){
				xMin = temp.getCoords().x;
			}
			if(temp.getCoords().y<yMin){
				yMin = temp.getCoords().y;
			}
		}
		
		Rectangle2D.Double r = new Rectangle2D.Double(xMin, yMin, Math.abs(xMax-xMin), Math.abs(yMax-yMin));
		
		return r;
    }
    
//  ****************************************************************************

    /** Select only all edges. */
    public void selectAllEdges()
    {
	 	if (meshModel.getFemModel() == null)
		{
	    	EdgesComposer composer = (EdgesComposer)this.getComposer(EdgesComposer.EDGES_COMPOSER);
	        composer.selectAll();
		}
	 	else
	 	{
	    	ElementsComposer composer = (ElementsComposer)this.getComposer(ElementsComposer.ELEMENTS_COMPOSER);
	    	composer.selectAll();
	 	}
    } 

//  ****************************************************************************

    /** Select only all vertex. */
    public void selectAllVertex()
    {
	 	if (meshModel.getFemModel() == null)
		{
	    	VertexComposer composer = (VertexComposer)this.getComposer(VertexComposer.VERTEX_COMPOSER);
	    	composer.selectAll();
		}
	 	else
	 	{
	    	NodesComposer composer = (NodesComposer)this.getComposer(NodesComposer.NODES_COMPOSER);
	        composer.selectAll();
	 	}
    } 

//  ****************************************************************************

    /** Select only all faces. */
    public void selectAllFaces()
    {
    	FacesComposer composer = (FacesComposer)this.getComposer(FacesComposer.FACES_COMPOSER);
    	composer.selectAll();
    }      

//  ****************************************************************************
}// end of this class
