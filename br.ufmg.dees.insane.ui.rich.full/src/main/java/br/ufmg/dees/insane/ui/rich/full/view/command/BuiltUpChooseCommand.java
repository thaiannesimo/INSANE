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

package br.ufmg.dees.insane.ui.rich.full.view.command;

import br.ufmg.dees.insane.commons.InsaneProperties;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.DrawBuiltUpBeamCommand;
import br.ufmg.dees.insane.commons.command.DrawBuiltUpGridCommand;
import br.ufmg.dees.insane.commons.command.DrawBuiltUpTrussCommand;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.ui.rich.geo.FramedStaticLinearInternalInterfaceGeoJogl;
import br.ufmg.dees.insane.ui.rich.geo.InternalInterfaceGeoJogl;
import br.ufmg.dees.insane.ui.rich.geo.view.GeoJoglFile;
import br.ufmg.dees.insane.ui.rich.geo.view.GeoJoglViewState;

import java.awt.Toolkit;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;

import javax.swing.JOptionPane;

/**
 * BuiltUpChooseCommand.
 * 
 * @author Silveira, Marco Tulio
 * @since 9 June 2011
 */
public class BuiltUpChooseCommand implements Command {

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
  public BuiltUpChooseCommand(InsaneInterface parent) {
    this.frame = parent;
  }

  @Override
  public void execute() {
    FramedStaticLinearInternalInterfaceGeoJogl intFrame = new FramedStaticLinearInternalInterfaceGeoJogl();
    intFrame.setOwner(frame);
    intFrame.setPath(path);
    intFrame.setModelName(mdlName);
    intFrame.setName(mdlName);
    frame.setActiveInternalFrame(intFrame);

    if (mdlChoose == 1) {

      this.drawBeam = new DrawBuiltUpBeamCommand(frame);
      drawBeam.execute();

      if (((DrawBuiltUpBeamCommand) drawBeam).getDlg().isAccepted()) {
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
      this.drawTruss = new DrawBuiltUpTrussCommand(frame);
      drawTruss.execute();

      if (((DrawBuiltUpTrussCommand) drawTruss).getDlg().isAccepted()) {
        frame.addInternalFrame(intFrame);
        centralize(intFrame);
        save(intFrame, path, mdlName);
      }

    } else if (mdlChoose == 4) {
      this.drawGrid = new DrawBuiltUpGridCommand(frame);
      drawGrid.execute();

      if (((DrawBuiltUpGridCommand) drawGrid).getDlg().isAccepted()) {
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
  private void save(InternalInterfaceGeoJogl parent, String path, String label) {
    if (parent instanceof FramedStaticLinearInternalInterfaceGeoJogl) {
      try {
        File modelFile = new File(path);
        modelFile.mkdir();

        FileOutputStream serialStream = new FileOutputStream(path + File.separator + label + ".igeo");
        ObjectOutputStream stream = new ObjectOutputStream(serialStream);

        HalfEdgeDataStructure dataStructure = ((IView) parent.getView()).getController().getModel();
        GeoJoglViewState viewState = (GeoJoglViewState) ((IView) parent.getView()).getViewState();
        GeoJoglFile geofile = new GeoJoglFile(dataStructure, viewState);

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
   * Centralizes model.
   * @param intFrame internal frame
   */
  public void centralize(FramedStaticLinearInternalInterfaceGeoJogl intFrame) {
    ((IView) intFrame.getView()).getController().fit();
    ((IView) intFrame.getView()).getController().computeBarycenter();
    ((IView) intFrame.getView()).getViewState()
        .setBasePoint(((IView) intFrame.getView()).getController().getBarycenter());
  }

  /**
   * Returns mdl.
   * @return mdl mdl
   */
  public int getMdlChoose() {
    return mdlChoose;
  }

  /**
   * Sets mdl.
   * @param mdlChoose mdl
   */
  public void setMdlChoose(int mdlChoose) {
    this.mdlChoose = mdlChoose;
  }

  /**
   * Returns path.
   * @return path path
   */
  public String getPath() {
    return path;
  }

  /**
   * Sets path.
   * @param path path
   */
  public void setPath(String path) {
    this.path = path;
  }

  /**
   * Returns label.
   * @return label
   */
  public String getMdlName() {
    return mdlName;
  }

  /**
   * Sets label.
   * @param mdlName label
   */
  public void setMdlName(String mdlName) {
    this.mdlName = mdlName;
  }

  @Override
  public void redo() {
  }

  @Override
  public void undo() {
  }

}