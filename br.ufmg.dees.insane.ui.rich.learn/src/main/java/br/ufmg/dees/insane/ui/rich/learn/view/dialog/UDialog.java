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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * UDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class UDialog extends LearnDialog {

	private HashMap<Integer, Element> tabsElements;
	private HashMap<Element, ArrayList<DecimalField[][]>> elementDisplacement;

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public UDialog(InternalInterfaceLearn parent) {
		super(parent);
		initElementDisplacement();
		this.setSelectionElemsNumber(((LearnController) this.getParent().getView().getController()).getElementsSelection().size());
		this.setSelectionPointsNumber(((LearnController) this.getParent().getView().getController()).getNumberVertexSelection());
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
			int count = 0;
			ListIterator<Vertex> it = ((LearnController) this.getParent().getView().getController()).getVertexSelection(elm).listIterator();
			while (it.hasNext()) {
				Vertex point = it.next();
				double[] nc = point.getCoords().getCoords();
				IVector shape = elm.getShape().getShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix matrixN = elm.getAnalysisModel().getStateVariablesOperator(elm.getShape().getDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix()), shape, elm.getCartesianNodalCoordsMatrix());

				DecimalField[][] nField = new DecimalField[matrixN.getNumRow()][matrixN.getNumCol()];
				for (int i = 0; i < matrixN.getNumRow(); i++) {
					for (int j = 0; j < matrixN.getNumCol(); j++) {
						nField[i][j] = new DecimalField(matrixN.getElement(i, j), 7, formatNumber());
						nField[i][j].setBorder(BorderFactory.createEmptyBorder());
						nField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
						nField[i][j].setEditable(false);
					}
				}

				//U
				IVector uVector = matrixN.mul(this.getParent().getLearnModel().getInteractiveData().getElementValues(elm).getDisplacementsVector());

				DecimalField[][] uField = new DecimalField[uVector.getSize()][1];
				for (int i = 0; i < uVector.getSize(); i++) {
					uField[i][0] = new DecimalField(uVector.getElement(i), 7, formatNumber());
					uField[i][0].setBorder(BorderFactory.createEmptyBorder());
					uField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
					uField[i][0].setEditable(false);
				}

				MatrixPanel shapeMatrixDlg = new MatrixPanel(nField);
				MatrixPanel displacementsDlg = new MatrixPanel(elementDisplacement.get(elm).get(count));
				MatrixPanel matrixUDlg = new MatrixPanel(uField);
				HypothesisPanel f = new HypothesisPanel(matrixUDlg, "u", "=", shapeMatrixDlg, "N", "*", displacementsDlg, "d");
				this.getTabbedPane().addTab(this.getBundle().getString("uiMsgElement") + " " + elm.getLabel() + " \u2192 " + point.getId(), f);
				tabsElements.put(this.getNumberOfTabs(), elm);
				count++;
			}
		}
	}

	/**
	 * The method that initialize the displacement fields according with progress of resolution of the problem.
	 */
	private void initElementDisplacement() {
		elementDisplacement = new HashMap<Element, ArrayList<DecimalField[][]>>();
		ListIterator<Element> elmIt = ((LearnController) this.getParent().getView().getController()).getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			ArrayList<Boolean> restraints = this.getParent().getLearnModel().getInteractiveData().getElementValues(elm).getRestraints();
			ListIterator<Vertex> it = ((LearnController) this.getParent().getView().getController()).getVertexSelection(elm).listIterator();
			ArrayList<DecimalField[][]> pointsDisplacements = new ArrayList<DecimalField[][]>();
			while (it.hasNext()) {
				it.next();
				IVector displacementsVector = this.getParent().getLearnModel().getInteractiveData().getElementValues(elm).getDisplacementsVector();
				final DecimalField[][] displacement = new DecimalField[displacementsVector.getSize()][1];
				for (int k = 0; k < displacement.length; k++) {
					displacement[k][0] = new DecimalField(displacementsVector.getElement(k), 7, formatNumber());
					displacement[k][0].setBorder(BorderFactory.createEmptyBorder());
					displacement[k][0].setHorizontalAlignment(SwingConstants.CENTER);
					displacement[k][0].addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent event) {
							setD(displacement);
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
				pointsDisplacements.add(displacement);
			}
			elementDisplacement.put(elm, pointsDisplacements);
		}
	}

	/**
	 * The method that set the displacements according with the change made by the user.
	 * @param displacement The displacement
	 */
	private void setD(DecimalField[][] displacement) {
		Element elm = tabsElements.get(this.getTabbedPane().getSelectedIndex() + 1);
		IVector displacementVector = new IVector(displacement.length);
		for (int i = 0; i < displacement.length; i++) {
			displacementVector.setElement(i, displacement[i][0].getValue());
		}
		this.getParent().getLearnModel().getInteractiveData().getElementValues(elm).setDisplacementsVector(displacementVector);
	}

	/** {@inheritDoc} */
	public void mouseClicked(MouseEvent e) {
		if (!(this.getSelectionElemsNumber() == ((LearnController) this.getParent().getView().getController()).getElementsSelection().size()) || !(this.getSelectionPointsNumber() == ((LearnController) this.getParent().getView().getController()).getNumberVertexSelection()) || e.getSource().equals(InternalInterfaceLearn.getBtnSolution())) {
			this.initElementDisplacement();
			this.execute();
			this.setSelectionElemsNumber(((LearnController) this.getParent().getView().getController()).getElementsSelection().size());
			this.setSelectionPointsNumber(((LearnController) this.getParent().getView().getController()).getNumberVertexSelection());
		}
	}

	/** {@inheritDoc} */
	public void showDialog() {
		this.showDialog("uiUDialog");
	}
}
