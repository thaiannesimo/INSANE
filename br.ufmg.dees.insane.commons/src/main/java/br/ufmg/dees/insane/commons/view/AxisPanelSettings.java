package br.ufmg.dees.insane.commons.view;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;


public class AxisPanelSettings extends SettingsPanel{

	private static final long serialVersionUID = 1L;

	private InternalInterface parent;
	private ResourceBundle bundle;

	private JTextField XTextField = new JTextField();
	private JLabel XYZLabel = new JLabel();
	private JTextField YTextField = new JTextField();
	private JTextField ZTextField = new JTextField();
	private JPanel axisPanel = new JPanel();
	private JLabel p1Label = new JLabel();
	private JLabel p2Label = new JLabel();
	private JCheckBox positionCheckBox = new JCheckBox();
	private JPanel positionPanel = new JPanel();
	private JLabel sizeLabel = new JLabel();
	private JTextField sizeTextField = new JTextField();
	private JLabel v1Label = new JLabel();
	private JLabel v2Label = new JLabel();
	private JCheckBox visibleCheckBox = new JCheckBox();

	public AxisPanelSettings(InternalInterface parent){
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());
		this.setLabel(bundle.getString("uiAxisXYZSettings"));

		mountFeaturesPanel();
		mountPositionPanel();
		javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
		this.setLayout(layout);
		layout.setHorizontalGroup(
				layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
				.addComponent(axisPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
				.addComponent(positionPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
		);
		layout.setVerticalGroup(
				layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
				.addGroup(layout.createSequentialGroup()
						.addComponent(axisPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
						.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
						.addComponent(positionPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
		);
	}

	private void mountFeaturesPanel(){
		axisPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(bundle.getString("uiFeaturesAxisXYZSettings")));
		visibleCheckBox.setText(bundle.getString("uiVisibleAxisXYZSettings"));
		visibleCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
		visibleCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
		visibleCheckBox.setSelected(parent.getView().getController().getComposer("AXIS_COMPOSER").getVisualizable().isOn());

		sizeLabel.setText(bundle.getString("uiSizeAxisXYZSettings"));

		sizeTextField.setText("0.5");
		sizeTextField.setText(parent.getView().getViewState().getAxisMarkSize()+"");

		javax.swing.GroupLayout axisPanelLayout = new javax.swing.GroupLayout(axisPanel);
        axisPanel.setLayout(axisPanelLayout);
        axisPanelLayout.setHorizontalGroup(
            axisPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(axisPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(visibleCheckBox)
                .addGap(67, 67, 67)
                .addComponent(sizeLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(sizeTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(65, Short.MAX_VALUE))
        );
        axisPanelLayout.setVerticalGroup(
            axisPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(axisPanelLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(axisPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(visibleCheckBox)
                    .addComponent(sizeLabel)
                    .addComponent(sizeTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(23, Short.MAX_VALUE))
        );
	}

	private void mountPositionPanel(){
		positionPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(bundle.getString("uiPositionAxisXYZSettings")));
		positionCheckBox.setText(bundle.getString("uiAtModelAxisXYZSettings"));
		positionCheckBox.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
		positionCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
		positionCheckBox.setSelected(parent.getView().getViewState().getAxisAtBaricenter());
		positionCheckBox.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent event){
				XTextField.setEnabled(!positionCheckBox.isSelected());
				YTextField.setEnabled(!positionCheckBox.isSelected());
				ZTextField.setEnabled(!positionCheckBox.isSelected());
			}
		});
		XYZLabel.setText("(X,Y,Z) =");

		p1Label.setText("(");

		XTextField.setText("0.0");
		XTextField.setText(parent.getView().getViewState().getAxisXPosition()+"");
		XTextField.setEnabled(!positionCheckBox.isSelected());

		v1Label.setText(",");

		YTextField.setText("0.0");
		YTextField.setText(parent.getView().getViewState().getAxisYPosition()+"");
		YTextField.setEnabled(!positionCheckBox.isSelected());
		
		v2Label.setText(",");

		ZTextField.setText("0.0");
		ZTextField.setText(parent.getView().getViewState().getAxisZPosition()+"");
		ZTextField.setEnabled(!positionCheckBox.isSelected());
		
		p2Label.setText(")");

		javax.swing.GroupLayout positionPanelLayout = new javax.swing.GroupLayout(positionPanel);
        positionPanel.setLayout(positionPanelLayout);
        positionPanelLayout.setHorizontalGroup(
            positionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(positionPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(positionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(positionCheckBox)
                    .addGroup(positionPanelLayout.createSequentialGroup()
                        .addComponent(XYZLabel)
                        .addGap(7, 7, 7)
                        .addComponent(p1Label)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(XTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(v1Label)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(YTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(v2Label)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ZTextField, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(p2Label)
                .addGap(90, 90, 90))
        );
        positionPanelLayout.setVerticalGroup(
            positionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(positionPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(positionCheckBox)
                .addGap(30, 30, 30)
                .addGroup(positionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(XYZLabel)
                    .addComponent(p1Label)
                    .addComponent(XTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(v1Label)
                    .addComponent(v2Label)
                    .addComponent(YTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(ZTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(p2Label))
                .addContainerGap(40, Short.MAX_VALUE))
        );
	}

	public void approvedPerform(){
		parent.getView().getController().getComposer("AXIS_COMPOSER").getVisualizable().setIsOn(visibleCheckBox.isSelected());
		
		parent.getView().getViewState().setAxisMarkSize(Double.parseDouble((String)sizeTextField.getText()));
		
		parent.getView().getViewState().setAxisAtBaricenter(positionCheckBox.isSelected());
		
		parent.getView().getViewState().setAxisXPosition(Double.parseDouble((String)XTextField.getText()));
		
		parent.getView().getViewState().setAxisYPosition(Double.parseDouble((String)YTextField.getText()));
		
		parent.getView().getViewState().setAxisZPosition(Double.parseDouble((String)ZTextField.getText()));

		XTextField.setEnabled(!positionCheckBox.isSelected());
		YTextField.setEnabled(!positionCheckBox.isSelected());
		ZTextField.setEnabled(!positionCheckBox.isSelected());
	}

}
