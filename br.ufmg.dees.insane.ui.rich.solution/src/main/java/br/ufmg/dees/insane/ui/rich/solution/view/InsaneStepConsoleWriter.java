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
package br.ufmg.dees.insane.ui.rich.solution.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Observable;
import java.util.Observer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.solution.DynamicEquilibriumPath;
import br.ufmg.dees.insane.solution.ModalVibration;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;

/**
 * A class representing InsaneStepConsoleWriter.
 * @author Samuel Penna, Flavio Fonseca
 * @since 2006, last modified May 2008
 */
public class InsaneStepConsoleWriter extends JDialog implements Observer {

	private static final long serialVersionUID = 1L;
	private JButton closeButton;
	private JLabel jLabel1;
	private JPanel jPanel1;
	private JPanel jPanel2;
	private JScrollPane textAreaScrollPane;
	private JTextArea textArea;
	private int cont;

	/**
	 * Creates new form ConsoleWriter.
	 */
	public InsaneStepConsoleWriter() {
		initComponents();
		cont = 0;
	}

	/**
	 * This method is called from within the constructor to initialize the form.
	 */
	private void initComponents() {

		this.setTitle("Console Writer");
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		this.setSize(new Dimension(630, 365));
		this.setMaximumSize(new Dimension(630, 365));
		this.setMinimumSize(new Dimension(630, 365));
		this.setPreferredSize(new Dimension(630, 365));
		this.setResizable(false);
		this.toFront();

		jPanel2 = new JPanel();
		jPanel1 = new JPanel();
		textAreaScrollPane = new JScrollPane();
		textArea = new JTextArea();
		closeButton = new JButton();
		jLabel1 = new JLabel();

		jPanel2.setLayout(null);

		getContentPane().setLayout(null);

		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		jPanel1.setLayout(new GridLayout());

		jPanel1.setBorder(BorderFactory.createTitledBorder("Console"));
		textAreaScrollPane.setBackground(new Color(0, 0, 0));
		textAreaScrollPane.setForeground(new Color(0, 255, 0));

		textArea.setBackground(new Color(0, 0, 0));
		textArea.setColumns(20);
		textArea.setForeground(new Color(0, 255, 0));
		textArea.setRows(5);
		textAreaScrollPane.setViewportView(textArea);

		jPanel1.add(textAreaScrollPane);

		getContentPane().add(jPanel1);
		jPanel1.setBounds(10, 30, 610, 250);

		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", 0, 14));
		getContentPane().add(closeButton);
		closeButton.setBounds(280, 290, 70, 23);
		closeButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				close(event);
			}
		});

		jLabel1.setFont(new Font("Arial", 0, 14));
		jLabel1.setForeground(new Color(51, 51, 51));
		jLabel1.setText("Insane Console Step Writer");
		getContentPane().add(jLabel1);
		jLabel1.setBounds(420, 10, 190, 14);

	}

	/**
	 * Closes window.
	 * @param event ActionEvent
	 */
	public void close(ActionEvent event) {
		this.dispose();
	}

	/** {@inheritDoc} */
	@Override
	public void update(Observable o, Object arg) {
		DecimalFormat fmt = new DecimalFormat();
		DecimalFormatSymbols fsym = new DecimalFormatSymbols();
		fsym.setDecimalSeparator('.');
		fmt.setDecimalFormatSymbols(fsym);
		fmt.applyPattern("0.000E00");
		DecimalFormat fmt2 = new DecimalFormat();
		fmt2.applyPattern("000");

		String s = "";

		if (arg instanceof StaticEquilibriumPath) {
			String nbStep = String.valueOf(fmt2.format(((StaticEquilibriumPath) arg).getStep().getLabel()));

			s = "";
			if (cont == 0) {
				s += "Static Equilibrium Path \n\n";
			}
			
			if (((StaticEquilibriumPath) arg).getStep().getLabel() == 0) {
				s += "File \"" + PersistenceAsXML.getFileName() + "-STEP-" + nbStep + "\" successfully saved.\n\n";
			}
			
			s += "STEP-" + nbStep;
			s += "\tLOAD FACTOR=" + String.valueOf(fmt.format(((StaticEquilibriumPath) arg).getStep().getLoadFactorTotal()));
			s += "\tITERATION-" + String.valueOf(fmt2.format(((StaticEquilibriumPath) arg).getStep().getCurrentIteration()));
			s += "\tERROR=" + String.valueOf(fmt.format(((StaticEquilibriumPath) arg).getStep().getCurrentError()));
			s += "\n";

			if (((StaticEquilibriumPath) arg).getStep().getConvergence()) {
				s += "*** CONVERGENCE ***\n";
				s += "File \"" + PersistenceAsXML.getFileName() + "-STEP-" + nbStep + "\" successfully saved.\n\n";
			}

			this.textAreaScrollPane.getVerticalScrollBar().setValue(textArea.getHeight() + 50);
			this.textArea.append(s);
			cont++;
			
			try {
				Thread.sleep(25);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		
		
		
		} else if (arg instanceof DynamicEquilibriumPath) {
			String nbStep = String.valueOf(fmt2.format(((DynamicEquilibriumPath) arg).getCurrentStep()));
			String nbLc = ((DynamicEquilibriumPath) arg).getLoadCombination().getLabel();

			s = "";
			if (cont == 0) {
				s += "Dynamic Equilibrium Path \n\n";
			}

			s += "Load Combination N\u00ba " + nbLc;
			s += "\tSTEP-" + nbStep;
			s += "\n";
			s += "File \"" + PersistenceAsXML.getFileName() + "-STEP-" + nbStep + "\" successfully saved.\n\n";

			this.textAreaScrollPane.getVerticalScrollBar().setValue(textArea.getHeight() + 50);
			this.textArea.append(s);
			cont++;
		
		} else if (arg instanceof ModalVibration) {
			s = "";
			if (cont == 0) {
				s += "Modal Vibration \n";
				s += "Solving for " + ((ModalVibration) arg).getNumberOfModes() + " vibration modes.\n";
			}

			s += "File \"" + PersistenceAsXML.getFileName() + "-MODE-" + fmt2.format(((ModalVibration) arg).getCurrentMode()) + "\" successfully saved.\n";

			this.textAreaScrollPane.getVerticalScrollBar().setValue(textArea.getHeight() + 50);
			this.textArea.append(s);
			cont++;
		
		} else {
			s = "Steady State \n";
			s += "Solving for Load Combination N\u00ba " + ((FemModel) o).getLoadCombinationsList().get(cont).getLabel() + "\n";
			s += "File \"" + PersistenceAsXML.getFileName() + "-LoadComb" + ((FemModel) o).getLoadCombinationsList().get(cont).getLabel() + "\" successfully saved.\n\n";

			this.textAreaScrollPane.getVerticalScrollBar().setValue(textArea.getHeight() + 50);
			this.textArea.append(s);
			cont++;
		}
	}

	/**
	 * @return the textAreaScrollPane
	 */
	public JScrollPane getTextAreaScrollPane() {
		return textAreaScrollPane;
	}

	/**
	 * @param textAreaScrollPane the textAreaScrollPane to set
	 */
	public void setTextAreaScrollPane(JScrollPane textAreaScrollPane) {
		this.textAreaScrollPane = textAreaScrollPane;
	}

	/**
	 * @return the textArea
	 */
	public JTextArea getTextArea() {
		return textArea;
	}

	/**
	 * @param textArea the textArea to set
	 */
	public void setTextArea(JTextArea textArea) {
		this.textArea = textArea;
	}
/*
	@Override
	public int getModule() {
		return InsaneConstants.MODULE_PROCESSOR;
	}

	@Override
	public ArrayList<JToolBar> getEastToolBarList() {
		return new ArrayList<JToolBar>();
	}

	@Override
	public ArrayList<JMenu> getMenuList() {
		return new ArrayList<JMenu>();
	}

	@Override
	public ArrayList<JToolBar> getNorthToolBarList() {
		return new ArrayList<JToolBar>();
	}

	@Override
	public ArrayList<JToolBar> getWestToolBarList() {
		return new ArrayList<JToolBar>();
	}

	@Override
	public void setInitialInterface() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setStateUndoRedo() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setAllLabels(Locale currentLocale) {
		// TODO Auto-generated method stub
		
	}
*/
}
