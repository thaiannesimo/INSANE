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
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;

/**
 * NodalLoadPanelSettings is a class that makes the nodal loads settings panel.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class NodalLoadPanelSettings extends SettingsPanel {
	
	private static final long serialVersionUID = 1L;
	
	private NodalLoadVisualizable nodalLoadVisualizable;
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

	private JPanel nodalLoadPanel = new JPanel();
	private JLabel rxLabel = new JLabel();
	private JLabel ryLabel = new JLabel();
	private JLabel rzLabel = new JLabel();
	private JLabel mxLabel = new JLabel();
	private JLabel myLabel = new JLabel();
	private JLabel mzLabel = new JLabel();
	private JButton rxButton = new JButton();
	private JButton ryButton = new JButton();
	private JButton rzButton = new JButton();
	private JButton mxButton = new JButton();
	private JButton myButton = new JButton();
	private JButton mzButton = new JButton();

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public NodalLoadPanelSettings(InternalInterface parent) {
		this.nodalLoadVisualizable = parent.getView().getViewState().getNodalLoadVisualizable();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		this.setLabel(bundle.getString("uiNodalLoadSettingsDialog"));
		
		mountLabelPanel();
		mountNodalLoadPanel();
		GroupLayout layout = new GroupLayout(this);
		this.setLayout(layout);
		layout.setHorizontalGroup(
				layout.createParallelGroup(GroupLayout.Alignment.LEADING)
				.addComponent(labelPanel, GroupLayout.DEFAULT_SIZE, 338, Short.MAX_VALUE)
				.addComponent(nodalLoadPanel, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
		);
		layout.setVerticalGroup(
				layout.createParallelGroup(GroupLayout.Alignment.LEADING)
				.addGroup(layout.createSequentialGroup()
						.addComponent(labelPanel, GroupLayout.PREFERRED_SIZE, 135, GroupLayout.PREFERRED_SIZE)
						.addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
						.addComponent(nodalLoadPanel, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
		);
	}

	/**
	 * The method to mount the label panel.
	 */
	private void mountLabelPanel() {
		labelPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("uilabelLabelSettings")));
		
		fontLabel.setText(bundle.getString("uiFontLabelSettings"));
		fontComboBox.setModel(new DefaultComboBoxModel(new String[] { "Arial", "Monospaced", "SansSerif", "Time" }));
		fontComboBox.setSelectedItem(nodalLoadVisualizable.getLabelFontType());
		
		sizeLabel.setText(bundle.getString("uiSizeLabelSettings"));
		sizeComboBox.setEditable(true);
		sizeComboBox.setModel(new DefaultComboBoxModel(new String[] { "2", "4", "6", "8", "10", "12", "14", "16", "18", "20", "22", "24" }));
		sizeComboBox.setSelectedItem(nodalLoadVisualizable.getLabelSize() + "");
		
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
		labelOnCheckBox.setSelected(nodalLoadVisualizable.isLabelOn());
		labelOnCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		labelOnCheckBox.setMargin(new Insets(0, 0, 0, 0));

		if (nodalLoadVisualizable.getLabelStyle() == 0) {
			plainRadioButton.setSelected(true);
			boldRadioButton.setSelected(false);
			italicRadioButton.setSelected(false);
		}
		if (nodalLoadVisualizable.getLabelStyle() == 1) {
			plainRadioButton.setSelected(false);
			boldRadioButton.setSelected(true);
			italicRadioButton.setSelected(false);
		}
		if (nodalLoadVisualizable.getLabelStyle() == 2) {
			plainRadioButton.setSelected(true);
			boldRadioButton.setSelected(false);
			italicRadioButton.setSelected(true);
		}
		if (nodalLoadVisualizable.getLabelStyle() == 3) {
			plainRadioButton.setSelected(false);
			boldRadioButton.setSelected(true);
			italicRadioButton.setSelected(true);
		}
		
		colorLabel.setText(bundle.getString("uiColorLabelSettings"));
		colorButton.setText(" ");
		colorButton.setBackground(nodalLoadVisualizable.getLabelColor());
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
	 * The method to mount the nodal load panel.
	 */
	private void mountNodalLoadPanel() {
		nodalLoadPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(bundle.getString("uiNodalLoadSettingsDialog")));
        rxLabel.setText("Rx");

        mxLabel.setText("Mx");

        ryLabel.setText("Ry");

        myLabel.setText("My");

        rzLabel.setText("Rz");

        mzLabel.setText("Mz");
        
        rxButton.setText(" ");
        rxButton.setBackground(nodalLoadVisualizable.getColorRX());
        rxButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				rxButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiRxColorEquationsSettings"), rxButton.getBackground()));
			}
		});
        
        ryButton.setText(" ");
        ryButton.setBackground(nodalLoadVisualizable.getColorRY());
        ryButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ryButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiRyColorEquationsSettings"), ryButton.getBackground()));
			}
		});
		
		rzButton.setText(" ");
		rzButton.setBackground(nodalLoadVisualizable.getColorRZ());
		rzButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				rzButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiRzColorEquationsSettings"), rzButton.getBackground()));
			}
		});
		
        mxButton.setText(" ");
        mxButton.setBackground(nodalLoadVisualizable.getColorMX());
        mxButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				mxButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiMxColorEquationsSettings"), mxButton.getBackground()));
			}
		});
		
        myButton.setText(" ");
        myButton.setBackground(nodalLoadVisualizable.getColorMY());
        myButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				myButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiMyColorEquationsSettings"), myButton.getBackground()));
			}
		});
		
        mzButton.setText(" ");
        mzButton.setBackground(nodalLoadVisualizable.getColorMZ());
        mzButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				mzButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiMzColorEquationsSettings"), mzButton.getBackground()));
			}
		});
		
        javax.swing.GroupLayout nodalLoadPanelLayout = new javax.swing.GroupLayout(nodalLoadPanel);
        nodalLoadPanel.setLayout(nodalLoadPanelLayout);
        nodalLoadPanelLayout.setHorizontalGroup(
            nodalLoadPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, nodalLoadPanelLayout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(nodalLoadPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(rxLabel)
                    .addComponent(mxLabel))
                .addGap(4, 4, 4)
                .addGroup(nodalLoadPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(rxButton)
                    .addComponent(mxButton))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 45, Short.MAX_VALUE)
                .addGroup(nodalLoadPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(ryLabel)
                    .addComponent(myLabel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(nodalLoadPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(ryButton)
                    .addComponent(myButton))
                .addGap(49, 49, 49)
                .addGroup(nodalLoadPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(rzLabel)
                    .addComponent(mzLabel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(nodalLoadPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(rzButton)
                    .addComponent(mzButton))
                .addGap(38, 38, 38))
        );
        nodalLoadPanelLayout.setVerticalGroup(
            nodalLoadPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, nodalLoadPanelLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(nodalLoadPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(ryLabel)
                    .addComponent(ryButton))
                .addGap(14, 14, 14)
                .addGroup(nodalLoadPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(myLabel)
                    .addComponent(myButton))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, nodalLoadPanelLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(nodalLoadPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rxLabel)
                    .addComponent(rxButton))
                .addGap(14, 14, 14)
                .addGroup(nodalLoadPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(mxLabel)
                    .addComponent(mxButton))
                .addContainerGap())
            .addGroup(nodalLoadPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(nodalLoadPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rzLabel)
                    .addComponent(rzButton))
                .addGap(14, 14, 14)
                .addGroup(nodalLoadPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(mzLabel)
                    .addComponent(mzButton))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
	}

	/** {@inheritDoc} */
	@Override
	public void approvedPerform() {
		nodalLoadVisualizable.setLabelFontType((String) fontComboBox.getSelectedItem());
		
		nodalLoadVisualizable.setLabelSize(Integer.parseInt((String) sizeComboBox.getSelectedItem()));
		
		if (plainRadioButton.isSelected()) {
			nodalLoadVisualizable.setLabelStyle((byte) (Font.PLAIN));
		}
		if (boldRadioButton.isSelected()) {
			nodalLoadVisualizable.setLabelStyle((byte) (Font.BOLD));
		}
		if (italicRadioButton.isSelected()) {
			nodalLoadVisualizable.setLabelStyle((byte) (Font.ITALIC));
		}
		if (boldRadioButton.isSelected() && italicRadioButton.isSelected()) {
			nodalLoadVisualizable.setLabelStyle((byte) (Font.BOLD + Font.ITALIC));
		}
		
		if (labelOnCheckBox.isSelected()) {
			nodalLoadVisualizable.setLabelOn(true);
		} else {
			nodalLoadVisualizable.setLabelOn(false);
		}
		
		nodalLoadVisualizable.setLabelColor(colorButton.getBackground());
		
		nodalLoadVisualizable.setColorRX(rxButton.getBackground());
		nodalLoadVisualizable.setColorRY(ryButton.getBackground());
		nodalLoadVisualizable.setColorRZ(rzButton.getBackground());
		nodalLoadVisualizable.setColorMX(mxButton.getBackground());
		nodalLoadVisualizable.setColorMY(myButton.getBackground());
		nodalLoadVisualizable.setColorMZ(mzButton.getBackground());
	}
}
