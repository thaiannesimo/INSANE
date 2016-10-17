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

import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DrawBuildedUpBeamCommand;
import br.ufmg.dees.insane.commons.command.DrawBuildedUpGridCommand;
import br.ufmg.dees.insane.commons.command.DrawBuildedUpTrussCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.geo.FramedStaticLinearInternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geo.InternalInterfaceGeoJOGL;
import br.ufmg.dees.insane.ui.rich.geo.view.GeoJOGLFile;
import br.ufmg.dees.insane.ui.rich.geo.view.GeoJOGLViewState;

import java.awt.Toolkit;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;

import javax.swing.JOptionPane;

/**
 * BuildedUpChooseCommand.
 * 
 * @author Silveira, Marco Tulio
 * @since 9 June 2011
 */
public class BuildedUpChooseCommand implements Command {

  private int mdlChoose;
  private InsaneInterface frame;
  private Command drawBeam;
  private Command drawTruss;
  private Command drawGrid;
  private String path;
  private String mdlName;

  /**
   * The constructor of this class.
   * 
   * @param parent interface.
   */
  public BuildedUpChooseCommand(InsaneInterface parent) {
    this.frame = parent;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.command.Command#execute()
   */
  public void execute() {
    FramedStaticLinearInternalInterfaceGeoJOGL intFrame = new FramedStaticLinearInternalInterfaceGeoJOGL();
    intFrame.setOwner(frame);
    intFrame.setPath(path);
    intFrame.setModelName(mdlName);
    intFrame.setName(mdlName);
    frame.setActiveInternalFrame(intFrame);

    if (mdlChoose == 1) {

      this.drawBeam = new DrawBuildedUpBeamCommand(frame);
      drawBeam.execute();

      if (((DrawBuildedUpBeamCommand) drawBeam).getDlg().isAccepted()) {
        frame.addInternalFrame(intFrame);
        centralize(intFrame);
        save(intFrame, path, mdlName);
      }

    } else if (mdlChoose == 2) {
      // this.drawFrame = new DrawBuildedUpFrameCommand(frame);
      // drawFrame.execute();
      //
      // if(((DrawBuildedUpFrameCommand) drawFrame).getDlg().isAccepted()){
      // frame.addInternalFrame(intFrame);
      // centralize(intFrame);
      // save(intFrame, path, mdlName);
      // }

    } else if (mdlChoose == 3) {
      this.drawTruss = new DrawBuildedUpTrussCommand(frame);
      drawTruss.execute();

      if (((DrawBuildedUpTrussCommand) drawTruss).getDlg().isAccepted()) {
        frame.addInternalFrame(intFrame);
        centralize(intFrame);
        save(intFrame, path, mdlName);
      }

    } else if (mdlChoose == 4) {
      this.drawGrid = new DrawBuildedUpGridCommand(frame);
      drawGrid.execute();

      if (((DrawBuildedUpGridCommand) drawGrid).getDlg().isAccepted()) {
        frame.addInternalFrame(intFrame);
        centralize(intFrame);
        save(intFrame, path, mdlName);
      }

    }

  }

  /**
   * Writes model on disc using a FileOutputStream and an ObjectOutputStream.
   * 
   * @param parent interface
   * @param path path
   * @param label label
   */
  private void save(InternalInterfaceGeoJOGL parent, String path, String label) {
    if (parent instanceof FramedStaticLinearInternalInterfaceGeoJOGL) {
      try {
        File modelFile = new File(path);
        modelFile.mkdir();

        FileOutputStream serialStream = new FileOutputStream(path + File.separator + label + ".igeo");
        ObjectOutputStream stream = new ObjectOutputStream(serialStream);

        HalfEdgeDataStructure dataStructure = ((IView) parent.getView()).getController().getModel();
        GeoJOGLViewState viewState = (GeoJOGLViewState) ((IView) parent.getView()).getViewState();
        GeoJOGLFile geofile = new GeoJOGLFile(dataStructure, viewState);

        stream.writeObject(geofile);
        serialStream.flush();
        parent.setTitle("INSANE " + InsaneProperties.getVersion() + " - " + parent.getModelName());
        stream.close();
      } catch (Exception exc) {
        Toolkit.getDefaultToolkit().beep();
        JOptionPane.showMessageDialog(parent, "Couldn't save file!", "Error Message", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  /**
   * @param intFrame internal frame
   */
  public void centralize(FramedStaticLinearInternalInterfaceGeoJOGL intFrame) {
    ((IView) intFrame.getView()).getController().fit();
    ((IView) intFrame.getView()).getController().computeBarycenter();
    ((IView) intFrame.getView()).getViewState()
        .setBasePoint(((IView) intFrame.getView()).getController().getBarycenter());

  }

  /**
   * @return mdl.
   */
  public int getMdlChoose() {
    return mdlChoose;
  }

  /**
   * @param mdlChoose mdl.
   */
  public void setMdlChoose(int mdlChoose) {
    this.mdlChoose = mdlChoose;
  }

  /**
   * @return path path.
   */
  public String getPath() {
    return path;
  }

  /**
   * @param path path
   */
  public void setPath(String path) {
    this.path = path;
  }

  /**
   * @return label
   */
  public String getMdlName() {
    return mdlName;
  }

  /**
   * @param mdlName label
   */
  public void setMdlName(String mdlName) {
    this.mdlName = mdlName;
  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.command.Command#redo()
   */
  public void redo() {

  }

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.commons.command.Command#undo()
   */
  public void undo() {

  }

}
