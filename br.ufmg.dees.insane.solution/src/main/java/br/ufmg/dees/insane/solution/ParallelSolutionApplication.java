/*
 *  How to debug this class running MPI:
 *  Each process must start separately in order to allow different 
 *  addresses for remote application port (see startProcessBuilder method).
 *  After calling startProcessBuilder, the processes will stay on hold, waiting 
 *  for a remote debugging to start. For this, go to Debug Configurations and 
 *  create a Remote Java Application. Select this project and write the port to attach
 *  the remote debugging. You must create one Remote Java Application for each process started.
 *  Then, put the needed breakpoints and start all Remote Java Application.
 * */

package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.assembler.ParallelAssembler;
import br.ufmg.dees.insane.solution.datamanager.SolutionDataManager;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.util.ArrayList;

import mpi.MPI;
import mpi.Status;


/** The main class for a parallel solution.
 * @author gabriela
 */
public class ParallelSolutionApplication {

  public static ArrayList<Long> tempos = new ArrayList<Long>();
  
  /**Main method to start parallel solutions.
   * @param args arguments to the main method
   * @throws Exception Exception
   */
  @SuppressWarnings("null")
  public static void main(String[] args) throws Exception {
    MPI.Init(args);
    int rank = MPI.COMM_WORLD.getRank();
    int size = MPI.COMM_WORLD.getSize();
    SolutionDataManager dataManager = new SolutionDataManager();
    dataManager.rank = rank;
    dataManager.size =  size;
    byte[] data = null;
    long start, end;
    
    //Receiving the DataManager from INSANE
    if (rank == 0) {
      start = System.nanoTime();
      ArrayList<byte[]> dataToSend = dataManager.getRemoteDataManager();
      end = System.nanoTime();
      ParallelSolutionApplication.tempos.add(end - start);
      
      data = ParallelSolutionApplication.scatterData(dataManager, dataToSend);
    } else {
      ArrayList<byte[]> dataToSend = null;
      data = ParallelSolutionApplication.scatterData(dataManager, dataToSend);
    }
    start = System.nanoTime();
    ParallelSolution solution = dataManager.readData(data);
    end = System.nanoTime();
    ParallelSolutionApplication.tempos.add(end - start);
    
    ArrayList<byte[]> arrData;
    
    if (rank == 0) {  
      int numLoadCombination = solution.getAssembler().getModel().getLoadCombinationsList().size();
      arrData = new ArrayList<byte[]>(numLoadCombination * size);
    } else {
      int numLoadCombination = solution.getAssembler().getModel().getLoadCombinationsList().size();
      arrData = new ArrayList<byte[]>(numLoadCombination);
    }
    
    
    for (LoadCombination loadCombination: solution.getAssembler().getModel().getLoadCombinationsList()) {
      solution.setLoadCombination(loadCombination);
      start = System.nanoTime();
      solution.executeParallel();
      end = System.nanoTime();
      ParallelSolutionApplication.tempos.add(end - start);
      
      
      start = System.nanoTime();
      byte[] dataResult = dataManager.writeResults((ParallelAssembler) solution.getAssembler());
      end = System.nanoTime();
      ParallelSolutionApplication.tempos.add(end - start);
      
      
      arrData.add(dataResult);
    }
    
    
    ParallelSolutionApplication.gatterData(dataManager, arrData, solution.getAssembler().getModel().getLoadCombinationsList().size());
    
    System.out.println("Rank " + rank + " " + ParallelSolutionApplication.tempos.toString());
    MPI.Finalize();

  }
 
  /**MPI method to send data to others MPI processes.
   * @param dataManager Data Manager of the solution
   * @param dataToSend ArrayList of bytes from the serialized problem
   * @return an instance of solution
   * @throws Exception Exception in I/O
   */
  public static byte[] scatterData(SolutionDataManager dataManager, ArrayList<byte[]> dataToSend) throws Exception {
    int rank = dataManager.rank;
    int size = dataManager.size;
    if (rank == 0) {
      long start = System.nanoTime();
      for (int i = 1; i < size; i++) {
        byte[] send = dataToSend.get(i);
        MPI.COMM_WORLD.send(send, send.length, MPI.BYTE, i, 1000);
      }
      long end = System.nanoTime();
      ParallelSolutionApplication.tempos.add(end - start);
      return dataToSend.get(0);
    } else {
      long start = System.nanoTime();
      Status status = MPI.COMM_WORLD.probe(0, 1000);
      int length = status.getCount(MPI.BYTE);
      byte[] data = new byte[length];
      MPI.COMM_WORLD.recv(data, data.length, MPI.BYTE, 0, 1000);
      long end = System.nanoTime();
      ParallelSolutionApplication.tempos.add(end - start);
      
      return data;
    }
  }
  
  

  /**
   * @param dataManager
   * @param arrData
   * @param numLoadCombination
   * @throws Exception
   */
  public static void gatterData(SolutionDataManager dataManager, ArrayList<byte[]> arrData, int numLoadCombination) throws Exception {
    int rank = dataManager.rank;
    int size = dataManager.size;
    if (rank == 0) {
      long start = System.nanoTime();
      for (int i = 1; i < size; i++) {
        for (int j = 0; j < numLoadCombination; j++) {
          Status status = MPI.COMM_WORLD.probe(i, 100);
          int length = status.getCount(MPI.BYTE);
          byte[] data = new byte[length];
          MPI.COMM_WORLD.recv(data, data.length, MPI.BYTE, i, 100);
          arrData.add(arrData.size(), data);
        }
      }
      long end = System.nanoTime();
      ParallelSolutionApplication.tempos.add(end - start);
      
      start = System.nanoTime();
      dataManager.sendRemoteResults(arrData);
      end = System.nanoTime();
      ParallelSolutionApplication.tempos.add(end - start);
      
    } else {
      for (int i = 0; i < numLoadCombination; i++) {
        byte[] send = arrData.get(i);
        MPI.COMM_WORLD.send(send, send.length, MPI.BYTE, 0, 100);
      }
    }
  }

}
