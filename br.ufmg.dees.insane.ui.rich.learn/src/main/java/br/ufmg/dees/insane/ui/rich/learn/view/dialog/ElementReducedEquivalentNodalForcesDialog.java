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
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * ElementReducedForcesDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ElementReducedEquivalentNodalForcesDialog extends LearnDialog {
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ElementReducedEquivalentNodalForcesDialog(InternalInterfaceLearn parent) {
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
			IVector feReducedVector = null;
			try {
				feReducedVector = elm.getE(); 
			} catch (Exception e) {
				e.printStackTrace();
			} 
			
			ArrayList<Integer> equations = this.getParent().getLearnModel().getInteractiveData().getElementValues(elm).getEquationsNumbers();
			ArrayList<Boolean> restraints = this.getParent().getLearnModel().getInteractiveData().getElementValues(elm).getRestraints();
			
			JTextField[][] feReducedVectorField = new JTextField[feReducedVector.getSize()][1];
			for (int i = 0; i < feReducedVector.getSize(); i++) { 
				if (restraints.get(i)) {
					feReducedVectorField[i][0] = new JTextField("-");
					feReducedVectorField[i][0].setColumns(7);
				} else {
					feReducedVectorField[i][0] = new DecimalField(feReducedVector.getElement(i), 7, formatNumber());
				}
				feReducedVectorField[i][0].setBorder(BorderFactory.createEmptyBorder());
				feReducedVectorField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
				feReducedVectorField[i][0].setEditable(false);
				feReducedVectorField[i][0].setToolTipText("equation" + equations.get(i));
			}

			MatrixPanel feRedVectorDlg = new MatrixPanel(feReducedVectorField);
			HypothesisPanel f = new HypothesisPanel(feRedVectorDlg, "f red", "=");
			this.getTabbedPane().addTab(this.getBundle().getString("uiMsgElement") + " " + elm.getLabel(), f);
		}
	}	
	
	/** {@inheritDoc} */
	public void mouseClicked(MouseEvent e) {
		if (!(this.getSelectionElemsNumber() == ((LearnController) this.getParent().getView().getController()).getElementsSelection().size())) {
			this.execute();
			this.setSelectionElemsNumber(((LearnController) this.getParent().getView().getController()).getElementsSelection().size());
		}
	}
	
	/** {@inheritDoc} */
	public void showDialog() {
		this.showDialog("uiElementReducedEquivalentNodalForcesDialog");
	}
}
