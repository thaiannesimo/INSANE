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
import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.BorderFactory;
import javax.swing.SwingConstants;

import PROVISORIO.HypothesisPanel;
import PROVISORIO.NewMatrixViewTableDialog;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/

public class BMatrixDialog {
	
	private static final long serialVersionUID = 1L;
	private InternalInterfaceLearn parent;
	TabbedDialog dlg = new TabbedDialog();
	
	/**
	 * Constructor method, calling super with the especific title.
	 *
	 * @param parent The parent of the class.
	 * 
	 */
	public BMatrixDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		execute();
	}
		
	/** Execute method. */
	public void execute() throws DialogException {
		
		Element elm = ((LearnController)parent.getView().getController()).getElementsSelection().get(0);
		ArrayList<Degeneration> ip = elm.getDegenerations();
		ListIterator<Degeneration> ipLI = ip.listIterator();
		
		String[] colNames = new String[parent.getAssembler().getModel().getNodesList().get(0).getNumberOfDegreesOfFreedom()*elm.getIncidence().size()];
		int count = 0;
		for(int l=0; l<elm.getIncidence().size(); l++){
			for(int i = 0;i<parent.getAssembler().getModel().getNodesList().get(0).getNumberOfDegreesOfFreedom();i++){
			    colNames[count] = ((Node)elm.getIncidence().get(l)).getLabel();
			    count++;
			}
		}
		
		while (ipLI.hasNext()){
			IMatrix B;
			Degeneration deg = ipLI.next();
			double[] nc = deg.getRepresentation().getNaturalcoords().toDouble();
			IVector shape = elm.getShape().getShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
			IMatrix derivedShape = elm.getShape().getDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
			IMatrix secondDerivedShape = elm.getShape().getSecondDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
			B = elm.getAnalysisModel().getInternalVariableOperator(derivedShape, secondDerivedShape, shape, elm.getCartesianNodalCoordsMatrix());
			
			DecimalField[][] bMatrix = new DecimalField[B.getNumRow()][B.getNumCol()];
			for(int i =0; i< B.getNumRow(); i++){
				for(int j=0; j<B.getNumCol(); j++){
					bMatrix[i][j] = new DecimalField(B.getElement(i,j), 7, formatNumber());
					bMatrix[i][j].setBorder(BorderFactory.createEmptyBorder());
					bMatrix[i][j].setHorizontalAlignment(SwingConstants.CENTER);
					bMatrix[i][j].setEditable(false);
				}
			}
			
			NewMatrixViewTableDialog BMatrixDlg = new NewMatrixViewTableDialog("B", bMatrix);
			
			HypothesisPanel f = new HypothesisPanel(BMatrixDlg, "B", "=");
			dlg.addTab(elm.getLabel()+"->"+deg.getLabel(), f);
		}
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
	
    public int showDialog(){
    	return dlg.showDialog(parent, "B Matrix");
    }

}
