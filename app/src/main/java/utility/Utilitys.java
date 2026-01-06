package utility;

import java.io.DataInputStream;

public class Utilitys {

    public static String readString(DataInputStream in) throws Exception{
        int size = in.readInt();
        byte[] bytes = in.readNBytes(size);
        return new String(bytes);
    }
}
