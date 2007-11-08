/*
 * > /*
 >  * INSANE - Interactive Structural Analysis Environment
 >  *
 >  * Copyright (C) 2003-2004
 >  * Universidade Federal de Minas Gerais
 >  * Escola de Engenharia
 >  * Departamento de Engenharia de Estruturas
 >  *
 >  * Author's email :     insane@dees.ufmg.br
 >  * Author's Website :   http://www.dees.ufmg.br/insane
 >  *
 >  * This program is free software; you can redistribute it and/or
 >  * modify it under the terms of the GNU General Public License
 >  * as published by the Free Software Foundation; either version 2
 >  * of the License, or any later version.
 >  *
 >  * This program is distributed in the hope that it will be useful,
 >  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 >  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 >  * GNU General Public License for more details.
 >  *
 >  * You should have received a copy of the GNU General Public License
 >  * along with this program; if not, write to the Free Software
 >  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
 > 1307, USA.
 *
 */

package br.ufmg.dees.insane.commons;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * A class containing the properties of INSANE
 * 
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since August 2004 - Last Modified: April 2007 
 */
public class InsaneProperties {
	
//*****************************************************************************
	
	/** Constructor */
	public InsaneProperties() {
	}
	
//*****************************************************************************
	
	/** Returns the about text.
	* @return The aboutText.
	*/
	public String getAboutText(Locale currentLocale) {
		
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", currentLocale);
		
		//"||" is the line separator which may be used by a StringTokenizer object
		String aboutText;
		aboutText = bundle.getString("about1") + "|| ||";
		aboutText += "Universidade Federal de Minas Gerais" + "||";
		aboutText += "Escola de Engenharia" + "||";
		aboutText += "Departamento de Engenharia de Estruturas" + "||";
		aboutText += " || || ||";
		aboutText += bundle.getString("about2") + "|| ||";
		aboutText += "Alda Carolina de Carvalho" + "||";
		aboutText += "Flavio Torres da Fonseca" + "||";
		aboutText += "Jamile Salim Fuina" + "||";
		aboutText += "Kelson Pothin Wolff" + "||";
		aboutText += "Krishna Caldas" + "||";
		aboutText += "Leibnitz Germanio" + "||";
		aboutText += "Luciana Sampaio Camara" + "||";
		aboutText += "Luiz Henrique da Silva Fern\u00E1ndez" + "||";
		aboutText += "Marco Ant\u00F4nio Brugiolo" + "||";
		aboutText += "Marcos Torres da Fonseca" + "||";
		aboutText += "Rafaela Ferraz" + "||";
		aboutText += "Reginaldo Lopes Ferreira" + "||";
		aboutText += "Renata Nicoliello Moreira" + "||";
		aboutText += "Roque Luiz Pitangueira" + "||";
		aboutText += "Samir Silva Saliba" + "||";
		aboutText += "Samuel Silva Penna" + "||";
		aboutText += "Tobias Jos\u00E9 Ceolin" + "||";
		aboutText += " || || ||";
		aboutText += bundle.getString("about3") + "||";
		aboutText += bundle.getString("about4") + "|| ||";
		aboutText += "insane@dees.ufmg.br" + "||";
		aboutText += " || || ||";
		aboutText += bundle.getString("about5") + "|| ||";
		aboutText += "ProGrad - UFMG" + "||";
		aboutText += "CNPq" + "||";
		aboutText += "CAPES" + "||";
		aboutText += "FAPEMIG" + "||";
		aboutText += " || || ||";
		aboutText += bundle.getString("about6") + "||";
		aboutText += bundle.getString("about7") + "||";
		aboutText += " || || ||";
		aboutText += "Belo Horizonte, Minas Gerais, "+ bundle.getString("about8") + "||";
		aboutText += this.getDate(currentLocale) + "||";
		return aboutText;
	}
	
//*****************************************************************************
	
	/** Returns the version of INSANE.
	* @return The version of INSANE.
	*/
	public String getVersion(){
		String version = "2.0 BETA";
		return version;
	}
	
//*****************************************************************************
	
	/** Returns the date of INSANE.
	* @return The date of INSANE.
	*/
	public String getDate(Locale currentLocale){
		ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", currentLocale);
		String date = bundle.getString("month4") + " 2007";
		return date;
	}
	
//*****************************************************************************
}
