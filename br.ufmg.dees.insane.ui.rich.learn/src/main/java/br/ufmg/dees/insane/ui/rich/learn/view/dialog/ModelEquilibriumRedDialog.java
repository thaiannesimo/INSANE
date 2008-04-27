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

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.ToolTipManager;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * ModelEquilibriumFullDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */
public class ModelEquilibriumRedDialog extends LearnDialog {

	private JTextField[][] displacementField;

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ModelEquilibriumRedDialog(InternalInterfaceLearn parent) {
		super(parent);
		initDisplacementsField();
		execute();
	}

	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	protected void execute() {
		this.getTabbedPane().removeAll();
		IMatrix kMatrix = new IMatrix(this.getParent().getLearnModel().getFemModel().getNodesList().size() * this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom(), this.getParent().getLearnModel().getFemModel().getNodesList().size() * this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom());
		kMatrix.setZero();

		ArrayList<Integer> labelModel = this.getParent().getLearnModel().getInteractiveData().getModelValues().getEquationsNumbers();
		ArrayList<Boolean> restraints = this.getParent().getLearnModel().getInteractiveData().getModelValues().getRestraints();

		int dofNumber = 0;
		for (int i = 0; i < restraints.size(); i++) {
			if (!(restraints.get(i))) {
				dofNumber++;
			}
		}
		
		int[] labelRedModel = new int[dofNumber];
		int count = 0;
		for (int i = 0; i < labelModel.size(); i++) {
			if (!(restraints.get(i))) {
				int teste = labelModel.get(i);
				labelRedModel[count] = teste;
				count++;
			}
		}
		
		String[][] toolTips = new String[labelRedModel.length][labelRedModel.length];
		for (int i = 0; i < toolTips.length; i++) {
			for (int j = 0; j < toolTips[0].length; j++) {
				toolTips[i][j] = "<B>" + this.getBundle().getString("uiMsgEquation") + " [" + labelRedModel[i] + "] [" + labelRedModel[j] + "]" + "</B><BR>";
			}
		}
		
		IVector feVector = this.getParent().getFemAssembler().getEp();
		DecimalField[][] feField = new DecimalField[feVector.getSize()][1];
		for (int i = 0; i < feVector.getSize(); i++) {
			feField[i][0] = new DecimalField(feVector.getElement(i), 7, formatNumber());
			feField[i][0].setToolTipText("<HTML>" + toolTips[i][0] + "</HTML>");
			ToolTipManager.sharedInstance().setInitialDelay(0);
			feField[i][0].setBorder(BorderFactory.createEmptyBorder());
			feField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
			feField[i][0].setEditable(false);
		}

		IVector pVector = this.getParent().getFemAssembler().getNp();
		DecimalField[][] pField = new DecimalField[pVector.getSize()][1];
		for (int i = 0; i < pVector.getSize(); i++) {
			pField[i][0] = new DecimalField(pVector.getElement(i), 7, formatNumber());
			pField[i][0].setToolTipText("<HTML>" + toolTips[i][0] + "</HTML>");
			ToolTipManager.sharedInstance().setInitialDelay(0);
			pField[i][0].setBorder(BorderFactory.createEmptyBorder());
			pField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
			pField[i][0].setEditable(false);
		}

		try {
			kMatrix = this.getParent().getFemAssembler().getCuu();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		JTextField[][] kMatrixField = new JTextField[kMatrix.getNumRow()][kMatrix.getNumCol()];
		for (int i = 0; i < kMatrix.getNumRow(); i++) {
			for (int j = 0; j < kMatrix.getNumCol(); j++) {
				kMatrixField[i][j] = new DecimalField(kMatrix.getElement(i, j), 7, formatNumber());
				ToolTipManager.sharedInstance().setInitialDelay(0);
				kMatrixField[i][j].setToolTipText("<HTML>" + toolTips[i][j] + "</HTML>");
				kMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
				kMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
				kMatrixField[i][j].setEditable(false);
			}
		}

		MatrixPanel dlgK = new MatrixPanel(kMatrixField);
		dlgK.getMatrixPanel();
		MatrixPanel dlgF = new MatrixPanel(feField);
		dlgF.getMatrixPanel();
		MatrixPanel dlgD = new MatrixPanel(displacementField);
		dlgD.getMatrixPanel();
		MatrixPanel dlgP = new MatrixPanel(pField);
		dlgP.getMatrixPanel();

		HypothesisPanel f = new HypothesisPanel(dlgK, "Kred", "*", dlgD, "d", "=", dlgP, "Pred", "+", dlgF, "Feq-red");
		this.getTabbedPane().addTab(this.getBundle().getString("uiMsgModel"), f);
	}

	/**
	 * The method that initialize the displacement fields according with progress of resolution of the problem.
	 */
	private void initDisplacementsField() {
		ArrayList<Integer> labelModel = this.getParent().getLearnModel().getInteractiveData().getModelValues().getEquationsNumbers();
		ArrayList<Boolean> restraints = this.getParent().getLearnModel().getInteractiveData().getModelValues().getRestraints();

		int dofNumber = 0;
		for (int i = 0; i < restraints.size(); i++) {
			if (!(restraints.get(i))) {
				dofNumber++;
			}
		}
		
		int[] labelRedModel = new int[dofNumber];
		int count = 0;
		for (int i = 0; i < labelModel.size(); i++) {
			if (!(restraints.get(i))) {
				int teste = labelModel.get(i);
				labelRedModel[count] = teste;
				count++;
			}
		}
		
		String[][] toolTips = new String[labelRedModel.length][labelRedModel.length];
		for (int i = 0; i < toolTips.length; i++) {
			for (int j = 0; j < toolTips[0].length; j++) {
				toolTips[i][j] = "<B>" + this.getBundle().getString("uiMsgEquation") + " [" + labelRedModel[i] + "] [" + labelRedModel[j] + "]" + "</B><BR>";
			}
		}

		IVector displacementMatrix = this.getParent().getLearnModel().getInteractiveData().getModelValues().getDisplacementsVector();
		displacementField = new JTextField[dofNumber][1];
		count = 0;
		for (int i = 0; i < displacementMatrix.getSize(); i++) {
			if (!(restraints.get(i))) {
				if (this.getParent().isSolved()) {
					displacementField[count][0] = new DecimalField(displacementMatrix.getElement(i), 7, formatNumber());
				} else {
					displacementField[count][0] = new JTextField(this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNodeValues(Node.DOF_LABELS).getStringPointValue(i % this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNodeValues(Node.DOF_LABELS).getSize()));
					displacementField[count][0].setColumns(7);
				
				}
				displacementField[count][0].setBorder(BorderFactory.createEmptyBorder());
				displacementField[count][0].setHorizontalAlignment(SwingConstants.CENTER);
				displacementField[count][0].setEditable(false);
				displacementField[count][0].setToolTipText("<HTML>" + toolTips[count][0] + "</HTML>");
				count++;
			}
		}
	}

	/** {@inheritDoc} */
	public void mouseClicked(MouseEvent e) {
		if (e.getSource().equals(InternalInterfaceLearn.getBtnSolution())) {
			initDisplacementsField();
			execute();
		}
	}

	/** {@inheritDoc} */
	public void showDialog() {
		this.showDialog("uiModelEquilibriumRedDialog");
	}
}
