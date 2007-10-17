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
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;

/**
* @author Fernández, Luiz
* @since September 2007
*/

public class MatricialShapeDialog {
	
	private InternalInterfaceLearn parent;
	private TabbedDialog dialog = new TabbedDialog();
	private ResourceBundle bundle;
	
	public MatricialShapeDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		execute();
    }
	
	private void execute() {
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
				double[] nc = elm.getNaturalCoords(new IPoint3d(point.getCoords())).getCoords();
				for (int i = 0; i < nc.length; i++) {
					System.out.println(nc[i]);
				}
				IVector shape = elm.getShape().getShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix N = elm.getAnalysisModel().getStateVariableOperator(elm.getShape().getDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix()), shape, elm.getCartesianNodalCoordsMatrix());
			    
				DecimalField[][] nMatrix = new DecimalField[N.getNumRow()][N.getNumCol()];
				for(int i =0; i< N.getNumRow(); i++){
					for(int j=0; j<N.getNumCol(); j++){
						nMatrix[i][j] = new DecimalField(N.getElement(i,j), 7, formatNumber());
						nMatrix[i][j].setBorder(BorderFactory.createEmptyBorder());
						nMatrix[i][j].setHorizontalAlignment(SwingConstants.CENTER);
						nMatrix[i][j].setEditable(false);
					}
				}
				
				MatrixPanel NMatrixDlg = new MatrixPanel(nMatrix);
				HypothesisPanel f = new HypothesisPanel(NMatrixDlg, "N", "=");
				dialog.addTab(bundle.getString("uiMsgElement")+" "+elm.getLabel()+" \u2192 " +point.getId(), f);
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
    	dialog.showDialog(parent, bundle.getString("uiMatricialShapeDialog"));
    }

	public int getNumberOfTabs() {
		return dialog.getTablePane().getTabCount();
	}
		
}
