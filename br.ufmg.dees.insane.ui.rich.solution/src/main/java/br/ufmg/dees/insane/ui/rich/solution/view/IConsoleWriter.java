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
package br.ufmg.dees.insane.ui.rich.solution.view;

import java.util.ResourceBundle;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.persistence.PersistenceAsInsane;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.ui.rich.postp.view.ConsolePostp;

/**
 * @author Samuel Penna, Roque Pitangueira
 * @since 14/12/2006
 */
class IConsoleWriter implements Runnable {
	private final InsaneInterface parent;
	private final PersistenceAsXML p;

	/**
	 * Constructor method.
	 * @param parent Parent interface.
	 * @param p PersistenceAsXML
	 * @param o PersistenceAsInsane
	 */
	public IConsoleWriter(InsaneInterface parent, PersistenceAsXML p, PersistenceAsInsane o) {
		this.parent = parent;
		this.p = p;
	}

	/**
	 * Runs class.
	 */
	public void run() {
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichSolution", parent.getCurrentLocale());
		try {
			Thread.sleep(50);
			ConsolePostp console = new ConsolePostp();
			console.validate();
			this.p.getSolution().addObserver(console);
			(this.parent).addInternalFrame(console);
			console.toFront();
		} catch (Exception e) {
			System.out.println(bundle.getString("gmThreadError") + " IConsoleWriter");
		}
	}

}
