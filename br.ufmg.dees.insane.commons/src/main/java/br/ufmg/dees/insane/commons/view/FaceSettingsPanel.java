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

import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.LayoutStyle;

import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;

/**
 * 
 * @author Samuel Penna
 *
 */
public class FaceSettingsPanel extends SettingsPanel {

	private static final long serialVersionUID = 1L;

	private final FaceVisualizable faceVisualizable;
	private final ResourceBundle bundle;

	private final JPanel labelPanel = new JPanel();
	private final JLabel fontLabel = new JLabel();
	private final JComboBox fontComboBox = new JComboBox();
	private final JLabel sizeLabel = new JLabel();
	private final JComboBox sizeComboBox = new JComboBox();
	private final JRadioButton boldRadioButton = new JRadioButton();
	private final JRadioButton italicRadioButton = new JRadioButton();
	private final JRadioButton plainRadioButton = new JRadioButton();
	private final JCheckBox labelOnCheckBox = new JCheckBox();
	private final JLabel colorLabel = new JLabel();
	private final JButton colorButton = new JButton();

	private final JPanel facePanel = new JPanel();
	private final JLabel fillTypeLabel = new JLabel();
	private final JComboBox fillTypeComboBox = new JComboBox();
	private final JLabel intensityLabel = new JLabel();
	private final JTextField intensityTextField = new JTextField();
	private final JButton colorFaceButton = new JButton();
	private final JLabel colorFaceLabel = new JLabel();

	/**
	 * Constructor.
	 * @param parent parent
	 * @param label label
	 */
	public FaceSettingsPanel(InternalInterface parent, String label) {
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());
		this.faceVisualizable = parent.getView().getViewState().getFaceVisualizable();
		this.setLabel(label);

		mountLabelPanel();
		mountFacePanel();
		GroupLayout layout = new GroupLayout(this);
		this.setLayout(layout);
		layout.setHorizontalGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING).addComponent(labelPanel, GroupLayout.DEFAULT_SIZE, 338, Short.MAX_VALUE).addComponent(facePanel, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE));
		layout.setVerticalGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addComponent(labelPanel, GroupLayout.PREFERRED_SIZE, 135, GroupLayout.PREFERRED_SIZE).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addComponent(facePanel, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
	}

	/**
	 * Mounts label panel.
	 */
	private void mountLabelPanel() {
		labelPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("uilabelLabelSettings")));

		fontLabel.setText(bundle.getString("uiFontLabelSettings"));
		fontComboBox.setModel(new DefaultComboBoxModel(new String[] { "Arial", "Monospaced", "SansSerif", "Time" }));
		fontComboBox.setSelectedItem(faceVisualizable.getLabelFontType());

		sizeLabel.setText(bundle.getString("uiSizeLabelSettings"));
		sizeComboBox.setEditable(true);
		sizeComboBox.setModel(new DefaultComboBoxModel(new String[] { "2", "4", "6", "8", "10", "12", "14", "16", "18", "20", "22", "24" }));
		sizeComboBox.setSelectedItem(faceVisualizable.getLabelSize() + "");

		plainRadioButton.setText(bundle.getString("uiPlainLabelSettings"));
		plainRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		plainRadioButton.setMargin(new java.awt.Insets(0, 0, 0, 0));
		plainRadioButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (plainRadioButton.isSelected()) {
					boldRadioButton.setSelected(false);
				} else {
					boldRadioButton.setSelected(true);
				}
			}
		});

		boldRadioButton.setText(bundle.getString("uiBoldLabelSettings"));
		boldRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		boldRadioButton.setMargin(new Insets(0, 0, 0, 0));
		boldRadioButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (boldRadioButton.isSelected()) {
					plainRadioButton.setSelected(false);
				} else {
					plainRadioButton.setSelected(true);
				}
			}
		});

		italicRadioButton.setText(bundle.getString("uiItalicLabelSettings"));
		italicRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		italicRadioButton.setMargin(new Insets(0, 0, 0, 0));

		labelOnCheckBox.setText(bundle.getString("uiLabelOnLabelSettings"));
		labelOnCheckBox.setSelected(faceVisualizable.isLabelOn());
		labelOnCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		labelOnCheckBox.setMargin(new Insets(0, 0, 0, 0));

		if (faceVisualizable.getLabelStyle() == 0) {
			plainRadioButton.setSelected(true);
			boldRadioButton.setSelected(false);
			italicRadioButton.setSelected(false);
		}
		if (faceVisualizable.getLabelStyle() == 1) {
			plainRadioButton.setSelected(false);
			boldRadioButton.setSelected(true);
			italicRadioButton.setSelected(false);
		}
		if (faceVisualizable.getLabelStyle() == 2) {
			plainRadioButton.setSelected(true);
			boldRadioButton.setSelected(false);
			italicRadioButton.setSelected(true);
		}
		if (faceVisualizable.getLabelStyle() == 3) {
			plainRadioButton.setSelected(false);
			boldRadioButton.setSelected(true);
			italicRadioButton.setSelected(true);
		}

		colorLabel.setText(bundle.getString("uiColorLabelSettings"));
		colorButton.setText(" ");
		colorButton.setBackground(faceVisualizable.getLabelColor());
		colorButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				colorButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiChooseLabelColorLabelSettings"), colorButton.getBackground()));
			}
		});

		GroupLayout labelPanelLayout = new GroupLayout(labelPanel);
		labelPanel.setLayout(labelPanelLayout);
		labelPanelLayout.setHorizontalGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(labelPanelLayout.createSequentialGroup().addContainerGap().addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(labelPanelLayout.createSequentialGroup().addComponent(plainRadioButton).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addComponent(boldRadioButton).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addComponent(italicRadioButton)).addGroup(labelPanelLayout.createSequentialGroup().addComponent(fontLabel).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addComponent(fontComboBox, GroupLayout.PREFERRED_SIZE, 103, GroupLayout.PREFERRED_SIZE))).addGap(34, 34, 34).addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(labelPanelLayout.createSequentialGroup().addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addComponent(sizeLabel).addComponent(colorLabel)).addGap(21, 21, 21).addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.TRAILING).addComponent(sizeComboBox, GroupLayout.PREFERRED_SIZE, 73, GroupLayout.PREFERRED_SIZE).addComponent(colorButton, GroupLayout.PREFERRED_SIZE, 73, GroupLayout.PREFERRED_SIZE))).addComponent(labelOnCheckBox)).addGap(30, 30, 30)));
		labelPanelLayout.setVerticalGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(labelPanelLayout.createSequentialGroup().addContainerGap().addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(labelPanelLayout.createSequentialGroup().addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(fontLabel).addComponent(fontComboBox, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)).addGap(18, 18, 18).addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(plainRadioButton).addComponent(boldRadioButton).addComponent(italicRadioButton).addComponent(labelOnCheckBox))).addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(sizeLabel).addComponent(sizeComboBox, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE).addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(colorLabel).addComponent(colorButton)).addGap(24, 24, 24)));
	}

	/**
	 * Mounts face panel.
	 */
	private void mountFacePanel() {
		facePanel.setBorder(BorderFactory.createTitledBorder(this.getLabel()));

		fillTypeLabel.setText(bundle.getString("uiFillTypeFaceSettings"));
		fillTypeComboBox.setModel(new DefaultComboBoxModel(new String[] { "NONE", "Transparent", "Opaque" }));
		fillTypeComboBox.setSelectedItem(faceVisualizable.getFillType());

		intensityLabel.setText(bundle.getString("uiIntensityFaceSettings"));
		colorFaceLabel.setText(bundle.getString("uiColorLabelSettings"));
		colorFaceButton.setText(" ");
		colorFaceButton.setBackground(faceVisualizable.getColor());
		colorFaceButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				colorFaceButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiColorFaceSettings"), colorFaceButton.getBackground()));
			}
		});

		intensityTextField.setText("0.50");

		GroupLayout elementPanelLayout = new GroupLayout(facePanel);
		facePanel.setLayout(elementPanelLayout);
		elementPanelLayout.setHorizontalGroup(elementPanelLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(elementPanelLayout.createSequentialGroup().addContainerGap().addComponent(fillTypeLabel).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addComponent(fillTypeComboBox, GroupLayout.PREFERRED_SIZE, 87, GroupLayout.PREFERRED_SIZE).addGap(32, 32, 32).addGroup(elementPanelLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addComponent(colorFaceLabel).addComponent(intensityLabel)).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addGroup(elementPanelLayout.createParallelGroup(GroupLayout.Alignment.TRAILING, false).addComponent(intensityTextField).addComponent(colorFaceButton, GroupLayout.DEFAULT_SIZE, 73, Short.MAX_VALUE)).addContainerGap(30, Short.MAX_VALUE)));
		elementPanelLayout.setVerticalGroup(elementPanelLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(elementPanelLayout.createSequentialGroup().addContainerGap().addGroup(elementPanelLayout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(fillTypeLabel).addComponent(intensityLabel).addComponent(fillTypeComboBox, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE).addComponent(intensityTextField, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)).addGap(14, 14, 14).addGroup(elementPanelLayout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(colorFaceLabel).addComponent(colorFaceButton)).addContainerGap(GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
	}

	/** {@inheritDoc} */
	@Override
	public void approvedPerform() {
		faceVisualizable.setLabelFontType((String) fontComboBox.getSelectedItem());

		faceVisualizable.setLabelSize(Integer.parseInt((String) sizeComboBox.getSelectedItem()));

		if (plainRadioButton.isSelected()) {
			faceVisualizable.setLabelStyle((byte) (Font.PLAIN));
		}
		if (boldRadioButton.isSelected()) {
			faceVisualizable.setLabelStyle((byte) (Font.BOLD));
		}
		if (italicRadioButton.isSelected()) {
			faceVisualizable.setLabelStyle((byte) (Font.ITALIC));
		}
		if (boldRadioButton.isSelected() && italicRadioButton.isSelected()) {
			faceVisualizable.setLabelStyle((byte) (Font.BOLD + Font.ITALIC));
		}

		if (labelOnCheckBox.isSelected()) {
			faceVisualizable.setLabelOn(true);
		} else {
			faceVisualizable.setLabelOn(false);
		}

		faceVisualizable.setLabelColor(colorButton.getBackground());

		faceVisualizable.setFillType((String) fillTypeComboBox.getSelectedItem());

		float aux = Float.parseFloat(intensityTextField.getText());
		if (aux > 1.0f) {
			aux = 1.0f;
		} else if (aux < 0) {
			aux = 0f;
		}
		intensityTextField.setText(aux + "");
		faceVisualizable.setIntensity(aux);

		faceVisualizable.setColor(colorFaceButton.getBackground());
	}
	
}
