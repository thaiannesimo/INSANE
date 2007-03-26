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
package br.ufmg.dees.insane.reports;

import org.xml.sax.InputSource;

import br.ufmg.dees.insane.model.Model;

public class ModelInputSource extends InputSource {
	
    private Model model;
	
//********************************************************************************
	
    /**
     * Constructor for the ModelInputSource
     * @param model The Model object to use
     */
    public ModelInputSource(Model model) {
        this.model = model;
    }
	
//********************************************************************************
	
    /**
     * Returns the Model.
     * @return model
     */
    public Model getModel() {
        return model;
    }
	
//********************************************************************************
	
    /**
     * Sets the model.
     * @param model The Model to set
     */
    public void setModel(Model model) {
        this.model = model;
    }
	
//********************************************************************************
}

