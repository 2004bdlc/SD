package bussiness_logic;


import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class Persistent {
    private ReentrantLock l;
    private RandomAccessFile file;
    


    public Persistent(String path)  {
        try {
            this.file = new RandomAccessFile(path,"rw");
            this.l = new ReentrantLock();
        }
        catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    public void writeSerieInFile(List<Evento> serie) {
        this.l.lock(); 
        try {
            try {
                int total_length = 0;
                this.file.writeInt(serie.size());
                this.file.seek(this.file.length());
                for (Evento e : serie) {
                   total_length += e.write(this.file);
                }
                this.file.writeInt(total_length+4);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        finally {
            this.l.unlock();
        }
    }

    public List<Evento> readSerieInFile(int day) {
        this.l.lock();
        try {
            try {
                long aux = this.file.length();
                for (int i = 0; i < day;i++ ) {
                    this.file.seek(aux-4);
                    int r = this.file.readInt();
                    aux = aux-r-4;
                }
                this.file.seek(aux);
                List<Evento> res = new ArrayList<>();
                int size = this.file.readInt();
                for (int i =0 ;i < size;i++) {
                    res.add(new Evento(file));
                }
                return res;
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
        finally {
            this.l.unlock();
        }
        return null;
    }

    public int totalDays() {
        this.l.lock();
        try {
            try {
                int i;
                long aux = this.file.length();
                for (i = 0; aux > 0;i++ ) {
                    this.file.seek(aux-4);
                    int r = this.file.readInt();
                    aux = aux-r-4;
                }
                return i;
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
        finally {
            this.l.unlock();
        }
        return -1;
    }

}
