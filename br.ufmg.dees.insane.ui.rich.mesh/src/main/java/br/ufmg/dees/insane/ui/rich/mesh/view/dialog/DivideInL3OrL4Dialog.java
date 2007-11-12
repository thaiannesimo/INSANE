package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

import br.ufmg.dees.insane.commons.view.InternalInterface;

/**
 * This class represents a dialog to choose the type of element (L3 or L4).
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 08/11/2007
 * @version 08/11/2007
 */
public class DivideInL3OrL4Dialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;

	private JPanel panelMain = null;
	private JPanel panelButtons = null;

	private JButton btnOk = null;
	private JButton btnCancel = null;
	private int option_Button = CANCEL_OPTION;

	private JRadioButton rdbL3, rdbL4;

	private int nParts;
	
	private InternalInterface intFrame;
	
	private ResourceBundle bundle;

//  ****************************************************************************	
	
	/** The default constructor. */
	public DivideInL3OrL4Dialog(InternalInterface parent)
	{
		this.intFrame = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		initialize();
	}

	/**
	 * This method initializes this
	 * 
	 * @return void
	 */
	private void initialize() {
		this.setResizable(false);
		this.setSize(new Dimension(210, 120));
		this.setLocation(new Point(0, 0));
		this.setModal(true);
		this.setTitle(bundle.getString("dlgL3OrL4_msg1"));
		this.setMaximumSize(new Dimension(210, 120));
		this.setPreferredSize(new Dimension(210, 120));
		this.setMinimumSize(new Dimension(210, 120));
		this.setContentPane(getPanelMain());
		this.setLocationRelativeTo(intFrame);
		this.validate();
		this.setVisible(true);
		this.setAlwaysOnTop(true);
	}

	/**
	 * This method initializes panelMain
	 * 
	 * @return javax.swing.JPanel
	 */
	private JPanel getPanelMain() {
		if (panelMain == null) {
			panelMain = new JPanel();
			panelMain.setPreferredSize(new Dimension(150, 150));
			panelMain.setLayout(new BorderLayout());
			panelMain.add(getPanelFeatures(), BorderLayout.CENTER);
			panelMain.add(getPanelButtons(), BorderLayout.SOUTH);
		}
		return panelMain;
	}

	/**
	 * This method initializes panelButtons	
	 * 	
	 * @return javax.swing.JPanel	
	 */
	private JPanel getPanelButtons() {
		if (panelButtons == null) {
			FlowLayout flowLayout = new FlowLayout();
			flowLayout.setHgap(15);
			panelButtons = new JPanel();
			panelButtons.setLayout(flowLayout);
			panelButtons.setPreferredSize(new Dimension(150, 35));
			panelButtons.add(getBtnOk(), null);
			panelButtons.add(getBtnCancel(), null);
		}
		return panelButtons;
	}

	/**
	 * This method initializes btnOk	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnOk() {
		if (btnOk == null) {
			btnOk = new JButton();
			btnOk.setPreferredSize(new Dimension(85, 25));
			btnOk.setText(bundle.getString("btnOk"));
			btnOk.addActionListener(this);
	        getRootPane().setDefaultButton(btnOk);
		}
		return btnOk;
	}

	/**
	 * This method initializes btnCancel	
	 * 	
	 * @return javax.swing.JButton	
	 */
	private JButton getBtnCancel() {
		if (btnCancel == null) {
			btnCancel = new JButton();
			btnCancel.setPreferredSize(new Dimension(85, 25));
			btnCancel.setText(bundle.getString("btnCancel"));
			btnCancel.addActionListener(this);
		}
		return btnCancel;
	}

	/**
	 * This method initializes panelFeatures	
	 * 	
	 * @return javax.swing.JPanel	
	 */
	private JPanel getPanelFeatures()
	{
		JPanel panelFeatures = new JPanel();
		panelFeatures.setPreferredSize(new Dimension(150, 120));
		panelFeatures.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgL3OrL4_msg2")));
		panelFeatures.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));

		rdbL3 = new JRadioButton(bundle.getString("dlgL3OrL4_msg3"));			
		rdbL3.setSelected(true);
		rdbL4 = new JRadioButton(bundle.getString("dlgL3OrL4_msg4"));

		ButtonGroup btn_grupo = new ButtonGroup();
		btn_grupo.add(rdbL3);
		btn_grupo.add(rdbL4);

		panelFeatures.add(rdbL3);
		panelFeatures.add(rdbL4);
		
		return panelFeatures;
	}


//  ****************************************************************************	
    
	public void actionPerformed(ActionEvent e) {
        
        if(e.getSource() == btnOk)
        {
            if (rdbL3.isSelected())
            	{ nParts = 2; }
            else  
            	{ nParts = 3; }
    			
    		this.option_Button = OK_OPTION;
    		this.setVisible(false);
        }
        else
        {
        	this.option_Button = CANCEL_OPTION;
        	this.nParts = 0;
        	this.setVisible(false);
        }
    }
	
//	****************************************************************************
	
	/** Return the button (Ok or Cancel) that was pressed. */
    public int getOptionButton()
    {
    	return this.option_Button;
    }   	
	
//  ****************************************************************************	
	
	/** Return the number of divisions. */
	public int getNumDivisions()
	{
		return this.nParts;
	}	

//  ****************************************************************************
}// end of this class
