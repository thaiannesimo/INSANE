package br.ufmg.dees.insane.ui.rich.solution;

import java.io.File;
import java.io.FilenameFilter;

public class InputIGLFiles {

  public static int getNumberOfModelFiles(String fileName) {
    // Getting input file
    File dir = new File(fileName);
    File[] files = null;

    if (dir.isDirectory()) {
      files = getInputFiles(dir);
    }
    return files.length;
}
	
	/**
	 * Gets all the .xml files inside a given directory.
	 * @param dir A directory.
	 * @return An array of .xml files inside dir.
	 */
  public static File[] getInputFiles(File dir) {
    return dir.listFiles(new FilenameFilter() {
        @Override
        public boolean accept(File dir, String name) {
          return name.toLowerCase().endsWith(".xml");
        }
      });
  }
}
