package PROVISORIO;

import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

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
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.LearnViewState;

public class PointPanelSettings extends JPanel{
	
	private static final long serialVersionUID = 1L;
	
	private VertexVisualizable vertexVisualizable;
	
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

	private JPanel pointPanel = new JPanel();
	private JLabel markTypeLabel = new JLabel();
	private JComboBox markTypeComboBox = new JComboBox();
	private JLabel sizeMarkLabel = new JLabel();
	private JComboBox sizeMarkComboBox = new JComboBox();
	private JButton colorPointButton = new JButton();
	private JLabel colorPointLabel = new JLabel();

	public PointPanelSettings(InternalInterface parent){
		this.vertexVisualizable = ((LearnViewState)parent.getView().getViewState()).getPointVisualizable();
		
		mountLabelPanel();
		mountNodePanel();
		GroupLayout layout = new GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(labelPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 340, Short.MAX_VALUE)
            .addComponent(pointPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(labelPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pointPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
	}

	private void mountLabelPanel(){
		labelPanel.setBorder(BorderFactory.createTitledBorder("Label"));
		
		fontLabel.setText("Font");
		fontComboBox.setModel(new DefaultComboBoxModel(new String[] { "Arial", "Monospaced", "SansSerif", "Time" }));
		fontComboBox.setSelectedItem(vertexVisualizable.getLabelFontType());
		
		sizeLabel.setText("Size");
		sizeComboBox.setEditable(true);
		sizeComboBox.setModel(new DefaultComboBoxModel(new String[] { "2", "4", "6", "8", "10", "12", "14", "16", "18", "20", "22", "24" }));
		sizeComboBox.setSelectedItem(vertexVisualizable.getLabelSize()+"");
		
		plainRadioButton.setText("Plain");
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
		
		boldRadioButton.setText("Bold");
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
		
		italicRadioButton.setText("Italic");
		italicRadioButton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		italicRadioButton.setMargin(new Insets(0, 0, 0, 0));

		labelOnCheckBox.setText("Label On");
		labelOnCheckBox.setSelected(vertexVisualizable.isLabelOn());
		labelOnCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		labelOnCheckBox.setMargin(new Insets(0, 0, 0, 0));

		if(vertexVisualizable.getLabelStyle() == 0){
			plainRadioButton.setSelected(true);
			boldRadioButton.setSelected(false);
			italicRadioButton.setSelected(false);
		}
		if(vertexVisualizable.getLabelStyle() == 1){
			plainRadioButton.setSelected(false);
			boldRadioButton.setSelected(true);
			italicRadioButton.setSelected(false);
		}
		if(vertexVisualizable.getLabelStyle() == 2){
			plainRadioButton.setSelected(true);
			boldRadioButton.setSelected(false);
			italicRadioButton.setSelected(true);
		}
		if(vertexVisualizable.getLabelStyle() == 3){
			plainRadioButton.setSelected(false);
			boldRadioButton.setSelected(true);
			italicRadioButton.setSelected(true);
		}
		
		colorLabel.setText("Color");
		colorButton.setText(" ");
		colorButton.setBackground(vertexVisualizable.getLabelColor());
		colorButton.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e){
				colorButton.setBackground(JColorChooser.showDialog(null, "Choose Label Color", colorButton.getBackground()));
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
	
	private void mountNodePanel(){
		pointPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Nodes"));
		
        markTypeLabel.setText("Mark Type");
        markTypeComboBox.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "VLINE", "HLINE", "PLUS", "TIMES", "STAR", "CIRC", "SQUARE", "TRIANGLE", "DIAMOND", "POINT", "NONE" }));
        switch (vertexVisualizable.getMarkType()) {
		case 0:
			markTypeComboBox.setSelectedItem("VLINE");
			break;
		case 1:
			markTypeComboBox.setSelectedItem("HLINE");
			break;
		case 2:
			markTypeComboBox.setSelectedItem("PLUS");
			break;
		case 3:
			markTypeComboBox.setSelectedItem("TIMES");
			break;
		case 4:
			markTypeComboBox.setSelectedItem("STAR");
			break;
		case 5:
			markTypeComboBox.setSelectedItem("CIRC");
			break;
		case 6:
			markTypeComboBox.setSelectedItem("SQUARE");
			break;
		case 7:
			markTypeComboBox.setSelectedItem("TRIANGLE");
			break;
		case 8:
			markTypeComboBox.setSelectedItem("DIAMOND");
			break;
		case 9:
			markTypeComboBox.setSelectedItem("POINT");
			break;
		case 10:
			markTypeComboBox.setSelectedItem("NONE");
			break;
		default:
			break;
		}
        
        sizeMarkLabel.setText("Size");
        sizeMarkComboBox.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "2", "4", "6", "8", "10", "12", "14", "16", "18", "20", "22", "24" }));
        sizeMarkComboBox.setEditable(true);
        sizeMarkComboBox.setSelectedItem(vertexVisualizable.getMarkSize()+"");
        
        colorPointLabel.setText("Color");
        colorPointButton.setText(" ");
        colorPointButton.setBackground(vertexVisualizable.getColor());
        colorPointButton.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e){
				colorPointButton.setBackground(JColorChooser.showDialog(null, "Choose Label Color", colorPointButton.getBackground()));
			}
		});
        
        javax.swing.GroupLayout pointPanelLayout = new javax.swing.GroupLayout(pointPanel);
        pointPanel.setLayout(pointPanelLayout);
        pointPanelLayout.setHorizontalGroup(
            pointPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pointPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(markTypeLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(markTypeComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addGroup(pointPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(colorPointLabel)
                    .addComponent(sizeMarkLabel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pointPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(colorPointButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sizeMarkComboBox, 0, 78, Short.MAX_VALUE))
                .addContainerGap(34, Short.MAX_VALUE))
        );
        pointPanelLayout.setVerticalGroup(
            pointPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pointPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pointPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(markTypeLabel)
                    .addComponent(sizeMarkLabel)
                    .addComponent(markTypeComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(sizeMarkComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(pointPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(colorPointLabel)
                    .addComponent(colorPointButton))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
	}
	
	public void approvedPerform(){
		vertexVisualizable.setLabelFontType((String) fontComboBox.getSelectedItem());
		
		vertexVisualizable.setLabelSize(Integer.parseInt((String)sizeComboBox.getSelectedItem()));
		
		if(plainRadioButton.isSelected()){
			vertexVisualizable.setLabelStyle((byte)(Font.PLAIN));
		}
		if(boldRadioButton.isSelected()){
			vertexVisualizable.setLabelStyle((byte)(Font.BOLD));
		}
		if(italicRadioButton.isSelected()){
			vertexVisualizable.setLabelStyle((byte)(Font.ITALIC));
		}
		if(boldRadioButton.isSelected() && italicRadioButton.isSelected()){
			vertexVisualizable.setLabelStyle((byte)(Font.BOLD + Font.ITALIC));
		}
		
		if(labelOnCheckBox.isSelected()){
			vertexVisualizable.setLabelOn(true);
		} else {
			vertexVisualizable.setLabelOn(false);
		}
		
		vertexVisualizable.setLabelColor(colorButton.getBackground());

		if(markTypeComboBox.getSelectedItem().equals("VLINE")){
			vertexVisualizable.setMarkType((byte)0);
		}
		if(markTypeComboBox.getSelectedItem().equals("HLINE")){
			vertexVisualizable.setMarkType((byte)1);
		}
		if(markTypeComboBox.getSelectedItem().equals("PLUS")){
			vertexVisualizable.setMarkType((byte)2);
		}
		if(markTypeComboBox.getSelectedItem().equals("TIMES")){
			vertexVisualizable.setMarkType((byte)3);
		}
		if(markTypeComboBox.getSelectedItem().equals("STAR")){
			vertexVisualizable.setMarkType((byte)4);
		}
		if(markTypeComboBox.getSelectedItem().equals("CIRC")){
			vertexVisualizable.setMarkType((byte)5);
		}
		if(markTypeComboBox.getSelectedItem().equals("SQUARE")){
			vertexVisualizable.setMarkType((byte)6);
		}
		if(markTypeComboBox.getSelectedItem().equals("TRIANGLE")){
			vertexVisualizable.setMarkType((byte)7);
		}
		if(markTypeComboBox.getSelectedItem().equals("DIAMOND")){
			vertexVisualizable.setMarkType((byte)8);
		}
		if(markTypeComboBox.getSelectedItem().equals("POINT")){
			vertexVisualizable.setMarkType((byte)9);
		}
		if(markTypeComboBox.getSelectedItem().equals("NONE")){
			vertexVisualizable.setMarkType((byte)10);
		}
		
		vertexVisualizable.setMarkSize(Integer.parseInt((String)sizeMarkComboBox.getSelectedItem()));
		
		vertexVisualizable.setColor(colorPointButton.getBackground());
	}

}
