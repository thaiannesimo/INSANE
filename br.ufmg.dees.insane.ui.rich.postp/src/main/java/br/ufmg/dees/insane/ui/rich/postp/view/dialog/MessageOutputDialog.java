/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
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
 *
 */
package br.ufmg.dees.insane.ui.rich.postp.view.dialog;

import javax.swing.JOptionPane;

/**
 * Esta classe fornece metodos para leitura e saida de variaveis dos diversos
 * tipos atraves de dialogos na tela.
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since 29 de Abril de 2004
 */
public class MessageOutputDialog{
	
// *****************************************************************************
	
	/**
	 * Metodo que escreve uma variavel inteira em um JOptionPane.
	 * @param var Variavel a ser escrita.
	 * @param variableName Nome da variavel a ser escrita (Sera exibido no dialogo).
	 */
	public void write(int var, String variableName){
		String output = new String(variableName + " = " + String.valueOf(var));
		JOptionPane.showMessageDialog(null, output, "Output", JOptionPane.INFORMATION_MESSAGE);
	}
	
// *****************************************************************************
	
	/**
	 * Metodo que escreve uma variavel short em um JOptionPane.
	 * @param var Variavel a ser escrita.
	 * @param variableName Nome da variavel a ser escrita (Sera exibido no dialogo).
	 */
	public void write(short var, String variableName){
		String output = new String(variableName + " = " + String.valueOf(var));
		JOptionPane.showMessageDialog(null, output, "Output", JOptionPane.INFORMATION_MESSAGE);
	}
	
// *****************************************************************************
	
	/**
	 * Metodo que escreve uma variavel long em um JOptionPane.
	 * @param var Variavel a ser escrita.
	 * @param variableName Nome da variavel a ser escrita (Sera exibido no dialogo).
	 */
	public void write(long var, String variableName){
		String output = new String(variableName + " = " + String.valueOf(var));
		JOptionPane.showMessageDialog(null, output, "Output", JOptionPane.INFORMATION_MESSAGE);
	}
	
// *****************************************************************************
	
	/**
	 * Metodo que escreve uma variavel float em um JOptionPane.
	 * @param var Variavel a ser escrita.
	 * @param variableName Nome da variavel a ser escrita (Sera exibido no dialogo).
	 */
	public void write(float var, String variableName){
		String output = new String(variableName + " = " + String.valueOf(var));
		JOptionPane.showMessageDialog(null, output, "Output", JOptionPane.INFORMATION_MESSAGE);
	}
	
// *****************************************************************************
	
	/**
	 * Metodo que escreve uma variavel double em um JOptionPane.
	 * @param var Variavel a ser escrita.
	 * @param variableName Nome da variavel a ser escrita (Sera exibido no dialogo).
	 */
	public void write(double var, String variableName){
		String output = new String(variableName + " = " + String.valueOf(var));
		JOptionPane.showMessageDialog(null, output, "Output", JOptionPane.INFORMATION_MESSAGE);
	}
	
// *****************************************************************************
	
	/**
	 * Metodo que escreve uma variavel char em um JOptionPane.
	 * @param var Variavel a ser escrita.
	 * @param variableName Nome da variavel a ser escrita (Sera exibido no dialogo).
	 */
	public void write(char var, String variableName){
		String output = new String(variableName + " = " + String.valueOf(var));
		JOptionPane.showMessageDialog(null, output, "Output", JOptionPane.INFORMATION_MESSAGE);
	}
	
// *****************************************************************************
	
	/**
	 * Metodo que escreve uma String em um JOptionPane.
	 * @param message String a ser escrita (Sera exibido no dialogo).
	 */
	public void write(String message){
		JOptionPane.showMessageDialog(null, message, "Output", JOptionPane.INFORMATION_MESSAGE);
	}
	
}
