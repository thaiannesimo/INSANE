package br.ufmg.dees.insane.ui.rich.mesh.controller;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.LineDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.element.MeshElement;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * The edges composer for the geometric model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 03/10/2007
 * @version 05/10/2007
 */

//  ****************************************************************************

public class ElementsComposer implements Composable{
	
	private IView view;
	private MeshPrepModel meshPrepModel;
	private ArrayList<Draw> linesDrawList;
	private boolean isOn = true;
	private EdgeVisualizable edgeViewState;
	public static final String ELEMENTS_COMPOSER = "ELEMENTS_COMPOSER";
	
//	****************************************************************************	
	
    /** The default constructor. */
	public ElementsComposer() {}
	
//	****************************************************************************
	
	/** This constructor receives the view and the femModel. */ 
	public ElementsComposer(IView view, MeshPrepModel mdl)
	{
		this.view = view;
		this.meshPrepModel = mdl;
        this.edgeViewState = ((PrepViewState)view.getViewState()).getEdgeVisualizable();
	}
	
//	****************************************************************************
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#compose()
	 */
	public void compose() 
	{
        linesDrawList   = new ArrayList<Draw>();
        
        ListIterator<MeshElement> itr_elem = meshPrepModel.getElementsList().listIterator();
        while (itr_elem.hasNext())
        {
        	MeshElement elem = itr_elem.next();
        	if(!this.edgeViewState.getInvisibleList().contains(elem))
        	{
        		LineDraw lnDraw = new LineDraw(elem.getNode(0).getPoint(),elem.getNode(1).getPoint(),this.view, elem);  
        		lnDraw.setColor(this.edgeViewState.getColor());
        		lnDraw.setWidth(1f);
        		linesDrawList.add(lnDraw);  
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
		
        //Draw the Lines
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        ListIterator<Draw> lns = linesDrawList.listIterator();
        while(lns.hasNext())
        {
        	LineDraw drawLine = (LineDraw)lns.next();
        	MeshElement elem = (MeshElement)drawLine.getRepresents();

            drawLine.setLabelOn(false);
            drawLine.setColor(this.edgeViewState.getColor());
            drawLine.setWidth(this.edgeViewState.getWidth());
            drawLine.draw(g);
            
            if (this.edgeViewState.isLabelOn())
            {
                g.setColor(this.edgeViewState.getLabelColor());
                label = new StringDraw();
                label.setString(elem.getLabel());
                label.setFontSize(edgeViewState.getLabelSize());
                Point pv1 = InquiryView.getPointTransformed(this.view,elem.getNode(0).getPoint());
                Point pv2 = InquiryView.getPointTransformed(this.view,elem.getNode(1).getPoint());
                Point pc = new Point( ((pv2.x + pv1.x)/ 2), ((pv2.y + pv1.y)/ 2) );
                label.setCentre(pc);
                label.setLocation(new Point(pc.x+10, pc.y-5));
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
		return ElementsComposer.ELEMENTS_COMPOSER;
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

//  ****************************************************************************
}