/*
 * > /*
 >  * INSANE - Interactive Structural Analysis Environment
 >  *
 >  * Copyright (C) 2003-2004
 >  * Universidade Federal de Minas Gerais
 >  * Escola de Engenharia
 >  * Departamento de Engenharia de Estruturas
 >  *
 >  * Author's email :     insane@dees.ufmg.br
 >  * Author's Website :   http://www.dees.ufmg.br/insane
 >  *
 >  * This program is free software; you can redistribute it and/or
 >  * modify it under the terms of the GNU General Public License
 >  * as published by the Free Software Foundation; either version 2
 >  * of the License, or any later version.
 >  *
 >  * This program is distributed in the hope that it will be useful,
 >  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 >  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 >  * GNU General Public License for more details.
 >  *
 >  * You should have received a copy of the GNU General Public License
 >  * along with this program; if not, write to the Free Software
 >  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
 > 1307, USA.
 *
 */
package PROVISORIO;

import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.IVector;

//********************************************************************************************************
	
/**
 * @author Nicoliello, Renata & Pitangueira, Roque
 * @since Junho 2005
 */
public class InverseMapingCommand implements Command {

	private InternalInterfaceLearn parent;

//********************************************************************************************************
		
	/** Creates new AutomaticEquationsCommand */
	public InverseMapingCommand(InternalInterfaceLearn parent) {
		this.parent = parent;
	}

//********************************************************************************************************
		
	/** Creates new AutomaticEquationsCommand */
	public InverseMapingCommand() {
	}

//********************************************************************************************************
		
	/** Execute method. */
	public void execute() {
		Element elm = parent.getAssembler().getModel().getElementsList().get(3);
		IVector xyz = new IVector(3);
		xyz.setElement(0, 2.0);
		xyz.setElement(1, 2.0/3.0);
		xyz.setElement(2, 0.0);
		IVector xyzfinal = InverseMaping.getInversePoint(elm, xyz, 50, 0.01);
		for(int i = 0; i < xyzfinal.getSize(); i++){
			System.out.println(xyzfinal.getElement(i));
		}
		
	}

//********************************************************************************************************
		
	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {
	}

//********************************************************************************************************
		
	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {
	}

//********************************************************************************************************
}
