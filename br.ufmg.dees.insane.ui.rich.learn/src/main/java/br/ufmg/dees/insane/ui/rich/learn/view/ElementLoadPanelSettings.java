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
import javax.swing.LayoutStyle;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.SettingsPanel;
import br.ufmg.dees.insane.commons.visualizable.ElementLoadVisualizable;

/**
 * ElementLoadPanelSettings is a class that makes the element loads settings panel.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ElementLoadPanelSettings extends SettingsPanel {
	
	private static final long serialVersionUID = 1L;
	
	private ElementLoadVisualizable elementLoadVisualizable;
	private ResourceBundle bundle;
	
	private JPanel labelPanel = new JPanel();
	private JLabel fontLabel = new JLabel();
	private JComboBox fontComboBox = new JComboBox();
	private JLabel sizeLabel = new JLabel();
	private JComboBox sizeComboBox = new JComboBox();
	private JRadioButton boldRadioButton = new JRadioButton();
	private JRadioButton italicRadioButton = new JRadioButton();
	private JRadioButton plainRadioButton = new JRadioButton();
	private JCheckBox labelOnCheckBox = new JCheckBox();
	private JLabel colorLabel = new JLabel();
	private JButton colorButton = new JButton();

	private JPanel elementLoadPanel = new JPanel();
	private JLabel areaLabel = new JLabel();
	private JLabel lineLabel = new JLabel();
	private JLabel volumeLabel = new JLabel();
	private JLabel pointLabel = new JLabel();
	private JButton areaButton = new JButton();
	private JButton lineButton = new JButton();
	private JButton volumeButton = new JButton();
	private JButton pointButton = new JButton();

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ElementLoadPanelSettings(InternalInterface parent) {
		this.elementLoadVisualizable = parent.getView().getViewState().getElementLoadVisualizable();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		this.setLabel(bundle.getString("uiElementLoadSettingsDialog"));
		
		mountLabelPanel();
		mountElementLoadPanel();
		GroupLayout layout = new GroupLayout(this);
		this.setLayout(layout);
		layout.setHorizontalGroup(
				layout.createParallelGroup(GroupLayout.Alignment.LEADING)
				.addComponent(labelPanel, GroupLayout.DEFAULT_SIZE, 338, Short.MAX_VALUE)
				.addComponent(elementLoadPanel, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
		);
		layout.setVerticalGroup(
				layout.createParallelGroup(GroupLayout.Alignment.LEADING)
				.addGroup(layout.createSequentialGroup()
						.addComponent(labelPanel, GroupLayout.PREFERRED_SIZE, 135, GroupLayout.PREFERRED_SIZE)
						.addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
						.addComponent(elementLoadPanel, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
		);
	}

	/**
	 * The method to mount the label panel.
	 */
	private void mountLabelPanel() {
		labelPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("uilabelLabelSettings")));
		
		fontLabel.setText(bundle.getString("uiFontLabelSettings"));
		fontComboBox.setModel(new DefaultComboBoxModel(new String[] { "Arial", "Monospaced", "SansSerif", "Time" }));
		fontComboBox.setSelectedItem(elementLoadVisualizable.getLabelFontType());
		
		sizeLabel.setText(bundle.getString("uiSizeLabelSettings"));
		sizeComboBox.setEditable(true);
		sizeComboBox.setModel(new DefaultComboBoxModel(new String[] { "2", "4", "6", "8", "10", "12", "14", "16", "18", "20", "22", "24" }));
		sizeComboBox.setSelectedItem(elementLoadVisualizable.getLabelSize() + "");
		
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
		labelOnCheckBox.setSelected(elementLoadVisualizable.isLabelOn());
		labelOnCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		labelOnCheckBox.setMargin(new Insets(0, 0, 0, 0));

		if (elementLoadVisualizable.getLabelStyle() == 0) {
			plainRadioButton.setSelected(true);
			boldRadioButton.setSelected(false);
			italicRadioButton.setSelected(false);
		}
		if (elementLoadVisualizable.getLabelStyle() == 1) {
			plainRadioButton.setSelected(false);
			boldRadioButton.setSelected(true);
			italicRadioButton.setSelected(false);
		}
		if (elementLoadVisualizable.getLabelStyle() == 2) {
			plainRadioButton.setSelected(true);
			boldRadioButton.setSelected(false);
			italicRadioButton.setSelected(true);
		}
		if (elementLoadVisualizable.getLabelStyle() == 3) {
			plainRadioButton.setSelected(false);
			boldRadioButton.setSelected(true);
			italicRadioButton.setSelected(true);
		}
		
		colorLabel.setText(bundle.getString("uiColorLabelSettings"));
		colorButton.setText(" ");
		colorButton.setBackground(elementLoadVisualizable.getLabelColor());
		colorButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				colorButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiChooseLabelColorLabelSettings"), colorButton.getBackground()));
			}
		});
		
		GroupLayout labelPanelLayout = new GroupLayout(labelPanel);
		labelPanel.setLayout(labelPanelLayout);
		labelPanelLayout.setHorizontalGroup(
				labelPanelLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
				.addGroup(labelPanelLayout.createSequentialGroup()
						.addContainerGap()
						.addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
								.addGroup(labelPanelLayout.createSequentialGroup()
										.addComponent(plainRadioButton)
										.addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
										.addComponent(boldRadioButton)
										.addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
										.addComponent(italicRadioButton))
										.addGroup(labelPanelLayout.createSequentialGroup()
												.addComponent(fontLabel)
												.addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
												.addComponent(fontComboBox, GroupLayout.PREFERRED_SIZE, 103, GroupLayout.PREFERRED_SIZE)))
												.addGap(34, 34, 34)
												.addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
														.addGroup(labelPanelLayout.createSequentialGroup()
																.addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
																		.addComponent(sizeLabel)
																		.addComponent(colorLabel))
																		.addGap(21, 21, 21)
																		.addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.TRAILING)
																				.addComponent(sizeComboBox, GroupLayout.PREFERRED_SIZE, 73, GroupLayout.PREFERRED_SIZE)
																				.addComponent(colorButton, GroupLayout.PREFERRED_SIZE, 73, GroupLayout.PREFERRED_SIZE)))
																				.addComponent(labelOnCheckBox))
																				.addGap(30, 30, 30))
		);
		labelPanelLayout.setVerticalGroup(
				labelPanelLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
				.addGroup(labelPanelLayout.createSequentialGroup()
						.addContainerGap()
						.addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
								.addGroup(labelPanelLayout.createSequentialGroup()
										.addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
												.addComponent(fontLabel)
												.addComponent(fontComboBox, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
												.addGap(18, 18, 18)
												.addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
														.addComponent(plainRadioButton)
														.addComponent(boldRadioButton)
														.addComponent(italicRadioButton)
														.addComponent(labelOnCheckBox)))
														.addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
																.addComponent(sizeLabel)
																.addComponent(sizeComboBox, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)))
																.addPreferredGap(LayoutStyle.ComponentPlacement.RELATED, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
																.addGroup(labelPanelLayout.createParallelGroup(GroupLayout.Alignment.BASELINE)
																		.addComponent(colorLabel)
																		.addComponent(colorButton))
																		.addGap(24, 24, 24))
		);
	}

	/**
	 * The method to mount the element load panel.
	 */
	private void mountElementLoadPanel() {
		elementLoadPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(bundle.getString("uiElementLoadSettingsDialog")));
		
		areaLabel.setText(bundle.getString("uiAreaElementLoadSettings"));

		lineLabel.setText(bundle.getString("uiLineElementLoadSettings"));

		volumeLabel.setText(bundle.getString("uiVolumeElementLoadSettings"));

		pointLabel.setText(bundle.getString("uiPointElementLoadSettings"));
		
		areaButton.setText(" ");
		areaButton.setBackground(elementLoadVisualizable.getColorAreaLoad());
		areaButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(ActionEvent e) {
				areaButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiAreaColorSettings"), areaButton.getBackground()));
			}
        });

		lineButton.setText(" ");
		lineButton.setBackground(elementLoadVisualizable.getColorLineLoad());
		lineButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(ActionEvent e) {
				lineButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiLineColorSettings"), lineButton.getBackground()));
			}
        });

		volumeButton.setText(" ");
		volumeButton.setBackground(elementLoadVisualizable.getColorVolumeLoad());
		volumeButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(ActionEvent e) {
				volumeButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiVolumeColorSettings"), volumeButton.getBackground()));
			}
        });
		
		pointButton.setText(" ");
		pointButton.setBackground(elementLoadVisualizable.getColorPointLoad());
		pointButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
            	pointButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiPointColorSettings"), pointButton.getBackground()));
            }
        });

		javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(elementLoadPanel);
		elementLoadPanel.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(areaLabel)
                    .addComponent(areaButton))
                .addGap(47, 47, 47)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lineLabel)
                    .addComponent(lineButton))
                .addGap(43, 43, 43)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(volumeLabel)
                    .addComponent(volumeButton))
                .addGap(46, 46, 46)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pointLabel)
                    .addComponent(pointButton))
                .addContainerGap(58, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(pointLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pointButton))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(areaLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(areaButton))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(lineLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lineButton))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(volumeLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(volumeButton)))
                .addContainerGap(26, Short.MAX_VALUE))
        );
	}

	/** {@inheritDoc} */
	@Override
	public void approvedPerform() {
		elementLoadVisualizable.setLabelFontType((String) fontComboBox.getSelectedItem());
		
		elementLoadVisualizable.setLabelSize(Integer.parseInt((String) sizeComboBox.getSelectedItem()));
		
		if (plainRadioButton.isSelected()) {
			elementLoadVisualizable.setLabelStyle((byte) (Font.PLAIN));
		}
		if (boldRadioButton.isSelected()) {
			elementLoadVisualizable.setLabelStyle((byte) (Font.BOLD));
		}
		if (italicRadioButton.isSelected()) {
			elementLoadVisualizable.setLabelStyle((byte) (Font.ITALIC));
		}
		if (boldRadioButton.isSelected() && italicRadioButton.isSelected()) {
			elementLoadVisualizable.setLabelStyle((byte) (Font.BOLD + Font.ITALIC));
		}
		
		if (labelOnCheckBox.isSelected()) {
			elementLoadVisualizable.setLabelOn(true);
		} else {
			elementLoadVisualizable.setLabelOn(false);
		}
		
		elementLoadVisualizable.setLabelColor(colorButton.getBackground());
		
		elementLoadVisualizable.setColorAreaLoad(areaButton.getBackground());
		elementLoadVisualizable.setColorLineLoad(lineButton.getBackground());
		elementLoadVisualizable.setColorVolumeLoad(volumeButton.getBackground());
		elementLoadVisualizable.setColorPointLoad(pointButton.getBackground());
	}
}
