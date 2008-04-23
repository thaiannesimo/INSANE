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

package br.ufmg.dees.insane.ui.rich.learn.view.dialog;

import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * ModelCompleteNodalForcesDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ModelCompleteNodalForcesDialog extends LearnDialog {

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ModelCompleteNodalForcesDialog(InternalInterfaceLearn parent) {
		super(parent);
		execute();
	}

	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	protected void execute() {
		ArrayList<Integer> labelModel = this.getParent().getLearnModel().getInteractiveData().getModelValues().getEquationsNumbers();
		IVector pVector = new IVector(labelModel.size());
		if (this.getParent().isSolved()) {
			IMatrix kMatrix = new IMatrix(this.getParent().getLearnModel().getFemModel().getNodesList().size() * this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom(), this.getParent().getLearnModel().getFemModel().getNodesList().size() * this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom());
			kMatrix.setZero();

			
			ArrayList<Element> elementList = this.getParent().getLearnModel().getFemModel().getElementsList();
			for (int i = 0; i < elementList.size(); i++) {
				ArrayList<Integer> labelElm = this.getParent().getLearnModel().getInteractiveData().getElementValues(elementList.get(i)).getEquationsNumbers();
				IMatrix kElmMatrix = null;
				try {
					kElmMatrix = elementList.get(i).getC(); 
					for (int j = 0; j < kElmMatrix.getNumRow(); j++) {
						for (int k = 0; k < kElmMatrix.getNumCol(); k++) {
							int numRow = labelModel.indexOf(labelElm.get(j));
							int numCol = labelModel.indexOf(labelElm.get(k));
							kMatrix.setElement(numRow, numCol, kElmMatrix.getElement(j, k) + kMatrix.getElement(numRow, numCol));
						}
					}
				} catch (Exception e) {
					e.printStackTrace();
				} 
			}

			kMatrix.mul(this.getParent().getLearnModel().getInteractiveData().getModelValues().getDisplacementsVector().toMatrix());

			IVector feVector = new IVector(labelModel.size());
			feVector.zero();
			ListIterator<Element> elemIt = this.getParent().getLearnModel().getFemModel().getElementsList().listIterator();
			while (elemIt.hasNext()) {
				Element elem = elemIt.next();
				ArrayList<Integer> equationsNumberElem = this.getParent().getLearnModel().getInteractiveData().getElementValues(elem).getEquationsNumbers();
				IVector feElemVector = elem.getE();
				for (int i = 0; i < equationsNumberElem.size(); i++) {
					int index = labelModel.indexOf(equationsNumberElem.get(i));
					feVector.setElement(index, feVector.getElement(index) + feElemVector.getElement(i));
				}
			}

			kMatrix.sub(feVector.toMatrix());

			pVector = new IVector(labelModel.size());
			pVector.zero();
			ListIterator<Node> nodes = this.getParent().getLearnModel().getFemModel().getNodesList().listIterator();
			while (nodes.hasNext()) {
				Node node = nodes.next();
				if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						pVector.setElement(labelModel.indexOf(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)), node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
					}
				}
			}

			kMatrix.add(pVector.toMatrix());
		} else {
			pVector.zero();
			ListIterator<Node> nodes = this.getParent().getLearnModel().getFemModel().getNodesList().listIterator();
			while (nodes.hasNext()) {
				Node node = nodes.next();
				if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
					for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
						pVector.setElement(labelModel.indexOf(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)), node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
					}
				}
			}
		}
		
//		DecimalField[][] pField = new DecimalField[pVector.getSize()][1];
//		for (int i = 0; i < pVector.getSize(); i++) {
//			pField[i][0] = new DecimalField(kMatrix.getElement(i, 0), 7, formatNumber());
//			pField[i][0].setBorder(BorderFactory.createEmptyBorder());
//			pField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
//			pField[i][0].setEditable(false);
//		}
//
//		MatrixPanel pVectorPanel = new MatrixPanel(pField);
//		HypothesisPanel f = new HypothesisPanel(pVectorPanel, "P", "=");
//		this.getTabbedPane().addTab(this.getBundle().getString("uiMsgModel"), f);
	}
	
	/** {@inheritDoc} */
	public void mouseClicked(MouseEvent e) {
	}
	
	/** {@inheritDoc} */
	public void showDialog() {
		this.showDialog("uiModelCompleteNodalForcesDialog");
	}
}
