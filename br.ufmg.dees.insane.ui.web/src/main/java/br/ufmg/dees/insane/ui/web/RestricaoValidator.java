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
package br.ufmg.dees.insane.ui.web;

import org.apache.tapestry.IMarkupWriter;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.form.FormComponentContributorContext;
import org.apache.tapestry.form.IFormComponent;
import org.apache.tapestry.form.ValidationMessages;
import org.apache.tapestry.form.validator.Validator;
import org.apache.tapestry.valid.ValidatorException;

/**
*A class to validate the nodes restrictions.
*
*@author Camara, Luciana
*@version 1.0
*@since Julho 2006
*/

public class RestricaoValidator implements Validator {
	private RestricoesValidas restricoesValidas;
	public void setRestricoesValidas(RestricoesValidas rests) {
		this.restricoesValidas = rests;
	}
	// "object" é a string da restrição do nó
	
	public void validate(IFormComponent field,ValidationMessages messages,Object object) 
	throws ValidatorException {
		String restricao = (String) object;		
		if (!restricoesValidas.isKnown(restricao)) {
		throw new ValidatorException("Valor da restrição invalida!", null);
		}
	}
	// valores "null" são aceitos?
	public boolean getAcceptsNull() {
		return true;
	}
	public void renderContribution(
			IMarkupWriter writer, IRequestCycle cycle,
			FormComponentContributorContext context, IFormComponent field) {
	}
	// o campo é necessário?
	public boolean isRequired() {
		return true;
	}
}
