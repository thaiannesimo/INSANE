/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2004
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.dees.ufmg.br/insane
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
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
 * 1307, USA.
 *
 */

package br.ufmg.dees.insane.ui.rich.solution.view;

import javax.swing.JFrame;

import br.ufmg.dees.insane.persistence.PersistenceAsXML_XSD_Axiom;
import br.ufmg.dees.insane.solution.EquilibriumPath;

/**
 * This Class starts the console writer in case of non-synchronized process
 * @author Penna, S. S., Pitangueira, Roque
 * @since 14/12/2006
 */
public class ShowConsoleWriter implements Runnable{
	private PersistenceAsXML_XSD_Axiom p;
	private JFrame parent;
	private InsaneStepConsoleWriter console;

	public ShowConsoleWriter(JFrame parent, PersistenceAsXML_XSD_Axiom p){
		this.p = p;
		this.parent = parent;
		this.console = new InsaneStepConsoleWriter();
	}

	public void run() {
		try{
			//Thread.sleep(100);
			console.setLocationRelativeTo(parent);
			console.validate();
			console.setVisible(true);
			if(this.p.getSolution() instanceof EquilibriumPath){
				this.p.getSolution().addObserver(console);
			}else{
				this.p.getModel().addObserver(console);
			}
			console.toFront();

		}catch (Exception e){
			System.out.println("Thread error 1");
		}
	}

	public InsaneStepConsoleWriter getConsole() {
		return console;
	}

	public void setConsole(InsaneStepConsoleWriter console) {
		this.console = console;
	}

}//*************************** end class *************************