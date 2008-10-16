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
package br.ufmg.dees.insane.ui.rich.crossSection.view;

import java.awt.Color;
import java.io.Serializable;

import br.ufmg.dees.insane.drawingAreaJOGL.view.ViewStateJOGL;

/**
 * @author deboracordeiro
 *
 */
public class DiscreteCrossSectionViewState extends ViewStateJOGL implements Serializable {

	 private MaterialPointVisualizable matPVisualizable = new MaterialPointVisualizable();
	 
		/**
		 * Comment for <code>serialVersionUID</code>
		 */
		private static final long serialVersionUID = 1L;
		
	    /**
	     * The class constructor 
	     */
	    public DiscreteCrossSectionViewState() {   
	        bgcolor = Color.BLACK;
	        gridColor = Color.GRAY;
	        setGridIncrements(0.5,0.5);
	        setSnap(false);
	        setGrid(false);
	    }

		/**
		 * @return the matPVisualizable
		 */
		public MaterialPointVisualizable getMatPVisualizable() {
			return matPVisualizable;
		}

		/**
		 * @param matPVisualizable the matPVisualizable to set
		 */
		public void setMatPVisualizable(MaterialPointVisualizable matPVisualizable) {
			this.matPVisualizable = matPVisualizable;
		}
}
