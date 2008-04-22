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
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * BMatrixDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class BMatrixDialog extends LearnDialog {

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public BMatrixDialog(InternalInterfaceLearn parent) {
		super(parent);
		this.setSelectionElemsNumber(((LearnController) this.getParent().getView().getController()).getElementsSelection().size());
		this.setSelectionPointsNumber(((LearnController) this.getParent().getView().getController()).getNumberVertexSelection());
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
			ListIterator<Vertex> pointIt = ((LearnController) this.getParent().getView().getController()).getVertexSelection(elm).listIterator();
			while (pointIt.hasNext()) {
				Vertex point = pointIt.next();
				double[] nc = point.getCoords().getCoords();
				IVector shape = elm.getShape().getShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix derivedShape = elm.getShape().getDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix secondDerivedShape = elm.getShape().getSecondDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix matrixB = elm.getAnalysisModel().getInternalVariablesOperator(derivedShape, secondDerivedShape, shape, elm.getCartesianNodalCoordsMatrix());

				DecimalField[][] bMatrixField = new DecimalField[matrixB.getNumRow()][matrixB.getNumCol()];
				for (int i = 0; i < matrixB.getNumRow(); i++) {
					for (int j = 0; j < matrixB.getNumCol(); j++) {
						bMatrixField[i][j] = new DecimalField(matrixB.getElement(i, j), 7, formatNumber());
						bMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
						bMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
						bMatrixField[i][j].setEditable(false);
					}
				}

				MatrixPanel matrixBDlg = new MatrixPanel(bMatrixField);
				HypothesisPanel f = new HypothesisPanel(matrixBDlg, "B", "=");
				this.getTabbedPane().addTab(this.getBundle().getString("uiMsgElement") + " " + elm.getLabel() + " \u2192 " + point.getId(), f);
			}
		}
	}
	
	/** {@inheritDoc} */
	public void mouseClicked(MouseEvent e) {
		if (!(this.getSelectionElemsNumber() == ((LearnController) this.getParent().getView().getController()).getElementsSelection().size()) || !(this.getSelectionPointsNumber() == ((LearnController) this.getParent().getView().getController()).getNumberVertexSelection())) {
			this.execute();
			this.setSelectionElemsNumber(((LearnController) this.getParent().getView().getController()).getElementsSelection().size());
			this.setSelectionPointsNumber(((LearnController) this.getParent().getView().getController()).getNumberVertexSelection());
		}
	}
	
	/** {@inheritDoc} */
	public void showDialog() {
		this.showDialog("uiBMatrixDialog");
	}
}
