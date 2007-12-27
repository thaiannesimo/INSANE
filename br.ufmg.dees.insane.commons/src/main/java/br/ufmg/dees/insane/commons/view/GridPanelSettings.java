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
import java.awt.geom.Rectangle2D;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * 
 * @author Samuel Penna
 *
 */
public class GridPanelSettings extends SettingsPanel {

	private static final long serialVersionUID = 1L;

	private final InternalInterface parent;
	private final ResourceBundle bundle;

	private final JPanel gridPanel = new JPanel();
	private final JButton backgroundButton = new JButton();
	private final JLabel backgroundLabel = new JLabel();
	private final JLabel colorLabel = new JLabel();
	private final JLabel dimensionLabel = new JLabel();
	private final JButton gridButton = new JButton();
	private final JLabel gridLabel = new JLabel();
	private final JLabel heightDimensionLabel = new JLabel();
	private final JTextField heightDimensionTextField = new JTextField();
	private final JLabel heightLabel = new JLabel();
	private final JTextField heightTextField = new JTextField();
	private final JLabel limitsLabel = new JLabel();
	private final JLabel widthDimensionLabel = new JLabel();
	private final JTextField widthDimensionTextField = new JTextField();
	private final JLabel widthLabel = new JLabel();
	private final JTextField widthTextField = new JTextField();
	private final JLabel xinitLabel = new JLabel();
	private final JTextField xinitTextField = new JTextField();
	private final JLabel yinitLabel = new JLabel();
	private final JTextField yinitTextField = new JTextField();

	/**
	 * Constructor.
	 * @param parent parent
	 */
	public GridPanelSettings(InternalInterface parent) {
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());
		this.parent = parent;
		this.setLabel(bundle.getString("uiGridSettings"));

		mountGridPanel();
		GroupLayout layout = new GroupLayout(this);
		this.setLayout(layout);
		layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(gridPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 340, Short.MAX_VALUE));
		layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addComponent(gridPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
	}

	/**
	 * Mounts grid panel.
	 */
	private void mountGridPanel() {
		gridPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createTitledBorder(bundle.getString("uiGridSettings"))));

		limitsLabel.setText(bundle.getString("uiLimitsGridSettings"));

		xinitLabel.setText(bundle.getString("uiXinitialGridSettings"));

		yinitLabel.setText(bundle.getString("uiYinitialGridSettings"));

		heightLabel.setText(bundle.getString("uiHeightGridSettings"));

		widthLabel.setText(bundle.getString("uiWidthGridSettings"));

		dimensionLabel.setText(bundle.getString("uiDimensionsGridSettings"));

		heightDimensionLabel.setText(bundle.getString("uiHeightGridSettings"));

		widthDimensionLabel.setText(bundle.getString("uiWidthGridSettings"));

		colorLabel.setText(bundle.getString("uiColorsGridSettings"));

		backgroundLabel.setText(bundle.getString("uiBackGroundGridSettings"));

		gridLabel.setText(bundle.getString("uiGridSettings"));

		gridButton.setText(" ");
		gridButton.setBackground(parent.getView().getDrawingArea().getGridColor());
		gridButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				gridButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiBackGroundColorGridSettings"), gridButton.getBackground()));
			}
		});

		backgroundButton.setText(" ");
		backgroundButton.setBackground(parent.getView().getDrawingArea().getBackground());
		backgroundButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				backgroundButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiGridColorGridSettings"), backgroundButton.getBackground()));
			}
		});

		xinitTextField.setText(parent.getView().getViewState().getInitialLimits().x + "");

		yinitTextField.setText(parent.getView().getViewState().getInitialLimits().y + "");

		heightTextField.setText(parent.getView().getViewState().getInitialLimits().height + "");

		widthTextField.setText(parent.getView().getViewState().getInitialLimits().width + "");

		heightDimensionTextField.setText(parent.getView().getViewState().getGridYInc() + "");

		widthDimensionTextField.setText(parent.getView().getViewState().getGridXInc() + "");

		javax.swing.GroupLayout gridPanelLayout = new javax.swing.GroupLayout(gridPanel);
		gridPanel.setLayout(gridPanelLayout);
		gridPanelLayout.setHorizontalGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(
				gridPanelLayout.createSequentialGroup().addGroup(
						gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(limitsLabel).addComponent(dimensionLabel).addComponent(colorLabel).addGroup(
								gridPanelLayout.createSequentialGroup().addContainerGap().addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING).addGroup(javax.swing.GroupLayout.Alignment.LEADING, gridPanelLayout.createSequentialGroup().addComponent(xinitLabel).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addComponent(xinitTextField, javax.swing.GroupLayout.DEFAULT_SIZE, 62, Short.MAX_VALUE)).addGroup(javax.swing.GroupLayout.Alignment.LEADING, gridPanelLayout.createSequentialGroup().addComponent(yinitLabel).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addComponent(yinitTextField, javax.swing.GroupLayout.DEFAULT_SIZE, 62, Short.MAX_VALUE)).addGroup(javax.swing.GroupLayout.Alignment.LEADING, gridPanelLayout.createSequentialGroup().addComponent(backgroundLabel).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addComponent(backgroundButton)).addGroup(javax.swing.GroupLayout.Alignment.LEADING, gridPanelLayout.createSequentialGroup().addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(heightDimensionLabel).addComponent(widthDimensionLabel)).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING).addComponent(heightDimensionTextField, javax.swing.GroupLayout.DEFAULT_SIZE, 59, Short.MAX_VALUE).addComponent(widthDimensionTextField, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 59, Short.MAX_VALUE)))).addGap(51, 51, 51).addGroup(
										gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(gridPanelLayout.createSequentialGroup().addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(widthLabel).addComponent(heightLabel)).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(heightTextField, javax.swing.GroupLayout.DEFAULT_SIZE, 59, Short.MAX_VALUE).addComponent(widthTextField, javax.swing.GroupLayout.DEFAULT_SIZE, 59, Short.MAX_VALUE))).addGroup(gridPanelLayout.createSequentialGroup().addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addComponent(gridLabel).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addComponent(gridButton).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED))))).addContainerGap()));
		gridPanelLayout.setVerticalGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(
				gridPanelLayout.createSequentialGroup().addComponent(limitsLabel).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(xinitLabel).addComponent(heightLabel).addComponent(heightTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(xinitTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(yinitLabel).addComponent(widthLabel).addComponent(yinitTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(widthTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(20, 20, 20).addComponent(dimensionLabel).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(heightDimensionLabel).addComponent(heightDimensionTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(widthDimensionLabel).addComponent(widthDimensionTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(20, 20, 20).addComponent(colorLabel).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED).addGroup(
						gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE).addComponent(backgroundLabel).addComponent(backgroundButton).addComponent(gridButton).addComponent(gridLabel)).addContainerGap(28, Short.MAX_VALUE)));
	}

	/** {@inheritDoc} */
	@Override
	public void approvedPerform() {
		parent.getView().getDrawingArea().setGridIncs(Double.parseDouble(widthDimensionTextField.getText()), Double.parseDouble(heightDimensionTextField.getText()));

		parent.getView().getViewState().setGridIncrements(Double.parseDouble(widthDimensionTextField.getText()), Double.parseDouble(heightDimensionTextField.getText()));

		Rectangle2D.Double limits = new Rectangle2D.Double(Double.parseDouble(xinitTextField.getText()), Double.parseDouble(yinitTextField.getText()), Double.parseDouble(heightTextField.getText()), Double.parseDouble(widthTextField.getText()));

		parent.getView().getViewState().setLimits(limits);
		parent.getView().getViewState().setInitialLimits(limits);

		parent.getView().getDrawingArea().setBackground(backgroundButton.getBackground());
		parent.getView().getDrawingArea().setGridColor(gridButton.getBackground());
	}
	
}
