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
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshPointLoad;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/**
 * The element pointLoads composer for the Mesh model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 27/10/2007
 * @version 27/10/2007
 */

//  ****************************************************************************

public class FramedPointLoadsComposer implements Composable{
	
	private IView view;
	private MeshPrepModel meshPrepModel;
	private ArrayList<Draw> elemPointLoadsDrawList;
	private NodalLoadVisualizable nodalLoadVisualizable;
	public static final String FRAMEDPTLOADS_COMPOSER = "FRAMEDPTLOADS_COMPOSER";
	
//	****************************************************************************	
	
    /** The default constructor. */
	public FramedPointLoadsComposer() {}
	
//	****************************************************************************
	
	/** This constructor receives the view and the meshModel. */ 
	public FramedPointLoadsComposer(IView view, MeshPrepModel mdl)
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
		elemPointLoadsDrawList = new ArrayList<Draw>(); 
		
        PlanarSubdivision plnSub = meshPrepModel.getDataStructure().getPlanarSubdivision();
        
		ArrayList<MeshLoading> loadingList = meshPrepModel.getLoadingList();
		
        ListIterator<Edge> itr_el = plnSub.getEdgeList().listIterator();
		while(itr_el.hasNext())
		{
			Edge elem = itr_el.next();
			
			int nl = loadingList.size();
			for(int i=0; i<nl; i++)
			{
				MeshLoading currentLoading = loadingList.get(i);
    			
				ArrayList<MeshPointLoad> mplList = currentLoading.getElmPointLoad(elem.getId());
				
				if (mplList != null)
				{
					for(int j=0; j<mplList.size(); j++)
					{
						DoublePointValues dpv = mplList.get(j).getLoads();
						
						if( dpv != null)
						{
							IPoint3d pt = mplList.get(j).getCoord();
							composePointLoad(elem, pt, dpv);
						}
					}
				}
			} // end of for i
        }// end of While		
	}
	
//	****************************************************************************
	
	/** Composes the elemPointLoadsDrawList to each MeshPointLoad. */
	private void composePointLoad(Edge elem, IPoint3d pt, DoublePointValues dpv)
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
        
        IPoint3d p3d = pt;

        if(nLFx)
        {
        	Draw draw = new NodalLoadDraw.FX(p3d, this.view,elem);
        	draw.setRepresents(elem);
        	if(dpv.getDoublePointValue(0) > 0)
        		{ draw.setAngle(0); }
        	else
        		{ draw.setAngle(Math.PI); }
        	elemPointLoadsDrawList.add(draw);
        }
        if(nLFy)
        {
        	Draw draw = new NodalLoadDraw.FY(p3d, this.view,elem);
        	draw.setRepresents(elem);
        	if(dpv.getDoublePointValue(1) > 0)
        		{ draw.setAngle(0); }
        	else
        		{ draw.setAngle(Math.PI); }
        	elemPointLoadsDrawList.add(draw);
        }
        if(nLFz)
        {
        	Draw draw = new NodalLoadDraw.FZ(p3d, this.view,elem);
        	draw.setRepresents(elem);
        	if(dpv.getDoublePointValue(2) > 0)
        		{ draw.setAngle(0); }
        	else
        		{ draw.setAngle(Math.PI); }
        	elemPointLoadsDrawList.add(draw);
        }
        if(nLMx)
        {
        	Draw draw = new NodalLoadDraw.MX(p3d, this.view,elem);
        	draw.setRepresents(elem);
        	if(dpv.getDoublePointValue(3) > 0)
        		{ draw.setAngle(0); }
        	else
        		{ draw.setAngle(Math.PI); }
        	elemPointLoadsDrawList.add(draw);
        }
        if(nLMy)
        {
        	Draw draw = new NodalLoadDraw.MY(p3d, this.view,elem);
        	draw.setRepresents(elem);
        	if(dpv.getDoublePointValue(4) > 0)
        		{ draw.setAngle(0); }
        	else
        		{ draw.setAngle(Math.PI); }
        	elemPointLoadsDrawList.add(draw);
        }
        if(nLMz)
        {
        	Draw draw = new NodalLoadDraw.MZ(p3d, this.view,elem);
        	draw.setRepresents(elem);
        	if(dpv.getDoublePointValue(5) > 0)
        		{ draw.setAngle(0); }
        	else
        		{ draw.setAngle(Math.PI); }
        	elemPointLoadsDrawList.add(draw);
        }
	}
	
//	****************************************************************************

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#draw(java.awt.Graphics2D)
	 */
	public void draw(Graphics2D g) 
	{
        g.setColor(Color.BLUE);
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        ListIterator<Draw> sts = elemPointLoadsDrawList.listIterator();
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
		return FramedPointLoadsComposer.FRAMEDPTLOADS_COMPOSER;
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
		return elemPointLoadsDrawList;
	}

	@Override
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return nodalLoadVisualizable;
	}

	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.nodalLoadVisualizable = (NodalLoadVisualizable) visualizable;
		
	}
	
//  ****************************************************************************
}