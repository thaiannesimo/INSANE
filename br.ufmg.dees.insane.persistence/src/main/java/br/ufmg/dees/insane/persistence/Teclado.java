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

import java.io.IOException;

/**
 * Class to keyboard input.
 * IT MUST BE DELETED!!!
 * @author Roque Pitangueira
 *
 */
public class Teclado {

	/**
	 * Le e retorna uma String do teclado.
	 * @return string
	 */
	public static String lerString() {
		String palavra = "";
		int letra;

		try {

			do {
				letra = System.in.read();
				palavra = palavra + (char) letra;
			} while ((char) letra != '\n');

			return palavra;

		} catch (IOException e) {
			return palavra;
		}

	}

	/**
	 * Le e retorna um numero inteiro.
	 * @return int
	 */ 
	 public static int lerInt() {
		 String intText;
		 boolean ok;
		 Integer num = new Integer(0); // criando o objeto Integer

		 do {
			 ok = true;

			 try {
				 intText = lerString(); // lendo uma string pelo teclado
				 intText = intText.trim(); // removendo os espacos no inicio da string
				 num = Integer.valueOf(intText.trim()); // converte string para inteiro
			 } catch (NumberFormatException e) {
				 ok = false;
				 System.out.println("\nLerInt(): Erro na entrada de dados\n");
			 }

		 } while (!ok);

		 return num.intValue(); // retornando o numero lido
	 } 


	 /**
	  * le e retorna um double.
	  * @return double
	  */
	public static double lerDouble() {
		String doubleText;
		boolean ok;
		Double num = new Double(0.0); // Criando um objeto Double

		do {
			ok = true;

			try {
				doubleText = lerString(); // lendo uma string pelo teclado
				doubleText = doubleText.trim(); // removendo espacos no inicio da string
				num = Double.valueOf(doubleText); // convertendo string para double
			} catch (NumberFormatException e) {
				ok = false;
				System.out.println("\nLerDouble(): Erro na entrada de dados\n");
			}

		} while (!ok);

		return num.doubleValue(); // retornando o numero lido 
	}

	/**
	 * tecleEnter.
	 */
	public static void tecleEnter() {
		int letra;

		try {

			do {
				letra = System.in.read();
			} while ((char) letra != '\n'); // repete ate' letra ser ENTER

		} catch (IOException e) {
		}

	}

	/**
	 * pausar.
	 */
	public static void pausar() {
		System.out.print("\n <- Tecle Enter -> ");
		tecleEnter();
	}

}
