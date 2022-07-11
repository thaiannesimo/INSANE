package br.ufmg.dees.insane.solution.step;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * This class call Petsc library
 * 
 * @author Matheus Moreno Fortes
 * @since May, 2021
 */

public class PetscJNI {

  static {
    try {
      String tempDirectory = System.getProperty("user.home", "./" + "tmplib");
      File tmpDir = new File(tempDirectory);
      if (!tmpDir.isDirectory()) {
        tmpDir.mkdirs();
        if (!tmpDir.isDirectory())
          throw new IOException("Unable to create temporary directory " + tmpDir);
      }

      String nativeDestDirectory = tempDirectory + File.separator + ".insane" + File.separator + "jni";
      File nativesDir = new File(nativeDestDirectory);
      if (!nativesDir.isDirectory()) {
        nativesDir.mkdirs();
        if (!nativesDir.isDirectory())
          throw new IOException("Unable to create temporary directory " + nativesDir);
      }

      // Sets nativeSourceDirectory
      String nativeSourceDirectory = "natives/linux_64/";
      if (OsHelper.isWindows()) {
        nativeSourceDirectory = "natives/windows_64/";
      } else if (OsHelper.isMac()) {
        nativeSourceDirectory = "natives/mac_64/";
      }

      // Extract and load OS specific libraries
      if (OsHelper.isLinux()) {
        extractAndLoadFile("libinsanepetsc.so", nativeSourceDirectory, nativeDestDirectory);
      } else if (OsHelper.isWindows()) {
        extractAndLoadFile("libinsanepetsc.dll", nativeSourceDirectory, nativeDestDirectory);
      } else if (OsHelper.isMac()) {
        // to complete if native libraries are compiled for mac
      }

      petscinitialize();
      
    } catch (Exception e) {
      e.printStackTrace();
      System.exit(1);
    }
  }

  // Calling Petsc methods
  public native double[] rslsmethod(int[] Ai, int[] Ap, double[] Ax, double[] auxiliaryfFi, double[] auxiliaryxFi, double[] inferiorxFi);

  public native static void petscinitialize();

  public native void petscfinalize();

  private static void extractAndLoadFile(String fileName, String sourceDirectory, String destDirectory) throws IOException, FileNotFoundException, Exception {
    extractFile(sourceDirectory + fileName, destDirectory + File.separator + fileName);
    File libPath = new File(destDirectory, fileName);
    Runtime.getRuntime().load(libPath.getAbsolutePath());
  }

  private static void extractAndLoadLibrary(String fileName, String sourceDirectory, String destDirectory) throws IOException, FileNotFoundException, Exception {
    extractAndLoadFile(System.mapLibraryName(fileName), sourceDirectory, destDirectory);
  }

  private static void extractFile(String sourcePath, String destPath) throws IOException, FileNotFoundException, Exception {
    // Getting ClassLoader
    ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
    if (classLoader == null) {
      classLoader = Class.class.getClassLoader();
    }

    if (!new File(destPath).exists()) {
      InputStream inputStream = classLoader.getResourceAsStream(sourcePath);

      // copy resource stream to temporary file
      OutputStream outputStream = new FileOutputStream(destPath);
      copyBetweenStreams(inputStream, outputStream);
      outputStream.close();
      inputStream.close();

      // note that this doesn't always work:/
      File outfile = new File(destPath);
      outfile.deleteOnExit();
    }
  }

  private static void copyBetweenStreams(InputStream inputStream, OutputStream outputStream) throws Exception {
    byte[] buffer = new byte[1000000];
    int len;
    while ((len = inputStream.read(buffer)) != -1) {
      outputStream.write(buffer, 0, len);
    }
  }

  /**
   * Inner class to help discover current OS.
   */
  private static class OsHelper {
    public static final int jvmBits() {
      if (System.getProperty("os.arch").toLowerCase().equals("x86")) {
        return 32;
      }
      if (System.getProperty("os.arch").toLowerCase().equals("i386")) {
        return 32;
      }
      return 64;
    }

    public static final boolean isLinux() {
      return (System.getProperty("os.name").toLowerCase().indexOf("nix") >= 0 || System.getProperty("os.name").toLowerCase().indexOf("nux") >= 0
          || System.getProperty("os.name").toLowerCase().indexOf("aix") >= 0);
    }

    public static final boolean isWindows() {
      return System.getProperty("os.name").toLowerCase().indexOf("win") >= 0;
    }

    public static final boolean isMac() {
      return System.getProperty("os.name").toLowerCase().indexOf("mac") >= 0;
    }
  }

}
