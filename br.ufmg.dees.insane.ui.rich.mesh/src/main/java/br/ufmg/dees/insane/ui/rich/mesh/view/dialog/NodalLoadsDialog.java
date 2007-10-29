package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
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
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableColumnModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.model.prep.mesh.node.MeshNode;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/** This class represents a dialog to set nodal attributes.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 24/09/2007
 * @version 26/09/2007
 */
public class NodalLoadsDialog extends JDialog implements ActionListener {    
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private int option_Button = CANCEL_OPTION;
    private JButton btn_Cancel;
    private JButton btn_Apply, btn_ClearLoads;

    public double Fx, Fy, Fz, Mx, My, Mz;

    private InternalInterfaceMesh intFrame;
    private int w;
    private Container container;
	private NumberFormat nf;
    private ResourceBundle bundle;
	private MeshPrepModel meshModel;
	private MeshNode firstNode;
	private ArrayList<MeshNode> nodeList;
	private String AnalysisType;
	
    private JTable tableNodalLoads;
    private ATableModel nodalLoadsTabModel;
    private String[] columnName;
    
    private JDialog thisDlg;
		

//	****************************************************************************  	
    
    public NodalLoadsDialog(InternalInterfaceMesh parent, ArrayList<MeshNode> nodelist)
	{
    	this.intFrame = parent;
    	this.nodeList = nodelist;
    	this.firstNode = nodelist.get(0);
    	this.meshModel = intFrame.getController().getMeshModel();
    	this.AnalysisType = meshModel.getGlobalAnalysisModel().getLabel();	
    	this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	thisDlg = this;
    	this. w = 635;
    	init();
    	this.setDimensionComponent(this, new Dimension(w,280));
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
    	this.setTitle(bundle.getString("dlgNodalLoads_msg0") + "  /  " 
    			+ bundle.getString("dlgAnalysis_msg0") + ":  " + anType);
    	
    	
        container = getContentPane();
        container.add(BorderLayout.NORTH, getMainPanel());
        container.add(BorderLayout.SOUTH, getPanelButtons());
	} 
    
//  ****************************************************************************  
    
    private JPanel getMainPanel()
    {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEtchedBorder());
	    this.setDimensionComponent(mainPanel, new Dimension(w,210));
	    
	    mainPanel.add(getNodalLoadsPanel());
	    updateFields();

	    return mainPanel;
    }
    
//  ****************************************************************************
    
    /** Return the combination panel. */
    private JPanel getNodalLoadsPanel()
    {
    	Dimension dimLoadsPanel   = new Dimension(w, 200);
    	Dimension dimScrollPanel  = new Dimension(w-20, 190);
    	Dimension dimTable        = new Dimension(w-45, 190);
    		
    	JPanel nodalLoadsPanel = new JPanel();
    	nodalLoadsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 10));
  		this.setDimensionComponent(nodalLoadsPanel, dimLoadsPanel);
  		
  		int nl = meshModel.getLoadingList().size();
  		Object[][] cells = new Object[nl][8];
  		columnName = new String[8];
  		columnName[0] = "N";
  		columnName[1] = bundle.getString("dlgNodalLoads_msg1");
  		columnName[2] = "Fx";
  		columnName[3] = "Fy";
  		columnName[4] = "Fz";
  		columnName[5] = "Mx";
  		columnName[6] = "My";
  		columnName[7] = "Mz";

  		nodalLoadsTabModel = new ATableModel(cells, columnName);

  		tableNodalLoads = new JTable(nodalLoadsTabModel);
  		tableNodalLoads.setVisible(true);
  		tableNodalLoads.setRowHeight(25);
  		tableNodalLoads.setRowSelectionAllowed(true);
  		tableNodalLoads.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
  		
        TableColumnModel columnModel = tableNodalLoads.getColumnModel();
        for (int i=2; i<=7; i++)
        { 
        	JTextField txtf = new JTextField("");
        	txtf.setBackground(new Color(255,255,204));
        	columnModel.getColumn(i).setCellEditor(new DefaultCellEditor(txtf)); 
        }
  		
  		tableNodalLoads.getColumnModel().getColumn(0).setPreferredWidth(30);
  		tableNodalLoads.getColumnModel().getColumn(1).setPreferredWidth(200);
        for (int i=2; i<=7; i++)
        	{ tableNodalLoads.getColumnModel().getColumn(i).setPreferredWidth(60); }

  		this.setDimensionComponent(tableNodalLoads, dimTable);
  	
  		JScrollPane scrollPanel = new JScrollPane(tableNodalLoads);
  		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
  		scrollPanel.setAutoscrolls(true);
  		this.setDimensionComponent(scrollPanel, dimScrollPanel);
        
  		nodalLoadsPanel.add(scrollPanel);

  		return nodalLoadsPanel;
    }      
           
//  ****************************************************************************    
    
    private JPanel getPanelButtons()
    {
    	Dimension dimButtons = new Dimension(100,25);
    	
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 35));
        panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 3));
    	
    	btn_Apply = new JButton(bundle.getString("btnApply"));
        this.setDimensionComponent(btn_Apply, dimButtons);
        btn_Apply.addActionListener(this);
        getRootPane().setDefaultButton(btn_Apply);
        
    	btn_ClearLoads = new JButton(bundle.getString("btnClearLoads..."));
        this.setDimensionComponent(btn_ClearLoads, dimButtons);
        btn_ClearLoads.addActionListener(this);

		ArrayList<MeshLoading> loadingList = meshModel.getLoadingList();
		if (loadingList.isEmpty())
		{ 
			btn_Apply.setEnabled(false);
			btn_ClearLoads.setEnabled(false);
		}
		else
		{ 
			btn_Apply.setEnabled(true); 
			btn_ClearLoads.setEnabled(true);
		}
        
        btn_Cancel = new JButton(bundle.getString("btnCancel"));
        this.setDimensionComponent(btn_Cancel, dimButtons);
        btn_Cancel.addActionListener(this);

        panelButtons.add(btn_ClearLoads);
        panelButtons.add(btn_Apply);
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

    	if (e.getSource() == btn_Apply)
    	{ 
    		this.applyLoads();
    		this.option_Button = OK_OPTION;
    		this.setVisible(false);
    	}
    	else if (e.getSource() == btn_ClearLoads) { clearLoads(); }
    	else
    	{
    		this.option_Button = CANCEL_OPTION;
    		this.setVisible(false);
    		this.dispose();
    	}  
    }
    
//  ****************************************************************************
    
    /** Removes the loads of each loading. */
    private void clearLoads()
    {
        TableColumnModel columnModel = tableNodalLoads.getColumnModel();
        for (int i=2; i<=7; i++)
        {
        	columnModel.getColumn(i).getCellEditor().stopCellEditing();
        }
    	
		int value;
		value = JOptionPane.showConfirmDialog(this,
			bundle.getString("dlgNodalLoads_msg3"),
			bundle.getString("dlgNodalLoads_msg0"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (value == JOptionPane.YES_OPTION)
			{
			ArrayList<MeshLoading> loadingList = meshModel.getLoadingList();
			
			int nl = loadingList.size();
			for(int i=0; i<nl; i++)
			{
				for(int j=2; j<8; j++)
				{
					tableNodalLoads.setValueAt(0.0, i, j);
				}
			}
		}
    }    
    
//  ****************************************************************************
    
    /** Applies the loads to each loading. */
    private void applyLoads()
    {
        TableColumnModel columnModel = tableNodalLoads.getColumnModel();
        for (int i=2; i<=7; i++)
        {
        	columnModel.getColumn(i).getCellEditor().stopCellEditing();
        }
        
		ArrayList<MeshLoading> loadingList = meshModel.getLoadingList();
		
		int nl = loadingList.size();
		for(int i=0; i<nl; i++)
		{
			MeshLoading currentLoading = loadingList.get(i);
			
			DoublePointValues dpv = new DoublePointValues();
			
			for(int j=2; j<8; j++)
			{
				Double value = ((Double)tableNodalLoads.getModel().getValueAt(i, j));
				dpv.addPointValue(value);
			}
			
			for (int k=0; k<nodeList.size(); k++)
			{
				MeshNode no = nodeList.get(k);
				currentLoading.setNodalValues(no, dpv);
			}
		}
    }
    
//  ****************************************************************************
    
    /** Updates the fields of this dialog. */
    private void updateFields()
    {
    	ArrayList<MeshLoading> loadingList = meshModel.getLoadingList();
    	
    	if (!loadingList.isEmpty())
    	{
    		int nl = loadingList.size();

    		for (int i=0; i<nl; i++)
    		{
    			MeshLoading currentLoading = loadingList.get(i);
    			DoublePointValues dpv = (DoublePointValues)currentLoading.getNodalValues(firstNode);

    			tableNodalLoads.setValueAt(i+1, i, 0);
    			tableNodalLoads.setValueAt(loadingList.get(i).getLabel(), i, 1);

    			if (dpv == null)
    			{
    				tableNodalLoads.setValueAt(0.0, i, 2);
    				tableNodalLoads.setValueAt(0.0, i, 3);
    				tableNodalLoads.setValueAt(0.0, i, 4);
    				tableNodalLoads.setValueAt(0.0, i, 5);
    				tableNodalLoads.setValueAt(0.0, i, 6);
    				tableNodalLoads.setValueAt(0.0, i, 7);
    			}
    			else
    			{
    				tableNodalLoads.setValueAt(dpv.getDoublePointValue().get(0), i, 2);
    				tableNodalLoads.setValueAt(dpv.getDoublePointValue().get(1), i, 3);
    				tableNodalLoads.setValueAt(dpv.getDoublePointValue().get(2), i, 4);
    				tableNodalLoads.setValueAt(dpv.getDoublePointValue().get(3), i, 5);
    				tableNodalLoads.setValueAt(dpv.getDoublePointValue().get(4), i, 6);
    				tableNodalLoads.setValueAt(dpv.getDoublePointValue().get(5), i, 7);
    			}
    		}
    		tableNodalLoads.repaint();
    	}
    }    
      
//	****************************************************************************  
    
    /** This class represents a table model. */
    private class ATableModel extends AbstractTableModel 
    {
     	private static final long serialVersionUID = 1L;
     	private String[] columnNames;
     	private Object[][] cell;

    	public ATableModel(Object[][] cell, String[] columnNames) 
    	{
    		this.cell = cell;
    		this.columnNames = columnNames;
    	}

    	public int getColumnCount() {
     		return columnNames.length;
     	}

     	public int getRowCount() {
     		return cell.length;
     	}

     	public Object getValueAt(int row, int col) {
     		return cell[row][col];
     	}

     	@Override
     	public String getColumnName(int col) {
     		return columnNames[col];
     	}
     	
     	@Override
     	public boolean isCellEditable(int r, int c) 
     	{
        	if (AnalysisType.equals("Beam"))
        	{
        		// Only Fy, Mz
        		return c==3 || c==7;
        	}
        	else if (AnalysisType.equals("PlaneFrame"))
        	{
        		// Only Fx, Fy, Mz
        		return c==2 || c==3 || c==7;
        	}
        	else if (AnalysisType.equals("PlaneTruss"))
        	{
        		// Only Fx, Fy
        		return c==2 || c==3;
        	}
        	else if (AnalysisType.equals("Grid"))
        	{
        		// Only Fy, Mx, Mz
        		return c==3 || c==5 || c==7;
        	}
        	else if (AnalysisType.equals("SpaceFrame"))
        	{
        		// Only Fx, Fy, Fz, Mx, My, Mz
        		return c==2 || c==3 || c==4 ||  c==5 || c==6 || c==7;
        	}
        	else if (AnalysisType.equals("SpaceTruss"))
        	{
        		// Only Fx, Fy, Fz
        		return c==2 || c==3 || c==4;
        	}
        	return false;
     	}
     	
     	
     	@Override
     	public void setValueAt(Object value, int row, int col)
     	{
     		if ((col > 1) && (value instanceof String))
     		{
     			try 
     			{
     				cell[row][col] = (Double.parseDouble((String)value)); 
     			}
        		catch (Exception ex) 
        		{
        			Toolkit.getDefaultToolkit().beep();
        			String msg = bundle.getString("dlgMaterial_msg11");
        			JOptionPane.showMessageDialog(thisDlg, msg,
        				bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
        		}
     		}
     		else
     		{
     	 		cell[row][col] = value;
     		}
     		fireTableCellUpdated(row, col);
     	}     	
    }     
    
//	****************************************************************************
    
    /** The main method to test this dialog. */
    public static void main(String[]args)
    {
    	new NodalLoadsDialog(null, null);
    }    
    	
//  ****************************************************************************
}
