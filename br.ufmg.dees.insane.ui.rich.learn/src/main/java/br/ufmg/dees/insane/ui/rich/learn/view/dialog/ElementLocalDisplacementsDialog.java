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

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * ElementCompleteLocalEquivalentNodalForcesDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ElementLocalDisplacementsDialog extends LearnDialog {

	private HashMap<Integer, Element> tabsElements;
	private HashMap<Element, DecimalField[][]> elementDisplacement;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ElementLocalDisplacementsDialog(InternalInterfaceLearn parent) {
		super(parent);
		this.initElementDisplacement();
		this.setSelectionElemsNumber(((LearnController) this.getParent().getView().getController()).getElementsSelection().size());
		execute();
	}

	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	protected void execute() {
		this.getTabbedPane().removeAll();
		tabsElements = new HashMap<Integer, Element>();
		ListIterator<Element> elmIt = ((LearnController) this.getParent().getView().getController()).getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();

			IVector dVector = this.getParent().getLearnModel().getInteractiveData().getElementValues(elm).getDisplacementsVector();

			double[] g = {0.0, 0.0, 0.0};
			//Transformation Matrix
			IMatrix tMatrix = elm.getAnalysisModel().getTransformationMatrix(elm.getShape().getDerivedShapeFunction(g, elm.getCartesianNodalCoordsMatrix()), elm.getCartesianNodalCoordsMatrix());
			DecimalField[][] tMatrixField = new DecimalField[tMatrix.getNumRow()][tMatrix.getNumCol()];
			for (int i = 0; i < tMatrix.getNumRow(); i++) {
				for (int j = 0; j < tMatrix.getNumCol(); j++) {
					tMatrixField[i][j] = new DecimalField(tMatrix.getElement(i, j), 7, formatNumber());
					tMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
					tMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
					tMatrixField[i][j].setEditable(false);
				}
			}
			
			tMatrix.mul(dVector.toMatrix());
			
			DecimalField[][] dLocalField = new DecimalField[dVector.getSize()][1];
			for (int i = 0; i < dVector.getSize(); i++) {
				dLocalField[i][0] = new DecimalField(tMatrix.getElement(i, 0), 7, formatNumber());
				dLocalField[i][0].setBorder(BorderFactory.createEmptyBorder());
				dLocalField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
				dLocalField[i][0].setEditable(false);
			}
			
			MatrixPanel dlgD = new MatrixPanel(elementDisplacement.get(elm));
			MatrixPanel dlgT = new MatrixPanel(tMatrixField);
			MatrixPanel dlgLocalD = new MatrixPanel(dLocalField);

			HypothesisPanel f = new HypothesisPanel(dlgLocalD, "^d", "=", dlgT, "T", "*", dlgD, "d");
			this.getTabbedPane().addTab(this.getBundle().getString("uiMsgElement") + " " + elm.getLabel(), f);
			tabsElements.put(this.getNumberOfTabs(), elm);
		}
	}	

	/**
	 * The method that initialize the displacement fields according with progress of resolution of the problem.
	 */
	private void initElementDisplacement() {
		elementDisplacement = new HashMap<Element, DecimalField[][]>();
		ListIterator<Element> elmIt = ((LearnController) this.getParent().getView().getController()).getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			ArrayList<Boolean> restraints = this.getParent().getLearnModel().getInteractiveData().getElementValues(elm).getRestraints();
			IVector displacementsVector = this.getParent().getLearnModel().getInteractiveData().getElementValues(elm).getDisplacementsVector();
			final DecimalField[][] displacement = new DecimalField[displacementsVector.getSize()][1];
			for (int k = 0; k < displacement.length; k++) {
				displacement[k][0] = new DecimalField(displacementsVector.getElement(k), 7, formatNumber());
				displacement[k][0].setBorder(BorderFactory.createEmptyBorder());
				displacement[k][0].setHorizontalAlignment(SwingConstants.CENTER);
				displacement[k][0].setEditable(true); 
				displacement[k][0].addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent event) {
						setD();
						initElementDisplacement();
						execute();
					}
				});
				if (!(restraints.get(k))) {
					displacement[k][0].setEditable(true); 
				} else {
					displacement[k][0].setEditable(false); 
				}
			}
			elementDisplacement.put(elm, displacement);
		}
	}

	/**
	 * The method that set the displacements according with the change made by the user.
	 */
	private void setD() {
		Element elm = tabsElements.get(this.getTabbedPane().getSelectedIndex() + 1);
		IVector displacementVector = new IVector(elementDisplacement.get(elm).length);
		for (int i = 0; i < elementDisplacement.get(elm).length; i++) {
			displacementVector.setElement(i, elementDisplacement.get(elm)[i][0].getValue());
		}
		this.getParent().getLearnModel().getInteractiveData().getElementValues(elm).setDisplacementsVector(displacementVector);
	}	
	
	/** {@inheritDoc} */
	public void mouseClicked(MouseEvent e) {
		if (!(this.getSelectionElemsNumber() == ((LearnController) this.getParent().getView().getController()).getElementsSelection().size()) || e.getSource().equals(InternalInterfaceLearn.getBtnSolution())) {
			this.initElementDisplacement();
			this.execute();
			this.setSelectionElemsNumber(((LearnController) this.getParent().getView().getController()).getElementsSelection().size());
		}
	}
		
	/** {@inheritDoc} */
	public void showDialog() {
		this.showDialog("uiElementLocalDisplacementsDialog");
	}
}
