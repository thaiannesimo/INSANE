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
package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCase;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCombination;
import br.ufmg.dees.insane.util.scalarFunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarFunction.HarmonicFunction;
import br.ufmg.dees.insane.util.scalarFunction.RampFunction;
import br.ufmg.dees.insane.util.scalarFunction.ScalarFunction;

/**
 * This class represents a dialog to modify the load case.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 18/10/2007
 * @version 18/10/2007
 */
public class ModifyLoadCaseDialog extends JDialog implements ActionListener {

	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;
	private int					optionButton		= CANCEL_OPTION;
	private JButton				btnCancel;
	private JButton				btnOk;

	private JTextField			txtfAmpl;
	private JTextField			txtfDurat;
	private JTextField			txtfEndAmpl;
	private JTextField			txtfFreq;
	private JTextField			txtfPeriod;
	private JTextField			txtfPhaseAng;
	private JTextField			txtfStart;
	private JTextField			txtfEnd;
	private JTextField			txtfCombName;

	private JCheckBox			chkIncr;

	private JComboBox			cmbFunction;
	private double				ampl, durat, endAmpl, freq, period, 
	                            phaseAng, start, end;

	private InsaneInterface		frame;
	private int					w;
	private Container			container;
	private NumberFormat		nf;
	private ResourceBundle		bundle;
	private MeshLoadCombination	loadComb;
	private MeshLoadCase		loadCase;

// ****************************************************************************

	
	/**
	 * Default constructor.
	 * @param owner The JDialog
	 * @param parent The InsaneInterface
	 * @param loadComb The MeshLoadCombination
	 * @param loadCase The JDialog MeshLoadCase
	 */
	public ModifyLoadCaseDialog(JDialog owner, InsaneInterface parent, MeshLoadCombination loadComb, MeshLoadCase loadCase) {
		this.frame = parent;
		this.loadComb = loadComb;
		this.loadCase = loadCase;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
		this.w = 350;
		init();
		this.setTitle(bundle.getString("dlgLoading_msg38"));
		this.setDimensionComponent(this, new Dimension(w, 480));
		this.setLocation(owner.getX() + owner.getWidth() + 5, owner.getY());
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		this.setAlwaysOnTop(true);
		this.setVisible(true);
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void init() {
		nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(3);

		// ----------------------------------------------------------------------

		container = getContentPane();
		container.add(BorderLayout.NORTH, getMainPanel());
		container.add(BorderLayout.SOUTH, getPanelButtons());
	}

// ****************************************************************************

	/**
	 * @return mainPanel
	 */
	private JPanel getMainPanel() {
		JPanel mainPanel = new JPanel();
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
		this.setDimensionComponent(mainPanel, new Dimension(w, 410));

		mainPanel.add(getCombNamePanel());
		mainPanel.add(getScalarFuncionPanel());

		return mainPanel;
	}

// ****************************************************************************

	/** Initializes the components of the dialog. 
	 * @return combNamePanel
	 */
	public JPanel getCombNamePanel() {
		Dimension dimPanel = new Dimension(w, 90);
		Dimension dimTxtFields = new Dimension(w - 30, 25);

		JPanel combNamePanel = new JPanel();
		combNamePanel.setLayout(new BoxLayout(combNamePanel, BoxLayout.Y_AXIS));
		combNamePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLoading_msg23")));
		this.setDimensionComponent(combNamePanel, dimPanel);

		txtfCombName = new JTextField(loadComb.getLabel());
		this.setDimensionComponent(txtfCombName, dimTxtFields);

		JLabel space = new JLabel();
		this.setDimensionComponent(space, new Dimension(10, 10));

		JTextField txtfLCaseName = new JTextField(bundle.getString("dlgLoading_msg21") + ": " + loadCase.getLabel());
		txtfLCaseName.setEditable(false);
		this.setDimensionComponent(txtfLCaseName, dimTxtFields);

		combNamePanel.add(txtfCombName);
		combNamePanel.add(space);
		combNamePanel.add(txtfLCaseName);

		return combNamePanel;
	}

// ****************************************************************************

	/** Return the tab Forces. 
	 * @return xxx
	 */
	private JPanel getScalarFuncionPanel() {
		Dimension dimPanelC1 = new Dimension(230, 320);
		Dimension dimLbl = new Dimension(220, 25);

		Dimension dimPanelC2 = new Dimension(100, 320);
		Dimension dimTxtf = new Dimension(90, 25);
		Dimension dimComboBox = new Dimension(90, 25);

		JPanel scalarFuncionPanel = new JPanel();
		scalarFuncionPanel.setLayout(new BoxLayout(scalarFuncionPanel, BoxLayout.X_AXIS));
		scalarFuncionPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLoading_msg35")));
		this.setDimensionComponent(scalarFuncionPanel, new Dimension(w, 320));

		JLabel lblFunctionType = new JLabel(bundle.getString("dlgLoading_msg24"));
		this.setDimensionComponent(lblFunctionType, dimLbl);

		cmbFunction = new JComboBox();
		cmbFunction.addItem(bundle.getString("dlgLoading_msg25")); // Constante
		cmbFunction.addItem(bundle.getString("dlgLoading_msg26")); // Harmonic
		cmbFunction.addItem(bundle.getString("dlgLoading_msg27")); // Ramp
		//cmb_Function.addItem(bundle.getString("dlgLoading_msg28"));
		cmbFunction.setSelectedIndex(0);
		cmbFunction.setPreferredSize(dimComboBox);
		cmbFunction.addActionListener(this);

		JLabel lblAmpl = new JLabel(bundle.getString("dlgLoading_msg29"));
		this.setDimensionComponent(lblAmpl, dimLbl);

		txtfAmpl = new JTextField();
		this.setDimensionComponent(txtfAmpl, dimTxtf);

		JLabel lblDurat = new JLabel(bundle.getString("dlgLoading_msg30"));
		this.setDimensionComponent(lblDurat, dimLbl);

		txtfDurat = new JTextField();
		this.setDimensionComponent(txtfDurat, dimTxtf);

		JLabel lblEndAmpl = new JLabel(bundle.getString("dlgLoading_msg31"));
		this.setDimensionComponent(lblEndAmpl, dimLbl);

		txtfEndAmpl = new JTextField();
		this.setDimensionComponent(txtfEndAmpl, dimTxtf);

		JLabel lblFreq = new JLabel(bundle.getString("dlgLoading_msg32"));
		this.setDimensionComponent(lblFreq, dimLbl);

		txtfFreq = new JTextField();
		this.setDimensionComponent(txtfFreq, dimTxtf);

		JLabel lblPeriod = new JLabel(bundle.getString("dlgLoading_msg33"));
		this.setDimensionComponent(lblPeriod, dimLbl);

		txtfPeriod = new JTextField();
		this.setDimensionComponent(txtfPeriod, dimTxtf);

		JLabel lblPhaseAng = new JLabel(bundle.getString("dlgLoading_msg34"));
		this.setDimensionComponent(lblPhaseAng, dimLbl);

		txtfPhaseAng = new JTextField();
		this.setDimensionComponent(txtfPhaseAng, dimTxtf);
		
		JLabel lblStart = new JLabel(bundle.getString("dlgLoading_msg40"));
		this.setDimensionComponent(lblStart, dimLbl);
		
		txtfStart = new JTextField();
		this.setDimensionComponent(txtfStart, dimTxtf);
		
		JLabel lblEnd = new JLabel(bundle.getString("dlgLoading_msg41"));
		this.setDimensionComponent(lblEnd, dimLbl);
		
		txtfEnd = new JTextField();
		this.setDimensionComponent(txtfEnd, dimTxtf);

		chkIncr = new JCheckBox(bundle.getString("dlgLoading_msg36"));
		this.setDimensionComponent(chkIncr, new Dimension(210, 20));

		FlowLayout flow1;
		flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.LEFT);
		flow1.setVgap(5);

		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);
		panelC1.setLayout(flow1);
		panelC1.add(lblFunctionType);
		panelC1.add(lblAmpl);
		panelC1.add(lblDurat);
		panelC1.add(lblEndAmpl);
		panelC1.add(lblFreq);
		panelC1.add(lblPeriod);
		panelC1.add(lblPhaseAng);
		panelC1.add(lblStart);
		panelC1.add(lblEnd);
		panelC1.add(chkIncr);

		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);
		panelC2.setLayout(flow1);
		panelC2.add(cmbFunction);
		panelC2.add(txtfAmpl);
		panelC2.add(txtfDurat);
		panelC2.add(txtfEndAmpl);
		panelC2.add(txtfFreq);
		panelC2.add(txtfPeriod);
		panelC2.add(txtfPhaseAng);
		panelC2.add(txtfStart);
		panelC2.add(txtfEnd);

		scalarFuncionPanel.add(panelC1);
		scalarFuncionPanel.add(panelC2);

		this.enableScalarFunctionFields();
		this.initScalarFunctionFields();

		return scalarFuncionPanel;
	}

// ****************************************************************************

	/**
	 * @return combNamePanel
	 */
	private JPanel getPanelButtons() {
		Dimension dimButtons = new Dimension(85, 25);

		btnOk = new JButton(bundle.getString("btnOk"));
		this.setDimensionComponent(btnOk, dimButtons);
		btnOk.addActionListener(this);
		getRootPane().setDefaultButton(btnOk);

		btnCancel = new JButton(bundle.getString("btnCancel"));
		this.setDimensionComponent(btnCancel, dimButtons);
		btnCancel.addActionListener(this);

		FlowLayout flow = new FlowLayout();
		flow.setAlignment(FlowLayout.CENTER);
		flow.setHgap(15);

		JPanel panelButtons = new JPanel();
		this.setDimensionComponent(panelButtons, new Dimension(w, 35));
		panelButtons.setLayout(flow);

		panelButtons.add(btnOk);
		panelButtons.add(btnCancel);

		return panelButtons;
	}

// ****************************************************************************

	/** 
	 * Sets the dimensions for the components.
	 * @param comp The Component
	 * @param dim The Dimension
	 */
	private void setDimensionComponent(Component comp, Dimension dim) {
		comp.setSize(dim);
		comp.setPreferredSize(dim);
		comp.setMinimumSize(dim);
		comp.setMaximumSize(dim);
	}

// ****************************************************************************

	/** 
	 * Returns the option_button.
	 * @return optionButton
	 */
	public int getOptionButton() {
		return this.optionButton;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			try {
				ampl     = Double.valueOf(this.txtfAmpl.getText());
				durat    = Double.valueOf(this.txtfDurat.getText());
				endAmpl  = Double.valueOf(this.txtfEndAmpl.getText());
				freq     = Double.valueOf(this.txtfFreq.getText());
				period   = Double.valueOf(this.txtfPeriod.getText());
				phaseAng = Double.valueOf(this.txtfPhaseAng.getText());
				start    = Double.valueOf(this.txtfStart.getText());
				end      = Double.valueOf(this.txtfEnd.getText());

				loadComb.setLabel(txtfCombName.getText());

				this.modifyLoadCase();

				this.optionButton = OK_OPTION;
				this.setVisible(false);
			} catch (Exception ex) {
				Toolkit.getDefaultToolkit().beep();
				this.setVisible(false);
			}
		} else if (e.getSource() == cmbFunction) {
			enableScalarFunctionFields();
		} else {
			this.optionButton = CANCEL_OPTION;
			this.setVisible(false);
			this.dispose();
		}
	}

// ****************************************************************************

	/**
	 *  Enables the fields.
	 */
	private void enableScalarFunctionFields() {
		switch (cmbFunction.getSelectedIndex()) {
			case 0: // ConstantFunction

				txtfAmpl.setEnabled(true);
				txtfPeriod.setEnabled(true);
				txtfPhaseAng.setEnabled(true);
				txtfDurat.setEnabled(false);
				txtfEndAmpl.setEnabled(false);
				txtfFreq.setEnabled(false);
				txtfStart.setEnabled(true);
				txtfEnd.setEnabled(true);
				break;
			case 1: // HarmonicFunction
				txtfAmpl.setEnabled(true);
				txtfPeriod.setEnabled(true);
				txtfPhaseAng.setEnabled(true);
				txtfDurat.setEnabled(false);
				txtfEndAmpl.setEnabled(false);
				txtfFreq.setEnabled(true);
				txtfStart.setEnabled(true);
				txtfEnd.setEnabled(true);
				break;
			case 2: // RampFunction

				txtfAmpl.setEnabled(true);
				txtfPeriod.setEnabled(true);
				txtfPhaseAng.setEnabled(true);
				txtfDurat.setEnabled(true);
				txtfEndAmpl.setEnabled(true);
				txtfFreq.setEnabled(false);
				txtfStart.setEnabled(true);
				txtfEnd.setEnabled(true);
				break;
//			case 3: // StepFunction
//				txtf_ampl.setEnabled(true);
//				txtf_period.setEnabled(true);
//				txtf_phaseAng.setEnabled(true);
//				txtf_durat.setEnabled(false);
//				txtf_endAmpl.setEnabled(false);
//				txtf_freq.setEnabled(false);
//				break;
			default:
				break;
		}
	}

// ****************************************************************************

	/** Initializes the fields at Scalar Function panel. */
	private void initScalarFunctionFields() {
		ScalarFunction sf = loadCase.getScalarFunction();
		chkIncr.setSelected(loadCase.isIncremental());

		if (sf instanceof ConstantFunction) {
			ConstantFunction function = (ConstantFunction) sf;
			cmbFunction.setSelectedIndex(0);
			txtfAmpl.setText(nf.format(function.getAmplitude()));
			txtfPeriod.setText(nf.format(function.getPeriod()));
			txtfPhaseAng.setText(nf.format(function.getPhaseAngle()));
			txtfDurat.setText(nf.format(0));
			txtfEndAmpl.setText(nf.format(0));
			txtfFreq.setText(nf.format(0));
			txtfStart.setText(nf.format(0));
			txtfEnd.setText(nf.format(0));
		
		} else if (sf instanceof HarmonicFunction) {
			HarmonicFunction function = (HarmonicFunction) sf;
			cmbFunction.setSelectedIndex(1);
			txtfAmpl.setText(nf.format(function.getAmplitude()));
			txtfPeriod.setText(nf.format(function.getPeriod()));
			txtfPhaseAng.setText(nf.format(function.getPhaseAngle()));
			txtfDurat.setText(nf.format(0));
			txtfEndAmpl.setText(nf.format(0));
			txtfFreq.setText(nf.format(function.getFrequency()));
			txtfStart.setText(nf.format(0));
			txtfEnd.setText(nf.format(0));
		
		} else if (sf instanceof RampFunction) {
			RampFunction function = (RampFunction) sf;
			cmbFunction.setSelectedIndex(2);
			txtfAmpl.setText(nf.format(function.getAmplitude()));
			txtfPeriod.setText(nf.format(function.getPeriod()));
			txtfPhaseAng.setText(nf.format(function.getPhaseAngle()));
			txtfDurat.setText(nf.format(function.getDuration()));
			txtfEndAmpl.setText(nf.format(function.getEndAmplitude()));
			txtfFreq.setText(nf.format(0));
			txtfStart.setText(nf.format(0));
			txtfEnd.setText(nf.format(0));
		}
//		} else if (sf instanceof StepFunction) {
//			StepFunction function = (StepFunction) sf;
//			cmb_Function.setSelectedIndex(3);
//			txtf_ampl.setText(nf.format(function.getAmplitude()));
//			txtf_period.setText(nf.format(function.getPeriod()));
//			txtf_phaseAng.setText(nf.format(function.getPhaseAngle()));
//			txtf_durat.setText(nf.format(0));
//			txtf_endAmpl.setText(nf.format(0));
//			txtf_freq.setText(nf.format(0));
//		}
	}

// ****************************************************************************

	/** Applies the changes to the current load case. */
	private void modifyLoadCase() {
		loadCase.setIsIncremental(chkIncr.isSelected());

		switch (cmbFunction.getSelectedIndex()) {
			case 0: // ConstantFunction
				ConstantFunction function1 = new ConstantFunction();
				function1.setLabel(bundle.getString("dlgLoading_msg25"));
				function1.setAmplitude(ampl);
				function1.setPeriod(period);
				function1.setPhaseAngle(phaseAng);
				function1.setStart(start);
				function1.setEnd(end);
				loadCase.setScalarFunction(function1);
				break;
			case 1: // HarmonicFunction
				HarmonicFunction function2 = new HarmonicFunction();
				function2.setLabel(bundle.getString("dlgLoading_msg26"));
				function2.setAmplitude(ampl);
				function2.setPeriod(period);
				function2.setPhaseAngle(phaseAng);
				function2.setFrequency(freq);
				function2.setStart(start);
				function2.setEnd(end);
				loadCase.setScalarFunction(function2);
				break;
			case 2: // RampFunction
				RampFunction function3 = new RampFunction();
				function3.setLabel(bundle.getString("dlgLoading_msg27"));
				function3.setAmplitude(ampl);
				function3.setPeriod(period);
				function3.setPhaseAngle(phaseAng);
				function3.setDuration(durat);
				function3.setEndAmplitude(endAmpl);
				function3.setStart(start);
				function3.setEnd(end);
				loadCase.setScalarFunction(function3);
				break;
//			case 3: // StepFunction
//			{
//				StepFunction function = new StepFunction();
//				function.setLabel(bundle.getString("dlgLoading_msg28"));
//				function.setAmplitude(ampl);
//				function.setPeriod(period);
//				function.setPhaseAngle(phaseAng);
//				loadCase.setScalarFunction(function);
//				break;
//			}
			default:
				break;
		}
	}

// ****************************************************************************
}
