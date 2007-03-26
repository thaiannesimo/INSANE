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
package br.ufmg.dees.insane.ui.rich.learn.learn_view.element_view.command;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.model.disc.element.Element;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnInterface;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
*
* @author Moreira, Renata & Pitangueira, Roque
* @since May 2005
*/
public class ElmEquilibriumDialog {

	private static final long serialVersionUID = 1L;
	private LearnInterface parent;
	
	/**
	 * Constructor method, calling super with the especific title.
	 *
	 * @param parent The parent of the class.
	 * @see gui.Interface
	 */
	public ElmEquilibriumDialog(LearnInterface parent) {
		this.parent = parent;
			
		ArrayList sel = this.parent.getView().getController().getSelection();
		ListIterator selLI = sel.listIterator();
		while(selLI.hasNext()){
			Element elm = (Element)selLI.next();
			IMatrix km = elm.globalStiffnessMatrix();
			IVector gf = elm.globalEquivalentForceVector();
			
			Double[][] kMatrix = new Double[km.getNumRow()][km.getNumCol()];
			for(int i =0; i< km.getNumRow(); i++)
				for(int j=0; j<km.getNumCol(); j++)
					kMatrix[i][j]= new Double(km.getElement(i,j));
			
			Double[][] fVector = new Double[gf.getSize()][1];
			for(int i =0; i< gf.getSize(); i++)
				for(int j =0; j<1; j++)
				fVector[i][j]= new Double(gf.getElement(i));
		
			// Da Lu
			//String[] metodos={"","",""};
			//JanelaTPGUI2 f = new JanelaTPGUI2(metodos, par, kMatrix, fVector);
			//f.getMenuPanel().setParametro(km.getNumRow());
			//f.setVisible(true);
			
			
		
		}
    }
	/*	
    public int showDialog(){
    	return this.dlg.showDialog();
    }*/

	
}
