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

package br.ufmg.dees.insane.util.io;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Image;
import java.awt.Toolkit;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

/**
 * Output console.
 * 
 * @author Samuel Silva Penna
 *
 */
public class IConsole extends JFrame {

  private static final long serialVersionUID = 1L;

  private JPanel contentPane;
  private static JTextArea textPane = new JTextArea();
  private static IConsole console;

  private static boolean isShow = false;

  /**
   * Create the frame.
   */
  public IConsole() {
    init();
  }

  /**
   * Initializing the IConsole.
   */
  public void init() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);
    this.setTitle("Insane Console Log");

    Dimension dim = new Dimension(603, 378);
    this.setSize(dim);
    this.setPreferredSize(dim);
    this.setMaximumSize(dim);
    this.setMinimumSize(dim);

    setBounds(100, 100, 603, 378);
    contentPane = new JPanel();
    contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
    setContentPane(contentPane);
    contentPane.setLayout(new BorderLayout(0, 0));

    JScrollPane scrollPane = new JScrollPane();
    contentPane.add(scrollPane, BorderLayout.CENTER);

    // textPane.setCaretColor(new Color(240, 230, 140));
    // textPane.setForeground(new Color(245, 222, 179));
    // textPane.setBackground(new Color(30, 22, 5));

    textPane.setCaretColor(Color.white);
    textPane.setForeground(Color.white);
    textPane.setBackground(Color.black);

    this.setAlwaysOnTop(false);
    this.setFocusable(false);

    scrollPane.setViewportView(textPane);
  }

  /**
   * Initializing the console.
   */
  public static void initIConsole() {
    if (console == null) {
      console = new IConsole();
      console.setAlwaysOnTop(false);
      console.setFocusable(false);
    }
  }

  /**
   * Prints the text.
   * @param text text to be printed
   */
  public static void println(String text) {
    initIConsole();
    textPane.append(text + "\n");
  }

  /**
   * Prints the text.
   * @param text text to be printed
   */
  public static void print(String text) {
    initIConsole();
    textPane.append(text);
  }

  /**
   * Launch the application.
   * 
   * @param args
   *          args.
   */
  public static void main(String[] args) {
    EventQueue.invokeLater(new Runnable() {
      public void run() {
        try {
          IConsole frame = new IConsole();
          frame.setVisible(true);
        } catch (Exception e) {
          e.printStackTrace();
        }
      }
    });
  }

  /**
   * Returns if the console is shown.
   * @return true or false
   */
  public static boolean isShow() {
    return isShow;
  }

  /**
   * Sets if the console is shown.
   * @param isShow true or false
   */
  public static void setShow(boolean isShow) {
    IConsole.isShow = isShow;
  }

  /**
   * Returns the console.
   * @return current console
   */
  public static IConsole getConsole() {
    return console;
  }

}
