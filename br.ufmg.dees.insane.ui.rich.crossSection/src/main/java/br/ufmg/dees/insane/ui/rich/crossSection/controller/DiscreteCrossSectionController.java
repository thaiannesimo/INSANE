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
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D.Double;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.media.opengl.GL;
import javax.media.opengl.GLAutoDrawable;

import br.ufmg.dees.insane.drawingAreaJOGL.controller.Composable;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionView;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * The controller for the {@link InternalInterfaceDiscreteCrossSection} .
 * @author debora cordeiro
 * @since 2008
 *
 */
public class DiscreteCrossSectionController extends ControllerJOGL {

	private DiscreteCrossSectionView view;

	private DiscreteCrossSectionModel model;
	
	private DiscretizationComposer discretizationComposer;
	
	private CentroidComposer centroidComposer;
	
	private MaterialPointComposer materialPointComposer;
	
	private GLAutoDrawable drawable;
	
	/**
	 * The Constructor method for this class.
	 * @param vs the {@link DiscreteCrossSectionView}
   	 */ 
	public DiscreteCrossSectionController(DiscreteCrossSectionView vs) {
		this.view = vs;

	}
	/** {@inheritDoc} */
	@Override
	public void add(Object obj) {
		// TODO Auto-generated method stub

	}
	
	/** {@inheritDoc} */
	@Override
	public void compose() {

		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			if (composable.getVisualizable().isOn()) {
				composable.compose();
			}
		}

	}
	
	/** {@inheritDoc} */
	@Override
	public boolean contains(IPoint3d po) {
		// TODO Auto-generated method stub
		return false;
	}
	
	/** {@inheritDoc} */
	@Override
	public void display(GLAutoDrawable drawable) {
		this.drawable = drawable;
		GL gl = drawable.getGL();

		/* clear all pixels  */
		gl.glClear(GL.GL_COLOR_BUFFER_BIT);
		gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
		gl.glDepthFunc(GL.GL_LEQUAL);
		gl.glEnable(GL.GL_DEPTH_TEST);

		Iterator<Composable> it = this.getComposers().iterator();
		while (it.hasNext()) {
			Composable composable = it.next();
			if (composable.getVisualizable().isOn()) {
				composable.display(drawable);
			}
		}

		if (((DiscreteCrossSectionViewState) this.view.getViewStateJOGL()).isLimitsHasChanged()) {
			((DiscreteCrossSectionViewState) this.view.getViewStateJOGL()).setLimitsHasChanged(false);
			double dimX = this.view.getViewStateJOGL().getLimits()[3];
			double dimY = this.view.getViewStateJOGL().getLimits()[4];
			double dimZ = this.view.getViewStateJOGL().getLimits()[5];

			this.view.getDrawingAreaJOGL().setLimits(dimX, dimY, dimZ);
			this.view.getDrawingAreaJOGL().init(drawable);

		}
	}
	
	/** {@inheritDoc} */
	@Override
	public void fit() {
		// TODO Auto-generated method stub

	}
	
	/** {@inheritDoc} */
	@Override
	public Object get(Point2D po) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public ArrayList<Object> getSelection() {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public void init() {
		discretizationComposer = new DiscretizationComposer(view, this.model);
		this.getComposers().add(discretizationComposer);
				
		materialPointComposer = new MaterialPointComposer(view, this.model);
		this.getComposers().add(materialPointComposer);
		
		centroidComposer = new CentroidComposer(view, model);
		this.getComposers().add(centroidComposer);
		
		
		
	}
	
	/** {@inheritDoc} */
	@Override
	public boolean isSelected() {
		// TODO Auto-generated method stub
		return false;
	}
	
	/** {@inheritDoc} */
	@Override
	public Point pick(Point p) {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public void remove(Object obj) {
		// TODO Auto-generated method stub

	}
	/** {@inheritDoc} */
	@Override
	public void removeAll() {
		// TODO Auto-generated method stub

	}
	
	/** {@inheritDoc} */
	@Override
	public List removeSelection() {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public void selectAll() {
		// TODO Auto-generated method stub

	}

	/**
	 * @return the view
	 */
	@Override
	public DiscreteCrossSectionView getView() {
		return view;
	}

	/**
	 * @param view the view to set
	 */
	public void setView(DiscreteCrossSectionView view) {
		this.view = view;
	}

	/**
	 * @return the model
	 */
	public DiscreteCrossSectionModel getModel() {
		return model;
	}

	/**
	 * @param model the model to set
	 */
	public void setModel(DiscreteCrossSectionModel model) {
		this.model = model;
	}

	/**
	 * @return the discretizationComposer
	 */
	public DiscretizationComposer getDiscretizationComposer() {
		return discretizationComposer;
	}

	/**
	 * @param discretizationComposer the discretizationComposer to set
	 */
	public void setDiscretizationComposer(DiscretizationComposer discretizationComposer) {
		this.discretizationComposer = discretizationComposer;
	}


	/**
	 * @return the materialPointComposer
	 */
	public MaterialPointComposer getMaterialPointComposer() {
		return materialPointComposer;
	}

	/**
	 * @param materialPointComposer the materialPointComposer to set
	 */
	public void setMaterialPointComposer(MaterialPointComposer materialPointComposer) {
		this.materialPointComposer = materialPointComposer;
	}
		
	/**
	 * @return the drawable
	 */
	public GLAutoDrawable getDrawable() {
		return drawable;
	}

	/**
	 * @param drawable the drawable to set
	 */
	public void setDrawable(GLAutoDrawable drawable) {
		this.drawable = drawable;
	}

	/** {@inheritDoc} */
	@Override
	public Vertex computeBarycenter() {
		// TODO Auto-generated method stub
		return null;
	}
	
	/** {@inheritDoc} */
	@Override
	public Double findMinMax() {
		// TODO Auto-generated method stub
		return null;
	}
	
}
