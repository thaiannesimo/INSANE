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
package br.ufmg.dees.insane.persistence;

 /** A class that generates a .isn file from a xml file not yet solved
  * 
  * This class was created to be possible draw the model at the InsaneWebService 
  *  
  * @author Camara,Luciana
  * @since 01/07/2007
  */
public class GenerateIsnNotSolved {
	
	public static void generateISN(String xmlFileName,String isnFileName) throws Exception{
		try{
		PersistenceAsXML_XSD_Axiom p = new PersistenceAsXML_XSD_Axiom();
		PersistenceAsInsane o = new PersistenceAsInsane();
		p.fillInsaneFromFile(xmlFileName+".xml");		
		p.getSolution().setLabel(xmlFileName);		
		o.setModel(p.getModel());
		o.setSolution(p.getSolution());
		PersistenceAsInsane.fileName = isnFileName;
		o.fillFileFromModel();
		}
		catch (Exception e) {			
			throw new Exception("ERROR at persistence.generateISN "+e.getLocalizedMessage());
		}

	}// end of generateISN

}
