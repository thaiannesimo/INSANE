package br.ufmg.dees.insane.ui.rich.mesh.controller;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.NodalLoadDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/**
 * The vertex composer for the Mesh/FEM model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 02/10/2007
 * @version 20/10/2007
 */

//  ****************************************************************************

public class NodalLoadsComposer implements Composable{
	
	private IView view;
	private MeshPrepModel meshPrepModel;
	private ArrayList<Draw> nodalLoadsDrawList;
	private NodalLoadVisualizable nodalLoadVisualizable;
	public static final String NODELOADS_COMPOSER = "NODELOADS_COMPOSER";
	
//	****************************************************************************	
	
    /** The default constructor. */
	public NodalLoadsComposer() {}
	
//	****************************************************************************
	
	/** This constructor receives the view and the meshModel. */ 
	public NodalLoadsComposer(IView view, MeshPrepModel mdl)
	{
		this.view = view;
		this.meshPrepModel = mdl;
		this.nodalLoadVisualizable = view.getViewState().getNodalLoadVisualizable();
	}
	
//	****************************************************************************
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#compose()
	 */
	public void compose() 
	{
		nodalLoadsDrawList = new ArrayList<Draw>(); 
		
        PlanarSubdivision plnSub = meshPrepModel.getDataStructure().getPlanarSubdivision();
		
		ArrayList<MeshLoading> loadingList = meshPrepModel.getLoadingList();
		
        ListIterator<Vertex> itr_node = plnSub.getVertexList().listIterator();
		while(itr_node.hasNext())
		{
			Vertex node = itr_node.next();
			
			int nl = loadingList.size();
			for(int i=0; i<nl; i++)
			{
				MeshLoading currentLoading = loadingList.get(i);
				DoublePointValues dpv = (DoublePointValues)currentLoading.getNodalValues(node);
				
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
	                
	                IPoint3d p3d = node.getCoords();

	                if(nLFx)
	                {
	                	Draw draw = new NodalLoadDraw.FX(p3d, this.view,node);
	                	draw.setRepresents(node);
	                	if(dpv.getDoublePointValue(0) > 0)
	                		{ draw.setAngle(0); }
	                	else
	                		{ draw.setAngle(Math.PI); }
	                	nodalLoadsDrawList.add(draw);
	                }
	                if(nLFy)
	                {
	                	Draw draw = new NodalLoadDraw.FY(p3d, this.view,node);
	                	draw.setRepresents(node);
	                	if(dpv.getDoublePointValue(1) > 0)
	                		{ draw.setAngle(0); }
	                	else
	                		{ draw.setAngle(Math.PI); }
	                	nodalLoadsDrawList.add(draw);
	                }
	                if(nLFz)
	                {
	                	Draw draw = new NodalLoadDraw.FZ(p3d, this.view,node);
	                	draw.setRepresents(node);
	                	if(dpv.getDoublePointValue(2) > 0)
	                		{ draw.setAngle(0); }
	                	else
	                		{ draw.setAngle(Math.PI); }
	                	nodalLoadsDrawList.add(draw);
	                }
	                if(nLMx)
	                {
	                	Draw draw = new NodalLoadDraw.MX(p3d, this.view,node);
	                	draw.setRepresents(node);
	                	if(dpv.getDoublePointValue(3) > 0)
	                		{ draw.setAngle(0); }
	                	else
	                		{ draw.setAngle(Math.PI); }
	                	nodalLoadsDrawList.add(draw);
	                }
	                if(nLMy)
	                {
	                	Draw draw = new NodalLoadDraw.MY(p3d, this.view,node);
	                	draw.setRepresents(node);
	                	if(dpv.getDoublePointValue(4) > 0)
	                		{ draw.setAngle(0); }
	                	else
	                		{ draw.setAngle(Math.PI); }
	                	nodalLoadsDrawList.add(draw);
	                }
	                if(nLMz)
	                {
	                	Draw draw = new NodalLoadDraw.MZ(p3d, this.view,node);
	                	draw.setRepresents(node);
	                	if(dpv.getDoublePointValue(5) > 0)
	                		{ draw.setAngle(0); }
	                	else
	                		{ draw.setAngle(Math.PI); }
	                	nodalLoadsDrawList.add(draw);
	                }
				} // if dpv != null
			}
        }// While		
	}
	
//	****************************************************************************

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#draw(java.awt.Graphics2D)
	 */
	public void draw(Graphics2D g) 
	{
        g.setColor(Color.BLUE);
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        ListIterator<Draw> sts = nodalLoadsDrawList.listIterator();
        while(sts.hasNext()){
        	Draw draw = (Draw)sts.next();
            draw.setScale(1);
            draw.draw(g);
        }
	}

//	****************************************************************************
	
	/** */
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#select(java.awt.Point, java.util.ArrayList)
	 */
	public void select(Point p) 
	{
	}

//	****************************************************************************
		
	/** */
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#selectAll(java.util.ArrayList)
	 */
	public void selectAll() 
	{ 
	}
	
//	****************************************************************************	

	@Override
	public void unSelectAll() 
	{
	}	

//	****************************************************************************
		
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#getLabel()
	 */
	public String getLabel() 
	{
		return NodalLoadsComposer.NODELOADS_COMPOSER;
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
	 * @return the restraintsDrawList
	 */
	public ArrayList<Draw> getRestraintsDrawList() {
		return nodalLoadsDrawList;
	}

	@Override
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return nodalLoadVisualizable;
	}

	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.nodalLoadVisualizable = (NodalLoadVisualizable)visualizable;
		
	}
	
//  ****************************************************************************
}