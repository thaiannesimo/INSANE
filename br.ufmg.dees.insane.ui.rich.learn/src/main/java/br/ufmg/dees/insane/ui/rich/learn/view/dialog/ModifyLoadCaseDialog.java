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

package br.ufmg.dees.insane.ui.rich.learn.view.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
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
import br.ufmg.dees.insane.model.femModel.load.LoadCase;
import br.ufmg.dees.insane.model.femModel.load.LoadCombination;
import br.ufmg.dees.insane.util.scalarFunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarFunction.HarmonicFunction;
import br.ufmg.dees.insane.util.scalarFunction.RampFunction;
import br.ufmg.dees.insane.util.scalarFunction.ScalarFunction;

/**
 * This class represents a dialog to modify the load case.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */
public class ModifyLoadCaseDialog extends JDialog implements ActionListener {

	private static final long	serialVersionUID	= 1L;
	public static final int		OK_OPTION			= 0;
	public static final int		CANCEL_OPTION		= 1;
	private int					optionButton		= CANCEL_OPTION;
	private JButton				btnOk;

	private JTextField			txtfampl;
	private JTextField			txtfdurat;
	private JTextField			txtfendAmpl;
	private JTextField			txtffreq;
	private JTextField			txtfperiod;
	private JTextField			txtfphaseAng;
	private JTextField			txtfstart;
	private JTextField			txtfend;
	private JTextField			txtfCombName;

	private JCheckBox			chkIncr;

	private JComboBox			cmbFunction;

	private InsaneInterface		frame;
	private int					w;
	private Container			container;
	private NumberFormat		nf;
	private ResourceBundle		bundle;
	private LoadCombination		loadComb;
	private LoadCase			loadCase;


	/**
	 * The Constructor method for this class.
	 * @param owner The owner
	 * @param parent The parent
	 * @param loadComb The loadComb
	 * @param loadCase The loadCase
	 */
	public ModifyLoadCaseDialog(JDialog owner, InsaneInterface parent, LoadCombination loadComb, LoadCase loadCase) {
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

	/** Initializes the components of the dialog. */
	public void init() {
		nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(3);

		container = getContentPane();
		container.add(BorderLayout.NORTH, getMainPanel());
		container.add(BorderLayout.SOUTH, getPanelButtons());
	}

	/** 
	 * Return the main panel.
	 * @return mainPanel The main panel
	 */
	private JPanel getMainPanel() {
		JPanel mainPanel = new JPanel();
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
		this.setDimensionComponent(mainPanel, new Dimension(w, 410));

		mainPanel.add(getCombNamePanel());
		mainPanel.add(getScalarFuncionPanel());

		return mainPanel;
	}

	/** 
	 * Return the combination name panel.
	 * @return combNamePanel The combNamePanel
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

	/** 
	 * Return the scalar function panel.
	 * @return scalarFuncionPanel The scalarFuncionPanel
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

		txtfampl = new JTextField();
		this.setDimensionComponent(txtfampl, dimTxtf);

		JLabel lblDurat = new JLabel(bundle.getString("dlgLoading_msg30"));
		this.setDimensionComponent(lblDurat, dimLbl);

		txtfdurat = new JTextField();
		this.setDimensionComponent(txtfdurat, dimTxtf);

		JLabel lblEndAmpl = new JLabel(bundle.getString("dlgLoading_msg31"));
		this.setDimensionComponent(lblEndAmpl, dimLbl);

		txtfendAmpl = new JTextField();
		this.setDimensionComponent(txtfendAmpl, dimTxtf);

		JLabel lblFreq = new JLabel(bundle.getString("dlgLoading_msg32"));
		this.setDimensionComponent(lblFreq, dimLbl);

		txtffreq = new JTextField();
		this.setDimensionComponent(txtffreq, dimTxtf);

		JLabel lblPeriod = new JLabel(bundle.getString("dlgLoading_msg33"));
		this.setDimensionComponent(lblPeriod, dimLbl);

		txtfperiod = new JTextField();
		this.setDimensionComponent(txtfperiod, dimTxtf);

		JLabel lblPhaseAng = new JLabel(bundle.getString("dlgLoading_msg34"));
		this.setDimensionComponent(lblPhaseAng, dimLbl);

		txtfphaseAng = new JTextField();
		this.setDimensionComponent(txtfphaseAng, dimTxtf);

		JLabel lblStart = new JLabel(bundle.getString("dlgLoading_msg40"));
		this.setDimensionComponent(lblStart, dimLbl);

		txtfstart = new JTextField();
		this.setDimensionComponent(txtfstart, dimTxtf);

		JLabel lblEnd = new JLabel(bundle.getString("dlgLoading_msg41"));
		this.setDimensionComponent(lblEnd, dimLbl);

		txtfend = new JTextField();
		this.setDimensionComponent(txtfend, dimTxtf);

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
		panelC2.add(txtfampl);
		panelC2.add(txtfdurat);
		panelC2.add(txtfendAmpl);
		panelC2.add(txtffreq);
		panelC2.add(txtfperiod);
		panelC2.add(txtfphaseAng);
		panelC2.add(txtfstart);
		panelC2.add(txtfend);

		scalarFuncionPanel.add(panelC1);
		scalarFuncionPanel.add(panelC2);

		this.enableScalarFunctionFields();
		this.initScalarFunctionFields();

		return scalarFuncionPanel;
	}

	/** 
	 * Return the tab Forces.
	 * @return panelButtons The panelButtons
	 */
	private JPanel getPanelButtons() {
		Dimension dimButtons = new Dimension(85, 25);

		btnOk = new JButton(bundle.getString("btnOk"));
		this.setDimensionComponent(btnOk, dimButtons);
		btnOk.addActionListener(this);
		getRootPane().setDefaultButton(btnOk);

		FlowLayout flow = new FlowLayout();
		flow.setAlignment(FlowLayout.CENTER);
		flow.setHgap(15);

		JPanel panelButtons = new JPanel();
		this.setDimensionComponent(panelButtons, new Dimension(w, 35));
		panelButtons.setLayout(flow);

		panelButtons.add(btnOk);

		return panelButtons;
	}

	/** 
	 * Sets the dimensions for the components.
	 * @param comp The comp
	 * @param dim The dim
	 */
	private void setDimensionComponent(Component comp, Dimension dim) {
		comp.setSize(dim);
		comp.setPreferredSize(dim);
		comp.setMinimumSize(dim);
		comp.setMaximumSize(dim);
	}

	/** 
	 * Returns the option_button.
	 * @return optionButton
	 */
	public int getOptionButton() {
		return this.optionButton;
	}

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			this.optionButton = CANCEL_OPTION;
			this.setVisible(false);
			this.dispose();
		}
	}

	/**
	 * The method that enabels the scalar function fields.
	 */
	private void enableScalarFunctionFields() {
		switch (cmbFunction.getSelectedIndex()) {
		case 0: // ConstantFunction
			txtfampl.setEnabled(true);
			txtfperiod.setEnabled(true);
			txtfphaseAng.setEnabled(true);
			txtfdurat.setEnabled(false);
			txtfendAmpl.setEnabled(false);
			txtffreq.setEnabled(false);
			txtfstart.setEnabled(true);
			txtfend.setEnabled(true);
			break;
		case 1: // HarmonicFunction
			txtfampl.setEnabled(true);
			txtfperiod.setEnabled(true);
			txtfphaseAng.setEnabled(true);
			txtfdurat.setEnabled(false);
			txtfendAmpl.setEnabled(false);
			txtffreq.setEnabled(true);
			txtfstart.setEnabled(true);
			txtfend.setEnabled(true);
			break;
		case 2: // RampFunction
			txtfampl.setEnabled(true);
			txtfperiod.setEnabled(true);
			txtfphaseAng.setEnabled(true);
			txtfdurat.setEnabled(true);
			txtfendAmpl.setEnabled(true);
			txtffreq.setEnabled(false);
			txtfstart.setEnabled(true);
			txtfend.setEnabled(true);
			break;
		default:
			break;
//		case 3: // StepFunction
//		{
//		txtf_ampl.setEnabled(true);
//		txtf_period.setEnabled(true);
//		txtf_phaseAng.setEnabled(true);
//		txtf_durat.setEnabled(false);
//		txtf_endAmpl.setEnabled(false);
//		txtf_freq.setEnabled(false);
//		break;
//		}
		}
	}

	/** Initializes the fields at Scalar Function panel. */
	private void initScalarFunctionFields() {
		ScalarFunction sf = loadCase.getScalarFunction();
		chkIncr.setSelected(loadCase.isIncremental());

		if (sf instanceof ConstantFunction) {
			ConstantFunction function = (ConstantFunction) sf;
			cmbFunction.setSelectedIndex(0);
			txtfampl.setText(nf.format(function.getAmplitude()));
			txtfperiod.setText(nf.format(function.getPeriod()));
			txtfphaseAng.setText(nf.format(function.getPhaseAngle()));
			txtfdurat.setText(nf.format(0));
			txtfendAmpl.setText(nf.format(0));
			txtffreq.setText(nf.format(0));
			txtfstart.setText(nf.format(0));
			txtfend.setText(nf.format(0));

		} else if (sf instanceof HarmonicFunction) {
			HarmonicFunction function = (HarmonicFunction) sf;
			cmbFunction.setSelectedIndex(1);
			txtfampl.setText(nf.format(function.getAmplitude()));
			txtfperiod.setText(nf.format(function.getPeriod()));
			txtfphaseAng.setText(nf.format(function.getPhaseAngle()));
			txtfdurat.setText(nf.format(0));
			txtfendAmpl.setText(nf.format(0));
			txtffreq.setText(nf.format(function.getFrequency()));
			txtfstart.setText(nf.format(0));
			txtfend.setText(nf.format(0));

		} else if (sf instanceof RampFunction) {
			RampFunction function = (RampFunction) sf;
			cmbFunction.setSelectedIndex(2);
			txtfampl.setText(nf.format(function.getAmplitude()));
			txtfperiod.setText(nf.format(function.getPeriod()));
			txtfphaseAng.setText(nf.format(function.getPhaseAngle()));
			txtfdurat.setText(nf.format(function.getDuration()));
			txtfendAmpl.setText(nf.format(function.getEndAmplitude()));
			txtffreq.setText(nf.format(0));
			txtfstart.setText(nf.format(0));
			txtfend.setText(nf.format(0));
		}
//		} else if (sf instanceof StepFunction) {
//		StepFunction function = (StepFunction) sf;
//		cmb_Function.setSelectedIndex(3);
//		txtf_ampl.setText(nf.format(function.getAmplitude()));
//		txtf_period.setText(nf.format(function.getPeriod()));
//		txtf_phaseAng.setText(nf.format(function.getPhaseAngle()));
//		txtf_durat.setText(nf.format(0));
//		txtf_endAmpl.setText(nf.format(0));
//		txtf_freq.setText(nf.format(0));
//		}
	}
}
