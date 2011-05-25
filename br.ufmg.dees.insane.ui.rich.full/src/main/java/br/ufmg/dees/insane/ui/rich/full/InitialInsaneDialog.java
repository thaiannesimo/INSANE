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

package br.ufmg.dees.insane.ui.rich.full;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import br.ufmg.dees.insane.commons.view.InsaneInterface;

/**
 * A dialog to input a point.
 * @author Silveira, Marco Tulio
 * @since 24 out 2011
 */
public class InitialInsaneDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	

	
	// buttons
	private JButton crossSecButton;
	private JButton solverButton;
	private JButton posProButton;
	private JButton insaneButton;
	private Container container;
	// panel
	private JPanel panel;
	private InsaneInterface owner;

	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 */
	public InitialInsaneDialog() {
		
		initComponents();
		
	}

	/**
	 * Initializes the components of the dialog.
	 * 
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		this.setSize(new Dimension(550, 365));
		this.setPreferredSize(new Dimension(120, 220));
		this.setMaximumSize(new Dimension(120, 220));
		this.setMinimumSize(new Dimension(120, 220));

		this.setResizable(false);
		this.setTitle("Insane Tools");
		this.setLocationRelativeTo(this.owner);
		
		container = this.getContentPane();
		this.setResizable(false);
		container.setLayout(new GridLayout());
		
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		// panel
		panel = new JPanel();
		panel.setLayout(null);
		panel.setBounds(10, 10, 600, 400);
		getContentPane().add(panel);	
		
		// cross button
		
		crossSecButton = new JButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/CrossSectioninit.gif")));

		crossSecButton.setText("Cross Section");
		crossSecButton.setFont(new Font("Arial", Font.PLAIN, 14));
		panel.add(crossSecButton);
		crossSecButton.setBounds(5, 5, 250, 150);
		crossSecButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				
				
			}
		});

		// solver button
		solverButton = new JButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Solveinit.gif")));
		solverButton.setText("Solver");
		solverButton.setFont(new Font("Arial", Font.PLAIN, 14));
		panel.add(solverButton);
		solverButton.setBounds(265, 5, 250, 150);
		solverButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
			
				
			}
		});

		
		// posPro button
		posProButton = new JButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Importinit.gif")));
		posProButton.setText("Pos - Processor");
		posProButton.setFont(new Font("Arial", Font.PLAIN, 14));
		panel.add(posProButton);
		posProButton.setBounds(5, 165, 250, 150);
		posProButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
			
				
			}
		});
		
		//nsane button
		insaneButton = new JButton(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/logo.gif")));
		insaneButton.setText(" Insane ");
		insaneButton.setFont(new Font("Arial", Font.PLAIN, 14));
		panel.add(insaneButton);
		insaneButton.setBounds(265, 165, 250, 150);
		insaneButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				
				Insane.main(null);
				close();
				
			}
		});
		
		container.add(panel);
		
	} // end of initComponents

	/**
	 * The method disposes this dialog.
	 */
	private void close() {
		this.dispose();
	}

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {
		// TODO Auto-generated method stub

	}

} // end
