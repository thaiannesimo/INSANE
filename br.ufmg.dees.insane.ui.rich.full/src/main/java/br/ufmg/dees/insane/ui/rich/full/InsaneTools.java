package br.ufmg.dees.insane.ui.rich.full;

import java.awt.Font;


import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

import br.ufmg.dees.insane.commons.view.SplashScreen;

public class InsaneTools {

	 InsaneTools(){
		
		InitialInsaneCommand init = new InitialInsaneCommand();
		
		init.execute();
		
	}
	
	
	/**
	 * @param args
	 */
	public static void main(String[] args) {
		// TODO Auto-generated method stub

		try {
			
			UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
			Font fontCurrent = UIManager.getFont("Button.font");
			String name = fontCurrent.getName();

			Thread.sleep(1000);

		} catch (Exception e) {
		}
  
		new InsaneTools();
		
		
	}

}
