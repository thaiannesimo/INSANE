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
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Date;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * @author Samuel Penna
 * @since august 2007 Adapted from "Bloco de Notas" Felipe Borges Alves - fbafelipe@zipmail.com.br
 */
public class INotePad extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;
	private static INotePad window;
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
	public INotePad() {
		super("New File - INotePad");
		this.addWindowListener(new WindowAdapter() {

			@Override
			public void windowClosing(WindowEvent e) {
				setVisible(false);
				dispose();
				currentThread.interrupt();
			}
		});
		setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		this.setSize(600, 410);

		Container container = getContentPane();
		init();
		container.add(panelTextArea);
	}

	/**
	 * Inits.
	 */
	private void init() {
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
				INotePad.lin = lin;
				INotePad.col = col;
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
	 * Main method.
	 * @param args args
	 */
	public static void main(String[] args) {
		Thread r = new Thread() {

			@Override
			public void run() {
				window = new INotePad();
				window.setVisible(true);
				window.load();
			}
		};
		r.start();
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

}
