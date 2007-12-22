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
package br.ufmg.dees.insane.ui.rich.prep.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JPanel;

/**
 * This class represents a dialog to show a image.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 11/04/2007
 */
public class ShowImageDialog extends JDialog {

	private static final long	serialVersionUID	= 1L;
	private LoadImage			loadImage;
	private JPanel				panelCentral;
	private String				txtImg;

// ****************************************************************************

	
	/**
	 * Default constructor.
	 * @param owner The owner of this dialog.
	 * @param title The title of the dialog.
	 * @param txtImage The title of the image
	 */
	public ShowImageDialog(JDialog owner, String title, String txtImage) {
		super(owner, title, true);
		this.txtImg = txtImage;
		setLayout(new BorderLayout());
		add(getCentralPanel(), BorderLayout.CENTER);
		pack();
		this.setLocationRelativeTo(owner);
		// this.setLocation(owner.getX() + owner.getWidth() + 5, owner.getY());
		setAlwaysOnTop(true);
		setVisible(true);
	}

// ****************************************************************************

	/**
	 * Returns the central panel.
	 * @return panelCentral
	 */
	private JPanel getCentralPanel() {
		panelCentral = new JPanel();
		panelCentral.setLayout(new FlowLayout(FlowLayout.CENTER));
		panelCentral.setBorder(BorderFactory.createEtchedBorder());
		panelCentral.setBackground(Color.BLACK);
		loadImage = new LoadImage(txtImg);
		panelCentral.add(loadImage);
		return panelCentral;
	}

// ****************************************************************************
}
