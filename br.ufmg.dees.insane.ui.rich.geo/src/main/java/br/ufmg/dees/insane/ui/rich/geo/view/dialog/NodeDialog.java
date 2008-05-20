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
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.command.AddPointDialogCommand;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since november 2006
 * @version 09/05/2007
 */
public class NodeDialog extends JDialog implements ActionListener {

	private static final long		serialVersionUID	= 1L;
	private JTextField				txtfX, txtfY, txtfZ;
	private JLabel					lblLastP;
	private JButton					btnAdd, btnClose;
	private Container				container;
	private double					x, y, z;
	private InternalInterfaceGeo	intFrame;

// ****************************************************************************
	
	/**
	 * Default constructor.
	 * @param parent The InternalInterface
	 */
	public NodeDialog(InternalInterface parent) {
		this.intFrame = (InternalInterfaceGeo) parent;

		// labels
		lblLastP = new JLabel("Last (. , . , .)");
		JLabel lblX = new JLabel("Coord. X: ");
		JLabel lblY = new JLabel("Coord. Y: ");
		JLabel lblZ = new JLabel("Coord. Z: ");

		// Textfiels
		txtfX = new JTextField("", 6);
		txtfY = new JTextField("", 6);
		txtfZ = new JTextField("", 6);

		// Buttons
		btnAdd = new JButton("Add");
		btnAdd.addActionListener(this);

		btnClose = new JButton("Close");
		btnClose.addActionListener(this);
		getRootPane().setDefaultButton(btnAdd);

		// Central Panel
		JPanel central1 = new JPanel();
		central1.setLayout(new FlowLayout(FlowLayout.RIGHT));
		central1.add(lblX);
		central1.add(txtfX);

		JPanel central2 = new JPanel();
		central2.setLayout(new FlowLayout(FlowLayout.RIGHT));
		central2.add(lblY);
		central2.add(txtfY);

		JPanel central3 = new JPanel();
		central3.setLayout(new FlowLayout(FlowLayout.RIGHT));
		central3.add(lblZ);
		central3.add(txtfZ);

		JPanel central4 = new JPanel();
		central4.setLayout(new FlowLayout(FlowLayout.CENTER));
		central4.add(lblLastP);

		JPanel central = new JPanel();
		central.setLayout(new GridLayout(4, 1, 1, 1));
		central.setBorder(BorderFactory.createTitledBorder(" New "));
		central.add(central1);
		central.add(central2);
		central.add(central3);
		central.add(central4);

		// Panel for buttons
		JPanel inferior = new JPanel();
		inferior.setLayout(new GridLayout(2, 1, 1, 2));
		inferior.setBorder(BorderFactory.createEtchedBorder());
		inferior.add(btnAdd);
		inferior.add(btnClose);

		// Container
		container = getContentPane();
		container.add(BorderLayout.CENTER, central);
		container.add(BorderLayout.SOUTH, inferior);

		// Properties
		this.setTitle("Points");
		this.setSize(155, 220);
		this.setLocationRelativeTo(this.intFrame);
		this.setVisible(true);
		this.setResizable(false);
		this.setModal(true);
		this.setAlwaysOnTop(true);
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnAdd) {
			String s1, s2, s3;
			s1 = txtfX.getText();
			s2 = txtfY.getText();
			s3 = txtfZ.getText();
			try {
				this.x = Double.valueOf(s1);
				this.y = Double.valueOf(s2);
				this.z = Double.valueOf(s3);
				AddPointDialogCommand cmd = new AddPointDialogCommand(this.intFrame);
				cmd.setP3d(new IPoint3d(this.x, this.y, this.z));
				cmd.execute();
				lblLastP.setText("Last:  ( " + s1 + " , " + s2 + " , " + s3 + " )");
				txtfZ.setText("");
				txtfY.setText("");
				txtfX.setText("");
				txtfX.requestFocus();
			} catch (Exception exc) {
				String msg = "Impossible to convert one of the values to Double!";
				JOptionPane.showMessageDialog(this, msg, "Alert Message", JOptionPane.INFORMATION_MESSAGE);
				txtfX.requestFocus();
			}
			this.setVisible(true);
		} else {
			((InsaneInterface) intFrame.getOwner()).getStatusBar().addText("<Points Dialog>  was closed.");
			this.setVisible(false);
		}
	}

// ****************************************************************************

// /** Sets the dimensions for the components. */
// private void setDimensionComponent(Component comp, Dimension dim)
// {
// comp.setSize(dim);
// comp.setPreferredSize(dim);
// comp.setMinimumSize(dim);
// comp.setMaximumSize(dim);
// }

// ****************************************************************************
} // end of this class

