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
package br.ufmg.dees.insane.persistence;

/** 
 * A class that generates a .isn file from a xml file not yet solved.
 * This class was created to be possible draw the model at the InsaneWebService 
 * @author Luciana Camara
 * @since 01/07/2007
 */
public class GenerateIsnNotSolved {

	/**
	 * Generates isn file.
	 * @param xmlFileName xml filename
	 * @param isnFileName  isn filename
	 * @throws Exception  An Exception can be thrown
	 */
	public static void generateISN(String xmlFileName, String isnFileName) throws Exception {
		try {
			PersistenceAsXML p = new PersistenceAsXML();
			PersistenceAsInsane o = new PersistenceAsInsane();
			p.fillInsaneFromFile(xmlFileName + ".xml");		
			p.getSolution().setLabel(xmlFileName);		
			o.setModel(p.getModel());
			o.setSolution(p.getSolution());
			PersistenceAsInsane.setFileName(isnFileName);
			o.fillFileFromModelOutputData();
		} catch (Exception e) {			
			throw new Exception("ERROR at persistence.generateISN " + e.getLocalizedMessage());
		}

	}

}
