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
import br.ufmg.dees.insane.util.linearAlgebra.MismatchedSizeException;

/**
 * ElementEquilibriumDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ElementEquilibriumDialog extends LearnDialog {

	private HashMap<Integer, Element> tabsElements;
	private HashMap<Element, DecimalField[][]> elementDisplacement;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ElementEquilibriumDialog(InternalInterfaceLearn parent) {
		super(parent);
		initElementDisplacement();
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
			//Stiffness Matrix
			IMatrix kMatrix = null;
			try {
				kMatrix = elm.getC(); 
			} catch (Exception e) {
				e.printStackTrace();
			} 

			ArrayList<Integer> label = this.getParent().getLearnModel().getInteractiveData().getElementValues(elm).getEquationsNumbers();
			
			DecimalField[][] kField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
			for (int i = 0; i < kMatrix.getNumRow(); i++) {
				for (int j = 0; j < kMatrix.getNumCol(); j++) {
					kField[i][j] = new DecimalField(kMatrix.getElement(i, j), 7, formatNumber());
					kField[i][j].setToolTipText(this.getBundle().getString("uiMsgEquation") + " [" + label.get(i) + "][" + label.get(j) + "] " + this.getBundle().getString("uiMsgOfTheElement") + " " + this.getBundle().getString("uiMsgElement") + " " + elm.getLabel() + " " + this.getBundle().getString("uiMsgStiffnessMatrix"));
					kField[i][j].setBorder(BorderFactory.createEmptyBorder());
					kField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
					kField[i][j].setEditable(false);
				}
			}

			//Forces Vector
			IMatrix fVector = null;
			try {
				fVector = elm.getE().toMatrix();
			} catch (MismatchedSizeException e) {
				e.printStackTrace();
			} catch (Exception e) {
				e.printStackTrace();
			}

			DecimalField[][] feField = new DecimalField[fVector.getNumRow()][fVector.getNumCol()];
			for (int i = 0; i < fVector.getNumRow(); i++) {
				feField[i][0] = new DecimalField(fVector.getElement(i, 0), 7, formatNumber());
				feField[i][0].setToolTipText(this.getBundle().getString("uiMsgEquation") + " [" + label.get(i) + "][1] " + this.getBundle().getString("uiMsgOfTheElement") + " " + this.getBundle().getString("uiMsgElement") + " " + elm.getLabel() + " " + this.getBundle().getString("uiMsgForcesVector"));
				feField[i][0].setBorder(BorderFactory.createEmptyBorder());
				feField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
				feField[i][0].setEditable(false);
			}

			kMatrix.mul(this.getParent().getLearnModel().getInteractiveData().getElementValues(elm).getDisplacementsVector().toMatrix());

			kMatrix.sub(fVector);

			DecimalField[][] pField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
			for (int i = 0; i < kMatrix.getNumRow(); i++) {
				pField[i][0] = new DecimalField(kMatrix.getElement(i, 0), 7, formatNumber());
				pField[i][0].setToolTipText(this.getBundle().getString("uiMsgEquation") + " [" + label.get(i) + "][1] " + this.getBundle().getString("uiMsgOfTheElement") + " " + this.getBundle().getString("uiMsgElement") + " " + elm.getLabel() + " " + this.getBundle().getString("uiMsgForcesVector"));
				pField[i][0].setBorder(BorderFactory.createEmptyBorder());
				pField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
				pField[i][0].setEditable(false);
			}

			MatrixPanel dlgK = new MatrixPanel(kField);
			MatrixPanel dlgF = new MatrixPanel(feField);
			MatrixPanel dlgD = new MatrixPanel(elementDisplacement.get(elm));
			MatrixPanel dlgP = new MatrixPanel(pField);

			HypothesisPanel f = new HypothesisPanel(dlgP, "p", "=", dlgK, "k", "*", dlgD, "d", "-", dlgF, "fe");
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
		this.showDialog("uiElementEquilibriumDialog");
	}
}
