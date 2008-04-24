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
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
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

public class MfreeModel extends FemModel {//Observable implements java.io.Serializable, Model {
	
	private static final long serialVersionUID = 1L;
	
	/** This MfreeModel's Nodes list. */
	private final ArrayList<MfreeNode> nodes = new ArrayList<MfreeNode>();

	/** {@inheritDoc} */
	@Override
	public int getNumberOfNodes() {
		return (nodes.size());
	}

//	/** {@inheritDoc} */
//	//@Override
//	public ArrayList<MfreeNode> getNodesList() {
//		return (nodes);
//	}

	/** {@inheritDoc} */
	@Override
	public MfreeNode getNode(String a) {
		MfreeNode node;
		ListIterator<MfreeNode> nds = nodes.listIterator();
		while (nds.hasNext()) {
			node = nds.next();
			if (node.getLabel().equals(a)) {
				return (node);
			}
		}
		return (null);
	}

	/** {@inheritDoc} */
	@Override
	public MfreeNode getNode(double x, double y) {
		MfreeNode node;
		ListIterator<MfreeNode> nds = nodes.listIterator();
		while (nds.hasNext()) {
			node = nds.next();
			if (node.getPoint().getX() == x && node.getPoint().getY() == y && node.getPoint().getZ() == 0) {
				return (node);
			}
		}
		return (null);
	}

	/** {@inheritDoc} */
	@Override
	public MfreeNode getNode(double x, double y, double z) {
		MfreeNode node;
		ListIterator<MfreeNode> nds = nodes.listIterator();
		while (nds.hasNext()) {
			node = nds.next();
			if (node.getPoint().getX() == x && node.getPoint().getY() == y && node.getPoint().getZ() == z) {
				return (node);
			}
		}
		return (null);
	}

	/** {@inheritDoc} */
	//@Override
	public void add(MfreeNode a) {
		nodes.add(a);
	}

	/** {@inheritDoc} */
	//@Override
	public void remove(MfreeNode a) {
		MfreeNode node;
		ListIterator<MfreeNode> nds = nodes.listIterator();
		while (nds.hasNext()) {
			node = nds.next();
			if (node.getLabel().equals(a.getLabel())) {
				nodes.remove(node);
			}
		}
	}

}
