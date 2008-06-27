/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */

package br.ufmg.dees.insane.ui.rich.geo.view.dialog;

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
import java.beans.PropertyVetoException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.command.DoesNothingCommand;
import br.ufmg.dees.insane.commons.command.TileViewCommand;
import br.ufmg.dees.insane.commons.dialogs.LimitsSettingsDialog;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.IView;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.model.prep.ModelList;
import br.ufmg.dees.insane.model.prep.PrepModel;
import br.ufmg.dees.insane.model.prep.geo.GeoPrepModel;
import br.ufmg.dees.insane.ui.rich.geo.view.InternalInterfaceGeo;
import br.ufmg.dees.insane.ui.rich.geo.view.command.SaveOnExitCommand;

/**
 * A class representing creation dialog on screen.<br>
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since october 2006
 * @version 13/08/2007
 */
public final class GeoModelListDialog extends JDialog implements ActionListener{

    /**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private CmdButton btnClose;
	private InsaneInterface frame;
	private JPanel panelModel = new JPanel();
	private JPanel panelView = new JPanel();
	private JList  panelViewList, panelModelList; 
	private JButton closeViewBtn, addViewBtn, closeModelBtn, newModelBtn;
	private JScrollPane panelScrollView, panelScrollModel;
	private int nViewsDtk, nViewsMdl, nModels;
	private String[] modelNames, modelViewsName;
	private PrepModel current;
	private JInternalFrame desktopViews[];
    private ResourceBundle bundle;
    private Container container;
    private JFileChooser fileChooser;
    
//  ****************************************************************************
	
    /**
     * Constructor method, calling super with the especific title.
     *
     * @param parent The parent of the class.
     * @see gui.Interface
     */
    public GeoModelListDialog(JFrame owner)
    {
    	super(owner, null, true);
    	
    	this.frame = (InsaneInterface)owner;
        bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());

        this.setTitle(bundle.getString("dlgMdlSelect_msg1"));

        if (ModelList.getGeoModelList().size() == 0)
        	current = null;
        else
        	current = ModelList.getGeoModelList().get(0);
        
        initialize();
    }
    
//  ****************************************************************************  
    
    /** Initializes the components (buttons, panels...). */
    private void initialize()
    {
        this.setDimensionComponent(this, new Dimension(380,270));
        this.setLocationRelativeTo(frame); 
        this.setResizable(false);
        this.validate();
        container = getContentPane();
        container.setLayout(new BorderLayout());
        container.add(getPanelModel(),  BorderLayout.WEST);
        container.add(getPanelView(),   BorderLayout.EAST);
        container.add(getPanelButtons(), BorderLayout.SOUTH);
    }  
    
//  ****************************************************************************   
    
    /** Makes the Model panel. */
    private JPanel getPanelModel()
    {
       panelModel.setLayout(new GridLayout(1,1,1,1));
       this.setDimensionComponent(panelModel, new Dimension(185,150));
       panelModel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMdlSelect_msg19")));
       
       this.updateModelNames();
       panelModelList = new JList(modelNames);
    	panelModelList.setSelectedIndex(0);
    	panelModelList.setSize(120,150);
    	panelModelList.setBackground(Color.WHITE);
    	panelModelList.setForeground(Color.BLUE);
    	panelModelList.setVisibleRowCount(5);
    	panelModelList.setFixedCellHeight(20);
    	panelModelList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    	panelModelList.setAutoscrolls(true);
    	panelModelList.setAutoscrolls(true);
        panelModelList.addListSelectionListener(
               new ListSelectionListener() {
            	   public void valueChanged(ListSelectionEvent e) {

						if(panelModelList.getSelectedValues().length!=0)
					    {
							int i = panelModelList.getSelectedIndex();
					        current = ModelList.getGeoModelList().get(i);
					        updateModelViewsNames();
					        panelModelList.repaint();
							panelViewList.setListData(modelViewsName);
							panelViewList.repaint();
							panelView.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMdlSelect_msg4") + 
									                                             "  [ " + nViewsMdl + " ] "));
						}
					}
				});
    	
       panelScrollModel = new JScrollPane(panelModelList);
    	panelModel.add(panelScrollModel);
       
		return panelModel;
    }      
    
//  **************************************************************************** 
    
    /** Makes the View panel. */
    private JPanel getPanelView()
    {
       panelView.setLayout(new GridLayout(1,1,1,1));
       this.setDimensionComponent(panelView, new Dimension(185,150));

       this.updateModelViewsNames();
       panelView.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMdlSelect_msg4") + " [ " + nViewsMdl + " ] "));
       panelViewList = new JList(modelViewsName);
       panelViewList.setSize(250,200);
       panelViewList.setBackground(Color.WHITE);
       panelViewList.setForeground(Color.BLACK);
       panelViewList.setVisibleRowCount(5);
       panelViewList.setFixedCellHeight(20);
       panelViewList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
       panelViewList.setAutoscrolls(true); 
       panelScrollView  = new JScrollPane(panelViewList);
       panelView.add(panelScrollView);

		return panelView;    	 
    }    
    
//  ****************************************************************************
    
    /** Makes the Buttons panel. */
    private JPanel getPanelButtons()
    {     
		addViewBtn  = new JButton(bundle.getString("dlgMdlSelect_btn1"));
    	addViewBtn.addActionListener(this);
		
		closeViewBtn = new JButton(bundle.getString("dlgMdlSelect_btn4"));
		closeViewBtn.addActionListener(this);

        newModelBtn = new CmdButton(bundle.getString("dlgMdlSelect_btn7"));
        newModelBtn.addActionListener(this);
        
		closeModelBtn  = new JButton(bundle.getString("dlgMdlSelect_btn6"));
		closeModelBtn.addActionListener(this);
        
        JPanel panelButtons1 = new JPanel();
 		panelButtons1.setLayout(new GridLayout(2,2,5,5));
 		this.setDimensionComponent(panelButtons1, new Dimension(370,80));
 		panelButtons1.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMdlSelect_msg20")));	
		panelButtons1.add(newModelBtn);
 		panelButtons1.add(addViewBtn);
		panelButtons1.add(closeModelBtn);
		panelButtons1.add(closeViewBtn);

        // -------------------------------------------------------------------		
    	Dimension dimButtons = new Dimension(120,25);
    	
        btnClose = new CmdButton(bundle.getString("btnClose"));
        this.setDimensionComponent(btnClose, dimButtons);
        btnClose.addActionListener(this);
        
        JPanel panelButtons2 = new JPanel();
		FlowLayout layout = new FlowLayout(FlowLayout.CENTER);
		layout.setHgap(20);
        panelButtons2.setLayout(layout);
        this.setDimensionComponent(panelButtons2, new Dimension(370,35));
        panelButtons2.add(btnClose);
		
		//-------------------------------------------------------------------
        JPanel panelButtons = new JPanel();
        panelButtons.setLayout(new BoxLayout(panelButtons, BoxLayout.Y_AXIS));
        this.setDimensionComponent(panelButtons, new Dimension(370,120));
        panelButtons.add(panelButtons1);
        panelButtons.add(panelButtons2);
        
    	return panelButtons;
    }    

//  ****************************************************************************
    
    /** Method called from the button CloseView. */
    private void closeView()
    {
    	if(panelViewList.getSelectedValues().length!=0)
    	{
    		int i = panelViewList.getSelectedIndex();
    		String mdl_vn = modelViewsName[i];

    		InternalInterface view;

    		for (int k=0; k<nViewsDtk; k++)
    		{
    			view = ((InternalInterface)desktopViews[k]);
    			
    			PrepModel model = null;
    			
    			if (view instanceof InternalInterfaceGeo)
    			{ 
    				model = ((InternalInterfaceGeo)view).getModel(); 
    		    	if (mdl_vn.equalsIgnoreCase(view.getName()) == true)
    		    	{
    		    		frame.getDesktop().remove(view);
    		    		frame.getDesktop().repaint();
    		    		model.deleteObserver(view);
    		    		updateModelViewsNames();
    		    		panelViewList.setListData(modelViewsName);
    		    		panelViewList.repaint();
    		    		panelView.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMdlSelect_msg4") + " [ " + nViewsMdl + " ] "));
    		    		frame.getStatusBar().addText(bundle.getString("dlgMdlSelect_msg9") + " [ " + view.getName() + " ]  " +
    		    				bundle.getString("dlgMdlSelect_msg16") + " [ " + current.getName() + " ]. ");
    		    	}
    			}   			
    		}
    	}
    	else
    	{
    		String message = bundle.getString("dlgMdlSelect_msg8");
    		JOptionPane.showMessageDialog(frame, message, 
    				bundle.getString("dlgErrorMsg"), JOptionPane.ERROR_MESSAGE);
    	}
    }
        
//  ****************************************************************************
  
    /** Method called from the button closeModel. */
    private void closeModel()
    {
    	if(panelModelList.getSelectedValues().length!=0)
    	{
    		closeModel(current);

    		if (ModelList.getGeoModelList().size() == 0)
    			current = null;
    		else
    			current = ModelList.getGeoModelList().get(0);

    		updateModelNames();
    		panelModelList.setListData(modelNames);
    		panelModelList.repaint();

    		updateModelViewsNames();
    		panelViewList.setListData(modelViewsName);
    		panelViewList.repaint();
    		panelView.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMdlSelect_msg4") 
    				+ " [ " + nViewsDtk + " ] "));
    	}
    	else
    	{
    		String message = bundle.getString("dlgMdlSelect_msg7");
    		JOptionPane.showMessageDialog(frame, message, 
    				bundle.getString("dlgErrorMsg"), JOptionPane.ERROR_MESSAGE);
    	}
	}
    
//  ****************************************************************************
    
    /** Method called from the button AddModel. */
    private void newModel()
    {	

		fileChooser = new JFileChooser();
		fileChooser.setSelectedFile(new File(bundle.getString("dlgModelName_msg1")));
		fileChooser.setFileFilter(new ExtensionFileFilter("geo", "INSANE-PREP Files"));
		fileChooser.setDialogTitle(bundle.getString("dlgModelName_msg0"));
		fileChooser.setApproveButtonText(bundle.getString("btnOk"));
		
		int optionButton = fileChooser.showDialog(frame, null);

		if (optionButton == JFileChooser.APPROVE_OPTION)
		{
			String modelName = fileChooser.getSelectedFile().getName();
			
			// Creating the model
			GeoPrepModel geoModel = new GeoPrepModel();
			geoModel.setName(modelName);
			
			ModelList.getGeoModelList().add(geoModel);

			// Making the Internal Frame.
			InternalInterfaceGeo newIntFrame = new InternalInterfaceGeo();
			newIntFrame.setModel(geoModel);
			newIntFrame.setTitle(bundle.getString("gIntFrameGeo") + geoModel.getName() + " - v1");
			newIntFrame.setName("v1");
			geoModel.addObserver(newIntFrame);
			frame.addInternalFrame(newIntFrame);
			
			// Saving the model.
			this.saveNewModel(geoModel);

			// Opening a dialog to set the limits.
			this.setVisible(false);
			new LimitsSettingsDialog(newIntFrame);

    		updateModelNames();
    		updateModelViewsNames();
    		panelModelList.setListData(modelNames);
    		panelModelList.repaint();
		}
		else
		{
			this.frame.getStatusBar().addText(bundle.getString("cmdNew_msg3"));
		}
    }    
       
//  ****************************************************************************
    
    /** Method called from the button AddView. */
    private void addNewView()
    {				
    	if(panelModelList.getSelectedValues().length!=0)
    	{
    		String view_name = JOptionPane.showInputDialog(frame, 
    				bundle.getString("dlgMdlSelect_msg2") + current.getName(), 
    				bundle.getString("dlgMdlSelect_msg3"), JOptionPane.QUESTION_MESSAGE);

    		if (view_name != null)
    		{
    			InternalInterfaceGeo intFrame = new InternalInterfaceGeo();
    			intFrame.setModel(current);
    			intFrame.setTitle(bundle.getString("gIntFrameGeo") + current.getName() + " - " + view_name);
    			intFrame.setName(view_name);
    			
    			current.addObserver(intFrame);

    			frame.addInternalFrame(intFrame);

    			// organiza as janelas
    			TileViewCommand cmd = new TileViewCommand(intFrame);
    			cmd.execute();

    			updateModelViewsNames();

    			panelViewList.setListData(modelViewsName);
    			panelViewList.repaint();
    			panelView.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgMdlSelect_msg4") +
    					" [ " + nViewsMdl + " ]"));

    			frame.getStatusBar().addText(bundle.getString("dlgMdlSelect_msg5") +
    					"  [ " + view_name + " ]  " + bundle.getString("dlgMdlSelect_msg6") + "  [ " + current.getName() + " ]. ");
    		}
    	}
    	else
    	{
    		String message = bundle.getString("dlgMdlSelect_msg7");
    		JOptionPane.showMessageDialog(frame, message, 
    				bundle.getString("dlgErrorMsg"), JOptionPane.ERROR_MESSAGE);
    	}
	}
    
//	****************************************************************************
	 
    /** The actionPerformed method. */
    public void actionPerformed(ActionEvent e) {
        
        if(e.getSource() == addViewBtn)     	{ this.addNewView(); }
        if(e.getSource() == closeModelBtn) 	    { this.closeModel(); }
        if(e.getSource() == closeViewBtn)   	{ this.closeView(); }
        if(e.getSource() == newModelBtn) 	    { this.newModel(); }
        if(e.getSource() == btnClose) 	    	{ this.setVisible(false); }
    }    
    
//  ****************************************************************************  
    
    /** It's update the name of the Models. */
    private void updateModelNames()
    {    	    	
    	   ArrayList<GeoPrepModel> modelList = ModelList.getGeoModelList();
           
           nModels = modelList.size();
           modelNames = new String[nModels];
           PrepModel model;
           
           for(int i=0; i<nModels; i++)
           { 
           		model = modelList.get(i);
           		modelNames[i] = model.getName() + " <geo>"; 
           }
   }    
    
//  ****************************************************************************
    
    /** It's update the name of the Views. */
    private void updateModelViewsNames()
    {
        desktopViews = frame.getDesktop().getAllFrames();
        nViewsDtk = desktopViews.length;

 	    // gets all observers of the current model
        if (current != null)
        	nViewsMdl = current.countObservers();
        else
        	nViewsMdl = 0;
        
        modelViewsName = new String[nViewsMdl];
        
        int j = 0;
        InternalInterface view;
        
        for (int k=0; k<nViewsDtk; k++)
        {
        	view = ((InternalInterface)desktopViews[k]);
        	
			if (view instanceof InternalInterfaceGeo)
			{
				if ( ((InternalInterfaceGeo)view).getModel().equals(current) == true)
				{
					modelViewsName[j] = view.getName();
					j++;
				}
			}
        }  
    }
 
//   ****************************************************************************
   	
   	/** Sets the dimensions for the components. */
   	private void setDimensionComponent(Component comp, Dimension dim)
   	{
   		comp.setSize(dim);
   		comp.setPreferredSize(dim);
   		comp.setMinimumSize(dim);
   		comp.setMaximumSize(dim);
  	}
	
//  ****************************************************************************
    
    /** Closes the Model. */
    private void closeModel(PrepModel model)
    {
    	if (model.isModified() == true)
    	{
    		int value = 10;
    		value = JOptionPane.showConfirmDialog(frame,
    				"Save the changes in " + model.getName() + " before close it ?", "Save changes and Close",
    				JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

    		if (value == JOptionPane.YES_OPTION)
    		{
    			SaveOnExitCommand save = new SaveOnExitCommand(frame, model);
    			save.execute();
    		}
    	}

    	JInternalFrame[] desktopViews = frame.getDesktop().getAllFrames();
    	int nViewsDtk = desktopViews.length;
    	InternalInterface view;

    	for (int k=0; k<nViewsDtk; k++)
    	{
    		view = (InternalInterface)desktopViews[k];

    		if (view instanceof InternalInterfaceGeo)
    		{
    			if ( ((InternalInterfaceGeo)view).getModel().equals(model) == true)
    				frame.getDesktop().remove(view);
    		}
    	}
    	model.deleteObservers();
    	ModelList.getGeoModelList().remove(model);

    	frame.getDesktop().repaint();
    	frame.getStatusBar().addText("The model  [ " + model.getName() + " ]  was closed.");

    	desktopViews = frame.getDesktop().getAllFrames();

    	if (desktopViews.length != 0)
    	{
    		InternalInterface currentView = (InternalInterface)desktopViews[0];
    		try{
    			currentView.setSelected(true);
    		}catch (PropertyVetoException e){
    			e.printStackTrace();
    		}
    	}

    	if (ModelList.getGeoModelList().size() == 0)
    	{
    		frame.getStatusBar().disableStateButtons();
    		frame.getItemClose().setCommand(new DoesNothingCommand());
    		frame.getItemSave().setCommand(new DoesNothingCommand());
    		frame.getItemSaveAs().setCommand(new DoesNothingCommand());
    		if (desktopViews.length == 0)
    		{
    			frame.setInitialInterface();
    			frame.getStatusBar().setModuleButtons(InsaneConstants.MODULE_NONE);
    		}
    	}
    }     
    
//	****************************************************************************
	
	private void saveNewModel(GeoPrepModel model)
	{
		File modelFile;
		String fileName = model.getName();
		
		//Getting the file extension
		String ext = new String();
		int i = fileName.lastIndexOf('.');
		if (i > 0 && i < fileName.length() - 1)
		{
			ext = fileName.substring(i+1).toLowerCase();
		}

		//Comparing the extension
		if (!ext.equals("geo"))
		{
			fileName = fileName + ".geo";
			File file = fileChooser.getSelectedFile();
			file.mkdir(); 

			modelFile = new File(file.getPath() + File.separator + fileName);
			fileChooser.setSelectedFile(modelFile);    					
		}
		
		model.setHasFile(true);
		model.setIsModified(false);
		model.setPath(fileChooser.getSelectedFile().getPath());
		
    	try
    	{
    		FileOutputStream serialStream = new FileOutputStream(fileChooser.getSelectedFile());
    		ObjectOutputStream stream = new ObjectOutputStream(serialStream);
    		stream.writeObject(model);
    		serialStream.flush();
    		frame.getStatusBar().addText("The model was saved at:  " + model.getPath());
    	}
    	catch (Exception exc)
    	{
    		Toolkit.getDefaultToolkit().beep();
    		JOptionPane.showMessageDialog(frame, "Couldn't save file!", "Error Message", JOptionPane.ERROR_MESSAGE);
    		frame.getStatusBar().addText("Error: the model wasn't save!");
    	}
	}    
	
//  ****************************************************************************
}
