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
package br.ufmg.dees.insane.commons.view;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * 
 * @author Samuel Penna
 *
 */
public class AxisPanelSettings extends SettingsPanel {

	private static final long serialVersionUID = 1L;

	private final InternalInterface parent;
	private final ResourceBundle bundle;

	private final JTextField xTextField = new JTextField();
	private final JLabel xyzLabel = new JLabel();
	private final JTextField yTextField = new JTextField();
	private final JTextField zTextField = new JTextField();
	private final JPanel axisPanel = new JPanel();
	private final JLabel p1Label = new JLabel();
	private final JLabel p2Label = new JLabel();
	private final JCheckBox positionCheckBox = new JCheckBox();
	private final JPanel positionPanel = new JPanel();
	private final JLabel sizeLabel = new JLabel();
	private final JTextField sizeTextField = new JTextField();
	private final JLabel v1Label = new JLabel();
	private final JLabel v2Label = new JLabel();
	private final JCheckBox visibleCheckBox = new JCheckBox();

	/**
	 * Constructor.
	 * @param parent parent
	 */
	public AxisPanelSettings(InternalInterface parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());
		this.setLabel(bundle.getString("uiAxisXYZSettings"));

		mountFeaturesPanel();
		mountPositionPanel();
		javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
		this.setLayout(layout);
		layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(axisPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addComponent(positionPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE));
		layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addComponent(axisPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addComponent(positionPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
	}

	/**
	 * Mounts features panel.
	 */
	private void mountFeaturesPanel() {
		axisPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(bundle.getString("uiFeaturesAxisXYZSettings")));
		visibleCheckBox.setText(bundle.getString("uiVisibleAxisXYZSettings"));
		visibleCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
		visibleCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
		visibleCheckBox.setSelected(parent.getView().getController().getComposer("AXIS_COMPOSER").getVisualizable().isOn());

		sizeLabel.setText(bundle.getString("uiSizeAxisXYZSettings"));

		sizeTextField.setText("0.5");
		sizeTextField.setText(parent.getView().getViewState().getAxisMarkSize() + "");

		javax.swing.GroupLayout axisPanelLayout = new javax.swing.GroupLayout(axisPanel);
		axisPanel.setLayout(axisPanelLayout);
		axisPanelLayout.setHorizontalGroup(axisPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(axisPanelLayout.createSequentialGroup().addContainerGap().addComponent(visibleCheckBox).addGap(67, 67, 67).addComponent(sizeLabel).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addComponent(sizeTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE).addContainerGap(65, Short.MAX_VALUE)));
		axisPanelLayout.setVerticalGroup(axisPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(axisPanelLayout.createSequentialGroup().addGap(25, 25, 25).addGroup(axisPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(visibleCheckBox).addComponent(sizeLabel).addComponent(sizeTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)).addContainerGap(23, Short.MAX_VALUE)));
	}

	/**
	 * Mounts position panel.
	 */
	private void mountPositionPanel() {
		positionPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(bundle.getString("uiPositionAxisXYZSettings")));
		positionCheckBox.setText(bundle.getString("uiAtModelAxisXYZSettings"));
		positionCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
		positionCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
		positionCheckBox.setSelected(parent.getView().getViewState().getAxisAtBaricenter());
		positionCheckBox.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				xTextField.setEnabled(!positionCheckBox.isSelected());
				yTextField.setEnabled(!positionCheckBox.isSelected());
				zTextField.setEnabled(!positionCheckBox.isSelected());
			}
		});
		xyzLabel.setText("(X,Y,Z) =");

		p1Label.setText("(");

		xTextField.setText("0.0");
		xTextField.setText(parent.getView().getViewState().getAxisXPosition() + "");
		xTextField.setEnabled(!positionCheckBox.isSelected());

		v1Label.setText(",");

		yTextField.setText("0.0");
		yTextField.setText(parent.getView().getViewState().getAxisYPosition() + "");
		yTextField.setEnabled(!positionCheckBox.isSelected());

		v2Label.setText(",");

		zTextField.setText("0.0");
		zTextField.setText(parent.getView().getViewState().getAxisZPosition() + "");
		zTextField.setEnabled(!positionCheckBox.isSelected());

		p2Label.setText(")");

		javax.swing.GroupLayout positionPanelLayout = new javax.swing.GroupLayout(positionPanel);
		positionPanel.setLayout(positionPanelLayout);
		positionPanelLayout.setHorizontalGroup(positionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(positionPanelLayout.createSequentialGroup().addContainerGap().addGroup(positionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(positionCheckBox).addGroup(positionPanelLayout.createSequentialGroup().addComponent(xyzLabel).addGap(7, 7, 7).addComponent(p1Label).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addComponent(xTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addComponent(v1Label).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addComponent(yTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addComponent(v2Label))).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addComponent(zTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addComponent(p2Label).addGap(90, 90, 90)));
		positionPanelLayout.setVerticalGroup(positionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(positionPanelLayout.createSequentialGroup().addContainerGap().addComponent(positionCheckBox).addGap(30, 30, 30).addGroup(positionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(xyzLabel).addComponent(p1Label).addComponent(xTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(v1Label).addComponent(v2Label).addComponent(yTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(zTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(p2Label)).addContainerGap(40, Short.MAX_VALUE)));
	}

	/** {@inheritDoc} */
	@Override
	public void approvedPerform() {
		parent.getView().getController().getComposer("AXIS_COMPOSER").getVisualizable().setIsOn(visibleCheckBox.isSelected());

		parent.getView().getViewState().setAxisMarkSize(Double.parseDouble(sizeTextField.getText()));

		parent.getView().getViewState().setAxisAtBaricenter(positionCheckBox.isSelected());

		parent.getView().getViewState().setAxisXPosition(Double.parseDouble(xTextField.getText()));

		parent.getView().getViewState().setAxisYPosition(Double.parseDouble(yTextField.getText()));

		parent.getView().getViewState().setAxisZPosition(Double.parseDouble(zTextField.getText()));

		xTextField.setEnabled(!positionCheckBox.isSelected());
		yTextField.setEnabled(!positionCheckBox.isSelected());
		zTextField.setEnabled(!positionCheckBox.isSelected());
	}

}
