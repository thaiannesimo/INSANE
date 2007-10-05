package br.ufmg.dees.insane.ui.rich.prep.controller;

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
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.MarkDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.ui.rich.prep.view.GeoViewState;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * The vertex composer for the geometric model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 02/10/2007
 * @version 05/10/2007
 */

//  ****************************************************************************

public class VertexComposer implements Composable{
	
	private IView view;
	private PrepModel geoModel;
	private ArrayList<Draw> pointsDrawList;
	private boolean isOn = true;
	private VertexVisualizable vertexViewState;
	public static final String VERTEX_COMPOSER = "VERTEX_COMPOSER";
	
//	****************************************************************************	
	
    /** The default constructor. */
	public VertexComposer() {}
	
//	****************************************************************************
	
	/** This constructor receives the view and the GeoModel. */ 
	public VertexComposer(IView view, PrepModel mdl)
	{
		this.view = view;
		this.geoModel = mdl;
        this.vertexViewState = ((GeoViewState)view.getViewState()).getVertexVisualizable();
	}
	
//	****************************************************************************
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#compose()
	 */
	public void compose() 
	{
		PlanarSubdivision plnSub = geoModel.getDataStructure().getPlanarSubdivision();
		Vertex vert;
		
		pointsDrawList = new ArrayList<Draw>(); 
		ListIterator<Vertex> itr_vert = plnSub.getVertexList().listIterator();
		while (itr_vert.hasNext())
		{
			vert = itr_vert.next();
			if(!this.vertexViewState.getInvisibleList().contains(vert))
			{
				Point p = InquiryView.getPointTransformed(this.view,vert.getCoords());
				int size =  this.vertexViewState.getMarkSize();
				byte type = this.vertexViewState.getMarkType();
				
				MarkDraw mark = new MarkDraw (p,"",size,(byte)1,type,vert);
				
				pointsDrawList.add(mark);
			}
		}
	}
	
//	****************************************************************************

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#draw(java.awt.Graphics2D)
	 */
	public void draw(Graphics2D g) 
	{
        
	   	g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		NumberFormat nf; 
		nf = NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(2);
		nf.setMinimumFractionDigits(2);
		
        ListIterator<Draw> pts = pointsDrawList.listIterator();
        while(pts.hasNext())
        {
        	MarkDraw mark = (MarkDraw)pts.next();
        	Vertex vert = (Vertex)mark.getRepresents();
        	
            if (this.vertexViewState.isLabelOn())
            {
            	mark.setLabelOn(true);
            	mark.setLabel(vert.getId());
            	mark.setLabelSize(vertexViewState.getLabelSize());
            	mark.setLabelFont(vertexViewState.getLabelFontType());
            	mark.setLabelStyle(vertexViewState.getLabelStyle());
    			mark.setLabelColor(vertexViewState.getLabelColor());
            }
            else
            {
            	mark.setLabelOn(false);
            }
            
			mark.setMarkColor(vertexViewState.getColor());
            mark.draw(g);
            
            
            if (this.vertexViewState.isLabelOn() && this.vertexViewState.isCoordsOn())
            {
            	StringDraw label = new StringDraw();
        		IPoint3d p3d = vert.getCoords();
        		
        		label.setString(" (" + nf.format(p3d.x) + "," + nf.format(p3d.y) + "," + nf.format(p3d.z) + ")");
            	label.setFontSize(vertexViewState.getLabelSize());
            	label.setCentre(mark.getLocation());
            	label.setLocation(new Point(mark.getLocation().x, mark.getLocation().y+20));
            	Draw drawLbl = label;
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
        ArrayList<Object> selections = this.view.getController().getSelection();

        if (vertexViewState.isSelectable())
        {
            ListIterator<Draw> pts = pointsDrawList.listIterator();
            while(pts.hasNext()) 
            {
            	Draw draw = pts.next();
                if (draw.contains(p))
                { 
                    if (draw.isSelected())
                    {
                        draw.setSelected(false);
                        int index = selections.indexOf(draw.getRepresents());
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
        }
	}

//	****************************************************************************
		
	/** */
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#selectAll(java.util.ArrayList)
	 */
	public void selectAll() 
	{ 
        ArrayList<Object> selections = this.view.getController().getSelection();
        
        ListIterator<Draw> it_pts = pointsDrawList.listIterator();
        while(it_pts.hasNext())
        {
        	Draw draw = it_pts.next();
            draw.setSelected(true);
            selections.add(draw.getRepresents());
        }
	}
	
//	****************************************************************************	

	@Override
	public void unSelectAll() 
	{
		ArrayList<Object> selections = this.view.getController().getSelection();
        
		ListIterator<Draw> pts = pointsDrawList.listIterator();
        while(pts.hasNext())
        {
        	Draw draw = pts.next();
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
		return VertexComposer.VERTEX_COMPOSER;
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
        IPoint3d pt;
        PlanarSubdivision plnSub = geoModel.getDataStructure().getPlanarSubdivision();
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

//	****************************************************************************	
	
	/**
	 * @return the pointsDrawList
	 */
	public ArrayList<Draw> getPointsDrawList() {
		return pointsDrawList;
	}
	
//  ****************************************************************************
}