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
import br.ufmg.dees.insane.util.linearAlgebra.MismatchedSizeException;

/**
 * ElementCompleteLocalEquivalentNodalForcesDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ElementCompleteLocalNodalForcesDialog extends LearnDialog {

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ElementCompleteLocalNodalForcesDialog(InternalInterfaceLearn parent) {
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
			IMatrix kMatrix = null;
			try {
				kMatrix = elm.getC(); 
			} catch (Exception e) {
				e.printStackTrace();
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

			kMatrix.mul(this.getParent().getLearnModel().getInteractiveData().getElementValues(elm).getDisplacementsVector().toMatrix());

			kMatrix.sub(fVector);

			DecimalField[][] pField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
			for (int i = 0; i < kMatrix.getNumRow(); i++) {
				pField[i][0] = new DecimalField(kMatrix.getElement(i, 0), 7, formatNumber());
				pField[i][0].setBorder(BorderFactory.createEmptyBorder());
				pField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
				pField[i][0].setEditable(false);
			}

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

			tMatrix.mul(kMatrix);

			DecimalField[][] pLocalField = new DecimalField[tMatrix.getNumRow()][tMatrix.getNumCol()];
			for (int i = 0; i < kMatrix.getNumRow(); i++) {
				pLocalField[i][0] = new DecimalField(tMatrix.getElement(i, 0), 7, formatNumber());
				pLocalField[i][0].setBorder(BorderFactory.createEmptyBorder());
				pLocalField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
				pLocalField[i][0].setEditable(false);
			}

			MatrixPanel dlgP = new MatrixPanel(pField);
			MatrixPanel dlgT = new MatrixPanel(tMatrixField);
			MatrixPanel dlgLocalP = new MatrixPanel(pLocalField);

			HypothesisPanel f = new HypothesisPanel(dlgLocalP, "^p", "=", dlgT, "T", "*", dlgP, "p");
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
		this.showDialog("uiElementCompleteLocalNodalForcesDialog");
	}
}
