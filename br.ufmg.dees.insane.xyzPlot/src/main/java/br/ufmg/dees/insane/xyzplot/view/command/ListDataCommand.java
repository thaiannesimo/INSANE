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

package br.ufmg.dees.insane.xyzplot.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.INotePad;
import br.ufmg.dees.insane.util.plotmodel.Axis;
import br.ufmg.dees.insane.util.plotmodel.ISequence;
import br.ufmg.dees.insane.util.plotmodel.PlotModel;
import br.ufmg.dees.insane.xyzplot.view.InternalInterfaceXyzPlot;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

import javax.swing.JInternalFrame;

/**
 * .
 * 
 * @author Samuel Silva Penna
 */
public class ListDataCommand implements Command {

  private InternalInterfaceXyzPlot intFrame;

  /**
   * The constructor of this class.
   * 
   * @param parent parent interface.
   */
  public ListDataCommand(JInternalFrame parent) {
    this.intFrame = (InternalInterfaceXyzPlot) parent;
  }

  /**
   * {@inheritDoc}.
   */
  public void execute() {
    Thread exec = new Thread() {
      @Override
      public void run() {
        intFrame = ((InternalInterfaceXyzPlot) (intFrame.getOwner()).getDesktop()
            .getSelectedFrame());
        INotePad window = new INotePad();
        window.setCurrentThread(this);
        window.getTextArea().setText(getData(intFrame.getPlotModel()));
        window.setVisible(true);
        window.load();
      }
    };
    exec.start();
  }

  /**
   * @param xyPlot the model.
   * @return data.
   */
  private String getData(PlotModel xyPlot) {
    DecimalFormat numberFormat = new DecimalFormat();
    numberFormat.setDecimalSeparatorAlwaysShown(false);
    numberFormat.setGroupingUsed(true);
    numberFormat.setMaximumFractionDigits(15);
    numberFormat.setMinimumFractionDigits(15);
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator(',');
    numberFormat.setDecimalFormatSymbols(fsym);

    String data = "";
    data += "-----------------------------------------------------"
        + "----------------------------------------------------------------------\n";
    data += "Graphic Data: " + xyPlot.getTitle() + "\n";
    data += "No. Sequences: " + (xyPlot.getSequencesList()).size() + "\n";
    for (int i = 0; i < xyPlot.getSequencesList().size(); i++) {
      data += "----------------------------------------------------"
          + "-----------------------------------------------------------------------\n";
      ISequence seq = xyPlot.getSequencesList().get(i);
      data += "Sequence: " + seq.getLabel() + "\n";

      Axis axisX = xyPlot.getAxisList().get(0);
      Axis axisY = xyPlot.getAxisList().get(1);

      data += "--------------------------------------------------------------------"
          + "-------------------------------------------------------\n";
      data += "Point" + "\t" + axisX.getLabel() + "\t\t" + axisY.getLabel() + "\n";
      data += "---------------------------------------------------------------------"
          + "------------------------------------------------------\n";
      data += "%BEGIN_TABLE\n";
      for (int j = 0; j < seq.getPointsList().size(); j++) {
        String xaux = numberFormat.format(seq.getPointsList().get(j).getX());
        String yaux = numberFormat.format(seq.getPointsList().get(j).getY());
        data += (j + 1) + "\t" + xaux.replace(".", "") + "\t\t" + yaux.replace(".", "") + "\n";
      }
      data += "%END_TABLE\n";
      data += "\n\n";
    }
    return data;
  }

  /** 
   * {@inheritDoc}.
   */
  public void undo() {
  }

  /** 
   * {@inheritDoc}.
   */
  public void redo() {
  }

}
