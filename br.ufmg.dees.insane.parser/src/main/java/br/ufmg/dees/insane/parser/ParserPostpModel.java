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

package br.ufmg.dees.insane.parser;


import br.ufmg.dees.insane.model.postp.oldPostpModel.OldGeoPostpModel;

/**
 * 
 * @author Samuel Silva Penna
 * @since 14/06/2006
 */
public interface ParserPostpModel {

	/**
	 * The method fill a post processor model from anther model.
	 * @throws Exception The exception in order to not break the execution when runned
	 * by web Service - substitution of system.exit
	 */
	public void fillPostpModel() throws Exception;
	
	/**
	 * The method returns a geometric model.
	 * @return a geometric model
	 */
	public OldGeoPostpModel getGeoPostpModel();
	
	/**
	 * The method set a geometric model.
	 * @param model The geomtreic model
	 */
	public void setGeoPostpModel(OldGeoPostpModel model);
	
} //end of this interface
