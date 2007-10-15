package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.load.Loading;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;

/** This class represents a dialog to set a cross section in a FEM Model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 24/09/2007
 * @version 27/09/2007
 */
public class ModelLoadingListDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private JButton Btn_Close;
    private JButton btn_Add, btn_Remove;
    
    private JTextField txtf_LoadingName;
    private JList listPanel;
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    private int w;
    private Container container;
	private NumberFormat nf;
    private ResourceBundle bundle;
	private FemModel femModel;
	private int loadingIndex;
	
    private JComboBox cmb_LoadType;

	
//	****************************************************************************  	
    
    public ModelLoadingListDialog(InternalInterfaceMesh parent)
	{
    	this.intFrame = parent;
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.femModel = intFrame.getController().getMeshModel().getFemModel();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	
    	// >>> Remover depois    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", getLocale());
    	
    	this.w = 400;
    	init();
    	this.setTitle(bundle.getString("dlgLoading_msg0"));
    	this.setDimensionComponent(this, new Dimension(w,360)); 
    	this.setLocationRelativeTo(frame); 
    	
    	// >>> Remover depois    this.setLocationRelativeTo(null);
        
    	this.setResizable(false);
        this.setModal(true);
        this.validate();
        this.setVisible(true);
	}
    
//	****************************************************************************     
    
    /** Initializes the components of the dialog. */
    public void init()
    {    	
        nf = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
  		nf.setMaximumFractionDigits(3);
  		nf.setMinimumFractionDigits(3);
  			
        container = getContentPane();
        container.add(BorderLayout.NORTH,  getLoadingPanel());
        container.add(BorderLayout.SOUTH,  getButtonsPanel());
	} 
    

//  ****************************************************************************  
    
    /** Return the tab Restraints. */
    private JPanel getLoadingPanel()
    {
        JPanel loadingPanel = new JPanel();
	    this.setDimensionComponent(loadingPanel, new Dimension(w,230));
	    loadingPanel.setLayout(new BoxLayout(loadingPanel, BoxLayout.Y_AXIS));
	    loadingPanel.add(getLoadPanel1());
        loadingPanel.add(getLoadPanel2());

    	return loadingPanel;
    }    
    
//  ****************************************************************************
    
    private JPanel getLoadPanel1()
    {
    	Dimension dimLoadingPanel1  = new Dimension(w, 60);
    	Dimension dimComboBox       = new Dimension(110, 25);
    	Dimension dimName           = new Dimension(230, 25);

    	JPanel loadingPanel1 = new JPanel();
    	loadingPanel1.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 5));
    	loadingPanel1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLoading_msg1")));
  		this.setDimensionComponent(loadingPanel1, dimLoadingPanel1);
  		
  		cmb_LoadType = new JComboBox();
  		cmb_LoadType.addItem(bundle.getString("dlgLoading_msg5"));  // Nenhum
  		cmb_LoadType.addItem(bundle.getString("dlgLoading_msg6"));  // Peso Próprio
  		cmb_LoadType.addItem(bundle.getString("dlgLoading_msg7"));  // Permanente
  		cmb_LoadType.addItem(bundle.getString("dlgLoading_msg8"));  // Sobrecarga
  		cmb_LoadType.addItem(bundle.getString("dlgLoading_msg9"));  // Vento
  		cmb_LoadType.addItem(bundle.getString("dlgLoading_msg10")); // Dinámico
  		cmb_LoadType.addItem(bundle.getString("dlgLoading_msg11")); // Sismo
  		cmb_LoadType.addItem(bundle.getString("dlgLoading_msg12")); // Neve
  		cmb_LoadType.addItem(bundle.getString("dlgLoading_msg13")); // Outro
  		cmb_LoadType.setPreferredSize(dimComboBox);
  		cmb_LoadType.setSelectedIndex(0);
  		cmb_LoadType.addActionListener(this);

  		txtf_LoadingName = new JTextField();
  		this.setDimensionComponent(txtf_LoadingName, dimName);

  		loadingPanel1.add(cmb_LoadType);
  		loadingPanel1.add(txtf_LoadingName);

  		return loadingPanel1;
    }      
    
//  ****************************************************************************
    
    private JPanel getLoadPanel2()
    {
    	Dimension dimLoadingPanel2 = new Dimension(w, 160);
    	Dimension dimScrollPanel   = new Dimension(w-30, 130);
    	
    	JPanel loadingPanel2 = new JPanel();
    	loadingPanel2.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    	loadingPanel2.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLoading_msg2")));
  		this.setDimensionComponent(loadingPanel2, dimLoadingPanel2);
    		
    	listPanel = new JList(updateLoadingList());
    	listPanel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    	listPanel.setSelectedIndex(0);
    	listPanel.setVisibleRowCount(10);
    	listPanel.setFixedCellHeight(20);
    	listPanel.setAutoscrolls(true);
    	listPanel.addListSelectionListener(
                new ListSelectionListener() {
             	   public void valueChanged(ListSelectionEvent e) {

 						if(listPanel.getSelectedValues().length!=0)
 					    {
 							loadingIndex = listPanel.getSelectedIndex();
 						}
 					}
 				});
  		
  		JScrollPane scrollPanel = new JScrollPane(listPanel);
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
  		this.setDimensionComponent(scrollPanel, dimScrollPanel);

  		loadingPanel2.add(scrollPanel);
    	
  		return loadingPanel2;
    }
    
//  ****************************************************************************    
    
    private JPanel getButtonsPanel()
    {
        JPanel panelButtons = new JPanel();
        panelButtons.setLayout(new BoxLayout(panelButtons, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelButtons, new Dimension(w,100));
  
        //----------------------------------------------------------------------
    	Dimension dimButtons  = new Dimension(100, 25);

    	btn_Add = new JButton(bundle.getString("btnAdd"));
        this.setDimensionComponent(btn_Add, dimButtons);
        btn_Add.addActionListener(this);
        
    	btn_Remove = new JButton(bundle.getString("btnRemove"));
        this.setDimensionComponent(btn_Remove, dimButtons);
        btn_Remove.addActionListener(this);
           
    	JPanel panelButtons1 = new JPanel();
    	panelButtons1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLoading_msg3")));
    	panelButtons1.setLayout(new FlowLayout(FlowLayout.CENTER, 15 , 0));
	    this.setDimensionComponent(panelButtons1, new Dimension(w, 60));

	    panelButtons1.add(btn_Add);
	    panelButtons1.add(btn_Remove);
	   
    	//----------------------------------------------------------------------

        Btn_Close = new JButton(bundle.getString("btnClose"));
        this.setDimensionComponent(Btn_Close, dimButtons);
        Btn_Close.addActionListener(this);
        getRootPane().setDefaultButton(Btn_Close);
    	        
        JPanel panelButtons2 = new JPanel();
	    this.setDimensionComponent(panelButtons2, new Dimension(w, 35));
        panelButtons2.setLayout(new FlowLayout(FlowLayout.CENTER, 15 , 5));

        panelButtons2.add(Btn_Close);
        
        //----------------------------------------------------------------------
        
        panelButtons.add(panelButtons1);
        panelButtons.add(panelButtons2);
        
    	return panelButtons;
    }  
    
//  ****************************************************************************  
    
    /** Updates the name of the loadings. */
    private String[] updateLoadingList()
    {    	    	
    	ArrayList<Loading> loadingList = femModel.getLoadingList();
    	
    	int nL = loadingList.size();
    	String[] loadsName = new String[nL];

    	for(int i=0; i<nL; i++)
    	{ 
    		loadsName[i] = loadingList.get(i).getLabel();
    	}
           
         return loadsName;
   }      
    
//	****************************************************************************
    
    /** Adds a new cross section to a FEM Model*/
    private void addLoading()
    {
    	Loading newLoading = new Loading();
    	
    	String label = this.txtf_LoadingName.getText();
    	newLoading.setLabel(label);
    	
    	femModel.getLoadingList().add(newLoading);
    	
		listPanel.setListData(this.updateLoadingList());
		listPanel.repaint();
		listPanel.setSelectedValue(loadingIndex, true);
		loadingIndex = listPanel.getSelectedIndex();
    }
    
//	****************************************************************************
    
    /** Removes a cross section from a FEM Model*/
    private void removeLoading()
    {
		if(listPanel.getSelectedValues().length != 0)
		{
			String loadingLabel = femModel.getLoadingList().get(loadingIndex).getLabel();
			
			int value;
			value = JOptionPane.showConfirmDialog(this,
				bundle.getString("dlgLoading_msg4") + loadingLabel,
				bundle.getString("dlgAlertMsg1"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
			if (value == JOptionPane.YES_OPTION)
			{
				femModel.getLoadingList().remove(loadingIndex);
				listPanel.setListData(this.updateLoadingList());
				listPanel.repaint();
				listPanel.setSelectedIndex(0);
			}
		}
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

    /** The actionPerformed method. */
    public void actionPerformed(ActionEvent e) {

    	if (e.getSource() == this.cmb_LoadType)
    	{
    		if (cmb_LoadType.getSelectedIndex() == 0)
    			{ txtf_LoadingName.setText(""); }
    	    else
    	    	{ txtf_LoadingName.setText(cmb_LoadType.getSelectedItem().toString()); }
    	}
    	else if (e.getSource() == btn_Add)      { this.addLoading(); }
    	else if (e.getSource() == btn_Remove)   { this.removeLoading(); }
    	else 
    	{ 
    		this.setVisible(false);
    		this.dispose();
    	}  
    } 
    
//	****************************************************************************
    
    /** The main method to test this dialog. */
    public static void main(String[]args)
    {
    	new ModelLoadingListDialog(null);
    }    
    	
//  ****************************************************************************
}
