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
import javax.swing.LayoutStyle;

import br.ufmg.dees.insane.commons.visualizable.DegenerationVisualizable;

public class DegenerationSettingsPanel extends SettingsPanel{
	
	private static final long serialVersionUID = 1L;
	
	private DegenerationVisualizable degenerationVisualizable;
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

	private JPanel degenerationPanel = new JPanel();
	private JLabel degenerationTypeLabel = new JLabel();
	private JComboBox degenerationTypeComboBox = new JComboBox();
	private JLabel sizeDegenerationLabel = new JLabel();
	private JComboBox sizeDegenerationComboBox = new JComboBox();
	private JButton colorDegenerationButton = new JButton();
	private JLabel colorDegenerationLabel = new JLabel();

	public DegenerationSettingsPanel(InternalInterface parent, String label){
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());
		this.degenerationVisualizable = parent.getView().getViewState().getDegenerationVisualizable();
		this.setLabel(label);
		
		mountLabelPanel();
		mountDegenerationPanel();
		GroupLayout layout = new GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(labelPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 340, Short.MAX_VALUE)
            .addComponent(degenerationPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(labelPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(degenerationPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
	}

	private void mountLabelPanel(){
		labelPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("uilabelLabelSettings")));
		
		fontLabel.setText(bundle.getString("uiFontLabelSettings"));
		fontComboBox.setModel(new DefaultComboBoxModel(new String[] { "Arial", "Monospaced", "SansSerif", "Time" }));
		fontComboBox.setSelectedItem(degenerationVisualizable.getLabelFontType());
		
		sizeLabel.setText(bundle.getString("uiSizeLabelSettings"));
		sizeComboBox.setEditable(true);
		sizeComboBox.setModel(new DefaultComboBoxModel(new String[] { "2", "4", "6", "8", "10", "12", "14", "16", "18", "20", "22", "24" }));
		sizeComboBox.setSelectedItem(degenerationVisualizable.getLabelSize()+"");
		
		plainRadioButton.setText(bundle.getString("uiPlainLabelSettings"));
		plainRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		plainRadioButton.setMargin(new java.awt.Insets(0, 0, 0, 0));
		plainRadioButton.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e){
				if(plainRadioButton.isSelected()){
					boldRadioButton.setSelected(false);
				}else{
					boldRadioButton.setSelected(true);
				}
			}
		});
		
		boldRadioButton.setText(bundle.getString("uiBoldLabelSettings"));
		boldRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		boldRadioButton.setMargin(new Insets(0, 0, 0, 0));
		boldRadioButton.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e){
				if(boldRadioButton.isSelected()){
					plainRadioButton.setSelected(false);
				}else{
					plainRadioButton.setSelected(true);
				}
			}
		});
		
		italicRadioButton.setText(bundle.getString("uiItalicLabelSettings"));
		italicRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		italicRadioButton.setMargin(new Insets(0, 0, 0, 0));

		labelOnCheckBox.setText(bundle.getString("uiLabelOnLabelSettings"));
		labelOnCheckBox.setSelected(degenerationVisualizable.isLabelOn());
		labelOnCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		labelOnCheckBox.setMargin(new Insets(0, 0, 0, 0));

		if(degenerationVisualizable.getLabelStyle() == 0){
			plainRadioButton.setSelected(true);
			boldRadioButton.setSelected(false);
			italicRadioButton.setSelected(false);
		}
		if(degenerationVisualizable.getLabelStyle() == 1){
			plainRadioButton.setSelected(false);
			boldRadioButton.setSelected(true);
			italicRadioButton.setSelected(false);
		}
		if(degenerationVisualizable.getLabelStyle() == 2){
			plainRadioButton.setSelected(true);
			boldRadioButton.setSelected(false);
			italicRadioButton.setSelected(true);
		}
		if(degenerationVisualizable.getLabelStyle() == 3){
			plainRadioButton.setSelected(false);
			boldRadioButton.setSelected(true);
			italicRadioButton.setSelected(true);
		}
		
		colorLabel.setText(bundle.getString("uiColorLabelSettings"));
		colorButton.setText(" ");
		colorButton.setBackground(degenerationVisualizable.getLabelColor());
		colorButton.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e){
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
	
	private void mountDegenerationPanel(){
		degenerationPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(this.getLabel()));
		
        degenerationTypeLabel.setText(bundle.getString("uiMarkTypeSettings"));
        degenerationTypeComboBox.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "VLINE", "HLINE", "PLUS", "TIMES", "STAR", "CIRC", "SQUARE", "TRIANGLE", "DIAMOND", "POINT", "NONE" }));
        switch (degenerationVisualizable.getMarkType()) {
		case 0:
			degenerationTypeComboBox.setSelectedItem("VLINE");
			break;
		case 1:
			degenerationTypeComboBox.setSelectedItem("HLINE");
			break;
		case 2:
			degenerationTypeComboBox.setSelectedItem("PLUS");
			break;
		case 3:
			degenerationTypeComboBox.setSelectedItem("TIMES");
			break;
		case 4:
			degenerationTypeComboBox.setSelectedItem("STAR");
			break;
		case 5:
			degenerationTypeComboBox.setSelectedItem("CIRC");
			break;
		case 6:
			degenerationTypeComboBox.setSelectedItem("SQUARE");
			break;
		case 7:
			degenerationTypeComboBox.setSelectedItem("TRIANGLE");
			break;
		case 8:
			degenerationTypeComboBox.setSelectedItem("DIAMOND");
			break;
		case 9:
			degenerationTypeComboBox.setSelectedItem("POINT");
			break;
		case 10:
			degenerationTypeComboBox.setSelectedItem("NONE");
			break;
		default:
			break;
		}
        
        sizeDegenerationLabel.setText(bundle.getString("uiSizeLabelSettings"));
        sizeDegenerationComboBox.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "2", "4", "6", "8", "10", "12", "14", "16", "18", "20", "22", "24" }));
        sizeDegenerationComboBox.setEditable(true);
        sizeDegenerationComboBox.setSelectedItem(degenerationVisualizable.getMarkSize()+"");
        
        colorDegenerationLabel.setText(bundle.getString("uiColorLabelSettings"));
        colorDegenerationButton.setText(" ");
        colorDegenerationButton.setBackground(degenerationVisualizable.getColor());
        colorDegenerationButton.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e){
				colorDegenerationButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiChooseMarkColorSettings"), colorDegenerationButton.getBackground()));
			}
		});
        
        javax.swing.GroupLayout degenerationPanelLayout = new javax.swing.GroupLayout(degenerationPanel);
        degenerationPanel.setLayout(degenerationPanelLayout);
        degenerationPanelLayout.setHorizontalGroup(
            degenerationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(degenerationPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(degenerationTypeLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(degenerationTypeComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addGroup(degenerationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(colorDegenerationLabel)
                    .addComponent(sizeDegenerationLabel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(degenerationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(colorDegenerationButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sizeDegenerationComboBox, 0, 78, Short.MAX_VALUE))
                .addContainerGap(34, Short.MAX_VALUE))
        );
        degenerationPanelLayout.setVerticalGroup(
            degenerationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(degenerationPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(degenerationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(degenerationTypeLabel)
                    .addComponent(sizeDegenerationLabel)
                    .addComponent(degenerationTypeComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(sizeDegenerationComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(degenerationPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(colorDegenerationLabel)
                    .addComponent(colorDegenerationButton))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
	}
	
	public void approvedPerform(){
		degenerationVisualizable.setLabelFontType((String) fontComboBox.getSelectedItem());
		
		degenerationVisualizable.setLabelSize(Integer.parseInt((String)sizeComboBox.getSelectedItem()));
		
		if(plainRadioButton.isSelected()){
			degenerationVisualizable.setLabelStyle((byte)(Font.PLAIN));
		}
		if(boldRadioButton.isSelected()){
			degenerationVisualizable.setLabelStyle((byte)(Font.BOLD));
		}
		if(italicRadioButton.isSelected()){
			degenerationVisualizable.setLabelStyle((byte)(Font.ITALIC));
		}
		if(boldRadioButton.isSelected() && italicRadioButton.isSelected()){
			degenerationVisualizable.setLabelStyle((byte)(Font.BOLD + Font.ITALIC));
		}
		
		if(labelOnCheckBox.isSelected()){
			degenerationVisualizable.setLabelOn(true);
		} else {
			degenerationVisualizable.setLabelOn(false);
		}
		
		degenerationVisualizable.setLabelColor(colorButton.getBackground());

		if(degenerationTypeComboBox.getSelectedItem().equals("VLINE")){
			degenerationVisualizable.setMarkType((byte)0);
		}
		if(degenerationTypeComboBox.getSelectedItem().equals("HLINE")){
			degenerationVisualizable.setMarkType((byte)1);
		}
		if(degenerationTypeComboBox.getSelectedItem().equals("PLUS")){
			degenerationVisualizable.setMarkType((byte)2);
		}
		if(degenerationTypeComboBox.getSelectedItem().equals("TIMES")){
			degenerationVisualizable.setMarkType((byte)3);
		}
		if(degenerationTypeComboBox.getSelectedItem().equals("STAR")){
			degenerationVisualizable.setMarkType((byte)4);
		}
		if(degenerationTypeComboBox.getSelectedItem().equals("CIRC")){
			degenerationVisualizable.setMarkType((byte)5);
		}
		if(degenerationTypeComboBox.getSelectedItem().equals("SQUARE")){
			degenerationVisualizable.setMarkType((byte)6);
		}
		if(degenerationTypeComboBox.getSelectedItem().equals("TRIANGLE")){
			degenerationVisualizable.setMarkType((byte)7);
		}
		if(degenerationTypeComboBox.getSelectedItem().equals("DIAMOND")){
			degenerationVisualizable.setMarkType((byte)8);
		}
		if(degenerationTypeComboBox.getSelectedItem().equals("POINT")){
			degenerationVisualizable.setMarkType((byte)9);
		}
		if(degenerationTypeComboBox.getSelectedItem().equals("NONE")){
			degenerationVisualizable.setMarkType((byte)10);
		}
		
		degenerationVisualizable.setMarkSize(Integer.parseInt((String)sizeDegenerationComboBox.getSelectedItem()));
		
		degenerationVisualizable.setColor(colorDegenerationButton.getBackground());
	}
}
