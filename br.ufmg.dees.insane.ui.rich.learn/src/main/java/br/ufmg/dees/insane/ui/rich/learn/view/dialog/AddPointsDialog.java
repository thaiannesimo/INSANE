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

package br.ufmg.dees.insane.ui.rich.learn.view.dialog;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Point2D;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.util.IPoint3d;

/**
 * AddPointsDialog is a class that displays a dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class AddPointsDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	private InternalInterfaceLearn parent;
	private ResourceBundle bundle;
	private JPanel mainPanel = new JPanel();
	private JPanel pointPanel = new javax.swing.JPanel();
	private JLabel coordLabel = new javax.swing.JLabel();
	private JLabel c1Label = new javax.swing.JLabel();
	private JTextField xTextField = new javax.swing.JTextField();
	private JLabel v1Label = new javax.swing.JLabel();
	private JTextField yTextField = new javax.swing.JTextField();
	private JLabel v2Label = new javax.swing.JLabel();
	private JTextField zTextField = new javax.swing.JTextField();
	private JLabel c2Label = new javax.swing.JLabel();
	private JLabel lastCoordLabel = new javax.swing.JLabel();
	private JPanel buttonPanel = new javax.swing.JPanel();
	private JButton addButton = new javax.swing.JButton();
	private JButton cancelButton = new javax.swing.JButton();

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public AddPointsDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		mainPanel.setLayout(null);
		mountPointPanel();
		mountButtonPanel();
	}

	
	/**
	 * The method that mount the point panel.
	 */
	private void mountPointPanel() {
		pointPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(bundle.getString("uiPoint")));
		pointPanel.setLayout(null);

		coordLabel.setText("Coord.:");
		pointPanel.add(coordLabel);
		coordLabel.setBounds(20, 30, 40, 14);

		c1Label.setText("(");
		pointPanel.add(c1Label);
		c1Label.setBounds(70, 30, 10, 14);

		pointPanel.add(xTextField);
		xTextField.setBounds(80, 30, 40, 20);

		v1Label.setText(",");
		pointPanel.add(v1Label);
		v1Label.setBounds(130, 30, 10, 14);

		pointPanel.add(yTextField);
		yTextField.setBounds(140, 30, 40, 20);

		v2Label.setText(",");
		pointPanel.add(v2Label);
		v2Label.setBounds(190, 30, 10, 14);

		pointPanel.add(zTextField);
		zTextField.setBounds(200, 30, 40, 20);

		c2Label.setText(")");
		pointPanel.add(c2Label);
		c2Label.setBounds(250, 30, 10, 14);

		lastCoordLabel.setText(bundle.getString("uiLastCoordPoint"));
		pointPanel.add(lastCoordLabel);
		lastCoordLabel.setBounds(20, 60, 280, 14);

		mainPanel.add(pointPanel);
		pointPanel.setBounds(0, 0, 270, 90);
	}

	/**
	 * The method that mount the button panel.
	 */
	private void mountButtonPanel() {
		buttonPanel.setLayout(null);

		addButton.setText(bundle.getString("btnAdd"));
		addButton.addActionListener(this);
		buttonPanel.add(addButton);
		addButton.setBounds(50, 5, 73, 23);

		cancelButton.setText(bundle.getString("btnCancel"));
		cancelButton.addActionListener(this);
		buttonPanel.add(cancelButton);
		cancelButton.setBounds(140, 5, 73, 23);

		mainPanel.add(buttonPanel);
		buttonPanel.setBounds(0, 90, 270, 40);
	}

	/**
	 * The method that shows the dialog.
	 */
	public void showDialog() {
		this.add(mainPanel);
		this.setTitle(bundle.getString("uiNewPoint"));
		this.setSize(275, 155);
		this.setLocationRelativeTo(parent);
		this.setVisible(true);  
		this.setResizable(false);
		this.setModal(true);
		this.setAlwaysOnTop(true);
	}

	/** {@inheritDoc} */
	@Override
	public void actionPerformed(ActionEvent event) {
		if (event.getSource().equals(addButton)) {
			try {
				Point2D worldPoint = new Point2D.Double(Double.parseDouble(xTextField.getText()), Double.parseDouble(yTextField.getText()));
				Vertex point = new Vertex(bundle.getString("uiMsgPoint") + " (" + worldPoint.getX() + "," + worldPoint.getY() + ")", new IPoint3d(worldPoint));
				((LearnController) parent.getView().getController()).addPoint(point);
				parent.getView().getController().compose();
				parent.getView().getDrawingArea().repaint();
				lastCoordLabel.setText(bundle.getString("uiLastCoordPoint") + "(" + worldPoint.getX() + "," + worldPoint.getY() + ")");
			} catch (Exception e) {
				lastCoordLabel.setText(bundle.getString("uiLastCoordPoint") + bundle.getString("uiValidPoint"));
			}
		} else {
			this.setVisible(false);
			this.dispose();
		}

	}
}
