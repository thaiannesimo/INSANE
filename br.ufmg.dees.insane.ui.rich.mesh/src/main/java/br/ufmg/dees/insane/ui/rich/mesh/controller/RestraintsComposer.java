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
import br.ufmg.dees.insane.commons.visualizable.RestraintsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.RestraintsDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;

/**
 * The vertex composer for the Mesh/FEM model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 02/10/2007
 * @version 06/10/2007
 */

//  ****************************************************************************

public class RestraintsComposer implements Composable{
	
	private IView view;
	private MeshPrepModel meshPrepModel;
	private ArrayList<Draw> restraintsDrawList;
	private RestraintsVisualizable restraintsVisualizable;
	public static final String RESTRAINTS_COMPOSER = "RESTRAINTS_COMPOSER";
	
//	****************************************************************************	
	
    /** The default constructor. */
	public RestraintsComposer() {}
	
//	****************************************************************************
	
	/** This constructor receives the view and the meshModel. */ 
	public RestraintsComposer(IView view, MeshPrepModel mdl)
	{
		this.view = view;
		this.meshPrepModel = mdl;
		this.restraintsVisualizable = view.getViewState().getRestraintsVisualizable();
	}
	
//	****************************************************************************
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#compose()
	 */
	public void compose() 
	{
		restraintsDrawList = new ArrayList<Draw>(); 
		
        PlanarSubdivision plnSub = meshPrepModel.getDataStructure().getPlanarSubdivision();
		
		Draw draw;
        ListIterator<Vertex> itr_node = plnSub.getVertexList().listIterator();
		while(itr_node.hasNext())
		{
			Vertex node = itr_node.next();
			BooleanPointValues restraints = (BooleanPointValues)node.getValue("RESTRAINTS");
			if(restraints!=null)
			{
					IPoint3d p3d = node.getCoords();
					
					if(restraints.getBooleanPointValue(0))
					{
						draw = new RestraintsDraw.DX(p3d,this.view,node);
						draw.setRepresents(node);
						restraintsDrawList.add(draw);
					}
					if(restraints.getBooleanPointValue(1))
					{
						draw = new RestraintsDraw.DY(p3d,this.view,node);
						draw.setRepresents(node);
						restraintsDrawList.add(draw);
					}
					if(restraints.getBooleanPointValue(2))
					{
						draw = new RestraintsDraw.DZ(p3d,this.view,node);
						draw.setRepresents(node);
						restraintsDrawList.add(draw);
					}
					if(restraints.getBooleanPointValue(3))
					{
						draw = new RestraintsDraw.RX(p3d,this.view,node);
						draw.setRepresents(node);
						restraintsDrawList.add(draw);
					}
					if(restraints.getBooleanPointValue(4))
					{
						draw = new RestraintsDraw.RY(p3d,this.view,node);
						draw.setRepresents(node);
						restraintsDrawList.add(draw);
					}
					if(restraints.getBooleanPointValue(5))
					{
						draw = new RestraintsDraw.RZ(p3d,this.view,node);
						draw.setRepresents(node);
						restraintsDrawList.add(draw);
					}
				}
		}// while		
		
	}
	
//	****************************************************************************

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#draw(java.awt.Graphics2D)
	 */
	public void draw(Graphics2D g) 
	{
		g.setColor(Color.GREEN);
		g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		ListIterator<Draw> rts = restraintsDrawList.listIterator();
		while(rts.hasNext()) 
		{
			Draw restraintsDraw = rts.next();
			restraintsDraw.draw(g);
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
		return RestraintsComposer.RESTRAINTS_COMPOSER;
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
		return restraintsDrawList;
	}

	@Override
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return restraintsVisualizable;
	}

	@Override
	public void setVisualizable(Visualizable visualizable) {
		this.restraintsVisualizable = (RestraintsVisualizable) visualizable;
		
	}
	
//  ****************************************************************************
}