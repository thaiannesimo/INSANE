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
package br.ufmg.dees.insane.xyplot.view.dialog;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSeparator;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.xyplot.view.InternalInterfaceXYPlot;
import br.ufmg.dees.insane.xyplot.view.XYPlotViewState;

/**
 * 
 * @author Samuel Silva Penna
 */
public class AxisSettingsDialog extends javax.swing.JFrame {

	private static final long serialVersionUID = 1L;

	private InternalInterfaceXYPlot intFrame;
	private XYPlotViewState viewState;
	
	// Variables declaration - do not modify
	private JButton xTitleChooseColorButton;
	private JButton yTitleChooseButton;
	private JCheckBox xTitleOnCheckBox;
	private JCheckBox xTitleOffCheckBox;
	private JCheckBox yTitleOnCheckBox;
	private JCheckBox yTitleOffCheckBox;
	private JCheckBox xMainMarksOnOffCheckBox5;
	private JCheckBox xSecondaryMarksCheckBox;
	private JCheckBox ySecondaryMarksOnOffCheckBox;
	private JCheckBox yMainMarksOnOffCheckBox;
	private JComboBox xTitleFontComboBox;
	private JComboBox xTitleFontSizeComboBox;
	private JComboBox yTitleFontComboBox;
	private JComboBox yTitleSizeComboBox;
	private JLabel jLabel1;
	private JLabel jLabel10;
	private JLabel jLabel11;
	private JLabel jLabel12;
	private JLabel jLabel13;
	private JLabel jLabel14;
	private JLabel jLabel15;
	private JLabel jLabel17;
	private JLabel jLabel18;
	private JLabel jLabel19;
	private JLabel jLabel2;
	private JLabel jLabel20;
	private JLabel jLabel21;
	private JLabel jLabel23;
	private JLabel jLabel24;
	private JLabel jLabel3;
	private JLabel jLabel4;
	private JLabel jLabel5;
	private JLabel jLabel6;
	private JLabel jLabel9;
	private JPanel yPanel;
	private JPanel mainPanel;
	private JPanel xPanel;
	private JPanel xTitleSettingsPanel;
	private JPanel yTitleSettingsPanel;
	private JPanel xAxisLimitsPanel;
	private JPanel xMarksPanel;
	private JPanel yAxisLimitsPanel;
	private JPanel yMarksPanel;
	private JRadioButton xPlainRadioButton;
	private JRadioButton xInnerSecondaryMarksRadioButton;
	private JRadioButton xExternalSecondaryMarksRadioButton;
	private JRadioButton xCrossSecondaryMarksRadioButton;
	private JRadioButton yInnerMainMarksRadioButton;
	private JRadioButton yExternalMainMarksRadioButton;
	private JRadioButton yCrossMainMarksRadioButton;
	private JRadioButton yInnerSecondaryMarksRadioButton;
	private JRadioButton yExternalSecondaryMarksRadioButton;
	private JRadioButton yCrossSecondaryMarksRadioButton;
	private JRadioButton xItalicRadioButton;
	private JRadioButton xBoldRadioButton;
	private JRadioButton yPlainRadioButton;
	private JRadioButton yItalicRadioButton;
	private JRadioButton yBoldRadioButton;
	private JRadioButton xInnerMainMarksRadioButton;
	private JRadioButton xExternalMainMarksRadioButton;
	private JRadioButton xCrossMainMarksRadioButton;
	private JSeparator jSeparator1;
	private JSeparator jSeparator2;
	private JTabbedPane axisTabbedPane;
	private JTextField xTitleTextField;
	private JTextField xWidthTextField;
	private JTextField yInitialTextField;
	private JTextField yFinalTextField;
	private JTextField yCrossAxisTextField;
	private JTextField yWidthTextField;
	private JTextField yMainMarksTextField;
	private JTextField ySecondaryMarksTextField;
	private JTextField xTitleColorField;
	private JTextField yTitleColorField;
	private JTextField titleTextField;
	private JTextField xInitialTextField;
	private JTextField xFinalTextField;
	private JTextField xCrossTextField;
	private JTextField xMainMarksTextField;
	private JTextField xSecondaryMarksTextField;

	// End of variables declaration

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 * @param state the current state.
	 */
	public AxisSettingsDialog(InternalInterfaceXYPlot parent, ViewState state) {
		this.intFrame = parent;
		viewState = (XYPlotViewState) state;
		initComponents();
	}
	
	/** Creates new form AxisSettingsDialog. */
	public AxisSettingsDialog() {
		initComponents();
	}

	/**
	 * This method is called from within the constructor to initialize the form.
	 * WARNING: Do NOT modify this code. The content of this method is always
	 * regenerated by the Form Editor.
	 */
	// <editor-fold defaultstate="collapsed" desc="Generated Code">
	/**
	 * 
	 */
	private void initComponents() {
		Dimension dim = new Dimension(450, 575);
		this.setSize(dim);
		this.setMaximumSize(dim);
		this.setMinimumSize(dim);
		this.setPreferredSize(dim);
		this.setAlwaysOnTop(true);
		this.setResizable(false);
		this.setTitle("Edges Settings Dialogs");
		//this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		
		mainPanel = new JPanel();
		axisTabbedPane = new JTabbedPane();

		// X axis Panel:
		jLabel1 = new JLabel();
		jLabel2 = new JLabel();
		jLabel3 = new JLabel();
		jLabel9 = new JLabel();
		jLabel17 = new JLabel();
		jLabel10 = new JLabel();
		jLabel11 = new JLabel();
		jLabel14 = new JLabel();
		jLabel12 = new JLabel();
		jLabel13 = new JLabel();
		
		
		xPanel = new JPanel();
		xTitleSettingsPanel = new JPanel();
		xTitleFontComboBox = new JComboBox();
		xTitleFontSizeComboBox = new JComboBox();
		xPlainRadioButton = new JRadioButton();
		xItalicRadioButton = new JRadioButton();
		xBoldRadioButton = new JRadioButton();
		xTitleOnCheckBox = new JCheckBox();
		xTitleOffCheckBox = new JCheckBox();
		xTitleChooseColorButton = new JButton();
		xTitleColorField = new JTextField();
		xTitleTextField = new JTextField();
		xAxisLimitsPanel = new JPanel();
		xInitialTextField = new JTextField();
		xFinalTextField = new JTextField();
		xCrossTextField = new JTextField();
		xWidthTextField = new JTextField();
		//jButton3 = new JButton();
		//jTextField11 = new JTextField();
		xMarksPanel = new JPanel();
		xMainMarksTextField = new JTextField();
		xSecondaryMarksTextField = new JTextField();
		xInnerMainMarksRadioButton = new JRadioButton();
		xExternalMainMarksRadioButton = new JRadioButton();
		xCrossMainMarksRadioButton = new JRadioButton();
		xMainMarksOnOffCheckBox5 = new JCheckBox();
		xSecondaryMarksCheckBox = new JCheckBox();
		xInnerSecondaryMarksRadioButton = new JRadioButton();
		xExternalSecondaryMarksRadioButton = new JRadioButton();
		xCrossSecondaryMarksRadioButton = new JRadioButton();
		jSeparator1 = new JSeparator();

		//Y axis Panel
		yPanel = new JPanel();
		yTitleSettingsPanel = new JPanel();
		jLabel4 = new JLabel();
		yTitleFontComboBox = new JComboBox();
		jLabel5 = new JLabel();
		yTitleSizeComboBox = new JComboBox();
		yPlainRadioButton = new JRadioButton();
		yItalicRadioButton = new JRadioButton();
		yBoldRadioButton = new JRadioButton();
		yTitleOnCheckBox = new JCheckBox();
		yTitleOffCheckBox = new JCheckBox();
		yTitleChooseButton = new JButton();
		yTitleColorField = new JTextField();
		jLabel6 = new JLabel();
		titleTextField = new JTextField();
		jLabel18 = new JLabel();
		yAxisLimitsPanel = new JPanel();
		jLabel15 = new JLabel();
		yInitialTextField = new JTextField();
		jLabel19 = new JLabel();
		yFinalTextField = new JTextField();
		jLabel20 = new JLabel();
		yCrossAxisTextField = new JTextField();
		jLabel21 = new JLabel();
		yWidthTextField = new JTextField();
		yMarksPanel = new JPanel();
		jLabel23 = new JLabel();
		yMainMarksTextField = new JTextField();
		jLabel24 = new JLabel();
		ySecondaryMarksTextField = new JTextField();
		yInnerMainMarksRadioButton = new JRadioButton();
		yExternalMainMarksRadioButton = new JRadioButton();
		yCrossMainMarksRadioButton = new JRadioButton();
		ySecondaryMarksOnOffCheckBox = new JCheckBox();
		yMainMarksOnOffCheckBox = new JCheckBox();
		yInnerSecondaryMarksRadioButton = new JRadioButton();
		yExternalSecondaryMarksRadioButton = new JRadioButton();
		yCrossSecondaryMarksRadioButton = new JRadioButton();
		jSeparator2 = new JSeparator();

		getContentPane().setLayout(new GridLayout());
		mainPanel.setLayout(new GridLayout());

		//-----------------------------------------------------------------------------------------------------------------
		//X Tabbed pane
		//-----------------------------------------------------------------------------------------------------------------
		xPanel.setLayout(null);

		//-----------------------------------------------------------------------------------------------------------------
		//Title settings panel
		//-----------------------------------------------------------------------------------------------------------------
		xTitleSettingsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Title font settings"));
		xTitleSettingsPanel.setLayout(null);

		jLabel3.setText("Title:");
		xTitleSettingsPanel.add(jLabel3);
		jLabel3.setBounds(10, 30, 50, 20);

		xTitleTextField.setText("jTextField1");
		xTitleSettingsPanel.add(xTitleTextField);
		xTitleTextField.setBounds(60, 30, 330, 20);

		jLabel1.setText("Font");
		xTitleSettingsPanel.add(jLabel1);
		jLabel1.setBounds(10, 60, 40, 20);

		xTitleFontComboBox.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Arial", "Monospaced", "SansSerif", "Time" }));
		xTitleFontComboBox.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jComboBox1ActionPerformed(evt);
			}
		});
		xTitleSettingsPanel.add(xTitleFontComboBox);
		xTitleFontComboBox.setBounds(50, 60, 120, 20);

		jLabel2.setText("Tamanho");
		xTitleSettingsPanel.add(jLabel2);
		jLabel2.setBounds(200, 60, 50, 20);

		xTitleFontSizeComboBox.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "2", "4", "6", "8", "10", "12", "16", "18" }));
		xTitleSettingsPanel.add(xTitleFontSizeComboBox);
		xTitleFontSizeComboBox.setFont(new Font("Arial", Font.PLAIN, 11));
		//titleFontSizeComboBox.setSelectedItem(this.state.getEdgeVisualizable().getLabelSize() + "");
		xTitleFontSizeComboBox.setEditable(true);
		xTitleFontSizeComboBox.setBounds(250, 60, 100, 20);

		xPlainRadioButton.setText("Normal");
		xTitleSettingsPanel.add(xPlainRadioButton);
		xPlainRadioButton.setBounds(10, 90, 60, 23);
		xPlainRadioButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (xPlainRadioButton.isSelected()) {
					xBoldRadioButton.setSelected(false);
				} else {
					xBoldRadioButton.setSelected(true);
				}
			}
		});

		xItalicRadioButton.setText("Italic");
		xTitleSettingsPanel.add(xItalicRadioButton);
		xItalicRadioButton.setBounds(80, 90, 50, 23);

		xBoldRadioButton.setText("Negrito");
		xTitleSettingsPanel.add(xBoldRadioButton);
		xBoldRadioButton.setBounds(140, 90, 61, 23);
		xBoldRadioButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (xBoldRadioButton.isSelected()) {
					xPlainRadioButton.setSelected(false);
				} else {
					xPlainRadioButton.setSelected(true);
				}
			}
		});

		//		if (this.state.getEdgeVisualizable().getLabelStyle() == 0) {
		//			plainRadioButton.setSelected(true);
		//			boldRadioButton.setSelected(false);
		//			italicRadioButton.setSelected(false);
		//		}
		//		if (this.state.getEdgeVisualizable().getLabelStyle() == 1) {
		//			plainRadioButton.setSelected(false);
		//			boldRadioButton.setSelected(true);
		//			italicRadioButton.setSelected(false);
		//		}
		//		if (this.state.getEdgeVisualizable().getLabelStyle() == 2) {
		//			plainRadioButton.setSelected(true);
		//			boldRadioButton.setSelected(false);
		//			italicRadioButton.setSelected(true);
		//		}
		//		if (this.state.getEdgeVisualizable().getLabelStyle() == 3) {
		//			plainRadioButton.setSelected(false);
		//			boldRadioButton.setSelected(true);
		//			italicRadioButton.setSelected(true);
		//		}

		xTitleOnCheckBox.setText("Title on");
		xTitleOnCheckBox.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (xTitleOnCheckBox.isSelected()) {
					xTitleOffCheckBox.setSelected(false);
				} else {
					xTitleOffCheckBox.setSelected(true);
				}
			}
		});
		xTitleSettingsPanel.add(xTitleOnCheckBox);
		xTitleOnCheckBox.setBounds(240, 90, 80, 23);

		xTitleOffCheckBox.setText("Title off");
		xTitleOffCheckBox.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (xTitleOffCheckBox.isSelected()) {
					xTitleOnCheckBox.setSelected(false);
				} else {
					xTitleOnCheckBox.setSelected(true);
				}
			}
		});
		xTitleSettingsPanel.add(xTitleOffCheckBox);
		xTitleOffCheckBox.setBounds(320, 90, 70, 23);

		jLabel17.setText("Title Color");
		xTitleSettingsPanel.add(jLabel17);
		jLabel17.setBounds(170, 120, 60, 20);

		xTitleChooseColorButton.setText("Choose");
		xTitleChooseColorButton.setPreferredSize(new java.awt.Dimension(70, 25));
		xTitleSettingsPanel.add(xTitleChooseColorButton);
		xTitleChooseColorButton.setBounds(230, 120, 80, 25);

		xTitleColorField.setText("");
		xTitleColorField.setEditable(false);
		xTitleColorField.setMinimumSize(new java.awt.Dimension(70, 25));
		xTitleColorField.setPreferredSize(new java.awt.Dimension(70, 25));
		xTitleSettingsPanel.add(xTitleColorField);
		xTitleColorField.setBounds(320, 120, 70, 20);

		xPanel.add(xTitleSettingsPanel);
		xTitleSettingsPanel.setBounds(0, 0, 400, 160);

		//--------------------------------------------------------------------------------------------------------------
		//Axis limits panel
		//--------------------------------------------------------------------------------------------------------------
		xAxisLimitsPanel.setBorder(BorderFactory.createTitledBorder("Axis limits"));
		xAxisLimitsPanel.setLayout(null);

		jLabel9.setText("Inicial: ");
		xAxisLimitsPanel.add(jLabel9);
		jLabel9.setBounds(10, 30, 50, 20);

		xInitialTextField.setText("");
		xAxisLimitsPanel.add(xInitialTextField);
		xInitialTextField.setBounds(70, 30, 140, 20);

		jLabel10.setText("Final:");
		xAxisLimitsPanel.add(jLabel10);
		jLabel10.setBounds(10, 60, 40, 20);

		xFinalTextField.setText("");
		xAxisLimitsPanel.add(xFinalTextField);
		xFinalTextField.setBounds(70, 60, 140, 20);

		jLabel11.setText("X-axis cross in Y:");
		xAxisLimitsPanel.add(jLabel11);
		jLabel11.setBounds(10, 100, 60, 20);

		xCrossTextField.setText("");
		xAxisLimitsPanel.add(xCrossTextField);
		xCrossTextField.setBounds(70, 100, 80, 20);

		jLabel14.setText("Espessura:");
		xAxisLimitsPanel.add(jLabel14);
		jLabel14.setBounds(240, 30, 90, 20);

		xWidthTextField.setText("");
		xAxisLimitsPanel.add(xWidthTextField);
		xWidthTextField.setBounds(240, 60, 150, 20);

		//		jButton3.setText("jButton3");
		//		axisLimitsPanel.add(jButton3);
		//		jButton3.setBounds(230, 100, 73, 23);
		//
		//		jTextField11.setText("jTextField11");
		//		axisLimitsPanel.add(jTextField11);
		//		jTextField11.setBounds(310, 100, 80, 20);
		//
		//		jLabel16.setText("AxisColor");
		//		axisLimitsPanel.add(jLabel16);
		//		jLabel16.setBounds(170, 100, 60, 20);

		xPanel.add(xAxisLimitsPanel);
		xAxisLimitsPanel.setBounds(0, 160, 400, 130);

		//--------------------------------------------------------------------------------------------------------------
		//Marks panel
		//--------------------------------------------------------------------------------------------------------------
		xMarksPanel.setBorder(BorderFactory.createTitledBorder("Marks"));
		xMarksPanel.setLayout(null);

		jLabel12.setText("Marcas principais:");
		xMarksPanel.add(jLabel12);
		jLabel12.setBounds(10, 30, 100, 20);

		xMainMarksTextField.setText("");
		xMarksPanel.add(xMainMarksTextField);
		xMainMarksTextField.setBounds(120, 30, 140, 20);

		jLabel13.setText("Marcas secundarias:");
		xMarksPanel.add(jLabel13);
		jLabel13.setBounds(10, 100, 100, 20);

		xSecondaryMarksTextField.setText("");
		xMarksPanel.add(xSecondaryMarksTextField);
		xSecondaryMarksTextField.setBounds(120, 100, 140, 20);

		xInnerMainMarksRadioButton.setText("Interna");
		xInnerMainMarksRadioButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jRadioButton8ActionPerformed(evt);
			}
		});
		xMarksPanel.add(xInnerMainMarksRadioButton);
		xInnerMainMarksRadioButton.setBounds(10, 60, 70, 23);

		xExternalMainMarksRadioButton.setText("Externa");
		xExternalMainMarksRadioButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jRadioButton8ActionPerformed(evt);
			}
		});
		xMarksPanel.add(xExternalMainMarksRadioButton);
		xExternalMainMarksRadioButton.setBounds(80, 60, 63, 23);

		xCrossMainMarksRadioButton.setText("Cruzada");
		xCrossMainMarksRadioButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jRadioButton8ActionPerformed(evt);
			}
		});
		xMarksPanel.add(xCrossMainMarksRadioButton);
		xCrossMainMarksRadioButton.setBounds(150, 60, 70, 23);

		xMainMarksOnOffCheckBox5.setText("Ligada / Desligada ");
		xMainMarksOnOffCheckBox5.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jCheckBox5ActionPerformed(evt);
			}
		});
		xMarksPanel.add(xMainMarksOnOffCheckBox5);
		xMainMarksOnOffCheckBox5.setBounds(240, 130, 150, 23);

		xMarksPanel.add(jSeparator1);
		jSeparator1.setBounds(10, 90, 380, 10);

		xSecondaryMarksCheckBox.setText("Ligada / Desligada ");
		xSecondaryMarksCheckBox.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jCheckBox6ActionPerformed(evt);
			}
		});
		xMarksPanel.add(xSecondaryMarksCheckBox);
		xSecondaryMarksCheckBox.setBounds(240, 60, 150, 23);

		xInnerSecondaryMarksRadioButton.setText("Interna");
		xInnerSecondaryMarksRadioButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jRadioButton11ActionPerformed(evt);
			}
		});
		xMarksPanel.add(xInnerSecondaryMarksRadioButton);
		xInnerSecondaryMarksRadioButton.setBounds(10, 130, 70, 23);

		xExternalSecondaryMarksRadioButton.setText("Externa");
		xExternalSecondaryMarksRadioButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jRadioButton11ActionPerformed(evt);
			}
		});
		xMarksPanel.add(xExternalSecondaryMarksRadioButton);
		xExternalSecondaryMarksRadioButton.setBounds(80, 130, 63, 23);

		xCrossSecondaryMarksRadioButton.setText("Cruzada");
		xCrossSecondaryMarksRadioButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jRadioButton11ActionPerformed(evt);
			}
		});
		xMarksPanel.add(xCrossSecondaryMarksRadioButton);
		xCrossSecondaryMarksRadioButton.setBounds(150, 130, 70, 23);

		xPanel.add(xMarksPanel);
		xMarksPanel.setBounds(0, 290, 400, 160);

		axisTabbedPane.addTab("Axis - X", xPanel);

		mainPanel.add(axisTabbedPane);

		//--------------------------------------------------------------------------------------------------------------
		//Y Tabbed pane
		//--------------------------------------------------------------------------------------------------------------
		yPanel.setLayout(null);

		//-----------------------------------------------------------------------------------------------------------------
		//Title settings panel
		//-----------------------------------------------------------------------------------------------------------------
		yTitleSettingsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Title font settings"));
		yTitleSettingsPanel.setLayout(null);

		jLabel6.setText("Title:");
		yTitleSettingsPanel.add(jLabel6);
		jLabel6.setBounds(10, 30, 50, 20);

		titleTextField.setText("");
		yTitleSettingsPanel.add(titleTextField);
		titleTextField.setBounds(60, 30, 330, 20);

		jLabel4.setText("Font");
		yTitleSettingsPanel.add(jLabel4);
		jLabel4.setBounds(10, 60, 40, 20);

		yTitleFontComboBox.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Arial", "Monospaced", "SansSerif", "Time" }));
		yTitleFontComboBox.setEditable(false);
		yTitleSettingsPanel.add(yTitleFontComboBox);
		yTitleFontComboBox.setBounds(50, 60, 120, 20);

		jLabel5.setText("Tamanho");
		yTitleSettingsPanel.add(jLabel5);
		jLabel5.setBounds(200, 60, 50, 20);

		yTitleSizeComboBox.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "2", "4", "6", "8", "10", "12", "16", "18" }));
		yTitleSizeComboBox.setEditable(true);
		yTitleSettingsPanel.add(yTitleSizeComboBox);
		yTitleSizeComboBox.setBounds(250, 60, 100, 20);

		yPlainRadioButton.setText("Normal");
		yPlainRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		yPlainRadioButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (yPlainRadioButton.isSelected()) {
					yBoldRadioButton.setSelected(false);
				} else {
					yBoldRadioButton.setSelected(true);
				}
			}
		});
		yTitleSettingsPanel.add(yPlainRadioButton);
		yPlainRadioButton.setBounds(10, 90, 60, 23);

		yItalicRadioButton.setText("Italic");
		yItalicRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		yItalicRadioButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jRadioButton5ActionPerformed(evt);
			}
		});
		yTitleSettingsPanel.add(yItalicRadioButton);
		yItalicRadioButton.setBounds(80, 90, 50, 23);

		yBoldRadioButton.setText("Negrito");
		yBoldRadioButton.setFont(new Font("Arial", Font.PLAIN, 11));
		yBoldRadioButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (yBoldRadioButton.isSelected()) {
					yPlainRadioButton.setSelected(false);
				} else {
					yPlainRadioButton.setSelected(true);
				}
			}
		});
		yTitleSettingsPanel.add(yBoldRadioButton);
		yBoldRadioButton.setBounds(140, 90, 61, 23);

		//		if (this.state.getEdgeVisualizable().getLabelStyle() == 0) {
		//			plainRadioButton.setSelected(true);
		//			boldRadioButton.setSelected(false);
		//			italicRadioButton.setSelected(false);
		//		}
		//		if (this.state.getEdgeVisualizable().getLabelStyle() == 1) {
		//			plainRadioButton.setSelected(false);
		//			boldRadioButton.setSelected(true);
		//			italicRadioButton.setSelected(false);
		//		}
		//		if (this.state.getEdgeVisualizable().getLabelStyle() == 2) {
		//			plainRadioButton.setSelected(true);
		//			boldRadioButton.setSelected(false);
		//			italicRadioButton.setSelected(true);
		//		}
		//		if (this.state.getEdgeVisualizable().getLabelStyle() == 3) {
		//			plainRadioButton.setSelected(false);
		//			boldRadioButton.setSelected(true);
		//			italicRadioButton.setSelected(true);
		//		}

		yTitleOnCheckBox.setText("Title on");
		yTitleOnCheckBox.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (yTitleOnCheckBox.isSelected()) {
					yTitleOffCheckBox.setSelected(false);
				} else {
					yTitleOffCheckBox.setSelected(true);
				}
			}
		});
		yTitleSettingsPanel.add(yTitleOnCheckBox);
		yTitleOnCheckBox.setBounds(240, 90, 80, 23);

		yTitleOffCheckBox.setText("Title off");
		yTitleOffCheckBox.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent e) {
				if (yTitleOffCheckBox.isSelected()) {
					yTitleOnCheckBox.setSelected(false);
				} else {
					yTitleOnCheckBox.setSelected(true);
				}
			}
		});
		yTitleSettingsPanel.add(yTitleOffCheckBox);
		yTitleOffCheckBox.setBounds(320, 90, 70, 23);

		yTitleChooseButton.setText("Choose");
		yTitleChooseButton.setPreferredSize(new java.awt.Dimension(70, 25));
		yTitleSettingsPanel.add(yTitleChooseButton);
		yTitleChooseButton.setBounds(230, 120, 80, 25);

		yTitleColorField.setText("");
		yTitleColorField.setEditable(false);
		yTitleColorField.setMinimumSize(new java.awt.Dimension(70, 25));
		yTitleColorField.setPreferredSize(new java.awt.Dimension(70, 25));
		yTitleSettingsPanel.add(yTitleColorField);
		yTitleColorField.setBounds(320, 120, 70, 20);

		jLabel18.setText("Title Color");
		yTitleSettingsPanel.add(jLabel18);
		jLabel18.setBounds(170, 120, 60, 20);

		yPanel.add(yTitleSettingsPanel);
		yTitleSettingsPanel.setBounds(0, 0, 400, 160);

		//-----------------------------------------------------------------------------------------------------------------
		//Y Axis limits panel
		//-----------------------------------------------------------------------------------------------------------------
		
		yAxisLimitsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Axis limits"));
		yAxisLimitsPanel.setLayout(null);

		jLabel15.setText("Inicial: ");
		yAxisLimitsPanel.add(jLabel15);
		jLabel15.setBounds(10, 30, 50, 20);

		yInitialTextField.setText("");
		yAxisLimitsPanel.add(yInitialTextField);
		yInitialTextField.setBounds(70, 30, 140, 20);

		jLabel19.setText("Final:");
		yAxisLimitsPanel.add(jLabel19);
		jLabel19.setBounds(10, 60, 40, 20);

		yFinalTextField.setText("");
		yAxisLimitsPanel.add(yFinalTextField);
		yFinalTextField.setBounds(70, 60, 140, 20);

		jLabel20.setText("Y-axis cross in X:");
		yAxisLimitsPanel.add(jLabel20);
		jLabel20.setBounds(10, 100, 60, 20);

		yCrossAxisTextField.setText("");
		yAxisLimitsPanel.add(yCrossAxisTextField);
		yCrossAxisTextField.setBounds(70, 100, 80, 20);

		jLabel21.setText("Espessura:");
		yAxisLimitsPanel.add(jLabel21);
		jLabel21.setBounds(240, 30, 90, 20);

		yWidthTextField.setText("");
		yAxisLimitsPanel.add(yWidthTextField);
		yWidthTextField.setBounds(240, 60, 150, 20);

//		jButton4.setText("jButton3");
//		yAxisLimitsPanel.add(jButton4);
//		jButton4.setBounds(230, 100, 73, 23);
//
//		jTextField16.setText("jTextField11");
//		yAxisLimitsPanel.add(jTextField16);
//		jTextField16.setBounds(310, 100, 80, 20);
//
//		jLabel22.setText("Title Color");
//		yAxisLimitsPanel.add(jLabel22);
//		jLabel22.setBounds(170, 100, 60, 20);

		yPanel.add(yAxisLimitsPanel);
		yAxisLimitsPanel.setBounds(0, 160, 400, 130);
		
		
		//-----------------------------------------------------------------------------------------------------------------
		//Y Axis limits panel
		//-----------------------------------------------------------------------------------------------------------------
		yMarksPanel.setBorder(BorderFactory.createTitledBorder("Marks"));
		yMarksPanel.setLayout(null);

		jLabel23.setText("Marcas principais:");
		yMarksPanel.add(jLabel23);
		jLabel23.setBounds(10, 30, 100, 20);

		yMainMarksTextField.setText("");
		yMarksPanel.add(yMainMarksTextField);
		yMainMarksTextField.setBounds(120, 30, 140, 20);

		jLabel24.setText("Marcas secundarias:");
		yMarksPanel.add(jLabel24);
		jLabel24.setBounds(10, 100, 100, 20);

		ySecondaryMarksTextField.setText("");
		yMarksPanel.add(ySecondaryMarksTextField);
		ySecondaryMarksTextField.setBounds(120, 100, 140, 20);

		yInnerMainMarksRadioButton.setText("Interna");
		yInnerMainMarksRadioButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jRadioButton14ActionPerformed(evt);
			}
		});
		yMarksPanel.add(yInnerMainMarksRadioButton);
		yInnerMainMarksRadioButton.setBounds(10, 60, 70, 23);

		yExternalMainMarksRadioButton.setText("Externa");
		yExternalMainMarksRadioButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jRadioButton14ActionPerformed(evt);
			}
		});
		yMarksPanel.add(yExternalMainMarksRadioButton);
		yExternalMainMarksRadioButton.setBounds(80, 60, 63, 23);

		yCrossMainMarksRadioButton.setText("Cruzada");
		yCrossMainMarksRadioButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jRadioButton14ActionPerformed(evt);
			}
		});
		yMarksPanel.add(yCrossMainMarksRadioButton);
		yCrossMainMarksRadioButton.setBounds(150, 60, 70, 23);

		yMainMarksOnOffCheckBox.setText("Ligada / Desligada ");
		yMainMarksOnOffCheckBox.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jCheckBox8ActionPerformed(evt);
			}
		});
		yMarksPanel.add(yMainMarksOnOffCheckBox);
		yMainMarksOnOffCheckBox.setBounds(240, 60, 150, 23);

		yMarksPanel.add(jSeparator2);
		jSeparator2.setBounds(10, 90, 380, 10);
		
		yInnerSecondaryMarksRadioButton.setText("Interna");
		yInnerSecondaryMarksRadioButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jRadioButton17ActionPerformed(evt);
			}
		});
		yMarksPanel.add(yInnerSecondaryMarksRadioButton);
		yInnerSecondaryMarksRadioButton.setBounds(10, 130, 70, 23);

		yExternalSecondaryMarksRadioButton.setText("Externa");
		yExternalSecondaryMarksRadioButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jRadioButton17ActionPerformed(evt);
			}
		});
		yMarksPanel.add(yExternalSecondaryMarksRadioButton);
		yExternalSecondaryMarksRadioButton.setBounds(80, 130, 63, 23);

		yCrossSecondaryMarksRadioButton.setText("Cruzada");
		yCrossSecondaryMarksRadioButton.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jRadioButton17ActionPerformed(evt);
			}
		});
		yMarksPanel.add(yCrossSecondaryMarksRadioButton);
		yCrossSecondaryMarksRadioButton.setBounds(150, 130, 70, 23);
		
		ySecondaryMarksOnOffCheckBox.setText("Ligada / Desligada ");
		ySecondaryMarksOnOffCheckBox.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent evt) {
				//jCheckBox7ActionPerformed(evt);
			}
		});
		yMarksPanel.add(ySecondaryMarksOnOffCheckBox);
		ySecondaryMarksOnOffCheckBox.setBounds(240, 130, 150, 23);
		
		yPanel.add(yMarksPanel);
		yMarksPanel.setBounds(0, 290, 400, 160);
		
		axisTabbedPane.addTab("Axis - Y", yPanel);
		
		getContentPane().add(mainPanel);

		pack();
	} // </editor-fold>

	/**
	 * @param args the command line arguments
	 */
	public static void main(String[] args) {
		java.awt.EventQueue.invokeLater(new Runnable() {
			public void run() {
				new AxisSettingsDialog().setVisible(true);
			}
		});
	}

	/**The method return the getIntFrame.
	 * @return the intFrame
	 */
	public InternalInterfaceXYPlot getIntFrame() {
		return intFrame;
	}

	/**The method sets the InternalInterfaceXYPlot.
	 * @param intFrame the intFrame to set
	 */
	public void setIntFrame(InternalInterfaceXYPlot intFrame) {
		this.intFrame = intFrame;
	}

	/**The method return the getState.
	 * @return the state
	 */
	public XYPlotViewState getViewState() {
		return viewState;
	}

	/**The method sets the XYPlotViewState.
	 * @param state the state to set
	 */
	public void setViewState(XYPlotViewState state) {
		this.viewState = state;
	}


}
