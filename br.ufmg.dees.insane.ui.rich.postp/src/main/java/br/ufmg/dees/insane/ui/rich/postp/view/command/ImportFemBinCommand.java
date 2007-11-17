/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 *
 * Author's email :     insane@dees.ufmg.br
 * Author's Website :   http://www.insane.dees.ufmg.br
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
 *
 */
package br.ufmg.dees.insane.ui.rich.postp.view.command;

import java.awt.Toolkit;
import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.ModelList;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.parser.FemModelToPostpModel;
import br.ufmg.dees.insane.persistence.StepModel;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.xyplot.model.XYPlot;
import br.ufmg.dees.insane.xyplot.view.InternalInterfaceXYPlot;

/**
 * This class is an implementation of the interface Command. It's unabled to undo or redo. Its
 * "execute" method fills the current fem model with the data from a XML file in a given file.
 * 
 * @author Penna, Samuel & Pitangueira, Roque
 * @since 05/07/2006 2004
 * @see gui.command.Command
 */
public class ImportFemBinCommand implements Command{

    private final InsaneInterface owner;
    private final JFileChooser fileChooser = new JFileChooser();
    private final ExtensionFileFilter filter = new ExtensionFileFilter(new String[]{"isn"}, "INSANE Files");
    private PostpModel postpModelMesh;
    private boolean validFile;

    /**
     * Creates new ImportXMLCommand and sets the FileFilter of FileChooser.
     * 
     * @param parent The JFrame parent.
     */
    public ImportFemBinCommand(InsaneInterface parent){
        this.owner = parent;
        fileChooser.setFileFilter(filter);
    }

    /**
     * Calls the file chooser an encode the fem model as a XML file.
     * 
     * @throws Exception
     * @see gui.command.Command#execute()
     */
    public void execute(){
        validFile = false;
        while(!validFile){
            int retVal = fileChooser.showOpenDialog(owner);
            if(retVal == JFileChooser.APPROVE_OPTION){
                // Checks if the file exists and is readable
                File file = fileChooser.getSelectedFile();
                if(file.exists() && file.isFile() && file.canRead()){
                    validFile = true;
                }else{
                    JOptionPane.showMessageDialog(owner, "File \"" + fileChooser.getSelectedFile().getPath() + "\" doesn't exist.", "Error Message", JOptionPane.ERROR_MESSAGE);
                }
            }else{
                return;
            }
        }

        Object objAux = new Object();
        try{
            ObjectInputStream stream = new ObjectInputStream(new FileInputStream(fileChooser.getSelectedFile()));
            objAux = stream.readObject();
        }catch(Exception exc){
            Toolkit.getDefaultToolkit().beep();
            JOptionPane.showMessageDialog(owner, "Couldn't open file!", "Error Message", JOptionPane.ERROR_MESSAGE);
        }

        if(objAux instanceof StepModel){
            FemModel femModel = (FemModel)((StepModel)objAux).getModel();
            Solution solution = ((StepModel)objAux).getSolution();
            FemModelToPostpModel parserPostpModel = new FemModelToPostpModel(femModel, solution);

            postpModelMesh = new PostpModel();
            try{
                postpModelMesh.addStep(parserPostpModel.getStepPostp());
            }catch(Exception e){
                e.printStackTrace();
            }
            postpModelMesh.setLabel(fileChooser.getSelectedFile().getName().replaceAll(".isn", ""));

            InternalInterfacePostp intFrame = new InternalInterfacePostp();
            intFrame.getView().getViewState().setPath(fileChooser.getSelectedFile().getPath());
    		intFrame.getView().getViewState().setName(fileChooser.getSelectedFile().getName());
            intFrame.validate();
            intFrame.setPostpModel(postpModelMesh);
            intFrame.setModel(postpModelMesh.getStepList().get(0));
            intFrame.setTitle(postpModelMesh.getLabel());
            this.owner.addInternalFrame(intFrame);
            intFrame.toFront();

            if(ModelList.modelList.containsKey(postpModelMesh.getLabel())){
                ModelList.modelList.remove(postpModelMesh.getLabel());
                ModelList.modelList.put(postpModelMesh.getLabel(), postpModelMesh);
                String message = "A model with same name was found and overrided!";
                JOptionPane.showMessageDialog(owner, message, "Warning", JOptionPane.INFORMATION_MESSAGE);

            }else{
                ModelList.modelList.put(postpModelMesh.getLabel(), postpModelMesh);
            }

        }else if(objAux instanceof XYPlot){
            XYPlot xyPlot = (XYPlot)objAux;
            InternalInterfaceXYPlot intFrame = new InternalInterfaceXYPlot();
            intFrame.validate();
            intFrame.setModel(xyPlot);
            intFrame.setTitle(xyPlot.getTitle());
            this.owner.addInternalFrame(intFrame);
            intFrame.toFront();
        }

        // this.owner.setInitialInterface();

    }

    /**
     * Impossible to undo - not implemented.
     */
    public void undo(){
    }

    /**
     * Impossible to redo - not implemented.
     */
    public void redo(){
    }

//  *****************************************************************************
}
