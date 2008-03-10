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

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.command.LastZoomCommand;
import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.SimpleDialog;
import br.ufmg.dees.insane.xyplot.view.InternalInterfaceXYPlot;
import br.ufmg.dees.insane.xyplot.view.XYPlotViewState;

/**
 * Sequence dialog.
 * @author Samuel Silva Penna, Flavio Fonseca
 * @since July 2005, last modified October 2007
 */
public class SequenceDialog extends SimpleDialog {

	private static final long serialVersionUID = 1L;
	private InternalInterfaceXYPlot parent;
	private JPanel seqColorTitlePane = new JPanel();
	private JPanel lineColorPane = new JPanel();
	private JPanel marksColorsPane = new JPanel();
	private JComboBox marksTypeCombo;
	private JComboBox marksSizeCombo;
	private JComboBox textMarksFontCombo;
	private JComboBox textMarksFontSizeCombo;
	private JComboBox titleFontCombo;
	private JComboBox titleStyleCombo;
	private JComboBox lineTypeCombo;
	private JComboBox jointStyleCombo;
	private JTextField seqTitleColorField = new JTextField();
	private JTextField lineColorField = new JTextField();
	private JTextField marksColorField = new JTextField();
	private JTextField sequenceTitleField = new JTextField();
	private DecimalField sequenceTitleSizeDecimalField;
	private DecimalField lineWidthDecimalField;
	private DecimalField markNumberDecimalField;
	private DecimalField markSizeDecimalField;
	private DecimalField markFontSizeDecimalField;
	private JButton chooseSeqTitleColor = new JButton("Choose");
	private JButton chooseLineColor = new JButton("Choose");
	private JButton chooseSequenceColor = new JButton("Choose");
	private JColorChooser colorChooser = new JColorChooser();
	private JCheckBox marksOnOff = new JCheckBox("");
	private JCheckBox textMarksOnOff = new JCheckBox("");
	private String[] textFontStr;
	private String[] lineTypeStr;
	private String[] jointStyleStr;
	private String[] textFontSizeChosen;
	private String[] marksTypeChosen;
	private String[] marksSizeChosen;
	private Color markColor;
	private Color titleColor;
	private Color lineColor;
	private boolean checkMarksOnOff;
	private boolean checkTextMarksOnOff;
	private String title;
	private String sequenceTitle;
	private int marksTypeIndex;
	private int textMarksIndex;
	private int sizeFontSequenceTitle;
	private int markSize;
	private int markNumber;
	private int markFontSize;
	private float lineWidth;
	private NumberFormat numberFormat;
	private XYPlotViewState state;

//	private DecimalField xInfLimitDecimalField;
//	private DecimalField yInfLimitDecimalField;
//	private DecimalField xSupLimitDecimalField;
//	private DecimalField ySupLimitDecimalField;

	/**
	 * Constructor method.
	 * @param title title
	 */
	public SequenceDialog(String title) {
		this.title = title;
	}

	/**
	 * Method to add an input table.
	 * @param label a table label.
	 * @return a JPanel
	 */
	public JPanel addSequenceTable(String label) {

		setUpFormat();

		//Sets up the main panel
		JPanel mainPane = new JPanel();
		mainPane.setMaximumSize(new Dimension(350, 500));
		mainPane.setMinimumSize(new Dimension(350, 500));
		mainPane.setPreferredSize(new Dimension(350, 500));
		mainPane.setLayout(new BoxLayout(mainPane, BoxLayout.Y_AXIS));

		//set the sequence title
		JPanel titlePane = new JPanel();
		titlePane.setLayout(new GridLayout(4, 2, 2, 2));
		titlePane.setMaximumSize(new Dimension(350, 150));
		titlePane.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Caption"), BorderFactory.createEmptyBorder(2, 2, 2, 2)));
		//title field 
		titlePane.add(new JLabel("Sequence Title:"));
		sequenceTitleField.setMaximumSize(new Dimension(75, 25));
		sequenceTitleField.setPreferredSize(new Dimension(75, 25));
		sequenceTitleField.setMinimumSize(new Dimension(75, 25));
		sequenceTitleField.setSize(new Dimension(75, 25));
		titlePane.add(sequenceTitleField);
		//set the title font
		textFontStr = new String[5];
		textFontStr[0] = "Arial";
		textFontStr[1] = "Monospaced";
		textFontStr[2] = "SansSerif";
		textFontStr[3] = "Time";
		textFontStr[4] = "-- None --";
		titleFontCombo = new JComboBox(textFontStr);
		titlePane.add(new JLabel("Text font:"));
		titleFontCombo.setMaximumSize(new Dimension(75, 25));
		titleFontCombo.setPreferredSize(new Dimension(75, 25));
		titleFontCombo.setMinimumSize(new Dimension(75, 25));
		titleFontCombo.setSize(new Dimension(75, 25));
		titlePane.add(titleFontCombo);
		// title font size
		titlePane.add(new JLabel("Font Size:"));
		sequenceTitleSizeDecimalField = new DecimalField(sizeFontSequenceTitle, 10, numberFormat);
		sequenceTitleSizeDecimalField.setMaximumSize(new Dimension(75, 25));
		sequenceTitleSizeDecimalField.setPreferredSize(new Dimension(75, 25));
		sequenceTitleSizeDecimalField.setMinimumSize(new Dimension(75, 25));
		sequenceTitleSizeDecimalField.setSize(new Dimension(75, 25));
		sequenceTitleSizeDecimalField.setEditable(true);
		titlePane.add(sequenceTitleSizeDecimalField);
		//title font Style
		String[] textStyle = new String[3];
		textStyle[0] = "Plain";
		textStyle[1] = "Bold";
		textStyle[2] = "Italic";
		titleStyleCombo = new JComboBox(textStyle);
		titlePane.add(new JLabel("Font Style:"));
		titleStyleCombo.setMaximumSize(new Dimension(75, 25));
		titleStyleCombo.setPreferredSize(new Dimension(75, 25));
		titleStyleCombo.setMinimumSize(new Dimension(75, 25));
		titleStyleCombo.setSize(new Dimension(75, 25));
		titlePane.add(titleStyleCombo);
		//Setting subpanel colors Title panel 
		seqColorTitlePane = new JPanel();
		seqColorTitlePane.setLayout(new BoxLayout(seqColorTitlePane, BoxLayout.Y_AXIS));
		seqColorTitlePane.setMaximumSize(new Dimension(350, 60));
		seqColorTitlePane.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(""), BorderFactory.createEmptyBorder(2, 2, 2, 2)));
		//Sets the colors title panel
		seqColorTitlePane.setLayout(new GridLayout(1, 3, 3, 3));
		seqColorTitlePane.add(new JLabel("Title Color:"));
		seqTitleColorField = new JTextField();
		seqTitleColorField.setEditable(false);
		seqTitleColorField.setBackground(titleColor);
		seqColorTitlePane.add(seqTitleColorField);
		chooseSeqTitleColor = new JButton("Choose");
		seqColorTitlePane.add(chooseSeqTitleColor);
		chooseSeqTitleColor.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				seqTitleColorActionPerformed(e);
			}
		});

		//set the sequence linePane
		JPanel linePane = new JPanel();
		linePane.setLayout(new GridLayout(3, 2, 2, 2));
		linePane.setMaximumSize(new Dimension(350, 85));
		linePane.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Sequence Line"), BorderFactory.createEmptyBorder(2, 2, 2, 2)));
		//set the line Type
		lineTypeStr = new String[7];
		lineTypeStr[0] = "Solid";
		lineTypeStr[1] = "Dashed";
		lineTypeStr[2] = "Dotted";
		lineTypeStr[3] = "Dashed Dot";
		lineTypeStr[4] = "Dashed Dot Dot";
		lineTypeStr[5] = "Dashed Dot Dot Dot";
		lineTypeStr[6] = "-- None --";
		lineTypeCombo = new JComboBox(lineTypeStr);
		linePane.add(new JLabel("Line Type:"));
		lineTypeCombo.setMaximumSize(new Dimension(75, 25));
		lineTypeCombo.setPreferredSize(new Dimension(75, 25));
		lineTypeCombo.setMinimumSize(new Dimension(75, 25));
		lineTypeCombo.setSize(new Dimension(75, 25));
		linePane.add(lineTypeCombo);
		//jointStyle
		String[] jointStyleStr = new String[3];
		jointStyleStr[0] = "Joint Bevel";
		jointStyleStr[1] = "Joint Miter";
		jointStyleStr[2] = "Joint Round";
		jointStyleCombo = new JComboBox(jointStyleStr);
		linePane.add(new JLabel("Joint Style:"));
		jointStyleCombo.setMaximumSize(new Dimension(75, 25));
		jointStyleCombo.setPreferredSize(new Dimension(75, 25));
		jointStyleCombo.setMinimumSize(new Dimension(75, 25));
		jointStyleCombo.setSize(new Dimension(75, 25));
		linePane.add(jointStyleCombo);
		// line width
		linePane.add(new JLabel("Line Width:"));
		lineWidthDecimalField = new DecimalField(lineWidth, 10, numberFormat);
		lineWidthDecimalField.setMaximumSize(new Dimension(75, 25));
		lineWidthDecimalField.setPreferredSize(new Dimension(75, 25));
		lineWidthDecimalField.setMinimumSize(new Dimension(75, 25));
		lineWidthDecimalField.setSize(new Dimension(75, 25));
		lineWidthDecimalField.setEditable(true);
		linePane.add(lineWidthDecimalField);
		//Setting subpanel colors line panel 
		lineColorPane = new JPanel();
		lineColorPane.setLayout(new BoxLayout(lineColorPane, BoxLayout.Y_AXIS));
		lineColorPane.setMaximumSize(new Dimension(350, 60));
		lineColorPane.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(""), BorderFactory.createEmptyBorder(2, 2, 2, 2)));
		lineColorPane.setLayout(new GridLayout(1, 3, 3, 3));
		lineColorPane.add(new JLabel("Line Color:"));
		lineColorField = new JTextField();
		lineColorField.setEditable(false);
		lineColorField.setBackground(lineColor);
		lineColorPane.add(lineColorField);
		chooseLineColor = new JButton("Choose");
		lineColorPane.add(chooseLineColor);
		chooseLineColor.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				lineColorActionPerformed(e);
			}
		});

		//Setting subpanel marks type 
		JPanel mksPane = new JPanel();
		mksPane.setLayout(new GridLayout(4, 2, 2, 2));
		mksPane.setMaximumSize(new Dimension(350, 130));
		mksPane.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Marks"), BorderFactory.createEmptyBorder(2, 2, 2, 2)));
		mksPane.add(new JLabel("Mark type:"));
		//set the sequences mark
		marksTypeChosen = new String[11];
		marksTypeChosen[0] = "Vertical Line";
		marksTypeChosen[1] = "Horizontel Line";
		marksTypeChosen[2] = "Plus";
		marksTypeChosen[3] = "Times";
		marksTypeChosen[4] = "Star";
		marksTypeChosen[5] = "Circle";
		marksTypeChosen[6] = "Square";
		marksTypeChosen[7] = "Triangle";
		marksTypeChosen[8] = "Diamond";
		marksTypeChosen[9] = "Points";
		marksTypeChosen[10] = "-- None --";
		marksTypeCombo = new JComboBox(marksTypeChosen);
		marksTypeCombo.setMaximumSize(new Dimension(75, 25));
		marksTypeCombo.setPreferredSize(new Dimension(75, 25));
		marksTypeCombo.setMinimumSize(new Dimension(75, 25));
		marksTypeCombo.setSize(new Dimension(75, 25));
		mksPane.add(marksTypeCombo);
		// markSize
		mksPane.add(new JLabel("Mark Size:"));
		markSizeDecimalField = new DecimalField(markSize, 10, numberFormat);
		markSizeDecimalField.setMaximumSize(new Dimension(75, 25));
		markSizeDecimalField.setPreferredSize(new Dimension(75, 25));
		markSizeDecimalField.setMinimumSize(new Dimension(75, 25));
		markSizeDecimalField.setSize(new Dimension(75, 25));
		markSizeDecimalField.setEditable(true);
		mksPane.add(markSizeDecimalField);
		// markNumber
		mksPane.add(new JLabel("Number of Marks:"));
		markNumberDecimalField = new DecimalField(markNumber, 10, numberFormat);
		markNumberDecimalField.setMaximumSize(new Dimension(75, 25));
		markNumberDecimalField.setPreferredSize(new Dimension(75, 25));
		markNumberDecimalField.setMinimumSize(new Dimension(75, 25));
		markNumberDecimalField.setSize(new Dimension(75, 25));
		markNumberDecimalField.setEditable(true);
		mksPane.add(markNumberDecimalField);
		//markFontSize
		mksPane.add(new JLabel("Mark Font Size:"));
		markFontSizeDecimalField = new DecimalField(markFontSize, 10, numberFormat);
		markFontSizeDecimalField.setMaximumSize(new Dimension(75, 25));
		markFontSizeDecimalField.setPreferredSize(new Dimension(75, 25));
		markFontSizeDecimalField.setMinimumSize(new Dimension(75, 25));
		markFontSizeDecimalField.setSize(new Dimension(75, 25));
		markFontSizeDecimalField.setEditable(true);
		mksPane.add(markFontSizeDecimalField);
		//Setting subpanel colors panel 
		marksColorsPane = new JPanel();
		marksColorsPane.setLayout(new BoxLayout(marksColorsPane, BoxLayout.Y_AXIS));
		marksColorsPane.setMaximumSize(new Dimension(350, 60));
		marksColorsPane.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(""), BorderFactory.createEmptyBorder(2, 2, 2, 2)));
		//Sets the colors panel
		marksColorsPane.setLayout(new GridLayout(1, 3, 3, 3));
		marksColorsPane.add(new JLabel("Mark Color"));
		marksColorField = new JTextField();
		marksColorField.setEditable(false);
		marksColorField.setBackground(markColor);
		marksColorsPane.add(marksColorField);
		chooseSequenceColor = new JButton("Choose");
		marksColorsPane.add(chooseSequenceColor);
		chooseSequenceColor.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				sequenceColorActionPerformed(e);
			}
		});

		// title font size
		JPanel limitsPane = new JPanel();
		limitsPane.setLayout(new GridLayout(4, 2, 2, 2));
		limitsPane.setMaximumSize(new Dimension(350, 150));
		limitsPane.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Limits"), BorderFactory.createEmptyBorder(2, 2, 2, 2)));

//		JLabel xInfLabel = new JLabel("X-Inferior Limit");
//		limitsPane.add(xInfLabel);
//
//		JLabel yInfLabel = new JLabel("Y-Inferior Limit");
//		limitsPane.add(yInfLabel);
//
//		xInfLimitDecimalField = new DecimalField(sizeFontSequenceTitle, 10, numberFormat);
//		xInfLimitDecimalField.setMaximumSize(new Dimension(75, 25));
//		xInfLimitDecimalField.setPreferredSize(new Dimension(75, 25));
//		xInfLimitDecimalField.setMinimumSize(new Dimension(75, 25));
//		xInfLimitDecimalField.setSize(new Dimension(75, 25));
//		xInfLimitDecimalField.setEditable(true);
//		limitsPane.add(xInfLimitDecimalField);
//
//		yInfLimitDecimalField = new DecimalField(sizeFontSequenceTitle, 10, numberFormat);
//		yInfLimitDecimalField.setMaximumSize(new Dimension(75, 25));
//		yInfLimitDecimalField.setPreferredSize(new Dimension(75, 25));
//		yInfLimitDecimalField.setMinimumSize(new Dimension(75, 25));
//		yInfLimitDecimalField.setSize(new Dimension(75, 25));
//		yInfLimitDecimalField.setEditable(true);
//		limitsPane.add(yInfLimitDecimalField);
//
//		JLabel xSupLabel = new JLabel("X-Superior Limit");
//		limitsPane.add(xSupLabel);
//
//		JLabel ySupLabel = new JLabel("Y-Superior Limit");
//		limitsPane.add(ySupLabel);
//
//		xSupLimitDecimalField = new DecimalField(sizeFontSequenceTitle, 10, numberFormat);
//		xSupLimitDecimalField.setMaximumSize(new Dimension(75, 25));
//		xSupLimitDecimalField.setPreferredSize(new Dimension(75, 25));
//		xSupLimitDecimalField.setMinimumSize(new Dimension(75, 25));
//		xSupLimitDecimalField.setSize(new Dimension(75, 25));
//		xSupLimitDecimalField.setEditable(true);
//		limitsPane.add(xSupLimitDecimalField);
//
//		ySupLimitDecimalField = new DecimalField(sizeFontSequenceTitle, 10, numberFormat);
//		ySupLimitDecimalField.setMaximumSize(new Dimension(75, 25));
//		ySupLimitDecimalField.setPreferredSize(new Dimension(75, 25));
//		ySupLimitDecimalField.setMinimumSize(new Dimension(75, 25));
//		ySupLimitDecimalField.setSize(new Dimension(75, 25));
//		ySupLimitDecimalField.setEditable(true);
//		limitsPane.add(ySupLimitDecimalField);

		//Sets main panel
		mainPane.add(titlePane);
		mainPane.add(seqColorTitlePane);
		mainPane.add(linePane);
		mainPane.add(lineColorPane);
		mainPane.add(mksPane);
		mainPane.add(marksColorsPane);
		//mainPane.add(limitsPane);
		JPanel tablePane = new JPanel();
		tablePane.setLayout(new GridLayout(1, 1, 0, 0));
		this.setLocation(0, 0);
		mainPane.add(tablePane);

		return mainPane;

	}

	/** {@inheritDoc} */
	public void approvedPerform() {
		try {
			this.marksTypeIndex = this.marksTypeCombo.getSelectedIndex();
			this.textMarksIndex = this.textMarksFontCombo.getSelectedIndex();
			this.setVisible(false);
			LastZoomCommand cmd = new LastZoomCommand(parent);
			cmd.execute();
		} catch (Exception err) {
			Toolkit.getDefaultToolkit().beep();
			this.setVisible(false);
		}
	}

	/**
	 * seqTitleColorActionPerformed.
	 * @param e ActionEvent
	 */
	private void seqTitleColorActionPerformed(ActionEvent e) {
		seqTitleColorField.setBackground(JColorChooser.showDialog(this, "Choose Tilte Color", seqTitleColorField.getBackground()));
	}

	/**
	 * lineColorActionPerformed.
	 * @param e ActionEvent
	 */
	private void lineColorActionPerformed(ActionEvent e) {
		lineColorField.setBackground(JColorChooser.showDialog(this, "Choose Line Color", lineColorField.getBackground()));
	}

	/**
	 * sequenceColorActionPerformed.
	 * @param e ActionEvent
	 */
	private void sequenceColorActionPerformed(ActionEvent e) {
		marksColorField.setBackground(JColorChooser.showDialog(this, "Choose Marks Color", marksColorField.getBackground()));
	}

	/**
	 * Sets the number formater.
	 */
	private void setUpFormat() {
		numberFormat = NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMaximumFractionDigits(10);
	}

	/**
	 * Returns sequence color field.
	 * @return sequence color field
	 */
	public JTextField getSequenceColorField() {
		return this.marksColorField;
	}

	/**
	 * @return  Returns the markColor.
	 */
	public Color getMarkColor() {
		return markColor;
	}

	/**
	 * @param markColor  The markColor to set.
	 */
	public void setMarkColor(Color markColor) {
		this.markColor = markColor;
	}

	/**
	 * @return  Returns the checkMarksOnOff.
	 */
	public boolean getCheckMarksOnOff() {
		return checkMarksOnOff;
	}

	/**
	 * @param chk  The checkMarksOnOff to set.
	 */
	public void setCheckMarksOnOff(boolean chk) {
		checkMarksOnOff = chk;
	}

	/**
	 * @return  Returns the checkTextMarksOnOff.
	 */
	public boolean getCheckTextMarksOnOff() {
		return checkTextMarksOnOff;
	}

	/**
	 * @param chk  The checkTextMarksOnOff to set.
	 */
	public void setCheckTextMarksOnOff(boolean chk) {
		checkTextMarksOnOff = chk;
	}

	/**
	 * @return  Returns the chooseLineColor.
	 */
	public JButton getChooseLineColor() {
		return chooseLineColor;
	}

	/**
	 * @param chooseLineColor  The chooseLineColor to set.
	 */
	public void setChooseLineColor(JButton chooseLineColor) {
		this.chooseLineColor = chooseLineColor;
	}

	/**
	 * @return  Returns the chooseSeqTitleColor.
	 */
	public JButton getChooseSeqTitleColor() {
		return chooseSeqTitleColor;
	}

	/**
	 * @param chooseSeqTitleColor  The chooseSeqTitleColor to set.
	 */
	public void setChooseSeqTitleColor(JButton chooseSeqTitleColor) {
		this.chooseSeqTitleColor = chooseSeqTitleColor;
	}

	/**
	 * @return  Returns the chooseSequenceColor.
	 */
	public JButton getChooseSequenceColor() {
		return chooseSequenceColor;
	}

	/**
	 * @param chooseSequenceColor  The chooseSequenceColor to set.
	 */
	public void setChooseSequenceColor(JButton chooseSequenceColor) {
		this.chooseSequenceColor = chooseSequenceColor;
	}

	/**
	 * @return  Returns the colorChooser
	 */
	public JColorChooser getColorChooser() {
		return colorChooser;
	}

	/**
	 * @param colorChooser  The colorChooser to set.
	 */
	public void setColorChooser(JColorChooser colorChooser) {
		this.colorChooser = colorChooser;
	}

	/**
	 * @return  Returns the jointStyleCombo.
	 */
	public JComboBox getJointStyleCombo() {
		return jointStyleCombo;
	}

	/**
	 * @param jointStyleCombo  The jointStyleCombo to set.
	 */
	public void setJointStyleCombo(JComboBox jointStyleCombo) {
		this.jointStyleCombo = jointStyleCombo;
	}

	/**
	 * @return  Returns the jointStyleStr.
	 */
	public String[] getJointStyleStr() {
		return jointStyleStr;
	}

	/**
	 * @param jointStyleStr  The jointStyleStr to set.
	 */
	public void setJointStyleStr(String[] jointStyleStr) {
		this.jointStyleStr = jointStyleStr;
	}

	/**
	 * @return  Returns the lineColor.
	 */
	public Color getLineColor() {
		return lineColor;
	}

	/**
	 * @param lineColor  The lineColor to set.
	 */
	public void setLineColor(Color lineColor) {
		this.lineColor = lineColor;
	}

	/**
	 * @return  Returns the lineColorField.
	 */
	public JTextField getLineColorField() {
		return lineColorField;
	}

	/**
	 * @param lineColorField  The lineColorField to set.
	 */
	public void setLineColorField(JTextField lineColorField) {
		this.lineColorField = lineColorField;
	}

	/**
	 * @return  Returns the lineColorPane.
	 */
	public JPanel getLineColorPane() {
		return lineColorPane;
	}

	/**
	 * @param lineColorPane  The lineColorPane to set.
	 */
	public void setLineColorPane(JPanel lineColorPane) {
		this.lineColorPane = lineColorPane;
	}

	/**
	 * @return  Returns the lineTypeCombo.
	 */
	public JComboBox getLineTypeCombo() {
		return lineTypeCombo;
	}

	/**
	 * @param lineTypeCombo  The lineTypeCombo to set.
	 */
	public void setLineTypeCombo(JComboBox lineTypeCombo) {
		this.lineTypeCombo = lineTypeCombo;
	}

	/**
	 * @return  Returns the lineTypeStr.
	 */
	public String[] getLineTypeStr() {
		return lineTypeStr;
	}

	/**
	 * @param lineTypeStr  The lineTypeStr to set.
	 */
	public void setLineTypeStr(String[] lineTypeStr) {
		this.lineTypeStr = lineTypeStr;
	}

	/**
	 * @return  Returns the lineWidth.
	 */
	public float getLineWidth() {
		return lineWidth;
	}

	/**
	 * @param lineWidth  The lineWidth to set.
	 */
	public void setLineWidth(float lineWidth) {
		this.lineWidth = lineWidth;
	}

	/**
	 * @return  Returns the lineWidthDecimalField.
	 */
	public DecimalField getLineWidthDecimalField() {
		return lineWidthDecimalField;
	}

	/**
	 * @param lineWidthDecimalField  The lineWidthDecimalField to set.
	 */
	public void setLineWidthDecimalField(DecimalField lineWidthDecimalField) {
		this.lineWidthDecimalField = lineWidthDecimalField;
	}

	/**
	 * @return  Returns the markFontSize.
	 */
	public int getMarkFontSize() {
		return markFontSize;
	}

	/**
	 * @param markFontSize  The markFontSize to set.
	 */
	public void setMarkFontSize(int markFontSize) {
		this.markFontSize = markFontSize;
	}

	/**
	 * @return  Returns the markFontSizeField.
	 */
	public DecimalField getMarkFontSizeDecimalField() {
		return markFontSizeDecimalField;
	}

	/**
	 * @param markFontSizeField  The markFontSizeField to set.
	 */
	public void setMarkFontSizeDecimalField(DecimalField markFontSizeField) {
		this.markFontSizeDecimalField = markFontSizeField;
	}

	/**
	 * @return  Returns the marksColorField.
	 */
	public JTextField getMarksColorField() {
		return marksColorField;
	}

	/**
	 * @param marksColorField  The marksColorField to set.
	 */
	public void setMarksColorField(JTextField marksColorField) {
		this.marksColorField = marksColorField;
	}

	/**
	 * @return  Returns the marksColorsPane.
	 */
	public JPanel getMarksColorsPane() {
		return marksColorsPane;
	}

	/**
	 * @param marksColorsPane  The marksColorsPane to set.
	 */
	public void setMarksColorsPane(JPanel marksColorsPane) {
		this.marksColorsPane = marksColorsPane;
	}

	/**
	 * @return  Returns the markSize.
	 */
	public int getMarkSize() {
		return markSize;
	}

	/**
	 * @param markSize  The markSize to set.
	 */
	public void setMarkSize(int markSize) {
		this.markSize = markSize;
	}

	/**
	 * @return  Returns the markSizeField.
	 */
	public DecimalField getMarkSizeDecimalField() {
		return markSizeDecimalField;
	}

	/**
	 * @param markSizeField  The markSizeField to set.
	 */
	public void setMarkSizeDecimalField(DecimalField markSizeField) {
		this.markSizeDecimalField = markSizeField;
	}

	/**
	 * @return  Returns the markNumber.
	 */
	public int getMarkNumber() {
		return markNumber;
	}

	/**
	 * @param markNumber The markNumber to set.
	 */
	public void setMarkNumber(int markNumber) {
		this.markNumber = markNumber;
	}

	/**
	 * @return  Returns the markNumberField.
	 */
	public DecimalField getMarkNumberDecimalField() {
		return markNumberDecimalField;
	}

	/**
	 * @param markNumberField  The markNumberField to set.
	 */
	public void setMarkNumberDecimalField(DecimalField markNumberField) {
		this.markNumberDecimalField = markNumberField;
	}

	/**
	 * @return  Returns the marksOnOff.
	 */
	public JCheckBox getMarksOnOff() {
		return marksOnOff;
	}

	/**
	 * @param marksOnOff  The marksOnOff to set.
	 */
	public void setMarksOnOff(JCheckBox marksOnOff) {
		this.marksOnOff = marksOnOff;
	}

	/**
	 * @return  Returns the marksSizeChosen.
	 */
	public String[] getMarksSizeChosen() {
		return marksSizeChosen;
	}

	/**
	 * @param marksSizeChosen  The marksSizeChosen to set.
	 */
	public void setMarksSizeChosen(String[] marksSizeChosen) {
		this.marksSizeChosen = marksSizeChosen;
	}

	/**
	 * @return  Returns the marksSizeCombo.
	 */
	public JComboBox getMarksSizeCombo() {
		return marksSizeCombo;
	}

	/**
	 * @param marksSizeCombo  The marksSizeCombo to set.
	 */
	public void setMarksSizeCombo(JComboBox marksSizeCombo) {
		this.marksSizeCombo = marksSizeCombo;
	}

	/**
	 * @return  Returns the marksTypeChosen.
	 */
	public String[] getMarksTypeChosen() {
		return marksTypeChosen;
	}

	/**
	 * @param marksTypeChosen  The marksTypeChosen to set.
	 */
	public void setMarksTypeChosen(String[] marksTypeChosen) {
		this.marksTypeChosen = marksTypeChosen;
	}

	/**
	 * @return  Returns the marksTypeCombo.
	 */
	public JComboBox getMarksTypeCombo() {
		return marksTypeCombo;
	}

	/**
	 * @param marksTypeCombo  The marksTypeCombo to set.
	 */
	public void setMarksTypeCombo(JComboBox marksTypeCombo) {
		this.marksTypeCombo = marksTypeCombo;
	}

	/**
	 * @return  Returns the marksTypeIndex.
	 */
	public int getMarksTypeIndex() {
		return marksTypeIndex;
	}

	/**
	 * @param marksTypeIndex  The marksTypeIndex to set.
	 */
	public void setMarksTypeIndex(int marksTypeIndex) {
		this.marksTypeIndex = marksTypeIndex;
	}

	/**
	 * @return  Returns the seqColorTitlePane.
	 */
	public JPanel getSeqColorTitlePane() {
		return seqColorTitlePane;
	}

	/**
	 * @param seqColorTitlePane  The seqColorTitlePane to set.
	 */
	public void setSeqColorTitlePane(JPanel seqColorTitlePane) {
		this.seqColorTitlePane = seqColorTitlePane;
	}

	/**
	 * @return  Returns the seqTitleColorField.
	 */
	public JTextField getSeqTitleColorField() {
		return seqTitleColorField;
	}

	/**
	 * @param seqTitleColorField  The seqTitleColorField to set.
	 */
	public void setSeqTitleColorField(JTextField seqTitleColorField) {
		this.seqTitleColorField = seqTitleColorField;
	}

	/**
	 * @return  Returns the sequenceTitle.
	 */
	public String getSequenceTitle() {
		return sequenceTitle;
	}

	/**
	 * @param sequenceTitle  The sequenceTitle to set.
	 */
	public void setSequenceTitle(String sequenceTitle) {
		this.sequenceTitle = sequenceTitle;
	}

	/**
	 * @return  Returns the sequenceTitleColor.
	 */
	public Color getTitleColor() {
		return titleColor;
	}

	/**
	 * @param sequenceTitleColor  The sequenceTitleColor to set.
	 */
	public void setTitleColor(Color sequenceTitleColor) {
		this.titleColor = sequenceTitleColor;
	}

	/**
	 * @return  Returns the sequenceTitleField.
	 */
	public JTextField getSequenceTitleField() {
		return sequenceTitleField;
	}

	/**
	 * @param sequenceTitleField  The sequenceTitleField to set.
	 */
	public void setSequenceTitleField(JTextField sequenceTitleField) {
		this.sequenceTitleField = sequenceTitleField;
	}

	/**
	 * @return  Returns the sequenceTitleSizeDecimalField.
	 */
	public DecimalField getSequenceTitleSizeDecimalField() {
		return sequenceTitleSizeDecimalField;
	}

	/**
	 * @param sequenceTitleSizeDecimalField  The sequenceTitleSizeDecimalField to set.
	 */
	public void setSequenceTitleSizeDecimalField(DecimalField sequenceTitleSizeDecimalField) {
		this.sequenceTitleSizeDecimalField = sequenceTitleSizeDecimalField;
	}

	/**
	 * @return  Returns the titleStyleCombo.
	 */
	public JComboBox getTitleStyleCombo() {
		return titleStyleCombo;
	}

	/**
	 * @param titleStyleCombo  The sequenceTitleStyleCombo to set.
	 */
	public void setTitleStyleCombo(JComboBox titleStyleCombo) {
		this.titleStyleCombo = titleStyleCombo;
	}

	/**
	 * @return  Returns the sizeFontSequenceTitle.
	 */
	public int getSizeFontSequenceTitle() {
		return sizeFontSequenceTitle;
	}

	/**
	 * @param sizeFontSequenceTitle  The sizeFontSequenceTitle to set.
	 */
	public void setSizeFontSequenceTitle(int sizeFontSequenceTitle) {
		this.sizeFontSequenceTitle = sizeFontSequenceTitle;
	}

	/**
	 * @return  Returns the state.
	 */
	public XYPlotViewState getState() {
		return state;
	}

	/**
	 * @param state  The state to set.
	 */
	public void setState(XYPlotViewState state) {
		this.state = state;
	}

	/**
	 * @return  Returns the textFontSizeChosen.
	 */
	public String[] getTextFontSizeChosen() {
		return textFontSizeChosen;
	}

	/**
	 * @param textFontSizeChosen  The textFontSizeChosen to set.
	 */
	public void setTextFontSizeChosen(String[] textFontSizeChosen) {
		this.textFontSizeChosen = textFontSizeChosen;
	}

	/**
	 * @return  Returns the textFontStr.
	 */
	public String[] getTextFontStr() {
		return textFontStr;
	}

	/**
	 * @param textFontStr  The textFontStr to set.
	 */
	public void setTextFontStr(String[] textFontStr) {
		this.textFontStr = textFontStr;
	}

	/**
	 * @return  Returns the textMarksFontCombo.
	 */
	public JComboBox getTextMarksFontCombo() {
		return textMarksFontCombo;
	}

	/**
	 * @param textMarksFontCombo  The textMarksFontCombo to set.
	 */
	public void setTextMarksFontCombo(JComboBox textMarksFontCombo) {
		this.textMarksFontCombo = textMarksFontCombo;
	}

	/**
	 * @return  Returns the textMarksFontSizeCombo.
	 */
	public JComboBox getTextMarksFontSizeCombo() {
		return textMarksFontSizeCombo;
	}

	/**
	 * @param textMarksFontSizeCombo  The textMarksFontSizeCombo to set.
	 */
	public void setTextMarksFontSizeCombo(JComboBox textMarksFontSizeCombo) {
		this.textMarksFontSizeCombo = textMarksFontSizeCombo;
	}

	/**
	 * @return  Returns the textMarksIndex.
	 */
	public int getTextMarksIndex() {
		return textMarksIndex;
	}

	/**
	 * @param textMarksIndex  The textMarksIndex to set.
	 */
	public void setTextMarksIndex(int textMarksIndex) {
		this.textMarksIndex = textMarksIndex;
	}

	/**
	 * @return  Returns the textMarksOnOff.
	 */
	public JCheckBox getTextMarksOnOff() {
		return textMarksOnOff;
	}

	/**
	 * @param textMarksOnOff  The textMarksOnOff to set.
	 */
	public void setTextMarksOnOff(JCheckBox textMarksOnOff) {
		this.textMarksOnOff = textMarksOnOff;
	}

	/**
	 * @return  Returns the title.
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * @param title  The title to set.
	 */
	public void setTitle(String title) {
		this.title = title;
	}

	/**
	 * @return  Returns the titleFontCombo.
	 */
	public JComboBox getTitleFontCombo() {
		return titleFontCombo;
	}

	/**
	 * @param titleFontCombo  The titleFontCombo to set.
	 */
	public void setTitleFontCombo(JComboBox titleFontCombo) {
		this.titleFontCombo = titleFontCombo;
	}

//	/**The method return the getXInfLimitDecimalField.
//	 * @return the xInfLimitDecimalField
//	 */
//	public DecimalField getXInfLimitDecimalField() {
//		return xInfLimitDecimalField;
//	}
//
//	/**The method sets the DecimalField.
//	 * @param infLimitDecimalField the xInfLimitDecimalField to set
//	 */
//	public void setXInfLimitDecimalField(DecimalField infLimitDecimalField) {
//		xInfLimitDecimalField = infLimitDecimalField;
//	}
//
//	/**The method return the getYInfLimitDecimalField.
//	 * @return the yInfLimitDecimalField
//	 */
//	public DecimalField getYInfLimitDecimalField() {
//		return yInfLimitDecimalField;
//	}
//
//	/**The method sets the DecimalField.
//	 * @param infLimitDecimalField the yInfLimitDecimalField to set
//	 */
//	public void setYInfLimitDecimalField(DecimalField infLimitDecimalField) {
//		yInfLimitDecimalField = infLimitDecimalField;
//	}
//
//	/**The method return the getXSupLimitDecimalField.
//	 * @return the xSupLimitDecimalField
//	 */
//	public DecimalField getXSupLimitDecimalField() {
//		return xSupLimitDecimalField;
//	}
//
//	/**The method sets the DecimalField.
//	 * @param supLimitDecimalField the xSupLimitDecimalField to set
//	 */
//	public void setXSupLimitDecimalField(DecimalField supLimitDecimalField) {
//		xSupLimitDecimalField = supLimitDecimalField;
//	}
//
//	/**The method return the getYSupLimitDecimalField.
//	 * @return the ySupLimitDecimalField
//	 */
//	public DecimalField getYSupLimitDecimalField() {
//		return ySupLimitDecimalField;
//	}
//
//	/**The method sets the DecimalField.
//	 * @param supLimitDecimalField the ySupLimitDecimalField to set
//	 */
//	public void setYSupLimitDecimalField(DecimalField supLimitDecimalField) {
//		ySupLimitDecimalField = supLimitDecimalField;
//	}

}
