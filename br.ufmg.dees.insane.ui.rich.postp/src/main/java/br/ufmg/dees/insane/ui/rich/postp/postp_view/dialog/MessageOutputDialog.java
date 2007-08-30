
package br.ufmg.dees.insane.ui.rich.postp.postp_view.dialog;

import javax.swing.JOptionPane;

/**
 * Esta classe fornece métodos para leitura e saída de variáveis dos diversos
 * tipos através de diálogos na tela.
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since 29 de Abril de 2004
 */
public class MessageOutputDialog{
	
// *****************************************************************************
	
	/**
	 * Método que escreve uma variável inteira em um JOptionPane.
	 * @param var Variável a ser escrita.
	 * @param variableName Nome da variável a ser escrita (Será exibido no
	 *        diálogo).
	 */
	public void write(int var, String variableName){
		String output = new String(variableName + " = " + String.valueOf(var));
		JOptionPane.showMessageDialog(null, output, "Output", JOptionPane.INFORMATION_MESSAGE);
	}
	
// *****************************************************************************
	
	/**
	 * Método que escreve uma variável short em um JOptionPane.
	 * @param var Variável a ser escrita.
	 * @param variableName Nome da variável a ser escrita (Será exibido no
	 *        diálogo).
	 */
	public void write(short var, String variableName){
		String output = new String(variableName + " = " + String.valueOf(var));
		JOptionPane.showMessageDialog(null, output, "Output", JOptionPane.INFORMATION_MESSAGE);
	}
	
// *****************************************************************************
	
	/**
	 * Método que escreve uma variável long em um JOptionPane.
	 * @param var Variável a ser escrita.
	 * @param variableName Nome da variável a ser escrita (Será exibido no
	 *        diálogo).
	 */
	public void write(long var, String variableName){
		String output = new String(variableName + " = " + String.valueOf(var));
		JOptionPane.showMessageDialog(null, output, "Output", JOptionPane.INFORMATION_MESSAGE);
	}
	
// *****************************************************************************
	
	/**
	 * Método que escreve uma variável float em um JOptionPane.
	 * @param var Variável a ser escrita.
	 * @param variableName Nome da variável a ser escrita (Será exibido no
	 *        diálogo).
	 */
	public void write(float var, String variableName){
		String output = new String(variableName + " = " + String.valueOf(var));
		JOptionPane.showMessageDialog(null, output, "Output", JOptionPane.INFORMATION_MESSAGE);
	}
	
// *****************************************************************************
	
	/**
	 * Método que escreve uma variável double em um JOptionPane.
	 * @param var Variável a ser escrita.
	 * @param variableName Nome da variável a ser escrita (Será exibido no
	 *        diálogo).
	 */
	public void write(double var, String variableName){
		String output = new String(variableName + " = " + String.valueOf(var));
		JOptionPane.showMessageDialog(null, output, "Output", JOptionPane.INFORMATION_MESSAGE);
	}
	
// *****************************************************************************
	
	/**
	 * Método que escreve uma variável char em um JOptionPane.
	 * @param var Variável a ser escrita.
	 * @param variableName Nome da variável a ser escrita (Será exibido no
	 *        diálogo).
	 */
	public void write(char var, String variableName){
		String output = new String(variableName + " = " + String.valueOf(var));
		JOptionPane.showMessageDialog(null, output, "Output", JOptionPane.INFORMATION_MESSAGE);
	}
	
// *****************************************************************************
	
	/**
	 * Metodo que escreve uma String em um JOptionPane.
	 * @param message String a ser escrita (Sera exibido no diálogo).
	 */
	public void write(String message){
		JOptionPane.showMessageDialog(null, message, "Output", JOptionPane.INFORMATION_MESSAGE);
	}
	
}
