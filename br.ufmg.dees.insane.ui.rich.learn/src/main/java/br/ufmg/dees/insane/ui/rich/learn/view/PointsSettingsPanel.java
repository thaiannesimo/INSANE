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
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;

/**
 * PointsSettingsPanel is a class that makes the points settings panel.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class PointsSettingsPanel extends SettingsPanel {
	
	private static final long serialVersionUID = 1L;
	private VertexVisualizable vertexVisualizable;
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
	private JPanel vertexPanel = new JPanel();
	private JLabel vertexTypeLabel = new JLabel();
	private JComboBox vertexTypeComboBox = new JComboBox();
	private JLabel sizeVertexLabel = new JLabel();
	private JComboBox sizeVertexComboBox = new JComboBox();
	private JButton colorVertexButton = new JButton();
	private JLabel colorVertexLabel = new JLabel();

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 * @param label A label.
	 */
	public PointsSettingsPanel(InternalInterface parent, String label) {
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());
		this.vertexVisualizable = ((LearnViewState) parent.getView().getViewState()).getPointVisualizable();
		this.setLabel(label);
		
		mountLabelPanel();
		mountVertexPanel();
		GroupLayout layout = new GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(labelPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 340, Short.MAX_VALUE)
            .addComponent(vertexPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(labelPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(vertexPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
	}

	/**
	 * The method to mount the label panel.
	 */
	private void mountLabelPanel() {
		labelPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("uilabelLabelSettings")));
		
		fontLabel.setText(bundle.getString("uiFontLabelSettings"));
		fontComboBox.setModel(new DefaultComboBoxModel(new String[] { "Arial", "Monospaced", "SansSerif", "Time" }));
		fontComboBox.setSelectedItem(vertexVisualizable.getLabelFontType());
		
		sizeLabel.setText(bundle.getString("uiSizeLabelSettings"));
		sizeComboBox.setEditable(true);
		sizeComboBox.setModel(new DefaultComboBoxModel(new String[] { "2", "4", "6", "8", "10", "12", "14", "16", "18", "20", "22", "24" }));
		sizeComboBox.setSelectedItem(vertexVisualizable.getLabelSize() + "");
		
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
		labelOnCheckBox.setSelected(vertexVisualizable.isLabelOn());
		labelOnCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		labelOnCheckBox.setMargin(new Insets(0, 0, 0, 0));

		if (vertexVisualizable.getLabelStyle() == 0) {
			plainRadioButton.setSelected(true);
			boldRadioButton.setSelected(false);
			italicRadioButton.setSelected(false);
		}
		if (vertexVisualizable.getLabelStyle() == 1) {
			plainRadioButton.setSelected(false);
			boldRadioButton.setSelected(true);
			italicRadioButton.setSelected(false);
		}
		if (vertexVisualizable.getLabelStyle() == 2) {
			plainRadioButton.setSelected(true);
			boldRadioButton.setSelected(false);
			italicRadioButton.setSelected(true);
		}
		if (vertexVisualizable.getLabelStyle() == 3) {
			plainRadioButton.setSelected(false);
			boldRadioButton.setSelected(true);
			italicRadioButton.setSelected(true);
		}
		
		colorLabel.setText(bundle.getString("uiColorLabelSettings"));
		colorButton.setText(" ");
		colorButton.setBackground(vertexVisualizable.getLabelColor());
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
	 * The method to mount the vertex panel.
	 */
	private void mountVertexPanel() {
		vertexPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(this.getLabel()));
		
        vertexTypeLabel.setText(bundle.getString("uiMarkTypeSettings"));
        vertexTypeComboBox.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "VLINE", "HLINE", "PLUS", "TIMES", "STAR", "CIRC", "SQUARE", "TRIANGLE", "DIAMOND", "POINT", "NONE" }));
        switch (vertexVisualizable.getMarkType()) {
		case 0:
			vertexTypeComboBox.setSelectedItem("VLINE");
			break;
		case 1:
			vertexTypeComboBox.setSelectedItem("HLINE");
			break;
		case 2:
			vertexTypeComboBox.setSelectedItem("PLUS");
			break;
		case 3:
			vertexTypeComboBox.setSelectedItem("TIMES");
			break;
		case 4:
			vertexTypeComboBox.setSelectedItem("STAR");
			break;
		case 5:
			vertexTypeComboBox.setSelectedItem("CIRC");
			break;
		case 6:
			vertexTypeComboBox.setSelectedItem("SQUARE");
			break;
		case 7:
			vertexTypeComboBox.setSelectedItem("TRIANGLE");
			break;
		case 8:
			vertexTypeComboBox.setSelectedItem("DIAMOND");
			break;
		case 9:
			vertexTypeComboBox.setSelectedItem("POINT");
			break;
		case 10:
			vertexTypeComboBox.setSelectedItem("NONE");
			break;
		default:
			break;
		}
        
        sizeVertexLabel.setText(bundle.getString("uiSizeLabelSettings"));
        sizeVertexComboBox.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "2", "4", "6", "8", "10", "12", "14", "16", "18", "20", "22", "24" }));
        sizeVertexComboBox.setEditable(true);
        sizeVertexComboBox.setSelectedItem(vertexVisualizable.getMarkSize() + "");
        
        colorVertexLabel.setText(bundle.getString("uiColorLabelSettings"));
        colorVertexButton.setText(" ");
        colorVertexButton.setBackground(vertexVisualizable.getColor());
        colorVertexButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				colorVertexButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiChooseMarkColorSettings"), colorVertexButton.getBackground()));
			}
		});
        
        javax.swing.GroupLayout vertexPanelLayout = new javax.swing.GroupLayout(vertexPanel);
        vertexPanel.setLayout(vertexPanelLayout);
        vertexPanelLayout.setHorizontalGroup(
            vertexPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(vertexPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(vertexTypeLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(vertexTypeComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addGroup(vertexPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(colorVertexLabel)
                    .addComponent(sizeVertexLabel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(vertexPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(colorVertexButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sizeVertexComboBox, 0, 78, Short.MAX_VALUE))
                .addContainerGap(34, Short.MAX_VALUE))
        );
        vertexPanelLayout.setVerticalGroup(
            vertexPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(vertexPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(vertexPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(vertexTypeLabel)
                    .addComponent(sizeVertexLabel)
                    .addComponent(vertexTypeComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(sizeVertexComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(vertexPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(colorVertexLabel)
                    .addComponent(colorVertexButton))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
	}

	/** {@inheritDoc} */
	@Override
	public void approvedPerform() {
		vertexVisualizable.setLabelFontType((String) fontComboBox.getSelectedItem());
		
		vertexVisualizable.setLabelSize(Integer.parseInt((String) sizeComboBox.getSelectedItem()));
		
		if (plainRadioButton.isSelected()) {
			vertexVisualizable.setLabelStyle((byte) (Font.PLAIN));
		}
		if (boldRadioButton.isSelected()) {
			vertexVisualizable.setLabelStyle((byte) (Font.BOLD));
		}
		if (italicRadioButton.isSelected()) {
			vertexVisualizable.setLabelStyle((byte) (Font.ITALIC));
		}
		if (boldRadioButton.isSelected() && italicRadioButton.isSelected()) {
			vertexVisualizable.setLabelStyle((byte) (Font.BOLD + Font.ITALIC));
		}
		
		if (labelOnCheckBox.isSelected()) {
			vertexVisualizable.setLabelOn(true);
		} else {
			vertexVisualizable.setLabelOn(false);
		}
		
		vertexVisualizable.setLabelColor(colorButton.getBackground());

		if (vertexTypeComboBox.getSelectedItem().equals("VLINE")) {
			vertexVisualizable.setMarkType((byte) 0);
		}
		if (vertexTypeComboBox.getSelectedItem().equals("HLINE")) {
			vertexVisualizable.setMarkType((byte) 1);
		}
		if (vertexTypeComboBox.getSelectedItem().equals("PLUS")) {
			vertexVisualizable.setMarkType((byte) 2);
		}
		if (vertexTypeComboBox.getSelectedItem().equals("TIMES")) {
			vertexVisualizable.setMarkType((byte) 3);
		}
		if (vertexTypeComboBox.getSelectedItem().equals("STAR")) {
			vertexVisualizable.setMarkType((byte) 4);
		}
		if (vertexTypeComboBox.getSelectedItem().equals("CIRC")) {
			vertexVisualizable.setMarkType((byte) 5);
		}
		if (vertexTypeComboBox.getSelectedItem().equals("SQUARE")) {
			vertexVisualizable.setMarkType((byte) 6);
		}
		if (vertexTypeComboBox.getSelectedItem().equals("TRIANGLE")) {
			vertexVisualizable.setMarkType((byte) 7);
		}
		if (vertexTypeComboBox.getSelectedItem().equals("DIAMOND")) {
			vertexVisualizable.setMarkType((byte) 8);
		}
		if (vertexTypeComboBox.getSelectedItem().equals("POINT")) {
			vertexVisualizable.setMarkType((byte) 9);
		}
		if (vertexTypeComboBox.getSelectedItem().equals("NONE")) {
			vertexVisualizable.setMarkType((byte) 10);
		}
		
		vertexVisualizable.setMarkSize(Integer.parseInt((String) sizeVertexComboBox.getSelectedItem()));
		
		vertexVisualizable.setColor(colorVertexButton.getBackground());
	}
}
