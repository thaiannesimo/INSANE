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
public class ElementLocalEquilibriumDialog extends LearnDialog {

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ElementLocalEquilibriumDialog(InternalInterfaceLearn parent) {
		super(parent);
		this.setSelectionElemsNumber(((LearnController) this.getParent().getView().getController()).getElementsSelection().size());
		execute();
	}

	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	protected void execute() {
		this.getTabbedPane().removeAll();
		ListIterator<Element> elmIt = ((LearnController) this.getParent().getView().getController()).getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			//Stiffness Matrix
			IMatrix kMatrix = elm.getLocalStiffness();

			DecimalField[][] kField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
			for (int i = 0; i < kMatrix.getNumRow(); i++) {
				for (int j = 0; j < kMatrix.getNumCol(); j++) {
					kField[i][j] = new DecimalField(kMatrix.getElement(i, j), 7, formatNumber());
					kField[i][j].setBorder(BorderFactory.createEmptyBorder());
					kField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
					kField[i][j].setEditable(false);
				}
			}

			//Forces Vector
			IVector fVector = null;
			try {
				fVector = elm.getE();
			} catch (MismatchedSizeException e) {
				e.printStackTrace();
			} catch (Exception e) {
				e.printStackTrace();
			}

			double[] g = {0.0, 0.0, 0.0};
			//Transformation Matrix
			IMatrix transformationMatrix = elm.getAnalysisModel().getTransformationMatrix(elm.getShape().getDerivedShapeFunction(g, elm.getCartesianNodalCoordsMatrix()), elm.getCartesianNodalCoordsMatrix());
			IMatrix fLocalVector = transformationMatrix.mul(fVector).toMatrix();
			
			DecimalField[][] feField = new DecimalField[fLocalVector.getNumRow()][fLocalVector.getNumCol()];
			for (int i = 0; i < fLocalVector.getNumRow(); i++) {
				feField[i][0] = new DecimalField(fLocalVector.getElement(i, 0), 7, formatNumber());
				feField[i][0].setBorder(BorderFactory.createEmptyBorder());
				feField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
				feField[i][0].setEditable(false);
			}

			IVector dMatrix = this.getParent().getLearnModel().getInteractiveData().getElementValues(elm).getDisplacementsVector();
			IMatrix dLocalMatrix = transformationMatrix.mul(dMatrix).toMatrix();
			
			DecimalField[][] dLocalField = new DecimalField[dLocalMatrix.getNumRow()][dLocalMatrix.getNumCol()];
			for (int i = 0; i < dLocalMatrix.getNumRow(); i++) {
				dLocalField[i][0] = new DecimalField(dLocalMatrix.getElement(i, 0), 7, formatNumber());
				dLocalField[i][0].setBorder(BorderFactory.createEmptyBorder());
				dLocalField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
				dLocalField[i][0].setEditable(false);
			}
			
			kMatrix.mul(dLocalMatrix);
			kMatrix.sub(fLocalVector);

			DecimalField[][] pField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
			for (int i = 0; i < kMatrix.getNumRow(); i++) {
				pField[i][0] = new DecimalField(kMatrix.getElement(i, 0), 7, formatNumber());
				pField[i][0].setBorder(BorderFactory.createEmptyBorder());
				pField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
				pField[i][0].setEditable(false);
			}

			MatrixPanel dlgK = new MatrixPanel(kField);
			MatrixPanel dlgF = new MatrixPanel(feField);
			MatrixPanel dlgD = new MatrixPanel(dLocalField);
			MatrixPanel dlgP = new MatrixPanel(pField);

			HypothesisPanel f = new HypothesisPanel(dlgP, "p", "=", dlgK, "k", "*", dlgD, "d", "-", dlgF, "fe");
			this.getTabbedPane().addTab(this.getBundle().getString("uiMsgElement") + " " + elm.getLabel(), f);
		}
	}

	/** {@inheritDoc} */
	public void mouseClicked(MouseEvent e) {
		if (!(this.getSelectionElemsNumber() == ((LearnController) this.getParent().getView().getController()).getElementsSelection().size()) || e.getSource().equals(InternalInterfaceLearn.getBtnSolution())) {
			this.execute();
			this.setSelectionElemsNumber(((LearnController) this.getParent().getView().getController()).getElementsSelection().size());
		}
	}
	
	/** {@inheritDoc} */
	public void showDialog() {
		this.showDialog("uiElementLocalEquilibriumDialog");
	}
}
