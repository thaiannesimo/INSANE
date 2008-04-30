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
package br.ufmg.dees.insane.commons.view;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

import javax.swing.JFileChooser;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

import br.ufmg.dees.insane.commons.InsaneConstants;

/**
 * @author Samuel Penna, Flavio Fonseca
 * @since Uugust 2007, last modified April 2008 
 * Adapted from "Bloco de Notas" Felipe Borges Alves - fbafelipe@zipmail.com.br
 */
public class InternalINotePad extends InsaneInternalInterface implements ActionListener {

	private static final long serialVersionUID = 1L;
	private JMenuBar menuBar;
	private JMenu menuFile;
	private JMenu menuEdit;
	private JMenu menuSearch;
	private JMenuItem menuItemNew;
	private JMenuItem menuItemOpen;
	private JMenuItem menuItemSave;
	private JMenuItem menuItemSavaAs;
	private JMenuItem menuItemExit;
	private JMenuItem menuItemSelectAll;
	private JMenuItem menuItemTimeDate;
	private JMenuItem menuItemFind;
	private JMenuItem menuItemFindNext;
	private JPanel panelTextArea;
	private JPanel panel;
	private JPanel panelColLin;
	private JTextArea textArea;
	private JTextField lineTextFiled;
	private JTextField columnTextField;
	private JScrollPane scroll;
	private static int lin = 1;
	private static int col = 1;
	private String folder = null;
	private String title = "New File";
	private String path;
	private String initial = "";
	private Thread currentThread = new Thread();

	/**
	 * Constructor.
	 */
	public InternalINotePad() {
		try {
			init();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		Container container = getContentPane();
		init();
		container.add(panelTextArea);
	}

	/**
	 * Inits.
	 */
	private void init() {
		this.setTitle("INSANE NOTEPAD");
		this.setFonts();
		this.setSize(new Dimension(800, 640));
		this.setMaximizable(true);
		this.setClosable(true);
		this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		this.getContentPane().setLayout(new BorderLayout());
		
		this.setInitialInterface();
		
		menuBar = new JMenuBar();
		setJMenuBar(menuBar);

		// menu File
		menuFile = new JMenu("File");
		menuFile.setMnemonic('F');

		menuItemNew = new JMenuItem("New");
		menuItemNew.setMnemonic('N');
		menuItemNew.addActionListener(this);
		menuFile.add(menuItemNew);

		menuItemOpen = new JMenuItem("Abrir");
		menuItemOpen.setMnemonic('A');
		menuItemOpen.addActionListener(this);
		menuFile.add(menuItemOpen);

		menuItemSave = new JMenuItem("Save");
		menuItemSave.setMnemonic('S');
		menuItemSave.addActionListener(this);
		menuFile.add(menuItemSave);

		menuItemSavaAs = new JMenuItem("Save As");
		menuItemSavaAs.setMnemonic('C');
		menuItemSavaAs.addActionListener(this);
		menuFile.add(menuItemSavaAs);

		menuFile.addSeparator();

		menuItemExit = new JMenuItem("Exit");
		menuItemExit.setMnemonic('e');
		menuItemExit.addActionListener(this);
		menuFile.add(menuItemExit);

		// menu edit
		menuEdit = new JMenu("Edit");
		menuEdit.setMnemonic('E');

		menuItemSelectAll = new JMenuItem("Select All");
		menuItemSelectAll.setMnemonic('t');
		menuItemSelectAll.addActionListener(this);
		menuEdit.add(menuItemSelectAll);

		menuItemTimeDate = new JMenuItem("Time/date");
		menuItemTimeDate.setMnemonic('d');
		menuItemTimeDate.addActionListener(this);
		menuEdit.add(menuItemTimeDate);

		// menu search
		menuSearch = new JMenu("Search");
		menuSearch.setMnemonic('S');

		menuItemFind = new JMenuItem("Find...");
		menuItemFind.setMnemonic('L');
		menuItemFind.addActionListener(this);
		menuSearch.add(menuItemFind);

		menuItemFindNext = new JMenuItem("Find next");
		menuItemFindNext.setMnemonic('p');
		menuItemFindNext.addActionListener(this);
		menuSearch.add(menuItemFindNext);

		menuBar.add(menuFile);
		menuBar.add(menuEdit);
		menuBar.add(menuSearch);
		
		panelTextArea = new JPanel(new BorderLayout());
		textArea = new JTextArea();
		scroll = new JScrollPane(textArea);
		panelTextArea.add(scroll, "Center");

		panel = new JPanel(new BorderLayout());
		panelColLin = new JPanel(new GridLayout());

		columnTextField = new JTextField("Column: " + col + "     ");
		columnTextField.setSize(100, 20);
		columnTextField.setEditable(false);
		lineTextFiled = new JTextField("Line: " + lin + "     ");
		lineTextFiled.setSize(100, 20);
		lineTextFiled.setEditable(false);

		panelColLin.add(columnTextField);
		panelColLin.add(lineTextFiled);
		panel.add(panelColLin, "West");
		panelTextArea.add(panel, "South");
	}

	/**
	 * Loads.
	 */
	public void load() {
		int load = 0, lin = 0, col = 0, tempPos = 0;
		String txt;
		while (true) {
			if (load != textArea.getSelectionEnd()) {
				txt = textArea.getText().substring(0, textArea.getSelectionEnd());
				while (tempPos != -1) {
					tempPos = txt.indexOf("\n", tempPos + 1);
					lin++;
				}
				if (txt.lastIndexOf("\n") != -1) {
					tempPos = txt.lastIndexOf("\n") + 1;
				} else {
					tempPos = 0;
				}
				
				col = 1 + txt.substring(tempPos).length();
				InternalINotePad.lin = lin;
				InternalINotePad.col = col;
				lineTextFiled.setText("Line: " + lin);
				columnTextField.setText("Column: " + col);
				lin = 0;
				tempPos = 0;
				load = textArea.getSelectionEnd();
			}
			try {
				Thread.sleep(100);
			} catch (Exception erro) {
			}
		}
	}

	/**
	 * New File.
	 */
	private void newFile() {
		this.textArea.setText("");
		lin = 1;
		col = 1;
		folder = null;
		title = "New File";
		path = "";
		initial = "";
	}

	/**
	 * Opens file.
	 */
	private void openFile() {
		File file = getFile();
		if (file != null) {
			try {
				BufferedReader in = new BufferedReader(new FileReader(file));
				String str, str2 = "";
				textArea.setText("");
				while ((str = in.readLine()) != null) {
					str2 += str + "\n";
				}
				textArea.setText(str2.substring(0, str2.length() - 1));
				textArea.select(0, 0);
				int x = 0;
				
				if ((file.getAbsoluteFile() + "").lastIndexOf("\\") == -1) {
					x = (file.getAbsoluteFile() + "").lastIndexOf("/");
				} else {
					x = (file.getAbsoluteFile() + "").lastIndexOf("\\");
				}
								
				folder = (file + "").substring(0, x);
				title = (file + "").substring(x + 1);
				this.setTitle(title + " - INotePad");
			} catch (IOException erro) {
				JOptionPane.showMessageDialog(null, erro, "An error has occurred!", JOptionPane.ERROR_MESSAGE);
			}
		}
		initial = textArea.getText();
	}

	/**
	 * Saves.
	 */
	private void save() {
		File file = setFile();
		int x = -1;
		if (file != null) {
			try {
				if ((file.getAbsoluteFile() + "").lastIndexOf("\\") == -1) {
					x = (file.getAbsoluteFile() + "").lastIndexOf("/");
				} else {
					x = (file.getAbsoluteFile() + "").lastIndexOf("\\");
				}
				folder = (file.getAbsoluteFile() + "").substring(0, x + 1);
				title = (file.getAbsoluteFile() + "").substring(x + 1);
			} catch (Exception erro) {
				JOptionPane.showMessageDialog(null, erro, "An error has occurred!", JOptionPane.ERROR_MESSAGE);
			}
			this.setTitle(title + " - INotePad");
			saveAs(folder + title + ".txt");
		}
	}

	/**
	 * Saves as.
	 * @param file file
	 */
	private void saveAs(String file) {
		if (folder == null) {
			save();
		} else {
			try {
				BufferedWriter out = new BufferedWriter(new FileWriter(file));
				out.write(textArea.getText());
				out.close();
				initial = textArea.getText();
			} catch (IOException erro) {
				JOptionPane.showMessageDialog(null, erro, "An error has occurred!", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	/**
	 * Exits.
	 */
	private void exit() {
		if (initial.equals(textArea.getText())) {
			this.setVisible(false);
			this.dispose();
		} else {
			int aux = JOptionPane.showConfirmDialog(null, "Save the file?", "Bloco de Notas", JOptionPane.YES_NO_CANCEL_OPTION);
			if (aux == JOptionPane.YES_OPTION) {
				saveAs(folder + title);
				this.setVisible(false);
				this.dispose();
			} else if (aux == JOptionPane.NO_OPTION) {
				this.setVisible(false);
				this.dispose();
			}
		}
		this.currentThread.interrupt();
	}

	/**
	 * Time and date.
	 */
	private void timeDate() {
		Date date = new Date();
		String txt = date.toString();
		String txt2 = textArea.getText().substring(0, textArea.getSelectionStart()) + txt + textArea.getText().substring(textArea.getSelectionEnd());
		textArea.setText(txt2);
	}

	/**
	 * Finds.
	 */
	private void find() {
		int search = 0;
		int x = textArea.getSelectionEnd();
		String txt = textArea.getText().toLowerCase().substring(x);
		String path2 = "";
		if (path == null) {
			path2 = "";
		} else {
			path2 = path;
		}
		
		path = JOptionPane.showInputDialog(null, "Find:", path2);
				
		if (path != null) {
			path = path.toLowerCase();
			search = txt.indexOf(path);
			if (search == -1) {
				JOptionPane.showMessageDialog(null, "Couldn't find \"" + path + "\"", "INotePad", JOptionPane.WARNING_MESSAGE);
			} else {
				textArea.select(x + search, x + search + path.length());
			}
		}
	}

	/**
	 * Finds next.
	 * @param start start
	 */
	private void findNext(boolean start) {
		if (path == null) {
			find();
		} else {
			int search = 0;
			int x = textArea.getSelectionEnd();
			String txt = textArea.getText().toLowerCase().substring(x);
			search = txt.indexOf(path);
			if (search == -1) {
				JOptionPane.showMessageDialog(null, "Couldn't find \"" + path + "\"", "INotePad", JOptionPane.WARNING_MESSAGE);
			} else {
				textArea.select(x + search, x + search + path.length());
			}
		}
	}

	/**
	 * Sets file.
	 * @return file
	 */
	private File setFile() {
		JFileChooser fileChooser = new JFileChooser();
		fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
		int result = fileChooser.showSaveDialog(this);
		if (result == JFileChooser.CANCEL_OPTION) {
			return null;
		} else {
			return fileChooser.getSelectedFile();
		}
	}

	/**
	 * Returns file.
	 * @return file
	 */
	private File getFile() {
		JFileChooser fileChooser = new JFileChooser();
		fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
		int result = fileChooser.showOpenDialog(this);
		if (result == JFileChooser.CANCEL_OPTION) {
			return null;
		} else {
			return fileChooser.getSelectedFile();
		}
	}
	
	/** {@inheritDoc} */
	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == menuItemNew) {
			newFile();
		} else if (e.getSource() == menuItemOpen) {
			openFile();
		} else if (e.getSource() == menuItemSave) {
			saveAs(folder + title);
		} else if (e.getSource() == menuItemSavaAs) {
			save();
		} else if (e.getSource() == menuItemExit) {
			exit();
		} else if (e.getSource() == menuItemSelectAll) {
			textArea.selectAll();
		} else if (e.getSource() == menuItemTimeDate) {
			timeDate();
		} else if (e.getSource() == menuItemFind) {
			find();
		} else if (e.getSource() == menuItemFindNext) {
			findNext(true);
		}
	}

	/**
	 * Returns text area.
	 * @return text area
	 */
	public JTextArea getTextArea() {
		return textArea;
	}

	/**
	 * Sets text area.
	 * @param textArea text area
	 */
	public void setTextArea(JTextArea textArea) {
		this.textArea = textArea;
	}

	/**
	 * Returns current thread.
	 * @return current thread
	 */
	public Thread getCurrentThread() {
		return currentThread;
	}

	/**
	 * Sets current thread.
	 * @param current current thread
	 */
	public void setCurrentThread(Thread current) {
		this.currentThread = current;
	}
	
	/** {@inheritDoc} */
	@Override
	public ArrayList<JMenu> getMenuList() {
		//Setting Menus
		ArrayList<JMenu> menus = new ArrayList<JMenu>();
		
		// menu File
		menuFile = new JMenu("File");
		menuFile.setMnemonic('F');

		menuItemNew = new JMenuItem("New");
		menuItemNew.setMnemonic('N');
		menuItemNew.addActionListener(this);
		menuFile.add(menuItemNew);

		menuItemOpen = new JMenuItem("Abrir");
		menuItemOpen.setMnemonic('A');
		menuItemOpen.addActionListener(this);
		menuFile.add(menuItemOpen);

		menuItemSave = new JMenuItem("Save");
		menuItemSave.setMnemonic('S');
		menuItemSave.addActionListener(this);
		menuFile.add(menuItemSave);

		menuItemSavaAs = new JMenuItem("Save As");
		menuItemSavaAs.setMnemonic('C');
		menuItemSavaAs.addActionListener(this);
		menuFile.add(menuItemSavaAs);

		menuFile.addSeparator();

		menuItemExit = new JMenuItem("Exit");
		menuItemExit.setMnemonic('e');
		menuItemExit.addActionListener(this);
		menuFile.add(menuItemExit);

		// menu edit
		menuEdit = new JMenu("Edit");
		menuEdit.setMnemonic('E');

		menuItemSelectAll = new JMenuItem("Select All");
		menuItemSelectAll.setMnemonic('t');
		menuItemSelectAll.addActionListener(this);
		menuEdit.add(menuItemSelectAll);

		menuItemTimeDate = new JMenuItem("Time/date");
		menuItemTimeDate.setMnemonic('d');
		menuItemTimeDate.addActionListener(this);
		menuEdit.add(menuItemTimeDate);

		// menu search
		menuSearch = new JMenu("Search");
		menuSearch.setMnemonic('S');

		menuItemFind = new JMenuItem("Find...");
		menuItemFind.setMnemonic('L');
		menuItemFind.addActionListener(this);
		menuSearch.add(menuItemFind);

		menuItemFindNext = new JMenuItem("Find next");
		menuItemFindNext.setMnemonic('p');
		menuItemFindNext.addActionListener(this);
		menuSearch.add(menuItemFindNext);
		
		menus.add(menuFile);
		menus.add(menuEdit);
		menus.add(menuSearch);

		return menus;
	}

	/** {@inheritDoc} */
	@Override
	public int getModule() {
		return InsaneConstants.MODULE_POSTPROCESSOR;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<JToolBar> getEastToolBarList() {
		ArrayList<JToolBar> toolBars = new ArrayList<JToolBar>();
		return toolBars;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<JToolBar> getNorthToolBarList() {
		ArrayList<JToolBar> toolBars = new ArrayList<JToolBar>();
		return toolBars;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<JToolBar> getWestToolBarList() {
		ArrayList<JToolBar> toolBars = new ArrayList<JToolBar>();
		return toolBars;
	}

	/** {@inheritDoc} */
	@Override
	public void setInitialInterface() {
		//this.getView().getDrawingArea().setSnap(false);
		//this.getView().getDrawingArea().setGrid(false);
		/*
		(this.view).getDrawingArea().setSnap(true);
		((XYPlotViewState) this.view.getViewState()).setSnap(true);
		(this.view).getDrawingArea().setSnap(true);
		(this.view).getDrawingArea().repaint();
		drawArea.removeAll();
		drawArea.add(((this.view).getDrawingArea()), BorderLayout.CENTER);
		(this.view).getDrawingArea().removeAllCommands();
		(this.view).getDrawingArea().setClickedCommand(new SelectCommand(this));
		(this.view).getDrawingArea().setCursor();
		*/		
	}

	/** {@inheritDoc} */
	@Override
	public void setStateUndoRedo() {
		// Empty
		
	}

	/** {@inheritDoc} */
	@Override
	public void setAllLabels(Locale currentLocale) {
		// TODO Auto-generated method stub
		
	}

}
