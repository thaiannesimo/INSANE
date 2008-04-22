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
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * ModelReducedForcesDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */
public class ModelReducedNodalEquivalentForcesDialog extends LearnDialog {
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ModelReducedNodalEquivalentForcesDialog(InternalInterfaceLearn parent) {
		super(parent);
		execute();
	}
	
	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	protected void execute() {
		ArrayList<Integer> equationsNumberModel = this.getParent().getLearnModel().getInteractiveData().getModelValues().getEquationsNumbers();
		IVector feVector = new IVector(equationsNumberModel.size());
		feVector.zero();
		ListIterator<Element> elemIt = this.getParent().getLearnModel().getFemModel().getElementsList().listIterator();
		while (elemIt.hasNext()) {
			Element elem = elemIt.next();
			ArrayList<Integer> equationsNumberElem = this.getParent().getLearnModel().getInteractiveData().getElementValues(elem).getEquationsNumbers();
			IVector feElemVector = elem.getE();
			for (int i = 0; i < equationsNumberElem.size(); i++) {
				int index = equationsNumberModel.indexOf(equationsNumberElem.get(i));
				feVector.setElement(index, feVector.getElement(index) + feElemVector.getElement(i));
			}
		}
		
		ArrayList<Boolean> restraintsModel = this.getParent().getLearnModel().getInteractiveData().getModelValues().getRestraints();
		
		JTextField[][] feField = new JTextField[feVector.getSize()][1];
		for (int i = 0; i < feVector.getSize(); i++) {
			if (restraintsModel.get(i)) {
				feField[i][0] = new JTextField("-");
				feField[i][0].setColumns(7);
			} else {
				feField[i][0] = new DecimalField(feVector.getElement(i), 7, formatNumber());
			}
			feField[i][0].setBorder(BorderFactory.createEmptyBorder());
			feField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
			feField[i][0].setEditable(false);
			feField[i][0].setToolTipText("equation" + equationsNumberModel.get(i));
		}
		
		MatrixPanel feVectorPanel = new MatrixPanel(feField);
		HypothesisPanel f = new HypothesisPanel(feVectorPanel, "Feq-red", "=");
		this.getTabbedPane().addTab(this.getBundle().getString("uiMsgModel"), f);
    }
	
	/** {@inheritDoc} */
	public void mouseClicked(MouseEvent e) {
	}
	
	/** {@inheritDoc} */
	public void showDialog() {
		this.showDialog("uiModelReducedNodalForcesDialog");
	}
}
