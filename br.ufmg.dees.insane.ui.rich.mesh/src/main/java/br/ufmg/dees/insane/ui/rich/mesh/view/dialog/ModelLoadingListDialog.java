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
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCase;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoadCombination;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.util.scalarFunction.ConstantFunction;
import br.ufmg.dees.insane.util.scalarFunction.HarmonicFunction;
import br.ufmg.dees.insane.util.scalarFunction.RampFunction;
import br.ufmg.dees.insane.util.scalarFunction.ScalarFunction;
import br.ufmg.dees.insane.util.scalarFunction.StepFunction;

/** This class represents a dialog to set loading/combination to a FEM Model.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 12/10/2007
 * @version 19/10/2007
 */
public class ModelLoadingListDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private JButton Btn_Close;
    private JButton btn_AddLoading, btn_RemoveLoading;
    private JButton btn_AddComb, btn_RemoveComb, btn_ModifyComb;
    private JTextField txtf_LoadingName;
    private JList loadingList, combinationList; 
    private InternalInterfaceMesh intFrame;
    private InsaneInterface frame;
    private int w;
    private Container container;
	private NumberFormat nf;
    private ResourceBundle bundle;
	private MeshPrepModel meshModel;
	private int loadingIndex = 0;
	private int combIndex = 0;
	private int loadCaseIndex = 0;
    private JComboBox cmb_LoadType;
    private JTable tableLoadCase;
    private DTableModel loadCaseTabModel;
    private String[] columnName;

//	****************************************************************************  	
    
    public ModelLoadingListDialog(InternalInterfaceMesh parent)
	{
    	this.intFrame = parent;
    	this.frame = (InsaneInterface)intFrame.getOwner();
    	this.meshModel = intFrame.getController().getMeshModel();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
    	this.w = 400;
    	this.setTitle(bundle.getString("dlgLoading_msg0"));
    	this.setDimensionComponent(this, new Dimension(w,560)); 
    	init();
    	this.setLocationRelativeTo(frame); 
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
        container.add(BorderLayout.NORTH,  getMainPanel());
        container.add(BorderLayout.SOUTH,  getButtonsPanel());
	}
    
//  ****************************************************************************  
    
    /** Return the main panel. */
    private JPanel getMainPanel()
    {
        JPanel mainPanel = new JPanel();
	    this.setDimensionComponent(mainPanel, new Dimension(w,490));
	    mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
	    
	    mainPanel.add(getLoadingPanel());
	    mainPanel.add(getCombinationPanel());
	    mainPanel.add(getLoadCasePanel());

    	return mainPanel;
    }      
    

//  ****************************************************************************  
    
    /** Return the loading panel. */
    private JPanel getLoadingPanel()
    {
        JPanel loadingPanel = new JPanel();
	    this.setDimensionComponent(loadingPanel, new Dimension(w,190));
	    loadingPanel.setLayout(new BoxLayout(loadingPanel, BoxLayout.Y_AXIS));
    	loadingPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLoading_msg1")));
	    loadingPanel.add(getLoadingPanel1());
        loadingPanel.add(getLoadingPanel2());

    	return loadingPanel;
    }    
    
//  ****************************************************************************
    
    private JPanel getLoadingPanel1()
    {
    	Dimension dimLoadingPanel1    = new Dimension(w, 40);
    	Dimension dimLoadingComboBox  = new Dimension(140, 25);
    	Dimension dimLoadingName      = new Dimension(220, 25);

    	JPanel loadingPanel1 = new JPanel();
    	loadingPanel1.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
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
  		cmb_LoadType.setPreferredSize(dimLoadingComboBox);
  		cmb_LoadType.setSelectedIndex(0);
  		cmb_LoadType.addActionListener(this);

  		txtf_LoadingName = new JTextField(bundle.getString("dlgLoading_msg5"));
  		this.setDimensionComponent(txtf_LoadingName, dimLoadingName);

  		loadingPanel1.add(cmb_LoadType);
  		loadingPanel1.add(txtf_LoadingName);

  		return loadingPanel1;
    }      
    
//  ****************************************************************************
    
    private JPanel getLoadingPanel2()
    {
    	Dimension dimLoadingPanel2        = new Dimension(w, 120);
    	
    	Dimension dimLoadingPanel2a       = new Dimension(260, 120);
    	Dimension dimLoadingScrollPanel   = new Dimension(260, 120);
    	
    	Dimension dimLoadingPanel2b       = new Dimension(100, 120);
    	Dimension dimLoadingButtons       = new Dimension(100, 25);
    	
    	JPanel loadingPanel2 = new JPanel();
    	loadingPanel2.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
  		this.setDimensionComponent(loadingPanel2, dimLoadingPanel2);
  		
  		//----------------------------------------------------------------------
  		
    	JPanel panel2a = new JPanel();
    	panel2a.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
  		this.setDimensionComponent(panel2a, dimLoadingPanel2a);
    		
  		loadingList = new JList(updateLoadingList());
    	loadingList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    	loadingList.setSelectedIndex(0);
    	loadingList.setVisibleRowCount(10);
    	loadingList.setFixedCellHeight(20);
    	loadingList.setAutoscrolls(true);
    	loadingList.addListSelectionListener(
                new ListSelectionListener() {
             	   public void valueChanged(ListSelectionEvent e) {

 						if(loadingList.getSelectedValues().length!=0)
 					    {
 							loadingIndex = loadingList.getSelectedIndex();
 						}
 					}
 				});
  		
  		JScrollPane scrollPanel = new JScrollPane(loadingList);
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
  		this.setDimensionComponent(scrollPanel, dimLoadingScrollPanel);

  		panel2a.add(scrollPanel);
  		
  		//----------------------------------------------------------------------
  		
    	JPanel panel2b = new JPanel();
    	panel2b.setLayout(new BoxLayout(panel2b, BoxLayout.Y_AXIS));
  		this.setDimensionComponent(panel2b, dimLoadingPanel2b);
  		
    	btn_AddLoading = new JButton(bundle.getString("btnAdd"));
        this.setDimensionComponent(btn_AddLoading, dimLoadingButtons);
        btn_AddLoading.addActionListener(this);
        
    	btn_RemoveLoading = new JButton(bundle.getString("btnRemove"));
        this.setDimensionComponent(btn_RemoveLoading, dimLoadingButtons);
        btn_RemoveLoading.addActionListener(this);
                   
        panel2b.add(btn_AddLoading);
        panel2b.add(this.includeSpace());
        panel2b.add(btn_RemoveLoading);
        
        
        if (meshModel.getLoadingList().isEmpty())
    	{ 
        	btn_RemoveLoading.setEnabled(false); 
        }
        else
    	{ 
        	btn_RemoveLoading.setEnabled(true);
        }
  		
  		//----------------------------------------------------------------------
  		
        loadingPanel2.add(panel2a);
  		loadingPanel2.add(panel2b);
    	
  		return loadingPanel2;
    }
     
//  ****************************************************************************
    
    /** Return the combination panel. */
    private JPanel getCombinationPanel()
    {
    	Dimension dimCombPanel1       = new Dimension(w, 150);
    	
    	Dimension dimCombPanel1a      = new Dimension(260, 120);
    	Dimension dimCombScrollPanel  = new Dimension(260, 120);
    	
    	Dimension dimCombPanel1b      = new Dimension(100, 120);
    	Dimension dimCombButtons      = new Dimension(100, 25);
    	
    	JPanel combinationPanel = new JPanel();
    	combinationPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
    	combinationPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLoading_msg14")));
  		this.setDimensionComponent(combinationPanel, dimCombPanel1);
  		
  		//----------------------------------------------------------------------
  		
    	JPanel combPanel1a = new JPanel();
    	combPanel1a.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
  		this.setDimensionComponent(combPanel1a, dimCombPanel1a);
    		
    	combinationList = new JList(updateCombinationList());
  		combinationList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
  		combinationList.setSelectedIndex(0);
  		combinationList.setVisibleRowCount(10);
  		combinationList.setFixedCellHeight(20);
  		combinationList.setAutoscrolls(true);
  		combinationList.addListSelectionListener(
                new ListSelectionListener() {
             	   public void valueChanged(ListSelectionEvent e) {

 						if(combinationList.getSelectedValues().length!=0)
 					    {
 							combIndex = combinationList.getSelectedIndex();
 							updateLoadCaseTable();
 						}
 					}
 				});

  		JScrollPane scrollPanel = new JScrollPane(combinationList);
  		
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
  		this.setDimensionComponent(scrollPanel, dimCombScrollPanel);

  		combPanel1a.add(scrollPanel);
  		
  		//----------------------------------------------------------------------
  		
    	JPanel combPanel1b = new JPanel();
    	combPanel1b.setLayout(new BoxLayout(combPanel1b, BoxLayout.Y_AXIS));
  		this.setDimensionComponent(combPanel1b, dimCombPanel1b);
  		
    	btn_AddComb = new JButton(bundle.getString("btnAdd..."));
        this.setDimensionComponent(btn_AddComb, dimCombButtons);
        btn_AddComb.addActionListener(this);
        
    	btn_RemoveComb = new JButton(bundle.getString("btnRemove..."));
        this.setDimensionComponent(btn_RemoveComb, dimCombButtons);
        btn_RemoveComb.addActionListener(this);
        
    	btn_ModifyComb = new JButton(bundle.getString("btnModify"));
        this.setDimensionComponent(btn_ModifyComb, dimCombButtons);
        btn_ModifyComb.addActionListener(this);
             
        combPanel1b.add(btn_AddComb);
        combPanel1b.add(this.includeSpace());
        combPanel1b.add(btn_ModifyComb);
        combPanel1b.add(this.includeSpace());
        combPanel1b.add(btn_RemoveComb);
        
        if (meshModel.getLoadingList().isEmpty())
    	{
        	btn_AddComb.setEnabled(false);
        	btn_RemoveComb.setEnabled(false);
        	btn_ModifyComb.setEnabled(false);
    	}
        else
        {
        	btn_AddComb.setEnabled(true);
        }
        
        if (meshModel.getLoadCombinationsList().isEmpty())
    	{ 
            btn_RemoveComb.setEnabled(false);
            btn_ModifyComb.setEnabled(false); 
        }
        else
    	{ 
            btn_RemoveComb.setEnabled(true);
            btn_ModifyComb.setEnabled(true);
        }
  		
  		//----------------------------------------------------------------------
  		
        combinationPanel.add(combPanel1a);
  		combinationPanel.add(combPanel1b);
    	
  		return combinationPanel;
    }
    
//  ****************************************************************************
    
    /** Return the combination panel. */
    private JPanel getLoadCasePanel()
    {
    	Dimension dimLoadCasePanel1       = new Dimension(w, 150);
    	
    	Dimension dimLoadCasePanel1a      = new Dimension(w-20, 120);
    	Dimension dimLoadCaseScrollPanel  = new Dimension(w-20, 120);
    	Dimension dimTable                = new Dimension(w-45, 120);
    		
    	JPanel loadCasePanel = new JPanel();
    	loadCasePanel.setLayout(new BoxLayout(loadCasePanel, BoxLayout.Y_AXIS));
    	loadCasePanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgLoading_msg20")));
  		this.setDimensionComponent(loadCasePanel, dimLoadCasePanel1);
  		
  		//----------------------------------------------------------------------
  		
    	JPanel combPanel1a = new JPanel();
    	combPanel1a.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
  		this.setDimensionComponent(combPanel1a, dimLoadCasePanel1a);

  		Object[][] cells = new Object[0][5];
  		columnName = new String[5];
  		columnName[0] = "N";
  		columnName[1] = bundle.getString("dlgLoading_msg1");
  		columnName[2] = "Ampl";
  		columnName[3] = "Inc";
  		columnName[4] = "Func";

  		loadCaseTabModel = new DTableModel(0, 5);
  		loadCaseTabModel.setDataVector(cells, columnName);
  		
  		tableLoadCase = new JTable(loadCaseTabModel);
  		tableLoadCase.setVisible(true);
  		tableLoadCase.setRowHeight(20);
  		tableLoadCase.setRowSelectionAllowed(true);
  		tableLoadCase.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
  		
  		tableLoadCase.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
            	modifyLoadCase();
            }
      });
  		
  		this.setTableColumnsSize();
  		this.setDimensionComponent(tableLoadCase, dimTable);
  		
  		JScrollPane scrollPanel = new JScrollPane(tableLoadCase);
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setAutoscrolls(true);
  		this.setDimensionComponent(scrollPanel, dimLoadCaseScrollPanel);

  		combPanel1a.add(scrollPanel);
  		
  		this.updateLoadCaseTable();

        loadCasePanel.add(combPanel1a);

  		return loadCasePanel;
    }  
    
//  ****************************************************************************    
    
    private JPanel getButtonsPanel()
    {
    	Dimension dimButtons  = new Dimension(100, 25);
    	
        Btn_Close = new JButton(bundle.getString("btnClose"));
        this.setDimensionComponent(Btn_Close, dimButtons);
        Btn_Close.addActionListener(this);
        getRootPane().setDefaultButton(Btn_Close);
    	        
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
	    panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 0 , 5));
        panelButtons.add(Btn_Close);
        
    	return panelButtons;
    }      
 
//  ****************************************************************************  
    
    /** Updates the name of the loadings. */
    private String[] updateLoadingList()
    {    	    	
    	ArrayList<MeshLoading> loadingList = meshModel.getLoadingList();

    	int nL = loadingList.size();
    	String[] loadsName = new String[nL];
    	
    	for(int i=0; i<nL; i++)
    	{ 
    		loadsName[i] = loadingList.get(i).getLabel();
    	}

    	 return loadsName;
   } 
    
//  ****************************************************************************  
    
    /** Updates the name of the combinations. */
    private String[] updateCombinationList()
    {    	    	
    	ArrayList<MeshLoadCombination> combList = meshModel.getLoadCombinationsList();
    	
    	int nc = combList.size();
    	String[] combNames = new String[nc];

    	for(int i=0; i<nc; i++)
    	{ 
    		combNames[i] = combList.get(i).getLabel();
    	}
           
         return combNames;
   }
    
//  ****************************************************************************  
    
    /** Updates the name of the load cases by combination. */
    private void updateLoadCaseTable()
    { 
    	if (!meshModel.getLoadCombinationsList().isEmpty())
	    {
    		MeshLoadCombination currentComb = meshModel.getLoadCombinationsList().get(this.combIndex);
	    	int nlc = currentComb.getNumberOfLoadCases();
	  		Object[][] cells = new Object[nlc][5];
	    	
	    	for (int i=0; i<nlc; i++)
	    	{
	    		MeshLoadCase loadCase = currentComb.getLoadCasesList().get(i);

		    	ScalarFunction sf = loadCase.getScalarFunction();
		    	String sfName = bundle.getString("dlgLoading_msg25");
		        
		    	if (sf instanceof ConstantFunction) 
		        	{ sfName = bundle.getString("dlgLoading_msg25"); }
		        else if (sf instanceof HarmonicFunction) 
		        	{ sfName = bundle.getString("dlgLoading_msg26"); }
		        else if (sf instanceof RampFunction) 
					{ sfName = bundle.getString("dlgLoading_msg27"); }
		        else if (sf instanceof StepFunction) 
					{ sfName = bundle.getString("dlgLoading_msg28"); }  

		  		cells[i][0] = i + 1;
		  		cells[i][1] = loadCase.getLabel();
		  		cells[i][2] = sf.getAmplitude();
		  		cells[i][3] = loadCase.isIncremental();
		  		cells[i][4] = sfName;
	    	}
	  		loadCaseTabModel = new DTableModel(nlc, 5);
	  		loadCaseTabModel.setDataVector(cells, columnName);
	  		tableLoadCase.setModel(loadCaseTabModel);
	  		this.setTableColumnsSize();
	    	tableLoadCase.repaint();
	    }
    	else
    	{
    		Object[][] cells = new Object[0][5];
	  		loadCaseTabModel = new DTableModel(0, 5);
	  		loadCaseTabModel.setDataVector(cells, columnName);
	  		tableLoadCase.setModel(loadCaseTabModel);
	  		this.setTableColumnsSize();
	    	tableLoadCase.repaint();
    	}
    }

//	****************************************************************************
    
    /** Adds a new loading to a FEM Model*/
    private void addLoading()
    {
    	String label = this.txtf_LoadingName.getText();
    	
    	if (!label.equalsIgnoreCase(bundle.getString("dlgLoading_msg5")))
    	{
    		MeshLoading newLoading = new MeshLoading();
	    	newLoading.setLabel(label);

	    	meshModel.getLoadingList().add(newLoading);
	    	
			loadingList.setListData(this.updateLoadingList());
			loadingList.repaint();
			loadingList.setSelectedValue(loadingIndex, true);
			loadingIndex = loadingList.getSelectedIndex();
			
			btn_RemoveLoading.setEnabled(true);
			btn_AddComb.setEnabled(true);
    	}
    	else
    	{
			String msg = bundle.getString("dlgLoading_msg37");
			frame.getStatusBar().addText(msg);
			JOptionPane.showMessageDialog(this, msg,
	        	    bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
    	}
    }
    
//	****************************************************************************
    
    /** Removes a loading from the FEM Model*/
    private void removeLoading()
    {
		if(loadingList.getSelectedValues().length != 0)
		{
			String loadingLabel = meshModel.getLoadingList().get(loadingIndex).getLabel();
			
			int value;
			value = JOptionPane.showConfirmDialog(this,
				bundle.getString("dlgLoading_msg4") + loadingLabel,
				bundle.getString("dlgAlertMsg1"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
			if (value == JOptionPane.YES_OPTION)
			{
				meshModel.getLoadingList().remove(loadingIndex);
				intFrame.getController().getMeshModel().update();
				loadingList.setListData(this.updateLoadingList());
				loadingList.repaint();
				loadingList.setSelectedIndex(0);
				
				ArrayList<MeshLoadCombination> loadCombList = meshModel.getLoadCombinationsList();
				if (!loadCombList.isEmpty())
				{
					for (int i=0; i<loadCombList.size(); i++)
					{
						combIndex = i;
						MeshLoadCombination loadComb = loadCombList.get(i);
						MeshLoadCase lc = loadComb.getLoadCase(loadingLabel);
						loadComb.getLoadCasesList().remove(lc);
						this.updateLoadCaseTable();
					} 	
				}
			}
			
			if (meshModel.getLoadingList().isEmpty())
			{
				this.btn_RemoveLoading.setEnabled(false);
				this.btn_AddComb.setEnabled(false);
				this.btn_ModifyComb.setEnabled(false);
				this.btn_RemoveComb.setEnabled(false);
				
				meshModel.getLoadCombinationsList().clear();
				
				combinationList.setListData(this.updateCombinationList());
				combinationList.repaint();
				this.updateLoadCaseTable();
			}
		}
    }    
        
//	****************************************************************************
    
    /** Adds a new combination to a FEM Model*/
    private void addCombination()
    {
    	ArrayList<MeshLoadCombination> combList = meshModel.getLoadCombinationsList();
    	
    	ArrayList<String> labelList = new ArrayList<String>();
    	for (int i=0; i<combList.size(); i++)
    	{
    		labelList.add(combList.get(i).getLabel());
    	}
    		
    	AddCombinationDialog dlg = new AddCombinationDialog(frame, meshModel, labelList, null);
    	
		if (dlg.getOptionButton() == 0)
		{
			combinationList.setListData(this.updateCombinationList());
			combinationList.repaint();
			combinationList.setSelectedIndex(0);
			combinationList.setSelectedValue(dlg.getLoadCombName(), true);
			combIndex = combinationList.getSelectedIndex();
			
			this.btn_ModifyComb.setEnabled(true);
			this.btn_RemoveComb.setEnabled(true);
		}
    }    
    
//	****************************************************************************
    
    /** Removes a combination from the FEM Model*/
    private void removeCombination()
    {
		if(combinationList.getSelectedValues().length != 0)
		{
			String loadingLabel = meshModel.getLoadCombinationsList().get(combIndex).getLabel();
			
			int value;
			value = JOptionPane.showConfirmDialog(this,
				bundle.getString("dlgLoading_msg19") + loadingLabel,
				bundle.getString("dlgAlertMsg1"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
			if (value == JOptionPane.YES_OPTION)
			{
				meshModel.getLoadCombinationsList().remove(combIndex);
				combinationList.setListData(this.updateCombinationList());
				combinationList.repaint();
				combinationList.setSelectedIndex(0);
				this.updateLoadCaseTable();
			}
			
			if (meshModel.getLoadCombinationsList().isEmpty())
			{
				this.updateLoadCaseTable();
				this.btn_ModifyComb.setEnabled(false);
				this.btn_RemoveComb.setEnabled(false);
			}
		}
    }
    
//	****************************************************************************
    
    /** Modifies the selected combination.*/
    private void modifyCombination()
    {
    	ArrayList<MeshLoadCombination> combList = meshModel.getLoadCombinationsList();
    	
    	ArrayList<String> labelList = new ArrayList<String>();
    	for (int i=0; i<combList.size(); i++)
    	{
    		labelList.add(combList.get(i).getLabel());
    	}
    		
    	MeshLoadCombination currentComb = meshModel.getLoadCombinationsList().get(combIndex);
    	AddCombinationDialog dlg = new AddCombinationDialog(frame, meshModel, labelList, currentComb);
    	
		if (dlg.getOptionButton() == 0)
		{
			combinationList.setListData(this.updateCombinationList());
			combinationList.repaint();
			combinationList.setSelectedValue(dlg.getLoadCombName(), true);
			combIndex = combinationList.getSelectedIndex();
		}
    } 
    
//	****************************************************************************
    
    /** Modifies the selected load case.*/
    private void modifyLoadCase()
    {	
    	loadCaseIndex = tableLoadCase.getSelectedRow();
    	if (loadCaseIndex >= 0)
    	{
    		MeshLoadCombination currentComb = meshModel.getLoadCombinationsList().get(combIndex);
    		MeshLoadCase currentLoadCase    = currentComb.getLoadCasesList().get(loadCaseIndex);
	    	ModifyLoadCaseDialog dlg = new ModifyLoadCaseDialog(this, frame, currentComb, currentLoadCase);
	    	
			if (dlg.getOptionButton() == 0)
			{
				this.updateLoadCaseTable();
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
    			{ txtf_LoadingName.setText(null); }
    	    else
    	    	{ txtf_LoadingName.setText(cmb_LoadType.getSelectedItem().toString()); }
    	}
    	else if (e.getSource() == btn_AddLoading)      { this.addLoading(); }
    	else if (e.getSource() == btn_RemoveLoading)   { this.removeLoading(); }
    	else if (e.getSource() == btn_AddComb)         { this.addCombination(); }
    	else if (e.getSource() == btn_RemoveComb)      { this.removeCombination(); }
    	else if (e.getSource() == btn_ModifyComb)      { this.modifyCombination(); }
    	else
    	{ 
    		this.setVisible(false);
    		this.dispose();
    	}  
    } 
    
//	****************************************************************************
    
    /** Return a JLabel called space and put it between the buttons. */
    private JLabel includeSpace()
    {
        JLabel space = new JLabel();
        this.setDimensionComponent(space, new Dimension(10, 10));
    	return space;
    }
    
//	****************************************************************************  
    
    /** This class represents a table model. */
    private class DTableModel extends DefaultTableModel {
     	   
     	private static final long serialVersionUID = 1L;

     	public DTableModel(int nRows, int nColumns)
    	{
     		super.setRowCount(nRows);
     		super.setColumnCount(nColumns);
    	}
     	
     	public Class<?> getColumnClass(int c)
     	{
     		Object obj = super.getValueAt(0, c);
     		return obj.getClass();
     	}

     	@Override
     	public boolean isCellEditable(int row, int col) {
     		return false; 
     	}
    } 
    
//	**************************************************************************** 
    
    /** Sets the size of all columns table. */
    private void setTableColumnsSize()
    {
  		tableLoadCase.getColumnModel().getColumn(0).setPreferredWidth(30);
  		tableLoadCase.getColumnModel().getColumn(1).setPreferredWidth(185);
  		tableLoadCase.getColumnModel().getColumn(2).setPreferredWidth(40);
  		tableLoadCase.getColumnModel().getColumn(3).setPreferredWidth(30);
  		tableLoadCase.getColumnModel().getColumn(4).setPreferredWidth(70);
    }
    
//	****************************************************************************
    
    /** The main method to test this dialog. */
    public static void main(String[]args)
    {
    	new ModelLoadingListDialog(null);
    }

//  ****************************************************************************
}
