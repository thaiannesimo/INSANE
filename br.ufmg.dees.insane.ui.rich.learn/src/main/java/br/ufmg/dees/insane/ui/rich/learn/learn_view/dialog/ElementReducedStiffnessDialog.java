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

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.ListIterator;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import PROVISORIO.HypothesisPanel;
import PROVISORIO.NewMatrixViewTableDialog;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/
public class ElementReducedStiffnessDialog {
	
	private static final long serialVersionUID = 1L;
	private InternalInterfaceLearn parent;
	TabbedDialog dlg = new TabbedDialog();
	
	/**
	 * Constructor method, calling super with the especific title.
	 *
	 * @param parent The parent of the class.
	 * @see gui.Interface
	 */
	public ElementReducedStiffnessDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		execute();
	}
	
	private void execute() throws DialogException {
		
		Element elm = ((LearnController)parent.getView().getController()).getElementsSelection().get(0);
		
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
		
		nodsList = elm.getIncidence().listIterator();
		boolean[] restraints = new boolean[kMatrix.getNumCol()];
		cont = 0;
		while(nodsList.hasNext()){
			Node node = nodsList.next();
			PointValues pv = node.getNodeValues(Node.RESTRAINTS);
			if(pv!=null){
				PointValues labels = node.getNodeValues(Node.DOF_LABELS);
				
				for(int j=0;j<labels.getSize();j++){
					if(labels.getStringPointValue(j).equals("Dx") && pv.getBooleanPointValue(j)){
						restraints[cont]=true;
					}
					if(labels.getStringPointValue(j).equals("Dy") && pv.getBooleanPointValue(j)){
						restraints[cont]=true;
					}
					if(labels.getStringPointValue(j).equals("Dz") && pv.getBooleanPointValue(j)){
						restraints[cont]=true;
					}
					if(labels.getStringPointValue(j).equals("Rx") && pv.getBooleanPointValue(j)){
						restraints[cont]=true;
					}
					if(labels.getStringPointValue(j).equals("Ry") && pv.getBooleanPointValue(j)){
						restraints[cont]=true;
					}
					if(labels.getStringPointValue(j).equals("Rz") && pv.getBooleanPointValue(j)){
						restraints[cont]=true;
					}
					cont++;
				}
			} else {
				cont += node.getNodeValues(Node.DOF_LABELS).getSize();
			}
		}
		
		JTextField[][] kMatrixField = new JTextField[kMatrix.getNumRow()][kMatrix.getNumCol()];
		for(int i =0; i< kMatrix.getNumRow(); i++){
			for(int j=0; j< kMatrix.getNumCol(); j++){
				if(restraints[i] || restraints[j]){
					kMatrixField[i][j] = new JTextField("-");
					kMatrixField[i][j].setColumns(7);
					kMatrixField[i][j].setToolTipText("Equation ["+label[i]+"]["+label[j]+"] of the element "+elm.getLabel()+"  Stiffness Matrix");
					kMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
					kMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
					kMatrixField[i][j].setEditable(false);
	            }
	            else{
	            	kMatrixField[i][j] = new DecimalField(kMatrix.getElement(i,j), 7, formatNumber());
					kMatrixField[i][j].setToolTipText("Equation ["+label[i]+"]["+label[j]+"] of the element "+elm.getLabel()+"  Stiffness Matrix");
					kMatrixField[i][j].setBorder(BorderFactory.createEmptyBorder());
					kMatrixField[i][j].setHorizontalAlignment(SwingConstants.CENTER);
					kMatrixField[i][j].setEditable(false);
	            }
			}
		}
		String[] colNames = new String[kMatrix.getNumCol()];
		for(int k=0; k<kMatrix.getNumCol(); k++)
			colNames[k] = "";
		
		NewMatrixViewTableDialog kRedMatrixDlg = new NewMatrixViewTableDialog("kred", kMatrixField);
		HypothesisPanel f = new HypothesisPanel(kRedMatrixDlg, "kred", "=");
		dlg.addTab(elm.getLabel(), f);
    }
		
    public void showDialog(){
    	dlg.showDialog(parent, "Element Reduced Stiffness Matrix");
    }
    
    //Number Format
	private NumberFormat formatNumber(){
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
        return fmt;
	}
}
