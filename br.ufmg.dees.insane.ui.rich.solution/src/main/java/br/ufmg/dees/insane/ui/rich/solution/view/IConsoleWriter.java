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

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.persistence.PersistenceAsInsane;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.ui.rich.postp.view.ConsolePostp;

/**
 * @author Penna, S. S., Pitangueira, Roque
 * @since 14/12/2006
 */
class IConsoleWriter implements Runnable{
    private final InsaneInterface parent;
    private final PersistenceAsXML p;

    public IConsoleWriter(InsaneInterface parent, PersistenceAsXML p,PersistenceAsInsane o){
	this.parent = parent;
	this.p = p;
    }

    public void run() {
	try{
	    Thread.sleep(50);
	    ConsolePostp console = new ConsolePostp();
	    console.validate();
	    this.p.getSolution().addObserver(console);
	    (this.parent).addInternalFrame(console);
	    console.toFront();
	}catch (Exception e){
	    System.out.println("Thread error IConsoleWriter");
	}
    }

//  *************************************************************************************
}// end class