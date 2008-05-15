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
 * ElementCompleteLocalEquivalentNodalForcesDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ElementCompleteLocalEquivalentNodalForcesDialog extends LearnDialog {

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ElementCompleteLocalEquivalentNodalForcesDialog(InternalInterfaceLearn parent) {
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

			IVector fe = null;
			try {
				fe = elm.getE();
			} catch (MismatchedSizeException e) {
				e.printStackTrace();
			} catch (Exception e) {
				e.printStackTrace();
			}

			DecimalField[][] feField = new DecimalField[fe.getSize()][1];
			for (int i = 0; i < fe.getSize(); i++) {
				feField[i][0] = new DecimalField(fe.getElement(i), 7, formatNumber());
				feField[i][0].setBorder(BorderFactory.createEmptyBorder());
				feField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
				feField[i][0].setEditable(false);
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
			
			tMatrix.mul(fe.toMatrix());
			
			DecimalField[][] feLocalField = new DecimalField[fe.getSize()][1];
			for (int i = 0; i < fe.getSize(); i++) {
				feLocalField[i][0] = new DecimalField(tMatrix.getElement(i, 0), 7, formatNumber());
				feLocalField[i][0].setBorder(BorderFactory.createEmptyBorder());
				feLocalField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
				feLocalField[i][0].setEditable(false);
			}
			
			MatrixPanel dlgFe = new MatrixPanel(feField);
			MatrixPanel dlgT = new MatrixPanel(tMatrixField);
			MatrixPanel dlgLocalFe = new MatrixPanel(feLocalField);

			HypothesisPanel f = new HypothesisPanel(dlgLocalFe, "^fe", "=", dlgT, "T", "*", dlgFe, "fe");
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
		this.showDialog("uiElementCompleteLocalEquivalentNodalForcesDialog");
	}
}
