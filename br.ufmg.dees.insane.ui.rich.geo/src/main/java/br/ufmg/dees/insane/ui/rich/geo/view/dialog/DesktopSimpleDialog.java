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
package br.ufmg.dees.insane.ui.rich.geo.view.dialog;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;

import br.ufmg.dees.insane.commons.view.Interface;

/**
 * The class with the main method.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 */
public class DesktopSimpleDialog extends JDialog implements ActionListener {
	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;

	private JPanel				mainPane			= new JPanel();
	private JButton				btn_Ok, btn_Cancel;
	private int					option_Button		= CANCEL_OPTION;
	private Container			container;

// ****************************************************************************

	// Constructors
	public DesktopSimpleDialog(Interface parent, String title) {
		super(parent, title, true);

		btn_Ok = new JButton("Ok");
		btn_Ok.addActionListener(this);
		getRootPane().setDefaultButton(btn_Ok);

		btn_Cancel = new JButton("Cancel");
		btn_Cancel.addActionListener(this);

		JPanel buttonsPane = new JPanel();
		buttonsPane.setLayout(new FlowLayout(FlowLayout.CENTER));
		// buttonsPane.setBorder(BorderFactory.createEtchedBorder());
		buttonsPane.add(btn_Ok);
		buttonsPane.add(btn_Cancel);

		container = getContentPane();
		container.setLayout(new BorderLayout());
		container.add(mainPane, BorderLayout.CENTER);
		container.add(buttonsPane, BorderLayout.SOUTH);
	}

// ****************************************************************************

	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btn_Ok) {
			this.setVisible(false);
			this.option_Button = OK_OPTION;
		} else {
			this.setVisible(false);
			this.option_Button = CANCEL_OPTION;
		}
	}

// ****************************************************************************

	public void setPane(JPanel pane) {
		this.mainPane.add(pane);
	}

// ****************************************************************************

	public void setDlgSize(int w, int h) {
		this.setSize(w, h);
	}

// ****************************************************************************

	public int getOptionButton() {
		return this.option_Button;
	}

// ****************************************************************************

	public void windowClosing(WindowEvent e) {
		System.exit(0);
	}

// ****************************************************************************
}// end of this class

