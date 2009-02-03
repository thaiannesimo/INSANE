/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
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
 */
package br.ufmg.dees.insane.ui.rich.crossSection.controller;

import java.awt.Point;
import java.util.ArrayList;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.FaceDraw;
import br.ufmg.dees.insane.drawJOGL.LineDraw;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionViewState;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscretizationVisualizable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.sun.opengl.util.GLUT;

	/**
	 * @author deboracordeiro
	 * @since 2008	 
	 */
public class DiscretizationComposer implements Composable {
	

	private ArrayList<FaceDraw> faceList;
	private ArrayList<LineDraw> lineList;
	private DiscretizationVisualizable discretizationVisualizable;
	private DiscreteCrossSectionModel discreteCrossSection;
	private DrawingAreaJOGL da;
	private IViewJOGL view;
	private GLUT glut = new GLUT();

	/**
	 * The Constructor method for this class.
	 * @param view the view
	 * @param discreteCrossSection the discrete cross section model
	 */
	public DiscretizationComposer(IViewJOGL view, DiscreteCrossSectionModel discreteCrossSection) {
		this.discretizationVisualizable = ((DiscreteCrossSectionViewState) view.getViewStateJOGL()).getDiscretizationVisualizable();
		this.discreteCrossSection = discreteCrossSection;
		this.view = view;
		this.da = view.getDrawingAreaJOGL();
	}

	public void compose() {
		HalfEdgeDataStructure dataStructure = discreteCrossSection.getDiscreteDataStructure();
		faceList = new ArrayList<FaceDraw>();
		
		for (int i = 1; i <= dataStructure.getFacesList().size(); i++) {
			FaceDraw fD = new FaceDraw(dataStructure.getVerticesFace(dataStructure.getFace("" + i)), view, dataStructure.getFace("" + i));
			faceList.add(fD);
		}
		
		lineList = new ArrayList<LineDraw>();
		
		for (int j = 1; j <= dataStructure.getEdgesList().size(); j++) {
			LineDraw lD = new LineDraw(dataStructure.getEdge("" + j).getVStart().getCoords(), dataStructure.getEdge("" + j).getVEnd().getCoords());
			lineList.add(lD);
		}
	}

	public boolean contains(IPoint3d p3d) {
		// TODO Auto-generated method stub
		return false;
	}

	public void display(GLAutoDrawable drawable) {
		GL gl = drawable.getGL();
	
		Point p = new Point(view.getDrawingAreaJOGL().getViewPoint());
						
		ArrayList<MaterialPoint> matPointList = discreteCrossSection.getDg().getMaterialPoints();
//		System.out.println("matpolist size  " + matPointList.size());
//		System.out.println("facelist size " + faceList.size());
//		System.out.println("mp " + discreteCrossSection.getDg().getMaterialPoints().size());
		
		for (int l = 0; l < faceList.size(); l++) {
			FaceDraw fD = faceList.get(l);
			//MaterialPoint matP = (MaterialPoint) fD.getRepresents();
			Face face = (Face) fD.getRepresents();
			if (((DiscreteCrossSectionController) this.view.getControllerJOGL()).getSelectedFacesList().contains(face)) {
				fD.setColor(discretizationVisualizable.getColorSelectionB());
				fD.draw(gl);	
			} else {
				if (matPointList.get(l).getMaterial() != null) {
					fD.setColor(discretizationVisualizable.getColorBodyList().get(matPointList.get(l).getMaterial().getLabel()));
					fD.draw(gl);
				} else {
					fD.setColor(discretizationVisualizable.getColorBodyList().get("LinearElasticIsotropic"));
					fD.draw(gl);
				}		
			}	
				double dx = discreteCrossSection.getDg().getMaterialPoint(l).getVolume().getDx();
				double dy = discreteCrossSection.getDg().getMaterialPoint(l).getVolume().getDy();
				
				//Point p = new Point(view.getDrawingAreaJOGL().getViewPoint());		
				
				if (fD.contains(p)) {
					gl.glColor3f(0.0f, 0.0f, 0.0f);
					gl.glRasterPos3d((discreteCrossSection.getDg().getMaterialPoint(l).getPoint().getX() - dx / 3) , (discreteCrossSection.getDg().getMaterialPoint(l).getPoint().getY() - dy / 3), discreteCrossSection.getDg().getMaterialPoint(l).getPoint().getZ());
					glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, "" + (l + 1));	
				}
		}
		
		for (int i = 0; i < lineList.size(); i++) {
			LineDraw lD = lineList.get(i);
			lD.setColor(discretizationVisualizable.getColorLine());
			lD.draw(gl);
//			gl.glRasterPos3d((discreteCrossSection.getDiscreteDataStructure().getEdge("" + i + 1).getVStart().getCoords().getX() + 0.2) , (discreteCrossSection.getDiscreteDataStructure().getEdge("" + i + 1).getVStart().getCoords().getY() + 0.2), (discreteCrossSection.getDiscreteDataStructure().getEdge("" + i + 1).getVEnd().getCoords().getZ() + 0.2));
//			glut.glutBitmapString(GLUT.BITMAP_HELVETICA_10, "" + i + 1);	
		}
		
//		for (int h = 0; h < discreteCrossSection.getDiscreteDataStructure().getFacesList().size(); h++) {
//			PointDraw pd = new PointDraw(discreteCrossSection.getDiscreteDataStructure().getFacesList().get(h).getLoopList().get(0).getHalfEdgeList().get(0).getVertex().getCoords());
//			pd.setSize(5);
//			pd.setColor(Color.GREEN);
//			pd.draw(gl);
//		}
		
		
		
	}

	public String getLabel() {
		// TODO Auto-generated method stub
		return null;
	}

	public Visualizable getVisualizable() {
		return discretizationVisualizable;
	}

	public boolean isOn() {
		return true;
	}

	public void select(Point p) {
		if (discretizationVisualizable.isSelectable()) {
		
			for (int i = 0; i < faceList.size(); i++) {
			FaceDraw draw = faceList.get(i);
				if (draw.contains(p)) {
					((DiscreteCrossSectionController) this.view.getControllerJOGL()).getSelectedFacesList().add((Face) draw.getRepresents());
				}
			}	
		da.display();
		} 
	
	}
	
	public void selectAll() {
		// TODO Auto-generated method stub

	}

	public void setIsOn(boolean isOn) {
		// TODO Auto-generated method stub

	}

	public void setVisualizable(Visualizable visualizable) {
		// TODO Auto-generated method stub

	}

	public void unSelectAll() {
		// TODO Auto-generated method stub

	}

	/**
	 * @return the faceList
	 */
	public ArrayList<FaceDraw> getFaceList() {
		return faceList;
	}

	/**
	 * @param faceList the faceList to set
	 */
	public void setFaceList(ArrayList<FaceDraw> faceList) {
		this.faceList = faceList;
	}

	/**
	 * @return the discretizationVisualizable
	 */
	public DiscretizationVisualizable getDiscretizationVisualizable() {
		return discretizationVisualizable;
	}

	/**
	 * @param discretizationVisualizable the discretizationVisualizable to set
	 */
	public void setDiscretizationVisualizable(DiscretizationVisualizable discretizationVisualizable) {
		this.discretizationVisualizable = discretizationVisualizable;
	}

	/**
	 * @return the discreteCrossSection
	 */
	public DiscreteCrossSectionModel getDiscreteCrossSection() {
		return discreteCrossSection;
	}

	/**
	 * @param discreteCrossSection the discreteCrossSection to set
	 */
	public void setDiscreteCrossSection(DiscreteCrossSectionModel discreteCrossSection) {
		this.discreteCrossSection = discreteCrossSection;
	}

	public void deSelectAll() {
		
	}

	public void removeAll() {
		lineList = new ArrayList<LineDraw>();
		faceList = new ArrayList<FaceDraw>();		
	}

	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		// TODO Auto-generated method stub
		
	}
	
	/**
	 * Gets the crossSection's data structure.
	 * @return this.crossSection.getDataStructure()
	 */
	public HalfEdgeDataStructure getDataStructure() {
		return this.discreteCrossSection.getDiscreteDataStructure();
	}
	

}
