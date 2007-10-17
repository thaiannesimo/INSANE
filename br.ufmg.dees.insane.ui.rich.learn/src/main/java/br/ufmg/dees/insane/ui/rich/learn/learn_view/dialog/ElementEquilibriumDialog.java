/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.dialog;

import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import PROVISORIO.HypothesisPanel;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.MismatchedSizeException;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;

/**
 * @author Fernández, Luiz
 * @since September 2007
 */

public class ElementEquilibriumDialog {

	private InternalInterfaceLearn parent;
	private TabbedDialog dialog = new TabbedDialog();
	private ResourceBundle bundle;
	private ArrayList<IMatrix> displacementMatrix = new ArrayList<IMatrix>();
	private ArrayList<DecimalField[][]> displacementField = new ArrayList<DecimalField[][]>();

	public ElementEquilibriumDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		initDisplacementMatrix();
		initDisplacementField();
		execute();
	}

	private void execute() {
		int count = 0;
		dialog.removeAllTabs();
		ListIterator<Vertex> it = ((LearnController)parent.getView().getController()).getPoints().listIterator();
		while (it.hasNext()){
			Vertex point = it.next();
			parent.getView().getController().unSelectAll();
			Point p = parent.getView().getDrawingArea().getViewPoint(point.getCoords());
			parent.getView().getController().select(p);
			ArrayList<Element> elmList = ((LearnController)parent.getView().getController()).getElementsSelection();
			ListIterator<Element> elmIt = elmList.listIterator();
			while(elmIt.hasNext()){
				Element elm = elmIt.next();
				//Stiffness Matrix
				IMatrix kMatrix = null;
				try {
					kMatrix = elm.getC(); 
				} catch (Exception e) {
					e.printStackTrace();
				} 

				ListIterator<ElementNode> nodsList = elm.getIncidence().listIterator();
				int[] label = new int[kMatrix.getNumCol()];
				int cont = 0;
				while(nodsList.hasNext()){
					Node node = nodsList.next();
					IntPointValues equations = (IntPointValues) node.getNodeValues(Node.EQUATIONS);
					for(int i = 0; i < equations.getSize(); i++){
						label[cont] = equations.getIntPointValue(i);
						cont++;
					}
				}

				DecimalField[][] kField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
				for(int i =0; i< kMatrix.getNumRow(); i++){
					for(int j=0; j< kMatrix.getNumCol(); j++){
						kField[i][j] = new DecimalField(kMatrix.getElement(i,j), 7, formatNumber());
						kField[i][j].setToolTipText(bundle.getString("uiMsgEquation")+" ["+label[i]+"]["+label[j]+"] "+bundle.getString("uiMsgOfTheElement")+" "+bundle.getString("uiMsgElement")+" "+elm.getLabel()+" "+bundle.getString("uiMsgStiffnessMatrix"));
						kField[i][j].setBorder(BorderFactory.createEmptyBorder());
						kField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
						kField[i][j].setEditable(false);
					}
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

				DecimalField[][] feField = new DecimalField[fVector.getNumRow()][fVector.getNumCol()];
				for(int i =0; i< fVector.getNumRow(); i++){
					feField[i][0] = new DecimalField(fVector.getElement(i,0), 7, formatNumber());
					feField[i][0].setToolTipText(bundle.getString("uiMsgEquation")+" ["+label[i]+"][1] "+bundle.getString("uiMsgOfTheElement")+" "+bundle.getString("uiMsgElement")+" "+elm.getLabel()+" "+bundle.getString("uiMsgForcesVector"));
					feField[i][0].setBorder(BorderFactory.createEmptyBorder());
					feField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
					feField[i][0].setEditable(false);
				}

				kMatrix.mul(displacementMatrix.get(count));

				kMatrix.sub(fVector);

				DecimalField[][] pField = new DecimalField[kMatrix.getNumRow()][kMatrix.getNumCol()];
				for(int i =0; i< kMatrix.getNumRow(); i++){
					pField[i][0] = new DecimalField(kMatrix.getElement(i,0), 7, formatNumber());
					pField[i][0].setToolTipText(bundle.getString("uiMsgEquation")+" ["+label[i]+"][1] "+bundle.getString("uiMsgOfTheElement")+" "+bundle.getString("uiMsgElement")+" "+elm.getLabel()+" "+bundle.getString("uiMsgForcesVector"));
					pField[i][0].setBorder(BorderFactory.createEmptyBorder());
					pField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
					pField[i][0].setEditable(false);
				}

				MatrixPanel dlgK = new MatrixPanel(kField);
				MatrixPanel dlgF = new MatrixPanel(feField);
				MatrixPanel dlgD = new MatrixPanel(displacementField.get(count));
				MatrixPanel dlgP = new MatrixPanel(pField);

				HypothesisPanel f = new HypothesisPanel(dlgP, "p", "=", dlgK, "k", "*", dlgD, "d", "-", dlgF, "fe");
				dialog.addTab(bundle.getString("uiMsgElement")+" "+elm.getLabel(), f);
				
				count++;
			}
		}
	}

	private void initDisplacementMatrix(){
		ListIterator<Vertex> it = ((LearnController)parent.getView().getController()).getPoints().listIterator();
		while (it.hasNext()){
			Vertex point = it.next();
			parent.getView().getController().unSelectAll();
			Point p = parent.getView().getDrawingArea().getViewPoint(point.getCoords());
			parent.getView().getController().select(p);
			ArrayList<Element> elmList = ((LearnController)parent.getView().getController()).getElementsSelection();
			ListIterator<Element> elmIt = elmList.listIterator();
			while(elmIt.hasNext()){
				Element elm = elmIt.next();
				IMatrix displacement = new IMatrix(elm.getNumberOfDegreesOfFreedom(), 1);
				displacement.setZero();
				if (parent.isSolved()){
					ListIterator<ElementNode> nodeList = elm.getIncidence().listIterator();
					int cont = 0;
					while(nodeList.hasNext()){
						Node node = nodeList.next();
						for(int j = 0; j<node.getNumberOfDegreesOfFreedom(); j++){
							displacement.setElement(cont, 0, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
							cont++;
						}
					}
				}
				displacementMatrix.add(displacement);
			}
		}
	}

	private void initDisplacementField(){
		for (int i = 0; i < displacementMatrix.size(); i++) {
			final DecimalField[][] displacement = new DecimalField[displacementMatrix.get(i).getNumRow()][displacementMatrix.get(i).getNumCol()];
			for (int k=0; k<displacement.length; k++) {
				displacement[k][0] = new DecimalField(displacementMatrix.get(i).getElement(k, 0), 7, formatNumber());
				displacement[k][0].setBorder(BorderFactory.createEmptyBorder());
				displacement[k][0].setHorizontalAlignment(SwingConstants.CENTER);
				displacement[k][0].setEditable(true);
				displacement[k][0].addActionListener(new ActionListener(){
					public void actionPerformed(ActionEvent event){
						setD();
						execute();
					}
				});
			}
			displacementField.add(displacement);
		}
	}

	private void setD(){
		for(int i = 0; i < displacementField.size(); i++){
			for (int j = 0; j < displacementField.get(i).length; j++) {
				displacementMatrix.get(i).setElement(j, 0, displacementField.get(i)[j][0].getValue());
				displacementField.get(i)[j][0].setValue(displacementField.get(i)[j][0].getValue());
			}
		}
	}

	private NumberFormat formatNumber(){
		DecimalFormat fmt = new DecimalFormat();
		DecimalFormatSymbols fsym = new DecimalFormatSymbols();
		fsym.setDecimalSeparator('.');
		fmt.setDecimalFormatSymbols(fsym);
		fmt.applyPattern("0.000E00");
		return fmt;
	}

	public void showDialog(){
		dialog.showDialog(parent, bundle.getString("uiElementEquilibriumDialog"));
	}

	public int getNumberOfTabs() {
		return dialog.getTablePane().getTabCount();
	}
}
