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
import br.ufmg.dees.insane.util.scalarFunction.StepFunction;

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
	private JDialog 			owner;
	private JTextField			txtfampl;
	private JTextField			txtfdurat;
	private JTextField			txtfendAmpl;
	private JTextField			txtffreq;
	private JTextField			txtfperiod;
	private JTextField			txtfphaseAng;
	private JTextField			txtfCombName;

	private JCheckBox			chkincr;

	private JComboBox			cmbFunction;

	private InsaneInterface		frame;
	private int					w;
	private Container			container;
	private NumberFormat		nf;
	private ResourceBundle		bundle;
	private LoadCombination	loadComb;
	private LoadCase		loadCase;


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
		this.owner = owner;
	}

	/** Initializes the components of the dialog. */
	public void init() {
		nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(3);

		// ----------------------------------------------------------------------

		container = getContentPane();
		container.add(BorderLayout.NORTH, getMainPanel());
		container.add(BorderLayout.SOUTH, getPanelButtons());
		
		this.setTitle(bundle.getString("dlgLoading_msg38"));
		this.setDimensionComponent(this, new Dimension(w, 430));
		this.setLocation(owner.getX() + owner.getWidth() + 5, owner.getY());
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		this.setAlwaysOnTop(true);
		this.setVisible(true);
	}

	/** 
	 * Return the main panel.
	 * @return mainPanel The main panel
	 */
	private JPanel getMainPanel() {
		JPanel mainPanel = new JPanel();
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
		this.setDimensionComponent(mainPanel, new Dimension(w, 360));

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
		txtfCombName.setEditable(false);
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
		Dimension dimPanelC1 = new Dimension(230, 270);
		Dimension dimlbl = new Dimension(220, 25);

		Dimension dimPanelC2 = new Dimension(100, 270);
		Dimension dimtxtf = new Dimension(90, 25);
		Dimension dimComboBox = new Dimension(90, 25);

		JPanel scalarFuncionPanel = new JPanel();
		scalarFuncionPanel.setLayout(new BoxLayout(scalarFuncionPanel, BoxLayout.X_AXIS));
		scalarFuncionPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLoading_msg35")));
		this.setDimensionComponent(scalarFuncionPanel, new Dimension(w, 270));

		JLabel lblfunctionType = new JLabel(bundle.getString("dlgLoading_msg24"));
		this.setDimensionComponent(lblfunctionType, dimlbl);

		cmbFunction = new JComboBox();
		cmbFunction.setEditable(false);
		cmbFunction.setEnabled(false);
		cmbFunction.addItem(bundle.getString("dlgLoading_msg25"));
		cmbFunction.addItem(bundle.getString("dlgLoading_msg26"));
		cmbFunction.addItem(bundle.getString("dlgLoading_msg27"));
		cmbFunction.addItem(bundle.getString("dlgLoading_msg28"));
		cmbFunction.setSelectedIndex(0);
		cmbFunction.setPreferredSize(dimComboBox);
		cmbFunction.addActionListener(this);

		JLabel lblampl = new JLabel(bundle.getString("dlgLoading_msg29"));
		this.setDimensionComponent(lblampl, dimlbl);

		txtfampl = new JTextField();
		txtfampl.setEditable(false);
		this.setDimensionComponent(txtfampl, dimtxtf);

		JLabel lbldurat = new JLabel(bundle.getString("dlgLoading_msg30"));
		this.setDimensionComponent(lbldurat, dimlbl);

		txtfdurat = new JTextField();
		txtfdurat.setEditable(false);
		this.setDimensionComponent(txtfdurat, dimtxtf);

		JLabel lblendAmpl = new JLabel(bundle.getString("dlgLoading_msg31"));
		this.setDimensionComponent(lblendAmpl, dimlbl);

		txtfendAmpl = new JTextField();
		txtfendAmpl.setEditable(false);
		this.setDimensionComponent(txtfendAmpl, dimtxtf);

		JLabel lblfreq = new JLabel(bundle.getString("dlgLoading_msg32"));
		this.setDimensionComponent(lblfreq, dimlbl);

		txtffreq = new JTextField();
		txtffreq.setEditable(false);
		this.setDimensionComponent(txtffreq, dimtxtf);

		JLabel lblperiod = new JLabel(bundle.getString("dlgLoading_msg33"));
		this.setDimensionComponent(lblperiod, dimlbl);

		txtfperiod = new JTextField();
		txtfperiod.setEditable(false);
		this.setDimensionComponent(txtfperiod, dimtxtf);

		JLabel lblphaseAng = new JLabel(bundle.getString("dlgLoading_msg34"));
		this.setDimensionComponent(lblphaseAng, dimlbl);

		txtfphaseAng = new JTextField();
		txtfphaseAng.setEditable(false);
		this.setDimensionComponent(txtfphaseAng, dimtxtf);

		chkincr = new JCheckBox(bundle.getString("dlgLoading_msg36"));
		chkincr.setEnabled(false);
		this.setDimensionComponent(chkincr, new Dimension(210, 20));

		FlowLayout flow1;
		flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.LEFT);
		flow1.setVgap(5);

		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);
		panelC1.setLayout(flow1);
		panelC1.add(lblfunctionType);
		panelC1.add(lblampl);
		panelC1.add(lbldurat);
		panelC1.add(lblendAmpl);
		panelC1.add(lblfreq);
		panelC1.add(lblperiod);
		panelC1.add(lblphaseAng);
		panelC1.add(chkincr);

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

		scalarFuncionPanel.add(panelC1);
		scalarFuncionPanel.add(panelC2);

		this.enableScalarFunctionFields();
		this.initScalarFunctionFieldsFields();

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
	@Override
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
				break;
			case 1: // HarmonicFunction
				txtfampl.setEnabled(true);
				txtfperiod.setEnabled(true);
				txtfphaseAng.setEnabled(true);
				txtfdurat.setEnabled(false);
				txtfendAmpl.setEnabled(false);
				txtffreq.setEnabled(true);
				break;
			case 2: // RampFunction
				txtfampl.setEnabled(true);
				txtfperiod.setEnabled(true);
				txtfphaseAng.setEnabled(true);
				txtfdurat.setEnabled(true);
				txtfendAmpl.setEnabled(true);
				txtffreq.setEnabled(false);
				break;
			case 3: // StepFunction
				txtfampl.setEnabled(true);
				txtfperiod.setEnabled(true);
				txtfphaseAng.setEnabled(true);
				txtfdurat.setEnabled(false);
				txtfendAmpl.setEnabled(false);
				txtffreq.setEnabled(false);
				break;
			default:
				break;
		}
	}

	/** Initializes the fields at Scalar Function panel. */
	private void initScalarFunctionFieldsFields() {
		ScalarFunction sf = loadCase.getScalarFunction();
		chkincr.setSelected(loadCase.isIncremental());

		if (sf instanceof ConstantFunction) {
			ConstantFunction function = (ConstantFunction) sf;
			cmbFunction.setSelectedIndex(0);
			txtfampl.setText(nf.format(function.getAmplitude()));
			txtfperiod.setText(nf.format(function.getPeriod()));
			txtfphaseAng.setText(nf.format(function.getPhaseAngle()));
			txtfdurat.setText(nf.format(0));
			txtfendAmpl.setText(nf.format(0));
			txtffreq.setText(nf.format(0));
		} else if (sf instanceof HarmonicFunction) {
			HarmonicFunction function = (HarmonicFunction) sf;
			cmbFunction.setSelectedIndex(1);
			txtfampl.setText(nf.format(function.getAmplitude()));
			txtfperiod.setText(nf.format(function.getPeriod()));
			txtfphaseAng.setText(nf.format(function.getPhaseAngle()));
			txtfdurat.setText(nf.format(0));
			txtfendAmpl.setText(nf.format(0));
			txtffreq.setText(nf.format(function.getFrequency()));
		} else if (sf instanceof RampFunction) {
			RampFunction function = (RampFunction) sf;
			cmbFunction.setSelectedIndex(2);
			txtfampl.setText(nf.format(function.getAmplitude()));
			txtfperiod.setText(nf.format(function.getPeriod()));
			txtfphaseAng.setText(nf.format(function.getPhaseAngle()));
			txtfdurat.setText(nf.format(function.getDuration()));
			txtfendAmpl.setText(nf.format(function.getEndAmplitude()));
			txtffreq.setText(nf.format(0));
		} else if (sf instanceof StepFunction) {
			StepFunction function = (StepFunction) sf;
			cmbFunction.setSelectedIndex(3);
			txtfampl.setText(nf.format(function.getAmplitude()));
			txtfperiod.setText(nf.format(function.getPeriod()));
			txtfphaseAng.setText(nf.format(function.getPhaseAngle()));
			txtfdurat.setText(nf.format(0));
			txtfendAmpl.setText(nf.format(0));
			txtffreq.setText(nf.format(0));
		}
	}
}
