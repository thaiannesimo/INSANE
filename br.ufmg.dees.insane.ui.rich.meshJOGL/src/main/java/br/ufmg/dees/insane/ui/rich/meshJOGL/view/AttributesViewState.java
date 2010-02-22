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

package br.ufmg.dees.insane.ui.rich.meshJOGL.view;

import java.io.Serializable;

import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.ElementLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.PreDisplacementsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.ReleasesVisualizable;
import br.ufmg.dees.insane.commons.visualizable.RestraintsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.SpringsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.drawingAreaJOGL.view.ViewStateJOGL;

/**
 * A class representing the state of the model.
 * @author Vilela, Carlos Henrique Belem
 * @since 31 July 2009
 */
public class AttributesViewState extends ViewStateJOGL implements Serializable {

	private VertexVisualizable vertexVisualizable = new VertexVisualizable();
	private EdgeVisualizable edgeVisualizable = new EdgeVisualizable();
	private ElementLoadVisualizable elementLoadVisualizable = new ElementLoadVisualizable();
	private NodalLoadVisualizable nodalLoadVisualizable = new NodalLoadVisualizable();
	private RestraintsVisualizable restraintsVisualizable = new RestraintsVisualizable();
	private ReleasesVisualizable releasesVisualizable = new ReleasesVisualizable();
	private SpringsVisualizable springsVisualizable = new SpringsVisualizable();
	private PreDisplacementsVisualizable preDispVisualizable = new PreDisplacementsVisualizable();
 
	/**
	 * Comment for <code>serialVersionUID</code>.
	 */
	private static final long serialVersionUID = 1L;
	
    /**
     * The class constructor.
     */
    public AttributesViewState() {
        setSnap(false);
        setGrid(false);
		super.setAxisMarkSize(0.5);
		super.setAxisAtBaricenter(true);
		super.setAxisXPosition(0.0);
		super.setAxisYPosition(0.0);
		super.setAxisZPosition(0.0);
    }

	/**
	 * Return the vertexVisualizable.
	 * @return the vertexVisualizable
	 */
	public VertexVisualizable getVertexVisualizable() {
		return vertexVisualizable;
	}

	/**
	 * @param vertexVisualizable the vertexVisualizable to set
	 */
	public void setVertexVisualizable(VertexVisualizable vertexVisualizable) {
		this.vertexVisualizable = vertexVisualizable;
	}

	/**
	 * Return the edgeVisualizable.
	 * @return the edgeVisualizable
	 */
	public EdgeVisualizable getEdgeVisualizable() {
		return edgeVisualizable;
	}

	/**
	 * @param edgeVisualizable the edgeVisualizable to set
	 */
	public void setEdgeVisualizable(EdgeVisualizable edgeVisualizable) {
		this.edgeVisualizable = edgeVisualizable;
	}

	/**
	 * Return the elementLoadVisualizable.
	 * @return the elementLoadVisualizable
	 */
	public ElementLoadVisualizable getElementLoadVisualizable() {
		return elementLoadVisualizable;
	}

	/**
	 * @param elementLoadVisualizable the elementLoadVisualizable to set
	 */
	public void setElementLoadVisualizable(ElementLoadVisualizable elementLoadVisualizable) {
		this.elementLoadVisualizable = elementLoadVisualizable;
	}

	/**
	 * Return the nodalLoadVisualizable.
	 * @return the nodalLoadVisualizable
	 */
	public NodalLoadVisualizable getNodalLoadVisualizable() {
		return nodalLoadVisualizable;
	}

	/**
	 * @param nodalLoadVisualizable the nodalLoadVisualizable to set
	 */
	public void setNodalLoadVisualizable(NodalLoadVisualizable nodalLoadVisualizable) {
		this.nodalLoadVisualizable = nodalLoadVisualizable;
	}

	/**
	 * Return the restraintsVisualizable.
	 * @return the restraintsVisualizable
	 */
	public RestraintsVisualizable getRestraintsVisualizable() {
		return restraintsVisualizable;
	}

	/**
	 * @param restraintsVisualizable the restraintsVisualizable to set
	 */
	public void setRestraintsVisualizable(RestraintsVisualizable restraintsVisualizable) {
		this.restraintsVisualizable = restraintsVisualizable;
	}

	/**
	 * Return the releasesVisualizable.
	 * @return the releasesVisualizable
	 */
	public ReleasesVisualizable getReleasesVisualizable() {
		return releasesVisualizable;
	}

	/**
	 * @param releasesVisualizable the releasesVisualizable to set
	 */
	public void setReleasesVisualizable(ReleasesVisualizable releasesVisualizable) {
		this.releasesVisualizable = releasesVisualizable;
	}

	/**
	 * Return the springsVisualizable.
	 * @return the springsVisualizable
	 */
	public SpringsVisualizable getSpringsVisualizable() {
		return springsVisualizable;
	}

	/**
	 * @param springsVisualizable the springsVisualizable to set
	 */
	public void setSpringsVisualizable(SpringsVisualizable springsVisualizable) {
		this.springsVisualizable = springsVisualizable;
	}

	/**
	 * Return the preDispVisualizable.
	 * @return the preDispVisualizable
	 */
	public PreDisplacementsVisualizable getPreDispVisualizable() {
		return preDispVisualizable;
	}

	/**
	 * @param preDispVisualizable the preDispVisualizable to set
	 */
	public void setPreDispVisualizable(PreDisplacementsVisualizable preDispVisualizable) {
		this.preDispVisualizable = preDispVisualizable;
	}

}
