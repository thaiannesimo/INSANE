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
import java.awt.event.MouseListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;
import javax.swing.ToolTipManager;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.ui.rich.learn.auxiliary.HypothesisPanel;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * ModelCompleteStiffnessDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */
public class ModelCompleteStiffnessDialog extends LearnDialog implements MouseListener, WindowListener {

	private static final long serialVersionUID = 1L;
	private int selectionNumber;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ModelCompleteStiffnessDialog(InternalInterfaceLearn parent) {
		super(parent);
		this.getParent().getView().getDrawingArea().addMouseListener(this);
		this.getDialog().addWindowListener(this);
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
		String[][] toolTips = new String[this.getParent().getLearnModel().getFemModel().getNodesList().size() * this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom()][this.getParent().getLearnModel().getFemModel().getNodesList().size() * this.getParent().getLearnModel().getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom()];
		for (int i = 0; i < toolTips.length; i++) {
			for (int j = 0; j < toolTips[0].length; j++) {
				toolTips[i][j] = "<B>" + this.getBundle().getString("uiMsgEquation") + " [" + labelModel.get(i) + "] [" + labelModel.get(j) + "]" + "</B><BR>";
			}
		}
		selectionNumber = ((LearnController) this.getParent().getView().getController()).getElementsSelection().size();
		ArrayList<Element> elementList = ((LearnController) this.getParent().getView().getController()).getElementsSelection();
		for (int i = 0; i < elementList.size(); i++) {
			ArrayList<Integer> labelElm = this.getParent().getLearnModel().getInteractiveData().getElementValues(elementList.get(i)).getEquationsNumbers();
			IMatrix kElmMatrix = null;
			try {
				kElmMatrix = elementList.get(i).getC(); 
				String color = getColor();
				for (int j = 0; j < kElmMatrix.getNumRow(); j++) {
					for (int k = 0; k < kElmMatrix.getNumCol(); k++) {
						int numRow = labelModel.indexOf(labelElm.get(j));
						int numCol = labelModel.indexOf(labelElm.get(k));
						kMatrix.setElement(numRow, numCol, kElmMatrix.getElement(j, k) + kMatrix.getElement(numRow, numCol));
						toolTips[numRow][numCol] += "<FONT COLOR=\"" + color + "\">" + this.getBundle().getString("uiMsgElement") + elementList.get(i).getLabel() + " \u2192 " + kElmMatrix.getElement(j, k) + "</FONT>" + "<BR>";
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			} 
		}
		
		
		DecimalField[][] kMatrixField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
		for (int i = 0; i < kMatrix.getNumRow(); i++) {
			for (int j = 0; j < kMatrix.getNumCol(); j++) {
				kMatrixField[i][j] = new DecimalField(kMatrix.getElement(i, j), 7, formatNumber());
				ToolTipManager.sharedInstance().setInitialDelay(0);
				ToolTipManager.sharedInstance().setDismissDelay(Integer.MAX_VALUE);
				kMatrixField[i][j].setToolTipText("<HTML>" + toolTips[i][j] + "</HTML>");
				kMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
				kMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
				kMatrixField[i][j].setEditable(false);
			}
		}
		
		MatrixPanel kMatrixDlg = new MatrixPanel(kMatrixField);
		HypothesisPanel f = new HypothesisPanel(kMatrixDlg, "K", "=");
		this.getTabbedPane().addTab(this.getBundle().getString("uiMsgModel"), f);
	}
	
	/**
	 * The method return a string representing a color in HMTL.
	 * @return colorString
	 */
	private String getColor() {
		int[] colorNumber = {(int) Math.round(Math.random() * 13),
								(int) Math.round(Math.random() * 13),
								(int) Math.round(Math.random() * 13),
								(int) Math.round(Math.random() * 13),
								(int) Math.round(Math.random() * 13),
								(int) Math.round(Math.random() * 13)};
		
		String colorString = "#";
		for (int i = 0; i < colorNumber.length; i++) {
			switch (colorNumber[i]) {
			case 0:
				colorString += "0";
				break;
			case 1:
				colorString += "1";
				break;
			case 2:
				colorString += "2";
				break;
			case 3:
				colorString += "3";
				break;
			case 4:
				colorString += "4";
				break;
			case 5:
				colorString += "5";
				break;
			case 6:
				colorString += "6";
				break;
			case 7:
				colorString += "7";
				break;
			case 8:
				colorString += "8";
				break;
			case 9:
				colorString += "9";
				break;
			case 10:
				colorString += "A";
				break;
			case 11:
				colorString += "B";
				break;
			case 12:
				colorString += "C";
				break;
			case 13:
				colorString += "D";
				break;
			case 14:
				colorString += "E";
				break;
			case 15:
				colorString += "F";
				break;
			default:
				break;
			}
		}
		
		return colorString;
	}
	
	/** {@inheritDoc} */
	public void mouseClicked(MouseEvent e) {
		if (!(selectionNumber == ((LearnController) this.getParent().getView().getController()).getElementsSelection().size())) {
			this.execute();
		}
	}

	/** {@inheritDoc} */
	public void mouseEntered(MouseEvent e) {
	}

	/** {@inheritDoc} */
	public void mouseExited(MouseEvent e) {
	}

	/** {@inheritDoc} */
	public void mousePressed(MouseEvent e) {
	}

	/** {@inheritDoc} */
	public void mouseReleased(MouseEvent arg0) {
	}
	
	/** {@inheritDoc} */
	protected void approvedPerform(int command) {
		this.getParent().getView().getDrawingArea().removeMouseListener(this);
	}

	/** {@inheritDoc} */
	public void windowActivated(WindowEvent e) {
	}

	/** {@inheritDoc} */
	public void windowClosed(WindowEvent e) {
	}

	/** {@inheritDoc} */
	public void windowClosing(WindowEvent e) {
		this.getParent().getView().getDrawingArea().removeMouseListener(this);
	}

	/** {@inheritDoc} */
	public void windowDeactivated(WindowEvent e) {
	}

	/** {@inheritDoc} */
	public void windowDeiconified(WindowEvent e) {
	}

	/** {@inheritDoc} */
	public void windowIconified(WindowEvent e) {
	}

	/** {@inheritDoc} */
	public void windowOpened(WindowEvent e) {
	}
}
