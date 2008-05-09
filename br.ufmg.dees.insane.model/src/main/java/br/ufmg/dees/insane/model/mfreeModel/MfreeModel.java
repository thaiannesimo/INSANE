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

package br.ufmg.dees.insane.model.mfreeModel;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;

/**
 * A class representing a Mesh Free model.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified April 2008
 * @see MfreeNode
 * @see Element
 * @see AnalysisModel
 * @see ContinuousPointModel
 * @see Shape
 * @see Degeneration
 * @see ProblemDriver 
 * @see MaterialMedia
 **/

public class MfreeModel extends FemModel {
	
	private static final long serialVersionUID = 1L;
	
	/** This MfreeModel's Nodes list. */
	private final ArrayList<MfreeNode> nodes = new ArrayList<MfreeNode>();

	/**
	 * @return the nodes
	 */
	public ArrayList<MfreeNode> getNodes() {
		return nodes;
	}

}
