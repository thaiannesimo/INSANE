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
package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.FemAssembler;

/** 
 * A class that solves an INSANE XML using the PersistenceAsXML_XSD_Axiom
 * without user prompt and without outputing the solving time.
 * In the future, will overflow Solver_XSD.java * 
 * @author Luciana Camara
 * @since 15/05/2007
 */
public class Solver_XSD_WS {

	private static long startTime = System.currentTimeMillis();
	private static long endTime = System.currentTimeMillis();

	/**
	 * Solves an Insane Xml input file.
	 * @param fileName The name of the XML file (without .xml)
	 * @throws Exception An Exception can be thrown
	 */
	public static void solveInsane(String fileName) throws Exception {
		try {
			PersistenceAsXML p = new PersistenceAsXML();
			PersistenceAsInsane o = new PersistenceAsInsane();
			p.fillInsaneFromFile(fileName + ".xml");

			if (p.getSolution().getClass().getName().equals("br.ufmg.dees.insane.solution.EquilibriumPath")) {
				ConsoleNonLinearWriter c = new ConsoleNonLinearWriter();
				p.getSolution().addObserver(c);
			}

			Assembler a = new FemAssembler();
			a.setModel(p.getModel());

			p.getModel().addObserver(p);
			p.getModel().addObserver(o);
			p.getSolution().setLabel(fileName);
			p.getSolution().setAssembler(a);

			o.setModel(p.getModel());
			o.setSolution(p.getSolution());

			p.getSolution().execute();
		} catch (Exception e) {
			throw new Exception(e.getLocalizedMessage());
		}

	}

	/** 
	 * Allows to run the solver via prompt.
	 * @param args arguments
	 */
	public static void main(String[] args) {
		String fileName;
		if (args.length != 0) {
			fileName = args[0];
		} else {
			System.out.println("Informe o nome de arquivo de entrada\n");
			fileName = Teclado.lerString();
			fileName = fileName.trim();
		}
		startTime = System.currentTimeMillis();
		try {
			solveInsane(fileName);
		} catch (Exception e) {
			System.out.println();
			System.out.println("Problems runnig the solver!\n");
			System.out.println(e.getLocalizedMessage());
			System.exit(0);
		}
		endTime = System.currentTimeMillis();
		long dif = (endTime - startTime);
		System.out.println("Solver Done!");
		System.out.println("Time: " + dif + " miliseconds");

	}

	/**
	 * @return the startTime
	 */
	public static long getStartTime() {
		return startTime;
	}

	/**
	 * @param startTime the startTime to set
	 */
	public static void setStartTime(long startTime) {
		Solver_XSD_WS.startTime = startTime;
	}

	/**
	 * @return the endTime
	 */
	public static long getEndTime() {
		return endTime;
	}

	/**
	 * @param endTime the endTime to set
	 */
	public static void setEndTime(long endTime) {
		Solver_XSD_WS.endTime = endTime;
	}
}
