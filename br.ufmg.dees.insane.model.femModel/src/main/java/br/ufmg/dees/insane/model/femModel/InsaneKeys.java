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
package br.ufmg.dees.insane.model.femModel;

import java.util.ArrayList;


/**
 * Class representing Model
 * @author  Penna, S.S, Fonseca, Flávio, Pitangueira, Roque
 * @since  Jul 27, 2005
 */
public final class InsaneKeys {
    
	public static ArrayList<String> getNodeKeys(){
		ArrayList<String> keys = new ArrayList<String>();
		
		//Nodal States variables
		keys.add("STATE_VARIABLE-Dx");
		keys.add("STATE_VARIABLE-Dy");
		keys.add("STATE_VARIABLE-Dz");
		keys.add("STATE_VARIABLE-MRx");
		keys.add("STATE_VARIABLE-MRy");
		keys.add("STATE_VARIABLE-MRz");
		keys.add("STATE_VARIABLE-Rx");
		keys.add("STATE_VARIABLE-Ry");
		keys.add("STATE_VARIABLE-Rz");
		keys.add("STATE_VARIABLE-Rxy");
		keys.add("STATE_VARIABLE-Rxz");
		keys.add("STATE_VARIABLE-Ryz");
		keys.add("STATE_VARIABLE-Rn");
		keys.add("STATE_VARIABLE-Rt");
		
		return keys;
	}
	
	public static ArrayList<String> getElementsKeys(){
		ArrayList<String> keys = new ArrayList<String>();
		
		//Element Internal variables
		//To Kirchhoff Plate
		keys.add("Wxx");
		keys.add("Wyy");
		keys.add("2Wxy");
		//To Plane Stress, Plane Strain and Axissimetric
		keys.add("EpsilonXX");
		keys.add("EpsilonYY");
		keys.add("GamaXY");
		//To Polar Plane Stress, Polar Plane Strain 
		keys.add("GAMAxx");
		keys.add("GAMAxy");
		keys.add("GAMAyx");
		keys.add("GAMAyy");
		keys.add("KxzLf");
		keys.add("KyzLf");
		
		//Element Internal dual Variables
		//To Kirchhoff Plate
		keys.add("Mxx");
		keys.add("Myy");
		keys.add("Mxy");
		//To Plane Stress, Plane Strain and Axissimetric
		keys.add("SigmaXX");
		keys.add("SigmaYY");
		keys.add("TauXY");
		//To Polar Plane Stress, Polar Plane Strain 
		keys.add("SIGMAxx");
		keys.add("SIGMAxy");
		keys.add("SIGMAyx");
		keys.add("SIGMAyy");
		keys.add("MIxz/Lf");
		keys.add("MIyz/Lf");
			
		return keys;
	}
	
	
	
   
}