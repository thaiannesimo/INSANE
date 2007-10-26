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
import br.ufmg.dees.insane.util.scalarFunction.StepFunction;

/** This class represents a dialog to modify the load case.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 18/10/2007
 * @version 18/10/2007
 */
public class ModifyLoadCaseDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int option_Button = CANCEL_OPTION;
    private JButton btn_Cancel;
    private JButton btn_Ok;

    private JTextField txtf_ampl;
    private JTextField txtf_durat;
    private JTextField txtf_endAmpl;
    private JTextField txtf_freq;
    private JTextField txtf_period;
    private JTextField txtf_phaseAng;
    private JTextField txtf_CombName;
    
    private JCheckBox chk_incr;
    
    private JComboBox cmb_Function;
    public double ampl, durat, endAmpl, freq, period, phaseAng;

    private InsaneInterface frame;
    private int w;
    private Container container;
	private NumberFormat nf;
    private ResourceBundle bundle;
    private MeshLoadCombination loadComb;
    private MeshLoadCase loadCase;

		
//	****************************************************************************  	
    
    public ModifyLoadCaseDialog(JDialog owner, InsaneInterface parent, 
    		 MeshLoadCombination loadComb, MeshLoadCase loadCase)
	{
    	this.frame = parent;
    	this.loadComb = loadComb;
    	this.loadCase = loadCase;
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
    	this. w = 350;
    	init();
    	this.setTitle(bundle.getString("dlgLoading_msg38"));
    	this.setDimensionComponent(this, new Dimension(w,430));
    	this.setLocation(owner.getX() + owner.getWidth() + 5, owner.getY());
        this.setResizable(false);
        this.setModal(true);
        this.validate();
        this.setAlwaysOnTop(true);
        this.setVisible(true);
	}
    
//	****************************************************************************     
    
    /** Initializes the components of the dialog. */
    public void init()
    {    	
        nf = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
  		nf.setMaximumFractionDigits(3);
  		nf.setMinimumFractionDigits(3);

        //----------------------------------------------------------------------
        
        container = getContentPane();
        container.add(BorderLayout.NORTH, getMainPanel());
        container.add(BorderLayout.SOUTH, getPanelButtons());
	} 
    
//  ****************************************************************************  
    
    private JPanel getMainPanel()
    {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
	    this.setDimensionComponent(mainPanel, new Dimension(w,360));
	    
	    mainPanel.add(getCombNamePanel());
	    mainPanel.add(getScalarFuncionPanel());
	    
	    return mainPanel;
    }
    
//  ****************************************************************************     
    
    /** Initializes the components of the dialog. */
    public JPanel getCombNamePanel()
    {   
        Dimension dimPanel 		= new Dimension(w,90);
        Dimension dimTxtFields 	= new Dimension(w-30,25);
        
        JPanel combNamePanel = new JPanel();
        combNamePanel.setLayout(new BoxLayout(combNamePanel, BoxLayout.Y_AXIS));
        combNamePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLoading_msg23")));
        this.setDimensionComponent(combNamePanel, dimPanel);
        
        txtf_CombName = new JTextField(loadComb.getLabel());
        this.setDimensionComponent(txtf_CombName, dimTxtFields);
        
        JLabel space = new JLabel();
        this.setDimensionComponent(space, new Dimension(10, 10));
        
        JTextField txtf_LCaseName = new JTextField(bundle.getString("dlgLoading_msg21") + ": " + loadCase.getLabel());
        txtf_LCaseName.setEditable(false);
        this.setDimensionComponent(txtf_LCaseName, dimTxtFields);
        
        combNamePanel.add(txtf_CombName);
        combNamePanel.add(space);
        combNamePanel.add(txtf_LCaseName);
        
    	return combNamePanel;
    }
        
//  ****************************************************************************  
    
    /** Return the tab Forces. */
    private JPanel getScalarFuncionPanel()
    {
    	Dimension dimPanelC1   = new Dimension(230,270);
    	Dimension dim_lbl      = new Dimension(220,25);
    	
    	Dimension dimPanelC2   = new Dimension(100,270);
    	Dimension dim_txtf     = new Dimension(90,25);
    	Dimension dimComboBox  = new Dimension(90,25);
    	
        JPanel scalarFuncionPanel = new JPanel();
        scalarFuncionPanel.setLayout(new BoxLayout(scalarFuncionPanel, BoxLayout.X_AXIS));
        scalarFuncionPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLoading_msg35")));
	    this.setDimensionComponent(scalarFuncionPanel, new Dimension(w,270));
	    
	    JLabel lbl_functionType = new JLabel(bundle.getString("dlgLoading_msg24"));
        this.setDimensionComponent(lbl_functionType, dim_lbl);
        
	    cmb_Function = new JComboBox();
	    cmb_Function.addItem(bundle.getString("dlgLoading_msg25"));
	    cmb_Function.addItem(bundle.getString("dlgLoading_msg26"));
	    cmb_Function.addItem(bundle.getString("dlgLoading_msg27"));
	    cmb_Function.addItem(bundle.getString("dlgLoading_msg28"));
	    cmb_Function.setSelectedIndex(0);
	    cmb_Function.setPreferredSize(dimComboBox);
	    cmb_Function.addActionListener(this);
        
	    JLabel lbl_ampl = new JLabel(bundle.getString("dlgLoading_msg29"));
        this.setDimensionComponent(lbl_ampl, dim_lbl);

        txtf_ampl = new JTextField();
        this.setDimensionComponent(txtf_ampl, dim_txtf);

        JLabel lbl_durat = new JLabel(bundle.getString("dlgLoading_msg30"));
        this.setDimensionComponent(lbl_durat, dim_lbl);

        txtf_durat = new JTextField();
        this.setDimensionComponent(txtf_durat, dim_txtf);

        JLabel lbl_endAmpl = new JLabel(bundle.getString("dlgLoading_msg31"));
        this.setDimensionComponent(lbl_endAmpl, dim_lbl);

        txtf_endAmpl = new JTextField();
        this.setDimensionComponent(txtf_endAmpl, dim_txtf);

        JLabel lbl_freq = new JLabel(bundle.getString("dlgLoading_msg32"));
        this.setDimensionComponent(lbl_freq, dim_lbl);

        txtf_freq = new JTextField();
        this.setDimensionComponent(txtf_freq, dim_txtf);

        JLabel lbl_period = new JLabel(bundle.getString("dlgLoading_msg33"));
        this.setDimensionComponent(lbl_period, dim_lbl);

        txtf_period = new JTextField();
        this.setDimensionComponent(txtf_period, dim_txtf);

        JLabel lbl_phaseAng = new JLabel(bundle.getString("dlgLoading_msg34"));
        this.setDimensionComponent(lbl_phaseAng, dim_lbl);

        txtf_phaseAng = new JTextField();
        this.setDimensionComponent(txtf_phaseAng, dim_txtf);

        chk_incr = new JCheckBox(bundle.getString("dlgLoading_msg36"));
        this.setDimensionComponent(chk_incr, new Dimension(210,20));

		FlowLayout flow1;
        flow1 = new FlowLayout();
        flow1.setAlignment(FlowLayout.LEFT);
        flow1.setVgap(5);
        
        JPanel panelC1 = new JPanel();
	    this.setDimensionComponent(panelC1, dimPanelC1);
        panelC1.setLayout(flow1);
        panelC1.add(lbl_functionType);
        panelC1.add(lbl_ampl);
        panelC1.add(lbl_durat);
        panelC1.add(lbl_endAmpl);
        panelC1.add(lbl_freq);
        panelC1.add(lbl_period);
        panelC1.add(lbl_phaseAng);
        panelC1.add(chk_incr);
        
        JPanel panelC2 = new JPanel();
	    this.setDimensionComponent(panelC2, dimPanelC2);
        panelC2.setLayout(flow1);
        panelC2.add(cmb_Function);
        panelC2.add(txtf_ampl);
        panelC2.add(txtf_durat);
        panelC2.add(txtf_endAmpl);
        panelC2.add(txtf_freq);
        panelC2.add(txtf_period);
        panelC2.add(txtf_phaseAng);   
        
        scalarFuncionPanel.add(panelC1);
        scalarFuncionPanel.add(panelC2);
        
        this.enableScalarFunctionFields();
        this.initScalarFunctionFieldsFields();
        
	    return scalarFuncionPanel;
    }
     
//  ****************************************************************************    
    
    private JPanel getPanelButtons()
    {
    	Dimension dimButtons = new Dimension(85,25);
    	
    	btn_Ok = new JButton(bundle.getString("btnOk"));
        this.setDimensionComponent(btn_Ok, dimButtons);
        btn_Ok.addActionListener(this);
        getRootPane().setDefaultButton(btn_Ok);
        
        btn_Cancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btn_Cancel, dimButtons);
        btn_Cancel.addActionListener(this);
    	
	    FlowLayout flow = new FlowLayout();
        flow.setAlignment(FlowLayout.CENTER);
        flow.setHgap(15);
        
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
        panelButtons.setLayout(flow);
        
        panelButtons.add(btn_Ok);
        panelButtons.add(btn_Cancel);
        
    	return panelButtons;
    }    
     
//  ****************************************************************************
    	
    /** Sets the dimensions for the components. */
    private void setDimensionComponent(Component comp, Dimension dim)
    {
    	comp.setSize(dim);
    	comp.setPreferredSize(dim);
    	comp.setMinimumSize(dim);
    	comp.setMaximumSize(dim);
    }       
    	
//  ****************************************************************************
        
    /** Returns the option_button. */
    public int getOptionButton()
    {
    	return this.option_Button;
    }     

//  ****************************************************************************

    /** The actionPerformed method. */
    public void actionPerformed(ActionEvent e) {

    	if (e.getSource() == btn_Ok)
    	{
    		try
    		{		
    			ampl     = Double.valueOf(this.txtf_ampl.getText());
    			durat    = Double.valueOf(this.txtf_durat.getText());
    			endAmpl  = Double.valueOf(this.txtf_endAmpl.getText());
    			freq     = Double.valueOf(this.txtf_freq.getText());
    			period   = Double.valueOf(this.txtf_period.getText());
    			phaseAng = Double.valueOf(this.txtf_phaseAng.getText());
    			
    			loadComb.setLabel(txtf_CombName.getText());
    			
    			this.modifyLoadCase();
    			
        		this.option_Button = OK_OPTION;
        		this.setVisible(false);
    		}
    		catch (Exception ex) 
    		{
    			Toolkit.getDefaultToolkit().beep();
    			this.setVisible(false);
    		}
    	}
    	else if (e.getSource() == cmb_Function)
    	{ 
    		enableScalarFunctionFields(); 
    	}
    	else
    	{
    		this.option_Button = CANCEL_OPTION;
    		this.setVisible(false);
    		this.dispose();
    	}  
    } 
    
//	****************************************************************************   
   
    private void enableScalarFunctionFields()
    {
		switch (cmb_Function.getSelectedIndex())
		{
			case 0: // ConstantFunction
			{
    			txtf_ampl.setEnabled(true);
    			txtf_period.setEnabled(true);
    			txtf_phaseAng.setEnabled(true);
    			txtf_durat.setEnabled(false);
    			txtf_endAmpl.setEnabled(false);
    			txtf_freq.setEnabled(false);
				break;
			}
			case 1: // HarmonicFunction
			{
    			txtf_ampl.setEnabled(true);
    			txtf_period.setEnabled(true);
    			txtf_phaseAng.setEnabled(true);
    			txtf_durat.setEnabled(false);
    			txtf_endAmpl.setEnabled(false);
    			txtf_freq.setEnabled(true);
				break;
			}
			case 2: // RampFunction
			{
    			txtf_ampl.setEnabled(true);
    			txtf_period.setEnabled(true);
    			txtf_phaseAng.setEnabled(true);
    			txtf_durat.setEnabled(true);
    			txtf_endAmpl.setEnabled(true);
    			txtf_freq.setEnabled(false);
				break;
			}
			case 3: // StepFunction
			{
    			txtf_ampl.setEnabled(true);
    			txtf_period.setEnabled(true);
    			txtf_phaseAng.setEnabled(true);
    			txtf_durat.setEnabled(false);
    			txtf_endAmpl.setEnabled(false);
    			txtf_freq.setEnabled(false);
				break;
			}
		}
    }

//	**************************************************************************** 
    
    /** Initializes the fields at Scalar Function panel. */
    private void initScalarFunctionFieldsFields()
    {
        ScalarFunction sf = loadCase.getScalarFunction();
        chk_incr.setSelected(loadCase.isIncremental());
        
        if (sf instanceof ConstantFunction) 
        { 
        	ConstantFunction function = (ConstantFunction)sf;
        	cmb_Function.setSelectedIndex(0);
			txtf_ampl.setText(nf.format(function.getAmplitude()));
			txtf_period.setText(nf.format(function.getPeriod()));
			txtf_phaseAng.setText(nf.format(function.getPhaseAngle()));
			txtf_durat.setText(nf.format(0));
			txtf_endAmpl.setText(nf.format(0));
			txtf_freq.setText(nf.format(0));
        }
        else if (sf instanceof HarmonicFunction) 
        { 
        	HarmonicFunction function = (HarmonicFunction)sf;
        	cmb_Function.setSelectedIndex(1);
			txtf_ampl.setText(nf.format(function.getAmplitude()));
			txtf_period.setText(nf.format(function.getPeriod()));
			txtf_phaseAng.setText(nf.format(function.getPhaseAngle()));
			txtf_durat.setText(nf.format(0));
			txtf_endAmpl.setText(nf.format(0));
			txtf_freq.setText(nf.format(function.getFrequency()));
        }
        else if (sf instanceof RampFunction) 
		{ 
        	RampFunction function = (RampFunction)sf;
        	cmb_Function.setSelectedIndex(2);
			txtf_ampl.setText(nf.format(function.getAmplitude()));
			txtf_period.setText(nf.format(function.getPeriod()));
			txtf_phaseAng.setText(nf.format(function.getPhaseAngle()));
			txtf_durat.setText(nf.format(function.getDuration()));
			txtf_endAmpl.setText(nf.format(function.getEndAmplitude()));
			txtf_freq.setText(nf.format(0));
        }
        else if (sf instanceof StepFunction) 
		{ 
        	StepFunction function = (StepFunction)sf;
        	cmb_Function.setSelectedIndex(3);
			txtf_ampl.setText(nf.format(function.getAmplitude()));
			txtf_period.setText(nf.format(function.getPeriod()));
			txtf_phaseAng.setText(nf.format(function.getPhaseAngle()));
			txtf_durat.setText(nf.format(0));
			txtf_endAmpl.setText(nf.format(0));
			txtf_freq.setText(nf.format(0));
        }        
    }

    
//	****************************************************************************    
    
    /** Applies the changes to the current load case. */
    private void modifyLoadCase()
    {
		loadCase.setIsIncremental(chk_incr.isSelected());

		switch (cmb_Function.getSelectedIndex())
		{
			case 0: // ConstantFunction
			{
				ConstantFunction function = new ConstantFunction();
				function.setAmplitude(ampl);
				function.setPeriod(period);
				function.setPhaseAngle(phaseAng);
				loadCase.setScalarFunction(function);
				break;
			}
			case 1: // HarmonicFunction
			{
				HarmonicFunction function = new HarmonicFunction();
				function.setAmplitude(ampl);
				function.setPeriod(period);
				function.setPhaseAngle(phaseAng);
				function.setFrequency(freq);
				loadCase.setScalarFunction(function);
				break;
			}
			case 2: // RampFunction
			{
				RampFunction function = new RampFunction();
				function.setAmplitude(ampl);
				function.setPeriod(period);
				function.setPhaseAngle(phaseAng);
				function.setDuration(durat);
				function.setEndAmplitude(endAmpl);
				loadCase.setScalarFunction(function);
				break;
			}
			case 3: // StepFunction
			{
				StepFunction function = new StepFunction();
				function.setAmplitude(ampl);
				function.setPeriod(period);
				function.setPhaseAngle(phaseAng);
				loadCase.setScalarFunction(function);
				break;
			}
		}
    }
    
//	****************************************************************************
    
    /** The main method to test this dialog. */
    public static void main(String[]args)
    {
    	new ModifyLoadCaseDialog(null, null, null, null);
    }    
    	
//  ****************************************************************************
}
