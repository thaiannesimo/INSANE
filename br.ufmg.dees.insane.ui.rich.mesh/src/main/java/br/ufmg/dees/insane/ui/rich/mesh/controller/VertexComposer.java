package br.ufmg.dees.insane.ui.rich.mesh.controller;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Locale;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.mesh.view.VertexViewState;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * This class represents a composer to vertex.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 02/10/2007
 * @version 02/10/2007
 */

public class VertexComposer implements Composable{
	
	private IView view;
	private PrepModel meshModel;
	private ArrayList<Draw> pointsDrawList;
	private boolean isOn = true;
	private VertexViewState vertexState;
	
//	****************************************************************************	
	
    /** The default constructor. */
	public VertexComposer() {}
	
//	****************************************************************************
	
	/** This constructor receives the view and the meshModel. */ 
	public VertexComposer(IView view, PrepModel mdl)
	{
		this.view = view;
		this.meshModel = mdl;
        this.pointsDrawList  = new ArrayList<Draw>();
	}
	
//	****************************************************************************
	
	/** */
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#compose()
	 */
	public void compose() 
	{
		PlanarSubdivision plnSub = meshModel.getDataStructure().getPlanarSubdivision();
		Vertex vert;
		
		pointsDrawList = new ArrayList<Draw>(); 
		ListIterator<Vertex> itr_vert = plnSub.getVertexList().listIterator();
		while (itr_vert.hasNext())
		{
			vert = itr_vert.next();
			if(!this.vertexState.getInvisibleList().contains(vert))
			{
				Point p = InquiryView.getPointTransformed(this.view,vert.getCoords());
				int size =  this.vertexState.getMarkSize();
				byte type = this.vertexState.getMarkType();
				pointsDrawList.add(new MarkDraw (p,"",size,(byte)1,type,vert));
			}
		}
	}
	
//	****************************************************************************

	/** */
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#draw(java.awt.Graphics2D)
	 */
	public void draw(Graphics2D g) 
	{
    	Draw drawLbl;
        StringDraw label;
        Object obj;
        IPoint3d p3d;
        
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
            g.setColor(this.vertexState.getMarkColor());
            markVertex.draw(g);
            if (this.vertexState.isLabelOn())
            {
            	g.setColor(this.vertexState.getLabelColor());
            	label = new StringDraw();
            	if (this.vertexState.isCoordsOn())
            	{
            		p3d = vert.getCoords();
            		label.setString(vert.getId() + " (" + nf.format(p3d.x) 
            				+ "," + nf.format(p3d.y)  + "," + nf.format(p3d.z) + ")");
            	}
            	else
            	{
            		label.setString(vert.getId());
            	}
            	label.setFontSize(vertexState.getTextSize());
            	label.setCentre(markVertex.getLocation());
            	label.setLocation(new Point(markVertex.getLocation().x+7, markVertex.getLocation().y-7));
            	drawLbl = label;
            	drawLbl.draw(g);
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
		
	/** */
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#contains(java.awt.geom.Point2D)
	 */
	public boolean contains(Point2D p2d)
	{
		return false;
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
	public String getLabel() {
		return null;
	}

	@Override
	public boolean contains(IPoint3d arg0) {
		return false;
	}

	@Override
	public void unSelectAll() {
		// TODO Auto-generated method stub
		
	}

//  ****************************************************************************
}