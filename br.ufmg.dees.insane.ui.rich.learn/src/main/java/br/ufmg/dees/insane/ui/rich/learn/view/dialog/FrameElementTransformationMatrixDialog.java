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

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.analysisModel.FrameElmAnalysis;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * FrameElementTransformationMatrixDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class FrameElementTransformationMatrixDialog {

	private InternalInterfaceLearn parent;
	private TabbedDialog dialog = new TabbedDialog();
	private ResourceBundle bundle;

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public FrameElementTransformationMatrixDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		execute();
	}

	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	private void execute() {
		ListIterator<Element> elmIt = ((LearnController) parent.getView().getController()).getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();

			IPoint3d point1 = ((Node) elm.getIncidence().get(0)).getPoint();
			IPoint3d point2 = ((Node) elm.getIncidence().get(1)).getPoint();
			IMatrix cn = new IMatrix(3, 3);
			cn.setElement(0, 0, point1.getX());
			cn.setElement(0, 1, point1.getY());
			cn.setElement(0, 2, point1.getZ());
			cn.setElement(1, 0, point2.getX());
			cn.setElement(1, 1, point2.getY());
			cn.setElement(1, 2, point2.getZ());

			//Transformation Matrix
			IMatrix transformationMatrix = ((FrameElmAnalysis) elm.getAnalysisModel()).getTransformationMatrix(null, cn);

			DecimalField[][] transformationMatrixField = new DecimalField[transformationMatrix.getNumRow()][transformationMatrix.getNumCol()];
			for (int i = 0; i < transformationMatrix.getNumRow(); i++) {
				for (int j = 0; j < transformationMatrix.getNumCol(); j++) {
					transformationMatrixField[i][j] = new DecimalField(transformationMatrix.getElement(i, j), 7, formatNumber());
					transformationMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
					transformationMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
					transformationMatrixField[i][j].setEditable(false);
				}
			}

			MatrixPanel transformationMatrixDlg = new MatrixPanel(transformationMatrixField);
			HypothesisPanel f = new HypothesisPanel(transformationMatrixDlg, "T", "=");
			dialog.addTab(bundle.getString("uiMsgElement") + " " + elm.getLabel(), f);
		}
	}

	/**
	 * The method that shows the dialog.
	 */
	public void showDialog() {
		dialog.showDialog(parent, bundle.getString("uiFrameElementTransformationMatrixDialog"));
	}

	/**
	 * The method return a NumberFormat.
	 * @return fmt The Number Format.
	 */
	private NumberFormat formatNumber() {
		DecimalFormat fmt = new DecimalFormat();
		DecimalFormatSymbols fsym = new DecimalFormatSymbols();
		fsym.setDecimalSeparator('.');
		fmt.setDecimalFormatSymbols(fsym);
		fmt.applyPattern("0.000E00");
		return fmt;
	}

	/**
	 * The method that return the number of tabs in the dialog.
	 * @return The number of tabs in the dialog.
	 */
	public int getNumberOfTabs() {
		return dialog.getTablePane().getTabCount();
	}
}
