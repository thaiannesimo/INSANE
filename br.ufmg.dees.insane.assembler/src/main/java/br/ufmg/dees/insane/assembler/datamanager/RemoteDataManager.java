package br.ufmg.dees.insane.assembler.datamanager;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;

public interface RemoteDataManager extends Remote {
  
  public ArrayList<byte[]> sendRemoteByte() throws RemoteException;
  
  public void setRemoteByte(ArrayList<byte[]> data) throws RemoteException;
  
  
}
