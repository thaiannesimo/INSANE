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

package br.ufmg.dees.insane.ui.rich.learn.view;

import java.util.ResourceBundle;

import javax.swing.JCheckBox;
import javax.swing.JPanel;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.SettingsPanel;
import br.ufmg.dees.insane.ui.rich.learn.controller.ElementLoadsComposer;
import br.ufmg.dees.insane.ui.rich.learn.controller.ElementsComposer;
import br.ufmg.dees.insane.ui.rich.learn.controller.EquationsComposer;
import br.ufmg.dees.insane.ui.rich.learn.controller.GaussComposer;
import br.ufmg.dees.insane.ui.rich.learn.controller.NodalLoadsComposer;
import br.ufmg.dees.insane.ui.rich.learn.controller.NodesComposer;
import br.ufmg.dees.insane.ui.rich.learn.controller.PointsComposer;
import br.ufmg.dees.insane.ui.rich.learn.controller.RestraintsComposer;

/**
 * ComposerPanelSettings is a class that makes the composer settings panel.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ComposerPanelSettings extends SettingsPanel {

	private static final long serialVersionUID = 1L;

	private InternalInterface parent;
	private ResourceBundle bundle;

	private JPanel composersPanel = new JPanel();
	private JCheckBox elementsCheckBox = new JCheckBox();
	private JCheckBox equationsCheckBox = new JCheckBox();
	private JCheckBox gaussCheckBox = new JCheckBox();
	private JCheckBox nodesCheckBox = new JCheckBox();
	private JCheckBox pointsCheckBox = new JCheckBox();
	private JCheckBox restraintsCheckBox = new JCheckBox();
	private JCheckBox nodalLoadsCheckBox = new JCheckBox();
	private JCheckBox elementLoadsCheckBox = new JCheckBox();

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ComposerPanelSettings(InternalInterface parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		this.setLabel(bundle.getString("uiComposersSettingsDialog"));

		mountComposersPanel();
		javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
		this.setLayout(layout);
		layout.setHorizontalGroup(
				layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
				.addComponent(composersPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
		);
		layout.setVerticalGroup(
				layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
				.addComponent(composersPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
		);
	}

	/**
	 * The method to mount the composers panel.
	 */
	private void mountComposersPanel() {
		composersPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(bundle.getString("uiComposersSettingsDialog")));

		nodesCheckBox.setText(bundle.getString("uiNodesComposersSettings"));
		nodesCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
		nodesCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
		nodesCheckBox.setSelected(parent.getView().getController().getComposer(NodesComposer.NODES_COMPOSER).getVisualizable().isOn());

		gaussCheckBox.setText(bundle.getString("uiGaussComposersSettings"));
		gaussCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
		gaussCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
		gaussCheckBox.setSelected(parent.getView().getController().getComposer(GaussComposer.GAUSS_COMPOSER).getVisualizable().isOn());

		pointsCheckBox.setText(bundle.getString("uiPointsComposersSettings"));
		pointsCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
		pointsCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
		pointsCheckBox.setSelected(parent.getView().getController().getComposer(PointsComposer.POINTS_COMPOSER).getVisualizable().isOn());

		elementsCheckBox.setText(bundle.getString("uiElementsComposersSettings"));
		elementsCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
		elementsCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
		elementsCheckBox.setSelected(parent.getView().getController().getComposer(ElementsComposer.ELEMENTS_COMPOSER).getVisualizable().isOn());

		equationsCheckBox.setText(bundle.getString("uiEquationsComposersSettings"));
		equationsCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
		equationsCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
		equationsCheckBox.setSelected(parent.getView().getController().getComposer(EquationsComposer.EQUATIONS_COMPOSER).getVisualizable().isOn());

		restraintsCheckBox.setText(bundle.getString("uiRestraintsComposersSettings"));
		restraintsCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
		restraintsCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
		restraintsCheckBox.setSelected(parent.getView().getController().getComposer(RestraintsComposer.RESTRAINTS_COMPOSER).getVisualizable().isOn());

		nodalLoadsCheckBox.setText(bundle.getString("uiNodalLoadsComposersSettings"));
		nodalLoadsCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
		nodalLoadsCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
		nodalLoadsCheckBox.setSelected(parent.getView().getController().getComposer(NodalLoadsComposer.NODAL_LOADS_COMPOSER).getVisualizable().isOn());

		elementLoadsCheckBox.setText(bundle.getString("uiElementLoadsComposersSettings"));
		elementLoadsCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
		elementLoadsCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
		elementLoadsCheckBox.setSelected(parent.getView().getController().getComposer(ElementLoadsComposer.ELEMENT_LOAD_COMPOSER).getVisualizable().isOn());


		javax.swing.GroupLayout composersPanelLayout = new javax.swing.GroupLayout(composersPanel);
		composersPanel.setLayout(composersPanelLayout);
		composersPanelLayout.setHorizontalGroup(
				composersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
				.addGroup(composersPanelLayout.createSequentialGroup()
						.addContainerGap()
						.addGroup(composersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
								.addComponent(nodesCheckBox)
								.addComponent(gaussCheckBox)
								.addComponent(pointsCheckBox)
								.addComponent(elementsCheckBox)
								.addComponent(equationsCheckBox)
								.addComponent(restraintsCheckBox)
								.addComponent(nodalLoadsCheckBox)
								.addComponent(elementLoadsCheckBox))
								.addContainerGap(256, Short.MAX_VALUE))
		);
		composersPanelLayout.setVerticalGroup(
				composersPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
				.addGroup(composersPanelLayout.createSequentialGroup()
						.addContainerGap()
						.addComponent(nodesCheckBox)
						.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
						.addComponent(gaussCheckBox)
						.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
						.addComponent(pointsCheckBox)
						.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
						.addComponent(elementsCheckBox)
						.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
						.addComponent(equationsCheckBox)
						.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
						.addComponent(restraintsCheckBox)
						.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
						.addComponent(nodalLoadsCheckBox)
						.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
						.addComponent(elementLoadsCheckBox)
						.addContainerGap(17, Short.MAX_VALUE))
		);
	}

	/** {@inheritDoc} */
	@Override
	public void approvedPerform() {
		parent.getView().getController().getComposer(NodesComposer.NODES_COMPOSER).getVisualizable().setIsOn(nodesCheckBox.isSelected());

		parent.getView().getController().getComposer(GaussComposer.GAUSS_COMPOSER).getVisualizable().setIsOn(gaussCheckBox.isSelected());

		parent.getView().getController().getComposer(PointsComposer.POINTS_COMPOSER).getVisualizable().setIsOn(pointsCheckBox.isSelected());

		parent.getView().getController().getComposer(ElementsComposer.ELEMENTS_COMPOSER).getVisualizable().setIsOn(elementsCheckBox.isSelected());

		parent.getView().getController().getComposer(EquationsComposer.EQUATIONS_COMPOSER).getVisualizable().setIsOn(equationsCheckBox.isSelected());

		parent.getView().getController().getComposer(RestraintsComposer.RESTRAINTS_COMPOSER).getVisualizable().setIsOn(restraintsCheckBox.isSelected());

		parent.getView().getController().getComposer(ElementLoadsComposer.ELEMENT_LOAD_COMPOSER).getVisualizable().setIsOn(elementLoadsCheckBox.isSelected());

		parent.getView().getController().getComposer(NodalLoadsComposer.NODAL_LOADS_COMPOSER).getVisualizable().setIsOn(nodalLoadsCheckBox.isSelected());
	}
}
