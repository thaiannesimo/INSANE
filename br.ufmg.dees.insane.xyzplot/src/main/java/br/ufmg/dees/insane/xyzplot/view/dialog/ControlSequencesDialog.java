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

package br.ufmg.dees.insane.xyzplot.view.dialog;

import br.ufmg.dees.insane.util.plotmodel.ISequence;
import br.ufmg.dees.insane.util.plotmodel.PlotModel;
import br.ufmg.dees.insane.xyzplot.view.InternalInterfaceXyzPlot;
import br.ufmg.dees.insane.xyzplot.view.XyzPlotView;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.RowSorter;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

/**
 * This JFrame controls which the sequence(s) of a PlotModel is/are to be
 * displayed.
 * 
 * @author Samuel Penna, Filipe Emanuel.
 * @since October 2012.
 */
public class ControlSequencesDialog extends JFrame {

  private static final long serialVersionUID = 1L;

  private JTable table;
  private InternalInterfaceXyzPlot intFrame;
  private ArrayList<ISequence> originalSeqs;

  /**
   * The constructor of this class.
   * 
   * @param intFrame a InternalInterfaceXYZPlotJOGL.
   */
  public ControlSequencesDialog(InternalInterfaceXyzPlot intFrame) {
    this.intFrame = intFrame;
    originalSeqs = intFrame.getPlotModel().getSequencesList();
    init();
  }

  /**
   * getSequence.
   * @param seqlabel A String.
   * @return A ISequence.
   */
  private ISequence getSequence(String seqlabel) {
    for (int i = 0; i < originalSeqs.size(); i++) {
      if (seqlabel.equals(" " + originalSeqs.get(i).getLabel())) {
        return originalSeqs.get(i);
      }
    }
    throw new UnsupportedOperationException("\n\n Undefined sequence. \n\n");
  }

  /**
   * Initializing. 
   */
  private void init() {
    setLocationRelativeTo(intFrame);
    final PlotModel model = intFrame.getPlotModel();
    int size = originalSeqs.size();

    Object[] columnNames = { "Models" };
    Object[][] rowData = new String[size][1];
    for (int i = 0; i < size; i++) {
      rowData[i][0] = " " + originalSeqs.get(i).getLabel();
    }

    DefaultTableModel tm = new DefaultTableModel(rowData, columnNames);
    table = new JTable(tm) {
      private static final long serialVersionUID = 1L;

      @Override
      public boolean isCellEditable(int row, int column) {
        return false;
      }

    };

    RowSorter<TableModel> sorter = new TableRowSorter<TableModel>(tm);
    table.setRowSorter(sorter);

    table.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
        .put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "removeSelectedRows");
    table.getActionMap().put("removeSelectedRows", new AbstractAction() {
      private static final long serialVersionUID = 1L;

      public void actionPerformed(ActionEvent event) {
        if (table.getSelectedRows().length != 0) {
          DefaultTableModel tm = (DefaultTableModel) table.getModel();
          while (table.getSelectedRows().length != 0) {
            tm.removeRow(table.convertRowIndexToModel(table.getSelectedRow()));
          }

        }
      }
    });

    table.setShowGrid(false);
    table.setRowHeight(table.getRowHeight() + 10);

    JScrollPane scrollPane = new JScrollPane(table);
    this.add(scrollPane, BorderLayout.CENTER);

    this.setSize(640, 400);

    table.setCellSelectionEnabled(true);
    ListSelectionModel lineSelectionModel = table.getSelectionModel();
    lineSelectionModel.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
    lineSelectionModel.addListSelectionListener(new ListSelectionListener() {

      public void valueChanged(ListSelectionEvent event) {
        if (!event.getValueIsAdjusting()) {

          int[] selectedRow = table.getSelectedRows();

          ArrayList<ISequence> currentSeqs = new ArrayList<ISequence>();

          for (int i = 0; i < selectedRow.length; i++) {
            String seq = (String) table.getValueAt(selectedRow[i], 0);
            currentSeqs.add(getSequence(seq));
          }

          model.setSequencesList(currentSeqs);
          ((XyzPlotView) intFrame.getView()).getDrawingArea().display();

        }
      }
    });

    setDefaultCloseOperation(HIDE_ON_CLOSE);
    addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent evt) {
        model.setSequencesList(originalSeqs);
      }
    });

  }

}
