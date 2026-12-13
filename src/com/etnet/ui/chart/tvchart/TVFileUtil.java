package com.etnet.ui.chart.tvchart;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

final public class TVFileUtil {

    private TVFileUtil() {

    }

    public static boolean saveObjectToFile(Object outputObject, String savePath, boolean isAppend) {
    	//System.err.println(" outputObject=" +  outputObject);
    	// System.err.println(" savePath=" +  savePath);

    	
        File file = new File(savePath);
        File parentFile = file.getParentFile();
        File backupFile = null;
        if (!parentFile.exists()) {
            parentFile.mkdirs();
        } else if (file.exists()) {
            backupFile = new File(file.getAbsolutePath() + ".back");
            file.renameTo(backupFile);
        }
        ObjectOutputStream output = null;
        try {
            output = new ObjectOutputStream(new FileOutputStream(file, isAppend));
            output.writeObject(outputObject);
            output.flush();
            output.close();
            if (backupFile != null) {
                backupFile.delete();
            }
            return true;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return false;
        } catch (IOException e) {
            if (backupFile != null) {
                file.delete();
                backupFile.renameTo(file);
                try {
                    throw new Exception("Fail to save tab data!,roll back to last operation.");
                } catch (Exception e1) {
                    e1.printStackTrace();
                }
            } else {
                e.printStackTrace();
            }
            return false;
        } finally {
            if (output != null) {
                try {
                    output.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static List<Object> getObjectsFromFile(String path) throws IOException {
        File file = new File(path);
        if (!file.exists()) {
            throw new FileNotFoundException("file not be found!");
        }
        List<Object> objList = new ArrayList<Object>();
        ObjectInputStream inputStream = null;
        try {
            FileInputStream fileInput = new FileInputStream(file);
            inputStream = new ObjectInputStream(fileInput);
            Object obj;
            while (fileInput.available() > 0 && (obj = inputStream.readObject()) != null) {
                objList.add(obj);
            }
            inputStream.close();
            return objList;
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return null;
    }

    public static boolean deletFile(String path) {
        File file = new File(path);
        if (file.exists()) {
            file.delete();
            return true;
        }
        return false;
    }

    public static boolean deleteDirectory(String sPath) {
        if (!sPath.endsWith(File.separator)) {
            sPath = sPath + File.separator;
        }
        File dirFile = new File(sPath);
        if (!dirFile.exists() || !dirFile.isDirectory()) {
            return false;
        }
        boolean flag = true;
        File[] files = dirFile.listFiles();
        for (int i = 0; i < files.length; i++) {
            if (files[i].isFile()) {
                flag = deletFile(files[i].getAbsolutePath());
                if (!flag)
                    break;
            } else {
                flag = deleteDirectory(files[i].getAbsolutePath());
                if (!flag)
                    break;
            }
        }
        if (!flag)
            return false;
        if (dirFile.delete()) {
            return true;
        } else {
            return false;
        }
    }
}
