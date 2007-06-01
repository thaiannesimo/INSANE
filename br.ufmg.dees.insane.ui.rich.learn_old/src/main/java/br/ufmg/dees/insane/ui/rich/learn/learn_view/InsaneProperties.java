package br.ufmg.dees.insane.ui.rich.learn.learn_view;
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

/**
 * A class containing the properties of INSANE
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since August 2004
 */
public class InsaneProperties {
	
	private String aboutText;
	private String version;
	private String date;
	
//*****************************************************************************
	
	/** Constructor */
	InsaneProperties() {
		date = "August 2004";
		version = "0.1";
		
		//"||" is the line separator which may be used by a StringTokenizer object
		aboutText = "INSANE is brought to you by || ||";
		aboutText += "Universidade Federal de Minas Gerais" + "||";
		aboutText += "Escola de Engenharia" + "||";
		aboutText += "Departamento de Engenharia de Estruturas" + "||";
		aboutText += " || || ||";
		aboutText += "The INSANE team || ||";
		aboutText += "Flavio Torres da Fonseca" + "||";
		aboutText += "Krishna Caldas" + "||";
		aboutText += "Marco Ant\u00F4nio Brugiolo" + "||";
		aboutText += "Roque Luiz Pitangueira" + "||";
		aboutText += "Tobias Jos\u00E9 Ceolin" + "||";
		aboutText += " || || ||";
		aboutText += "For comments, feedback and bug reports," + "||";
		aboutText += "please send a mail to" + "|| ||";
		aboutText += "insane@dees.ufmg.br" + "||";
		aboutText += " || || ||";
		aboutText += "For their financial support, we'd like to thank" + "|| ||";
		aboutText += "ProGrad - UFMG" + "||";
		aboutText += "CNPq" + "||";
		aboutText += " || || ||";
		aboutText += "We'd also like to thank the users for their" + "||";
		aboutText += "help in testing and improving this program." + "||";
		aboutText += " || || ||";
		aboutText += "Belo Horizonte, Minas Gerais, Brazil" + "||";
		aboutText += this.getDate() + "||";
	}
	
//*****************************************************************************
	
	/** Returns the about text.
	* @return The aboutText.
	*/
	public String getAboutText() {
		return aboutText;
	}
	
//*****************************************************************************
	
	/** Sets the about text.
	* @param a The desired aboutText
	*/
	public void setAboutText(String a) {
		aboutText = a;
	}
	
//*****************************************************************************
	
	/** Returns the version of INSANE.
	* @return The version of INSANE.
	*/
	public String getVersion(){
		return version;
	}
	
//*****************************************************************************
	
	/** Returns the version of INSANE.
	* @param a The desired version.
	*/
	public void setVersion(String a){
		version = a;
	}
	
//*****************************************************************************
	
	/** Returns the date of INSANE.
	* @return The date of INSANE.
	*/
	public String getDate(){
		return date;
	}
	
//*****************************************************************************
	
	/** Returns the date of INSANE.
	* @param a The desired date.
	*/
	public void setDate(String a){
		date = a;
	}
	
//*****************************************************************************
}
