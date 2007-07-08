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


/** A class representing Solver
 * @author CENOURA!!!
 * @since 14/08/2005
 */
public class SolverISN {
    
    public static void main(String[] args) {
        String fileName;
		if(args.length != 0){
			fileName = args[0];
		}
		else{
			System.out.println("Informe o nome de arquivo de entrada\n");
			fileName = Teclado.lerString();
			fileName = fileName.trim();
		}
		PersistenceAsXML p = new PersistenceAsXML();
		PersistenceAsInsane o = new PersistenceAsInsane();
        o.fillInsaneFromFile(fileName+".isn");
        
        o.getModel().addObserver(o);
        o.getModel().addObserver(p);
        o.getSolution().setLabel(fileName);
        
        p.setModel(o.getModel());
        p.setSolution(o.getSolution());
        
        try {
			o.getSolution().execute();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }
}