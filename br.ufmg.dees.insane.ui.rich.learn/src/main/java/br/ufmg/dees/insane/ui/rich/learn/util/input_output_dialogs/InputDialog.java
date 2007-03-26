package br.ufmg.dees.insane.ui.rich.learn.util.input_output_dialogs;
import javax.swing.JOptionPane;

/**
 * Esta classe fornece métodos para leitura e saída de variáveis
 * dos diversos tipos através de diálogos na tela.
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @since 29 de Abril de 2004
 */
public class InputDialog{
	
	private String input;

//*****************************************************************************
	
	/** Método que lê uma variável texto a partir de um JOptionPane.
	/* @param variableName Nome da variável a ser lida (Será exibido no diálogo).
	/* @return a string de entrada.
	*/
	public String readString(String variableName) {
		input = JOptionPane.showInputDialog(variableName);
		return input;
	}
	
//*****************************************************************************
	
	/** Método que lê uma variável inteira a partir de um JOptionPane.
	/* @param variableName Nome da variável a ser lida (Será exibido no diálogo).
	/* @return O valor correspondente no tipo int da string de entrada.
	*/
	public int readInt(String variableName) {
		input = JOptionPane.showInputDialog(variableName);
		return Integer.parseInt(input);
	}
	
//*****************************************************************************
	
	/** Método que lê uma variável long a partir de um JOptionPane.
	/* @param variableName Nome da variável a ser lida (Será exibido no diálogo).
	/* @return O valor correspondente no tipo long da string de entrada.
	*/
	public long readLong(String variableName) {
		input = JOptionPane.showInputDialog(variableName);
		return Long.parseLong(input);
	}
	
//*****************************************************************************

	/** Método que lê uma variável double a partir de um JOptionPane.
	/* @param variableName Nome da variável a ser lida (Será exibido no diálogo).
	/* @return O valor correspondente no tipo double da string de entrada.
	*/
	public double readDouble(String variableName) {
		input = JOptionPane.showInputDialog(variableName);
		return Double.parseDouble(input);
	}
	
//*****************************************************************************

	/** Método que lê uma variável float a partir de um JOptionPane.
	/* @param variableName Nome da variável a ser lida (Será exibido no diálogo).
	/* @return O valor correspondente no tipo float da string de entrada.
	*/
	public float readFloat(String variableName) {
		input = JOptionPane.showInputDialog(variableName);
		// Nota: \u00E1 é o código unicode para "á"
		return Float.parseFloat(input);
	}
	
//*****************************************************************************

	/** Método que lê uma variável short a partir de um JOptionPane.
	/* @param variableName Nome da variável a ser lida (Será exibido no diálogo).
	/* @return O valor correspondente no tipo short da string de entrada.
	*/
	public short readShort(String variableName) {
		input = JOptionPane.showInputDialog(variableName);
		// Nota: \u00E1 é o código unicode para "á"
		return Short.parseShort(input);
	}
	
//*****************************************************************************

	/** Método que lê uma variável char a partir de um JOptionPane.
	/* @param variableName Nome da variável a ser lida (Será exibido no diálogo).
	/* @return O primeiro caractere da string de entrada.
	*/
	public char readChar(String variableName) {
		input = JOptionPane.showInputDialog(variableName);
		// Nota: \u00E1 é o código unicode para "á"
		return input.charAt(0);
	}
}
