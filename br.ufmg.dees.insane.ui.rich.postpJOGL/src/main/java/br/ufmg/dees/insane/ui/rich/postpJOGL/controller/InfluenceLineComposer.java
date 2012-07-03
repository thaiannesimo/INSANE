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
package br.ufmg.dees.insane.ui.rich.postpJOGL.controller;

import java.awt.Color;
import java.awt.Point;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Locale;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;
import javax.media.opengl.glu.GLU;
import javax.media.opengl.glu.GLUtessellator;

import com.sun.opengl.util.GLUT;
import com.sun.xml.internal.bind.v2.runtime.unmarshaller.XsiNilLoader.Array;

import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.commons.visualizable.Visualizable;
import br.ufmg.dees.insane.drawJOGL.DiagramDraw;
import br.ufmg.dees.insane.drawJOGL.Draw;
import br.ufmg.dees.insane.drawJOGL.LineDraw;
import br.ufmg.dees.insane.drawJOGL.TessellatorCallBackFunction;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.PlanarSubdivision;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.InfluenceLineVisualizable;
import br.ufmg.dees.insane.ui.rich.postpJOGL.view.PostpViewStateJOGL;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.plotModel.ISequence;

/**
 * The class compose the element values.
 * @author Samuel Silva Penna
 * @since October 2007
 */
public class InfluenceLineComposer implements Composable {

	private IViewJOGL view;
	private ArrayList<Draw> diagramDraw = new ArrayList<Draw>();
	private ArrayList<Draw> lineDraw = new ArrayList<Draw>();
	private HalfEdgeDataStructure modelFemMesh;
	private InfluenceLineVisualizable influenceLineVisualizable;
	private PostpModel postpModel;
	public static final String DIAGRAM_COMPOSER = "DIAGRAM_COMPOSER";

	/*Jogl Variables*/
	private int startList;
	private GLU glu;
	private GLUT glut = new GLUT();
	
	/**
	 * The Constructor method for this class.
	 */
	public InfluenceLineComposer() {

	}

	/**
	 * The Constructor method for this class.
	 * @param view The view.
	 * @param model The model
	 */
	public InfluenceLineComposer(IViewJOGL view, HalfEdgeDataStructure model, PostpModel postpModel) {
		this.view = view;
		this.modelFemMesh = model;
		this.postpModel = postpModel;
		this.influenceLineVisualizable = ((PostpViewStateJOGL) view.getViewStateJOGL()).getInfluenceLineViewState();
	}

	/** {@inheritDoc} */
	public void compose() {
		if (influenceLineVisualizable.isDiagramOnOff() && !this.view.getViewStateJOGL().isInAction()) {
			influenceLineCompose();
		}
	}

	/**
	 * The method compose the diagrams.
	 */
	private void influenceLineCompose() {
		diagramDraw = new ArrayList<Draw>();
				
		String element = "1";
		double xs = 2.5;
		double ys = 0.0;
		
		
		for (int k = 0; k < influenceLineVisualizable.getKeyValues().size(); k++) {
			String key = influenceLineVisualizable.getKeyValues().get(k);
			
			ISequence[] influenceLine = null;
			StepPostp stepAux = (StepPostp) postpModel.getModelList().get(0);
			
			String[] loadingPath = (String[])stepAux.getModel().getValue("LoadingPath");
			
			influenceLine = new ISequence[loadingPath.length*influenceLineVisualizable.getKeyValues().size()];
			for(int i=0;i<influenceLine.length;i++){
				influenceLine[i] = new ISequence();
			}
			
			for (int i = 0; i < postpModel.getModelList().size(); i++) {
				StepPostp step = (StepPostp) postpModel.getModelList().get(i);

				String elm = (String) step.getModel().getValue("CurrentPath-Element");
				double x = (Double) step.getModel().getValue("CurrentPath-LoadingCoord");
				
				LinkedList<PlanarSubdivision> solids = step.getModel().getSolidList();
				
				PlanarSubdivision currentSolid = this.getSolid(solids, element);
				ISequence diagram = ((ISequence) currentSolid.getValue(key));
				
				PlanarSubdivision solidAux = this.getSolid(solids, elm);
				int index = this.getIndexOf(loadingPath,solidAux.getId());
				
				for (int j = 0; j < diagram.getPointsList().size(); j++) {
					IPoint3d p = diagram.getPointsList().get(j);
					if (Math.abs(p.getX() - xs) < 0.0001) {
						ys = p.getY();
						IPoint3d newP = new IPoint3d(x, ys, 0.0);
						influenceLine[index].add(newP);
					}
				}
				
				
				
			}

			for(int i=0;i<loadingPath.length;i++){
				String solidLabel = loadingPath[i];
				PlanarSubdivision solid = stepAux.getModel().getSolid(solidLabel);
				Vertex vi = solid.getVertexList().getFirst();
				Vertex vf = solid.getVertexList().getLast();
				
				LineDraw line = new LineDraw(vi.getCoords(), vf.getCoords(), this.view,solid);
				lineDraw.add(line);
				
				Color color = influenceLineVisualizable.getColorsMap().get(key);
				DiagramDraw draw = new DiagramDraw((ArrayList<IPoint3d>) influenceLine[i].getPointsList(), vi.getCoords(), vf.getCoords(), this.view);
				draw.setWidth(influenceLineVisualizable.getWidth());
				draw.setColor(color);
				draw.setLineOnOff(influenceLineVisualizable.isLineOn());
				draw.setFillOnOff(influenceLineVisualizable.isFillOn());
				draw.setPixelSize(influenceLineVisualizable.getDiagramSize());
				draw.setRepresents(influenceLine);
				double maxAbsValue = 0.0;
				if (!key.equals("DeformedShape")) {
					maxAbsValue = findMaxAbsValue(influenceLine);
				}
				draw.setFactor(maxAbsValue);
				draw.setRotationMatrix((IMatrix) solid.getValue("RotationMatrix"));
				diagramDraw.add(draw);
			}
			
		}
		
		
		
		
		
	}
	
	/**Returns an specified solid from a list passed as parameter
	 * @param solids passed list
	 * @param label id of the specified solid
	 * @return the specified solid
	 */
	private PlanarSubdivision getSolid(LinkedList<PlanarSubdivision> solids, String label){
		PlanarSubdivision aux = null;
		for(int i=0;i<solids.size();i++){
			PlanarSubdivision s = solids.get(i);
			if(s.getId().equals(label)){
				aux = s;
				break;
			}
		}
		return aux;
	}
	
	/**Returns an specified solid from a list passed as parameter
	 * @param solids passed list
	 * @param label id of the specified solid
	 * @return the specified solid
	 */
	private int getIndexOf(String[] list, String label){
		int index = 0;
		for(int i=0;i<list.length;i++){
			String s = list[i];
			if(s.equals(label)){
				index = i;
				break;
			}
		}
		return index;
	}
	
	
	/**
	 * Find min and max of a specified diagram.
	 * @param key The label of the value of the diagram.
	 * @return the max and min values.
	 */
	private double findMaxAbsValue(ISequence[] seqList) {
		double maxAbsValue = 0.0;
		double max = Math.abs(((ISequence) seqList[0]).getMax());
		double min = Math.abs(((ISequence) seqList[0]).getMin());
		
		for(int i=0;i<seqList.length;i++){
			ISequence aux = seqList[i];
			ArrayList<IPoint3d> pointsList = (ArrayList<IPoint3d>)aux.getPointsList();
			for(int j=0;j<pointsList.size();j++){
				IPoint3d p = pointsList.get(j);
				double fmax = Math.abs(p.getY());
				double fmin = Math.abs(p.getY());
				if (fmax > max) {
					max = fmax;
				}
				if (fmin < min) {
					min = fmin;
				}
				
			}
		}
		
	
		if (max >= min) {
			maxAbsValue = max;
		}
		if (min >= max) {
			maxAbsValue = min;
		}

		return maxAbsValue;
	}
	
	/**
	 * Find min and max of a specified diagram.
	 * @param key The label of the value of the diagram.
	 * @return the max and min values.
	 */
	private double findMaxAbsValue4(String key) {
		double maxAbsValue = 0.0;
		double max = Math.abs(((ISequence) this.modelFemMesh.getSolidList().get(0).getValue(key)).getMax());
		
		Iterator<PlanarSubdivision> it = this.modelFemMesh.getSolidList().iterator();
		while (it.hasNext()) {
			PlanarSubdivision solid = it.next();
			ISequence seq = ((ISequence) solid.getValue(key));
			for (int j = 0; j < seq.getPointsList().size(); j++) {
				double y = Math.abs(seq.getPointsList().get(j).getY());
				if (y > max) {
					max = y;
				}
			}

		}

		maxAbsValue = max;
		return maxAbsValue;
	}
	
	/**
	 * Find min and max of a specified diagram.
	 * @param key The label of the value of the diagram.
	 * @return the max and min values.
	 */
	private double findMaxAbsValue2(String key) {
		double maxAbsValue = 0.0;
		double max = Math.abs(((ISequence) this.modelFemMesh.getSolidList().get(0).getValue(key)).getMax());
		
		Iterator<PlanarSubdivision> it = this.modelFemMesh.getSolidList().iterator();
		while (it.hasNext()) {
			PlanarSubdivision solid = it.next();
			ISequence seq = ((ISequence) solid.getValue(key));
			for (int j = 0; j < seq.getPointsList().size(); j++) {
				double y = Math.abs(seq.getPointsList().get(j).getY());
				if (y > max) {
					max = y;
				}
			}

		}

		maxAbsValue = max;
		return maxAbsValue;
	}
	
	/**
	 * Find min and max of a specified diagram.
	 * @param key The label of the value of the diagram.
	 * @return the max and min values.
	 */
	private double findMaxAbsValue3(String key) {
		double maxAbsValue = 0.0;
		double max = Math.abs(((ISequence) this.modelFemMesh.getSolidList().get(0).getValue(key)).getMax());
		double min = Math.abs(((ISequence) this.modelFemMesh.getSolidList().get(0).getValue(key)).getMin());
		Iterator<PlanarSubdivision> it = this.modelFemMesh.getSolidList().iterator();
		while (it.hasNext()) {
			PlanarSubdivision solid = it.next();
			double fmax = Math.abs(((ISequence) solid.getValue(key)).getMax());
			double fmin = Math.abs(((ISequence) solid.getValue(key)).getMin());
			if (fmax > max) {
				max = fmax;
			}
			if (fmin > max) {
				max = fmin;
			}
		}

		return max;
	}

	/** {@inheritDoc} */
	public void display(GLAutoDrawable dr) {
		if (influenceLineVisualizable.isDiagramOnOff() && !this.view.getViewStateJOGL().isInAction()) {
			diagramDraw(dr);
		}
	}

	/**
	 * The Method draws the element values.
	 * @param dr The jogl drawable.
	 */
	private void diagramDraw(GLAutoDrawable dr) {
		GL gl = dr.getGL();
		if (influenceLineVisualizable.isDiagramOnOff() && !this.view.getViewStateJOGL().isInAction()) {
			Iterator<Draw> it = diagramDraw.iterator();
			while (it.hasNext()) {
				Draw draw = it.next();
				draw.draw(gl);
			}
		}
		
		LineDraw draw;
		ListIterator<Draw> sts = lineDraw.listIterator();
		while (sts.hasNext()) {
			draw = (LineDraw)sts.next();
			EdgeVisualizable edgeVisualizable = this.view.getViewStateJOGL().getEdgeVisualizable();
			draw.setColor(edgeVisualizable.getColor());
			((LineDraw) draw).setWidth(edgeVisualizable.getWidth());
			((LineDraw) draw).setIntensity(edgeVisualizable.getIntensity());
			((LineDraw) draw).setBlend(edgeVisualizable.isBlend());
			draw.draw(gl);
		}
		
	}
	
	/**
	 * The method draws the faces.
	 * @param dr the jogl drawable.
	 */
	public void diagramDrawT(GLAutoDrawable dr) {
		GL gl = dr.getGL();
		float[] colorsB = new float[3];

		glu = new GLU();
		TessellatorCallBackFunction tessCallback = new TessellatorCallBackFunction(gl);
		gl.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
		startList = gl.glGenLists(diagramDraw.size());
		GLUtessellator tobj;

		for (int i = 0; i < diagramDraw.size(); i++) {
			tobj = glu.gluNewTess();
			DiagramDraw fD = (DiagramDraw) diagramDraw.get(i);
			//Face f = (Face) fD.getRepresents();

			

			ArrayList<IPoint3d> pointsList = fD.getPoints();
			LinkedList<double[]> coordsList = new LinkedList<double[]>();
			double[] temp = new double[3];
			temp[0] = fD.getVi().getX();
			temp[1] = fD.getVi().getY();
			temp[2] = fD.getVi().getZ();
			coordsList.add(temp);
			for (int j = 0; j < pointsList.size(); j++) {
				IPoint3d p = fD.toGlobal(pointsList.get(j));
				temp = new double[3];
				temp[0] = p.getX();
				temp[1] = p.getY();
				temp[2] = p.getZ();

				coordsList.add(temp);
			}
			temp = new double[3];
			temp[0] = fD.getVf().getX();
			temp[1] = fD.getVf().getY();
			temp[2] = fD.getVf().getZ();
			coordsList.add(temp);

			glu.gluTessCallback(tobj, GLU.GLU_TESS_VERTEX, tessCallback); // glVertex3dv);
			glu.gluTessCallback(tobj, GLU.GLU_TESS_BEGIN, tessCallback); // beginCallback);
			glu.gluTessCallback(tobj, GLU.GLU_TESS_END, tessCallback); // endCallback);
			glu.gluTessCallback(tobj, GLU.GLU_TESS_ERROR, tessCallback); // errorCallback);
			glu.gluTessCallback(tobj, GLU.GLU_TESS_COMBINE, tessCallback); // combineCallback);

			glu.gluTessProperty(tobj, GLU.GLU_TESS_WINDING_ABS_GEQ_TWO, GLU.GLU_TESS_WINDING_ODD);

			gl.glNewList(startList + i, GL.GL_COMPILE);
			gl.glShadeModel(GL.GL_FLAT);

			// start the face
			glu.gluTessBeginPolygon(tobj, null);

			// draw the outer contour
			glu.gluTessBeginContour(tobj);
			for (int a = 0; a < coordsList.size(); a++) {
				glu.gluTessVertex(tobj, coordsList.get(a), 0, coordsList.get(a));
			}
			glu.gluTessEndContour(tobj);

			// finish the face
			glu.gluTessEndPolygon(tobj);
			gl.glEndList();
			glu.gluDeleteTess(tobj);

			fD.getColor().getRGBColorComponents(colorsB);

			gl.glColor3f(colorsB[0], colorsB[1], colorsB[2]);
			gl.glCallList(startList + i);
			gl.glFlush();

		}
	}

	/** {@inheritDoc} */
	public void select(Point p) {

	}

	/** {@inheritDoc} */
	public void select(IPoint3d p) {
		// TODO Auto-generated method stub
	}
	
	/** {@inheritDoc} */
	public void selectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public String getLabel() {
		return InfluenceLineComposer.DIAGRAM_COMPOSER;
	}

	/** {@inheritDoc} */
	public boolean contains(IPoint3d arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	/** {@inheritDoc} */
	public void deSelectAll() {
		// TODO Auto-generated method stub

	}

	/** {@inheritDoc} */
	public Visualizable getVisualizable() {
		// TODO Auto-generated method stub
		return influenceLineVisualizable;
	}

	/** {@inheritDoc} */
	public void setVisualizable(Visualizable visualizable) {
		this.influenceLineVisualizable = (InfluenceLineVisualizable) visualizable;

	}

	/** {@inheritDoc} */
	public boolean isOn() {
		return this.influenceLineVisualizable.isOn();
	}

	/** {@inheritDoc} */
	public void setIsOn(boolean isOn) {
		this.influenceLineVisualizable.setIsOn(isOn);
	}

	/** {@inheritDoc} */
	public void unSelectAll() {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	public void removeAll() {
		// TODO Auto-generated method stub
	}
	
	/** {@inheritDoc} */
	public HalfEdgeDataStructure getDataStructure() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		// TODO Auto-generated method stub
	}

}
