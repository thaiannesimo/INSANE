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


public class GridPanelSettings extends SettingsPanel{

	private static final long serialVersionUID = 1L;

	private InternalInterface parent;
	private ResourceBundle bundle;
	
	private JPanel gridPanel = new JPanel();
	private JButton backgroundButton = new JButton();
	private JLabel backgroundLabel = new JLabel();
	private JLabel colorLabel = new JLabel();
	private JLabel dimensionLabel = new JLabel();
	private JButton gridButton = new JButton();
	private JLabel gridLabel = new JLabel();
	private JLabel heightDimensionLabel = new JLabel();
	private JTextField heightDimensionTextField = new JTextField();
	private JLabel heightLabel = new JLabel();
	private JTextField heightTextField = new JTextField();
	private JLabel limitsLabel = new JLabel();
	private JLabel widthDimensionLabel = new JLabel();
	private JTextField widthDimensionTextField = new JTextField();
	private JLabel widthLabel = new JLabel();
	private JTextField widthTextField = new JTextField();
	private JLabel xinitLabel = new JLabel();
	private JTextField xinitTextField = new JTextField();
	private JLabel yinitLabel = new JLabel();
	private JTextField yinitTextField = new JTextField();

	public GridPanelSettings(InternalInterface parent){
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());
		this.parent = parent;
		this.setLabel(bundle.getString("uiGridSettings"));
		
		mountGridPanel();
		GroupLayout layout = new GroupLayout(this);
		this.setLayout(layout);
		layout.setHorizontalGroup(
				layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
				.addComponent(gridPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 340, Short.MAX_VALUE)
		);
		layout.setVerticalGroup(
				layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
				.addGroup(layout.createSequentialGroup()
						.addComponent(gridPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
		);
	}

	private void mountGridPanel(){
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
		gridButton.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e){
				gridButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiBackGroundColorGridSettings"), gridButton.getBackground()));
			}
		});

		backgroundButton.setText(" ");
		backgroundButton.setBackground(parent.getView().getDrawingArea().getBackground());
		backgroundButton.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e){
				backgroundButton.setBackground(JColorChooser.showDialog(null, bundle.getString("uiGridColorGridSettings"), backgroundButton.getBackground()));
			}
		});

		xinitTextField.setText(parent.getView().getViewState().getLimitsInitial().x+"");

		yinitTextField.setText(parent.getView().getViewState().getLimitsInitial().y+"");

		heightTextField.setText(parent.getView().getViewState().getLimitsInitial().height+"");

		widthTextField.setText(parent.getView().getViewState().getLimitsInitial().width+"");

		heightDimensionTextField.setText(parent.getView().getViewState().getGridYInc()+"");

		widthDimensionTextField.setText(parent.getView().getViewState().getGridXInc()+"");

		javax.swing.GroupLayout gridPanelLayout = new javax.swing.GroupLayout(gridPanel);
		gridPanel.setLayout(gridPanelLayout);
		gridPanelLayout.setHorizontalGroup(
				gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
				.addGroup(gridPanelLayout.createSequentialGroup()
						.addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
								.addComponent(limitsLabel)
								.addComponent(dimensionLabel)
								.addComponent(colorLabel)
								.addGroup(gridPanelLayout.createSequentialGroup()
										.addContainerGap()
										.addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
												.addGroup(javax.swing.GroupLayout.Alignment.LEADING, gridPanelLayout.createSequentialGroup()
														.addComponent(xinitLabel)
														.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
														.addComponent(xinitTextField, javax.swing.GroupLayout.DEFAULT_SIZE, 62, Short.MAX_VALUE))
														.addGroup(javax.swing.GroupLayout.Alignment.LEADING, gridPanelLayout.createSequentialGroup()
																.addComponent(yinitLabel)
																.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
																.addComponent(yinitTextField, javax.swing.GroupLayout.DEFAULT_SIZE, 62, Short.MAX_VALUE))
																.addGroup(javax.swing.GroupLayout.Alignment.LEADING, gridPanelLayout.createSequentialGroup()
																		.addComponent(backgroundLabel)
																		.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
																		.addComponent(backgroundButton))
																		.addGroup(javax.swing.GroupLayout.Alignment.LEADING, gridPanelLayout.createSequentialGroup()
																				.addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
																						.addComponent(heightDimensionLabel)
																						.addComponent(widthDimensionLabel))
																						.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
																						.addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
																								.addComponent(heightDimensionTextField, javax.swing.GroupLayout.DEFAULT_SIZE, 59, Short.MAX_VALUE)
																								.addComponent(widthDimensionTextField, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 59, Short.MAX_VALUE))))
																								.addGap(51, 51, 51)
																								.addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
																										.addGroup(gridPanelLayout.createSequentialGroup()
																												.addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
																														.addComponent(widthLabel)
																														.addComponent(heightLabel))
																														.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
																														.addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
																																.addComponent(heightTextField, javax.swing.GroupLayout.DEFAULT_SIZE, 59, Short.MAX_VALUE)
																																.addComponent(widthTextField, javax.swing.GroupLayout.DEFAULT_SIZE, 59, Short.MAX_VALUE)))
																																.addGroup(gridPanelLayout.createSequentialGroup()
																																		.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
																																		.addComponent(gridLabel)
																																		.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
																																		.addComponent(gridButton)
																																		.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))))
																																		.addContainerGap())
		);
		gridPanelLayout.setVerticalGroup(
				gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
				.addGroup(gridPanelLayout.createSequentialGroup()
						.addComponent(limitsLabel)
						.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
						.addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
								.addComponent(xinitLabel)
								.addComponent(heightLabel)
								.addComponent(heightTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
								.addComponent(xinitTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
								.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
								.addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
										.addComponent(yinitLabel)
										.addComponent(widthLabel)
										.addComponent(yinitTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
										.addComponent(widthTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
										.addGap(20, 20, 20)
										.addComponent(dimensionLabel)
										.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
										.addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
												.addComponent(heightDimensionLabel)
												.addComponent(heightDimensionTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
												.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
												.addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
														.addComponent(widthDimensionLabel)
														.addComponent(widthDimensionTextField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
														.addGap(20, 20, 20)
														.addComponent(colorLabel)
														.addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
														.addGroup(gridPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
																.addComponent(backgroundLabel)
																.addComponent(backgroundButton)
																.addComponent(gridButton)
																.addComponent(gridLabel))
																.addContainerGap(28, Short.MAX_VALUE))
		);
	}

	public void approvedPerform(){
		parent.getView().getDrawingArea().setGridIncs(Double.parseDouble((String)widthDimensionTextField.getText()),
				Double.parseDouble((String)heightDimensionTextField.getText()));
		
		parent.getView().getViewState().setGridIncrements(Double.parseDouble((String)widthDimensionTextField.getText()),
				Double.parseDouble((String)heightDimensionTextField.getText()));
		
		Rectangle2D.Double limits = new Rectangle2D.Double(Double.parseDouble((String)xinitTextField.getText()),
				Double.parseDouble((String)yinitTextField.getText()),
				Double.parseDouble((String)heightTextField.getText()),
				Double.parseDouble((String)widthTextField.getText()));
		
		parent.getView().getViewState().setLimits(limits);
		parent.getView().getViewState().setLimitsInitial(limits);
		
		parent.getView().getDrawingArea().setBackground(backgroundButton.getBackground());
		parent.getView().getDrawingArea().setGridColor(gridButton.getBackground());
	}
}
