/*
 *  INSANE - Interactive Structural Analysis Environment
 *
 *  Copyright (C) 2003-2006
 *  Universidade Federal de Minas Gerais
 *  Escola de Engenharia
 *  Departamento de Engenharia de Estruturas
 *
 *  Author's email :    insane@dees.ufmg.br
 *  Author's website :  http://www.dees.ufmg.br/insane
 *
 *  This program is free software; you can redistribute it and/or
 *  modify it under the terms of the GNU General Public License
 *  as published by the Free Software Foundation; either version 2
 *  of the License, or any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */
package client;
/**
 *  This class is util for testing the ProgramClient.java
 *   which uses a program call to solve a model via WebService
 *
 *@author     Luciana
 *@created    May 17, 2007
 *@since      26/05/2007
 */
public class TesterLu {
	public static void main(String[] args) {
        //String fileName="kelson1_xsd.xml";
		String fileName="FlexPuraEquilQ8EPlast_xsd.xml";
        try{
        	ProgramClient.runService(fileName);
        	 System.out.println("File: "+fileName+" solved! ");
        }
        catch (Exception e) {
        	System.out.println("Could not solve the File: "+fileName+" \n ");
        	System.out.println(e.getMessage());
		}        
	}
}
