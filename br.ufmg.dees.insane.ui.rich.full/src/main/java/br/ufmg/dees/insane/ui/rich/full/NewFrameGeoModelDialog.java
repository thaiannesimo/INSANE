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
package br.ufmg.dees.insane.ui.rich.full;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.CommandHolder;
import br.ufmg.dees.insane.commons.view.CmdButton;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInterface;

/** 
 * NewFrameGeoModelDialog - Initial Dialog for Framed Analysis Choose
 * @author Silveira, Marco Tulio
 * @since 06 June 2011
 */
public class NewFrameGeoModelDialog extends JDialog implements ActionListener{
	
	private static final long serialVersionUID = 1L;
	public static final int OK_OPTION = 0;
    public static final int CANCEL_OPTION = 1;
    private CmdButton btnNewFrameModel, btnFrame, btnBeam, btnTruss, btnGrid;
    private JButton  saveToButton;
    private JFileChooser fileChooser = new JFileChooser();
	private String modelPath;
	private String modelName;
	private JTextField  modelPathTextField;
	private boolean isPathSet = false;
    private InsaneInterface frame;
	private ResourceBundle bundle;
	private int w;
	private int frameChs = 0;
	private Command cmdNewFrameMdl, cmdBuildedMdls;
	private final NewFrameGeoModelDialog dlg;

//  ****************************************************************************
	
	/**
	 * The default constructor.
	 * @param parent the active InternalInterfaceMesh.
	 * @param nV the number of vertex.
	 * @param nEd the number of edges.
	 * @param nFc the number of faces (regions).
	 */
	public NewFrameGeoModelDialog(InsaneInterface parent) {
		this.frame = parent;
		this.dlg = this;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", frame.getLocale());
    	this.w = 900;
    	this.getCommands(); 
    	init();
    	Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
    	this.setTitle(bundle.getString("uiBuildedUpStructures"));
    	this.setDimensionComponent(this, new Dimension(w, 700));
    	this.setLocationRelativeTo(frame);
    	this.setResizable(true);
        this.setModal(true);
        this.validate();
        this.setVisible(true);
        
	}
	
//	****************************************************************************     
    
    /** Initializes the components of the dialog. */
    public void init() {  
    	this.setLayout(new FlowLayout(FlowLayout.CENTER,0, 0));
    	this.add(this.getMainPanel());
    	this.add(this.getSubPanel());
    	
    }
	
//  ****************************************************************************     
    /**
     * Gets the main panel.
     * @return mainPanel
     */
    private JPanel getMainPanel() {
    	JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
	    this.setDimensionComponent(mainPanel, new Dimension(w-10, 550));
	    mainPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Functions"), BorderFactory.createEmptyBorder(1, 1, 1, 1)));
	    mainPanel.add(this.getPanelButtons());
	    return mainPanel;
    }
// ****************************************************************************
    /**
     * Returns the buttons panel.
     * @return panelButtons
     */
    private JPanel getPanelButtons() {
    	Dimension dimButtons = new Dimension(250, 250);
    	
        JPanel panelButtons = new JPanel();
	    this.setDimensionComponent(panelButtons, new Dimension(w, 510));
        panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 3));

        btnNewFrameModel = new CmdButton(bundle.getString("btnNew"));
        Icon imgNew = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif")); 
        btnNewFrameModel.setIcon(imgNew);
        this.setDimensionComponent(btnNewFrameModel, dimButtons);
        btnNewFrameModel.removeListeners();
        btnNewFrameModel.setCommand(cmdNewFrameMdl);
        btnNewFrameModel.addActionListener(this);
        
        btnBeam = new CmdButton();
        Icon imgBeam = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/BeamTest.gif")); 
        btnBeam.setIcon(imgBeam);
        btnBeam.setBackground(Color.WHITE);
        this.setDimensionComponent(btnBeam, dimButtons);
        btnBeam.removeListeners();
        btnBeam.setCommand(cmdBuildedMdls);
        btnBeam.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				if (isPathSet){
				frameChs = 1;
				dlg.setVisible(false);
				((BuildedUpChooseCommand) btnBeam.getCommand()).setMdlChoose(frameChs);
				((BuildedUpChooseCommand) btnBeam.getCommand()).setPath(fileChooser.getSelectedFile().getPath());
				((BuildedUpChooseCommand) btnBeam.getCommand()).setMdlName(fileChooser.getSelectedFile().getName());
				btnBeam.getCommand().execute();
				dlg.dispose();
				} else {
					JOptionPane.showMessageDialog(frame, bundle.getString("dlgAlertMsg3"), "Ooops...", 2);
				}
			}
			
		});
        
        btnFrame = new CmdButton();
        Icon imgFrame = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/FrameTest.gif")); 
        btnFrame.setIcon(imgFrame);
        btnFrame.setBackground(Color.WHITE);
        this.setDimensionComponent(btnFrame, dimButtons);
        btnFrame.removeListeners();
        btnFrame.setCommand(cmdBuildedMdls);
        btnFrame.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (isPathSet){
				frameChs = 2;
				dlg.setVisible(false);
				((BuildedUpChooseCommand) btnFrame.getCommand()).setMdlChoose(frameChs);
				((BuildedUpChooseCommand) btnFrame.getCommand()).setPath(fileChooser.getSelectedFile().getPath());
				((BuildedUpChooseCommand) btnFrame.getCommand()).setMdlName(fileChooser.getSelectedFile().getName());
				btnFrame.getCommand().execute();
				dlg.dispose();
				}else{
					JOptionPane.showMessageDialog(frame, bundle.getString("dlgAlertMsg3"), "Ooops...", 2);
				}
			}
			
		});
        
        btnTruss = new CmdButton();
        Icon imgTruss = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/TrussTest.gif")); 
        btnTruss.setIcon(imgTruss);
        btnTruss.setBackground(Color.WHITE);
        this.setDimensionComponent(btnTruss, dimButtons);
        btnTruss.removeListeners();
        btnTruss.setCommand(cmdBuildedMdls);
        btnTruss.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (isPathSet){
				frameChs = 3;
				dlg.setVisible(false);
				((BuildedUpChooseCommand) btnTruss.getCommand()).setMdlChoose(frameChs);
				((BuildedUpChooseCommand) btnTruss.getCommand()).setPath(fileChooser.getSelectedFile().getPath());
				((BuildedUpChooseCommand) btnTruss.getCommand()).setMdlName(fileChooser.getSelectedFile().getName());
				btnTruss.getCommand().execute();
				dlg.dispose();
				}else{
					JOptionPane.showMessageDialog(frame, bundle.getString("dlgAlertMsg3"), "Ooops...", 2);
				}
			}
			
		});
        
        btnGrid = new CmdButton();
        Icon imgGrid = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/GridTest.gif")); 
        btnGrid.setIcon(imgGrid);
        btnGrid.setBackground(Color.WHITE);
        this.setDimensionComponent(btnGrid, dimButtons);
        btnGrid.removeListeners();
        btnGrid.setCommand(cmdBuildedMdls);
        btnGrid.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (isPathSet){
				frameChs = 4;
				dlg.setVisible(false);
				((BuildedUpChooseCommand) btnGrid.getCommand()).setMdlChoose(frameChs);
				((BuildedUpChooseCommand) btnGrid.getCommand()).setPath(fileChooser.getSelectedFile().getPath());
				((BuildedUpChooseCommand) btnGrid.getCommand()).setMdlName(fileChooser.getSelectedFile().getName());
				btnGrid.getCommand().execute();
				dlg.dispose();
				}else{
					JOptionPane.showMessageDialog(frame, bundle.getString("dlgAlertMsg3"), "Ooops...", 2);
				}
			}
			
		});
        
        panelButtons.add(btnNewFrameModel);
        panelButtons.add(btnFrame);
        panelButtons.add(btnBeam);
        panelButtons.add(btnTruss);
        panelButtons.add(btnGrid);
        
    	return panelButtons;
    } 	    
//  ****************************************************************************    
    /** Gets the sub panel.
     * @return subPanel
     */
     private JPanel getSubPanel() {

     	JPanel subPanel = new JPanel();
     	subPanel.setLayout(new BoxLayout(subPanel, BoxLayout.Y_AXIS));
     	this.setDimensionComponent(subPanel, new Dimension(w-10, 150));
     	subPanel.add(this.getSaveButtons());


     	return subPanel;
     }
     
//  ****************************************************************************    
    
    private JPanel getSaveButtons(){
    	
    	JPanel savePanel = new JPanel();
    	this.setDimensionComponent(savePanel, new Dimension(w-10,75));
    	savePanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Path"), BorderFactory.createEmptyBorder(1, 1, 1, 1)));
    	this.
    	
    	saveToButton = new JButton();
    	modelPathTextField= new JTextField();
    	Dimension dimButton = new Dimension(90, 23);
    	saveToButton.setText(bundle.getString("btnNew"));
		saveToButton.setFont(new Font("Arial", Font.PLAIN, 12));
		savePanel.add(saveToButton);
		this.setDimensionComponent(saveToButton, dimButton);
		saveToButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				
				fileChooser = new JFileChooser();
				fileChooser.setFileFilter(new ExtensionFileFilter("igeo", "INSANE-PREP Files"));
				
				
				fileChooser.setFont(new Font("Arial", Font.PLAIN, 12));
				int retVal = fileChooser.showDialog(dlg, bundle.getString("btnNew"));
				
				if (retVal == JFileChooser.APPROVE_OPTION) {
					// Getting the file name
					modelName = fileChooser.getSelectedFile().getName();
					modelPath = fileChooser.getSelectedFile().getPath();
					
				}
				
				if (fileChooser.getSelectedFile() != null) {
					modelPath = fileChooser.getSelectedFile().getPath();
					modelName = fileChooser.getSelectedFile().getName();
					modelPathTextField.setText(modelPath);
					if (modelPath != "") {
						isPathSet = true;
					}
				
				}
				
			}
		});

		modelPathTextField.setText("");
		savePanel.add(modelPathTextField);
		Dimension dimTextField = new Dimension(550, 25);
		this.setDimensionComponent(modelPathTextField, dimTextField);
		
    	return savePanel;
    }
    
    
//  **************************************************************************** 
    /** 
     * Sets the dimensions for the components.
     * @param comp the component that will be dimensioned.
     * @param dim the value of dimension.
     */
    private void setDimensionComponent(Component comp, Dimension dim) {
    	comp.setSize(dim);
    	comp.setPreferredSize(dim);
    	comp.setMinimumSize(dim);
    	comp.setMaximumSize(dim);
    }  
    
//  ****************************************************************************
	
    /** Method which executes the desired action to each command. */
	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent evt) {
		CommandHolder obj = (CommandHolder) evt.getSource();
		obj.getCommand().execute();
		this.setVisible(false);
		this.dispose();
	}
//  ****************************************************************************
	public void getCommands(){
		
		this.cmdNewFrameMdl = new NewJOGLModelCommand(frame);
		this.cmdBuildedMdls = new BuildedUpChooseCommand(frame);
		
	}
	
    
}
