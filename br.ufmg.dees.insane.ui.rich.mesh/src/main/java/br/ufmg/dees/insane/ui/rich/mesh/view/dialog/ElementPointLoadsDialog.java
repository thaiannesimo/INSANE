package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.ImageIcon;
import javax.swing.JButton;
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
import javax.swing.table.TableColumnModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.element.MeshElement;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshPointLoad;
import br.ufmg.dees.insane.model.prep.mesh.node.MeshNode;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/** This class represents a dialog to set point loads at elements.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 27/10/2007
 * @version 27/10/2007
 */
public class ElementPointLoadsDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int option_Button = CANCEL_OPTION;
    private JButton btn_Close, btn_Apply, btn_ClearLoads, btn_CalcCoords;
    private JButton btn_AddPointLoad, btn_RemovePointLoad;
    private JList loadingList; 

    public double Fx, Fy, Fz, Mx, My, Mz;
    public double x, y, z;

    private InternalInterfaceMesh intFrame;
    private int w;
    private Container container;
	private NumberFormat nf;
    private ResourceBundle bundle;
	private MeshPrepModel meshModel;
	private MeshElement firstElem;
	private MeshPrepController controller;
	private ArrayList<MeshElement> elementList;
	private String AnalysisType;
	private int loadingIndex = 0;
	private double dist;
	private int vRef = 1;
	
    private JTable tablePointLoads;
    private DTableModel tableModel;
    private String[] columnName;
    
//	****************************************************************************  	
    
    public ElementPointLoadsDialog(InternalInterfaceMesh parent, ArrayList<MeshElement> elementList)
	{
    	this.intFrame = parent;
    	this.elementList = elementList;
    	this.firstElem = elementList.get(0);
    	this.meshModel = intFrame.getController().getMeshModel();
    	this.AnalysisType = meshModel.getGlobalAnalysisModel().getLabel();
    	this.controller = (MeshPrepController)this.intFrame.getController();
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this. w = 635;
    	init();
    	this.setDimensionComponent(this, new Dimension(w,350));
    	this.setLocationRelativeTo((InsaneInterface)intFrame.getOwner()); 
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
  		
    	String anType = "";
    	if (AnalysisType.equals("Beam"))
    	{
    		anType = bundle.getString("dlgAnalysis_msg1");
    	}
    	else if (AnalysisType.equals("PlaneFrame"))
    	{
    		anType = bundle.getString("dlgAnalysis_msg2");
    	}
    	else if (AnalysisType.equals("PlaneTruss"))
    	{
    		anType = bundle.getString("dlgAnalysis_msg3");
    	}
    	else if (AnalysisType.equals("Grid"))
    	{
    		anType = bundle.getString("dlgAnalysis_msg4");
    	}
    	else if (AnalysisType.equals("SpaceFrame"))
    	{
    		anType = bundle.getString("dlgAnalysis_msg5");
    	}
    	else if (AnalysisType.equals("SpaceTruss"))
    	{
    		anType = bundle.getString("dlgAnalysis_msg6");
    	}
    	this.setTitle(bundle.getString("dlgElPtLoads_msg0") + "  /  " 
    			+ bundle.getString("dlgAnalysis_msg0") + ":  " + anType);
    	
    	
        container = getContentPane();
        container.add(BorderLayout.NORTH, getMainPanel());
        container.add(BorderLayout.SOUTH, getPanelButtons());
	    
        this.updateTable();
	} 
    
//  ****************************************************************************  
    
    private JPanel getMainPanel()
    {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
	    this.setDimensionComponent(mainPanel, new Dimension(w,280));
	    
	    mainPanel.add(getLoadingPanel());
	    mainPanel.add(getPointLoadsPanel());
	    return mainPanel;
    }
    
//  ****************************************************************************
    
    /** Return the loading panel. */
    private JPanel getLoadingPanel()
    {    	
    	Dimension dimLoadingPanel  = new Dimension(w, 120);
    	
    	JPanel loadingPanel = new JPanel();
    	loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
  		this.setDimensionComponent(loadingPanel, dimLoadingPanel);
  		
  		loadingPanel.add(getLoadingColumn2Panel());
  		loadingPanel.add(getLoadingColumn1Panel());
  		
    	return loadingPanel;
    }
 
//  ****************************************************************************
    
    /** Return the loading column 1 panel. */
    private JPanel getLoadingColumn1Panel()
    {
    	Dimension dimLoadingC1Panel1    = new Dimension(340, 120);
    	
    	Dimension dimLoadingC1Panel1a   = new Dimension(200, 90);
    	Dimension dimCombScrollPanel    = new Dimension(200, 90);
    	
    	Dimension dimLoadingC1Panel1b   = new Dimension(100, 90);
    	Dimension dimCombButtons        = new Dimension(100, 25);
    	
    	JPanel loadingColumn1Panel = new JPanel();
    	loadingColumn1Panel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
    	loadingColumn1Panel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgElPtLoads_msg1")));
    	
  		this.setDimensionComponent(loadingColumn1Panel, dimLoadingC1Panel1);
  		
  		//----------------------------------------------------------------------
  		
    	JPanel loadingC1Panel1a = new JPanel();
    	loadingC1Panel1a.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
  		this.setDimensionComponent(loadingC1Panel1a, dimLoadingC1Panel1a);
    		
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
 							updateTable();
 						}
 					}
 				});

  		JScrollPane scrollPanel = new JScrollPane(loadingList);
  		
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
  		this.setDimensionComponent(scrollPanel, dimCombScrollPanel);

  		loadingC1Panel1a.add(scrollPanel);
  		
  		//----------------------------------------------------------------------
  		
    	JPanel loadingC1Panel1b = new JPanel();
    	loadingC1Panel1b.setLayout(new BoxLayout(loadingC1Panel1b, BoxLayout.Y_AXIS));
  		this.setDimensionComponent(loadingC1Panel1b, dimLoadingC1Panel1b);
  		
    	btn_AddPointLoad = new JButton(bundle.getString("btnAdd..."));
        this.setDimensionComponent(btn_AddPointLoad, dimCombButtons);
        btn_AddPointLoad.addActionListener(this);
        
    	btn_RemovePointLoad = new JButton(bundle.getString("btnRemove..."));
        this.setDimensionComponent(btn_RemovePointLoad, dimCombButtons);
        btn_RemovePointLoad.addActionListener(this);
 
        loadingC1Panel1b.add(btn_AddPointLoad);
        loadingC1Panel1b.add(this.includeSpace());
        loadingC1Panel1b.add(btn_RemovePointLoad);
        
        if (meshModel.getLoadingList().isEmpty())
    	{
        	btn_AddPointLoad.setEnabled(false);
        	btn_RemovePointLoad.setEnabled(false);
    	}
        else
        {
        	btn_AddPointLoad.setEnabled(true);
        }
        
  		//----------------------------------------------------------------------
  		
        loadingColumn1Panel.add(loadingC1Panel1a);
  		loadingColumn1Panel.add(loadingC1Panel1b);
    	
  		return loadingColumn1Panel;
    }
    
    
//  ****************************************************************************
    
    /** Return the loading column 2 panel. */
    private JPanel getLoadingColumn2Panel()
    {   
    	Dimension dimPanel    = new Dimension(285, 120);
    	Dimension dimImgPanel = new Dimension(265,90);
    	
    	JPanel loadingColumn2Panel = new JPanel();
    	loadingColumn2Panel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    	loadingColumn2Panel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgElPtLoads_msg3")));
  		this.setDimensionComponent(loadingColumn2Panel, dimPanel);
  		
        JPanel imagePanel = new JPanel();
        imagePanel.setLayout(new GridLayout(1,1,2,2));
        imagePanel.setBorder(BorderFactory.createLoweredBevelBorder());
        imagePanel.setBackground(Color.BLACK);
        this.setDimensionComponent(imagePanel, dimImgPanel);
        imagePanel.add(new JLabel(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ElemPLoad.gif"))));
    	
        loadingColumn2Panel.add(imagePanel);
        
  		return loadingColumn2Panel;
    }    
    
//  ****************************************************************************
    
    /** Return the combination panel. */
    private JPanel getPointLoadsPanel()
    {
    	Dimension dimLoadsPanel   = new Dimension(w, 160);
    	Dimension dimScrollPanel  = new Dimension(w-30, 130);
    	Dimension dimTable        = new Dimension(w-55, 130);
    		
    	JPanel pointLoadsPanel = new JPanel();
    	pointLoadsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    	pointLoadsPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgElPtLoads_msg2")));
  		this.setDimensionComponent(pointLoadsPanel, dimLoadsPanel);
  		
  		Object[][] cells = new Object[0][10];
  		columnName = new String[10];
  		columnName[0] = "P";
  		columnName[1] = "x";
  		columnName[2] = "y";
  		columnName[3] = "z";
  		columnName[4] = "Fx";
  		columnName[5] = "Fy";
  		columnName[6] = "Fz";
  		columnName[7] = "Mx";
  		columnName[8] = "My";
  		columnName[9] = "Mz";

  		tableModel = new DTableModel(0, 10);
  		tableModel.setDataVector(cells, columnName);

  		tablePointLoads = new JTable(tableModel);
  		tablePointLoads.setVisible(true);
  		tablePointLoads.setRowHeight(25);
  		tablePointLoads.setRowSelectionAllowed(true);
  		tablePointLoads.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
  		this.setDimensionComponent(tablePointLoads, dimTable);
  		
  		tablePointLoads.getColumnModel().getColumn(0).setPreferredWidth(40);
  		
  		for (int i=1; i<=3; i++)
    		{ tablePointLoads.getColumnModel().getColumn(i).setPreferredWidth(50); }
        
        for (int i=4; i<=9; i++)
        	{ tablePointLoads.getColumnModel().getColumn(i).setPreferredWidth(65); }
        
//  		TableColumnModel columnModel = tablePointLoads.getColumnModel();
//    	for (int i=1; i<=9; i++)
//        { 
//      		JTextField txtf = new JTextField("");
//        	txtf.setBackground(new Color(255,255,204));
//        	columnModel.getColumn(i).setCellEditor(new DefaultCellEditor(txtf)); 
//        }

  		JScrollPane scrollPanel = new JScrollPane(tablePointLoads);
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setAutoscrolls(true);
  		this.setDimensionComponent(scrollPanel, dimScrollPanel);
        
  		pointLoadsPanel.add(scrollPanel);

  		return pointLoadsPanel;
    }      
           
//  ****************************************************************************    
    
    private JPanel getPanelButtons()
    {
    	Dimension dimButtons = new Dimension(100,25);
    	
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
        panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 3));
        
        btn_CalcCoords = new JButton(bundle.getString("btnCoords..."));
        this.setDimensionComponent(btn_CalcCoords, dimButtons);
        btn_CalcCoords.addActionListener(this);
    	
    	btn_Apply = new JButton(bundle.getString("btnApply"));
        this.setDimensionComponent(btn_Apply, dimButtons);
        btn_Apply.addActionListener(this);
        getRootPane().setDefaultButton(btn_Apply);
        
    	btn_ClearLoads = new JButton(bundle.getString("btnClearLoads..."));
        this.setDimensionComponent(btn_ClearLoads, dimButtons);
        btn_ClearLoads.addActionListener(this);

        btn_Close = new JButton(bundle.getString("btnClose"));
        this.setDimensionComponent(btn_Close, dimButtons);
        btn_Close.addActionListener(this);
        
    	btn_CalcCoords.setEnabled(false);
    	btn_ClearLoads.setEnabled(false);
    	btn_Apply.setEnabled(false);	
        
		panelButtons.add(btn_CalcCoords);
        panelButtons.add(btn_Apply);
        panelButtons.add(btn_ClearLoads);
        panelButtons.add(this.includeSpace());
        panelButtons.add(btn_Close);
        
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

    	if (e.getSource() == btn_Apply)
    	{ 
    		this.applyLoads();
    	}
    	else if (e.getSource() == btn_CalcCoords)        { this.changeLoadCoords(); }
    	else if (e.getSource() == btn_ClearLoads)        { this.clearLoads(); }
    	else if (e.getSource() == btn_AddPointLoad)      { this.addPointLoad(); }
    	else if (e.getSource() == btn_RemovePointLoad)   { this.removePointLoad(); }
    	else
    	{
    		this.option_Button = CANCEL_OPTION;
    		this.setVisible(false);
    		this.dispose();
    	}  
    }
    
//  ****************************************************************************
    
    /** Adds a new line at point load table */
    private void addPointLoad()
    {
    	MeshNode n1 = firstElem.getIncidence().get(0).getNode();
    	MeshNode n2 = firstElem.getIncidence().get(1).getNode();

		double deltaX = n2.getPoint().x - n1.getPoint().x;
		double deltaY = n2.getPoint().y - n1.getPoint().y;
		double deltaZ = n2.getPoint().z - n1.getPoint().z;
		double lenght = n1.getPoint().distance(n2.getPoint());

		double px = deltaX / lenght;
		double py = deltaY / lenght;
		double pz = deltaZ / lenght;
    	
		this.dist = lenght / 2 ;
		double a = px * dist;
		double b = py * dist;
		double c = pz * dist;

		IPoint3d p3d = new IPoint3d(n1.getPoint().x + a, n1.getPoint().y + b, n1.getPoint().z + c);

		double x0 = p3d.getX();
		double y0 = p3d.getY();
		double z0 = p3d.getZ();

		
        // Updates the Table
    	Object[] newLine = new Object[10];
    	newLine[0] = tablePointLoads.getRowCount() + 1;
    	newLine[1] = ""+x0;
    	newLine[2] = ""+y0;
    	newLine[3] = ""+z0;
    	newLine[4] = "0.0";
    	newLine[5] = "0.0";
    	newLine[6] = "0.0";
    	newLine[7] = "0.0";
    	newLine[8] = "0.0";
    	newLine[9] = "0.0";
    	this.tableModel.addRow(newLine);
    	
  		TableColumnModel columnModel = tablePointLoads.getColumnModel();
    	for (int i=1; i<=9; i++)
        { 
      		JTextField txtf = new JTextField("");
        	txtf.setBackground(new Color(255,255,204));
        	columnModel.getColumn(i).setCellEditor(new DefaultCellEditor(txtf)); 
        }
    	
    	
    	// Updates the MeshModel
    	DoublePointValues dpv = new DoublePointValues();
    	for(int j=0; j<6; j++) { dpv.addPointValue(0.0); }
    	
    	MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
        for (int k=0; k<this.elementList.size(); k++)
        {
        	MeshElement elem = elementList.get(k);
        	MeshPointLoad mpl = new MeshPointLoad();
        	mpl.setLoad(dpv);
        	this.updatesLoadCoords(elem, mpl);
        	currentLoading.addPointLoad(elem, mpl);
        }
    	
    	btn_CalcCoords.setEnabled(true);
    	btn_ClearLoads.setEnabled(true);
    	btn_Apply.setEnabled(true);
    }
    
//  ****************************************************************************
    
    /** Removes the point load of the selected line table */
    private void removePointLoad()
    {
    	this.closeCellEditor();
    	
        int sel = tablePointLoads.getSelectedRow();
        
        MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
        
        for (int k=0; k<this.elementList.size(); k++)
        {
        	MeshElement elem = elementList.get(k);
        	ArrayList<MeshPointLoad>  ptLoadlist = currentLoading.getElmPointLoads().get(elem);
            if (!ptLoadlist.isEmpty()) 
            { 
            	ptLoadlist.remove(sel);
            }
        }
        controller.getMeshModel().update();
    	
        tableModel.removeRow(sel);

        for (int k=0; k<tablePointLoads.getRowCount(); k++)
        { 
        	tableModel.setValueAt(k+1, k, 0); 
        }

        if (tablePointLoads.getRowCount() < 0) 
        {
	    	btn_CalcCoords.setEnabled(false);
	    	btn_ClearLoads.setEnabled(false);
	    	btn_Apply.setEnabled(false);
        }
    }
        
//  ****************************************************************************
    
    /** Applies the loads to each loading. */
    private void applyLoads()
    {
    	this.closeCellEditor();
        
        MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
        
        for (int k=0; k<this.elementList.size(); k++)
        {
        	MeshElement elem = elementList.get(k);
            
        	ArrayList<MeshPointLoad> ptLoadlist = currentLoading.getElmPointLoads().get(elem);

    		try 
    		{
    	        for(int i=0; i<ptLoadlist.size(); i++)
    	        {
    	        	MeshPointLoad mpl = ptLoadlist.get(i);
    	
    	        	DoublePointValues dpv = new DoublePointValues();
    	        	for(int j=4; j<=9; j++)
    	        	{
    	        		double value = Double.parseDouble((String)tablePointLoads.getModel().getValueAt(i, j));
    	        		dpv.addPointValue(value);
    	        	}
    	        	mpl.setLoad(dpv);
    	
    	        	this.updatesLoadCoords(elem, mpl);
    	        }
    		}
    		catch (Exception ex) 
    		{
    			Toolkit.getDefaultToolkit().beep();
    			String msg = bundle.getString("dlgAlertMsg2");
    			JOptionPane.showMessageDialog(this, msg,
    					bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
    		}
    		controller.getMeshModel().update();
        }
    }
    
//  ****************************************************************************
    
    /** Clears the loads of each point loads by loading. */
    private void clearLoads()
    {
		int value = JOptionPane.showConfirmDialog(this, bundle.getString("dlgNodalLoads_msg3"),
			bundle.getString("dlgNodalLoads_msg0"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		
		if (value == JOptionPane.YES_OPTION)
		{
	    	MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
	    	
	    	ArrayList<MeshPointLoad> pointloadList = currentLoading.getElmPointLoad(firstElem);
			
	    	if (pointloadList != null)
			{
	        	this.closeCellEditor();
	            
				for(int i=0; i<pointloadList.size(); i++)
				{
					for(int j=4; j<=9; j++)
					{
						tablePointLoads.setValueAt("0.0", i, j);
					}
				}
				this.applyLoads();
			}
		}
    }    
    
//  ****************************************************************************
    
    /** Updates the Point Load Table of this dialog. */
    private void updateTable()
    {
    	if (!meshModel.getLoadingList().isEmpty())
    	{
	    	MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
	    	
	    	ArrayList<MeshPointLoad> pointloadList = currentLoading.getElmPointLoad(firstElem);
			if (pointloadList != null)
			{
		        if (pointloadList.isEmpty()) 
		        {
			    	btn_CalcCoords.setEnabled(false);
			    	btn_ClearLoads.setEnabled(false);
			    	btn_Apply.setEnabled(false);
		        }
		        else
		        {
			    	btn_CalcCoords.setEnabled(true);
			    	btn_ClearLoads.setEnabled(true);
			    	btn_Apply.setEnabled(true);	
		        }
		    	
		    	int npl = pointloadList.size();
		  		Object[][] cells = new Object[npl][10];
		  		
				for(int i=0; i<npl; i++)
				{
					MeshPointLoad mpl = pointloadList.get(i);
					DoublePointValues dpv = mpl.getLoads();
					
					cells[i][0] = i+1;
					cells[i][1] = "" + mpl.getCoord().getX();
					cells[i][2] = "" + mpl.getCoord().getY();
					cells[i][3] = "" + mpl.getCoord().getZ();
					cells[i][4] = "" + dpv.getDoublePointValue().get(0);
					cells[i][5] = "" + dpv.getDoublePointValue().get(1);
					cells[i][6] = "" + dpv.getDoublePointValue().get(2);
					cells[i][7] = "" + dpv.getDoublePointValue().get(3);
					cells[i][8] = "" + dpv.getDoublePointValue().get(4);
					cells[i][9] = "" + dpv.getDoublePointValue().get(5);
				}
		  		tableModel = new DTableModel(npl, 10);
		  		tableModel.setDataVector(cells, columnName);
		  		tablePointLoads.setModel(tableModel);
		  		
		  		TableColumnModel columnModel = tablePointLoads.getColumnModel();
		    	for (int i=1; i<=9; i++)
		        { 
		      		JTextField txtf = new JTextField("");
		        	txtf.setBackground(new Color(255,255,204));
		        	columnModel.getColumn(i).setCellEditor(new DefaultCellEditor(txtf)); 
		        }
		  		tablePointLoads.repaint();
			}
			else
			{
		    	btn_CalcCoords.setEnabled(false);
		    	btn_ClearLoads.setEnabled(false);
		    	btn_Apply.setEnabled(false);
		    	
		  		Object[][] cells = new Object[0][10];
		  		tableModel = new DTableModel(0, 10);
		  		tableModel.setDataVector(cells, columnName);
		  		tablePointLoads.setModel(tableModel);
		  		tablePointLoads.repaint();
			}
    	}
    } 
    
//  ****************************************************************************
    
    /** Calculates the coordinates of each point load. */
    private void updatesLoadCoords(MeshElement elem, MeshPointLoad mpl)
    {
    	MeshNode n1, n2;
    	IPoint3d p3d;

    	n1 = elem.getIncidence().get(0).getNode();
    	n2 = elem.getIncidence().get(1).getNode();

    	double deltaX = n2.getPoint().x - n1.getPoint().x;
    	double deltaY = n2.getPoint().y - n1.getPoint().y;
    	double deltaZ = n2.getPoint().z - n1.getPoint().z;
    	double lenght = n1.getPoint().distance(n2.getPoint());

    	double px = deltaX / lenght;
    	double py = deltaY / lenght;
    	double pz = deltaZ / lenght;

    	double a = px * dist;
    	double b = py * dist;
    	double c = pz * dist;

    	if (vRef == 1)
    	{
    		p3d = new IPoint3d(n1.getPoint().x + a, 
    				n1.getPoint().y + b, n1.getPoint().z + c);
    	}
    	else
    	{
    		p3d = new IPoint3d(n2.getPoint().x + -a, 
    				n2.getPoint().y + -b, n2.getPoint().z + -c);
    	}

    	mpl.setCoord(p3d.getX(), p3d.getY(), p3d.getZ());
    }
    
  
//  ****************************************************************************
    
    /** Calculates the coordinates to the load point. */
    private void changeLoadCoords()
    {	
    	if (tablePointLoads.getSelectedRow() >=0)
    	{
	    	this.closeCellEditor();
	    	
	    	MeshNode n1, n2;
	    	IPoint3d p3d;
	
			n1 = firstElem.getIncidence().get(0).getNode();
			n2 = firstElem.getIncidence().get(1).getNode();
	
			double deltaX = n2.getPoint().x - n1.getPoint().x;
			double deltaY = n2.getPoint().y - n1.getPoint().y;
			double deltaZ = n2.getPoint().z - n1.getPoint().z;
			double lenght = n1.getPoint().distance(n2.getPoint());
	
			double px = deltaX / lenght;
			double py = deltaY / lenght;
			double pz = deltaZ / lenght;
	
			this.intFrame.getView().getDrawingArea().repaint();
	
			ReferencePointDialog dlg = new ReferencePointDialog(intFrame, this);
			
			dlg.setElementLenght(""+lenght);
			dlg.setStartNode(InquiryView.getNodeInfo(n1, bundle));
			dlg.setEndNode(InquiryView.getNodeInfo(n2, bundle));
			dlg.setVisible(true);
	
			if (dlg.getOptionButton() == 0)
			{
				this.dist = dlg.getRelativeDistance();
				double a = px * dist;
				double b = py * dist;
				double c = pz * dist;
	
				this.vRef = dlg.getReferenceNode();
				if (vRef == 1)
				{
					p3d = new IPoint3d(n1.getPoint().x + a, 
							  n1.getPoint().y + b, n1.getPoint().z + c);
				}
				else
				{
					p3d = new IPoint3d(n2.getPoint().x + -a, 
							  n2.getPoint().y + -b, n2.getPoint().z + -c);
				}
				
				// update the table and the model
				int i = tablePointLoads.getSelectedRow();
				tablePointLoads.setValueAt(""+p3d.getX(), i, 1);
				tablePointLoads.setValueAt(""+p3d.getY(), i, 2);
				tablePointLoads.setValueAt(""+p3d.getZ(), i, 3);	
				
//		        MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
//		        ArrayList<MeshPointLoad> ptLoadlist = currentLoading.getElmPointLoads().get(firstElem);
//		        MeshPointLoad mpl = ptLoadlist.get(i);
//		        
//		        double x = Double.parseDouble((String)tablePointLoads.getModel().getValueAt(i, 1));
//	        	double y = Double.parseDouble((String)tablePointLoads.getModel().getValueAt(i, 2));
//	        	double z = Double.parseDouble((String)tablePointLoads.getModel().getValueAt(i, 3));
//	        	mpl.setCoord(x, y, z);
//
//	    		controller.getMeshModel().update();
			}
    	}
    	else
    	{
        	String msg = bundle.getString("dlgElPtLoads_msg4");
        	JOptionPane.showMessageDialog(null, msg,
            	    bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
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
    
    /** Closes the table cell editor. */
    private void closeCellEditor()
    {
      TableColumnModel columnModel = tablePointLoads.getColumnModel();
      for (int i=4; i<=9; i++)
      {
      	columnModel.getColumn(i).getCellEditor().stopCellEditing();
      }
    }
      
//	****************************************************************************  
    
    private class DTableModel extends DefaultTableModel {
  	   
     	private static final long serialVersionUID = 1L;

     	public DTableModel(int nRows, int nColumns)
    	{
     		super.setRowCount(nRows);
     		super.setColumnCount(nColumns);
    	}
     	
     	@Override
     	public boolean isCellEditable(int r, int c) 
     	{
        	if (AnalysisType.equals("Beam"))
        	{
        		// Only Fy, Mz
        		return c==5 || c==9;
        	}
        	else if (AnalysisType.equals("PlaneFrame"))
        	{
        		// Only Fx, Fy, Mz
        		return c==4 || c==5 || c==9;
        	}
        	else if (AnalysisType.equals("PlaneTruss"))
        	{
        		// Only Fx, Fy
        		return c==4 || c==5;
        	}
        	else if (AnalysisType.equals("Grid"))
        	{
        		// Only Fy, Mx, Mz
        		return c==5 || c==7 || c==9;
        	}
        	else if (AnalysisType.equals("SpaceFrame"))
        	{
        		// Only Fx, Fy, Fz, Mx, My, Mz
        		return c==4 || c==5 || c==6 ||  c==7 || c==8 || c==9;
        	}
        	else if (AnalysisType.equals("SpaceTruss"))
        	{
        		// Only Fx, Fy, Fz
        		return c==4 || c==5 || c==6;
        	}
        	return false;
     	}
    	
    }
    
       	
//  ****************************************************************************
}
