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
package br.ufmg.dees.insane.ui.rich.learn.view.dialog;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import PROVISORIO.HypothesisPanel;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.commons.view.MatrixPanel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/**
* @author Fern�ndez, Luiz
* @since September 2007
*/

public class ElementReducedForcesDialog {
	
	private InternalInterfaceLearn parent;
	private TabbedDialog dialog = new TabbedDialog();
	private ResourceBundle bundle;
	
	public ElementReducedForcesDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		execute();
	}
	
	private void execute() {
		ListIterator<Vertex> it = ((LearnController)parent.getView().getController()).getPoints().listIterator();
		ArrayList<Element> elmList = new ArrayList<Element>();
		while (it.hasNext()){
			Vertex point = it.next();
			ArrayList<Element> containsElements = ((LearnController)parent.getView().getController()).containsElements(point.getCoords());
			for (int i = 0; i < containsElements.size(); i++) {
				if (!elmList.contains(containsElements.get(i))) {
					elmList.add(containsElements.get(i));
				}
			}
		}

		ListIterator<Element> elmIt = elmList.listIterator();
		while(elmIt.hasNext()){
			Element elm = elmIt.next();
			//Stiffness Matrix
			IVector feReducedVector = null;
			try {
				feReducedVector = elm.getE(); 
			} catch (Exception e) {
				e.printStackTrace();
			} 

			ListIterator<ElementNode> nodsList = elm.getIncidence().listIterator();
			nodsList = elm.getIncidence().listIterator();
			boolean[] restraints = new boolean[feReducedVector.getSize()];
			int cont = 0;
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

			JTextField[][] feReducedVectorField= new JTextField[feReducedVector.getSize()][1];
			for(int i =0; i< feReducedVector.getSize(); i++){
				if(restraints[i]){
					feReducedVectorField[i][0] = new JTextField("-");
					feReducedVectorField[i][0].setColumns(7);
					feReducedVectorField[i][0].setBorder(BorderFactory.createEmptyBorder());
					feReducedVectorField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
					feReducedVectorField[i][0].setEditable(false);
				}
				else{
					feReducedVectorField[i][0] = new DecimalField(feReducedVector.getElement(i), 7, formatNumber());
					feReducedVectorField[i][0].setBorder(BorderFactory.createEmptyBorder());
					feReducedVectorField[i][0].setHorizontalAlignment(SwingConstants.CENTER);
					feReducedVectorField[i][0].setEditable(false);
				}
			}

			MatrixPanel feRedVectorDlg = new MatrixPanel(feReducedVectorField);
			HypothesisPanel f = new HypothesisPanel(feRedVectorDlg, "f red", "=");
			dialog.addTab(bundle.getString("uiMsgElement")+" "+elm.getLabel(), f);
		}
	}
		
    public void showDialog(){
    	dialog.showDialog(parent, bundle.getString("uiElementReducedForcesDialog"));
    }

	private NumberFormat formatNumber(){
		DecimalFormat fmt = new DecimalFormat();
        DecimalFormatSymbols fsym = new DecimalFormatSymbols();
        fsym.setDecimalSeparator('.');
        fmt.setDecimalFormatSymbols(fsym);
        fmt.applyPattern("0.000E00");
        return fmt;
	}
	
	public int getNumberOfTabs() {
		return dialog.getTablePane().getTabCount();
	}
}
