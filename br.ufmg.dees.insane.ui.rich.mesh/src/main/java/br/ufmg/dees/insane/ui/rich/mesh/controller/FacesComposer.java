package br.ufmg.dees.insane.ui.rich.mesh.controller;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.draw.AreaGPDraw;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.HoleGPDraw;
import br.ufmg.dees.insane.draw.StringDraw;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.model.prep.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.ui.rich.mesh.view.MeshView;
import br.ufmg.dees.insane.ui.rich.mesh.view.MeshViewState;
import br.ufmg.dees.insane.ui.rich.mesh.view.command.auxiliar.FaceTools;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * The edges composer for the geometric model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 03/10/2007
 * @version 05/10/2007
 */

//  ****************************************************************************

public class FacesComposer implements Composable{
	
	private IView view;
	private MeshPrepModel meshModel;
	private ArrayList<Draw> facesDrawList;
    private ArrayList<Draw> holesDrawList;
	private boolean isOn = true;
	private EdgeVisualizable edgeViewState;
	private FaceVisualizable faceViewState;
	public static final String FACES_COMPOSER = "FACES_COMPOSER";
	
//	****************************************************************************	
	
    /** The default constructor. */
	public FacesComposer() {}
	
//	****************************************************************************
	
	/** This constructor receives the view and the meshModel. */ 
	public FacesComposer(IView view, PrepModel mdl)
	{
		this.view = view;
		this.meshModel = (MeshPrepModel)mdl;
        this.facesDrawList  = new ArrayList<Draw>();
        this.holesDrawList  = new ArrayList<Draw>();
        this.edgeViewState = ((MeshViewState)view.getViewState()).getEdgeVisualizable();
        this.faceViewState = ((MeshViewState)view.getViewState()).getFaceVisualizable();
	}
	
//	****************************************************************************
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#compose()
	 */
	public void compose() 
	{
		PlanarSubdivision plnSub = meshModel.getDataStructure().getPlanarSubdivision();
		
		facesDrawList = new ArrayList<Draw>();
		holesDrawList = new ArrayList<Draw>();

		Face face;
		ListIterator<Face> itr_face = plnSub.getFaceList().listIterator();
		while (itr_face.hasNext())
		{
			face = itr_face.next();

			if(!this.faceViewState.getInvisibleList().contains(face))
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
	
//	****************************************************************************

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#draw(java.awt.Graphics2D)
	 */
	public void draw(Graphics2D g) 
	{
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Face face;
        
        ListIterator<Draw> fcs = facesDrawList.listIterator();
        while(fcs.hasNext())
        {
        	AreaGPDraw areaDraw = (AreaGPDraw)fcs.next();
            face = (Face)areaDraw.getRepresents();
            
            areaDraw.setFaceColor(edgeViewState.getColor());
            areaDraw.setFillColor(faceViewState.getColor());
            areaDraw.setLineWidth(0.0f);

            if(faceViewState.getFillType() == "NONE")
            {
                areaDraw.setFillType((byte)1);
                areaDraw.setLineWidth(edgeViewState.getWidth());
                areaDraw.setFaceColor(faceViewState.getLabelColor());
            }
            if(faceViewState.getFillType() == "TRANSPARENT")
            {
                areaDraw.setFillType((byte)2);
                areaDraw.setIntensity(faceViewState.getIntensity());
            }
            if(faceViewState.getFillType() == "OPAQUE")
            {
                areaDraw.setFillType((byte)3);
            }

            areaDraw.draw(g);

            if (this.faceViewState.isLabelOn())
            {
                g.setColor(this.faceViewState.getLabelColor());
                StringDraw label = new StringDraw();
                label.setString(face.getId());
                label.setFontSize(faceViewState.getLabelSize());
                Point pc = FaceTools.getCenterFace(view, face);
                label.setCentre(pc);
                label.setLocation(new Point(pc.x, pc.y));
                Draw drawLbl = label;
                drawLbl.draw(g);
            }
        }

        //----------------------------------------------------------------------
        //Drawing the holes
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        ListIterator<Draw> hls = holesDrawList.listIterator();
        while(hls.hasNext())
        {
        	HoleGPDraw drawHole = (HoleGPDraw)hls.next();
            drawHole.draw(g);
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
        
        if (faceViewState.isSelectable())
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

//	****************************************************************************
		
	/** */
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.commons.controller.Composable#selectAll(java.util.ArrayList)
	 */
	public void selectAll() 
	{ 
        ArrayList<Object> selections = this.view.getController().getSelection();
        
        ListIterator<Draw> it_fcs = facesDrawList.listIterator();
        while(it_fcs.hasNext())
        {
        	Draw draw = it_fcs.next();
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
		return FacesComposer.FACES_COMPOSER;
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
	 * @return the facesDrawList
	 */
	public ArrayList<Draw> getFacesDrawList() {
		return facesDrawList;
	}

	/**
	 * @return the holesDrawList
	 */
	public ArrayList<Draw> getHolesDrawList() {
		return holesDrawList;
	}
	
//  ****************************************************************************
}